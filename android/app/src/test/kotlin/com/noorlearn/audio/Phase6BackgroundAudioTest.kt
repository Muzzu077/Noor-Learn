package com.noorlearn.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase6BackgroundAudioTest {

    @Test
    fun `seek target clamps cleanly within zero and duration`() {
        assertEquals(0L, computeSeekTargetMs(3_000L, -10_000L, 120_000L))
        assertEquals(120_000L, computeSeekTargetMs(115_000L, 10_000L, 120_000L))
        assertEquals(45_000L, computeSeekTargetMs(35_000L, 10_000L, 120_000L))
        assertEquals(0L, computeSeekTargetMs(5_000L, -10_000L, 0L))
    }

    @Test
    fun `playback time formats minutes, hours, and negative values safely`() {
        assertEquals("0:00", formatPlaybackTime(-5_000L))
        assertEquals("0:09", formatPlaybackTime(9_000L))
        assertEquals("2:05", formatPlaybackTime(125_000L))
        assertEquals("1:02:03", formatPlaybackTime((3600L + 120L + 3L) * 1000L))
    }

    @Test
    fun `resolvePlayAction toggles same URL and starts new URL`() {
        val urlA = "https://cdn.example.com/001.mp3"
        val urlB = "https://cdn.example.com/002.mp3"
        assertEquals(PlayActionDecision.TOGGLE_CURRENT, resolvePlayAction(urlA, urlA))
        assertEquals(PlayActionDecision.START_NEW_TRACK, resolvePlayAction(urlA, urlB))
        assertEquals(PlayActionDecision.START_NEW_TRACK, resolvePlayAction(null, urlA))
        assertEquals(PlayActionDecision.START_NEW_TRACK, resolvePlayAction(urlA, null))
    }

    @Test
    fun `ui state computes progress and active track cleanly`() {
        val empty = SurahPlaybackUiState()
        assertFalse(empty.hasActiveTrack)
        assertEquals(0f, empty.progress, 0.0001f)

        val active = SurahPlaybackUiState(
            activeUrl = "https://cdn.example.com/018.mp3",
            surahName = "Al-Kahf",
            reciterName = "Alafasy",
            positionMs = 30_000L,
            durationMs = 120_000L,
            isPlaying = true
        )
        assertTrue(active.hasActiveTrack)
        assertEquals(0.25f, active.progress, 0.0001f)
    }
}
