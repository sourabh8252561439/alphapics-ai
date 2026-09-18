package com.example.editor

import android.graphics.Bitmap
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorPremiumPerformanceTest {
    @Test fun `native HSL and grade renderer host benchmark`() = runBlocking {
        val pixels = IntArray(768 * 512) { i ->
            val x = i % 768; val y = i / 768
            (0xFF shl 24) or ((x % 256) shl 16) or ((y % 256) shl 8) or ((x * 37 + y * 17) % 256)
        }
        val source = Bitmap.createBitmap(pixels, 768, 512, Bitmap.Config.ARGB_8888)
        val hsl = EditorState(hsl = HslAdjustments(
            red = HslChannelAdjustment(30f, 55f, 10f), blue = HslChannelAdjustment(-35f, -30f, -10f)))
        val grade = EditorState(colorGrading = ColorGradingAdjustments(
            shadows = ColorGradeRange(210f, 55f, -10f), midtones = ColorGradeRange(30f, 20f, 12f)))
        try {
            for ((name, state) in listOf("hsl" to hsl, "grade" to grade)) {
                repeat(3) { EditorPreviewRenderer.render(source, state).recycle() }
                val samples = LongArray(30) {
                    val start = System.nanoTime()
                    EditorPreviewRenderer.render(source, state).recycle()
                    (System.nanoTime() - start) / 1_000
                }.sorted()
                println("PREMIUM_HOST_${name.uppercase()} samples=30 size=768x512 p50_us=${samples[14]} p95_us=${samples[28]} max_us=${samples.last()}")
                assertTrue("catastrophic host regression", samples[28] < 2_000_000)
            }
            repeat(3) { EditorColorCube.pixels(hsl) }
            val cubes = LongArray(30) {
                val start = System.nanoTime(); EditorColorCube.pixels(hsl)
                (System.nanoTime() - start) / 1_000
            }.sorted()
            println("PREMIUM_HOST_HSL_CUBE samples=30 p50_us=${cubes[14]} p95_us=${cubes[28]} max_us=${cubes.last()}")
        } finally { source.recycle() }
    }
}
