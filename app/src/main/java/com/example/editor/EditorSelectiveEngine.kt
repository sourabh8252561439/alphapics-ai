package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import java.util.LinkedHashMap
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Deterministic renderer for reusable selective-adjustment masks. Every layer resolves the same
 * coverage and applies the same bundle for both the interactive preview and full-resolution export,
 * so the preview is an honest proxy for the saved pixels. All work is local and offline; the
 * [SelectiveMaskType.SUBJECT]/[SelectiveMaskType.BACKGROUND] layers reuse the bundled person mask
 * and render as no-ops when it is absent rather than inventing a selection.
 */
object EditorSelectiveEngine {

    private const val ROW_CACHE_SIZE = 24
    private const val EXPOSURE_STOPS = 1.15f
    private const val CONTRAST_RANGE = 0.70f
    private const val TEMPERATURE_RANGE = 40f
    private const val SHARPEN_STRENGTH = 1.5f
    private const val LUMA_PIVOT = 127.5f

    fun applyInPlace(
        bitmap: Bitmap,
        selective: SelectiveAdjustments,
        personMask: PersonSegmentationMask? = null,
        onProgress: (Float) -> Unit = {},
        checkpoint: () -> Unit = {}
    ) {
        require(bitmap.isMutable) { "Selective bitmap must be mutable" }
        val personUsable = personMask != null &&
            personMask.coverage() >= PersonSegmentationMask.MIN_PERSON_COVERAGE
        val layers = selective.renderableLayers
            .map(SelectiveAdjustmentLayer::sanitized)
            .filter { it.isRenderable && (!it.requiresPersonMask || personUsable) }
        if (layers.isEmpty()) {
            onProgress(1f)
            return
        }
        layers.forEachIndexed { index, layer ->
            checkpoint()
            applyLayer(bitmap, layer, personMask, checkpoint)
            onProgress((index + 1f) / layers.size.toFloat())
        }
    }

    private fun applyLayer(
        bitmap: Bitmap,
        layer: SelectiveAdjustmentLayer,
        personMask: PersonSegmentationMask?,
        checkpoint: () -> Unit
    ) {
        val width = bitmap.width
        val height = bitmap.height
        val source = bitmap.copy(Bitmap.Config.ARGB_8888, false)
            ?: throw IllegalStateException("Unable to allocate selective mask source")
        try {
            val sampler = BitmapSampler(source, ROW_CACHE_SIZE)
            val coverage = coverageProvider(layer, width, height, personMask)
            // Inversion targets the complement of the covered region, which can span the whole
            // frame, so the un-covered area (e.g. everything outside a brush or radial footprint)
            // must be visited too. Widen to the full image; otherwise inverted pixels outside the
            // provider's local bounds are silently skipped.
            val bounds = if (layer.invert) {
                Bounds(0, 0, width - 1, height - 1)
            } else {
                coverage.bounds
            }
            val adjustments = layer.adjustments
            val exposureMultiplier = 2f.pow(adjustments.exposure / 100f * EXPOSURE_STOPS)
            val contrastFactor = 1f + adjustments.contrast / 100f * CONTRAST_RANGE
            val saturationFactor = (1f + adjustments.saturation / 100f).coerceAtLeast(0f)
            val temperatureShift = adjustments.temperature / 100f * TEMPERATURE_RANGE
            val blurAmount = adjustments.blur / 100f
            val blurRadius = if (blurAmount > 0f) {
                (adjustments.blur / 100f * min(width, height) * 0.06f).toInt().coerceIn(1, 24)
            } else {
                0
            }
            val sharpenAmount = adjustments.sharpen / 100f

            val outputRow = IntArray(width)
            for (y in bounds.top..bounds.bottom) {
                if ((y - bounds.top) % 8 == 0) checkpoint()
                bitmap.getPixels(outputRow, 0, width, 0, y, width, 1)
                for (x in bounds.left..bounds.right) {
                    val base = sampler.pixel(x, y)
                    if (Color.alpha(base) == 0) continue
                    var amount = coverage.coverage(x, y)
                    if (layer.invert) amount = 1f - amount
                    if (amount <= 0.0001f) continue

                    var working = base
                    if (blurRadius > 0) {
                        working = mixRgb(working, averagePixel(sampler, x, y, blurRadius), blurAmount)
                    }
                    if (sharpenAmount > 0f) {
                        working = mixRgb(working, sharpenPixel(sampler, x, y, working), sharpenAmount)
                    }
                    working = applyTone(
                        pixel = working,
                        exposureMultiplier = exposureMultiplier,
                        contrastFactor = contrastFactor,
                        saturationFactor = saturationFactor,
                        temperatureShift = temperatureShift
                    )
                    outputRow[x] = mixRgb(base, working, amount.coerceIn(0f, 1f))
                }
                bitmap.setPixels(outputRow, 0, width, 0, y, width, 1)
            }
        } finally {
            source.recycle()
        }
    }

