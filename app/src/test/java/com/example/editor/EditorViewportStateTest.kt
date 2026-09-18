package com.example.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorViewportStateTest {

    @Test fun `navigation supports forty percent through thirty five times without altering fit default`() {
        assertEquals(1f, EditorViewportState().scale, 0f)
        val small = EditorViewportState().transformBy(.1f, 20f, 15f, 300f, 400f, 300f, 200f)
        assertEquals(.4f, small.scale, .001f)
        assertTrue(small.offsetX > 0f)
        val huge = small.transformBy(1000f, 0f, 0f, 300f, 400f, 300f, 200f)
        assertEquals(35f, huge.scale, .001f)
        assertEquals(EditorViewportState(), small.toggleZoom(150f, 200f, 300f, 400f, 300f, 200f))
    }

    @Test
    fun `pinch zoom and pan are clamped to the visible image`() {
        val zoomed = EditorViewportState().transformBy(
            zoomChange = 3f,
            panXChange = 900f,
            panYChange = -900f,
            viewportWidth = 300f,
            viewportHeight = 400f,
            fittedImageWidth = 300f,
            fittedImageHeight = 200f
        )

        assertEquals(3f, zoomed.scale, 0.001f)
        assertEquals(300f, zoomed.offsetX, 0.001f)
        assertEquals(-100f, zoomed.offsetY, 0.001f)
    }

    @Test
    fun `double tap toggles zoom and fit`() {
        val fitted = EditorViewportState()
        val zoomed = fitted.toggleZoom(
            focusX = 240f,
            focusY = 180f,
            viewportWidth = 360f,
            viewportHeight = 640f,
            fittedImageWidth = 360f,
            fittedImageHeight = 240f
        )

        assertTrue(zoomed.scale > 1f)
        assertNotEquals(fitted, zoomed)
        assertEquals(fitted, zoomed.toggleZoom(
            focusX = 180f,
            focusY = 320f,
            viewportWidth = 360f,
            viewportHeight = 640f,
            fittedImageWidth = 360f,
            fittedImageHeight = 240f
        ))
    }

    @Test
    fun `viewport state never enters exported editor parameters`() {
        val editorState = EditorState(light = LightAdjustments(exposure = 18f))
        val viewport = EditorViewportState(scale = 4f, offsetX = 120f, offsetY = -80f)

        val parameters = EditorRenderParameters.from(editorState)

        assertEquals(editorState, parameters.state)
        assertEquals(18f, parameters.state.light.exposure, 0.01f)
        assertEquals(TransformAdjustments(), parameters.state.transform)
        assertNotEquals(EditorViewportState(), viewport)
    }
}
