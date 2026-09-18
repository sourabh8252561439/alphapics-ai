package com.example.ui.alphapics

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.core.view.drawToBitmap
import com.example.batchstudio.BatchOutputFormat
import com.example.batchstudio.BatchResizeMode
import com.example.batchstudio.BatchStudioSettings
import com.example.batchstudio.BatchStudioMode
import com.example.batchstudio.BatchStudioTool
import com.example.batchstudio.BatchStudioViewModel
import com.example.batchstudio.ProductBackgroundMode
import com.example.batchstudio.ProductRatio
import com.example.ui.alphapics.batchstudio.AlphaPicsBatchStudioScreen
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

abstract class BatchStudioScreenshotFixture {

    @get:Rule
    val composeTestRule = createComposeRule()

    protected val context: Context = ApplicationProvider.getApplicationContext()
    private val temporaryFiles = mutableListOf<File>()

    @After
    fun cleanUp() {
        temporaryFiles.forEach(File::delete)
    }

    protected fun captureState(
        fileName: String,
        tool: BatchStudioTool = BatchStudioTool.RESIZE,
        settings: BatchStudioSettings = BatchStudioSettings(),
        empty: Boolean = false,
        mode: BatchStudioMode = BatchStudioMode.BATCH
    ) {
        val viewModel = preparedViewModel(if (empty) null else settings)
        val showScreen = mutableStateOf(false)
        composeTestRule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .testTag("batch_studio_capture_surface")
            ) {
                if (showScreen.value) {
                    AlphaPicsBatchStudioScreen(
                        onBack = {},
                        onOpenBatchCompress = {},
                        onOpenBatchStudio = {},
                        initialTool = tool,
                        mode = mode,
                        viewModel = viewModel
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(ComposeColor(0xFF6A00FF)))
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.runOnIdle { showScreen.value = true }

        if (empty) {
            composeTestRule.onNodeWithTag("batch_studio_empty").assertIsDisplayed()
        } else {
            waitForPreview()
            composeTestRule.onNodeWithTag("batch_studio_items").assertIsDisplayed()
            composeTestRule.onNodeWithTag("batch_studio_inspector").assertIsDisplayed()
        }
        composeTestRule.waitForIdle()
        captureFullComposeView(fileName)
    }

    protected fun setInteractiveContent(
        initialTool: BatchStudioTool = BatchStudioTool.RESIZE,
        mode: BatchStudioMode = BatchStudioMode.BATCH
    ) {
        val viewModel = preparedViewModel(BatchStudioSettings())
        composeTestRule.setContent {
            AlphaPicsBatchStudioScreen(
                onBack = {},
                onOpenBatchCompress = {},
                onOpenBatchStudio = {},
                initialTool = initialTool,
                mode = mode,
                viewModel = viewModel
            )
        }
        waitForPreview()
    }

    protected fun createPhotoFile(name: String, color: Int): File {
        val file = File(context.cacheDir, name).also(temporaryFiles::add)
        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(color)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = Color.WHITE
                alpha = 205
            }
            drawCircle(350f, 115f, 80f, paint)
            paint.color = Color.rgb(4, 11, 30)
            paint.alpha = 225
            drawRect(40f, 205f, 440f, 280f, paint)
        }
        FileOutputStream(file).use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
        bitmap.recycle()
        return file
    }

    private fun preparedViewModel(settings: BatchStudioSettings?): BatchStudioViewModel {
        val application = ApplicationProvider.getApplicationContext<Application>()
        return BatchStudioViewModel(application).also { viewModel ->
            if (settings != null) {
                viewModel.setSelection(context, createBatchUris())
                runBlocking {
                    withTimeout(15_000) {
                        viewModel.items.filter { it.size == 3 }.first()
                    }
                }
                viewModel.updateSettings(settings)
            }
        }
    }

    private fun createBatchUris(): List<Uri> = listOf(
        Uri.fromFile(createPhotoFile("batch_studio_one.png", Color.rgb(20, 82, 178))),
        Uri.fromFile(createPhotoFile("batch_studio_two.png", Color.rgb(93, 44, 168))),
        Uri.fromFile(createPhotoFile("batch_studio_three.png", Color.rgb(10, 126, 142)))
    )

    private fun waitForPreview() {
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule.onAllNodesWithTag("batch_studio_preview_revision_1")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
    }

    @SuppressLint("VisibleForTests")
    private fun captureFullComposeView(fileName: String) {
        val node = composeTestRule.onNodeWithTag("batch_studio_capture_surface")
            .assertIsDisplayed()
            .fetchSemanticsNode()
        val view = (node.root as ViewRootForTest).view
        view.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
        view.rootView.invalidate()
        view.invalidate()
        composeTestRule.waitForIdle()
        val screenshot = view.drawToBitmap()
        try {
            screenshot.captureRoboImage(filePath = "src/test/screenshots/$fileName")
        } finally {
            screenshot.recycle()
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioEmptyScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_empty_state() = captureState("batch_studio_empty.png", empty = true)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioResizeScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_resize_workspace() = captureState(
        "batch_studio_resize.png",
        settings = BatchStudioSettings(resizeMode = BatchResizeMode.DIMENSIONS)
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioConvertScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_convert_workspace() = captureState(
        "batch_studio_convert.png",
        tool = BatchStudioTool.CONVERT,
        settings = BatchStudioSettings(outputFormat = BatchOutputFormat.PNG)
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioWatermarkScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_watermark_workspace() = captureState(
        "batch_studio_watermark.png",
        tool = BatchStudioTool.WATERMARK,
        settings = BatchStudioSettings(watermarkEnabled = true)
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioLogoScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_logo_workspace() {
        val logo = Uri.fromFile(createPhotoFile("batch_studio_logo.png", Color.rgb(231, 69, 91)))
        captureState(
            "batch_studio_logo.png",
            tool = BatchStudioTool.LOGO,
            settings = BatchStudioSettings(logoEnabled = true, logoUri = logo)
        )
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioPaddingScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_padding_workspace() = captureState(
        "batch_studio_padding.png",
        tool = BatchStudioTool.PADDING,
        settings = BatchStudioSettings(paddingEnabled = true)
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioPresetScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_preset_workspace() = captureState(
        "batch_studio_preset.png",
        tool = BatchStudioTool.PRESET,
        settings = BatchStudioSettings(presetEnabled = true)
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsBatchStudioInteractionTest : BatchStudioScreenshotFixture() {
    @Test
    fun batch_studio_undo_and_redo_restore_settings() {
        setInteractiveContent(BatchStudioTool.PADDING)

        composeTestRule.onNodeWithTag("batch_padding_enabled").performClick()
        composeTestRule.onNodeWithTag("batch_padding_enabled").assertIsSelected()
        composeTestRule.onNodeWithTag("batch_studio_undo").performClick()
        composeTestRule.onNodeWithTag("batch_padding_enabled").assertIsNotSelected()
        composeTestRule.onNodeWithTag("batch_studio_redo").performClick()
        composeTestRule.onNodeWithTag("batch_padding_enabled").assertIsSelected()
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsProductStudioEmptyScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun product_studio_empty_state() = captureState(
        "product_studio_empty.png",
        tool = BatchStudioTool.CROP,
        empty = true,
        mode = BatchStudioMode.PRODUCT
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsProductStudioCanvasScreenshotTest : BatchStudioScreenshotFixture() {
    @Test
    fun product_studio_canvas_workspace() = captureState(
        "product_studio_canvas.png",
        tool = BatchStudioTool.CANVAS,
        settings = BatchStudioSettings(
            cropRatio = ProductRatio.SQUARE,
            canvasEnabled = true,
            canvasRatio = ProductRatio.PORTRAIT,
            paddingEnabled = true,
            paddingPercent = 8f,
            productBackgroundMode = ProductBackgroundMode.ORIGINAL
        ),
        mode = BatchStudioMode.PRODUCT
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AlphaPicsProductStudioInteractionTest : BatchStudioScreenshotFixture() {
    @Test
    fun product_studio_exposes_honest_background_and_preserves_settings_history() {
        setInteractiveContent(BatchStudioTool.BACKGROUND, BatchStudioMode.PRODUCT)

        composeTestRule.onNodeWithTag("product_background_solid").performClick()
        composeTestRule.onNodeWithTag("product_background_solid").assertIsSelected()
        composeTestRule.onNodeWithTag("batch_studio_undo").performClick()
        composeTestRule.onNodeWithTag("product_background_original").assertIsSelected()
        composeTestRule.onNodeWithTag("batch_studio_redo").performClick()
        composeTestRule.onNodeWithTag("product_background_solid").assertIsSelected()
    }
}
