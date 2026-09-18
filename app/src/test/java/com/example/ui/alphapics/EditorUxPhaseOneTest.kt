package com.example.ui.alphapics

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.R
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class EditorUxPhaseOneTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `collapsing controls expands canvas and keeps tools save and state reachable`() {
        showEditor()
        val before = compose.onNodeWithTag("editor_canvas").fetchSemanticsNode().boundsInRoot.height
        compose.onNodeWithTag("editor_toggle_controls").performClick()
        compose.onNodeWithTag("editor_context_adjust").assertDoesNotExist()
        val after = compose.onNodeWithTag("editor_canvas").fetchSemanticsNode().boundsInRoot.height
        assertTrue(after > before + 100f)
        compose.onNodeWithTag("editor_tool_rail").assertIsDisplayed()
        compose.onNodeWithText("Save").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_fullscreen.png")
        compose.onNodeWithTag("editor_tool_filters").performClick()
        compose.onNodeWithTag("editor_context_filters").assertIsDisplayed()
    }

    @Test fun `crop system back never pops route and is ignored during image manipulation`() {
        var exits = 0
        lateinit var dispatcher: OnBackPressedDispatcher
        compose.setContent {
            dispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            AlphaPicsEditorScreen(R.drawable.alphapics_brand_logo, "crop", { exits++ }, {}, {})
        }
        awaitPhoto()
        val canvas = compose.onNodeWithTag("editor_canvas")
        canvas.performTouchInput { down(center); moveTo(center + Offset(18f, 8f)) }
        compose.runOnIdle { dispatcher.onBackPressed() }
        compose.onNodeWithTag("editor_context_crop").assertIsDisplayed()
        canvas.performTouchInput { up() }
        compose.runOnIdle { dispatcher.onBackPressed() }
        compose.onNodeWithTag("editor_context_adjust").assertIsDisplayed()
        assertEquals(0, exits)
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(1, exits)
    }

    @Test fun `zoom overlay appears on movement and expires without changing viewport`() {
        showEditor()
        compose.waitForIdle()
        val canvas = compose.onNodeWithTag("editor_canvas")
        compose.onNodeWithTag("editor_zoom_percentage").assertDoesNotExist()
        canvas.performTouchInput {
            pinch(
                start0 = center + Offset(-35f, 0f),
                end0 = center + Offset(-100f, 0f),
                start1 = center + Offset(35f, 0f),
                end1 = center + Offset(100f, 0f)
            )
        }
        // Deliver the motion events with the frame clock running; freeze only the
        // feedback timeout, after the real viewport update has reached composition.
        canvas.assert(SemanticsMatcher("live zoom has changed") {
            it.config[androidx.compose.ui.semantics.SemanticsProperties.StateDescription].startsWith("Zoom 100%").not()
        })
        compose.mainClock.autoAdvance = false
        val viewport = canvas.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.StateDescription]
        compose.onNodeWithTag("editor_zoom_percentage").assertIsDisplayed()
        compose.onNodeWithTag("editor_zoom_percentage").assertTextEquals(viewport.substringAfter("Zoom ").substringBefore(" ·"))
        compose.mainClock.advanceTimeBy(600)
        compose.onNodeWithTag("editor_zoom_percentage").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(300)
        compose.onNodeWithTag("editor_zoom_percentage").assertDoesNotExist()
        canvas.assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription, viewport))
        compose.mainClock.autoAdvance = true
    }

    @Test @Config(qualifiers = "w360dp-h640dp-port", sdk = [36])
    fun `narrow editor keeps controls separate and exposes real PDF option`() {
        showEditor()
        compose.onNodeWithContentDescription("Back").assertIsDisplayed()
        compose.onNodeWithTag("editor_tool_rail").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_compact_phone.png")
        compose.onNodeWithText("Save").performClick()
        compose.onNodeWithText("PDF").performClick()
        compose.onNodeWithText("Save PDF to Downloads").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_export_pdf.png")
    }

    @Test @Config(qualifiers = "w800dp-h360dp-land", sdk = [36])
    fun `landscape retains canvas and scrollable controls without clipping save`() {
        showEditor()
        val height = compose.onNodeWithTag("editor_canvas").fetchSemanticsNode().boundsInRoot.height
        assertTrue(height > 80f)
        compose.onNodeWithText("Save").assertIsDisplayed()
        compose.onNodeWithTag("editor_tool_rail").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_landscape.png")
    }

    private fun showEditor() {
        compose.setContent { AlphaPicsEditorScreen(R.drawable.alphapics_brand_logo, "adjust", {}, {}, {}) }
        awaitPhoto()
    }
    private fun awaitPhoto() = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag("editor_bitmap_preview").fetchSemanticsNodes().isNotEmpty()
    }
}
