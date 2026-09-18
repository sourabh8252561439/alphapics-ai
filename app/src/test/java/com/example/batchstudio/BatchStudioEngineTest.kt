package com.example.batchstudio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.editor.LocalFaceDetection
import com.example.editor.LocalVisionProcessor
import com.example.editor.PersonSegmentationMask
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class BatchStudioEngineTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `combined resize padding preset and watermark saves readable output`() = runTest {
        val source = createBitmapFile("batch_studio_source.png", 160, 120, Color.rgb(30, 95, 190))
        try {
            var progress = 0f
            val result = BatchStudioEngine.processItem(
                context = context,
                sourceUri = Uri.fromFile(source),
                sourceMimeType = "image/png",
                sourceName = source.name,
                settings = BatchStudioSettings(
                    resizeMode = BatchResizeMode.DIMENSIONS,
                    targetWidth = 80,
                    targetHeight = 60,
                    maintainAspectRatio = false,
                    outputFormat = BatchOutputFormat.PNG,
                    paddingEnabled = true,
                    paddingPercent = 10f,
                    watermarkEnabled = true,
                    watermarkText = "LOCAL",
                    presetEnabled = true,
                    presetId = "natural"
                ),
                onProgress = { progress = it }
            ).getOrThrow()

            assertEquals(96, result.width)
            assertEquals(72, result.height)
            assertEquals("image/png", result.mimeType)
            assertEquals(1f, progress, 0.001f)
            val decoded = context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            assertNotNull(decoded)
            assertEquals(96, decoded?.width)
            assertEquals(72, decoded?.height)
            assertTrue(decoded!!.hasMultipleColors())
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `logo layer is rendered at the selected placement`() = runTest {
        val source = createBitmapFile("batch_logo_source.png", 100, 100, Color.BLUE)
        val logo = createBitmapFile("batch_logo.png", 30, 30, Color.RED)
        try {
            val result = BatchStudioEngine.processItem(
                context,
                Uri.fromFile(source),
                "image/png",
                source.name,
                BatchStudioSettings(
                    outputFormat = BatchOutputFormat.PNG,
                    logoEnabled = true,
                    logoUri = Uri.fromFile(logo),
                    logoPlacement = BatchPlacement.BOTTOM_RIGHT,
                    logoScale = 20f,
                    logoOpacity = 100f
                )
            ).getOrThrow()

            val decoded = context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            assertNotNull(decoded)
            val logoPixel = decoded!!.getPixel(88, 88)
            assertTrue(Color.red(logoPixel) > 200)
            assertTrue(Color.blue(logoPixel) < 80)
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
            logo.delete()
        }
    }

    @Test
    fun `product crop canvas padding and text save deterministic original source output`() = runTest {
        val source = createBitmapFile("product_canvas_source.png", 160, 100, Color.rgb(26, 88, 194))
        try {
            val result = BatchStudioEngine.processItem(
                context = context,
                sourceUri = Uri.fromFile(source),
                sourceMimeType = "image/png",
                sourceName = source.name,
                settings = BatchStudioSettings(
                    cropRatio = ProductRatio.SQUARE,
                    canvasEnabled = true,
                    canvasRatio = ProductRatio.PORTRAIT,
                    paddingEnabled = true,
                    paddingPercent = 10f,
                    paddingColorArgb = 0xFFFFFFFFL,
                    productTextEnabled = true,
                    productText = "SHOP",
                    productTextPlacement = BatchPlacement.TOP_LEFT,
                    outputFormat = BatchOutputFormat.PNG
                )
            ).getOrThrow()

            assertEquals(120, result.width)
            assertEquals(150, result.height)
            val decoded = context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            assertNotNull(decoded)
            assertTrue(decoded!!.hasMultipleColors())
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `people only solid background replacement preserves foreground and replaces outside mask`() = runTest {
        val source = createBitmapFile("product_people_source.png", 80, 80, Color.BLUE)
        try {
            val result = BatchStudioEngine.processItem(
                context = context,
                sourceUri = Uri.fromFile(source),
                sourceMimeType = "image/png",
                sourceName = source.name,
                settings = BatchStudioSettings(
                    outputFormat = BatchOutputFormat.PNG,
                    productBackgroundMode = ProductBackgroundMode.SOLID,
                    paddingColorArgb = 0xFFFF0000L,
                    backgroundThreshold = 50f,
                    backgroundSoftness = 0f
                ),
                visionProcessor = CenterPersonVisionProcessor
            ).getOrThrow()

            val decoded = context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            assertNotNull(decoded)
            assertEquals(Color.RED, decoded!!.getPixel(3, 3))
            assertEquals(Color.BLUE, decoded.getPixel(40, 40))
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    private object CenterPersonVisionProcessor : LocalVisionProcessor {
        override suspend fun detectFaces(bitmap: Bitmap): List<LocalFaceDetection> = emptyList()

        override suspend fun segmentPerson(bitmap: Bitmap): PersonSegmentationMask {
            val width = 8
            val height = 8
            return PersonSegmentationMask(
                width,
                height,
                FloatArray(width * height) { index ->
                    val x = index % width
                    val y = index / width
                    if (x in 2..5 && y in 2..5) 1f else 0f
                }
            )
        }
    }

    private fun createBitmapFile(name: String, width: Int, height: Int, color: Int): File {
        val file = File(context.cacheDir, name)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return file
    }

    private fun Bitmap.hasMultipleColors(): Boolean {
        val first = getPixel(0, 0)
        for (y in 0 until height step maxOf(1, height / 12)) {
            for (x in 0 until width step maxOf(1, width / 12)) {
                if (getPixel(x, y) != first) return true
            }
        }
        return false
    }
}
