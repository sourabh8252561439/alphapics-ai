package com.example.video

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LocalVideoEffectsTest {
    @Test
    fun `media3 effect graph includes geometry grade color and overlays`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settings = LocalVideoSettings(
            cropInsetPercent = 8f,
            rotationDegrees = 90,
            aspectRatio = VideoAspectRatio.SQUARE,
            filter = VideoFilter.CINEMATIC,
            exposure = 10f,
            contrast = 18f,
            saturation = 12f,
            textEnabled = true,
            text = "AlphaPics",
            sticker = VideoSticker.BRAND
        )

        val effects = LocalVideoEngine.buildVideoEffects(context, settings)

        assertTrue(effects.size >= 8)
    }
}
