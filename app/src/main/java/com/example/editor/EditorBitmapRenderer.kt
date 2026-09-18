package com.example.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlin.math.max
import kotlin.math.min

/** Bridges the deterministic local editor engines to Android bitmaps with bounded row storage. */
object EditorBitmapRenderer {

    private const val SPATIAL_BLOCK_ROWS = 32

    fun renderToneColor(source: Bitmap, state: EditorState): Bitmap {
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
            ?: throw IllegalStateException("Unable to allocate editor preview")
        applyToneColorInPlace(output, state)
        return output
    }

    fun renderAll(source: Bitmap, state: EditorState): Bitmap {
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
            ?: throw IllegalStateException("Unable to allocate editor preview")
        applyAllInPlace(output, state)
        return output
    }

    fun applyAllInPlace(
        bitmap: Bitmap,
        state: EditorState,
        onProgress: (Float) -> Unit = {},
        checkpoint: () -> Unit = {}
    ) {
        val tonePlan = EditorPixelEngine.createPlan(state)
        val spatialPlan = EditorSpatialEngine.createPlan(state)
        val portraitActive = !state.portrait.isNeutral
        val stageCount = listOf(!tonePlan.isNeutral, !spatialPlan.isNeutral, portraitActive).count { it }
        if (stageCount == 0) {
            onProgress(1f)
            return
        }

        var completedStages = 0
        fun stageProgress(progress: Float) {
            onProgress((completedStages + progress.coerceIn(0f, 1f)) / stageCount.toFloat())
        }

        if (!tonePlan.isNeutral) {
            applyToneColorInPlace(bitmap, state) { progress ->
                stageProgress(progress)
                checkpoint()
            }
            completedStages++
        }
        if (!spatialPlan.isNeutral) {
            applySpatialInPlace(bitmap, state, checkpoint) { progress ->
                stageProgress(progress)
            }
            completedStages++
        }
        if (portraitActive) {
            EditorPortraitEngine.applyInPlace(
                bitmap = bitmap,
                portrait = state.portrait,
                onProgress = ::stageProgress,
                checkpoint = checkpoint
            )
        }
        onProgress(1f)
    }

    fun applyToneColorInPlace(
        bitmap: Bitmap,
        state: EditorState,
        onProgress: (Float) -> Unit = {}
    ) {
        require(bitmap.isMutable) { "Editor bitmap must be mutable" }
        val plan = EditorPixelEngine.createPlan(state)
        if (plan.isNeutral) {
            onProgress(1f)
            return
        }

        val row = IntArray(bitmap.width)
        for (y in 0 until bitmap.height) {
            bitmap.getPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
            EditorPixelEngine.processPixelsInPlace(row, plan)
            bitmap.setPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
            if (y % 32 == 0 || y == bitmap.height - 1) {
                onProgress((y + 1f) / bitmap.height.toFloat())
            }
        }
    }

    fun applySpatialInPlace(
        bitmap: Bitmap,
        state: EditorState,
        checkpoint: () -> Unit = {},
        onProgress: (Float) -> Unit = {}
    ) {
        require(bitmap.isMutable) { "Editor bitmap must be mutable" }
        val plan = EditorSpatialEngine.createPlan(state)
        if (plan.isNeutral) {
            onProgress(1f)
            return
        }

        val source = bitmap.copy(Bitmap.Config.ARGB_8888, false)
            ?: throw IllegalStateException("Unable to allocate spatial render source")
        try {
            var outputStartY = 0
            while (outputStartY < bitmap.height) {
                checkpoint()
                val outputRows = min(SPATIAL_BLOCK_ROWS, bitmap.height - outputStartY)
                val sourceStartY = max(0, outputStartY - plan.requiredRadius)
                val sourceEndY = min(
                    bitmap.height,
                    outputStartY + outputRows + plan.requiredRadius
                )
                val sourceRows = sourceEndY - sourceStartY
                val sourceBlock = IntArray(bitmap.width * sourceRows)
                val outputBlock = IntArray(bitmap.width * outputRows)
                source.getPixels(
                    sourceBlock,
                    0,
                    bitmap.width,
                    0,
                    sourceStartY,
                    bitmap.width,
                    sourceRows
                )
                EditorSpatialEngine.processBlock(
                    source = sourceBlock,
                    sourceStartY = sourceStartY,
                    output = outputBlock,
                    outputStartY = outputStartY,
                    outputRowCount = outputRows,
                    width = bitmap.width,
                    height = bitmap.height,
                    plan = plan
                )
                bitmap.setPixels(
                    outputBlock,
                    0,
                    bitmap.width,
                    0,
                    outputStartY,
                    bitmap.width,
                    outputRows
                )
                outputStartY += outputRows
                onProgress(outputStartY / bitmap.height.toFloat())
            }
        } finally {
            source.recycle()
        }
    }
}

/** Memory-bounded source loading and rendering for the interactive editor canvas. */
object EditorPreviewRenderer {

    internal const val MAX_PREVIEW_DIMENSION = 768

