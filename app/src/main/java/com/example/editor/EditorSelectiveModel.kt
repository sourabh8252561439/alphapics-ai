package com.example.editor

import androidx.compose.runtime.Immutable

/**
 * The kind of region a reusable selective-adjustment mask covers.
 *
 * [BRUSH], [RADIAL] and [LINEAR] are fully deterministic geometric masks with no dependency on any
 * model. [SUBJECT] and [BACKGROUND] reuse the same bundled on-device person confidence mask already
 * used by the Background tool; when that mask is unavailable the layer renders as a no-op instead of
 * fabricating a selection.
 */
enum class SelectiveMaskType(val label: String) {
    BRUSH("Brush"),
    RADIAL("Radial"),
    LINEAR("Linear"),
    SUBJECT("Subject"),
    BACKGROUND("Background")
}

/** One additive (or subtractive) painted contribution to a [SelectiveMaskType.BRUSH] mask. */
@Immutable
data class SelectiveMaskStroke(
    val points: List<RetouchPoint>,
    val size: Float = 12f,
    val feather: Float = 60f,
    val erase: Boolean = false
) {
    fun sanitized(): SelectiveMaskStroke = copy(
        points = points.take(MAX_POINTS_PER_STROKE).map(RetouchPoint::sanitized),
        size = size.coerceIn(1f, 40f),
        feather = feather.coerceIn(0f, 100f)
    )

    val isEmpty: Boolean get() = points.isEmpty()

    companion object {
        const val MAX_POINTS_PER_STROKE = 512
    }
}

/** A rotatable elliptical mask. Coverage is full inside the core and feathers to zero at the edge. */
@Immutable
data class RadialMaskShape(
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
    val radiusX: Float = 0.35f,
    val radiusY: Float = 0.35f,
    val feather: Float = 60f,
    val rotationDegrees: Float = 0f
) {
    fun sanitized(): RadialMaskShape = copy(
        centerX = centerX.coerceIn(0f, 1f),
        centerY = centerY.coerceIn(0f, 1f),
        radiusX = radiusX.coerceIn(MIN_RADIUS, 1f),
        radiusY = radiusY.coerceIn(MIN_RADIUS, 1f),
        feather = feather.coerceIn(0f, 100f),
        rotationDegrees = rotationDegrees.coerceIn(-180f, 180f)
    )

    companion object {
        const val MIN_RADIUS = 0.02f
    }
}

/**
 * A linear gradient mask. Coverage is full on the [startX]/[startY] side of the band and ramps to
 * zero at the [endX]/[endY] line, giving a smooth graduated selection.
 */
@Immutable
data class LinearMaskShape(
    val startX: Float = 0.5f,
    val startY: Float = 0.25f,
    val endX: Float = 0.5f,
    val endY: Float = 0.75f
) {
    fun sanitized(): LinearMaskShape = copy(
        startX = startX.coerceIn(0f, 1f),
        startY = startY.coerceIn(0f, 1f),
        endX = endX.coerceIn(0f, 1f),
        endY = endY.coerceIn(0f, 1f)
    )
}

/** The adjustment bundle a selective mask carries. Tone values are -100..100; blur/sharpen 0..100. */
@Immutable
data class SelectiveAdjustmentValues(
    val exposure: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val temperature: Float = 0f,
    val blur: Float = 0f,
    val sharpen: Float = 0f
) {
    val isNeutral: Boolean
        get() = exposure == 0f && contrast == 0f && saturation == 0f && temperature == 0f &&
            blur == 0f && sharpen == 0f

    fun sanitized(): SelectiveAdjustmentValues = copy(
        exposure = exposure.coerceIn(-100f, 100f),
        contrast = contrast.coerceIn(-100f, 100f),
        saturation = saturation.coerceIn(-100f, 100f),
        temperature = temperature.coerceIn(-100f, 100f),
        blur = blur.coerceIn(0f, 100f),
        sharpen = sharpen.coerceIn(0f, 100f)
    )
}

/**
 * One reusable, re-editable selective-adjustment mask layer. The mask region ([type] plus its
 * geometry) and the [adjustments] it carries are both persistent session state, so a layer can be
 * reselected and retuned at any time and participates in Undo/Redo and Edit History for free.
 */
