package com.example.editor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat(val extension: String, val mimeType: String) {
    JPEG("jpg", "image/jpeg"),
    PNG("png", "image/png"),
    WEBP("webp", "image/webp")
}

data class ExportResult(
    val uri: Uri,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val mimeType: String,
    val filename: String
)

object EditorExportManager {

    private const val MAX_VISION_ANALYSIS_EDGE = 1_024

    suspend fun exportImage(
        context: Context,
        sourceUri: Uri,
        state: EditorState,
        format: ExportFormat = ExportFormat.JPEG,
        quality: Int = 92,
        visionProcessor: LocalVisionProcessor = MlKitLocalVisionProcessor,
        onProgress: (Float) -> Unit = {},
        asPdf: Boolean = false
    ): Result<ExportResult> = withContext(Dispatchers.IO) {
        val owned = mutableSetOf<Bitmap>()
        val exportContext = coroutineContext
        val checkpoint = { exportContext.ensureActive() }
        try {
            checkpoint()
            val renderState = EditorRenderParameters.from(state).state
            if (!asPdf && renderState.background.mode == BackgroundMode.TRANSPARENT && format != ExportFormat.PNG) {
                return@withContext Result.failure(
                    IllegalArgumentException("Transparent background export requires PNG")
                )
            }
            onProgress(0.1f)
            val resolver = context.contentResolver

            // 1. Decode bounds and orientation
            val exifOrientation = getExifOrientation(context, sourceUri)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            val boundsStream = resolver.openInputStream(sourceUri)
                ?: return@withContext Result.failure(IllegalStateException("Cannot read source photo"))
            boundsStream.use { BitmapFactory.decodeStream(it, null, options) }

            val origWidth = options.outWidth
            val origHeight = options.outHeight
            if (origWidth <= 0 || origHeight <= 0) {
                return@withContext Result.failure(IllegalStateException("Invalid image dimensions"))
            }

            onProgress(0.3f)

            // 2. Decode the original dimensions. Export never silently downsamples source media.
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = 1
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inMutable = true
            }
            val decodedBitmap = resolver.openInputStream(sourceUri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOptions)
            } ?: return@withContext Result.failure(IllegalStateException("Failed to decode photo"))
            owned += decodedBitmap
            checkpoint()

            onProgress(0.5f)

            // 3. Normalize EXIF orientation. User geometry is rendered by the shared engine below.
            val matrix = Matrix()
            applyExifOrientation(matrix, exifOrientation)

            val orientedBitmap = if (!matrix.isIdentity) {
                val transformed = Bitmap.createBitmap(
                    decodedBitmap,
                    0,
                    0,
                    decodedBitmap.width,
                    decodedBitmap.height,
                    matrix,
                    true
                )
                if (transformed != decodedBitmap) {
                    decodedBitmap.recycle()
                }
                transformed
            } else {
                decodedBitmap
            }
            owned += orientedBitmap

            onProgress(0.55f)

            // 4. Apply the same crop/straighten/perspective/lens renderer used by preview.
            val geometryBitmap = if (renderState.transform.isNeutral) orientedBitmap else EditorGeometryEngine.render(
                source = orientedBitmap,
                transform = renderState.transform,
                checkpoint = checkpoint,
                onProgress = { geometryProgress ->
                    onProgress(0.55f + geometryProgress * 0.18f)
                }
            )
            owned += geometryBitmap
            if (geometryBitmap !== orientedBitmap) orientedBitmap.recycle()

            val safeBackground = renderState.background.sanitized()
            val selectiveNeedsPerson = renderState.selective.renderableLayers.any { it.requiresPersonMask }
            val personMask = if (safeBackground.requiresPersonMask || selectiveNeedsPerson) {
                val analysisBitmap = visionAnalysisBitmap(geometryBitmap)
                try {
                    visionProcessor.segmentPerson(analysisBitmap).also { mask ->
                        // Background replacement is an explicit user request, so a missing person is a
                        // hard failure. A selective Subject/Background layer degrades to a no-op instead.
                        if (safeBackground.requiresPersonMask) {
                            require(mask.coverage() >= PersonSegmentationMask.MIN_PERSON_COVERAGE) {
                                "No clear person was found. Try a closer, well-lit photo."
                            }
                        }
                    }
                } finally {
                    if (analysisBitmap !== geometryBitmap) analysisBitmap.recycle()
                }
            } else {
                null
            }

            onProgress(0.75f)