    suspend fun loadSource(
        context: Context,
        imageModel: Any,
        maxDimension: Int = MAX_PREVIEW_DIMENSION
    ): Result<Bitmap> {
        var owned: Bitmap? = null
        return try {
            withContext(Dispatchers.IO) {
                require(maxDimension > 0)
                owned = when (imageModel) {
                    is Bitmap -> copyForPreview(imageModel, maxDimension)
                    is Uri -> loadUri(context, imageModel, maxDimension)
                    is Int -> loadResource(context, imageModel, maxDimension)
                    else -> throw IllegalArgumentException("Unsupported editor image source")
                }
                val decoded = requireNotNull(owned)
                if (max(decoded.width, decoded.height) > maxDimension) {
                    owned = copyForPreview(decoded, maxDimension)
                    decoded.recycle()
                }
                coroutineContext.ensureActive()
                Result.success(requireNotNull(owned))
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            owned?.takeUnless(Bitmap::isRecycled)?.recycle()
            throw cancelled
        } catch (error: Exception) {
            owned?.takeUnless(Bitmap::isRecycled)?.recycle()
            Result.failure(error)
        }
    }

    suspend fun render(
        source: Bitmap,
        state: EditorState,
        personMask: PersonSegmentationMask? = null,
        replacement: Bitmap? = null
    ): Bitmap =
        withContext(Dispatchers.Default) {
            coroutineContext.ensureActive()
            var output = EditorGeometryEngine.render(
                source = source,
                transform = state.transform,
                checkpoint = { coroutineContext.ensureActive() }
            )
            try {
                EditorBitmapRenderer.applyAllInPlace(
                    bitmap = output,
                    state = state,
                    checkpoint = { coroutineContext.ensureActive() }
                )
                EditorSelectiveEngine.applyInPlace(
                    bitmap = output,
                    selective = state.selective,
                    personMask = personMask,
                    checkpoint = { coroutineContext.ensureActive() }
                )
                EditorRetouchEngine.applyInPlace(
                    bitmap = output,
                    retouch = state.retouch,
                    checkpoint = { coroutineContext.ensureActive() }
                )
                if (!state.background.isNeutral) {
                    val backgroundOutput = EditorBackgroundEngine.render(
                        source = output,
                        mask = personMask,
                        background = state.background,
                        replacement = replacement,
                        checkpoint = { coroutineContext.ensureActive() }
                    )
                    if (backgroundOutput !== output) output.recycle()
                    output = backgroundOutput
                }
                EditorOverlayEngine.applyInPlace(
                    bitmap = output,
                    overlays = state.overlays,
                    checkpoint = { coroutineContext.ensureActive() }
                )
                coroutineContext.ensureActive()
                output
            } catch (error: Throwable) {
                output.recycle()
                throw error
            }
        }

    suspend fun segmentPerson(
        source: Bitmap,
        transform: TransformAdjustments,
        visionProcessor: LocalVisionProcessor
    ): PersonSegmentationMask = analyzeGeometry(source, transform) { analysis ->
        visionProcessor.segmentPerson(analysis)
    }

    suspend fun detectFaces(
        source: Bitmap,
        transform: TransformAdjustments,
        visionProcessor: LocalVisionProcessor
    ): List<LocalFaceDetection> = analyzeGeometry(source, transform) { analysis ->
        visionProcessor.detectFaces(analysis)
    }

    private suspend fun <T> analyzeGeometry(
        source: Bitmap,
        transform: TransformAdjustments,
        block: suspend (Bitmap) -> T
    ): T = withContext(Dispatchers.Default) {
        coroutineContext.ensureActive()
        val geometry = EditorGeometryEngine.render(
            source = source,
            transform = transform,
            checkpoint = { coroutineContext.ensureActive() }
        )
        val largest = max(geometry.width, geometry.height)
        val analysis = if (largest <= MAX_VISION_ANALYSIS_DIMENSION) {
            geometry
        } else {
            val scale = MAX_VISION_ANALYSIS_DIMENSION / largest.toFloat()
            Bitmap.createScaledBitmap(
                geometry,
                (geometry.width * scale).toInt().coerceAtLeast(1),
                (geometry.height * scale).toInt().coerceAtLeast(1),
                true
            )
        }
        try {
            block(analysis)
        } finally {
            if (analysis !== geometry) analysis.recycle()
            geometry.recycle()
        }
    }

    private fun loadUri(context: Context, uri: Uri, maxDimension: Int): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = resolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot read selected photo")
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalStateException("Selected photo has invalid dimensions")
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = previewSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalStateException("Cannot decode selected photo")

        val orientation = resolver.openInputStream(uri)?.use { input ->
            ExifInterface(input).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        return normalizeOrientation(decoded, orientation)
    }

    private fun loadResource(context: Context, resourceId: Int, maxDimension: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resourceId, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalStateException("Editor preview resource has invalid dimensions")
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = previewSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeResource(context.resources, resourceId, options)
            ?: throw IllegalStateException("Cannot decode editor preview resource")
    }

    private fun scaleForPreview(bitmap: Bitmap): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= MAX_PREVIEW_DIMENSION) return bitmap
        val ratio = MAX_PREVIEW_DIMENSION.toFloat() / largest.toFloat()
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }

    private fun copyForPreview(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDimension) {
            return bitmap.copy(Bitmap.Config.ARGB_8888, false)
                ?: throw IllegalStateException("Unable to allocate editor preview")
        }
        val ratio = maxDimension.toFloat() / largest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    private fun previewSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sample = 1
        while (max(width / sample, height / sample) > maxDimension) sample *= 2
        return sample
    }

    private fun normalizeOrientation(source: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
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
        if (matrix.isIdentity) return source
        val normalized = Bitmap.createBitmap(
            source,
            0,
            0,
            source.width,
            source.height,
            matrix,
            true
        )
        if (normalized !== source) source.recycle()
        return normalized
    }

    private const val MAX_VISION_ANALYSIS_DIMENSION = 1_024
}
