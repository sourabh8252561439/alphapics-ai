package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
@Config(sdk = [36])
class EditorPortraitEngineTest {

    @Test
    fun `portrait model bounds the manual frame and natural controls`() {
        val safe = PortraitAdjustments(
            frame = PortraitFrame(centerX = -3f, centerY = 4f, width = 3f, height = 0.02f),
            skinSmooth = 180f,
            faceBrightness = -90f,
            eyeBrightness = 140f,
            teethBrightness = -20f,
            faceTone = 160f,
            portraitBlur = 130f
        ).sanitized()

        assertTrue(safe.frame.centerX - safe.frame.width / 2f >= 0f)
        assertTrue(safe.frame.centerX + safe.frame.width / 2f <= 1f)
        assertTrue(safe.frame.centerY - safe.frame.height / 2f >= 0f)
        assertTrue(safe.frame.centerY + safe.frame.height / 2f <= 1f)
        assertEquals(100f, safe.skinSmooth, 0.001f)
        assertEquals(-50f, safe.faceBrightness, 0.001f)
        assertEquals(100f, safe.eyeBrightness, 0.001f)
        assertEquals(0f, safe.teethBrightness, 0.001f)
        assertEquals(100f, safe.faceTone, 0.001f)
        assertEquals(100f, safe.portraitBlur, 0.001f)
    }

    @Test
    fun `skin smoothing reduces local contrast inside the guide and protects outside`() {
        val bitmap = solidBitmap(33, 33, 0xFF8C6252.toInt()).apply {
            setPixel(16, 16, 0xFFE8B8A2.toInt())
            setPixel(15, 16, 0xFF50352F.toInt())
        }
        val outside = bitmap.getPixel(1, 1)
        val center = bitmap.getPixel(16, 16)

        EditorPortraitEngine.applyInPlace(
            bitmap,
            PortraitAdjustments(
                frame = PortraitFrame(centerX = 0.5f, centerY = 0.5f, width = 0.56f, height = 0.68f),
                skinSmooth = 100f
            )
        )

        assertEquals(outside, bitmap.getPixel(1, 1))
        assertNotEquals(center, bitmap.getPixel(16, 16))
        assertTrue(Color.red(bitmap.getPixel(16, 16)) < Color.red(center))
    }

    @Test
    fun `face light is feathered inside the manual face region and preserves alpha`() {
        val bitmap = solidBitmap(41, 41, 0x80483A34.toInt())
        val outside = bitmap.getPixel(0, 0)

        EditorPortraitEngine.applyInPlace(
            bitmap,
            PortraitAdjustments(
                frame = PortraitFrame(centerX = 0.5f, centerY = 0.5f, width = 0.5f, height = 0.64f),
                faceBrightness = 50f
            )
        )

        assertTrue(Color.red(bitmap.getPixel(20, 20)) > 0x48)
        assertEquals(0x80, Color.alpha(bitmap.getPixel(20, 20)))
        assertEquals(outside, bitmap.getPixel(0, 0))
    }

    @Test
    fun `eye brightness changes only the derived eye regions`() {
        val bitmap = solidBitmap(50, 50, 0xFF303030.toInt())
        val frame = PortraitFrame(centerX = 0.5f, centerY = 0.5f, width = 0.6f, height = 0.7f)
        val leftEyeX = ((frame.centerX - frame.width * 0.22f) * bitmap.width).toInt()
        val eyeY = ((frame.centerY - frame.height * 0.12f) * bitmap.height).toInt()
        val original = bitmap.getPixel(leftEyeX, eyeY)

        EditorPortraitEngine.applyInPlace(
            bitmap,
            PortraitAdjustments(frame = frame, eyeBrightness = 100f)
        )

        assertTrue(Color.red(bitmap.getPixel(leftEyeX, eyeY)) > Color.red(original))
        assertEquals(0xFF303030.toInt(), bitmap.getPixel(25, 25))
        assertEquals(0xFF303030.toInt(), bitmap.getPixel(1, 1))
    }

    @Test
    fun `teeth brightness targets neutral mouth pixels without whitening saturated lips`() {
        val bitmap = solidBitmap(50, 50, 0xFF605048.toInt())
        val frame = PortraitFrame(centerX = 0.5f, centerY = 0.5f, width = 0.6f, height = 0.7f)
        val mouthY = ((frame.centerY + frame.height * 0.22f) * bitmap.height).toInt()
        bitmap.setPixel(24, mouthY, 0xFFB0AAA2.toInt())
        bitmap.setPixel(26, mouthY, 0xFFC02040.toInt())
        val tooth = bitmap.getPixel(24, mouthY)
        val lip = bitmap.getPixel(26, mouthY)

        EditorPortraitEngine.applyInPlace(
            bitmap,
            PortraitAdjustments(frame = frame, teethBrightness = 100f)
        )

        assertTrue(Color.red(bitmap.getPixel(24, mouthY)) > Color.red(tooth))
        assertEquals(lip, bitmap.getPixel(26, mouthY))
    }

    @Test
    fun `portrait blur softens outside detail while protecting the face center`() {
        val bitmap = Bitmap.createBitmap(51, 51, Bitmap.Config.ARGB_8888).apply {
            for (y in 0 until height) {
                for (x in 0 until width) {
                    setPixel(x, y, if ((x + y) % 2 == 0) Color.WHITE else Color.BLACK)
                }
            }
        }
        val center = bitmap.getPixel(25, 25)
        val outside = bitmap.getPixel(4, 4)

        EditorPortraitEngine.applyInPlace(
            bitmap,
            PortraitAdjustments(
                frame = PortraitFrame(centerX = 0.5f, centerY = 0.5f, width = 0.42f, height = 0.58f),
                portraitBlur = 100f
            )
        )

        assertEquals(center, bitmap.getPixel(25, 25))
        assertNotEquals(outside, bitmap.getPixel(4, 4))
    }

    @Test
    fun `renderer reports progress and cooperative checkpoints`() {
        val bitmap = solidBitmap(64, 64, 0xFF806050.toInt())
        var progress = -1f
        var checkpoints = 0

        EditorPortraitEngine.applyInPlace(
            bitmap = bitmap,
            portrait = PortraitAdjustments(skinSmooth = 30f, faceTone = 20f),
            onProgress = { progress = it },
            checkpoint = { checkpoints++ }
        )

        assertEquals(1f, progress, 0.001f)
        assertTrue(checkpoints >= 2)
    }

    private fun solidBitmap(width: Int, height: Int, color: Int): Bitmap =
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
}
