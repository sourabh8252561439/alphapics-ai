package com.example.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.roundToInt

class EditorPremiumColorTest {
    @Test fun `each HSL center fully desaturates without affecting the opposite color`() {
        HslColorChannel.entries.forEach { channel ->
            val state = EditorState(hsl = HslAdjustments().update(channel,
                HslChannelAdjustment(saturation = -100f)))
            val result = EditorPixelEngine.processPixel(swatch(channel.centerHue), state)
            assertTrue("${channel.label} must reach neutral", spread(result) <= 2)
            val remote = swatch((channel.centerHue + 180f) % 360f)
            assertEquals("${channel.label} remote isolation", remote, EditorPixelEngine.processPixel(remote, state))
        }
    }

    @Test fun `HSL center hue has a useful full range and preserves alpha`() {
        HslColorChannel.entries.forEach { channel ->
            val state = EditorState(hsl = HslAdjustments().update(channel,
                HslChannelAdjustment(hue = 100f)))
            val source = swatch(channel.centerHue) and 0xFFFFFF or (0x6A shl 24)
            val result = EditorPixelEngine.processPixel(source, state)
            val target = swatch((channel.centerHue + 45f) % 360f)
            for (shift in listOf(0, 8, 16)) assertTrue("${channel.label} hue strength",
                abs((result ushr shift and 255) - (target ushr shift and 255)) <= 4)
            assertEquals(0x6A, result ushr 24)
        }
    }

    @Test fun `HSL positive saturation fills headroom and zero is exact`() {
        val source = 0xFF997777.toInt()
        val state = EditorState(hsl = HslAdjustments(red = HslChannelAdjustment(saturation = 100f)))
        assertTrue(spread(EditorPixelEngine.processPixel(source, state)) >= 190)
        for (alpha in listOf(0, 93, 255)) {
            val gray = (alpha shl 24) or 0x777777
            assertEquals(gray, EditorPixelEngine.processPixel(gray, state))
        }
        assertEquals(source, EditorPixelEngine.processPixel(source, EditorState()))
    }

    @Test fun `grading saturation has visible strength while keeping remote range neutral`() {
        val state = EditorState(colorGrading = ColorGradingAdjustments(
            midtones = ColorGradeRange(hue = 0f, saturation = 100f)))
        assertTrue(spread(EditorPixelEngine.processPixel(0xFF808080.toInt(), state)) >= 130)
        assertEquals(0xFF080808.toInt(), EditorPixelEngine.processPixel(0xFF080808.toInt(), state))
        assertEquals(0xFFF8F8F8.toInt(), EditorPixelEngine.processPixel(0xFFF8F8F8.toInt(), state))
    }

    @Test fun `adjacent hue ramp remains continuous under extreme edits`() {
        val state = EditorState(hsl = HslAdjustments(red = HslChannelAdjustment(100f, -100f, 60f),
            orange = HslChannelAdjustment(-100f, 60f, -60f)))
        var previous = EditorPixelEngine.processPixel(swatch(0f), state)
        for (step in 1..3600) {
            val current = EditorPixelEngine.processPixel(swatch(step / 10f), state)
            for (shift in listOf(0, 8, 16)) assertTrue("step $step discontinuity",
                abs((current ushr shift and 255) - (previous ushr shift and 255)) <= 12)
            previous = current
        }
    }

    private fun spread(pixel: Int): Int {
        val channels = listOf(pixel ushr 16 and 255, pixel ushr 8 and 255, pixel and 255)
        return channels.max() - channels.min()
    }

    private fun swatch(hue: Float): Int {
        val h = ((hue % 360f) + 360f) % 360f / 60f
        val c = 0.6f
        val x = c * (1f - abs(h % 2f - 1f))
        val rgb = when (h.toInt()) {
            0 -> listOf(c, x, 0f); 1 -> listOf(x, c, 0f); 2 -> listOf(0f, c, x)
            3 -> listOf(0f, x, c); 4 -> listOf(x, 0f, c); else -> listOf(c, 0f, x)
        }.map { ((it + 0.2f) * 255).roundToInt() }
        return (0xFF shl 24) or (rgb[0] shl 16) or (rgb[1] shl 8) or rgb[2]
    }
}