    private fun applyTone(
        pixel: Int,
        exposureMultiplier: Float,
        contrastFactor: Float,
        saturationFactor: Float,
        temperatureShift: Float
    ): Int {
        var red = Color.red(pixel).toFloat()
        var green = Color.green(pixel).toFloat()
        var blue = Color.blue(pixel).toFloat()

        if (exposureMultiplier != 1f) {
            red *= exposureMultiplier
            green *= exposureMultiplier
            blue *= exposureMultiplier
        }
        if (contrastFactor != 1f) {
            red = (red - LUMA_PIVOT) * contrastFactor + LUMA_PIVOT
            green = (green - LUMA_PIVOT) * contrastFactor + LUMA_PIVOT
            blue = (blue - LUMA_PIVOT) * contrastFactor + LUMA_PIVOT
        }
        if (saturationFactor != 1f) {
            val luminance = red * 0.2126f + green * 0.7152f + blue * 0.0722f
            red = luminance + (red - luminance) * saturationFactor
            green = luminance + (green - luminance) * saturationFactor
            blue = luminance + (blue - luminance) * saturationFactor
        }
        if (temperatureShift != 0f) {
            red += temperatureShift
            blue -= temperatureShift
        }
        return Color.argb(
            Color.alpha(pixel),
            red.toInt().coerceIn(0, 255),
            green.toInt().coerceIn(0, 255),
            blue.toInt().coerceIn(0, 255)
        )
    }

    private fun coverageProvider(
        layer: SelectiveAdjustmentLayer,
        width: Int,
        height: Int,
        personMask: PersonSegmentationMask?
    ): CoverageProvider = when (layer.type) {
        SelectiveMaskType.BRUSH -> BrushCoverage(layer.brushStrokes, width, height)
        SelectiveMaskType.RADIAL -> RadialCoverage(layer.radial, width, height)
        SelectiveMaskType.LINEAR -> LinearCoverage(layer.linear, width, height)
        SelectiveMaskType.SUBJECT -> PersonCoverage(personMask, width, height, invertMask = false)
        SelectiveMaskType.BACKGROUND -> PersonCoverage(personMask, width, height, invertMask = true)
    }

