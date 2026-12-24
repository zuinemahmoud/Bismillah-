package com.example

import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.catalog.SearchResultType
import com.example.data.catalog.UniversalLibrarySearch
import com.example.domain.HomeDashboardModel
import com.example.domain.HomeLayoutPreset
import com.example.domain.NisabBasis
import com.example.domain.ZakatCalculator
import com.example.domain.ZakatHistoryEntry
import com.example.domain.ZakatInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FinalEnrichmentTest {

    @Test
    fun universalSearchCoversAll12CategoriesWithArabicNormalization() {
        assertEquals(12, SearchResultType.entries.size)

        // Adhkar search ignoring tashkeel
        val adhkarHits = UniversalLibrarySearch.search("حسبي الله", limit = 60)
        assertTrue("Expected ADHKAR hit for حسبي الله", adhkarHits.any { it.type == SearchResultType.ADHKAR })

        // Hadith sample search
        val hadithHits = UniversalLibrarySearch.search("Bukhari", limit = 60)
        assertTrue("Expected HADITH hit for Bukhari", hadithHits.any { it.type == SearchResultType.HADITH })

        // Radio search
        val radioHits = UniversalLibrarySearch.search("MP3Quran", limit = 80)
        assertTrue("Expected RADIO hit for MP3Quran", radioHits.any { it.type == SearchResultType.RADIO })

        // Podcast preset search
        val podcastHits = UniversalLibrarySearch.search("Qisas", limit = 60)
        assertTrue("Expected PODCAST hit for Qisas", podcastHits.any { it.type == SearchResultType.PODCAST })

        // Learning path search
        val learningHits = UniversalLibrarySearch.search("Ramadan", limit = 60)
        assertTrue("Expected LEARNING_PATH hit for Ramadan", learningHits.any { it.type == SearchResultType.LEARNING_PATH })
    }

    @Test
    fun homeDashboardPresetsAndReorderingStayConsistentAndSafe() {
        assertEquals(HomeLayoutPreset.MINIMAL, HomeLayoutPreset.fromKey("minimal"))
        assertEquals(HomeLayoutPreset.COMPLETE, HomeLayoutPreset.fromKey("complete"))
        assertEquals(HomeLayoutPreset.CUSTOM, HomeLayoutPreset.fromKey("custom"))
        assertTrue(HomeDashboardModel.minimalVisibleKeys.contains("faqih"))
        assertTrue(HomeDashboardModel.minimalVisibleKeys.size < HomeDashboardModel.completeVisibleKeys.size)

        // Resolving partial or unknown keys restores full valid order without duplicates
        val resolved = HomeDashboardModel.resolveOrder("faqih,unknown_key,prayers,faqih")
        assertEquals("faqih", resolved[0])
        assertEquals("prayers", resolved[1])
        assertEquals(HomeDashboardModel.defaultCardOrder.size, resolved.size)
        assertEquals(resolved.size, resolved.toSet().size)

        // Moving cards respects bounds
        val movedUp = HomeDashboardModel.moveCard(resolved, "faqih", -1)
        assertEquals("faqih", movedUp[0])
        val movedDown = HomeDashboardModel.moveCard(resolved, "faqih", 1)
        assertEquals("prayers", movedDown[0])
        assertEquals("faqih", movedDown[1])

        // Localized labels non-empty for all cards across AR/FR/EN
        HomeDashboardModel.defaultCardOrder.forEach { key ->
            assertTrue(HomeDashboardModel.labelForCard(key, "ar").isNotBlank())
            assertTrue(HomeDashboardModel.labelForCard(key, "fr").isNotBlank())
            assertTrue(HomeDashboardModel.labelForCard(key, "en").isNotBlank())
        }
    }

    @Test
    fun zakatCalculatorComputesGoldAndSilverNisabAndRoundTripsHistory() {
        // Below gold nisab (85 * 800 = 68,000), above silver nisab (595 * 10 = 5,950)
        val inputGold = ZakatInput(
            currency = "MAD",
            nisabBasis = NisabBasis.GOLD,
            cashAndSavings = 20_000.0,
            goldGrams = 0.0,
            goldPricePerGram = 800.0,
            silverGrams = 0.0,
            silverPricePerGram = 10.0,
            tradeGoodsValue = 0.0,
            immediateDebts = 2_000.0,
        )
        val goldRes = ZakatCalculator.calculate(inputGold)
        assertEquals(18_000.0, goldRes.netZakatableWealth, 0.001)
        assertEquals(68_000.0, goldRes.nisabThreshold, 0.001)
        assertFalse(goldRes.isAboveNisab)
        assertEquals(0.0, goldRes.zakatDue, 0.001)

        val silverRes = ZakatCalculator.calculate(inputGold.copy(nisabBasis = NisabBasis.SILVER))
        assertEquals(5_950.0, silverRes.nisabThreshold, 0.001)
        assertTrue(silverRes.isAboveNisab)
        assertEquals(450.0, silverRes.zakatDue, 0.001)

        // Multi-asset combined calculation
        val multiRes = ZakatCalculator.calculate(
            ZakatInput(
                currency = "EUR",
                nisabBasis = NisabBasis.GOLD,
                cashAndSavings = 5_000.0,
                goldGrams = 50.0,
                goldPricePerGram = 80.0,
                silverGrams = 100.0,
                silverPricePerGram = 1.0,
                tradeGoodsValue = 1_900.0,
                immediateDebts = 1_000.0,
            )
        )
        assertEquals(11_000.0, multiRes.grossAssets, 0.001)
        assertEquals(10_000.0, multiRes.netZakatableWealth, 0.001)
        assertEquals(6_800.0, multiRes.nisabThreshold, 0.001)
        assertTrue(multiRes.isAboveNisab)
        assertEquals(250.0, multiRes.zakatDue, 0.001)

        // History JSON round-trip & cap
        val entries = (1..15).map { idx ->
            ZakatHistoryEntry("2026-12-%02d".format(idx), "MAD", "gold", 10_000.0 + idx, 250.0, 6_800.0)
        }
        val decoded = ZakatCalculator.decodeHistory(ZakatCalculator.encodeHistory(entries))
        assertEquals(ZakatCalculator.MAX_HISTORY_ENTRIES, decoded.size)
        assertEquals("2026-12-01", decoded.first().dateIso)
        assertEquals(250.0, decoded.first().zakatDue, 0.001)
    }

    @Test
    fun enrichedCatalogsContainExtraCitiesAndAdhkarWithNoDuplicateIds() {
        assertTrue("Expected 50+ cities, found ${IslamicCatalogExtras.allCities.size}", IslamicCatalogExtras.allCities.size >= 50)
        assertEquals(IslamicCatalogExtras.allCities.size, IslamicCatalogExtras.allCities.map { it.id }.toSet().size)
        assertNotNull(IslamicCatalogExtras.allCities.find { it.id == "laayoune" })
        assertNotNull(IslamicCatalogExtras.allCities.find { it.id == "toronto" })

        assertTrue("Expected 18+ adhkar, found ${IslamicCatalogExtras.allAdhkar.size}", IslamicCatalogExtras.allAdhkar.size >= 18)
        assertEquals(IslamicCatalogExtras.allAdhkar.size, IslamicCatalogExtras.allAdhkar.map { it.id }.toSet().size)
        assertNotNull(IslamicCatalogExtras.allAdhkar.find { it.id == "m5" })
    }
}
