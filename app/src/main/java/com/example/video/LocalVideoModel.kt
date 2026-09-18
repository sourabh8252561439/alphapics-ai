package com.example.video

import android.net.Uri
import kotlin.math.roundToInt

enum class LocalVideoTool(val label: String) {
    TRIM("Trim"),
    SPLIT("Split"),
    CROP("Crop"),
    ROTATE("Rotate"),
    ASPECT("Aspect"),
    SPEED("Speed"),
    MUTE("Mute"),
    AUDIO("Audio"),
    MUSIC("Music"),
    TEXT("Text"),
    STICKERS("Stickers"),
    TRANSITIONS("Transitions"),
    FILTERS("Filters"),
    COLOR("Color"),
    FRAME("Frame"),
    GIF("GIF")
}

enum class LocalVideoCapability(
    val tool: LocalVideoTool,
    val supported: Boolean = true,
    val supportsCrossfade: Boolean = false,
    val limitation: String? = null
) {
    TRIM(LocalVideoTool.TRIM),
    SPLIT(LocalVideoTool.SPLIT),
    CROP(LocalVideoTool.CROP),
    ROTATE(LocalVideoTool.ROTATE),
    ASPECT(LocalVideoTool.ASPECT),
    SPEED(LocalVideoTool.SPEED),
    MUTE(LocalVideoTool.MUTE),
    AUDIO(LocalVideoTool.AUDIO),
    MUSIC(LocalVideoTool.MUSIC),
    TEXT(LocalVideoTool.TEXT),
    STICKERS(LocalVideoTool.STICKERS),
    TRANSITIONS(
        LocalVideoTool.TRANSITIONS,
        limitation = "Hard cuts are supported. Crossfade is unavailable in Media3 Composition."
    ),
    FILTERS(LocalVideoTool.FILTERS),
    COLOR(LocalVideoTool.COLOR),
    FRAME(LocalVideoTool.FRAME),
    GIF(
        LocalVideoTool.GIF,
        supported = false,
        limitation = "Animated GIF export is unavailable in the audited Android media stack."
    )
}

enum class VideoAspectRatio(val label: String, val width: Int, val height: Int) {
    ORIGINAL("Original", 0, 0),
    SQUARE("1:1", 1, 1),
    PORTRAIT("4:5", 4, 5),
    LANDSCAPE("16:9", 16, 9),
    STORY("9:16", 9, 16);

    val value: Float? get() = if (width == 0 || height == 0) null else width / height.toFloat()
}

enum class VideoFilter(val label: String) {
    NONE("Original"),
    MONO("Mono"),
    WARM("Warm"),
    COOL("Cool"),
    CINEMATIC("Cinema")
}

enum class VideoSticker(val label: String) {
    NONE("None"),
    BRAND("AlphaPics mark")
}

data class VideoSourceInfo(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val rotationDegrees: Int = 0,
    val hasAudio: Boolean = true,
    val displayName: String = "Video"
) {
    init {
        require(durationMs >= 2) { "Video duration must be at least 2 ms" }
        require(width > 0 && height > 0) { "Video dimensions must be positive" }
    }

    val displayWidth: Int get() = if (rotationDegrees.mod(180) == 0) width else height
    val displayHeight: Int get() = if (rotationDegrees.mod(180) == 0) height else width
}

data class VideoInterval(val startMs: Long, val endMs: Long) {
    init {
        require(startMs >= 0 && endMs > startMs) { "Video interval must be positive" }
    }

    val durationMs: Long get() = endMs - startMs
}

data class LocalVideoSettings(
    val trimStartMs: Long = 0,
    val trimEndMs: Long = Long.MAX_VALUE,
    val splitAtMs: Long = 1,
    val cropInsetPercent: Float = 0f,
    val rotationDegrees: Int = 0,
    val aspectRatio: VideoAspectRatio = VideoAspectRatio.ORIGINAL,
    val speed: Float = 1f,
    val muted: Boolean = false,
    val musicUri: Uri? = null,
    val musicVolume: Float = 35f,
    val textEnabled: Boolean = false,
    val text: String = "AlphaPics",
    val textOpacity: Float = 100f,
    val sticker: VideoSticker = VideoSticker.NONE,
    val stickerUri: Uri? = null,
    val stickerOpacity: Float = 100f,
    val filter: VideoFilter = VideoFilter.NONE,
    val exposure: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f
) {
    fun sanitized(durationMs: Long): LocalVideoSettings {
        require(durationMs > 0) { "Video duration must be positive" }
        val start = trimStartMs.coerceIn(0, durationMs - 1)
        val end = trimEndMs.coerceIn(start + 1, durationMs)
        val split = if (end - start >= 2) {
            splitAtMs.coerceIn(start + 1, end - 1)
        } else {
            start
        }
        return copy(
            trimStartMs = start,
            trimEndMs = end,
            splitAtMs = split,
            cropInsetPercent = cropInsetPercent.coerceIn(0f, 45f),
            rotationDegrees = rotationDegrees.mod(360),
            speed = speed.coerceIn(0.25f, 4f),
            musicVolume = musicVolume.coerceIn(0f, 100f),
            text = text.take(80),
            textOpacity = textOpacity.coerceIn(0f, 100f),
            stickerOpacity = stickerOpacity.coerceIn(0f, 100f),
            exposure = exposure.coerceIn(-100f, 100f),
            contrast = contrast.coerceIn(-100f, 100f),
            saturation = saturation.coerceIn(-100f, 100f)
        )
    }

    fun trimInterval(source: VideoSourceInfo): VideoInterval = sanitized(source.durationMs).run {
        VideoInterval(trimStartMs, trimEndMs)
    }

    fun splitIntervals(source: VideoSourceInfo): List<VideoInterval> {
        val safe = sanitized(source.durationMs)
        require(safe.trimEndMs - safe.trimStartMs >= 2) { "Trimmed video is too short to split" }
        return listOf(
            VideoInterval(safe.trimStartMs, safe.splitAtMs),
            VideoInterval(safe.splitAtMs, safe.trimEndMs)
        )
    }

    val hasVisualEffects: Boolean
        get() = cropInsetPercent > 0f || rotationDegrees.mod(360) != 0 ||
            aspectRatio != VideoAspectRatio.ORIGINAL || filter != VideoFilter.NONE ||
            exposure != 0f || contrast != 0f || saturation != 0f || textEnabled ||
            sticker != VideoSticker.NONE

    val effectiveSpeedPercent: Int get() = (speed * 100f).roundToInt()

    /** Only these fields invalidate the GPU effect graph; audio/transport never does. */
    fun visualPreviewSettings(): LocalVideoSettings = copy(
        trimStartMs = 0, trimEndMs = Long.MAX_VALUE, splitAtMs = 1,
        speed = 1f, muted = false, musicUri = null, musicVolume = 35f
    )

    val musicGain: Float get() = musicVolume.coerceIn(0f, 100f) / 100f

    /** Music is a normal-speed looping track on the exported (trimmed/speed-adjusted) timeline. */
    fun musicPositionMs(videoPositionMs: Long, musicDurationMs: Long): Long {
        val outputTime = ((videoPositionMs - trimStartMs).coerceAtLeast(0) /
            speed.coerceIn(0.25f, 4f).toDouble()).toLong()
        return if (musicDurationMs > 0) outputTime % musicDurationMs else outputTime
    }
}

