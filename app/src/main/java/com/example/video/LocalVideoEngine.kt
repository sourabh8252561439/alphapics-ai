package com.example.video

import android.content.ContentValues
import android.content.Context
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.media3.common.C
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.SpeedParameters
import androidx.media3.common.audio.SpeedProvider
import androidx.media3.common.audio.DefaultGainProvider
import androidx.media3.common.audio.GainProcessor
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.Contrast
import androidx.media3.effect.Crop
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.ProgressHolder
import com.example.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.coroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class LocalVideoOutput(
    val uri: Uri,
    val filename: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int
)

@SuppressLint("UnsafeOptInUsageError")
object LocalVideoEngine {
    private const val PREVIEW_MAX_EDGE = 1_280

    suspend fun inspect(context: Context, uri: Uri): Result<VideoSourceInfo> = withContext(Dispatchers.IO) {
        resultUnlessCancelled {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.takeIf { it > 0 }
                    ?: error("Video duration is unavailable")
                val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull()?.takeIf { it > 0 }
                    ?: error("Video width is unavailable")
                val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull()?.takeIf { it > 0 }
                    ?: error("Video height is unavailable")
                val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    ?.toIntOrNull() ?: 0
                val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes"
                VideoSourceInfo(duration, width, height, rotation, hasAudio, resolveDisplayName(context, uri))
            } finally {
                retriever.release()
            }
        }
    }

    suspend fun previewFrame(
        context: Context,
        uri: Uri,
        timeMs: Long,
        maxEdge: Int = PREVIEW_MAX_EDGE
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        resultUnlessCancelled {
            require(maxEdge in 64..2_048) { "Preview edge is outside the safe range" }
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val rawWidth = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: maxEdge
                val rawHeight = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: maxEdge
                val scale = minOf(1f, maxEdge / max(rawWidth, rawHeight).toFloat())
                val targetWidth = (rawWidth * scale).roundToInt().coerceAtLeast(1)
                val targetHeight = (rawHeight * scale).roundToInt().coerceAtLeast(1)
                val frame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        timeMs.coerceAtLeast(0) * 1_000,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        targetWidth,
                        targetHeight
                    )
                } else {
                    retriever.getFrameAtTime(
                        timeMs.coerceAtLeast(0) * 1_000,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )
                } ?: error("A preview frame could not be decoded")
                if (frame.width <= targetWidth && frame.height <= targetHeight) frame else {
                    Bitmap.createScaledBitmap(frame, targetWidth, targetHeight, true).also {
                        if (it !== frame) frame.recycle()
                    }
                }
            } finally {
                retriever.release()
            }
        }
    }

    suspend fun exportFrame(
        context: Context,
        sourceUri: Uri,
        timeMs: Long
    ): Result<LocalVideoOutput> = withContext(Dispatchers.IO) {
        try {
            val retriever = MediaMetadataRetriever()
            val bitmap = try {
                retriever.setDataSource(context, sourceUri)
                retriever.getFrameAtTime(
                    timeMs.coerceAtLeast(0) * 1_000,
                    MediaMetadataRetriever.OPTION_CLOSEST
                ) ?: error("A full-resolution frame could not be decoded")
            } finally {
                retriever.release()
            }
            try {
                val name = timestampName("AlphaPics_Frame", "jpg")
                saveBitmap(context, bitmap, name).map { (uri, bytes) ->
                    LocalVideoOutput(uri, name, "image/jpeg", bytes, 0, bitmap.width, bitmap.height)
                }
            } finally {
                bitmap.recycle()
            }
        } catch (outOfMemory: OutOfMemoryError) {
            Result.failure(IllegalStateException("This video frame is too large to decode safely.", outOfMemory))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun exportVideo(
        context: Context,
        sourceUri: Uri,
        sourceInfo: VideoSourceInfo,
        settings: LocalVideoSettings,
        onProgress: (Float) -> Unit = {}
    ): Result<LocalVideoOutput> = exportPlan(
        context = context,
        plan = LocalVideoPlanBuilder.build(sourceUri.toString(), sourceInfo, settings),
        outputPrefix = "AlphaPics_Video",
        outputMimeType = "video/mp4",
        extension = "mp4",
        onProgress = onProgress
    )

    suspend fun extractAudio(
        context: Context,
        sourceUri: Uri,
        sourceInfo: VideoSourceInfo,
        settings: LocalVideoSettings,
        onProgress: (Float) -> Unit = {}
    ): Result<LocalVideoOutput> = runCatching {
        LocalVideoPlanBuilder.build(sourceUri.toString(), sourceInfo, settings, extractAudioOnly = true)
    }.fold(
        onSuccess = { plan ->
            exportPlan(context, plan, "AlphaPics_Audio", "audio/mp4", "m4a", onProgress)
        },
        onFailure = { Result.failure(it) }
    )

    suspend fun exportSplit(
        context: Context,
        sourceUri: Uri,
        sourceInfo: VideoSourceInfo,
        settings: LocalVideoSettings,
        onProgress: (Float) -> Unit = {}
    ): List<Result<LocalVideoOutput>> {
        val safe = settings.sanitized(sourceInfo.durationMs)
        return safe.splitIntervals(sourceInfo).mapIndexed { index, interval ->
            coroutineContext.ensureActive()
            val segmentSettings = safe.copy(trimStartMs = interval.startMs, trimEndMs = interval.endMs)
            exportPlan(
                context,
                LocalVideoPlanBuilder.build(sourceUri.toString(), sourceInfo, segmentSettings),
                "AlphaPics_Split_${index + 1}",
                "video/mp4",
                "mp4"
            ) { segmentProgress -> onProgress((index + segmentProgress) / 2f) }
        }
    }

    private suspend fun exportPlan(
        context: Context,
        plan: LocalVideoExportPlan,
        outputPrefix: String,
        outputMimeType: String,
        extension: String,
        onProgress: (Float) -> Unit
    ): Result<LocalVideoOutput> = try {
        onProgress(0f)
        val exportDir = File(context.cacheDir, "local_video_exports")
        withContext(Dispatchers.IO) { check(exportDir.exists() || exportDir.mkdirs()) }
        val temp = File(exportDir, "${System.nanoTime()}.$extension")
        try {
        val exportResult = startTransformer(context, plan, temp) { onProgress(it * 0.9f) }
        coroutineContext.ensureActive()
        require(temp.isFile && temp.length() > 0) { "Video encoder produced no output" }
        if (!plan.extractAudioOnly) {
            require(exportResult.width > 0 && exportResult.height > 0) { "Exported video dimensions are invalid" }
        }
        onProgress(0.92f)
        val filename = timestampName(outputPrefix, extension)
        val saved = saveFile(context, temp, filename, outputMimeType)
        saved.map { (uri, bytes) ->
            onProgress(1f)
            LocalVideoOutput(
                uri = uri,
                filename = filename,
                mimeType = outputMimeType,
                sizeBytes = bytes,
                durationMs = exportResult.approximateDurationMs.takeIf { it > 0 }
                    ?: (plan.interval.durationMs / plan.speed).roundToLong(),
                width = exportResult.width,
                height = exportResult.height
            )
        }
        } finally {
            withContext(NonCancellable + Dispatchers.IO) { temp.delete() }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }

    private suspend fun startTransformer(
        context: Context,
        plan: LocalVideoExportPlan,
        output: File,
        onProgress: (Float) -> Unit
    ): ExportResult {
        val edited = withContext(Dispatchers.Default) { buildEditedMediaItem(context, plan) }
        var activeTransformer: Transformer? = null
        try {
        return withContext(Dispatchers.Main.immediate) { coroutineScope {
        val progressJob = launch {
            val progress = ProgressHolder()
            while (true) {
                val transformer = activeTransformer
                if (transformer?.getProgress(progress) == Transformer.PROGRESS_STATE_AVAILABLE) {
                    onProgress(progress.progress / 100f)
                }
                delay(100)
            }
        }
        try {
        suspendCancellableCoroutine { continuation ->
            lateinit var transformer: Transformer
            val listener = object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    if (continuation.isActive) continuation.resume(exportResult)
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    if (continuation.isActive) continuation.resumeWithException(exportException)
                }
            }
            transformer = Transformer.Builder(context)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .addListener(listener)
                .build()
            activeTransformer = transformer

            val musicUri = plan.settings.musicUri
            if (!plan.extractAudioOnly && musicUri != null) {
                val videoSequence = EditedMediaItemSequence.Builder(listOf(edited)).build()
                val music = EditedMediaItem.Builder(MediaItem.fromUri(musicUri))
                    .setRemoveVideo(true)
                    .setEffects(
                        Effects(
                            listOf(
                                GainProcessor(
                                    DefaultGainProvider.Builder(plan.settings.musicGain).build()
                                )
                            ),
                            emptyList()
                        )
                    )
                    .build()
                val musicSequence = EditedMediaItemSequence.Builder(listOf(music))
                    .setIsLooping(true)
                    .build()
                transformer.start(Composition.Builder(videoSequence, musicSequence).build(), output.absolutePath)
            } else {
                transformer.start(edited, output.absolutePath)
            }
        }
        } finally { progressJob.cancel() }
        } }
        } finally {
            // Stop the encoder synchronously on its looper before its temporary file is deleted.
            withContext(NonCancellable + Dispatchers.Main.immediate) { activeTransformer?.cancel() }
        }
    }

    private fun buildEditedMediaItem(context: Context, plan: LocalVideoExportPlan): EditedMediaItem {
        val interval = plan.interval
        val mediaItem = MediaItem.Builder()
            .setUri(plan.source)
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(interval.startMs)
                    .setEndPositionMs(interval.endMs)
                    .build()
            )
            .build()
        val builder = EditedMediaItem.Builder(mediaItem)
            .setRemoveAudio(plan.removeAudio)
            .setRemoveVideo(plan.removeVideo)
        if (plan.speed != 1f) {
            val speedProvider = object : SpeedProvider {
                override fun getSpeed(timeUs: Long): Float = plan.speed
                override fun getNextSpeedChangeTimeUs(timeUs: Long): Long = C.TIME_UNSET
            }
            builder.setSpeed(SpeedParameters(speedProvider, true))
        }
        if (!plan.extractAudioOnly) {
            builder.setEffects(Effects(emptyList(), buildVideoEffects(context, plan.settings)))
        }
        return builder.build()
    }

    internal fun buildVideoEffects(context: Context, settings: LocalVideoSettings): List<Effect> {
        val effects = mutableListOf<Effect>()
        if (settings.cropInsetPercent > 0f) {
            val edge = settings.cropInsetPercent / 50f
            effects += Crop(-1f + edge, 1f - edge, -1f + edge, 1f - edge)
        }
        if (settings.rotationDegrees.mod(360) != 0) {
            effects += ScaleAndRotateTransformation.Builder()
                .setRotationDegrees(settings.rotationDegrees.toFloat())
                .build()
        }
        settings.aspectRatio.value?.let { ratio ->
            effects += Presentation.createForAspectRatio(ratio, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP)
        }
        when (settings.filter) {
            VideoFilter.NONE -> Unit
            VideoFilter.MONO -> effects += HslAdjustment.Builder().adjustSaturation(-100f).build()
            VideoFilter.WARM -> effects += RgbAdjustment.Builder()
                .setRedScale(1.08f).setGreenScale(1.01f).setBlueScale(0.90f).build()
            VideoFilter.COOL -> effects += RgbAdjustment.Builder()
                .setRedScale(0.90f).setGreenScale(1.01f).setBlueScale(1.08f).build()
            VideoFilter.CINEMATIC -> {
                effects += Contrast(0.14f)
                effects += HslAdjustment.Builder().adjustSaturation(-8f).build()
                effects += RgbAdjustment.Builder().setRedScale(0.96f).setBlueScale(1.05f).build()
            }
        }
        if (settings.exposure != 0f || settings.saturation != 0f) {
            effects += HslAdjustment.Builder()
                .adjustLightness(settings.exposure * 0.25f)
                .adjustSaturation(settings.saturation)
                .build()
        }
        if (settings.contrast != 0f) effects += Contrast(settings.contrast / 100f)

        val overlays = buildList {
            if (settings.textEnabled && settings.text.isNotBlank()) {
                val text = SpannableString(settings.text).apply {
                    setSpan(ForegroundColorSpan(Color.WHITE), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(AbsoluteSizeSpan(64), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(StyleSpan(android.graphics.Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                val overlaySettings = StaticOverlaySettings.Builder()
                    .setAlphaScale(settings.textOpacity / 100f)
                    .setBackgroundFrameAnchor(0f, -0.72f)
                    .setOverlayFrameAnchor(0f, 0f)
                    .build()
                add(TextOverlay.createStaticTextOverlay(text, overlaySettings))
            }
            val customSticker = settings.stickerUri
            if (customSticker != null) {
                add(BitmapOverlay.createStaticBitmapOverlay(context, customSticker, stickerSettings(settings)))
            } else if (settings.sticker == VideoSticker.BRAND) {
                val resourceUri = Uri.parse("android.resource://${context.packageName}/${R.drawable.alphapics_brand_logo}")
                add(BitmapOverlay.createStaticBitmapOverlay(context, resourceUri, stickerSettings(settings)))
            }
        }
        if (overlays.isNotEmpty()) effects += OverlayEffect(overlays)
        return effects
    }

    private fun stickerSettings(settings: LocalVideoSettings): StaticOverlaySettings =
        StaticOverlaySettings.Builder()
            .setAlphaScale(settings.stickerOpacity / 100f)
            .setBackgroundFrameAnchor(0.72f, 0.72f)
            .setOverlayFrameAnchor(0.5f, 0.5f)
            .setScale(0.32f, 0.32f)
            .build()

    private suspend fun saveFile(
        context: Context,
        source: File,
        filename: String,
        mimeType: String
    ): Result<Pair<Uri, Long>> = withContext(Dispatchers.IO) {
        resultUnlessCancelled {
            val resolver = context.contentResolver
            val collection = if (mimeType.startsWith("audio/")) {
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AlphaPics AI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(collection, values) ?: error("MediaStore output could not be created")
            try {
                coroutineContext.ensureActive()
                resolver.openOutputStream(uri, "w")?.use { output ->
                    source.inputStream().use { input ->
                        copyLocalVideoOutput(input, output)
                    }
                } ?: error("MediaStore output could not be opened")
                coroutineContext.ensureActive()
                val bytes = resolver.openFileDescriptor(uri, "r")?.use { it.statSize }
                    ?.takeIf { it >= 0 } ?: source.length()
                require(bytes > 0) { "Saved media is empty" }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    resolver.update(uri, ContentValues().apply {
                        put(MediaStore.MediaColumns.IS_PENDING, 0)
                    }, null, null)
                }
                uri to bytes
            } catch (cancelled: CancellationException) {
                resolver.delete(uri, null, null)
                throw cancelled
            } catch (error: Exception) {
                resolver.delete(uri, null, null)
                throw error
            }
        }
    }

    private suspend fun saveBitmap(
        context: Context,
        bitmap: Bitmap,
        filename: String
    ): Result<Pair<Uri, Long>> = withContext(Dispatchers.IO) {
        resultUnlessCancelled {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AlphaPics AI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Frame output could not be created")
            try {
                coroutineContext.ensureActive()
                resolver.openOutputStream(uri, "w")?.use { stream ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream))
                } ?: error("Frame output could not be opened")
                coroutineContext.ensureActive()
                val bytes = resolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
                require(bytes > 0) { "Saved frame is empty" }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    resolver.update(uri, ContentValues().apply {
                        put(MediaStore.MediaColumns.IS_PENDING, 0)
                    }, null, null)
                }
                uri to bytes
            } catch (cancelled: CancellationException) {
                resolver.delete(uri, null, null)
                throw cancelled
            } catch (error: Exception) {
                resolver.delete(uri, null, null)
                throw error
            }
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        val projection = arrayOf(MediaStore.MediaColumns.DISPLAY_NAME)
        return context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: uri.lastPathSegment ?: "Video"
    }

    private fun timestampName(prefix: String, extension: String): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        return "${prefix}_$stamp.$extension"
    }

    private inline fun <T> resultUnlessCancelled(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }
}

/** Bounded IO transfer; cancellation is checked on both sides of a potentially blocking read. */
internal suspend fun copyLocalVideoOutput(input: java.io.InputStream, output: java.io.OutputStream) {
    val buffer = ByteArray(64 * 1024)
    while (true) {
        coroutineContext.ensureActive()
        val count = input.read(buffer)
        coroutineContext.ensureActive()
        if (count < 0) break
        output.write(buffer, 0, count)
    }
}
