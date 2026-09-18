package com.example.batchstudio

import android.net.Uri
import com.example.batch.MAX_BATCH_ITEMS
import com.example.editor.ExportFormat
import com.example.editor.WatermarkAnchor
import com.example.photo.MAX_UTILITY_DIMENSION
import com.example.photo.MAX_UTILITY_PIXELS
import kotlin.math.min
import kotlin.math.roundToInt

enum class BatchStudioTool(val label: String) {
    RESIZE("Resize"),
    CONVERT("Convert"),
    WATERMARK("Watermark"),
    LOGO("Logo"),
    PADDING("Padding"),
    PRESET("Preset"),
    CROP("Crop"),
    CANVAS("Canvas"),
    BACKGROUND("Background"),
    TEXT("Text")
}

enum class BatchStudioMode { BATCH, PRODUCT }

enum class BatchResizeMode { NONE, DIMENSIONS, PERCENTAGE }

enum class BatchOutputFormat(val label: String, val exportFormat: ExportFormat?) {
    KEEP("Keep type", null),
    JPEG("JPEG", ExportFormat.JPEG),
    PNG("PNG", ExportFormat.PNG),
    WEBP("WebP", ExportFormat.WEBP);

    fun resolve(sourceMimeType: String?): ExportFormat = exportFormat ?: when (sourceMimeType) {
        "image/png" -> ExportFormat.PNG
        "image/webp" -> ExportFormat.WEBP
        else -> ExportFormat.JPEG
    }
}

enum class BatchPlacement(val label: String) {
    TOP_LEFT("Top left"),
    TOP_RIGHT("Top right"),
    CENTER("Center"),
    BOTTOM_LEFT("Bottom left"),
    BOTTOM_RIGHT("Bottom right");

    fun asWatermarkAnchor(): WatermarkAnchor = when (this) {
        TOP_LEFT -> WatermarkAnchor.TOP_LEFT
        TOP_RIGHT -> WatermarkAnchor.TOP_RIGHT
        CENTER -> WatermarkAnchor.CENTER
        BOTTOM_LEFT -> WatermarkAnchor.BOTTOM_LEFT
        BOTTOM_RIGHT -> WatermarkAnchor.BOTTOM_RIGHT
    }
}

enum class ProductRatio(val label: String, val width: Int, val height: Int) {
    ORIGINAL("Original", 0, 0),
    SQUARE("1:1", 1, 1),
    PORTRAIT("4:5", 4, 5),
    STORY("9:16", 9, 16),
    LANDSCAPE("16:9", 16, 9),
    MARKETPLACE("Marketplace", 1, 1),
    ETSY("Etsy 4:3", 4, 3),
    CLASSIC("3:4", 3, 4);

    val value: Float? get() = if (width == 0 || height == 0) null else width / height.toFloat()
}

enum class ProductBackgroundMode(val label: String) {
    ORIGINAL("Original"),
    TRANSPARENT("Transparent"),
    SOLID("Solid"),
    IMAGE("Photo")
}

