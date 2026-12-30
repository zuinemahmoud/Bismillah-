package com.example

import com.example.ai.AiRagQueryHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Lot15StabilityAndAiLogicTest {

    @Test
    fun ragKeywords_preserveShortIslamicTermsAndFilterStopwords() {
        val fr = AiRagQueryHelper.extractKeywords("Quelle est la dua pour le jeûne et l'aïd avec la foi ?")
        assertTrue(fr.contains("dua"))
        assertTrue(fr.contains("jeûne"))
        assertTrue(fr.contains("aïd"))
        assertTrue(fr.contains("foi"))
        assertFalse(fr.contains("pour"))
        assertFalse(fr.contains("avec"))
        assertFalse(fr.contains("est"))

        val en = AiRagQueryHelper.extractKeywords("What is the best eid and witr prayer in Islam?")
        assertTrue(en.contains("eid"))
        assertTrue(en.contains("witr"))
        assertTrue(en.contains("prayer"))
        assertFalse(en.contains("the"))
        assertFalse(en.contains("what"))

        val ar = AiRagQueryHelper.extractKeywords("ما هو حكم الوتر في رمضان؟")
        assertTrue(ar.contains("حكم"))
        assertTrue(ar.contains("الوتر"))
        assertTrue(ar.contains("رمضان"))
        assertFalse(ar.contains("في"))
        assertFalse(ar.contains("ما"))
    }

    @Test
    fun ragKeywords_areDistinctAndCapped() {
        val kw = AiRagQueryHelper.extractKeywords("zakat zakat hajj umrah ramadan tawaf sai qibla quran hadith")
        assertEquals(AiRagQueryHelper.MAX_KEYWORDS, kw.size)
        assertEquals(kw.distinct().size, kw.size)
    }

    @Test
    fun ragSnippetsAndBudget_enforceStrictLimits() {
        val noisy = "Line1   \n\n  Line2 " + "a".repeat(600)
        val compact = AiRagQueryHelper.compactSnippet(noisy, maxChars = 120)
        assertTrue(compact.length <= 120)
        assertTrue(compact.endsWith("…"))
        assertFalse(compact.contains("\n"))

        val hugeLines = List(20) { idx -> "Excerpt #$idx: " + "x".repeat(300) }
        val joined = AiRagQueryHelper.joinWithBudget(hugeLines, maxTotalChars = 1_000)
        assertTrue(joined.length <= 1_000)
        assertTrue(joined.contains("Excerpt #0"))
    }
}
