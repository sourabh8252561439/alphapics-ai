package com.example.video

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalVideoModelTest {
    @Test
    fun `audio speed and trim changes do not invalidate visual effects`() {
        val base = LocalVideoSettings(cropInsetPercent = 12f, exposure = 30f)
        assertEquals(base.visualPreviewSettings(), base.copy(
            speed = 2f, muted = true, musicVolume = 75f, trimStartMs = 1_000,
            trimEndMs = 8_000, splitAtMs = 4_000
        ).visualPreviewSettings())
        assertFalse(base.visualPreviewSettings() == base.copy(cropInsetPercent = 20f).visualPreviewSettings())
    }

    @Test
    fun `music clock follows trimmed output time at normal music speed and loops`() {
        val settings = LocalVideoSettings(trimStartMs = 2_000, speed = 2f)
        assertEquals(0L, settings.musicPositionMs(1_000, 3_000))
        assertEquals(2_000L, settings.musicPositionMs(6_000, 3_000))
        assertEquals(1_000L, settings.musicPositionMs(10_000, 3_000))
        assertEquals(4_000L, settings.musicPositionMs(10_000, -1))
        assertEquals(0.35f, settings.musicGain, 0.0001f)
    }

    @Test
    fun `button commit and undo close an in flight drag without losing its boundary`() {
        val history = LocalVideoHistory(LocalVideoSettings())
        history.beginGesture()
        history.updateWorking { copy(cropInsetPercent = 20f) }
        history.commit("Mute") { copy(muted = true) }
        history.endGesture("Late release")
        assertEquals(2, history.undoCount)
        assertTrue(history.undo())
        assertFalse(history.settings.muted)
        assertEquals(20f, history.settings.cropInsetPercent)
        assertTrue(history.undo())
        assertEquals(0f, history.settings.cropInsetPercent)
        history.beginGesture()
        history.updateWorking { copy(speed = 2f) }
        assertTrue(history.undo())
        assertEquals(1f, history.settings.speed)
        assertTrue(history.redo())
        assertEquals(2f, history.settings.speed)
    }

    @Test
    fun `settings sanitize time speed crop overlays and color`() {
        val settings = LocalVideoSettings(
            trimStartMs = -100,
            trimEndMs = 99_000,
            splitAtMs = 99_000,
            speed = 9f,
            cropInsetPercent = 90f,
            rotationDegrees = 810,
            textOpacity = -4f,
            stickerOpacity = 150f,
            exposure = 400f,
            saturation = -400f
        ).sanitized(durationMs = 10_000)

        assertEquals(0L, settings.trimStartMs)
        assertEquals(10_000L, settings.trimEndMs)
        assertEquals(9_999L, settings.splitAtMs)
        assertEquals(4f, settings.speed)
        assertEquals(45f, settings.cropInsetPercent)
        assertEquals(90, settings.rotationDegrees)
        assertEquals(0f, settings.textOpacity)
        assertEquals(100f, settings.stickerOpacity)
        assertEquals(100f, settings.exposure)
        assertEquals(-100f, settings.saturation)
    }

    @Test
    fun `trim and split intervals remain valid`() {
        val source = VideoSourceInfo(durationMs = 12_000, width = 1920, height = 1080)
        val settings = LocalVideoSettings(trimStartMs = 2_000, trimEndMs = 10_000, splitAtMs = 6_000)

        assertEquals(VideoInterval(2_000, 10_000), settings.trimInterval(source))
        assertEquals(
            listOf(VideoInterval(2_000, 6_000), VideoInterval(6_000, 10_000)),
            settings.splitIntervals(source)
        )
    }

    @Test
    fun `history groups gesture into one undo step`() {
        val history = LocalVideoHistory(LocalVideoSettings())
        history.beginGesture()
        repeat(20) { history.updateWorking { copy(speed = 1f + it / 20f) } }
        history.endGesture("Speed")

        assertEquals(1, history.undoCount)
        assertTrue(history.canUndo)
        history.undo()
        assertEquals(1f, history.settings.speed)
        assertTrue(history.canRedo)
    }

    @Test
    fun `capability catalog accounts for every requested tool honestly`() {
        val capabilities = LocalVideoCapability.entries.associateBy { it.tool }
        assertEquals(LocalVideoTool.entries.toSet(), capabilities.keys)
        assertFalse(capabilities.getValue(LocalVideoTool.GIF).supported)
        assertFalse(capabilities.getValue(LocalVideoTool.TRANSITIONS).supportsCrossfade)
        assertTrue(capabilities.getValue(LocalVideoTool.FRAME).supported)
    }

    @Test
    fun `twenty committed operations undo and redo step by step`() {
        val history = LocalVideoHistory(LocalVideoSettings())
        repeat(20) { index -> history.commit("Edit ${index + 1}") { copy(exposure = index + 1f) } }

        assertEquals(20, history.undoCount)
        repeat(20) { assertTrue(history.undo()) }
        assertEquals(0f, history.settings.exposure)
        repeat(20) { assertTrue(history.redo()) }
        assertEquals(20f, history.settings.exposure)
    }

    @Test
    fun `one millisecond trim sanitizes without crashing but cannot split`() {
        val source = VideoSourceInfo(durationMs = 2_000, width = 1920, height = 1080)
        val settings = LocalVideoSettings(trimStartMs = 1_999, trimEndMs = 2_000).sanitized(source.durationMs)

        assertEquals(1_999, settings.trimStartMs)
        assertEquals(2_000, settings.trimEndMs)
        runCatching { settings.splitIntervals(source) }.also { assertTrue(it.isFailure) }
    }
}
