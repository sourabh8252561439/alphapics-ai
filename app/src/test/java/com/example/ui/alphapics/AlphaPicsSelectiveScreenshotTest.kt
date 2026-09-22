package com.example.ui.alphapics

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.example.editor.EditorState
import com.example.editor.RadialMaskShape
import com.example.editor.SelectiveAdjustmentLayer
import com.example.editor.SelectiveAdjustmentValues
import com.example.editor.SelectiveAdjustments
import com.example.editor.SelectiveMaskType
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsSelectiveScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun selective_empty_state_is_compact_and_honest() {
        setEditor(EditorState())

        composeTestRule.onNodeWithTag("editor_context_selective").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reusable masks").assertIsDisplayed()
        composeTestRule.onNodeWithText("People only · On device").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("Apply").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("Cancel").fetchSemanticsNodes().size)
        capture("editor_selective_empty.png")
    }

    @Test
    fun selective_radial_state_exposes_geometry_and_adjustments() {
        val layer = SelectiveAdjustmentLayer(
            id = 7L,
            type = SelectiveMaskType.RADIAL,
            name = "Face light",
            radial = RadialMaskShape(radiusX = 0.28f, radiusY = 0.38f, feather = 52f),
            adjustments = SelectiveAdjustmentValues(exposure = 24f, contrast = 8f)
        )
        setEditor(
            EditorState(
                selective = SelectiveAdjustments(layers = listOf(layer), activeLayerId = layer.id)
            )
        )

        composeTestRule.onNodeWithTag("editor_selective_layer_7").assertIsSelected()
        composeTestRule.onNodeWithTag("editor_selective_tab_adjust").performClick()
        // The compact inspector scrolls independently of the photo canvas.
        composeTestRule.onNodeWithText("Exposure").performScrollTo().assertIsDisplayed()
        awaitCurrentPreview()
        capture("editor_selective_radial.png")
    }

    @Test
    fun one_brush_drag_creates_one_history_step() {
        setEditor(EditorState())
        composeTestRule.onNodeWithTag("editor_selective_add_brush").performClick()
        composeTestRule.onNodeWithTag("editor_selective_layer_1").assertIsSelected()

        composeTestRule.onNodeWithTag("editor_canvas").performTouchInput {
            swipe(center.copy(x = center.x - 48f), center.copy(x = center.x + 48f), 280L)
        }

        composeTestRule.onNodeWithTag("editor_more_actions").performClick()
        composeTestRule.onNodeWithTag("editor_secondary_history").performClick()
        assertEquals(
            1,
            composeTestRule.onAllNodesWithText("Selective brush", substring = true)
                .fetchSemanticsNodes().size
        )
    }

    @Test
    fun person_mask_is_named_honestly_and_requests_analysis() {
        setEditor(EditorState())
        composeTestRule.onNodeWithTag("editor_selective_add_subject").performClick()

        composeTestRule.onNodeWithText("People only · On device").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_selective_analyze_person").performScrollTo().assertIsDisplayed()
    }

    private fun setEditor(state: EditorState) {
        composeTestRule.setContent {
            AlphaPicsEditorScreen(
                imageModel = loadPortraitFixture(),
                initialToolId = "selective",
                onBack = {},
                onChoosePhoto = {},
                onOpenCamera = {},
                initialEditorState = state
            )
        }
        composeTestRule.waitForIdle()
    }

    private fun awaitCurrentPreview() {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_current_processed_preview")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
    }

    private fun capture(fileName: String) {
        composeTestRule.onNodeWithTag("alphapics_editor_workspace").captureRoboImage(
            filePath = "src/test/screenshots/$fileName"
        )
    }

    private fun loadPortraitFixture(): Bitmap =
        requireNotNull(javaClass.classLoader?.getResourceAsStream("portrait_fixture.png")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }
}