            // 5. Apply the same nonlinear pixel renderer used by the interactive preview.
            val isHardwareBitmap = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                geometryBitmap.config == Bitmap.Config.HARDWARE
            var finalBitmap = if (geometryBitmap.isMutable && !isHardwareBitmap) {
                geometryBitmap
            } else {
                geometryBitmap.copy(Bitmap.Config.ARGB_8888, true).also { geometryBitmap.recycle() }
            }
            owned += finalBitmap
            EditorBitmapRenderer.applyAllInPlace(
                bitmap = finalBitmap,
                state = renderState,
                checkpoint = checkpoint,
                onProgress = { renderProgress ->
                    onProgress(0.75f + renderProgress * 0.08f)
                }
            )
            EditorSelectiveEngine.applyInPlace(
                bitmap = finalBitmap,
                selective = renderState.selective,
                personMask = personMask,
                checkpoint = checkpoint,
                onProgress = { selectiveProgress ->
                    onProgress(0.83f + selectiveProgress * 0.04f)
                }
            )
            EditorRetouchEngine.applyInPlace(
                bitmap = finalBitmap,
                retouch = renderState.retouch,
                checkpoint = checkpoint,
                onProgress = { retouchProgress ->
                    onProgress(0.87f + retouchProgress * 0.05f)
                }
            )

            val replacement = if (safeBackground.mode == BackgroundMode.IMAGE) {
                val (backgroundWidth, backgroundHeight) = EditorBackgroundEngine.canvasDimensions(
                    finalBitmap.width, finalBitmap.height, safeBackground.format)
                val replacementUri = safeBackground.customImageUri
                    ?.let(Uri::parse)
                    ?: throw IllegalArgumentException("Choose a replacement background photo")
                loadReplacementBitmap(
                    context = context,
                    uri = replacementUri,
                    targetWidth = backgroundWidth,
                    targetHeight = backgroundHeight
                )
            } else {
                null
            }
            try {
                if (!safeBackground.isNeutral) {
                    val backgroundOutput = EditorBackgroundEngine.render(
                        source = finalBitmap,
                        mask = personMask,
                        background = safeBackground,
                        replacement = replacement,
                        checkpoint = checkpoint,
                        onProgress = { backgroundProgress ->
                            onProgress(0.92f + backgroundProgress * 0.04f)
                        }
                    )
                    owned += backgroundOutput
                    if (backgroundOutput !== finalBitmap) finalBitmap.recycle()
                    finalBitmap = backgroundOutput
                }
                EditorOverlayEngine.applyInPlace(
                    bitmap = finalBitmap,
                    overlays = renderState.overlays,
                    checkpoint = checkpoint,
                    onProgress = { overlayProgress ->
                        onProgress(0.96f + overlayProgress * 0.03f)
                    }
                )
            } finally {
                replacement?.recycle()
            }

            val finalWidth = finalBitmap.width
            val finalHeight = finalBitmap.height

            // 6. Save to MediaStore (Pictures/AlphaPics AI)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = if (asPdf) "AlphaPics_${timeStamp}_${java.util.UUID.randomUUID().toString().take(8)}.pdf"
                else "AlphaPics_$timeStamp.${format.extension}"

            val savedOutput = try {
                if (asPdf) EditorPdfWriter.save(context, finalBitmap, fileName, checkpoint) else saveToMediaStore(
                    context = context,
                    bitmap = finalBitmap,
                    format = format,
                    quality = quality,
                    fileName = fileName,
                    checkpoint = checkpoint
                )
            } finally {
                finalBitmap.recycle()
            }
            val (savedUri, sizeBytes) = savedOutput

            onProgress(1.0f)

            Result.success(
                ExportResult(
                    uri = savedUri,
                    width = finalWidth,
                    height = finalHeight,
                    sizeBytes = sizeBytes,
                    mimeType = if (asPdf) "application/pdf" else format.mimeType,
                    filename = fileName
                )
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (outOfMemory: OutOfMemoryError) {
            Result.failure(
                IllegalStateException(
                    "This photo is too large to render safely on this device at original resolution.",
                    outOfMemory
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            owned.forEach { if (!it.isRecycled) it.recycle() }
        }
    }

    private fun getExifOrientation(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun applyExifOrientation(matrix: Matrix, orientation: Int) {
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
        }
    }

    private fun visionAnalysisBitmap(source: Bitmap): Bitmap {
        val largest = maxOf(source.width, source.height)
        if (largest <= MAX_VISION_ANALYSIS_EDGE) return source
        val scale = MAX_VISION_ANALYSIS_EDGE / largest.toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (source.width * scale).toInt().coerceAtLeast(1),
            (source.height * scale).toInt().coerceAtLeast(1),
            true
        )
    }

    private fun loadReplacementBitmap(
        context: Context,
        uri: Uri,
        targetWidth: Int,
        targetHeight: Int
    ): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = resolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot read replacement background")
        // inJustDecodeBounds intentionally returns null: validate the stream/dimensions, not a bitmap.
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Replacement background has invalid dimensions"
        }

