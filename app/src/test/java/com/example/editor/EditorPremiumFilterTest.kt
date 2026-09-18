package com.example.editor

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class EditorPremiumFilterTest {
    private val fixture = IntArray(64 * 32) { i ->
        val x = i % 64; val y = i / 64
        (0xff shl 24) or (((x * 13 + y * 3) % 256) shl 16) or
            (((x * 5 + y * 17) % 256) shl 8) or ((x * 19 + y * 7) % 256)
    }
    private fun render(preset: FilterPreset, intensity: Float = 100f): IntArray {
        val state = EditorState(filter = FilterAdjustment(preset.id, intensity))
        val pixels = fixture.clone().also { EditorPixelEngine.processPixelsInPlace(it, state) }
        return EditorSpatialEngine.processPixels(pixels, 64, 32, state)
    }

    @Test fun `requested families have ten real distinct variants and preserve classic IDs`() {
        val all = FilterPresetCatalog.Presets
        assertEquals(all.size, all.map { it.id }.toSet().size)
        val premium = all.filter { it.id.startsWith("p-") }
        assertEquals(340, premium.size)
        val families = premium.groupBy { it.id.substringBeforeLast('-') }
        assertEquals(34, families.size)
        families.forEach { (family, presets) ->
            assertEquals(family, 10, presets.size)
            val results = presets.map { render(it) }
            for (i in results.indices) for (j in 0 until i) {
                val difference = results[i].indices.sumOf { p ->
                    (0..2).sumOf { c -> abs((results[i][p] ushr (c*8) and 255) - (results[j][p] ushr (c*8) and 255)) }
                }.toDouble() / (fixture.size * 3)
                assertTrue("$family variants $i/$j too similar: $difference", difference > 2.0)
            }
        }
        assertEquals("cinematic", FilterPresetCatalog.find("cinematic").id)
        assertEquals("original", FilterPresetCatalog.find("unknown").id)
    }

    @Test fun `every preset at zero is pixel exact and all nonzero recipes change pixels`() {
        FilterPresetCatalog.Presets.filter { it.id != "original" }.forEach { preset ->
            assertArrayEquals(preset.id, fixture, render(preset, 0f))
            assertFalse(preset.id, fixture.contentEquals(render(preset)))
        }
    }
}
