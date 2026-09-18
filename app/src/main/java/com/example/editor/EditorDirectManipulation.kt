package com.example.editor

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class CropHandle { NONE, LEFT, TOP, RIGHT, BOTTOM, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, MOVE }

/** Pure normalized crop math; deltas are measured from pointer down, so grabbing never jumps. */
object EditorCropInteraction {
    /** Keep the crop frame stationary while the source moves underneath it. */
    fun moveImage(viewport: EditorViewportState, crop: NormalizedCropRect, zoom: Float,
        dx: Float, dy: Float, focusX: Float, focusY: Float,
        canvasWidth: Float, canvasHeight: Float, fittedWidth: Float, fittedHeight: Float
    ): Pair<EditorViewportState, NormalizedCropRect> {
        if (fittedWidth <= 0f || fittedHeight <= 0f || !zoom.isFinite() || zoom <= 0f ||
            !dx.isFinite() || !dy.isFinite()) return viewport to crop
        val oldWidth = fittedWidth * viewport.scale
        val oldHeight = fittedHeight * viewport.scale
        val oldLeft = (canvasWidth-oldWidth)/2f + viewport.offsetX
        val oldTop = (canvasHeight-oldHeight)/2f + viewport.offsetY
        val left = oldLeft + crop.left*oldWidth
        val top = oldTop + crop.top*oldHeight
        val right = oldLeft + crop.right*oldWidth
        val bottom = oldTop + crop.bottom*oldHeight
        val minScale = maxOf((right-left)/fittedWidth, (bottom-top)/fittedHeight, 0.1f)
        // Normalized crop retains a 5% minimum span. Above this limit sanitizing the crop
        // would move its supposedly stationary frame; ordinary navigation can still reach 35x.
        val maxScale = minOf((right-left)/fittedWidth, (bottom-top)/fittedHeight) / .05f
        val scale = (viewport.scale*zoom).coerceIn(minScale, maxOf(minScale, maxScale))
        val factor = scale/viewport.scale
        val width = fittedWidth*scale
        val height = fittedHeight*scale
        // At exact coverage floating-point subtraction can invert these bounds by a few ulps.
        val nextLeft = (focusX+(oldLeft-focusX)*factor+dx).coerceIn(minOf(right-width, left), left)
        val nextTop = (focusY+(oldTop-focusY)*factor+dy).coerceIn(minOf(bottom-height, top), top)
        return EditorViewportState(scale, nextLeft-(canvasWidth-width)/2f, nextTop-(canvasHeight-height)/2f) to
            NormalizedCropRect((left-nextLeft)/width, (top-nextTop)/height, (right-nextLeft)/width, (bottom-nextTop)/height).sanitized()
    }
    fun visibleRect(transform: TransformAdjustments, imageAspect: Float): NormalizedCropRect {
        val rect = transform.cropRect.sanitized()
        val aspect = transform.targetAspectRatio ?: return rect
        val width = rect.right - rect.left
        val height = rect.bottom - rect.top
        val normalizedRatio = aspect / imageAspect
        return if (width / height > normalizedRatio) {
            val next = height * normalizedRatio
            rect.copy(left = (rect.left + rect.right - next) / 2f, right = (rect.left + rect.right + next) / 2f)
        } else {
            val next = width / normalizedRatio
            rect.copy(top = (rect.top + rect.bottom - next) / 2f, bottom = (rect.top + rect.bottom + next) / 2f)
        }
    }

    fun hit(rect: NormalizedCropRect, x: Float, y: Float, toleranceX: Float, toleranceY: Float): CropHandle {
        val left = abs(x - rect.left) <= toleranceX
        val right = abs(x - rect.right) <= toleranceX
        val top = abs(y - rect.top) <= toleranceY
        val bottom = abs(y - rect.bottom) <= toleranceY
        return when {
            left && top -> CropHandle.TOP_LEFT
            right && top -> CropHandle.TOP_RIGHT
            left && bottom -> CropHandle.BOTTOM_LEFT
            right && bottom -> CropHandle.BOTTOM_RIGHT
            left && y in rect.top..rect.bottom -> CropHandle.LEFT
            right && y in rect.top..rect.bottom -> CropHandle.RIGHT
            top && x in rect.left..rect.right -> CropHandle.TOP
            bottom && x in rect.left..rect.right -> CropHandle.BOTTOM
            x in rect.left..rect.right && y in rect.top..rect.bottom -> CropHandle.MOVE
            else -> CropHandle.NONE
        }
    }

