package com.example

import com.example.data.preferences.UserSettings
import com.example.domain.DailyInspirationProvider
import com.example.domain.HijriDate
import com.example.domain.InspirationKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Phase2HomeModeTest {

    @Test
    fun defaultHomeModeIsNormal() {
        val defaults = UserSettings()
        assertEquals("normal", defaults.homeMode)
    }

    @Test
    fun inspirationPoolContainsVerifiedHadithsSiraAndStoriesWithSources() {
        val ramadan = HijriDate(day = 17, month = 9, year = 1447)
        val pool = DailyInspirationProvider.buildPool(ramadan)
        assertTrue(pool.any { it.kind == InspirationKind.HADITH })
        assertTrue(pool.any { it.kind == InspirationKind.SIRA_DATE })
        assertTrue(pool.any { it.kind == InspirationKind.PROPHET_STORY })

        pool.forEach { card ->
            assertTrue("Missing French reference on ${card.id}", card.referenceLatin.isNotBlank())
            assertTrue("Missing Arabic reference on ${card.id}", card.referenceAr.isNotBlank())
            assertTrue("Missing authenticity label on ${card.id}", card.authenticityLatin.isNotBlank())
            assertTrue("Missing Arabic authenticity label on ${card.id}", card.authenticityAr.isNotBlank())
            assertTrue("Missing body text on ${card.id}", card.bodyAr.isNotBlank() && card.bodyFr.isNotBlank())
        }
    }

    @Test
    fun siraEventsMatchCurrentHijriMonthHonestly() {
        val ramadanEvents = DailyInspirationProvider.siraEventsForHijriMonth(HijriDate(17, 9, 1447))
        assertTrue("Expected Ramadan Sira events (Badr/Fath/Revelation)", ramadanEvents.isNotEmpty())
        assertTrue(ramadanEvents.all { it.isHijriDateMatch })

        val shawwalEvents = DailyInspirationProvider.siraEventsForHijriMonth(HijriDate(10, 10, 1447))
        assertTrue("Expected Shawwal Sira events (Uhud/Khandaq)", shawwalEvents.isNotEmpty())

        // Safar has no fabricated exact-date event in our verified catalog
        val safarEvents = DailyInspirationProvider.siraEventsForHijriMonth(HijriDate(5, 2, 1447))
        assertTrue("Expected empty list when no verified Sira event exists for month", safarEvents.isEmpty())
    }

    @Test
    fun randomShuffleAlwaysSelectsDifferentCardWhenPoolHasMultipleItems() {
        val pool = DailyInspirationProvider.buildPool(HijriDate(1, 1, 1447))
        val first = DailyInspirationProvider.pickInitial(pool, daySeed = 42)
        assertNotNull(first)
        val next = DailyInspirationProvider.pickNextRandom(pool, first!!.id, Random(7))
        assertNotNull(next)
        assertNotEquals(first.id, next!!.id)
    }

    @Test
    fun pureArabicInspirationLabelsAndReferencesHaveNoLatinLetters() {
        val latin = Regex("[A-Za-z]")
        val pool = DailyInspirationProvider.buildPool(HijriDate(17, 9, 1447))
        pool.forEach { card ->
            assertFalse(
                "Latin leak in Arabic title for ${card.id}: ${card.titleAr}",
                latin.containsMatchIn(card.titleAr)
            )
            assertFalse(
                "Latin leak in Arabic reference for ${card.id}: ${card.referenceAr}",
                latin.containsMatchIn(card.referenceAr)
            )
            assertFalse(
                "Latin leak in Arabic authenticity for ${card.id}: ${card.authenticityAr}",
                latin.containsMatchIn(card.authenticityAr)
            )
        }
    }
}