enum class VideoEffectType { CROP, ROTATE, ASPECT, FILTER, COLOR, OVERLAY }

data class LocalVideoExportPlan(
    val source: String,
    val sourceInfo: VideoSourceInfo,
    val interval: VideoInterval,
    val speed: Float,
    val removeAudio: Boolean,
    val removeVideo: Boolean,
    val extractAudioOnly: Boolean,
    val aspectRatio: VideoAspectRatio,
    val visualEffects: Set<VideoEffectType>,
    val settings: LocalVideoSettings
)

object LocalVideoPlanBuilder {
    fun build(
        source: String,
        sourceInfo: VideoSourceInfo,
        settings: LocalVideoSettings,
        extractAudioOnly: Boolean = false
    ): LocalVideoExportPlan {
        require(!extractAudioOnly || sourceInfo.hasAudio) { "This video has no audio track to extract" }
        val safe = settings.sanitized(sourceInfo.durationMs)
        val effects = buildSet {
            if (safe.cropInsetPercent > 0f) add(VideoEffectType.CROP)
            if (safe.rotationDegrees.mod(360) != 0) add(VideoEffectType.ROTATE)
            if (safe.aspectRatio != VideoAspectRatio.ORIGINAL) add(VideoEffectType.ASPECT)
            if (safe.filter != VideoFilter.NONE) add(VideoEffectType.FILTER)
            if (safe.exposure != 0f || safe.contrast != 0f || safe.saturation != 0f) {
                add(VideoEffectType.COLOR)
            }
            if (safe.textEnabled || safe.sticker != VideoSticker.NONE || safe.stickerUri != null) {
                add(VideoEffectType.OVERLAY)
            }
        }
        return LocalVideoExportPlan(
            source = source,
            sourceInfo = sourceInfo,
            interval = safe.trimInterval(sourceInfo),
            speed = safe.speed,
            removeAudio = if (extractAudioOnly) false else safe.muted,
            removeVideo = extractAudioOnly,
            extractAudioOnly = extractAudioOnly,
            aspectRatio = safe.aspectRatio,
            visualEffects = effects,
            settings = safe
        )
    }
}

class LocalVideoHistory(
    initialSettings: LocalVideoSettings,
    private val capacity: Int = 40
) {
    private data class Entry(val settings: LocalVideoSettings, val label: String)

    private val undoStack = ArrayDeque<Entry>()
    private val redoStack = ArrayDeque<Entry>()
    private var gestureStart: LocalVideoSettings? = null

    var settings: LocalVideoSettings = initialSettings
        private set

    val undoCount: Int get() = undoStack.size
    val redoCount: Int get() = redoStack.size
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun beginGesture() {
        if (gestureStart == null) gestureStart = settings
    }

    fun updateWorking(change: LocalVideoSettings.() -> LocalVideoSettings) {
        settings = settings.change()
    }

    fun endGesture(label: String) {
        val before = gestureStart ?: return
        gestureStart = null
        if (before != settings) push(before, label)
    }

    fun commit(label: String, change: LocalVideoSettings.() -> LocalVideoSettings) {
        endGesture("Adjustment")
        val before = settings
        settings = settings.change()
        if (before != settings) push(before, label)
    }

    fun undo(): Boolean {
        endGesture("Adjustment")
        val entry = undoStack.removeLastOrNull() ?: return false
        redoStack.addLast(Entry(settings, entry.label))
        settings = entry.settings
        return true
    }

    fun redo(): Boolean {
        endGesture("Adjustment")
        val entry = redoStack.removeLastOrNull() ?: return false
        undoStack.addLast(Entry(settings, entry.label))
        settings = entry.settings
        return true
    }

    fun reset(next: LocalVideoSettings) {
        settings = next
        gestureStart = null
        undoStack.clear()
        redoStack.clear()
    }

    private fun push(before: LocalVideoSettings, label: String) {
        undoStack.addLast(Entry(before, label))
        while (undoStack.size > capacity) undoStack.removeFirst()
        redoStack.clear()
    }
}
