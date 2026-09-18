package com.example.ui.alphapics

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.editor.EditorState
import com.example.editor.PortraitAdjustments
import com.example.editor.PortraitFrame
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
class AlphaPicsPortraitScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun portrait_frame_state() {
        capturePortrait(
            tabId = "frame",
            state = EditorState(),
            fileName = "editor_portrait_frame.png"
        )
        composeTestRule.onNodeWithText("Manual face guide · On device").assertIsDisplayed()
        composeTestRule.onNodeWithTag("portrait_face_guide").assertIsDisplayed()
    }

    @Test
    fun portrait_skin_state() {
        capturePortrait(
            tabId = "skin",
            state = EditorState(
                portrait = PortraitAdjustments(
                    frame = alignedFrame,
                    skinSmooth = 38f,
                    faceBrightness = 10f,
                    faceTone = 12f
                )
            ),
            fileName = "editor_portrait_skin.png"
        )
    }

    @Test
    fun portrait_features_state() {
        capturePortrait(
            tabId = "features",
            state = EditorState(
                portrait = PortraitAdjustments(
                    frame = alignedFrame,
                    eyeBrightness = 32f,
                    teethBrightness = 24f
                )
            ),
            fileName = "editor_portrait_features.png"
        )
        composeTestRule.onNodeWithTag("editor_portrait_blemish").assertIsDisplayed()
    }

    @Test
    fun portrait_focus_state() {
        capturePortrait(
            tabId = "focus",
            state = EditorState(
                portrait = PortraitAdjustments(frame = alignedFrame, portraitBlur = 34f)
            ),
            fileName = "editor_portrait_focus.png"
        )
        composeTestRule.onNodeWithText("Manual oval focus · no subject cutout").assertIsDisplayed()
    }

    @Test
    fun portrait_blemish_action_opens_the_existing_real_brush() {
        val photo = loadPortraitFixture()
        composeTestRule.setContent {
            AlphaPicsEditorScreen(
                imageModel = photo,
                initialToolId = "portrait",
                onBack = {},
                onChoosePhoto = {},
                onOpenCamera = {}
            )
        }

        composeTestRule.onNodeWithTag("editor_portrait_tab_features").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("editor_portrait_blemish").performClick()
        composeTestRule.onNodeWithTag("editor_context_retouch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_retouch_mode_blemish").assertIsSelected()
    }

    private fun capturePortrait(tabId: String, state: EditorState, fileName: String) {
        val photo = loadPortraitFixture()
        composeTestRule.setContent {
            AlphaPicsEditorScreen(
                imageModel = photo,
                initialToolId = "portrait",
                onBack = {},
                onChoosePhoto = {},
                onOpenCamera = {},
                initialEditorState = state
            )
        }

        composeTestRule.onNodeWithTag("editor_portrait_tab_$tabId").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        if (!state.portrait.isNeutral) {
            composeTestRule.waitUntil(timeoutMillis = 10_000) {
                composeTestRule.onAllNodesWithTag("editor_current_processed_preview")
                    .fetchSemanticsNodes().isNotEmpty()
            }
        }
        composeTestRule.onNodeWithTag("editor_context_portrait").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_tool_portrait").assertIsDisplayed()
        composeTestRule.onNodeWithTag("alphapics_editor_workspace").captureRoboImage(
            filePath = "src/test/screenshots/$fileName"
        )
    }

    private fun loadPortraitFixture(): Bitmap =
        requireNotNull(javaClass.classLoader?.getResourceAsStream("portrait_fixture.png")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }

    private companion object {
        val alignedFrame = PortraitFrame()
    }
}
