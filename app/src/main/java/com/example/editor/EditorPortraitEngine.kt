package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Deterministic portrait renderer driven only by the visible manual face frame.
 * Detection is separate; explicit manual 2D reshape and makeup run only when selected.
 */
object EditorPortraitEngine {

    fun applyInPlace(
        bitmap: Bitmap,
        portrait: PortraitAdjustments,
        onProgress: (Float) -> Unit = {},
        checkpoint: () -> Unit = {}
    ) {
        require(bitmap.isMutable) { "Editor bitmap must be mutable" }
        val safe = portrait.sanitized()
        if (safe.isNeutral) {
            onProgress(1f)
            return
        }

        EditorPortraitFoundation.applyInPlace(bitmap, safe, checkpoint)
        val hasVisibleEffect = safe.skinSmooth != 0f || safe.faceBrightness != 0f ||
            safe.eyeBrightness != 0f || safe.teethBrightness != 0f || safe.faceTone != 0f ||
            safe.portraitBlur != 0f
        if (!hasVisibleEffect) {
            onProgress(1f)
            return
        }

        val source = bitmap.copy(Bitmap.Config.ARGB_8888, false)
            ?: throw IllegalStateException("Unable to allocate portrait render source")
        try {
            val sampler = RowSampler(source)
            val outputRow = IntArray(bitmap.width)
            val blurRadius = (1f + safe.portraitBlur / 100f * 5f).roundToInt().coerceIn(1, 6)
            val smoothRadius = (1f + safe.skinSmooth / 100f * 3f).roundToInt().coerceIn(1, 4)

            for (y in 0 until bitmap.height) {
                if (y % CHECKPOINT_ROWS == 0) checkpoint()
                for (x in 0 until bitmap.width) {
                    val original = sampler.pixel(x, y)
                    val nx = (x + 0.5f) / bitmap.width.toFloat()
                    val ny = (y + 0.5f) / bitmap.height.toFloat()
                    val regions = regionsAt(nx, ny, safe.frame)
                    var result = original

                    if (safe.portraitBlur > 0f && regions.background > 0f) {
                        val blurred = sampledAverage(sampler, x, y, blurRadius)
                        val amount = regions.background * (safe.portraitBlur / 100f) * 0.88f
                        result = mixRgbPreserveAlpha(result, blurred, amount)
                    }

                    if (safe.skinSmooth > 0f && regions.skin > 0f) {
                        val smoothed = sampledAverage(sampler, x, y, smoothRadius)
                        val difference = colorDifference(original, smoothed)
                        val edgeProtection = (1f - difference / 260f).coerceIn(0.12f, 1f)
                        val amount = regions.skin * edgeProtection * (safe.skinSmooth / 100f) * 0.58f
                        result = mixRgbPreserveAlpha(result, smoothed, amount)
                    }

                    if (regions.face > 0f) {
                        if (safe.faceBrightness != 0f) {
                            result = adjustLight(
                                result,
                                safe.faceBrightness / 50f * 0.18f * regions.face
                            )
                        }
                        if (safe.faceTone != 0f) {
                            result = adjustTone(result, safe.faceTone / 100f * regions.face)
                        }
                    }

                    if (safe.eyeBrightness > 0f && regions.eyes > 0f) {
                        result = adjustLight(
                            result,
                            safe.eyeBrightness / 100f * 0.24f * regions.eyes
                        )
                    }

                    if (safe.teethBrightness > 0f && regions.mouth > 0f && isLikelyTooth(original)) {
                        val amount = safe.teethBrightness / 100f * 0.30f * regions.mouth
                        result = whitenNeutral(result, amount)
                    }

                    outputRow[x] = result
                }
                bitmap.setPixels(outputRow, 0, bitmap.width, 0, y, bitmap.width, 1)
                if (y % CHECKPOINT_ROWS == 0 || y == bitmap.height - 1) {
                    onProgress((y + 1f) / bitmap.height.toFloat())
                }
            }
            checkpoint()
            onProgress(1f)
        } finally {
            source.recycle()
        }
    }

    private fun regionsAt(nx: Float, ny: Float, frame: PortraitFrame): PortraitRegions {
        val faceDistance = ellipseDistance(
            nx,
            ny,
            frame.centerX,
            frame.centerY,
            frame.width / 2f,
            frame.height / 2f
        )
        val face = 1f - smoothStep(0.80f, 1f, faceDistance)
        val background = smoothStep(0.76f, 1.24f, faceDistance)
        val eyeY = frame.centerY - frame.height * 0.12f
        val leftEye = ellipseMask(
            nx,
            ny,
            frame.centerX - frame.width * 0.22f,
            eyeY,
            frame.width * 0.11f,
            frame.height * 0.065f
        )
        val rightEye = ellipseMask(
            nx,
            ny,
            frame.centerX + frame.width * 0.22f,
            eyeY,
            frame.width * 0.11f,
            frame.height * 0.065f
        )
        val eyes = max(leftEye, rightEye) * face
        val mouth = ellipseMask(
            nx,
            ny,
            frame.centerX,
            frame.centerY + frame.height * 0.22f,
            frame.width * 0.18f,
            frame.height * 0.075f
        ) * face
        val skin = face * (1f - max(eyes, mouth))
        return PortraitRegions(face, skin, eyes, mouth, background)
    }

    private fun ellipseMask(
        x: Float,
        y: Float,
        centerX: Float,
        centerY: Float,
        radiusX: Float,
        radiusY: Float
    ): Float = 1f - smoothStep(
        0.58f,
        1f,
        ellipseDistance(x, y, centerX, centerY, radiusX, radiusY)
    )

