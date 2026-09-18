package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object EditorBackgroundEngine {

    /** Borrowed inputs; caller owns the returned bitmap unless it is the unchanged source. */
    fun render(
        source: Bitmap,
        mask: PersonSegmentationMask?,
        background: BackgroundAdjustments,
        replacement: Bitmap? = null,
        onProgress: (Float) -> Unit = {},
        checkpoint: () -> Unit = {}
    ): Bitmap {
        val safe = background.sanitized()
        if (safe.isNeutral) return source
        if (safe.requiresPersonMask) requireNotNull(mask) { "Analyze the person before applying a background" }
        if (safe.mode == BackgroundMode.IMAGE) requireNotNull(replacement) { "Choose a replacement background photo" }
        val (width, height) = canvasDimensions(source.width, source.height, safe.format)
        checkpoint()
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        var blurred: Bitmap? = null
        try {
            when (safe.mode) {
                BackgroundMode.IMAGE -> {
                    val photo = requireNotNull(replacement)
                    if (safe.photoBlur > 0f) blurred = blurPhoto(photo, safe.photoBlur, checkpoint)
                    val fill = blurred ?: photo
                    val scale = max(width.toFloat() / fill.width, height.toFloat() / fill.height)
                    val left = (width - fill.width * scale) / 2f
                    val top = (height - fill.height * scale) / 2f
                    Canvas(output).drawBitmap(fill, null, RectF(left, top,
                        left + fill.width * scale, top + fill.height * scale), Paint(Paint.FILTER_BITMAP_FLAG))
                }
                BackgroundMode.TRANSPARENT -> output.eraseColor(Color.TRANSPARENT)
                else -> output.eraseColor(safe.solidColorArgb.toInt())
            }
            val offsetX = (width - source.width) / 2
            val offsetY = (height - source.height) / 2
            val foreground = IntArray(source.width)
            val backdrop = IntArray(source.width)
            for (y in 0 until source.height) {
                checkpoint()
                source.getPixels(foreground, 0, source.width, 0, y, source.width, 1)
                output.getPixels(backdrop, 0, source.width, offsetX, offsetY + y, source.width, 1)
                for (x in foreground.indices) {
                    val alpha = if (!safe.requiresPersonMask) 1f else refinedAlpha(
                        sampleMask(requireNotNull(mask), x, y, source.width, source.height), safe.threshold, safe.edgeSoftness)
                    backdrop[x] = compositePixel(foreground[x], backdrop[x], alpha)
                }
                output.setPixels(backdrop, 0, source.width, offsetX, offsetY + y, source.width, 1)
                if (y % 32 == 0 || y == source.height - 1) onProgress((y + 1f) / source.height)
            }
            checkpoint()
            return output
        } catch (error: Throwable) {
            output.recycle()
            throw error
        } finally { blurred?.recycle() }
    }

    fun canvasDimensions(width: Int, height: Int, format: BackgroundFormat): Pair<Int, Int> {
        require(width > 0 && height > 0) { "Invalid background canvas dimensions" }
        val ratio = format.ratio ?: return width to height
        val outputWidth = max(width.toDouble(), ceil(height * ratio.toDouble())).toLong()
        val outputHeight = max(height.toDouble(), ceil(width / ratio.toDouble())).toLong()
        require(outputHeight <= 96_000_000L && outputWidth <= 96_000_000L / outputHeight) {
            "This canvas would exceed 96 megapixels. Choose a closer format or resize first."
        }
        return outputWidth.toInt() to outputHeight.toInt()
    }

    /** Bounded 512px, separable box blur; three passes approximate a soft photographic blur. */
    private fun blurPhoto(source: Bitmap, strength: Float, checkpoint: () -> Unit): Bitmap {
        val scale = min(1f, 512f / max(source.width, source.height))
        val width = max(1, (source.width * scale).roundToInt())
        val height = max(1, (source.height * scale).roundToInt())
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            Canvas(output).drawBitmap(source, null, RectF(0f, 0f, width.toFloat(), height.toFloat()),
                Paint(Paint.FILTER_BITMAP_FLAG))
            val pixels = IntArray(width * height)
            val scratch = IntArray(pixels.size)
            output.getPixels(pixels, 0, width, 0, 0, width, height)
            val radius = max(1, (min(width, height) * .06f * strength / 100f).roundToInt())
            repeat(3) {
                blurAxis(pixels, scratch, width, height, radius, horizontal = true, checkpoint)
                blurAxis(scratch, pixels, width, height, radius, horizontal = false, checkpoint)
            }
            output.setPixels(pixels, 0, width, 0, 0, width, height)
            checkpoint()
            return output
        } catch (error: Throwable) { output.recycle(); throw error }
    }

    private fun blurAxis(input: IntArray, output: IntArray, width: Int, height: Int,
        radius: Int, horizontal: Boolean, checkpoint: () -> Unit) {
        val lines = if (horizontal) height else width
        val length = if (horizontal) width else height
        val count = radius * 2 + 1
        for (line in 0 until lines) {
            checkpoint()
            fun index(position: Int) = if (horizontal) line * width + position.coerceIn(0, length - 1)
                else position.coerceIn(0, length - 1) * width + line
            var a = 0; var r = 0; var g = 0; var b = 0
            fun accumulate(pixel: Int, sign: Int) {
                val alpha = Color.alpha(pixel)
                a += sign * alpha
                r += sign * Color.red(pixel) * alpha
                g += sign * Color.green(pixel) * alpha
                b += sign * Color.blue(pixel) * alpha
            }
            for (position in -radius..radius) accumulate(input[index(position)], 1)
            for (position in 0 until length) {
                output[index(position)] = if (a == 0) Color.TRANSPARENT else Color.argb(
                    a / count, r / a, g / a, b / a)
                accumulate(input[index(position - radius)], -1)
                accumulate(input[index(position + radius + 1)], 1)
            }
        }
    }

    fun applyInPlace(
        bitmap: Bitmap,
        mask: PersonSegmentationMask,
        background: BackgroundAdjustments,
        replacement: Bitmap? = null,
        onProgress: (Float) -> Unit = {},
        checkpoint: () -> Unit = {}
    ) {
        require(bitmap.isMutable) { "Editor bitmap must be mutable" }
        val safe = background.sanitized()
        if (safe.mode == BackgroundMode.ORIGINAL) {
            onProgress(1f)
            return
        }
        if (safe.mode == BackgroundMode.IMAGE) {
            requireNotNull(replacement) { "Choose a replacement background photo" }
        }
        if (safe.mode == BackgroundMode.TRANSPARENT) {
            bitmap.setHasAlpha(true)
        }

        val row = IntArray(bitmap.width)
        for (y in 0 until bitmap.height) {
            checkpoint()
            bitmap.getPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
            for (x in 0 until bitmap.width) {
                val personAlpha = refinedAlpha(
                    confidence = sampleMask(mask, x, y, bitmap.width, bitmap.height),
                    threshold = safe.threshold,
                    softness = safe.edgeSoftness
                )
                row[x] = when (safe.mode) {
                    BackgroundMode.ORIGINAL -> row[x]
                    BackgroundMode.TRANSPARENT -> transparentPixel(row[x], personAlpha)
                    BackgroundMode.SOLID -> compositePixel(
                        foreground = row[x],
                        background = safe.solidColorArgb.toInt(),
                        personAlpha = personAlpha
                    )
                    BackgroundMode.IMAGE -> compositePixel(
                        foreground = row[x],
                        background = sampleReplacement(requireNotNull(replacement), x, y, bitmap.width, bitmap.height),
                        personAlpha = personAlpha
                    )
                }
            }
            bitmap.setPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
            if (y % 32 == 0 || y == bitmap.height - 1) {
                onProgress((y + 1f) / bitmap.height.toFloat())
            }
        }
    }

    private fun sampleMask(
        mask: PersonSegmentationMask,
        x: Int,
        y: Int,
        outputWidth: Int,
        outputHeight: Int
    ): Float {
        val sourceX = ((x + 0.5f) * mask.width / outputWidth.toFloat() - 0.5f)
            .coerceIn(0f, mask.width - 1f)
        val sourceY = ((y + 0.5f) * mask.height / outputHeight.toFloat() - 0.5f)
            .coerceIn(0f, mask.height - 1f)
        val x0 = floor(sourceX).toInt()
        val y0 = floor(sourceY).toInt()
        val x1 = min(mask.width - 1, x0 + 1)
        val y1 = min(mask.height - 1, y0 + 1)
        val tx = sourceX - x0
        val ty = sourceY - y0
        val top = mask.confidenceAt(x0, y0) * (1f - tx) + mask.confidenceAt(x1, y0) * tx
        val bottom = mask.confidenceAt(x0, y1) * (1f - tx) + mask.confidenceAt(x1, y1) * tx
        return top * (1f - ty) + bottom * ty
    }

    private fun refinedAlpha(confidence: Float, threshold: Float, softness: Float): Float {
        if (softness <= 0.0001f) return if (confidence >= threshold) 1f else 0f
        val lower = threshold - softness
        val upper = threshold + softness
        val t = ((confidence - lower) / max(0.0001f, upper - lower)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun transparentPixel(source: Int, personAlpha: Float): Int = Color.argb(
        (Color.alpha(source) * personAlpha).roundToInt().coerceIn(0, 255),
        Color.red(source),
        Color.green(source),
        Color.blue(source)
    )

    private fun compositePixel(foreground: Int, background: Int, personAlpha: Float): Int {
        val foregroundAlpha = Color.alpha(foreground) / 255f * personAlpha
        val backgroundAlpha = Color.alpha(background) / 255f
        val outputAlpha = foregroundAlpha + backgroundAlpha * (1f - foregroundAlpha)
        if (outputAlpha <= 0f) return Color.TRANSPARENT

        fun channel(foregroundChannel: Int, backgroundChannel: Int): Int =
            ((foregroundChannel * foregroundAlpha +
                backgroundChannel * backgroundAlpha * (1f - foregroundAlpha)) / outputAlpha)
                .roundToInt()
                .coerceIn(0, 255)

        return Color.argb(
            (outputAlpha * 255f).roundToInt().coerceIn(0, 255),
            channel(Color.red(foreground), Color.red(background)),
            channel(Color.green(foreground), Color.green(background)),
            channel(Color.blue(foreground), Color.blue(background))
        )
    }

    private fun sampleReplacement(
        replacement: Bitmap,
        outputX: Int,
        outputY: Int,
        outputWidth: Int,
        outputHeight: Int
    ): Int {
        val scale = max(
            outputWidth / replacement.width.toFloat(),
            outputHeight / replacement.height.toFloat()
        )
        val displayedWidth = replacement.width * scale
        val displayedHeight = replacement.height * scale
        val sourceX = ((outputX + 0.5f + (displayedWidth - outputWidth) / 2f) / scale - 0.5f)
            .roundToInt()
            .coerceIn(0, replacement.width - 1)
        val sourceY = ((outputY + 0.5f + (displayedHeight - outputHeight) / 2f) / scale - 0.5f)
            .roundToInt()
            .coerceIn(0, replacement.height - 1)
        return replacement.getPixel(sourceX, sourceY)
    }
}
