package com.example

import com.example.data.catalog.LearningCardsAndQuizCatalog
import com.example.data.catalog.LearningPracticeGuidesCatalog
import com.example.domain.HijriDate
import com.example.domain.RamadanCalculator
import com.example.domain.RamadanGuideCatalog
import com.example.domain.RamadanMilestoneKind
import com.example.domain.RamadanMomentInfo
import com.example.domain.RamadanStateCodec
import com.example.domain.RamadanTrackerState
import com.example.i18n.AppLanguage
import com.example.ui.components.FloatingMenuContext
import com.example.ui.components.computeSmartQuickActions
import com.example.ui.screens.computeLearningGlobalStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot17EnrichedLearningAndRamadanTest {

    private val latinRegex = Regex("[A-Za-z]")

    private fun fakeMoment(
        isRamadanNow: Boolean,
        daysUntilRamadan: Int,
        currentDay: Int = if (isRamadanNow) 12 else 0,
    ): RamadanMomentInfo = RamadanMomentInfo(
        currentHijri = HijriDate(year = 1448, month = if (isRamadanNow) 9 else 5, day = 1),
        targetRamadanYear = 1448,
        isRamadanNow = isRamadanNow,
        currentRamadanDay = currentDay,
        daysUntilRamadan = daysUntilRamadan,
        isLastTenNights = isRamadanNow && currentDay >= 20,
        isOddNightTonight = isRamadanNow && currentDay in listOf(21, 23, 25, 27, 29),
        estimatedStartMillis = 1_800_000_000_000L,
        estimatedEidMillis = 1_802_592_000_000L,
        lastThirdStartMillis = 1_800_020_000_000L,
        nextMilestoneKind = RamadanMilestoneKind.IFTAR,
        nextMilestoneMillis = 1_800_010_000_000L,
    )

    @Test
    fun ramadanAdaptiveVisibility_studentAlwaysShown_simpleShownOnlyNearOrDuringRamadan() {
        val activeRamadan = fakeMoment(isRamadanNow = true, daysUntilRamadan = 0, currentDay = 15)
        val within3Months = fakeMoment(isRamadanNow = false, daysUntilRamadan = 90)
        val at4MonthsEdge = fakeMoment(isRamadanNow = false, daysUntilRamadan = 120)
        val beyond4Months = fakeMoment(isRamadanNow = false, daysUntilRamadan = 121)
        val farOut = fakeMoment(isRamadanNow = false, daysUntilRamadan = 240)

        // Student mode: ALWAYS visible regardless of distance
        assertTrue(RamadanCalculator.shouldShowRamadanModule("student", activeRamadan))
        assertTrue(RamadanCalculator.shouldShowRamadanModule("student", within3Months))
        assertTrue(RamadanCalculator.shouldShowRamadanModule("student", at4MonthsEdge))
        assertTrue(RamadanCalculator.shouldShowRamadanModule("student", beyond4Months))
        assertTrue(RamadanCalculator.shouldShowRamadanModule("student", farOut))

        // Simple/Normal mode: ONLY visible when active or <= 120 days (~3-4 months)
        assertTrue(RamadanCalculator.shouldShowRamadanModule("normal", activeRamadan))
        assertTrue(RamadanCalculator.shouldShowRamadanModule("normal", within3Months))
        assertTrue(RamadanCalculator.shouldShowRamadanModule("normal", at4MonthsEdge))
        assertFalse(RamadanCalculator.shouldShowRamadanModule("normal", beyond4Months))
        assertFalse(RamadanCalculator.shouldShowRamadanModule("normal", farOut))

        // Special Ramadan seasonal flag follows approach/active window
        assertTrue(RamadanCalculator.isRamadanSpecialSeason(activeRamadan))
        assertTrue(RamadanCalculator.isRamadanSpecialSeason(at4MonthsEdge))
        assertFalse(RamadanCalculator.isRamadanSpecialSeason(beyond4Months))
    }

    @Test
    fun ramadanCountdownFormatter_formatsAcrossLanguagesAndCleanArabic() {
        val active = fakeMoment(isRamadanNow = true, daysUntilRamadan = 0, currentDay = 10)
        val monthsAndDays = fakeMoment(isRamadanNow = false, daysUntilRamadan = 95)
        val exactMonths = fakeMoment(isRamadanNow = false, daysUntilRamadan = 90)
        val daysOnly = fakeMoment(isRamadanNow = false, daysUntilRamadan = 18)

        AppLanguage.entries.forEach { lang ->
            val a = RamadanCalculator.formatRemainingUntilRamadan(active, lang, arabicDigits = lang == AppLanguage.AR)
            val b = RamadanCalculator.formatRemainingUntilRamadan(monthsAndDays, lang, arabicDigits = lang == AppLanguage.AR)
            val c = RamadanCalculator.formatRemainingUntilRamadan(exactMonths, lang, arabicDigits = lang == AppLanguage.AR)
            val d = RamadanCalculator.formatRemainingUntilRamadan(daysOnly, lang, arabicDigits = lang == AppLanguage.AR)
            assertTrue(a.isNotBlank())
            assertTrue(b.isNotBlank())
            assertTrue(c.isNotBlank())
            assertTrue(d.isNotBlank())
            if (lang == AppLanguage.AR) {
                assertFalse("Latin in AR countdown active: $a", latinRegex.containsMatchIn(a))
                assertFalse("Latin in AR countdown m+d: $b", latinRegex.containsMatchIn(b))
                assertFalse("Latin in AR countdown exact m: $c", latinRegex.containsMatchIn(c))
                assertFalse("Latin in AR countdown days: $d", latinRegex.containsMatchIn(d))
            }
        }
        val frLabel = RamadanCalculator.formatRemainingUntilRamadan(monthsAndDays, AppLanguage.FR, false)
        assertTrue(frLabel.contains("3 mois") && frLabel.contains("5 j"))
    }

    @Test
    fun ramadanStateCodec_preservesPrepChecklistAndHandlesLegacyJson() {
        val state = RamadanTrackerState(
            hijriYear = 1448,
            fastedDays = setOf(1, 2),
            prepChecklist = setOf("prep_niyyah", "prep_khatm_goal", "prep_qada"),
        )
        val encoded = RamadanStateCodec.encode(state)
        val decoded = RamadanStateCodec.decode(encoded)
        assertEquals(setOf("prep_niyyah", "prep_khatm_goal", "prep_qada"), decoded.prepChecklist)
        assertEquals(setOf(1, 2), decoded.fastedDays)

        val legacyJson = """{"hijriYear":1448,"fastedDays":[1]}"""
        val decodedLegacy = RamadanStateCodec.decode(legacyJson)
        assertTrue(decodedLegacy.prepChecklist.isEmpty())
        assertEquals(setOf(1), decodedLegacy.fastedDays)
    }

    @Test
    fun ramadanGuideCatalog_hasComprehensiveCleanMultilingualTopicsAndChecklist() {
        assertTrue(RamadanGuideCatalog.categories.size >= 7)
        assertTrue(RamadanGuideCatalog.topics.size >= 8)
        assertTrue(RamadanGuideCatalog.preRamadanChecklist.size >= 6)

        RamadanGuideCatalog.topics.forEach { t ->
            assertFalse("Latin in AR topic title: ${t.titleAr}", latinRegex.containsMatchIn(t.titleAr))
            assertFalse("Latin in AR topic summary: ${t.summaryAr}", latinRegex.containsMatchIn(t.summaryAr))
            assertFalse("Latin in AR topic source: ${t.sourceAr}", latinRegex.containsMatchIn(t.sourceAr))
            assertTrue(t.bulletPointsAr.isNotEmpty())
            assertEquals(t.bulletPointsAr.size, t.bulletPointsFr.size)
            assertEquals(t.bulletPointsAr.size, t.bulletPointsEn.size)
            assertEquals(t.bulletPointsAr.size, t.bulletPointsEs.size)
            t.bulletPointsAr.forEach { kp ->
                assertFalse("Latin in AR keyPoint: $kp", latinRegex.containsMatchIn(kp))
            }
            AppLanguage.entries.forEach { lang ->
                assertTrue(t.title(lang).isNotBlank())
                assertTrue(t.summary(lang).isNotBlank())
                assertTrue(t.source(lang).isNotBlank())
            }
        }
        RamadanGuideCatalog.preRamadanChecklist.forEach { p ->
            assertFalse("Latin in AR prep item: ${p.titleAr}", latinRegex.containsMatchIn(p.titleAr))
        }
    }

    @Test
    fun learningCatalogs_coverAll6Guides24FlashcardsAnd24QuizQuestionsArabicClean() {
        val guides = LearningPracticeGuidesCatalog.allGuides
        assertEquals(6, guides.size)
        assertEquals(
            listOf("wudu", "salah", "ghusl", "tayammum", "fasting", "zakat"),
            guides.map { it.id },
        )
        guides.forEach { g ->
            assertTrue("Guide ${g.id} must have >= 3 steps", g.steps.size >= 3)
            assertFalse("Latin in AR guide title: ${g.titleAr}", latinRegex.containsMatchIn(g.titleAr))
            assertFalse("Latin in AR guide summary: ${g.summaryAr}", latinRegex.containsMatchIn(g.summaryAr))
            g.steps.forEach { step ->
                assertFalse("Latin in AR step title: ${step.titleAr}", latinRegex.containsMatchIn(step.titleAr))
                assertFalse("Latin in AR step detail: ${step.detailAr}", latinRegex.containsMatchIn(step.detailAr))
                assertFalse("Latin in AR step ref: ${step.refAr}", latinRegex.containsMatchIn(step.refAr))
                AppLanguage.entries.forEach { lang ->
                    assertTrue(step.title(lang).isNotBlank())
                    assertTrue(step.detail(lang).isNotBlank())
                    assertTrue(step.reference(lang).isNotBlank())
                }
            }
        }

        val cards = LearningCardsAndQuizCatalog.flashcards
        assertEquals(24, cards.size)
        assertTrue(cards.any { it.categoryId == "ramadan" })
        cards.forEach { c ->
            assertFalse("Latin in AR flashcard front: ${c.frontAr}", latinRegex.containsMatchIn(c.frontAr))
            assertFalse("Latin in AR flashcard back: ${c.backAr}", latinRegex.containsMatchIn(c.backAr))
            assertFalse("Latin in AR flashcard ref: ${c.refAr}", latinRegex.containsMatchIn(c.refAr))
            AppLanguage.entries.forEach { lang ->
                assertTrue(c.front(lang).isNotBlank())
                assertTrue(c.back(lang).isNotBlank())
                assertTrue(c.reference(lang).isNotBlank())
            }
        }

        val quiz = LearningCardsAndQuizCatalog.quizQuestions
        assertEquals(24, quiz.size)
        assertTrue(quiz.any { it.categoryId == "ramadan" })
        quiz.forEach { q ->
            assertEquals(4, q.optionsAr.size)
            assertEquals(4, q.optionsFr.size)
            assertEquals(4, q.optionsEn.size)
            assertEquals(4, q.optionsEs.size)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertFalse("Latin in AR quiz q: ${q.questionAr}", latinRegex.containsMatchIn(q.questionAr))
            assertFalse("Latin in AR quiz exp: ${q.explanationAr}", latinRegex.containsMatchIn(q.explanationAr))
            assertFalse("Latin in AR quiz ref: ${q.refAr}", latinRegex.containsMatchIn(q.refAr))
            AppLanguage.entries.forEach { lang ->
                assertTrue(q.question(lang).isNotBlank())
                assertTrue(q.explanation(lang).isNotBlank())
                assertTrue(q.reference(lang).isNotBlank())
            }
        }
    }

    @Test
    fun learningStatsAndFloatingMenuRamadanPrioritization() {
        val sampleDone = setOf(
            "guide_wudu_niyyah",
            "flashcard_mastered_fc_fatiha_pillar",
            "domain_quran_0",
        )
        val (done, total, masteredCards) = computeLearningGlobalStats(
            completedSteps = sampleDone,
            practiceGuides = LearningPracticeGuidesCatalog.allGuides,
            flashcards = LearningCardsAndQuizCatalog.flashcards,
        )
        assertEquals(3, done)
        assertTrue(total > 80)
        assertEquals(1, masteredCards)

        val ramadanActions = computeSmartQuickActions(
            FloatingMenuContext(
                currentRoute = "home",
                isRamadanSeason = true,
                ramadanRemainingLabel = "Dans 2 mois",
            )
        )
        assertTrue(ramadanActions.any { it.key == "ramadan" })

        val insideRamadanActions = computeSmartQuickActions(
            FloatingMenuContext(
                currentRoute = "ramadan",
                isRamadanSeason = true,
            )
        )
        assertFalse(insideRamadanActions.any { it.key == "ramadan" })
    }
}
