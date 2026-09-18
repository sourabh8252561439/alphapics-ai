package com.example.video

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalVideoPlanBuilderTest {
    private val source = VideoSourceInfo(20_000, 1920, 1080, hasAudio = true)

    @Test
    fun `plan keeps original source and all requested edits`() {
        val sourceUri = "content://video/source"
        val settings = LocalVideoSettings(
            trimStartMs = 1_000,
            trimEndMs = 15_000,
            cropInsetPercent = 10f,
            rotationDegrees = 90,
            aspectRatio = VideoAspectRatio.SQUARE,
            speed = 1.5f,
            muted = true,
            textEnabled = true,
            text = "Launch",
            sticker = VideoSticker.BRAND,
            filter = VideoFilter.CINEMATIC,
            exposure = 12f,
            contrast = 20f,
            saturation = -8f
        )

        val plan = LocalVideoPlanBuilder.build(sourceUri, source, settings)

        assertEquals(sourceUri, plan.source)
        assertEquals(VideoInterval(1_000, 15_000), plan.interval)
        assertTrue(plan.removeAudio)
        assertEquals(1.5f, plan.speed)
        assertEquals(VideoAspectRatio.SQUARE, plan.aspectRatio)
        assertTrue(plan.visualEffects.contains(VideoEffectType.CROP))
        assertTrue(plan.visualEffects.contains(VideoEffectType.OVERLAY))
        assertFalse(plan.extractAudioOnly)
    }

    @Test
    fun `audio extraction plan removes video but preserves audio`() {
        val plan = LocalVideoPlanBuilder.build(
            "content://video/source",
            source,
            LocalVideoSettings(trimStartMs = 2_000, trimEndMs = 8_000),
            extractAudioOnly = true
        )

        assertTrue(plan.extractAudioOnly)
        assertFalse(plan.removeAudio)
        assertTrue(plan.removeVideo)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `audio extraction rejects source without audio`() {
        LocalVideoPlanBuilder.build(
            "content://video/silent",
            source.copy(hasAudio = false),
            LocalVideoSettings(),
            extractAudioOnly = true
        )
    }
}
