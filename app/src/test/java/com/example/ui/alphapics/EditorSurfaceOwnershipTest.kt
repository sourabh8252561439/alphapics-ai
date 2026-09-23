package com.example.ui.alphapics

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.example.R
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.example.ui.alphapics.editor.AlphaPicsEditorTool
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
@Config(sdk = [36], qualifiers = "w393dp-h851dp-mdpi")
class EditorSurfaceOwnershipTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `empty editor only launches photo or camera not duplicate utility workflows`() {
        val events = mutableListOf<String>()
        compose.setContent {
            AlphaPicsEditorScreen(null, "adjust", {}, { events += "photo" }, { events += "camera" },
                onOpenCollage = { events += "forbidden collage" },
                onOpenPhotoUtilities = { events += "forbidden utilities" },
                onOpenProductStudio = { events += "forbidden product" })
        }
        compose.onNodeWithTag("workspace_choose_photo").assertIsDisplayed().performClick()
        compose.onNodeWithTag("workspace_camera").assertIsDisplayed().performClick()
        assertEquals(listOf("photo", "camera"), events)
        listOf("editor_open_collage", "editor_open_photo_utilities", "editor_open_product_studio").forEach {
            compose.onNodeWithTag(it).assertDoesNotExist()
        }
        assertNoPrimaryNavigation()
        compose.onRoot().captureRoboImage("src/test/screenshots/ia_editor_empty.png")
    }

    @Test fun `primary rail resolves each working operation and canonical title`() {
        setEditor()
        AlphaPicsEditorTool.primaryTools.forEach { tool ->
            compose.onNodeWithTag("editor_tool_${tool.id}").performScrollTo().assertIsDisplayed()
                .assertTextContains(tool.label).performClick()
            compose.onNodeWithTag("editor_context_${tool.id}").assertIsDisplayed()
        }
        assertNoPrimaryNavigation()
        compose.onNodeWithTag("editor_tool_portrait").performScrollTo().performClick()
        compose.onRoot().captureRoboImage("src/test/screenshots/ia_editor_rail.png")
    }

    @Test fun `Edit History secondary action preserves real preset undo and redo`() {
        setEditor(preset = "natural")
        compose.onNodeWithContentDescription("Undo").assertIsEnabled()
        openHistory()
        compose.onNodeWithTag("editor_history_panel").assertIsDisplayed()
        compose.onNodeWithText("Edit History").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/ia_editor_history.png")
        compose.onNodeWithContentDescription("Undo").performClick().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").assertIsEnabled().performClick()
        compose.onNodeWithContentDescription("Undo").assertIsEnabled()
        compose.onNodeWithTag("editor_tool_filters").performScrollTo().performClick()
        compose.onNodeWithTag("editor_context_filters").assertIsDisplayed()
        assertNoPrimaryNavigation()
    }

    @Test fun `initial Create selection reveals its rail item without a manual scroll`() {
        setEditor(toolId = "text")
        compose.onNodeWithTag("editor_context_text").assertIsDisplayed()
        compose.onNodeWithTag("editor_tool_text").assertIsSelected()
        assertControlBounds("editor_tool_text")
    }

    @Test fun `initial Selective selection reveals the final rail item without a manual scroll`() {
        setEditor(toolId = "selective")
        compose.onNodeWithTag("editor_context_selective").assertIsDisplayed()
        compose.onNodeWithTag("editor_tool_selective").assertIsSelected()
        assertControlBounds("editor_tool_selective")
    }

    @Test @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun `narrow editor secondary action and full canonical tool label stay in bounds`() {
        setEditor()
        compose.onNodeWithTag("editor_tool_portrait").performScrollTo().performClick()
        assertControlBounds("editor_tool_portrait")
        assertControlBounds("editor_more_actions")
        compose.onRoot().captureRoboImage("src/test/screenshots/ia_editor_narrow.png")
        openHistory()
        compose.onNodeWithTag("editor_context_history").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun `large font keeps secondary menu and primary operations usable`() {
        setEditor(fontScale = 1.5f)
        compose.onNodeWithTag("editor_tool_portrait").performScrollTo().performClick()
        assertControlBounds("editor_tool_portrait")
        compose.onNodeWithTag("editor_more_actions").performClick()
        compose.onNodeWithTag("editor_secondary_history").assertIsDisplayed().assertTextContains("Edit History")
        compose.onNodeWithTag("editor_secondary_magic-eraser").assertDoesNotExist()
        compose.onRoot().captureRoboImage("src/test/screenshots/ia_editor_large_type.png")
        compose.onNodeWithTag("editor_secondary_history").performClick()
        compose.onNodeWithTag("editor_context_history").assertIsDisplayed()
    }

    private fun openHistory() {
        compose.onNodeWithTag("editor_more_actions").performClick()
        compose.onNodeWithTag("editor_secondary_magic-eraser").assertDoesNotExist()
        compose.onNodeWithTag("editor_secondary_history").assertIsDisplayed().performClick()
    }

    private fun assertNoPrimaryNavigation() {
        compose.onNodeWithTag("editor_tool_remove").assertDoesNotExist()
        compose.onNodeWithTag("editor_tool_history").assertDoesNotExist()
    }

    private fun assertControlBounds(tag: String) {
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val control = compose.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("$tag outside screen: $control", control.left >= root.left && control.right <= root.right)
        assertTrue("$tag has undersized target", control.height >= 48f && control.width >= 48f)
    }

    private fun setEditor(fontScale: Float = 1f, preset: String? = null, toolId: String = "adjust") {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                AlphaPicsEditorScreen(R.drawable.alphapics_brand_logo, toolId, {}, {}, {},
                    initialDiscoveryPresetId = preset)
            }
        }
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("editor_bitmap_preview").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
