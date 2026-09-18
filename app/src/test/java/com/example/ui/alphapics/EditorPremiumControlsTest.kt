package com.example.ui.alphapics

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.R
import com.example.editor.EditorState
import com.example.editor.HslAdjustments
import com.example.editor.HslChannelAdjustment
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h851dp-port", sdk = [36])
class EditorPremiumControlsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `histogram is absent and selecting HSL controls makes no edit`() {
        showEditor()
        compose.onNodeWithTag("editor_adjust_tab_histogram").assertDoesNotExist()
        compose.onNodeWithTag("editor_histogram").assertDoesNotExist()
        compose.onNodeWithTag("editor_adjust_tab_hsl").performClick()
        compose.onNodeWithContentDescription("Blue channel").performClick()
        compose.onNodeWithTag("hsl_parameter_Saturation").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        assertWideSlider("Saturation")
    }

    @Test fun `HSL drag makes one undo and parameter switching preserves its value`() {
        showEditor()
        compose.onNodeWithTag("editor_adjust_tab_hsl").performClick()
        val slider = compose.onNodeWithContentDescription("Hue")
        slider.performTouchInput { down(center); moveTo(centerRight); up() }
        compose.onNodeWithTag("hsl_parameter_Luminance").performClick()
        compose.onNodeWithTag("hsl_parameter_Hue").performClick()
        val edited = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
        assertTrue(edited > 50f)
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").assertIsEnabled()
        assertTrue(slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 0f)
    }

    @Test fun `grade has one wide slider and neutral guidance without automatic tint`() {
        showEditor()
        compose.onNodeWithTag("editor_adjust_tab_grade").performScrollTo().performClick()
        compose.onNodeWithTag("grade_parameter_Saturation").performClick()
        assertWideSlider("Saturation")
        compose.onNodeWithTag("grade_parameter_Hue").performClick()
        compose.onNodeWithText("Add saturation to see the tint").assertIsDisplayed()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
    }

    private fun assertWideSlider(label: String) {
        val width = compose.onNodeWithContentDescription(label).fetchSemanticsNode().boundsInRoot.width
        val canvasWidth = compose.onNodeWithTag("editor_canvas").fetchSemanticsNode().boundsInRoot.width
        assertTrue("slider should use at least 85% of canvas width", width >= canvasWidth * .85f)
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertCountEquals(1)
    }

    @Test fun `portrait HSL saturation shows photo and one full width control`() {
        val photo = requireNotNull(javaClass.classLoader?.getResourceAsStream("portrait_fixture.png")).use {
            requireNotNull(android.graphics.BitmapFactory.decodeStream(it))
        }
        compose.setContent {
            AlphaPicsEditorScreen(photo, "adjust", {}, {}, {}, initialEditorState = EditorState(
                hsl = HslAdjustments(blue = HslChannelAdjustment(saturation = 55f))))
        }
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("editor_current_processed_preview").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("editor_adjust_tab_hsl").performClick()
        compose.onNodeWithContentDescription("Blue channel").performClick()
        compose.onNodeWithTag("hsl_parameter_Saturation").performClick()
        assertWideSlider("Saturation")
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_hsl_portrait.png")
    }

    @Test @Config(qualifiers = "w360dp-h640dp-port", sdk = [36])
    fun `compact grade keeps hue guidance reachable without a larger inspector`() {
        showEditor()
        compose.onNodeWithTag("editor_adjust_tab_grade").performScrollTo().performClick()
        compose.onNodeWithTag("grade_parameter_Hue").performClick()
        // The inspector remains independently scrollable on a short phone.
        compose.onNodeWithContentDescription("Hue").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Add saturation to see the tint").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_grade_compact.png")
    }

    private fun showEditor() {
        compose.setContent { AlphaPicsEditorScreen(R.drawable.alphapics_brand_logo, "adjust", {}, {}, {}) }
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("editor_bitmap_preview").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
