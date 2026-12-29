package com.example

import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.HadithStudyHelper
import com.example.data.catalog.LearningDomainsCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot9HadithAndLearningTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun hadithCatalog_coversRequiredSunniCollectionsOnly() {
        val ids = HadithCatalog.allCollections.map { it.id }.toSet()
        val required = listOf(
            "bukhari", "muslim", "abudawud", "tirmidhi", "nasai", "ibnmajah",
            "malik", "ahmad", "riyad", "nawawi", "adab", "al_adhkar"
        )
        required.forEach { req ->
            assertTrue("Missing required Sunni collection: $req", req in ids)
        }
        listOf("kafi", "rabi", "musnad_zayd").forEach { removed ->
            assertFalse("Non-Sunni collection must be excluded: $removed", removed in ids)
        }
        assertEquals(15, HadithCatalog.allCollections.size)

        HadithCatalog.allCollections.forEach { col ->
            assertFalse("Latin in AR title: ${col.titleAr}", latinRegex.containsMatchIn(col.titleAr))
            assertFalse("Latin in AR author: ${col.authorAr}", latinRegex.containsMatchIn(col.authorAr))
            val tradAr = HadithCatalog.traditionLabel(col.traditionTag, AppLanguage.AR)
            assertFalse("Latin in AR tradition label: $tradAr", latinRegex.containsMatchIn(tradAr))
            if (col.availability != "FULL_DOWNLOADABLE") {
                assertNull("Non-downloadable collection must have null apiSlug: ${col.id}", col.apiSlug)
                assertNull("Non-downloadable collection must not emit CDN URL: ${col.id}", col.editionUrl("ar"))
            }
        }
    }

    @Test
    fun hadithStudyHelper_splitsSanadMatnAndExtractsNarratorHint() {
        val arText = "حدثنا الحميدي عن عمر بن الخطاب قال رسول الله صلى الله عليه وسلم إنما الأعمال بالنيات وإنما لكل امرئ ما نوى"
        val arSplit = HadithStudyHelper.splitSanadMatn(arText, isArabic = true)
        assertTrue(arSplit.isHeuristicSplit)
        assertTrue(arSplit.sanad.contains("عمر بن الخطاب"))
        assertTrue(arSplit.matn.startsWith("قال رسول الله"))
        val arNarrator = HadithStudyHelper.extractNarratorHint(arSplit.sanad, isArabic = true)
        assertTrue(arNarrator.contains("عمر"))

        val enText = "Narrated Umar bin Al-Khattab: The Messenger of Allah said, \"The reward of deeds depends upon the intentions.\""
        val enSplit = HadithStudyHelper.splitSanadMatn(enText, isArabic = false)
        assertTrue(enSplit.isHeuristicSplit)
        assertTrue(enSplit.sanad.contains("Umar"))
        assertTrue(enSplit.matn.startsWith("The Messenger of Allah"))
        val enNarrator = HadithStudyHelper.extractNarratorHint(enSplit.sanad, isArabic = false)
        assertEquals("Umar bin Al-Khattab", enNarrator)

        // Short text without markers must NOT invent a split
        val short = HadithStudyHelper.splitSanadMatn("الدين النصيحة", isArabic = true)
        assertFalse(short.isHeuristicSplit)
        assertEquals("", short.sanad)
    }

    @Test
    fun hadithNotesCodec_crudCorruptSafeAndCapped() {
        var json = ""
        json = HadithStudyHelper.upsertNote(json, "bukhari_1", "الإخلاص أساس العمل")
        json = HadithStudyHelper.upsertNote(json, "muslim_8", "حديث جبريل")
        var map = HadithStudyHelper.decodeNotes(json)
        assertEquals(2, map.size)
        assertEquals("الإخلاص أساس العمل", map["bukhari_1"])

        // Update existing note
        json = HadithStudyHelper.upsertNote(json, "bukhari_1", "تأمل النية يومياً")
        assertEquals("تأمل النية يومياً", HadithStudyHelper.decodeNotes(json)["bukhari_1"])

        // Empty text deletes note
        json = HadithStudyHelper.upsertNote(json, "muslim_8", "   ")
        map = HadithStudyHelper.decodeNotes(json)
        assertEquals(1, map.size)
        assertFalse(map.containsKey("muslim_8"))

        // Corrupt JSON never crashes
        assertTrue(HadithStudyHelper.decodeNotes("{broken").isEmpty())

        // Cap length and max entries
        val longJson = HadithStudyHelper.upsertNote("", "k", "ا".repeat(2500))
        assertEquals(HadithStudyHelper.MAX_NOTE_LENGTH, HadithStudyHelper.decodeNotes(longJson)["k"]?.length)

        var many = ""
        for (i in 1..(HadithStudyHelper.MAX_NOTES + 10)) {
            many = HadithStudyHelper.upsertNote(many, "bukhari_$i", "note $i")
        }
        assertEquals(HadithStudyHelper.MAX_NOTES, HadithStudyHelper.decodeNotes(many).size)
    }

    @Test
    fun learningDomains_hasAll16DomainsArabicCleanAndProgressAccurate() {
        val domains = LearningDomainsCatalog.all16Domains
        assertEquals(16, domains.size)
        val expectedIds = listOf(
            "quran", "hadith", "aqidah", "fiqh_usul", "ibadat", "sirah",
            "prophets", "companions", "ethics", "arabic", "history",
            "madhhabs", "world_heritage", "family", "hajj_umrah", "muamalat"
        )
        assertEquals(expectedIds, domains.map { it.id })

        domains.forEach { d ->
            assertFalse("Latin in AR domain title: ${d.titleAr}", latinRegex.containsMatchIn(d.titleAr))
            assertFalse("Latin in AR domain summary: ${d.summaryAr}", latinRegex.containsMatchIn(d.summaryAr))
            assertFalse("Latin in AR domain refs: ${d.classicalRefsAr}", latinRegex.containsMatchIn(d.classicalRefsAr))
            assertFalse("Latin in AR domain audio: ${d.audioGuidanceAr}", latinRegex.containsMatchIn(d.audioGuidanceAr))
            assertEquals(3, d.checkpointsAr.size)
            assertEquals(3, d.checkpointsFr.size)
            assertEquals(3, d.checkpointsEn.size)
            assertEquals(3, d.checkpointsEs.size)
            d.checkpointsAr.forEach { cp ->
                assertFalse("Latin in AR checkpoint: $cp", latinRegex.containsMatchIn(cp))
            }
            AppLanguage.entries.forEach { lang ->
                assertTrue(d.title(lang).isNotBlank())
                assertTrue(d.summary(lang).isNotBlank())
                assertTrue(d.audioGuidance(lang).isNotBlank())
            }
        }

        val sampleDone = setOf("domain_quran_0", "domain_quran_2", "domain_hadith_1", "unrelated_key")
        val (done, total) = LearningDomainsCatalog.overallProgress(sampleDone)
        assertEquals(3, done)
        assertEquals(48, total)
    }

    @Test
    fun userSettings_lot9DefaultsClean() {
        assertEquals("", UserSettings().hadithNotesJson)
    }
}
