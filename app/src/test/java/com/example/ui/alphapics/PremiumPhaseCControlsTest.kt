package com.example.ui.alphapics

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.editor.*
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.example.ui.alphapics.photo.AlphaPicsPhotoUtilityScreen
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h851dp-port", sdk = [36])
class PremiumPhaseCControlsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `format works without person analysis and survives crop workspace round trip`() {
        compose.setContent { AlphaPicsEditorScreen(R.drawable.alphapics_brand_logo, "background", {}, {}, {}) }
        compose.onNodeWithTag("editor_background_format_four_five").performClick()
        awaitFrame()
        compose.onNodeWithTag("editor_background_format_four_five").assertIsSelected()
        compose.onNodeWithTag("editor_background_loading").assertDoesNotExist()
        compose.onRoot().captureRoboImage("src/test/screenshots/editor_background_format.png")
        compose.onNodeWithTag("editor_tool_crop").performScrollTo().performClick()
        compose.onNodeWithTag("editor_context_crop").assertIsDisplayed()
        compose.onNodeWithTag("editor_tool_background").performScrollTo().performClick()
        awaitFrame()
        compose.onNodeWithTag("editor_background_format_four_five").assertIsSelected()
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithTag("editor_background_format_original").assertIsSelected()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").performClick()
        compose.onNodeWithTag("editor_background_format_four_five").assertIsSelected()
    }

    @Test fun `photo blur uses one wide live slider with one drag history`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = File(context.cacheDir, "phase_c_replacement.png")
        requireNotNull(javaClass.classLoader!!.getResourceAsStream("background_fixture.png")).use { input ->
            file.outputStream().use(input::copyTo)
        }
        val photo = requireNotNull(javaClass.classLoader!!.getResourceAsStream("portrait_fixture.png")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }
        try {
            compose.setContent {
                AlphaPicsEditorScreen(photo, "background", {}, {}, {}, initialEditorState = EditorState(
                    background = BackgroundAdjustments(mode = BackgroundMode.IMAGE, customImageUri = Uri.fromFile(file).toString())),
                    visionProcessor = object : LocalVisionProcessor {
                        override suspend fun detectFaces(bitmap: Bitmap) = emptyList<LocalFaceDetection>()
                        override suspend fun segmentPerson(bitmap: Bitmap) = PersonSegmentationMask(64, 64, FloatArray(64 * 64) { index ->
                            val x = (index % 64 + .5f) / 64f
                            val y = (index / 64 + .5f) / 64f
                            fun oval(cy: Float, rx: Float, ry: Float): Float {
                                val dx = (x - .5f) / rx; val dy = (y - cy) / ry
                                return ((1.08f - kotlin.math.sqrt(dx * dx + dy * dy)) / .18f).coerceIn(0f, 1f)
                            }
                            maxOf(oval(.27f, .20f, .25f), oval(.73f, .37f, .48f))
                        })
                    })
            }
            awaitFrame()
            val slider = compose.onNodeWithContentDescription("Background blur")
            slider.assertIsDisplayed()
            assertTrue(slider.fetchSemanticsNode().boundsInRoot.width >
                compose.onNodeWithTag("editor_canvas").fetchSemanticsNode().boundsInRoot.width * .85f)
            slider.performTouchInput { down(centerLeft); moveTo(centerRight); up() }
            awaitFrame()
            assertTrue(slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current > 90f)
            compose.onRoot().captureRoboImage("src/test/screenshots/editor_background_blur.png")
            compose.onNodeWithContentDescription("Undo").performClick()
            assertEquals(0f, slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
            compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        } finally { file.delete() }
    }

    @Test @Config(qualifiers = "w360dp-h640dp-port", sdk = [36])
    fun `narrow utility keeps photo and export visible`() = utility("phase_c_utility_narrow.png")

    @Test @Config(qualifiers = "w851dp-h393dp-land", sdk = [36])
    fun `landscape utility keeps photo and export visible`() = utility("phase_c_utility_landscape.png")

    private fun utility(capture: String) {
        compose.setContent { AlphaPicsPhotoUtilityScreen(R.drawable.alphapics_brand_logo, "convert", {}, {}, {}) }
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("photo_utility_preview").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("photo_utility_export").assertIsDisplayed()
        val canvas = compose.onNodeWithTag("photo_utility_canvas").fetchSemanticsNode().boundsInRoot
        assertTrue("Photo canvas must not collapse", canvas.height > 90f)
        compose.onRoot().captureRoboImage("src/test/screenshots/$capture")
    }

    private fun awaitFrame() = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag("editor_current_processed_preview").fetchSemanticsNodes().isNotEmpty()
    }
}
