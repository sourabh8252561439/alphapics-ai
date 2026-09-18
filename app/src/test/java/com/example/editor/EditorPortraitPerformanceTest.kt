package com.example.editor

import android.graphics.Bitmap
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.system.measureNanoTime

/** Diagnostic host timings only. Device motion latency and jank require the physical harness. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EditorPortraitPerformanceTest {
    @Test fun `report real portrait foundation host renderer timings`() {
        val pixels = IntArray(384*512) { i -> (0xff shl 24) or (((i*17)%160+60) shl 16) or
            (((i*7)%130+45) shl 8) or ((i*3)%120+40) }
        val source = Bitmap.createBitmap(pixels,384,512,Bitmap.Config.ARGB_8888)
        val state = PortraitAdjustments(reshape = FaceReshape(slim=35f,eyes=20f),
            makeup = PortraitMakeupCatalog.looks[18].adjustments, beauty = BeautyAdjustments(matte=25f,texture=18f))
        val samples = (0 until 33).map {
            val output = source.copy(Bitmap.Config.ARGB_8888,true)
            val time = measureNanoTime { EditorPortraitEngine.applyInPlace(output,state) } / 1_000_000.0
            assertTrue(output.width == 384 && !output.isRecycled)
            output.recycle(); time
        }.drop(3).sorted()
        println("HOST_NATIVE_PORTRAIT 384x512 samples=30 p50_ms=${samples[14]} p95_ms=${samples[28]}")
        source.recycle()
    }
}
