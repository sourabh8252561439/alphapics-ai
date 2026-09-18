package com.example.editor

import org.junit.Assert.*
import org.junit.Test

class EditorDirectManipulationTest {
    @Test fun `crop coverage clamps never throw during repeated fractional pinch zoom out`() {
        val random = kotlin.random.Random(612)
        repeat(1000) {
            val width = random.nextFloat() * 900f + 100f
            val height = random.nextFloat() * 900f + 100f
            var viewport = EditorViewportState()
            var crop = NormalizedCropRect(.123f, .173f, .823f, .873f)
            repeat(10) {
                val next = EditorCropInteraction.moveImage(viewport, crop, .63f, 0f, 0f,
                    width * .41f, height * .53f, width, height, width, height)
                viewport = next.first; crop = next.second
                assertTrue(viewport.scale.isFinite())
                assertTrue(crop.left >= 0f && crop.top >= 0f && crop.right <= 1f && crop.bottom <= 1f)
            }
        }
    }
    @Test fun `watermark direct placement scale and rotation preserve unrelated layers and undo once`() {
        val original = EditorState(overlays = OverlayAdjustments().addText(TextOverlay("Keep me")).copy(
            watermark = WatermarkAdjustment(text = "Mark", centerX = .8f, centerY = .7f)))
        val session = EditorSession(original)
        session.beginInteraction()
        repeat(20) {
            session.updateWorkingState { it.copy(overlays = EditorObjectInteraction.transform(it.overlays,
                EditorObjectSelection(EditorObjectKind.WATERMARK, 0), -.005f, -.005f, 1.01f, 1f)) }
        }
        session.finishInteraction("Move watermark")
        assertEquals(original.overlays.texts, session.state.overlays.texts)
        assertEquals(.7f, session.state.overlays.watermark.centerX!!, .001f)
        assertEquals(20f, session.state.overlays.watermark.rotation, .001f)
        assertEquals(2, session.historyEntries.size)
        assertTrue(session.undo())
        assertEquals(original, session.state)
        assertTrue(session.redo())
    }
    @Test fun `crop image moves under a stationary frame without affecting navigation viewport`() {
        val originalViewport = EditorViewportState()
        val crop = NormalizedCropRect(.2f,.2f,.8f,.8f)
        val (moved, next) = EditorCropInteraction.moveImage(originalViewport,crop,1.5f,20f,10f,200f,200f,400f,400f,400f,400f)
        val imageLeft = (400f-400f*moved.scale)/2f+moved.offsetX
        val imageTop = (400f-400f*moved.scale)/2f+moved.offsetY
        assertEquals(80f,imageLeft+next.left*400f*moved.scale,0.001f)
        assertEquals(80f,imageTop+next.top*400f*moved.scale,0.001f)
        assertEquals(320f,imageLeft+next.right*400f*moved.scale,0.001f)
        assertEquals(EditorViewportState(),originalViewport)
    }
    @Test fun `all crop handles preserve bounds and do not jump on down`() {
        val rect = NormalizedCropRect(0.2f, 0.2f, 0.8f, 0.8f)
        CropHandle.entries.forEach { handle ->
            assertEquals(rect, EditorCropInteraction.drag(rect, handle, 0f, 0f))
            listOf(-2f, -0.1f, 0.1f, 2f).forEach { delta ->
                val next = EditorCropInteraction.drag(rect, handle, delta, -delta)
                assertTrue(next.left >= 0f && next.top >= 0f && next.right <= 1f && next.bottom <= 1f)
                assertTrue(next.right - next.left >= 0.049f && next.bottom - next.top >= 0.049f)
            }
        }
    }

    @Test fun `crop aspect locks and image framing are deterministic`() {
        listOf("1:1", "4:5", "3:4", "4:3", "16:9", "9:16").forEach { ratio ->
            val state = TransformAdjustments(aspectId = ratio)
            val rect = EditorCropInteraction.visibleRect(state, 1.5f)
            assertEquals(state.targetAspectRatio!!, (rect.right-rect.left)/(rect.bottom-rect.top)*1.5f, 0.001f)
        }
        val original = NormalizedCropRect()
        val zoomed = EditorCropInteraction.framePhoto(original, 2f, 0f, 0f)
        assertEquals(NormalizedCropRect(0.25f, 0.25f, 0.75f, 0.75f), zoomed)
        assertTrue(EditorCropInteraction.framePhoto(zoomed, 1f, 0.1f, 0f).left < zoomed.left)
    }

    @Test fun `selected object moves scales rotates without changing another object`() {
        val original = OverlayAdjustments().addText(TextOverlay("first")).addText(TextOverlay("second"))
        val selected = EditorObjectSelection(EditorObjectKind.TEXT, 0)
        val next = EditorObjectInteraction.transform(original, selected, 0.1f, -0.2f, 1.5f, 30f)
        assertEquals(original.texts[1], next.texts[1])
        assertEquals(0.6f, next.texts[0].x, 0.0001f)
        assertEquals(0.3f, next.texts[0].y, 0.0001f)
        assertEquals(150f, next.texts[0].scale, 0f)
        assertEquals(30f, next.texts[0].rotation, 0f)
        assertEquals(next.texts[0], next.textTemplate)
    }

    @Test fun `selection has no undo step and 100 drag samples have exactly one`() {
        val initial = EditorState(overlays = OverlayAdjustments().addText(TextOverlay("first")).addText(TextOverlay("second")))
        val session = EditorSession(initial)
        val selected = EditorObjectSelection(EditorObjectKind.TEXT, 0)
        session.updateWorkingState { it.copy(overlays = EditorObjectInteraction.select(it.overlays, selected)) }
        assertFalse(session.finishInteraction("Selection"))
        session.beginInteraction()
        repeat(100) {
            session.updateWorkingState { it.copy(overlays = EditorObjectInteraction.transform(it.overlays, selected, 0.002f, 0f, 1f, 0f)) }
        }
        assertEquals(1, session.historyEntries.size)
        assertTrue(session.finishInteraction("Move text"))
        assertEquals(2, session.historyEntries.size)
        val final = session.state
        assertTrue(session.undo())
        assertEquals(initial.overlays.texts, session.state.overlays.texts)
        assertFalse(session.undo())
        assertTrue(session.redo())
        assertEquals(final, session.state)
        assertFalse(session.isInteracting)
    }

    @Test fun `focal zoom preserves the photo point under the fingers`() {
        val v = EditorViewportState().transformBy(2f,0f,0f,400f,400f,400f,400f,300f,250f)
        assertEquals(-100f, v.offsetX, 0.001f)
        assertEquals(-50f, v.offsetY, 0.001f)
        val reset = v.transformBy(0.5f,0f,0f,400f,400f,400f,400f,300f,250f)
        assertEquals(EditorViewportState(), reset)
    }
}
