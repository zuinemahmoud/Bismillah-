package com.example

import com.example.data.preferences.UserSettings
import com.example.service.AudioPlaybackState
import com.example.ui.components.FloatingAudioSleepOptionsMin
import com.example.ui.components.FloatingAudioSpeeds
import com.example.ui.components.buildFavoriteAudioKey
import com.example.ui.components.clampAudioPopupXFrac
import com.example.ui.components.clampAudioPopupYBias
import com.example.ui.components.formatSleepTimerCountdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase4FloatingAudioTest {

    @Test
    fun favoriteAudioKeyMapsRadioPodcastAndSurahCleanly() {
        assertNull(buildFavoriteAudioKey(AudioPlaybackState()))
        assertEquals(
            "radio:makkah_quran",
            buildFavoriteAudioKey(AudioPlaybackState(title = "Radio", isRadio = true, activeRadioId = "makkah_quran"))
        )
        assertEquals(
            "podcast:ep_42",
            buildFavoriteAudioKey(AudioPlaybackState(title = "Ep", isPodcast = true, activeEpisodeId = "ep_42"))
        )
        assertEquals(
            "surah:18",
            buildFavoriteAudioKey(AudioPlaybackState(title = "Al-Kahf", surahNumber = 18))
        )
    }

    @Test
    fun sleepTimerFormatsCountdownInLatinAndArabicIndicDigits() {
        assertEquals("00:00", formatSleepTimerCountdown(-5, useArabicIndic = false))
        assertEquals("05:09", formatSleepTimerCountdown(309, useArabicIndic = false))
        assertEquals("١٢:٣٠", formatSleepTimerCountdown(750, useArabicIndic = true))
    }

    @Test
    fun popupCoordinatesClampToSafeBounds() {
        assertEquals(0f, clampAudioPopupXFrac(-1f), 0.0001f)
        assertEquals(0.45f, clampAudioPopupXFrac(0.45f), 0.0001f)
        assertEquals(1f, clampAudioPopupXFrac(2.5f), 0.0001f)
        assertEquals(0f, clampAudioPopupYBias(-0.2f), 0.0001f)
        assertEquals(0.72f, clampAudioPopupYBias(0.99f), 0.0001f)
    }

    @Test
    fun speedsAndSleepOptionsContainExpectedPresets() {
        assertTrue(FloatingAudioSpeeds.containsAll(listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)))
        assertTrue(FloatingAudioSleepOptionsMin.containsAll(listOf(0, 10, 20, 30, 45, 60)))
    }

    @Test
    fun defaultFloatingAudioPositionDoesNotOverlapRightDockedMenu() {
        val defaults = UserSettings()
        assertEquals("right", defaults.floatingMenuSide)
        assertEquals(0f, defaults.floatingAudioXFraction, 0.0001f)
        assertEquals(0f, defaults.floatingAudioYBias, 0.0001f)
        assertTrue(defaults.favoriteAudioKeys.isEmpty())
    }
}
