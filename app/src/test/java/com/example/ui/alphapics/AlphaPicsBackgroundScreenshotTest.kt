package com.example.ui.alphapics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.editor.BackgroundAdjustments
import com.example.editor.BackgroundMode
import com.example.editor.EditorState
import com.example.editor.LocalFaceDetection
import com.example.editor.LocalVisionProcessor
import com.example.editor.NormalizedVisionPoint
import com.example.editor.NormalizedVisionRect
import com.example.editor.PersonSegmentationMask
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.delay
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.sqrt

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBackgroundScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun background_not_analyzed_state() {
        setBackgroundContent(vision = FakeVision(personMask()))
        composeTestRule.onNodeWithTag("editor_background_analyze").assertIsDisplayed()
        capture("editor_background_analyze.png")
    }

    @Test
    fun background_loading_state_is_real_and_indeterminate() {
        setBackgroundContent(vision = FakeVision(personMask(), delayMillis = 60_000L))
        composeTestRule.onNodeWithTag("editor_background_analyze").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_background_loading")
                .fetchSemanticsNodes().isNotEmpty()
        }
        capture("editor_background_loading.png")
    }

    @Test
    fun background_transparent_ready_state() {
        setBackgroundContent(
            state = EditorState(
                background = BackgroundAdjustments(mode = BackgroundMode.TRANSPARENT)
            ),
            vision = FakeVision(personMask())
        )
        awaitReadyPreview()
        composeTestRule.onNodeWithTag("editor_transparency_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_background_mode_transparent").assertIsSelected()
        capture("editor_background_transparent.png")
    }

    @Test
    fun background_solid_replacement_state() {
        setBackgroundContent(
            state = EditorState(
                background = BackgroundAdjustments(
                    mode = BackgroundMode.SOLID,
                    solidColorArgb = 0xFF143A66
                )
            ),
            vision = FakeVision(personMask())
        )
        awaitReadyPreview()
        composeTestRule.onNodeWithTag("editor_background_mode_solid").assertIsSelected()
        capture("editor_background_solid.png")
    }

    @Test
    fun background_custom_photo_replacement_state() {
        val replacement = testResourceFile("background_fixture.png")
        setBackgroundContent(
            state = EditorState(
                background = BackgroundAdjustments(
                    mode = BackgroundMode.IMAGE,
                    customImageUri = Uri.fromFile(replacement).toString()
                )
            ),
            vision = FakeVision(personMask())
        )
        awaitReadyPreview()
        composeTestRule.onNodeWithTag("editor_background_mode_image").assertIsSelected()
        composeTestRule.onNodeWithTag("editor_background_choose_photo").assertIsDisplayed()
        capture("editor_background_photo.png")
    }

    @Test
    fun background_edge_refinement_state() {
        setBackgroundContent(
            state = EditorState(
                background = BackgroundAdjustments(
                    mode = BackgroundMode.SOLID,
                    solidColorArgb = 0xFF10141D,
                    threshold = 0.68f,
                    edgeSoftness = 0.24f
                )
            ),
            vision = FakeVision(personMask())
        )
        awaitReadyPreview()
        composeTestRule.onNodeWithTag("editor_background_tab_edges").performScrollTo().performClick()
        capture("editor_background_edges.png")
    }

    @Test
    fun background_no_person_state_is_honest() {
        setBackgroundContent(
            vision = FakeVision(PersonSegmentationMask(16, 16, FloatArray(16 * 16)))
        )
        composeTestRule.onNodeWithTag("editor_background_analyze").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_background_message")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("editor_background_retry").assertIsDisplayed()
        capture("editor_background_no_person.png")
    }

    @Test
    fun background_error_state_is_honest() {
        setBackgroundContent(vision = FakeVision(personMask(), shouldFail = true))
        composeTestRule.onNodeWithTag("editor_background_analyze").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_background_message")
                .fetchSemanticsNodes().isNotEmpty()
        }
        capture("editor_background_error.png")
    }

    @Test
    fun portrait_find_face_aligns_the_existing_manual_guide() {
        val face = LocalFaceDetection(
            bounds = NormalizedVisionRect(0.30f, 0.12f, 0.70f, 0.74f),
            leftEye = NormalizedVisionPoint(0.42f, 0.35f),
            rightEye = NormalizedVisionPoint(0.58f, 0.35f),
            mouth = NormalizedVisionPoint(0.50f, 0.58f)
        )
        val photo = loadPortraitFixture()
        composeTestRule.setContent {
            AlphaPicsEditorScreen(
                imageModel = photo,
                initialToolId = "portrait",
                onBack = {},
                onChoosePhoto = {},
                onOpenCamera = {},
                visionProcessor = FakeVision(personMask(), faces = listOf(face))
            )
        }

        composeTestRule.onNodeWithTag("editor_portrait_find_face").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_portrait_face_status")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_current_processed_preview")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("portrait_face_guide").assertIsDisplayed()
        composeTestRule.onNodeWithTag("alphapics_editor_workspace").captureRoboImage(
            filePath = "src/test/screenshots/editor_portrait_face_detected.png"
        )
    }

    private fun setBackgroundContent(
        state: EditorState = EditorState(),
        vision: LocalVisionProcessor
    ) {
        val photo = loadPortraitFixture()
        composeTestRule.setContent {
            AlphaPicsEditorScreen(
                imageModel = photo,
                initialToolId = "background",
                onBack = {},
                onChoosePhoto = {},
                onOpenCamera = {},
                initialEditorState = state,
                visionProcessor = vision
            )
        }
        composeTestRule.onNodeWithTag("editor_context_background").assertIsDisplayed()
    }

    private fun awaitReadyPreview() {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("editor_background_ready")
                .fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onAllNodesWithTag("editor_current_processed_preview")
                    .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun capture(fileName: String) {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("alphapics_editor_workspace").captureRoboImage(
            filePath = "src/test/screenshots/$fileName"
        )
    }

    private fun loadPortraitFixture(): Bitmap =
        requireNotNull(javaClass.classLoader?.getResourceAsStream("portrait_fixture.png")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }

    private fun testResourceFile(name: String): File {
        val target = File(context.cacheDir, "phase15_$name")
        requireNotNull(javaClass.classLoader?.getResourceAsStream(name)).use { input ->
            target.outputStream().use(input::copyTo)
        }
        return target
    }

    private fun personMask(): PersonSegmentationMask {
        val width = 64
        val height = 64
        val values = FloatArray(width * height) { index ->
            val x = index % width
            val y = index / width
            val normalizedX = (x + 0.5f) / width.toFloat()
            val normalizedY = (y + 0.5f) / height.toFloat()
            val head = ellipseConfidence(normalizedX, normalizedY, 0.5f, 0.27f, 0.20f, 0.25f)
            val body = ellipseConfidence(normalizedX, normalizedY, 0.5f, 0.73f, 0.37f, 0.48f)
            maxOf(head, body)
        }
        assertTrue(values.any { it > 0.9f })
        return PersonSegmentationMask(width, height, values)
    }

    private fun ellipseConfidence(
        x: Float,
        y: Float,
        centerX: Float,
        centerY: Float,
        radiusX: Float,
        radiusY: Float
    ): Float {
        val distance = sqrt(
            ((x - centerX) / radiusX) * ((x - centerX) / radiusX) +
                ((y - centerY) / radiusY) * ((y - centerY) / radiusY)
        )
        return ((1.08f - distance) / 0.18f).coerceIn(0f, 1f)
    }

    private class FakeVision(
        private val mask: PersonSegmentationMask,
        private val faces: List<LocalFaceDetection> = emptyList(),
        private val shouldFail: Boolean = false,
        private val delayMillis: Long = 0L
    ) : LocalVisionProcessor {
        override suspend fun detectFaces(bitmap: Bitmap): List<LocalFaceDetection> {
            if (shouldFail) error("test face failure")
            if (delayMillis > 0) delay(delayMillis)
            return faces
        }

        override suspend fun segmentPerson(bitmap: Bitmap): PersonSegmentationMask {
            if (shouldFail) error("test segmentation failure")
            if (delayMillis > 0) delay(delayMillis)
            return mask
        }
    }
}