@Immutable
data class SelectiveAdjustmentLayer(
    val id: Long,
    val type: SelectiveMaskType,
    val name: String = type.label,
    val invert: Boolean = false,
    val brushStrokes: List<SelectiveMaskStroke> = emptyList(),
    val radial: RadialMaskShape = RadialMaskShape(),
    val linear: LinearMaskShape = LinearMaskShape(),
    val adjustments: SelectiveAdjustmentValues = SelectiveAdjustmentValues()
) {
    /** Whether this layer's mask can produce coverage on its own (before any model input). */
    val definesGeometry: Boolean
        get() = when (type) {
            SelectiveMaskType.BRUSH -> brushStrokes.any { !it.erase && !it.isEmpty }
            SelectiveMaskType.RADIAL, SelectiveMaskType.LINEAR -> true
            SelectiveMaskType.SUBJECT, SelectiveMaskType.BACKGROUND -> true
        }

    /** Whether this layer needs the shared person confidence mask to resolve its coverage. */
    val requiresPersonMask: Boolean
        get() = type == SelectiveMaskType.SUBJECT || type == SelectiveMaskType.BACKGROUND

    /** Whether this layer changes rendered pixels (has a real region and a non-neutral bundle). */
    val isRenderable: Boolean
        get() = definesGeometry && !adjustments.isNeutral

    fun sanitized(): SelectiveAdjustmentLayer = copy(
        name = name.trim().take(48).ifBlank { type.label },
        brushStrokes = brushStrokes
            .map(SelectiveMaskStroke::sanitized)
            .filterNot { it.isEmpty }
            .takeLast(MAX_STROKES_PER_LAYER),
        radial = radial.sanitized(),
        linear = linear.sanitized(),
        adjustments = adjustments.sanitized()
    )

    fun appendStroke(stroke: SelectiveMaskStroke): SelectiveAdjustmentLayer {
        val safe = stroke.sanitized()
        if (safe.isEmpty) return this
        return copy(brushStrokes = (brushStrokes + safe).takeLast(MAX_STROKES_PER_LAYER))
    }

    fun removeLastStroke(): SelectiveAdjustmentLayer =
        if (brushStrokes.isEmpty()) this else copy(brushStrokes = brushStrokes.dropLast(1))

    companion object {
        const val MAX_STROKES_PER_LAYER = 96
    }
}

/**
 * The complete selective-adjustment state: an ordered list of reusable mask [layers] plus
 * tool-only chrome (active selection, brush template, mask visibility) that never changes exported
 * pixels and is stripped by [EditorRenderParameters].
 */
@Immutable
data class SelectiveAdjustments(
    val layers: List<SelectiveAdjustmentLayer> = emptyList(),
    val activeLayerId: Long? = null,
    val activeMaskTool: SelectiveMaskType = SelectiveMaskType.BRUSH,
    val brushSize: Float = 12f,
    val brushFeather: Float = 60f,
    val brushErase: Boolean = false,
    val showMask: Boolean = false
) {
    /** Layers that would actually change pixels if their required inputs are present. */
    val renderableLayers: List<SelectiveAdjustmentLayer>
        get() = layers.filter { it.isRenderable }

    val isNeutral: Boolean
        get() = renderableLayers.isEmpty()

    val activeLayer: SelectiveAdjustmentLayer?
        get() = layers.firstOrNull { it.id == activeLayerId }

    fun addLayer(layer: SelectiveAdjustmentLayer): SelectiveAdjustments {
        if (layers.size >= MAX_LAYERS) return this
        return copy(layers = layers + layer, activeLayerId = layer.id)
    }

    fun updateLayer(id: Long, transform: (SelectiveAdjustmentLayer) -> SelectiveAdjustmentLayer):
        SelectiveAdjustments =
        copy(layers = layers.map { if (it.id == id) transform(it) else it })

    fun removeLayer(id: Long): SelectiveAdjustments {
        val remaining = layers.filterNot { it.id == id }
        val nextActive = when {
            activeLayerId != id -> activeLayerId
            else -> remaining.lastOrNull()?.id
        }
        return copy(layers = remaining, activeLayerId = nextActive)
    }

    fun duplicateLayer(id: Long, newId: Long): SelectiveAdjustments {
        val source = layers.firstOrNull { it.id == id } ?: return this
        if (layers.size >= MAX_LAYERS) return this
        val copyLayer = source.copy(id = newId, name = "${source.name} copy".take(48))
        val index = layers.indexOfFirst { it.id == id }
        val next = layers.toMutableList().apply { add(index + 1, copyLayer) }
        return copy(layers = next, activeLayerId = newId)
    }

    fun sanitized(): SelectiveAdjustments = copy(
        layers = layers.map(SelectiveAdjustmentLayer::sanitized).takeLast(MAX_LAYERS),
        brushSize = brushSize.coerceIn(1f, 40f),
        brushFeather = brushFeather.coerceIn(0f, 100f)
    )

    companion object {
        const val MAX_LAYERS = 12
    }
}
