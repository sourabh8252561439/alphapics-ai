package com.example.ui.alphapics

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.example.ui.alphapics.editor.PortraitMakeupControls
import com.example.editor.PortraitAdjustments
import com.example.editor.PortraitMakeupCatalog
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
@Config(qualifiers = "w393dp-h851dp-port", sdk = [36])
class EditorPremiumFoundationControlsTest {
    @get:Rule val compose = createComposeRule()
    private fun show(tool: String) {
        val photo = javaClass.classLoader!!.getResourceAsStream("portrait_fixture.png")!!.use { BitmapFactory.decodeStream(it)!! }
        compose.setContent { AlphaPicsEditorScreen(photo, tool, {}, {}, {}) }
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("editor_bitmap_preview").fetchSemanticsNodes().isNotEmpty() }
    }
    @Test fun `family selection is navigation and filter tap makes one undo`() {
        show("filters")
        compose.onNodeWithTag("editor_filter_families").performScrollToNode(hasTestTag("editor_family_film"))
        compose.onNodeWithTag("editor_family_film").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithTag("editor_preset_p-film-1").performClick()
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("editor_filter_thumbnail_p-film-1", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("editor_preset_p-film-1").assertIsSelected()
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").performClick()
        compose.onNodeWithTag("editor_preset_p-film-1").assertIsSelected()
        // A ready first thumbnail does not mean the rest of the visible lazy row is ready.
        // Capture the actual finished family and latest photo, never loading placeholders.
        compose.waitUntil(15_000) {
            (1..6).all { index ->
                compose.onAllNodesWithTag("editor_filter_thumbnail_p-film-$index", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            } && compose.onAllNodesWithTag("editor_current_processed_preview").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_premium_filters.png")
    }
    @Test fun `face drag uses one full width control and one history step`() {
        show("portrait")
        compose.onNodeWithTag("editor_portrait_tab_face").performScrollTo().performClick()
        val slider = compose.onNodeWithContentDescription("Slim")
        slider.performTouchInput { down(center); moveTo(centerRight); up() }
        assertTrue(slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current > 40f)
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").performClick()
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("editor_current_processed_preview").fetchSemanticsNodes().isNotEmpty() }
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_portrait_reshape.png")
    }
    @Test fun `makeup look is a real edit and its intensity is independently undoable`() {
        show("portrait")
        compose.onNodeWithTag("editor_portrait_tab_makeup").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithTag("makeup-0-0").performClick()
        compose.onNodeWithContentDescription("Look intensity").performTouchInput { down(centerRight); moveTo(center); up() }
        compose.onNodeWithContentDescription("Undo").performClick()
        assertEquals(100f, compose.onNodeWithContentDescription("Look intensity").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").performClick()
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("editor_current_processed_preview").fetchSemanticsNodes().isNotEmpty() }
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_portrait_makeup.png")
    }
    @Test @Config(qualifiers = "w360dp-h640dp-port", sdk = [36])
    fun `beauty controls fit a narrow short phone`() {
        show("portrait")
        compose.onNodeWithTag("editor_portrait_tab_beauty").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Matte").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_portrait_beauty_compact.png")
    }

    @Test fun `individual makeup remains effective after reducing a look to zero`() {
        var portrait by mutableStateOf(PortraitAdjustments(makeup =
            PortraitMakeupCatalog.looks.first().adjustments.copy(strength = 0f)))
        compose.setContent { PortraitMakeupControls(portrait) { portrait = it } }
        compose.onNodeWithTag("portrait_makeup_sections").performScrollToNode(hasTestTag("portrait_makeup_Lips"))
        compose.onNodeWithTag("portrait_makeup_Lips").performClick()
        val control = compose.onNodeWithContentDescription("Lips")
        assertEquals(0f, control.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
        control.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) { it(75f) }
        compose.runOnIdle {
            assertFalse("The displayed lip control must not be defeated by hidden zero look strength", portrait.makeup.isNeutral)
            assertTrue(portrait.makeup.lip > 50f)
            assertEquals("Other components of the disabled look must remain off", 0f, portrait.makeup.foundation)
            assertEquals(0f, portrait.makeup.blush)
        }
    }
}