    private data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int)

    private interface CoverageProvider {
        val bounds: Bounds
        fun coverage(x: Int, y: Int): Float
    }

    private class BrushCoverage(
        strokes: List<SelectiveMaskStroke>,
        width: Int,
        height: Int
    ) : CoverageProvider {
        private val minimumDimension = min(width, height).coerceAtLeast(1)
        private val resolved = strokes.map { stroke ->
            ResolvedStroke(
                points = stroke.points.map { PixelPoint(it.x * (width - 1f), it.y * (height - 1f)) },
                radius = (stroke.size / 200f * minimumDimension).coerceAtLeast(1f),
                feather = (stroke.feather / 100f).coerceIn(0f, 1f),
                erase = stroke.erase
            )
        }.filter { it.points.isNotEmpty() }

        override val bounds: Bounds = run {
            if (resolved.isEmpty()) return@run Bounds(0, 0, -1, -1)
            var minX = Float.POSITIVE_INFINITY
            var minY = Float.POSITIVE_INFINITY
            var maxX = Float.NEGATIVE_INFINITY
            var maxY = Float.NEGATIVE_INFINITY
            resolved.filterNot { it.erase }.forEach { stroke ->
                stroke.points.forEach { point ->
                    minX = min(minX, point.x - stroke.radius)
                    minY = min(minY, point.y - stroke.radius)
                    maxX = max(maxX, point.x + stroke.radius)
                    maxY = max(maxY, point.y + stroke.radius)
                }
            }
            if (minX > maxX) {
                Bounds(0, 0, -1, -1)
            } else {
                Bounds(
                    left = floor(minX).toInt().coerceIn(0, width - 1),
                    top = floor(minY).toInt().coerceIn(0, height - 1),
                    right = floor(maxX + 1f).toInt().coerceIn(0, width - 1),
                    bottom = floor(maxY + 1f).toInt().coerceIn(0, height - 1)
                )
            }
        }

        override fun coverage(x: Int, y: Int): Float {
            var additive = 0f
            var erase = 0f
            val px = x + 0.5f
            val py = y + 0.5f
            resolved.forEach { stroke ->
                val value = strokeCoverage(px, py, stroke.points, stroke.radius, stroke.feather)
                if (value > 0f) {
                    if (stroke.erase) erase = max(erase, value) else additive = max(additive, value)
                }
            }
            return (additive * (1f - erase)).coerceIn(0f, 1f)
        }

        private data class ResolvedStroke(
            val points: List<PixelPoint>,
            val radius: Float,
            val feather: Float,
            val erase: Boolean
        )
    }

    private class RadialCoverage(
        shape: RadialMaskShape,
        width: Int,
        height: Int
    ) : CoverageProvider {
        private val centerX = shape.centerX * (width - 1f)
        private val centerY = shape.centerY * (height - 1f)
        private val radiusX = (shape.radiusX * width).coerceAtLeast(1f)
        private val radiusY = (shape.radiusY * height).coerceAtLeast(1f)
        private val inner = (1f - (shape.feather / 100f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
        private val cosAngle = cos(-Math.toRadians(shape.rotationDegrees.toDouble())).toFloat()
        private val sinAngle = sin(-Math.toRadians(shape.rotationDegrees.toDouble())).toFloat()

        override val bounds: Bounds = run {
            val reach = max(radiusX, radiusY)
            Bounds(
                left = floor(centerX - reach).toInt().coerceIn(0, width - 1),
                top = floor(centerY - reach).toInt().coerceIn(0, height - 1),
                right = floor(centerX + reach + 1f).toInt().coerceIn(0, width - 1),
                bottom = floor(centerY + reach + 1f).toInt().coerceIn(0, height - 1)
            )
        }

        override fun coverage(x: Int, y: Int): Float {
            val dx = x + 0.5f - centerX
            val dy = y + 0.5f - centerY
            val localX = dx * cosAngle - dy * sinAngle
            val localY = dx * sinAngle + dy * cosAngle
            val normalized = sqrt(
                (localX / radiusX) * (localX / radiusX) + (localY / radiusY) * (localY / radiusY)
            )
            return when {
                normalized >= 1f -> 0f
                normalized <= inner || inner >= 1f -> 1f
                else -> {
                    val fraction = ((1f - normalized) / (1f - inner)).coerceIn(0f, 1f)
                    smoothstep(fraction)
                }
            }
        }
    }

    private class LinearCoverage(
        shape: LinearMaskShape,
        width: Int,
        height: Int
    ) : CoverageProvider {
        private val startX = shape.startX * (width - 1f)
        private val startY = shape.startY * (height - 1f)
        private val axisX = (shape.endX - shape.startX) * (width - 1f)
        private val axisY = (shape.endY - shape.startY) * (height - 1f)
        private val lengthSquared = axisX * axisX + axisY * axisY

        override val bounds: Bounds = Bounds(0, 0, width - 1, height - 1)

        override fun coverage(x: Int, y: Int): Float {
            if (lengthSquared <= 0.0001f) return 1f
            val t = (((x + 0.5f - startX) * axisX) + ((y + 0.5f - startY) * axisY)) / lengthSquared
            return 1f - smoothstep(t.coerceIn(0f, 1f))
        }
    }

    private class PersonCoverage(
        private val mask: PersonSegmentationMask?,
        private val width: Int,
        private val height: Int,
        private val invertMask: Boolean
    ) : CoverageProvider {
        override val bounds: Bounds =
            if (mask == null) Bounds(0, 0, -1, -1) else Bounds(0, 0, width - 1, height - 1)

        override fun coverage(x: Int, y: Int): Float {
            val safeMask = mask ?: return 0f
            val confidence = sampleMask(safeMask, x, y)
            return if (invertMask) 1f - confidence else confidence
        }

        private fun sampleMask(mask: PersonSegmentationMask, x: Int, y: Int): Float {
            val normalizedX = if (width <= 1) 0f else x / (width - 1f)
            val normalizedY = if (height <= 1) 0f else y / (height - 1f)
            val maskX = normalizedX * (mask.width - 1f)
            val maskY = normalizedY * (mask.height - 1f)
            val x0 = floor(maskX).toInt()
            val y0 = floor(maskY).toInt()
            val x1 = min(x0 + 1, mask.width - 1)
            val y1 = min(y0 + 1, mask.height - 1)
            val fx = maskX - x0
            val fy = maskY - y0
            val top = mask.confidenceAt(x0, y0) * (1f - fx) + mask.confidenceAt(x1, y0) * fx
            val bottom = mask.confidenceAt(x0, y1) * (1f - fx) + mask.confidenceAt(x1, y1) * fx
            return top * (1f - fy) + bottom * fy
        }
    }

    private fun strokeCoverage(
        x: Float,
        y: Float,
        points: List<PixelPoint>,
        radius: Float,
        feather: Float
    ): Float {
        val distance = if (points.size == 1) {
            distance(x, y, points.first().x, points.first().y)
        } else {
            var best = Float.POSITIVE_INFINITY
            for (index in 0 until points.lastIndex) {
                best = min(best, distanceToSegment(x, y, points[index], points[index + 1]))
            }
            best
        }
        if (distance >= radius) return 0f
        val hardRadius = radius * (1f - feather * 0.88f)
        if (distance <= hardRadius || hardRadius >= radius) return 1f
        val fraction = ((radius - distance) / (radius - hardRadius)).coerceIn(0f, 1f)
        return smoothstep(fraction)
    }

    private fun sharpenPixel(sampler: BitmapSampler, x: Int, y: Int, center: Int): Int {
        val blurred = averagePixel(sampler, x, y, 1)
        fun sharpen(channel: (Int) -> Int): Int {
            val value = channel(center) + (channel(center) - channel(blurred)) * SHARPEN_STRENGTH
            return value.toInt().coerceIn(0, 255)
        }
        return Color.argb(
            Color.alpha(center),
            sharpen(Color::red),
            sharpen(Color::green),
            sharpen(Color::blue)
        )
    }

    private fun averagePixel(sampler: BitmapSampler, x: Int, y: Int, radius: Int): Int {
        var alphaSum = 0f
        var redSum = 0f
        var greenSum = 0f
        var blueSum = 0f
        var count = 0
        for (sampleY in y - radius..y + radius) {
            for (sampleX in x - radius..x + radius) {
                val pixel = sampler.pixelClamped(sampleX, sampleY)
                val alpha = Color.alpha(pixel) / 255f
                alphaSum += alpha
                redSum += Color.red(pixel) * alpha
                greenSum += Color.green(pixel) * alpha
                blueSum += Color.blue(pixel) * alpha
                count++
            }
        }
        if (count == 0 || alphaSum <= 0.0001f) return Color.TRANSPARENT
        val alpha = alphaSum / count.toFloat()
        return Color.argb(
            (alpha * 255f).toInt().coerceIn(0, 255),
            (redSum / alphaSum).toInt().coerceIn(0, 255),
            (greenSum / alphaSum).toInt().coerceIn(0, 255),
            (blueSum / alphaSum).toInt().coerceIn(0, 255)
        )
    }

    /** Straight lerp of RGB toward [second], preserving the base pixel's alpha. */
    private fun mixRgb(first: Int, second: Int, amount: Float): Int {
        if (amount <= 0f) return first
        val clamped = amount.coerceIn(0f, 1f)
        val inverse = 1f - clamped
        return Color.argb(
            Color.alpha(first),
            (Color.red(first) * inverse + Color.red(second) * clamped).toInt().coerceIn(0, 255),
            (Color.green(first) * inverse + Color.green(second) * clamped).toInt().coerceIn(0, 255),
            (Color.blue(first) * inverse + Color.blue(second) * clamped).toInt().coerceIn(0, 255)
        )
    }

    private fun smoothstep(value: Float): Float {
        val t = value.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val deltaX = x1 - x2
        val deltaY = y1 - y2
        return sqrt(deltaX * deltaX + deltaY * deltaY)
    }

    private fun distanceToSegment(x: Float, y: Float, start: PixelPoint, end: PixelPoint): Float {
        val deltaX = end.x - start.x
        val deltaY = end.y - start.y
        val lengthSquared = deltaX * deltaX + deltaY * deltaY
        if (lengthSquared <= 0.0001f) return distance(x, y, start.x, start.y)
        val fraction = (((x - start.x) * deltaX + (y - start.y) * deltaY) / lengthSquared)
            .coerceIn(0f, 1f)
        return distance(x, y, start.x + deltaX * fraction, start.y + deltaY * fraction)
    }

    private data class PixelPoint(val x: Float, val y: Float)

    private class BitmapSampler(private val bitmap: Bitmap, capacity: Int) {
        private val rows = object : LinkedHashMap<Int, IntArray>(capacity, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, IntArray>?): Boolean =
                size > capacity
        }

        fun pixel(x: Int, y: Int): Int = row(y)[x]

        fun pixelClamped(x: Int, y: Int): Int = pixel(
            x.coerceIn(0, bitmap.width - 1),
            y.coerceIn(0, bitmap.height - 1)
        )

        private fun row(y: Int): IntArray = rows.getOrPut(y) {
            IntArray(bitmap.width).also { bitmap.getPixels(it, 0, bitmap.width, 0, y, bitmap.width, 1) }
        }
    }
}
