package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.coroutines.CancellationException
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorBackgroundCanvasTest {
    @Test fun `background preview host timings use real bounded blur and composition`() {
        val source = Bitmap.createBitmap(768, 512, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val replacement = Bitmap.createBitmap(768, 512, Bitmap.Config.ARGB_8888).apply {
            val pixels = IntArray(width * height) { index -> Color.rgb(index % 255, (index / width) % 255, (index * 13) % 255) }
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
        val mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))
        val settings = BackgroundAdjustments(mode = BackgroundMode.IMAGE, photoBlur = 60f, format = BackgroundFormat.FOUR_FIVE)
        try {
            val times = (0 until 33).map { sample ->
                val start = System.nanoTime()
                val output = EditorBackgroundEngine.render(source, mask, settings, replacement)
                assertEquals(Color.RED, output.getPixel(0, output.height / 2))
                output.recycle()
                (System.nanoTime() - start) / 1_000_000.0
            }.drop(3).sorted()
            println("PHASE_C_BACKGROUND_HOST source=768x512 samples=30 p50_ms=${times[14]} p95_ms=${times[28]} HOST_ONLY")
        } finally { source.recycle(); replacement.recycle() }
    }
    @Test fun `source coordinate preview does not change stored format or export parameters`() {
        val state = EditorState(background = BackgroundAdjustments(format = BackgroundFormat.SQUARE))
        assertEquals(BackgroundFormat.ORIGINAL, EditorRenderParameters.from(state, sourceCoordinateCanvas = true).state.background.format)
        assertEquals(BackgroundFormat.SQUARE, EditorRenderParameters.from(state).state.background.format)
        assertEquals(BackgroundFormat.SQUARE, state.background.format)
    }

    @Test fun `format and continuous blur changes preserve stepwise history`() {
        val session = EditorSession()
        session.applyState(session.state.copy(background = BackgroundAdjustments(format = BackgroundFormat.SQUARE)), "Format")
        val formatted = session.state
        session.beginInteraction()
        repeat(50) { value -> session.updateWorkingState { it.copy(background = it.background.copy(photoBlur = value.toFloat())) } }
        session.finishInteraction("Background blur")
        val blurred = session.state
        assertEquals(3, session.historyEntries.size)
        session.undo(); assertEquals(formatted, session.state)
        session.undo(); assertTrue(session.state.isDefault)
        session.redo(); session.redo(); assertEquals(blurred, session.state)
        assertEquals(50, EditorBackgroundPalette.swatches.size)
        assertEquals(50, EditorBackgroundPalette.swatches.map { it.argb }.distinct().size)
    }
    @Test fun `all ten formats expand without losing original pixels`() {
        val source = Bitmap.createBitmap(12, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        try {
            assertEquals(10, BackgroundFormat.entries.size)
            BackgroundFormat.entries.forEach { format ->
                val state = BackgroundAdjustments(format = format, solidColorArgb = 0xFF0000FF)
                val output = EditorBackgroundEngine.render(source, null, state)
                try {
                    assertTrue(output.width >= source.width)
                    assertTrue(output.height >= source.height)
                    format.ratio?.let { assertEquals(it, output.width.toFloat() / output.height, .15f) }
                    assertEquals(Color.RED, output.getPixel(output.width / 2, output.height / 2))
                    assertFalse(source.isRecycled)
                    assertEquals(Color.RED, source.getPixel(0, 0))
                } finally { if (output !== source) output.recycle() }
            }
        } finally { source.recycle() }
    }

    @Test fun `transparent expansion retains source alpha and padding transparency`() {
        val source = Bitmap.createBitmap(8, 4, Bitmap.Config.ARGB_8888).apply { eraseColor(0x80FF0000.toInt()) }
        val output = EditorBackgroundEngine.render(source, PersonSegmentationMask(1, 1, floatArrayOf(1f)),
            BackgroundAdjustments(mode = BackgroundMode.TRANSPARENT, format = BackgroundFormat.SQUARE))
        try {
            assertEquals(8, output.width); assertEquals(8, output.height)
            assertEquals(0, Color.alpha(output.getPixel(0, 0)))
            assertEquals(128, Color.alpha(output.getPixel(4, 4)))
        } finally { output.recycle(); source.recycle() }
    }

    @Test fun `photo blur changes background but never blurs opaque person`() {
        val source = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val replacement = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            for (y in 0 until height) for (x in 0 until width) setPixel(x, y, if (x < 32) Color.WHITE else Color.BLACK)
        }
        val mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))
        val settings = BackgroundAdjustments(mode = BackgroundMode.IMAGE, photoBlur = 100f)
        val output = EditorBackgroundEngine.render(source, mask, settings, replacement)
        try {
            assertEquals(Color.RED, output.getPixel(0, 32))
            val background = output.getPixel(34, 32)
            assertTrue(Color.green(background) > 0)
            assertEquals(Color.BLACK, replacement.getPixel(34, 32))
            assertFalse(replacement.isRecycled)
        } finally { output.recycle(); source.recycle(); replacement.recycle() }
    }

    @Test fun `cancellation leaves borrowed source and replacement alive`() {
        val source = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val replacement = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        try {
            var checkpoints = 0
            try {
                EditorBackgroundEngine.render(source, PersonSegmentationMask(1, 1, floatArrayOf(1f)),
                    BackgroundAdjustments(mode = BackgroundMode.IMAGE, photoBlur = 50f), replacement,
                    checkpoint = { if (++checkpoints == 8) throw CancellationException("test") })
                fail("Cancellation must propagate")
            } catch (_: CancellationException) { assertTrue(checkpoints >= 8) }
            assertFalse(source.isRecycled); assertFalse(replacement.isRecycled)
        } finally { source.recycle(); replacement.recycle() }
    }
}