    private fun ellipseDistance(
        x: Float,
        y: Float,
        centerX: Float,
        centerY: Float,
        radiusX: Float,
        radiusY: Float
    ): Float {
        val dx = (x - centerX) / radiusX.coerceAtLeast(0.0001f)
        val dy = (y - centerY) / radiusY.coerceAtLeast(0.0001f)
        return sqrt(dx * dx + dy * dy)
    }

    private fun sampledAverage(sampler: RowSampler, x: Int, y: Int, radius: Int): Int {
        val near = max(1, radius / 2)
        val samples = intArrayOf(
            sampler.pixel(x, y),
            sampler.pixel(x - radius, y),
            sampler.pixel(x + radius, y),
            sampler.pixel(x, y - radius),
            sampler.pixel(x, y + radius),
            sampler.pixel(x - near, y),
            sampler.pixel(x + near, y),
            sampler.pixel(x, y - near),
            sampler.pixel(x, y + near)
        )
        var alpha = 0f
        var red = 0f
        var green = 0f
        var blue = 0f
        samples.forEach { color ->
            val a = Color.alpha(color) / 255f
            alpha += a
            red += Color.red(color) * a
            green += Color.green(color) * a
            blue += Color.blue(color) * a
        }
        val count = samples.size.toFloat()
        val outAlpha = (alpha / count * 255f).roundToInt().coerceIn(0, 255)
        if (alpha <= 0.0001f) return Color.argb(outAlpha, 0, 0, 0)
        return Color.argb(
            outAlpha,
            (red / alpha).roundToInt().coerceIn(0, 255),
            (green / alpha).roundToInt().coerceIn(0, 255),
            (blue / alpha).roundToInt().coerceIn(0, 255)
        )
    }

    private fun colorDifference(first: Int, second: Int): Float =
        abs(Color.red(first) - Color.red(second)).toFloat() +
            abs(Color.green(first) - Color.green(second)).toFloat() +
            abs(Color.blue(first) - Color.blue(second)).toFloat()

    private fun adjustLight(color: Int, amount: Float): Int {
        val safeAmount = amount.coerceIn(-0.35f, 0.35f)
        fun channel(value: Int): Int = if (safeAmount >= 0f) {
            (value + (255 - value) * safeAmount).roundToInt().coerceIn(0, 255)
        } else {
            (value * (1f + safeAmount)).roundToInt().coerceIn(0, 255)
        }
        return Color.argb(
            Color.alpha(color),
            channel(Color.red(color)),
            channel(Color.green(color)),
            channel(Color.blue(color))
        )
    }

    private fun adjustTone(color: Int, amount: Float): Int {
        val safe = amount.coerceIn(-1f, 1f)
        val redShift = 14f * safe
        val greenShift = 3f * safe
        val blueShift = -11f * safe
        return Color.argb(
            Color.alpha(color),
            (Color.red(color) + redShift).roundToInt().coerceIn(0, 255),
            (Color.green(color) + greenShift).roundToInt().coerceIn(0, 255),
            (Color.blue(color) + blueShift).roundToInt().coerceIn(0, 255)
        )
    }

    private fun isLikelyTooth(color: Int): Boolean {
        val red = Color.red(color).toFloat()
        val green = Color.green(color).toFloat()
        val blue = Color.blue(color).toFloat()
        val maximum = max(red, max(green, blue))
        val minimum = min(red, min(green, blue))
        val saturation = if (maximum <= 0f) 0f else (maximum - minimum) / maximum
        val luma = (red * 0.2126f + green * 0.7152f + blue * 0.0722f) / 255f
        return saturation <= 0.30f && luma >= 0.34f
    }

    private fun whitenNeutral(color: Int, amount: Float): Int {
        val safe = amount.coerceIn(0f, 0.35f)
        val lightened = adjustLight(color, safe)
        val average = (Color.red(lightened) + Color.green(lightened) + Color.blue(lightened)) / 3f
        fun neutralize(value: Int): Int =
            (value + (average - value) * safe * 0.46f).roundToInt().coerceIn(0, 255)
        return Color.argb(
            Color.alpha(color),
            neutralize(Color.red(lightened)),
            neutralize(Color.green(lightened)),
            neutralize(Color.blue(lightened))
        )
    }

    private fun mixRgbPreserveAlpha(first: Int, second: Int, amount: Float): Int {
        val safe = amount.coerceIn(0f, 1f)
        fun mix(start: Int, end: Int): Int =
            (start + (end - start) * safe).roundToInt().coerceIn(0, 255)
        return Color.argb(
            Color.alpha(first),
            mix(Color.red(first), Color.red(second)),
            mix(Color.green(first), Color.green(second)),
            mix(Color.blue(first), Color.blue(second))
        )
    }

    private fun smoothStep(edge0: Float, edge1: Float, value: Float): Float {
        val t = ((value - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private data class PortraitRegions(
        val face: Float,
        val skin: Float,
        val eyes: Float,
        val mouth: Float,
        val background: Float
    )

    private class RowSampler(private val bitmap: Bitmap) {
        private val rows = object : LinkedHashMap<Int, IntArray>(ROW_CACHE_SIZE, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, IntArray>?): Boolean =
                size > ROW_CACHE_SIZE
        }

        fun pixel(x: Int, y: Int): Int {
            val safeX = x.coerceIn(0, bitmap.width - 1)
            val safeY = y.coerceIn(0, bitmap.height - 1)
            val row = rows.getOrPut(safeY) {
                IntArray(bitmap.width).also {
                    bitmap.getPixels(it, 0, bitmap.width, 0, safeY, bitmap.width, 1)
                }
            }
            return row[safeX]
        }
    }

    private const val CHECKPOINT_ROWS = 16
    private const val ROW_CACHE_SIZE = 20
}
