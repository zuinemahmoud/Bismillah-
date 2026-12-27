package com.example

import com.example.data.preferences.UserSettings
import com.example.ui.components.AllQuickMenuItems
import com.example.ui.components.FloatingMenuContext
import com.example.ui.components.clampFloatingMenuVerticalBias
import com.example.ui.components.computeSmartQuickActions
import com.example.ui.components.snapFloatingMenuDockSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase3FloatingMenuTest {

    @Test
    fun snapDockSideSnapsLeftAndRightAccurately() {
        assertEquals("left", snapFloatingMenuDockSide(centerX = 120f, containerWidth = 1080f))
        assertEquals("left", snapFloatingMenuDockSide(centerX = 539f, containerWidth = 1080f))
        assertEquals("right", snapFloatingMenuDockSide(centerX = 540f, containerWidth = 1080f))
        assertEquals("right", snapFloatingMenuDockSide(centerX = 950f, containerWidth = 1080f))
        assertEquals("right", snapFloatingMenuDockSide(centerX = 0f, containerWidth = 0f))
    }

    @Test
    fun verticalBiasClampsInsideSafeBounds() {
        assertEquals(0f, clampFloatingMenuVerticalBias(-0.5f), 0.0001f)
        assertEquals(0.35f, clampFloatingMenuVerticalBias(0.35f), 0.0001f)
        assertEquals(0.72f, clampFloatingMenuVerticalBias(1.4f), 0.0001f)
    }

    @Test
    fun smartActionsPrioritizePrayerWhenImminentAndAudioWhenActive() {
        val prayerSoon = computeSmartQuickActions(
            FloatingMenuContext(
                currentRoute = "home",
                minutesToNextPrayer = 10L,
                hasActiveAudio = true,
            )
        )
        assertTrue(prayerSoon.isNotEmpty())
        assertEquals("prayers", prayerSoon.first().key)
        assertTrue(prayerSoon.any { it.key == "qibla" })
        assertTrue(prayerSoon.any { it.key == "radio_popup" || it.key == "audio_hub" })
        assertFalse(prayerSoon.any { it.key == "home" })
    }

    @Test
    fun smartActionsPrioritizeResumeQuranOnFriday() {
        val friday = computeSmartQuickActions(
            FloatingMenuContext(
                currentRoute = "library",
                minutesToNextPrayer = 120L,
                isFriday = true,
            )
        )
        assertEquals("resume_quran", friday.first().key)
        assertFalse(friday.any { it.key == "library" })
    }

    @Test
    fun defaultUserSettingsEnableAllFloatingMenuFeatures() {
        val defaults = UserSettings()
        assertTrue(defaults.floatingMenuEnabled)
        assertEquals("right", defaults.floatingMenuSide)
        assertEquals(0f, defaults.floatingMenuVerticalBias, 0.0001f)
        assertTrue(defaults.floatingMenuShowModeSwitch)
        assertTrue(defaults.floatingMenuShowPrayerStrip)
        assertTrue(defaults.floatingMenuShowLastRead)
        assertTrue(defaults.floatingMenuShowAudioStrip)
        assertTrue(defaults.floatingMenuAutoDim)
    }

    @Test
    fun arabicQuickMenuLabelsContainNoLatinCharacters() {
        val latin = Regex("[A-Za-z]")
        AllQuickMenuItems.forEach { item ->
            assertFalse(
                "Arabic label for '${item.key}' must not contain Latin letters: '${item.labelAr}'",
                latin.containsMatchIn(item.labelAr)
            )
        }
    }
}