data class BatchStudioSettings(
    val resizeMode: BatchResizeMode = BatchResizeMode.NONE,
    val targetWidth: Int = 2048,
    val targetHeight: Int = 2048,
    val percentage: Float = 100f,
    val maintainAspectRatio: Boolean = true,
    val outputFormat: BatchOutputFormat = BatchOutputFormat.KEEP,
    val quality: Int = 94,
    val watermarkEnabled: Boolean = false,
    val watermarkText: String = "AlphaPics AI",
    val watermarkPlacement: BatchPlacement = BatchPlacement.BOTTOM_RIGHT,
    val watermarkScale: Float = 4f,
    val watermarkOpacity: Float = 55f,
    val logoEnabled: Boolean = false,
    val logoUri: Uri? = null,
    val logoPlacement: BatchPlacement = BatchPlacement.BOTTOM_RIGHT,
    val logoScale: Float = 18f,
    val logoOpacity: Float = 85f,
    val paddingEnabled: Boolean = false,
    val paddingPercent: Float = 8f,
    val paddingColorArgb: Long = 0xFF050814,
    val alignment: BatchPlacement = BatchPlacement.CENTER,
    val presetEnabled: Boolean = false,
    val presetId: String = "natural",
    val presetIntensity: Float = 100f,
    val cropRatio: ProductRatio = ProductRatio.ORIGINAL,
    val cropPlacement: BatchPlacement = BatchPlacement.CENTER,
    val canvasEnabled: Boolean = false,
    val canvasRatio: ProductRatio = ProductRatio.SQUARE,
    val productBackgroundMode: ProductBackgroundMode = ProductBackgroundMode.ORIGINAL,
    val productBackgroundUri: Uri? = null,
    val backgroundThreshold: Float = 50f,
    val backgroundSoftness: Float = 12f,
    val productTextEnabled: Boolean = false,
    val productText: String = "New collection",
    val productTextPlacement: BatchPlacement = BatchPlacement.TOP_LEFT,
    val productTextScale: Float = 5f,
    val productTextOpacity: Float = 100f
) {
    fun sanitized(): BatchStudioSettings = copy(
        targetWidth = targetWidth.coerceIn(1, MAX_UTILITY_DIMENSION),
        targetHeight = targetHeight.coerceIn(1, MAX_UTILITY_DIMENSION),
        percentage = percentage.coerceIn(1f, 400f),
        quality = quality.coerceIn(40, 100),
        watermarkText = watermarkText.take(80),
        watermarkScale = watermarkScale.coerceIn(1.5f, 12f),
        watermarkOpacity = watermarkOpacity.coerceIn(0f, 100f),
        logoScale = logoScale.coerceIn(5f, 50f),
        logoOpacity = logoOpacity.coerceIn(0f, 100f),
        paddingPercent = paddingPercent.coerceIn(0f, 50f),
        presetIntensity = presetIntensity.coerceIn(0f, 100f),
        backgroundThreshold = backgroundThreshold.coerceIn(15f, 85f),
        backgroundSoftness = backgroundSoftness.coerceIn(0f, 35f),
        productText = productText.take(80),
        productTextScale = productTextScale.coerceIn(1.5f, 12f),
        productTextOpacity = productTextOpacity.coerceIn(0f, 100f)
    )

    fun resolveCropDimensions(sourceWidth: Int, sourceHeight: Int): Pair<Int, Int> {
        require(sourceWidth > 0 && sourceHeight > 0) { "Source dimensions are invalid" }
        val ratio = cropRatio.value ?: return sourceWidth to sourceHeight
        val sourceRatio = sourceWidth / sourceHeight.toFloat()
        return if (sourceRatio > ratio) {
            (sourceHeight * ratio).roundToInt().coerceAtLeast(1) to sourceHeight
        } else {
            sourceWidth to (sourceWidth / ratio).roundToInt().coerceAtLeast(1)
        }
    }

    fun resolveContentDimensions(sourceWidth: Int, sourceHeight: Int): Pair<Int, Int> {
        require(sourceWidth > 0 && sourceHeight > 0) { "Source dimensions are invalid" }
        val safe = sanitized()
        val resolved = when (safe.resizeMode) {
            BatchResizeMode.NONE -> sourceWidth to sourceHeight
            BatchResizeMode.PERCENTAGE -> {
                val scale = safe.percentage / 100f
                (sourceWidth * scale).roundToInt().coerceAtLeast(1) to
                    (sourceHeight * scale).roundToInt().coerceAtLeast(1)
            }
            BatchResizeMode.DIMENSIONS -> if (safe.maintainAspectRatio) {
                val scale = min(
                    safe.targetWidth.toFloat() / sourceWidth,
                    safe.targetHeight.toFloat() / sourceHeight
                )
                (sourceWidth * scale).roundToInt().coerceAtLeast(1) to
                    (sourceHeight * scale).roundToInt().coerceAtLeast(1)
            } else {
                safe.targetWidth to safe.targetHeight
            }
        }
        validateBatchStudioDimensions(resolved.first, resolved.second)
        return resolved
    }

    fun resolveOutputDimensions(contentWidth: Int, contentHeight: Int): Pair<Int, Int> {
        val canvasDimensions = resolveCanvasDimensions(contentWidth, contentHeight)
        if (!paddingEnabled || paddingPercent <= 0f) return canvasDimensions
        val factor = 1f + sanitized().paddingPercent / 50f
        val width = (canvasDimensions.first * factor).roundToInt().coerceAtLeast(canvasDimensions.first)
        val height = (canvasDimensions.second * factor).roundToInt().coerceAtLeast(canvasDimensions.second)
        validateBatchStudioDimensions(width, height)
        return width to height
    }

    fun resolveCanvasDimensions(contentWidth: Int, contentHeight: Int): Pair<Int, Int> {
        if (!canvasEnabled) return contentWidth to contentHeight
        val ratio = canvasRatio.value ?: return contentWidth to contentHeight
        val contentRatio = contentWidth / contentHeight.toFloat()
        val resolved = if (contentRatio > ratio) {
            contentWidth to (contentWidth / ratio).roundToInt().coerceAtLeast(contentHeight)
        } else {
            (contentHeight * ratio).roundToInt().coerceAtLeast(contentWidth) to contentHeight
        }
        validateBatchStudioDimensions(resolved.first, resolved.second)
        return resolved
    }

    val hasVisibleOperation: Boolean
        get() = resizeMode != BatchResizeMode.NONE ||
            outputFormat != BatchOutputFormat.KEEP ||
            watermarkEnabled || logoEnabled || paddingEnabled || presetEnabled ||
            cropRatio != ProductRatio.ORIGINAL || canvasEnabled ||
            productBackgroundMode != ProductBackgroundMode.ORIGINAL || productTextEnabled
}

enum class BatchStudioItemStatus {
    QUEUED,
    PROCESSING,
    SUCCEEDED,
    FAILED,
    CANCELLED
}

data class BatchStudioOutput(
    val uri: Uri,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val mimeType: String,
    val filename: String
)

data class BatchStudioItem(
    val id: String,
    val uri: Uri,
    val displayName: String,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val sizeBytes: Long?,
    val status: BatchStudioItemStatus = BatchStudioItemStatus.QUEUED,
    val progress: Float = 0f,
    val output: BatchStudioOutput? = null,
    val errorMessage: String? = null
)

data class BatchStudioSummary(
    val total: Int,
    val succeeded: Int,
    val failed: Int,
    val cancelled: Int
) {
    val completed: Int get() = succeeded + failed + cancelled

    companion object {
        fun from(items: List<BatchStudioItem>): BatchStudioSummary = BatchStudioSummary(
            total = items.size.coerceAtMost(MAX_BATCH_ITEMS),
            succeeded = items.count { it.status == BatchStudioItemStatus.SUCCEEDED },
            failed = items.count { it.status == BatchStudioItemStatus.FAILED },
            cancelled = items.count { it.status == BatchStudioItemStatus.CANCELLED }
        )
    }
}

fun validateBatchStudioDimensions(width: Int, height: Int) {
    require(width in 1..MAX_UTILITY_DIMENSION && height in 1..MAX_UTILITY_DIMENSION) {
        "Batch output must be between 1 and $MAX_UTILITY_DIMENSION pixels per side"
    }
    require(width.toLong() * height <= MAX_UTILITY_PIXELS) {
        "Batch output exceeds the safe 64-megapixel limit"
    }
}
