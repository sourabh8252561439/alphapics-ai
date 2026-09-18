package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorBackgroundEngineTest {

    @Test
    fun `background model bounds refinement and keeps Original neutral`() {
        val safe = BackgroundAdjustments(
            mode = BackgroundMode.SOLID,
            solidColorArgb = -1L,
            customImageUri = "  content://replacement/photo  ",
            threshold = 4f,
            edgeSoftness = -2f
        ).sanitized()

        assertEquals(0xFFFFFFFF, safe.solidColorArgb)
        assertEquals("content://replacement/photo", safe.customImageUri)
        assertEquals(0.9f, safe.threshold, 0.001f)
        assertEquals(0f, safe.edgeSoftness, 0.001f)
        assertFalse(safe.isNeutral)
        assertTrue(BackgroundAdjustments().isNeutral)
        assertFalse(EditorState(background = safe).isDefault)
    }

    @Test
    fun `person mask rejects invalid storage and reports bounded coverage`() {
        expectIllegalArgument {
            PersonSegmentationMask(width = 2, height = 2, confidences = floatArrayOf(1f))
        }
        expectIllegalArgument {
            PersonSegmentationMask(
                width = PersonSegmentationMask.MAX_MASK_EDGE + 1,
                height = 1,
                confidences = FloatArray(PersonSegmentationMask.MAX_MASK_EDGE + 1)
            )
        }
        expectIllegalArgument {
            PersonSegmentationMask(width = 1, height = 1, confidences = floatArrayOf(Float.NaN))
        }

        val mask = PersonSegmentationMask(
            width = 2,
            height = 2,
            confidences = floatArrayOf(1f, 0.8f, 0.2f, -1f)
        )
        assertEquals(0.5f, mask.coverage(threshold = 0.5f), 0.001f)
        assertEquals(0f, mask.confidenceAt(-1, 0), 0.001f)
        assertEquals(1f, mask.confidenceAt(0, 0), 0.001f)
        assertEquals(0f, mask.confidenceAt(1, 1), 0.001f)
    }

    @Test
    fun `transparent composition preserves foreground alpha and clears background`() {
        val source = Bitmap.createBitmap(2, 1, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, 0x80FF6040.toInt())
            setPixel(1, 0, 0xFF2060FF.toInt())
            setHasAlpha(false)
        }
        val mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))

        EditorBackgroundEngine.applyInPlace(
            bitmap = source,
            mask = mask,
            background = BackgroundAdjustments(
                mode = BackgroundMode.TRANSPARENT,
                threshold = 0.5f,
                edgeSoftness = 0f
            )
        )

        assertTrue(source.hasAlpha())
        assertEquals(0x80, Color.alpha(source.getPixel(0, 0)))
        assertEquals(0xFF, Color.red(source.getPixel(0, 0)))
        assertEquals(0, Color.alpha(source.getPixel(1, 0)))
        source.recycle()
    }

    @Test
    fun `solid replacement uses the real confidence edge`() {
        val source = solidBitmap(3, 1, Color.RED)
        val mask = PersonSegmentationMask(3, 1, floatArrayOf(1f, 0.5f, 0f))

        EditorBackgroundEngine.applyInPlace(
            bitmap = source,
            mask = mask,
            background = BackgroundAdjustments(
                mode = BackgroundMode.SOLID,
                solidColorArgb = 0xFF0000FF,
                threshold = 0.5f,
                edgeSoftness = 0.2f
            )
        )

        assertEquals(Color.RED, source.getPixel(0, 0))
        val edge = source.getPixel(1, 0)
        assertTrue(Color.red(edge) in 120..135)
        assertTrue(Color.blue(edge) in 120..135)
        assertEquals(Color.BLUE, source.getPixel(2, 0))
        source.recycle()
    }

    @Test
    fun `raw mask scales to output and custom replacement is center cropped`() {
        val source = solidBitmap(4, 2, Color.RED)
        val replacement = Bitmap.createBitmap(1, 2, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, Color.GREEN)
            setPixel(0, 1, Color.BLUE)
        }
        val mask = PersonSegmentationMask(2, 1, floatArrayOf(1f, 0f))

        EditorBackgroundEngine.applyInPlace(
            bitmap = source,
            mask = mask,
            background = BackgroundAdjustments(
                mode = BackgroundMode.IMAGE,
                customImageUri = "content://replacement/photo",
                threshold = 0.5f,
                edgeSoftness = 0f
            ),
            replacement = replacement
        )

        assertEquals(Color.RED, source.getPixel(0, 0))
        assertEquals(Color.RED, source.getPixel(1, 1))
        assertEquals(Color.GREEN, source.getPixel(3, 0))
        assertEquals(Color.BLUE, source.getPixel(3, 1))
        source.recycle()
        replacement.recycle()
    }

    private fun expectIllegalArgument(block: () -> Unit) {
        var thrown = false
        try {
            block()
        } catch (_: IllegalArgumentException) {
            thrown = true
        }
        assertTrue(thrown)
    }

    private fun solidBitmap(width: Int, height: Int, color: Int): Bitmap =
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
}
