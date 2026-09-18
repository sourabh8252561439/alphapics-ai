package com.example.ui.alphapics

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
import com.example.R
import com.example.editor.EditorViewportState
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsEditorInteractionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `pinch pan and double tap update only the canvas viewport`() {
        setEditor()
        awaitBitmapPreview()
        val canvas = composeTestRule.onNodeWithTag("editor_canvas")

        canvas.performTouchInput {
            pinch(
                start0 = center + Offset(-24f, 0f),
                end0 = center + Offset(-110f, 0f),
                start1 = center + Offset(24f, 0f),
                end1 = center + Offset(110f, 0f)
            )
        }
        canvas.assert(zoomIsNotFit())

        canvas.performTouchInput {
            swipe(center, center + Offset(64f, 36f), durationMillis = 240)
        }
        canvas.assert(panIsNotOrigin())

        canvas.performTouchInput { doubleClick(center) }
        canvas.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription,
                "Zoom 100% · Pan 0,0"
            )
        )
    }

    @Test
    fun `viewport persists across tool switches and inspectors have no generic apply cancel`() {
        setEditor(initialViewport = EditorViewportState(scale = 2f))
        awaitBitmapPreview()

        composeTestRule.onNodeWithTag("editor_canvas").assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription,
                "Zoom 200% · Pan 0,0"
            )
        )
        composeTestRule.onAllNodesWithText("Apply").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Cancel").assertCountEquals(0)

        composeTestRule.onNodeWithTag("editor_tool_filters").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("editor_context_filters").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_canvas").assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription,
                "Zoom 200% · Pan 0,0"
            )
        )
    }

    @Test
    fun `zoomed editor state has no clipping after inspector action removal`() {
        setEditor(initialViewport = EditorViewportState(scale = 2f, offsetX = 36f))
        awaitBitmapPreview()

        composeTestRule.onNodeWithTag("alphapics_editor_workspace").captureRoboImage(
            filePath = "src/test/screenshots/editor_zoomed.png"
        )
    }

    private fun setEditor(initialViewport: EditorViewportState = EditorViewportState()) {
        composeTestRule.setContent {
            AlphaPicsEditorScreen(
                imageModel = R.drawable.alphapics_brand_logo,
                initialToolId = "adjust",
                onBack = {},
                onChoosePhoto = {},
                onOpenCamera = {},
                initialViewportState = initialViewport
            )
        }
    }

    private fun awaitBitmapPreview() {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_bitmap_preview")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
    }

    private fun zoomIsNotFit() = SemanticsMatcher("canvas is zoomed") { node ->
        node.config[SemanticsProperties.StateDescription]
            ?.startsWith("Zoom 100%") == false
    }

    private fun panIsNotOrigin() = SemanticsMatcher("canvas pan changed") { node ->
        node.config[SemanticsProperties.StateDescription]
            ?.endsWith("Pan 0,0") == false
    }
}
