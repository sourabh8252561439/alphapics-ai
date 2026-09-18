package com.example.editor

import android.graphics.Bitmap
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorInteractivePreviewTest {
    @Test fun `platform shader compiles and takes the real production color cube`() {
        val neutral = EditorColorCube.pixels(EditorState())
        val exposed = EditorColorCube.pixels(EditorState(light = LightAdjustments(exposure = 40f)))
        assertFalse(neutral.contentEquals(exposed))
        EditorToneShader().setCube(exposed)
        assertEquals(4913, exposed.size)
    }

    @Test fun `adaptive source never changes the export state`() {
        assertEquals(768, EditorPreviewPolicy.choose(128, 2400).sourceEdge)
        assertEquals(1440, EditorPreviewPolicy.choose(512, 2400).sourceEdge)
        assertEquals(512, EditorPreviewPolicy.choose(512, 2400, true).interactiveEdge)
    }

    @Test fun `real interactive cube and CPU frame p50 p95 are measured`() = runBlocking {
        val edge = EditorPreviewPolicy.liveEdge(expensive = true)
        val source = Bitmap.createBitmap(edge, edge * 3 / 4, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF708090.toInt()) }
        val cube = EditorRenderLatencyTracker(30)
        val cpu = EditorRenderLatencyTracker(30)
        val states = (1..30).map { EditorState(light = LightAdjustments(exposure = it.toFloat()),
            detail = DetailAdjustments(sharpen = 30f, clarity = 15f), effects = EffectAdjustments(gaussianBlur = 5f)) }
        try {
            states.forEach { state ->
                var start = System.nanoTime()
                EditorColorCube.pixels(EditorColorCube.toneState(state))
                cube.record((System.nanoTime()-start)/1_000_000)
                start = System.nanoTime()
                val frame = EditorPreviewRenderer.render(source, EditorColorCube.withoutTone(state))
                assertFalse(source.isRecycled)
                assertFalse(frame.isRecycled)
                frame.recycle()
                cpu.record((System.nanoTime()-start)/1_000_000)
            }
            println("EDITOR_UX_REAL_PREVIEW cube=${cube.snapshot()} cpu${edge}=${cpu.snapshot()}")
            assertTrue(cube.snapshot().p95Millis < 1000)
            assertTrue(cpu.snapshot().p95Millis < 2000)
        } finally { source.recycle() }
    }
}
