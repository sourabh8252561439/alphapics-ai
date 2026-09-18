package com.example.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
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
class EditorExportManagerTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test fun `background photo blur and expanded format match original resolution PNG export`() = runTest {
        val source = File(context.cacheDir, "phase_c_person_source.png")
        val replacement = File(context.cacheDir, "phase_c_photo_background.png")
        val bitmap = Bitmap.createBitmap(820, 410, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val backgroundPhoto = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            val pixels = IntArray(64 * 64) { if (it % 64 < 32) Color.BLUE else Color.WHITE }
            setPixels(pixels, 0, 64, 0, 0, 64, 64)
        }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        replacement.outputStream().use { backgroundPhoto.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))
        val state = EditorState(background = BackgroundAdjustments(mode = BackgroundMode.IMAGE,
            format = BackgroundFormat.SQUARE, photoBlur = 60f, customImageUri = Uri.fromFile(replacement).toString()))
        val expected = EditorPreviewRenderer.render(bitmap, state, mask, backgroundPhoto)
        try {
            val result = EditorExportManager.exportImage(context, Uri.fromFile(source), state,
                format = ExportFormat.PNG, visionProcessor = RecordingVisionProcessor(mask)).getOrThrow()
            try {
                assertEquals(820, result.width); assertEquals(820, result.height)
                val actual = requireNotNull(context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream))
                try {
                    val expectedPixels = IntArray(820 * 820)
                    val actualPixels = IntArray(expectedPixels.size)
                    expected.getPixels(expectedPixels, 0, 820, 0, 0, 820, 820)
                    actual.getPixels(actualPixels, 0, 820, 0, 0, 820, 820)
                    org.junit.Assert.assertArrayEquals(expectedPixels, actualPixels)
                } finally { actual.recycle() }
            } finally { context.contentResolver.delete(result.uri, null, null) }
        } finally { expected.recycle(); bitmap.recycle(); backgroundPhoto.recycle(); source.delete(); replacement.delete() }
    }

    @Test fun `background canvas exports original pixels and exact preview parity without person analysis`() = runTest {
        val source = File(context.cacheDir, "phase_c_canvas_source.png")
        val bitmap = Bitmap.createBitmap(820, 410, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val state = EditorState(background = BackgroundAdjustments(format = BackgroundFormat.SQUARE, solidColorArgb = 0xFF0000FF))
        val vision = RecordingVisionProcessor(PersonSegmentationMask(1, 1, floatArrayOf(1f)))
        val expected = EditorPreviewRenderer.render(bitmap, state)
        try {
            val result = EditorExportManager.exportImage(context, Uri.fromFile(source), state,
                format = ExportFormat.PNG, visionProcessor = vision).getOrThrow()
            try {
                assertEquals(0, vision.segmentCalls)
                assertEquals(820, result.width); assertEquals(820, result.height)
                val actual = requireNotNull(context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream))
                try {
                    val expectedPixels = IntArray(820 * 820)
                    val actualPixels = IntArray(expectedPixels.size)
                    expected.getPixels(expectedPixels, 0, 820, 0, 0, 820, 820)
                    actual.getPixels(actualPixels, 0, 820, 0, 0, 820, 820)
                    org.junit.Assert.assertArrayEquals(expectedPixels, actualPixels)
                    assertEquals(Color.BLUE, actual.getPixel(0, 0))
                    assertEquals(Color.RED, actual.getPixel(410, 410))
                } finally { actual.recycle() }
            } finally { context.contentResolver.delete(result.uri, null, null) }
        } finally { expected.recycle(); bitmap.recycle(); source.delete() }
    }

    @Test fun `PDF saves a real single page document with cropped original dimensions`() = runTest {
        val source = File(context.cacheDir, "editor_pdf_source.png")
        val bitmap = Bitmap.createBitmap(80, 60, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        try {
            val result = EditorExportManager.exportImage(context, Uri.fromFile(source),
                EditorState(transform = TransformAdjustments(cropRect = NormalizedCropRect(.25f, 0f, .75f, 1f))),
                asPdf = true).getOrThrow()
            assertEquals("application/pdf", result.mimeType)
            assertEquals("content", result.uri.scheme)
            assertTrue(result.filename.endsWith(".pdf"))
            assertEquals(40, result.width)
            assertEquals(60, result.height)
            val bytes = context.contentResolver.openInputStream(result.uri)!!.use { it.readBytes() }
            assertTrue(bytes.toString(Charsets.ISO_8859_1).startsWith("%PDF-"))
            assertEquals(bytes.size.toLong(), result.sizeBytes)
            val pdf = bytes.toString(Charsets.ISO_8859_1)
            assertTrue(pdf.contains("/Count 1"))
            assertTrue(pdf.contains("/Width 40 /Height 60"))
            val streamStart = pdf.indexOf("stream\n") + 7
            val streamEnd = pdf.indexOf("\nendstream", streamStart)
            val rgb = java.util.zip.InflaterInputStream(bytes.copyOfRange(streamStart, streamEnd).inputStream()).use { it.readBytes() }
            assertEquals(40 * 60 * 3, rgb.size)
            assertTrue(rgb.indices.all { (rgb[it].toInt() and 255) == if (it % 3 == 2) 255 else 0 })
            val xrefOffset = pdf.substringAfter("startxref\n").substringBefore('\n').toInt()
            assertTrue(pdf.substring(xrefOffset).startsWith("xref\n"))
            // Independent-reader validation artifact; generated by the actual production writer.
            File("build/outputs/editor-ux-validation.pdf").apply { parentFile?.mkdirs(); writeBytes(bytes) }
            context.contentResolver.delete(result.uri, null, null)
        } finally { source.delete() }
    }

    @Test fun `PDF encoding honors cancellation without publishing a completed document`() {
        val bitmap = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        var calls = 0
        try {
            org.junit.Assert.assertThrows(kotlinx.coroutines.CancellationException::class.java) {
                EditorPdfWriter.write(bitmap, java.io.ByteArrayOutputStream()) {
                    calls++
                    if (calls >= 2) throw kotlinx.coroutines.CancellationException("test cancellation")
                }
            }
        } finally { bitmap.recycle() }
    }

    @Test fun `cancelled PDF removes pending MediaStore entry instead of publishing it`() {
        val shadow = org.robolectric.Shadows.shadowOf(context.contentResolver)
        val bitmap = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        try {
            org.junit.Assert.assertThrows(kotlinx.coroutines.CancellationException::class.java) {
                EditorPdfWriter.save(context, bitmap, "cancelled.pdf") {
                    if (shadow.insertStatements.isNotEmpty()) throw kotlinx.coroutines.CancellationException("cancel after insert")
                }
            }
            assertEquals(1, shadow.deletedUris.size)
            assertTrue(shadow.updateStatements.isEmpty())
            assertTrue(!bitmap.isRecycled) // writer does not own its caller's source
        } finally { bitmap.recycle() }
    }

    @Test fun `PDF stream failure propagates without recycling caller bitmap`() {
        val bitmap = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
        val failure = java.io.IOException("storage full")
        try {
            val actual = org.junit.Assert.assertThrows(java.io.IOException::class.java) {
                EditorPdfWriter.write(bitmap, object : java.io.OutputStream() {
                    override fun write(value: Int) { throw failure }
                }) {}
            }
            org.junit.Assert.assertSame(failure, actual)
            assertTrue(!bitmap.isRecycled)
        } finally { bitmap.recycle() }
    }

    @Test fun `PDF row encoding flattens transparency on white without changing source`() {
        val bitmap = Bitmap.createBitmap(2, 1, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, Color.TRANSPARENT); setPixel(1, 0, Color.RED)
        }
        try {
            val output = java.io.ByteArrayOutputStream()
            EditorPdfWriter.write(bitmap, output) {}
            val bytes = output.toByteArray()
            val text = bytes.toString(Charsets.ISO_8859_1)
            val start = text.indexOf("stream\n") + 7
            val end = text.indexOf("\nendstream", start)
            val rgb = java.util.zip.InflaterInputStream(bytes.copyOfRange(start, end).inputStream()).use { it.readBytes() }
            org.junit.Assert.assertArrayEquals(byteArrayOf(-1, -1, -1, -1, 0, 0), rgb)
            assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, 0))
        } finally { bitmap.recycle() }
    }

    @Test
    fun `editor export reads URI bounds and saves a readable full resolution image`() = runTest {
        val source = File(context.cacheDir, "editor_export_uri.png")
        val bitmap = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.MAGENTA)
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(),
                format = ExportFormat.PNG
            ).getOrThrow()

            assertEquals(64, result.width)
            assertEquals(48, result.height)
            val decoded = context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            assertNotNull(decoded)
            assertEquals(64, decoded?.width)
            assertEquals(48, decoded?.height)
            decoded?.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `portrait finish uses the shared original resolution export path`() = runTest {
        val source = File(context.cacheDir, "editor_portrait_export.png")
        val sourceColor = 0xFF403830.toInt()
        val bitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888).apply {
            eraseColor(sourceColor)
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(
                    portrait = PortraitAdjustments(
                        frame = PortraitFrame(
                            centerX = 0.5f,
                            centerY = 0.5f,
                            width = 0.5f,
                            height = 0.64f
                        ),
                        faceBrightness = 50f
                    )
                ),
                format = ExportFormat.PNG
            ).getOrThrow()

            assertEquals(48, result.width)
            assertEquals(48, result.height)
            val decoded = context.contentResolver.openInputStream(result.uri)
                ?.use(BitmapFactory::decodeStream)
            assertNotNull(decoded)
            requireNotNull(decoded)
            assertTrue(Color.red(decoded.getPixel(24, 24)) > Color.red(sourceColor))
            assertEquals(sourceColor, decoded.getPixel(0, 0))
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `person cutout export reruns local segmentation and preserves PNG transparency`() = runTest {
        val source = File(context.cacheDir, "editor_person_cutout.png")
        val bitmap = Bitmap.createBitmap(4, 2, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.RED)
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        val vision = RecordingVisionProcessor(
            mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))
        )
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(
                    background = BackgroundAdjustments(mode = BackgroundMode.TRANSPARENT)
                ),
                format = ExportFormat.PNG,
                visionProcessor = vision
            ).getOrThrow()

            assertEquals(1, vision.segmentCalls)
            assertEquals(4, vision.lastWidth)
            assertEquals(2, vision.lastHeight)
            val decoded = requireNotNull(
                context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            )
            assertEquals(0xFF, Color.alpha(decoded.getPixel(0, 0)))
            assertEquals(0, Color.alpha(decoded.getPixel(3, 0)))
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `transparent export rejects non PNG before segmentation`() = runTest {
        val source = File(context.cacheDir, "editor_transparent_invalid.png")
        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.RED)
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        val vision = RecordingVisionProcessor(
            mask = PersonSegmentationMask(1, 1, floatArrayOf(1f))
        )
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(
                    background = BackgroundAdjustments(mode = BackgroundMode.TRANSPARENT)
                ),
                format = ExportFormat.JPEG,
                visionProcessor = vision
            )

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("PNG"))
            assertEquals(0, vision.segmentCalls)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `selective person mask is rerun and applied at original export resolution`() = runTest {
        val source = File(context.cacheDir, "editor_selective_person.png")
        val sourceColor = 0xFF303030.toInt()
        val bitmap = Bitmap.createBitmap(8, 4, Bitmap.Config.ARGB_8888).apply {
            eraseColor(sourceColor)
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        val vision = RecordingVisionProcessor(
            mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))
        )
        val layer = SelectiveAdjustmentLayer(
            id = 1L,
            type = SelectiveMaskType.SUBJECT,
            adjustments = SelectiveAdjustmentValues(exposure = 100f)
        )
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(
                    selective = SelectiveAdjustments(layers = listOf(layer), activeLayerId = layer.id)
                ),
                format = ExportFormat.PNG,
                visionProcessor = vision
            ).getOrThrow()

            assertEquals(1, vision.segmentCalls)
            assertEquals(8, vision.lastWidth)
            assertEquals(4, vision.lastHeight)
            val decoded = requireNotNull(
                context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            )
            assertEquals(8, decoded.width)
            assertEquals(4, decoded.height)
            assertTrue(Color.red(decoded.getPixel(1, 2)) > Color.red(sourceColor))
            assertEquals(sourceColor, decoded.getPixel(7, 2))
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `jpeg export saves a readable full resolution opaque image`() = runTest {
        val source = File(context.cacheDir, "editor_export_jpeg.png")
        val bitmap = Bitmap.createBitmap(40, 30, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(20, 140, 220))
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(),
                format = ExportFormat.JPEG
            ).getOrThrow()

            assertEquals("image/jpeg", result.mimeType)
            assertEquals(40, result.width)
            assertEquals(30, result.height)
            assertTrue(result.sizeBytes > 0L)
            val decoded = requireNotNull(
                context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            )
            assertEquals(40, decoded.width)
            assertEquals(30, decoded.height)
            assertEquals(0xFF, Color.alpha(decoded.getPixel(20, 15)))
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    @Test
    fun `webp export saves a readable full resolution image`() = runTest {
        val source = File(context.cacheDir, "editor_export_webp.png")
        val bitmap = Bitmap.createBitmap(36, 28, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(200, 90, 40))
        }
        FileOutputStream(source).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        try {
            val result = EditorExportManager.exportImage(
                context = context,
                sourceUri = Uri.fromFile(source),
                state = EditorState(),
                format = ExportFormat.WEBP
            ).getOrThrow()

            assertEquals("image/webp", result.mimeType)
            assertEquals(36, result.width)
            assertEquals(28, result.height)
            assertTrue(result.sizeBytes > 0L)
            val decoded = requireNotNull(
                context.contentResolver.openInputStream(result.uri)?.use(BitmapFactory::decodeStream)
            )
            assertEquals(36, decoded.width)
            assertEquals(28, decoded.height)
            decoded.recycle()
            context.contentResolver.delete(result.uri, null, null)
        } finally {
            source.delete()
        }
    }

    private class RecordingVisionProcessor(
        private val mask: PersonSegmentationMask
    ) : LocalVisionProcessor {
        var segmentCalls: Int = 0
        var lastWidth: Int = 0
        var lastHeight: Int = 0

        override suspend fun detectFaces(bitmap: Bitmap): List<LocalFaceDetection> = emptyList()

        override suspend fun segmentPerson(bitmap: Bitmap): PersonSegmentationMask {
            segmentCalls++
            lastWidth = bitmap.width
            lastHeight = bitmap.height
            return mask
        }
    }
}
