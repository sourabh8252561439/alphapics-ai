package com.example.editor

import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.system.measureTimeMillis

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorPreviewPerformanceRegressionTest {

    @Test
    fun `cached preview renderer records tone filter and heavy p50 p95`() = runBlocking {
        ApplicationProvider.getApplicationContext<android.content.Context>()
        val source = gradientBitmap(width = 768, height = 512)
        try {
            val tone = EditorState(
                light = LightAdjustments(
                    exposure = 18f,
                    contrast = 14f,
                    highlights = -12f,
                    shadows = 16f
                ),
                color = ColorAdjustments(
                    saturation = 12f,
                    vibrance = 18f,
                    warmth = 9f
                )
            )
            val filter = EditorState(filter = FilterAdjustment(presetId = "cinematic", intensity = 82f))
            val heavy = tone.copy(
                detail = DetailAdjustments(
                    sharpen = 24f,
                    structure = 18f,
                    clarity = 20f,
                    texture = 16f,
                    noiseReduction = 18f,
                    dehaze = 12f
                ),
                effects = EffectAdjustments(
                    vignette = 22f,
                    grain = 8f,
                    gaussianBlur = 8f
                )
            )

            renderOnce(source, tone)
            renderOnce(source, filter)
            renderOnce(source, heavy)

            val toneLatency = measure(source, tone, iterations = 10)
            val filterLatency = measure(source, filter, iterations = 10)
            val heavyLatency = measure(source, heavy, iterations = 6)

            println(
                "EDITOR_PREVIEW_LATENCY " +
                    "tone_p50=${toneLatency.p50Millis}ms tone_p95=${toneLatency.p95Millis}ms " +
                    "filter_p50=${filterLatency.p50Millis}ms filter_p95=${filterLatency.p95Millis}ms " +
                    "heavy_p50=${heavyLatency.p50Millis}ms heavy_p95=${heavyLatency.p95Millis}ms"
            )

            // Host-side guards catch catastrophic regressions; real-device targets remain stricter.
            assertTrue("tone preview p95 was ${toneLatency.p95Millis}ms", toneLatency.p95Millis < 1_500L)
            assertTrue("filter preview p95 was ${filterLatency.p95Millis}ms", filterLatency.p95Millis < 1_500L)
            assertTrue("heavy preview p95 was ${heavyLatency.p95Millis}ms", heavyLatency.p95Millis < 5_000L)
        } finally {
            source.recycle()
        }
    }

    private suspend fun measure(
        source: Bitmap,
        state: EditorState,
        iterations: Int
    ): EditorRenderLatencySnapshot {
        val tracker = EditorRenderLatencyTracker(iterations)
        repeat(iterations) {
            tracker.record(measureTimeMillis { renderOnce(source, state) })
        }
        return tracker.snapshot()
    }

    private suspend fun renderOnce(source: Bitmap, state: EditorState) {
        EditorPreviewRenderer.render(
            source = source,
            state = EditorRenderParameters.from(state).state
        ).recycle()
    }

    private fun gradientBitmap(width: Int, height: Int): Bitmap {
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val red = x * 255 / (width - 1)
                val green = y * 255 / (height - 1)
                val blue = (red + green) / 2
                pixels[y * width + x] =
                    (0xFF shl 24) or (red shl 16) or (green shl 8) or blue
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}