        val targetLargest = maxOf(targetWidth, targetHeight).coerceAtLeast(1)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= targetLargest) {
            sample *= 2
        }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(
                stream,
                null,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
            )
        } ?: throw IllegalStateException("Cannot decode replacement background")

        try {
            val matrix = Matrix().apply { applyExifOrientation(this, getExifOrientation(context, uri)) }
            if (matrix.isIdentity) return decoded
            return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                .also { normalized -> if (normalized !== decoded) decoded.recycle() }
        } catch (error: Throwable) {
            decoded.recycle()
            throw error
        }
    }

    private fun saveToMediaStore(
        context: Context,
        bitmap: Bitmap,
        format: ExportFormat,
        quality: Int,
        fileName: String,
        checkpoint: () -> Unit = {}
    ): Pair<Uri, Long> {
        checkpoint()
        val resolver = context.contentResolver
        val compressFormat = when (format) {
            ExportFormat.JPEG -> Bitmap.CompressFormat.JPEG
            ExportFormat.PNG -> Bitmap.CompressFormat.PNG
            ExportFormat.WEBP -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AlphaPics AI")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val itemUri = resolver.insert(collection, contentValues)
                ?: throw IllegalStateException("Unable to create MediaStore entry")

            return try {
                val encodedBitmap = prepareForFormat(bitmap, format)
                try {
                    resolver.openOutputStream(itemUri)?.use { raw ->
                        val out = cancellableOutput(raw, checkpoint)
                        check(encodedBitmap.compress(compressFormat, quality.coerceIn(1, 100), out)) {
                            "Image encoder failed"
                        }
                        out.flush()
                    } ?: throw IllegalStateException("Unable to open MediaStore output")
                } finally {
                    if (encodedBitmap !== bitmap) encodedBitmap.recycle()
                }

                val writtenBytes = resolver.openAssetFileDescriptor(itemUri, "r")?.use { afd ->
                    afd.length
                } ?: 0L

                checkpoint()
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(itemUri, contentValues, null, null)
                Pair(itemUri, writtenBytes)
            } catch (error: Throwable) {
                resolver.delete(itemUri, null, null)
                throw error
            }
        } else {
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val appDir = File(picturesDir, "AlphaPics AI").apply { if (!exists()) mkdirs() }
            val file = File(appDir, fileName)

            val encodedBitmap = prepareForFormat(bitmap, format)
            try {
                FileOutputStream(file).use { raw ->
                    val out = cancellableOutput(raw, checkpoint)
                    check(encodedBitmap.compress(compressFormat, quality.coerceIn(1, 100), out)) {
                        "Image encoder failed"
                    }
                    out.flush()
                    checkpoint()
                }
            } catch (error: Throwable) {
                file.delete()
                throw error
            } finally {
                if (encodedBitmap !== bitmap) encodedBitmap.recycle()
            }

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                put(MediaStore.Images.Media.DATA, file.absolutePath)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: Uri.fromFile(file)

            return Pair(uri, file.length())
        }
    }

    private fun cancellableOutput(output: java.io.OutputStream, checkpoint: () -> Unit) =
        object : java.io.FilterOutputStream(output) {
            override fun write(buffer: ByteArray, offset: Int, length: Int) {
                checkpoint()
                out.write(buffer, offset, length)
            }
            override fun write(value: Int) { checkpoint(); out.write(value) }
        }

    private fun prepareForFormat(bitmap: Bitmap, format: ExportFormat): Bitmap {
        if (format != ExportFormat.JPEG || !bitmap.hasAlpha()) return bitmap
        return Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).also { opaque ->
            Canvas(opaque).apply {
                drawColor(Color.WHITE)
                drawBitmap(bitmap, 0f, 0f, null)
            }
            opaque.setHasAlpha(false)
        }
    }
}
