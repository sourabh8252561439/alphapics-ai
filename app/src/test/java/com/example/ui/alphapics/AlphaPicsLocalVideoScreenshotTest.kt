package com.example.ui.alphapics

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.geometry.Offset
import androidx.core.view.drawToBitmap
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.ui.alphapics.video.AlphaPicsLocalVideoScreen
import com.example.video.LocalVideoTool
import com.example.video.VideoSourceInfo
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

abstract class LocalVideoScreenshotFixture {
    @get:Rule
    val composeTestRule = createComposeRule()

    private var sourceBitmap: Bitmap? = null

    @After
    fun releaseSource() {
        sourceBitmap?.recycle()
        sourceBitmap = null
    }

    protected fun capture(fileName: String, loaded: Boolean, tool: LocalVideoTool = LocalVideoTool.TRIM) {
        val showScreen = mutableStateOf(false)
        val frame = if (loaded) {
            BitmapFactory.decodeResource(
                ApplicationProvider.getApplicationContext<android.content.Context>().resources,
                R.drawable.alphapics_brand_logo
            ).also { sourceBitmap = it }
        } else null
        composeTestRule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .testTag("video_capture_surface")
            ) {
                if (showScreen.value) {
                    AlphaPicsLocalVideoScreen(
                        onBack = {},
                        initialSourceInfo = if (loaded) VideoSourceInfo(48_000, 1920, 1080, displayName = "Studio sample") else null,
                        initialPreviewFrame = frame,
                        initialTool = tool
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(Color(0xFF6A00FF)))
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.runOnIdle { showScreen.value = true }
        composeTestRule.onNodeWithTag(if (loaded) "video_canvas" else "video_empty").assertIsDisplayed()
        composeTestRule.waitForIdle()
        captureFullView(fileName)
    }

    protected fun setLoadedContent(tool: LocalVideoTool) {
        val frame = BitmapFactory.decodeResource(
            ApplicationProvider.getApplicationContext<android.content.Context>().resources,
            R.drawable.alphapics_brand_logo
        ).also { sourceBitmap = it }
        composeTestRule.setContent {
            AlphaPicsLocalVideoScreen(
                onBack = {},
                initialSourceInfo = VideoSourceInfo(48_000, 1920, 1080),
                initialPreviewFrame = frame,
                initialTool = tool
            )
        }
        composeTestRule.waitForIdle()
    }

    @SuppressLint("VisibleForTests")
    private fun captureFullView(fileName: String) {
        val node = composeTestRule.onNodeWithTag("video_capture_surface").fetchSemanticsNode()
        val view = (node.root as ViewRootForTest).view
        view.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
        view.rootView.invalidate()
        composeTestRule.waitForIdle()
        val image = view.drawToBitmap()
        try {
            image.captureRoboImage(filePath = "src/test/screenshots/$fileName")
        } finally {
            image.recycle()
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsLocalVideoEmptyScreenshotTest : LocalVideoScreenshotFixture() {
    @Test
    fun local_video_empty_state() = capture("local_video_empty.png", loaded = false)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsLocalVideoTrimScreenshotTest : LocalVideoScreenshotFixture() {
    @Test
    fun local_video_trim_workspace() = capture("local_video_trim.png", loaded = true)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsLocalVideoInteractionTest : LocalVideoScreenshotFixture() {
    @Test
    fun crop_cancel_and_speed_each_keep_one_history_step() {
        setLoadedContent(LocalVideoTool.CROP)
        val crop = composeTestRule.onNodeWithContentDescription("Edge crop")
        crop.performTouchInput { down(center); moveTo(Offset(width * .8f, centerY)); cancel() }
        composeTestRule.onNodeWithTag("video_tool_speed").performScrollTo().performClick()
        val speed = composeTestRule.onNodeWithContentDescription("Playback speed")
        speed.performTouchInput { down(center); moveTo(Offset(width * .7f, centerY)); up() }
        composeTestRule.onNodeWithTag("video_undo").performClick()
        speed.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "1.00×"))
        composeTestRule.onNodeWithTag("video_undo").performClick()
        composeTestRule.onNodeWithTag("video_tool_crop").performScrollTo().performClick()
        crop.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "0%"))
        composeTestRule.onNodeWithTag("video_redo").performClick()
        crop.assert(SemanticsMatcher("crop restored") {
            it.config[SemanticsProperties.ProgressBarRangeInfo].current > 20f
        })
    }

    @Test
    fun typing_finishes_as_one_group_when_switching_tools() {
        setLoadedContent(LocalVideoTool.TEXT)
        composeTestRule.onNodeWithTag("video_text").performClick()
        composeTestRule.onNodeWithTag("video_text_input").assertIsDisplayed()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("video_text_input").performTextReplacement("First")
        composeTestRule.mainClock.advanceTimeBy(32)
        composeTestRule.onNodeWithTag("video_text_input").performTextReplacement("First caption")
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.onNodeWithTag("video_tool_mute").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("video_undo").performClick()
        composeTestRule.onNodeWithTag("video_tool_text").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("video_text_input").assertTextContains("AlphaPics")
        composeTestRule.onNodeWithTag("video_redo").performClick()
        composeTestRule.onNodeWithTag("video_text_input").assertTextContains("First caption")
    }

    @Test
    fun mute_history_and_unsupported_gif_are_honest() {
        setLoadedContent(LocalVideoTool.MUTE)

        composeTestRule.onNodeWithTag("video_mute").performClick()
        composeTestRule.onNodeWithTag("video_mute").assertTextContains("Muted")
        composeTestRule.onNodeWithTag("video_undo").performClick()
        composeTestRule.onNodeWithTag("video_mute").assertTextContains("Keep audio")
        composeTestRule.onNodeWithTag("video_redo").performClick()
        composeTestRule.onNodeWithTag("video_mute").assertTextContains("Muted")

        composeTestRule.onNodeWithTag("video_tool_gif").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("video_inspector_gif").assertIsDisplayed()
        composeTestRule.onNodeWithTag("video_export").assertIsDisplayed()
    }
}