    fun drag(start: NormalizedCropRect, handle: CropHandle, dx: Float, dy: Float, ratio: Float? = null): NormalizedCropRect {
        if (handle == CropHandle.NONE) return start
        if (handle == CropHandle.MOVE) {
            val x = dx.coerceIn(-start.left, 1f - start.right)
            val y = dy.coerceIn(-start.top, 1f - start.bottom)
            return NormalizedCropRect(start.left + x, start.top + y, start.right + x, start.bottom + y)
        }
        val left = handle in listOf(CropHandle.LEFT, CropHandle.TOP_LEFT, CropHandle.BOTTOM_LEFT)
        val right = handle in listOf(CropHandle.RIGHT, CropHandle.TOP_RIGHT, CropHandle.BOTTOM_RIGHT)
        val top = handle in listOf(CropHandle.TOP, CropHandle.TOP_LEFT, CropHandle.TOP_RIGHT)
        val bottom = handle in listOf(CropHandle.BOTTOM, CropHandle.BOTTOM_LEFT, CropHandle.BOTTOM_RIGHT)
        var l = if (left) (start.left + dx).coerceIn(0f, start.right - 0.05f) else start.left
        var r = if (right) (start.right + dx).coerceIn(start.left + 0.05f, 1f) else start.right
        var t = if (top) (start.top + dy).coerceIn(0f, start.bottom - 0.05f) else start.top
        var b = if (bottom) (start.bottom + dy).coerceIn(start.top + 0.05f, 1f) else start.bottom
        if (ratio != null && ratio > 0f) {
            var w = r - l
            var h = b - t
            if (left || right) h = w / ratio else w = h * ratio
            val maxW = if (left) start.right else 1f - l
            val maxH = if (top) start.bottom else 1f - t
            val shrink = minOf(1f, maxW / w, maxH / h)
            w *= shrink; h *= shrink
            if (left) l = r - w else r = l + w
            if (top) t = b - h else b = t + h
        }
        return NormalizedCropRect(l, t, r, b).sanitized()
    }

    fun framePhoto(rect: NormalizedCropRect, zoom: Float, dx: Float, dy: Float): NormalizedCropRect {
        val z = zoom.coerceIn(0.5f, 2f)
        val w = ((rect.right - rect.left) / z).coerceIn(0.05f, 1f)
        val h = ((rect.bottom - rect.top) / z).coerceIn(0.05f, 1f)
        val x = ((rect.left + rect.right) / 2f - dx).coerceIn(w / 2f, 1f - w / 2f)
        val y = ((rect.top + rect.bottom) / 2f - dy).coerceIn(h / 2f, 1f - h / 2f)
        return NormalizedCropRect(x - w / 2f, y - h / 2f, x + w / 2f, y + h / 2f)
    }
}

enum class EditorObjectKind { TEXT, SHAPE, STICKER, WATERMARK }
data class EditorObjectSelection(val kind: EditorObjectKind, val index: Int)

object EditorObjectInteraction {
    fun select(overlays: OverlayAdjustments, selected: EditorObjectSelection): OverlayAdjustments = when (selected.kind) {
        EditorObjectKind.WATERMARK -> overlays
        EditorObjectKind.TEXT -> overlays.texts.getOrNull(selected.index)?.let {
            overlays.copy(selectedTextIndex = selected.index, textTemplate = it, textDraft = it.text,
                activeTool = OverlayToolMode.TEXT)
        } ?: overlays
        EditorObjectKind.SHAPE -> overlays.shapes.getOrNull(selected.index)?.let {
            overlays.copy(selectedShapeIndex = selected.index, shapeTemplate = it, activeTool = OverlayToolMode.SHAPE)
        } ?: overlays
        EditorObjectKind.STICKER -> overlays.stickers.getOrNull(selected.index)?.let {
            overlays.copy(selectedStickerIndex = selected.index, stickerTemplate = it, activeTool = OverlayToolMode.STICKER)
        } ?: overlays
    }
    fun transform(overlays: OverlayAdjustments, selected: EditorObjectSelection, dx: Float, dy: Float, scale: Float, rotation: Float): OverlayAdjustments {
        fun angle(value: Float) = ((value + rotation + 540f) % 360f) - 180f
        val next = when (selected.kind) {
            EditorObjectKind.WATERMARK -> overlays.copy(watermark = overlays.watermark.copy(
                centerX = ((overlays.watermark.centerX ?: .5f)+dx).coerceIn(0f,1f),
                centerY = ((overlays.watermark.centerY ?: .5f)+dy).coerceIn(0f,1f),
                scale = (overlays.watermark.scale*scale).coerceIn(1.5f,12f),
                rotation = angle(overlays.watermark.rotation)))
            EditorObjectKind.TEXT -> overlays.copy(texts = overlays.texts.mapIndexed { index, item ->
                if (index == selected.index) item.copy(x = item.x + dx, y = item.y + dy,
                    scale = item.scale * scale, rotation = angle(item.rotation)).sanitized() else item
            })
            EditorObjectKind.SHAPE -> overlays.copy(shapes = overlays.shapes.mapIndexed { index, item ->
                if (index == selected.index) item.copy(x = item.x + dx, y = item.y + dy,
                    width = item.width * scale, height = item.height * scale, rotation = angle(item.rotation)).sanitized() else item
            })
            EditorObjectKind.STICKER -> overlays.copy(stickers = overlays.stickers.mapIndexed { index, item ->
                if (index == selected.index) item.copy(x = item.x + dx, y = item.y + dy,
                    scale = item.scale * scale, rotation = angle(item.rotation)).sanitized() else item
            })
        }
        return select(next, selected)
    }

    fun unrotate(x: Float, y: Float, centerX: Float, centerY: Float, angle: Float): Pair<Float, Float> {
        val radians = Math.toRadians(-angle.toDouble())
        val dx = x - centerX; val dy = y - centerY
        return (centerX + dx * cos(radians) - dy * sin(radians)).toFloat() to
            (centerY + dx * sin(radians) + dy * cos(radians)).toFloat()
    }
}
