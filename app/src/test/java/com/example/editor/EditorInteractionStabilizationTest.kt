package com.example.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorInteractionStabilizationTest {

    @Test
    fun `undo directly reverses an interaction that has not reached its idle commit`() {
        val session = EditorSession()
        session.updateWorkingState { state ->
            state.copy(color = state.color.copy(vibrance = 42f))
        }

        assertTrue(session.canUndo)
        assertTrue(session.undo())
        assertEquals(0f, session.state.color.vibrance, 0.01f)
        assertEquals(0f, session.workingState.color.vibrance, 0.01f)
        assertTrue(session.canRedo)
        assertTrue(session.redo())
        assertEquals(42f, session.state.color.vibrance, 0.01f)
    }

    @Test
    fun `one slider drag creates exactly one undo operation`() {
        val session = EditorSession()

        repeat(60) { step ->
            session.updateWorkingState { state ->
                state.copy(light = state.light.copy(exposure = step.toFloat()))
            }
        }
        assertTrue(session.finishInteraction("Exposure"))

        assertEquals(2, session.historyEntries.size)
        assertEquals("Exposure", session.historyEntries.last().label)
        assertEquals(59f, session.state.light.exposure, 0.01f)
        assertTrue(session.undo())
        assertEquals(0f, session.state.light.exposure, 0.01f)
        assertFalse(session.canUndo)
    }

    @Test
    fun `twenty mixed operations undo and redo in chronological order`() {
        val session = EditorSession()
        val snapshots = mutableListOf(EditorState())

        repeat(20) { index ->
            val next = when (index % 5) {
                0 -> session.state.copy(light = session.state.light.copy(exposure = index + 1f))
                1 -> session.state.copy(color = session.state.color.copy(warmth = index + 1f))
                2 -> session.state.copy(detail = session.state.detail.copy(clarity = index + 1f))
                3 -> session.state.copy(filter = FilterAdjustment(presetId = "warm", intensity = index + 50f))
                else -> session.state.copy(transform = session.state.transform.copy(straightenDegrees = index.toFloat()))
            }
            session.applyState(next, "Operation ${index + 1}")
            snapshots += next
        }

        for (expectedIndex in 19 downTo 0) {
            assertTrue("undo ${20 - expectedIndex}", session.undo())
            assertEquals(snapshots[expectedIndex], session.state)
        }
        assertFalse(session.canUndo)

        for (expectedIndex in 1..20) {
            assertTrue("redo $expectedIndex", session.redo())
            assertEquals(snapshots[expectedIndex], session.state)
        }
        assertFalse(session.canRedo)
    }

    @Test
    fun `one brush stroke is one operation regardless of point count`() {
        val session = EditorSession()
        val stroke = RetouchStroke(
            mode = LocalRetouchMode.HEAL,
            points = List(80) { index ->
                RetouchPoint(index / 100f, index / 120f)
            },
            size = 9f,
            feather = 50f,
            strength = 65f
        )

        session.updateWorkingState { state ->
            state.copy(retouch = state.retouch.append(stroke))
        }
        assertTrue(session.finishInteraction("Retouch stroke"))

        assertEquals(1, session.state.retouch.strokes.size)
        assertEquals(2, session.historyEntries.size)
        assertTrue(session.undo())
        assertTrue(session.state.retouch.strokes.isEmpty())
    }

    @Test
    fun `one filter tap creates exactly one undo operation`() {
        val session = EditorSession()

        session.updateWorkingState { state ->
            state.copy(filter = FilterAdjustment(presetId = "warm", intensity = 72f))
        }
        assertTrue(session.finishInteraction("Warm filter"))

        assertEquals(2, session.historyEntries.size)
        assertEquals("Warm filter", session.historyEntries.last().label)
        assertEquals("warm", session.state.filter.presetId)
        assertTrue(session.undo())
        assertEquals(FilterAdjustment(), session.state.filter)
        assertFalse(session.canUndo)
    }

    @Test
    fun `continuous text entry creates one undo operation when editing finishes`() {
        val session = EditorSession()

        listOf("A", "Al", "Alp", "Alpha", "AlphaPics").forEach { draft ->
            session.updateWorkingState { state ->
                state.copy(overlays = state.overlays.copy(textDraft = draft))
            }
        }
        assertTrue(session.finishInteraction("Edit text"))

        assertEquals(2, session.historyEntries.size)
        assertEquals("AlphaPics", session.state.overlays.textDraft)
        assertTrue(session.undo())
        assertEquals(OverlayAdjustments().textDraft, session.state.overlays.textDraft)
        assertFalse(session.canUndo)
    }

    @Test
    fun `render parameters ignore tool chrome but preserve every pixel operation`() {
        val rendered = EditorState(
            light = LightAdjustments(exposure = 12f),
            detail = DetailAdjustments(clarity = 18f),
            retouch = RetouchAdjustments(
                strokes = listOf(
                    RetouchStroke(
                        mode = LocalRetouchMode.BLUR,
                        points = listOf(RetouchPoint(0.4f, 0.5f)),
                        size = 8f,
                        feather = 45f,
                        strength = 50f
                    )
                ),
                activeMode = LocalRetouchMode.CLONE,
                brushSize = 24f,
                showMask = true
            ),
            overlays = OverlayAdjustments(activeTool = OverlayToolMode.DRAW, drawSize = 20f)
        )
        val chromeOnlyChange = rendered.copy(
            retouch = rendered.retouch.copy(activeMode = LocalRetouchMode.RED_EYE, brushSize = 3f),
            overlays = rendered.overlays.copy(activeTool = OverlayToolMode.STICKER, drawSize = 2f)
        )

        assertEquals(
            EditorRenderParameters.from(rendered),
            EditorRenderParameters.from(chromeOnlyChange)
        )
        assertEquals(rendered.retouch.strokes, EditorRenderParameters.from(rendered).state.retouch.strokes)
        assertEquals(12f, EditorRenderParameters.from(rendered).state.light.exposure, 0.01f)
        assertEquals(18f, EditorRenderParameters.from(rendered).state.detail.clarity, 0.01f)
    }
}
