package com.example

import com.example.ai.AiProviderProfile
import com.example.ai.AiProviderType
import com.example.ai.GeminiNativeClient
import com.example.data.catalog.IslamicCatalogExtras
import com.example.domain.AutomationScheduler
import com.example.domain.HifzMaskMode
import com.example.domain.HifzMasteryLevel
import com.example.domain.HifzReviewEntry
import com.example.domain.QuranReviewScheduler
import com.example.domain.ReviewQuality
import com.example.i18n.AppLanguage
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MissionGlobaleTest {

    @Test
    fun expandedThemeGalleryHas14UniquePalettesAndPreservesLegacyKeys() {
        assertEquals(42, ThemePalette.entries.size)
        assertEquals(42, ThemePalette.entries.map { it.key }.toSet().size)
        assertEquals(ThemePalette.SAGE_GREEN, ThemePalette.fromKey("sage_green"))
        assertEquals(ThemePalette.SOFT_ORANGE, ThemePalette.fromKey("soft_orange"))
        assertEquals(ThemePalette.SOFT_BLUE, ThemePalette.fromKey("soft_blue"))
        assertEquals(ThemePalette.SOFT_BROWN, ThemePalette.fromKey("soft_brown"))
        assertEquals(ThemePalette.MUSHAF_CREAM, ThemePalette.fromKey("mushaf_cream"))
        assertEquals(ThemePalette.PURE_OLED, ThemePalette.fromKey("pure_oled"))
        ThemePalette.entries.forEach { p ->
            assertTrue(p.label("ar").isNotBlank())
            assertTrue(p.label("fr").isNotBlank())
            assertTrue(p.label("en").isNotBlank())
        }
    }

    @Test
    fun authenticArabicFontsInclude12UniqueScripts() {
        assertEquals(12, ArabicFontChoice.entries.size)
        assertEquals(12, ArabicFontChoice.entries.map { it.key }.toSet().size)
        assertEquals(ArabicFontChoice.READEX_PRO, ArabicFontChoice.fromKey("readex_pro"))
        assertEquals(ArabicFontChoice.NOTO_SANS_ARABIC, ArabicFontChoice.fromKey("noto_sans_arabic"))
        assertEquals(ArabicFontChoice.AMIRI_QURAN, ArabicFontChoice.fromKey("amiri_quran"))
        assertEquals(ArabicFontChoice.HARMATTAN, ArabicFontChoice.fromKey("harmattan"))
        assertEquals(ArabicFontChoice.LATEEF, ArabicFontChoice.fromKey("lateef"))
        assertEquals(ArabicFontChoice.REEM_KUFI, ArabicFontChoice.fromKey("reem_kufi"))
        ArabicFontChoice.entries.forEach { f ->
            assertTrue(f.localizedLabel("ar").isNotBlank())
            assertTrue(f.localizedLabel("fr").isNotBlank())
            assertTrue(f.localizedLabel("en").isNotBlank())
        }
    }

    @Test
    fun spacedRepetitionReviewSchedulerProgressesAndRoundTripsJson() {
        val baseNow = 1_700_000_000_000L
        val dayMs = 86_400_000L
        val initial = HifzReviewEntry(
            key = "surah:1",
            surah = 1,
            ayahStart = 1,
            ayahEnd = 7,
            titleAr = "الفاتحة",
            titleLatin = "Al-Fatihah",
        )
        val afterGood1 = QuranReviewScheduler.scheduleNext(initial, ReviewQuality.GOOD, baseNow)
        assertEquals(HifzMasteryLevel.REVIEWING, afterGood1.mastery)
        assertEquals(baseNow + 1 * dayMs, afterGood1.nextReviewMs)
        assertFalse(QuranReviewScheduler.isDue(afterGood1, baseNow + 1000L))
        assertTrue(QuranReviewScheduler.isDue(afterGood1, baseNow + 2 * dayMs))

        val afterHard = QuranReviewScheduler.scheduleNext(afterGood1, ReviewQuality.HARD, baseNow)
        assertEquals(HifzMasteryLevel.LEARNING, afterHard.mastery)
        assertEquals(baseNow + 1 * dayMs, afterHard.nextReviewMs)

        val encoded = QuranReviewScheduler.encode(listOf(afterGood1, afterHard))
        val decoded = QuranReviewScheduler.decode(encoded)
        assertEquals(2, decoded.size)
        assertEquals("surah:1", decoded.first().key)
    }

    @Test
    fun hifzMaskingNeverAltersOriginalAndSupportsAllModes() {
        val verse = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ الرَّحْمَٰنِ الرَّحِيمِ"
        assertEquals(verse, QuranReviewScheduler.maskArabicVerse(verse, HifzMaskMode.VISIBLE))
        assertEquals(verse, QuranReviewScheduler.maskArabicVerse(verse, HifzMaskMode.HIDDEN, revealed = true))
        assertNotEquals(verse, QuranReviewScheduler.maskArabicVerse(verse, HifzMaskMode.HIDDEN))
        assertTrue(QuranReviewScheduler.maskArabicVerse(verse, HifzMaskMode.FIRST_WORDS).startsWith("الْحَمْدُ لِلَّهِ"))
        assertTrue(QuranReviewScheduler.maskArabicVerse(verse, HifzMaskMode.FIRST_AND_LAST).endsWith("الرَّحِيمِ"))
    }

    @Test
    fun geminiNativeClientValidatesHttpsAndParsesResponseAndModels() {
        val client = GeminiNativeClient()
        assertTrue(client.validateGenerateUrl("", "test-model-id").isSuccess)
        assertTrue(client.validateGenerateUrl("https://generativelanguage.googleapis.com/v1beta", "custom-model").getOrThrow().endsWith("/models/custom-model:generateContent"))
        assertTrue(client.validateGenerateUrl("http://evil.example.com", "m").isFailure)
        assertTrue(client.validateGenerateUrl("https://generativelanguage.googleapis.com/v1beta", "").isFailure)

        val modelsJson = """{"models":[{"name":"models/alpha-1","displayName":"Alpha 1","supportedGenerationMethods":["generateContent"]},{"name":"models/embed-only","supportedGenerationMethods":["embedContent"]}]}"""
        val models = GeminiNativeClient.parseModels(modelsJson)
        assertEquals(1, models.size)
        assertEquals("alpha-1", models.first().id)

        val respJson = """{"candidates":[{"content":{"parts":[{"text":"السلام عليكم"}]}}]}"""
        val parsed = GeminiNativeClient.parseResponseText(respJson)
        assertNotNull(parsed)
        assertEquals("السلام عليكم", parsed)

        assertEquals(AiProviderType.GEMINI_NATIVE, AiProviderType.fromKey("gemini_native"))
        val profile = AiProviderProfile(slot = "p1", type = AiProviderType.GEMINI_NATIVE, modelId = "alpha-1")
        assertEquals(AiProviderType.GEMINI_NATIVE, profile.type)

        assertTrue(GeminiNativeClient.safeError("", 503).contains("503"))
        assertTrue(GeminiNativeClient.safeError("", 504).contains("504"))
        assertTrue(com.example.ai.OpenAiCompatibleClient.extractSafeErrorMessage("""{"error":"overloaded"}""", 502).contains("overloaded"))
        assertTrue(com.example.ai.OpenAiCompatibleClient.extractSafeErrorMessage("""{"message":"bad gateway"}""", 502).contains("bad gateway"))
        assertTrue(com.example.ai.OpenAiCompatibleClient.extractSafeErrorMessage("", 503).contains("503"))
        assertTrue(com.example.ai.OpenAiCompatibleClient.extractSafeErrorMessage("", 504).contains("504"))
    }

    @Test
    fun enrichedCatalogsAndAutomationsProvideUniqueLocalizedEntries() {
        val cities = IslamicCatalogExtras.allCities
        assertTrue(cities.size >= 50)
        assertEquals(cities.size, cities.map { it.id }.toSet().size)
        val adhkar = IslamicCatalogExtras.allAdhkar
        assertTrue(adhkar.size >= 20)
        assertEquals(adhkar.size, adhkar.map { it.id }.toSet().size)

        listOf(
            AutomationScheduler.TYPE_MORNING_ADHKAR,
            AutomationScheduler.TYPE_EVENING_ADHKAR,
            AutomationScheduler.TYPE_QURAN_DAILY,
            AutomationScheduler.TYPE_HIFZ_REVIEW,
            AutomationScheduler.TYPE_FRIDAY_KAHF,
            AutomationScheduler.TYPE_SLEEP,
        ).forEach { type ->
            AppLanguage.entries.forEach { lang ->
                val (title, body) = AutomationScheduler.reminderCopy(type, lang)
                assertTrue(title.isNotBlank() && body.isNotBlank())
            }
        }
    }
}
