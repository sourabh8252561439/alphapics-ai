package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.CancellationException

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorPortraitFoundationTest {
    private fun fixture() = Bitmap.createBitmap(160, 200, Bitmap.Config.ARGB_8888).apply {
        for (y in 0 until height) for (x in 0 until width) setPixel(x, y,
            Color.argb(128, 70 + x % 110, 45 + y % 80, 35 + (x + y) % 60))
    }
    private fun pixels(b: Bitmap) = IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }

    @Test fun `every exposed reshape control moves pixels without changing outside or alpha`() {
        val source = fixture()
        val original = pixels(source)
        FaceReshapeControl.entries.forEach { control ->
            val output = source.copy(Bitmap.Config.ARGB_8888, true)
            EditorPortraitEngine.applyInPlace(output, PortraitAdjustments(reshape = FaceReshape().update(control, 85f)))
            val result = pixels(output)
            assertFalse(control.label, original.contentEquals(result))
            assertEquals(control.label, original[0], result[0])
            assertTrue(control.label, result.all { Color.alpha(it) == 128 })
            output.recycle()
        }
        source.recycle()
    }

    @Test fun `makeup has fifty distinct local recipes and zero strength is pixel exact`() {
        assertEquals(50, PortraitMakeupCatalog.looks.size)
        assertEquals(53, PortraitMakeupCatalog.lips.size)
        assertEquals(12, PortraitMakeupCatalog.blushStyles.size)
        val source = fixture(); val original = pixels(source)
        val results = PortraitMakeupCatalog.looks.map { look ->
            val b = source.copy(Bitmap.Config.ARGB_8888, true)
            EditorPortraitEngine.applyInPlace(b, PortraitAdjustments(makeup = look.adjustments))
            val result = pixels(b)
            assertNotEquals(look.label, original.contentHashCode(), result.contentHashCode())
            assertEquals(original[0], result[0])
            assertTrue(result.all { Color.alpha(it) == 128 })
            b.recycle(); result.contentHashCode()
        }
        assertEquals(50, results.toSet().size)
        EditorPortraitEngine.applyInPlace(source, PortraitAdjustments(makeup = PortraitMakeupCatalog.looks.last().adjustments.copy(strength = 0f)))
        assertArrayEquals(original, pixels(source)); source.recycle()
    }

    @Test fun `beauty controls are regional and independently effective`() {
        BeautyControl.entries.forEach { control ->
            val b = fixture(); val before = pixels(b)
            EditorPortraitEngine.applyInPlace(b, PortraitAdjustments(beauty = BeautyAdjustments().update(control, 90f)))
            assertFalse(control.label, before.contentEquals(pixels(b)))
            assertEquals(before[0], b.getPixel(0, 0)); b.recycle()
        }
    }

    @Test fun `preview matches production portrait rendering and cancellation leaves input readable`() = runBlocking {
        val source = fixture()
        val state = EditorState(portrait = PortraitAdjustments(reshape = FaceReshape(slim = 40f),
            makeup = PortraitMakeupCatalog.looks[12].adjustments, beauty = BeautyAdjustments(matte = 45f)))
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        EditorPortraitEngine.applyInPlace(output, state.portrait)
        val preview = EditorPreviewRenderer.render(source, state)
        assertArrayEquals(pixels(output), pixels(preview))
        var checkpoints = 0
        try {
            EditorPortraitEngine.applyInPlace(output, state.portrait, checkpoint = {
                if (++checkpoints == 3) throw CancellationException("cancel")
            })
            fail("Cancellation was swallowed")
        } catch (_: CancellationException) { assertFalse(source.isRecycled) }
        preview.recycle(); output.recycle(); source.recycle()
    }

    @Test fun `twenty portrait drags remain twenty undo and redo operations`() {
        val session = EditorSession()
        val states = mutableListOf(session.state)
        repeat(20) { index ->
            session.beginInteraction()
            repeat(12) { tick -> session.updateWorkingState { it.copy(portrait = it.portrait.copy(
                reshape = it.portrait.reshape.copy(slim = index * 3f + tick / 12f))) } }
            session.finishInteraction("Face shape"); states += session.state
        }
        assertEquals(21, session.historyEntries.size)
        for (i in 19 downTo 0) { assertTrue(session.undo()); assertEquals(states[i], session.state) }
        for (i in 1..20) { assertTrue(session.redo()); assertEquals(states[i], session.state) }
    }
}
