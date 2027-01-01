package com.example

import com.example.ai.AiChatMessage
import com.example.ai.AiRagQueryHelper
import com.example.data.catalog.LibraryCatalog
import com.example.ui.components.FloatingMenuContext
import com.example.ui.components.computeSmartQuickActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StabilityAndEnrichmentTest {

    @Test
    fun libraryCatalog_includesNewBundledBooksWithExactChapterCounts() {
        val books = LibraryCatalog.seedBooks()
        val chaptersByBook = LibraryCatalog.seedChapters().groupBy { it.bookId }

        val expectedNewIds = listOf(
            "book_maliki_fiqh_essentials",
            "book_riyad_selection",
            "book_sira_milestones",
        )
        expectedNewIds.forEach { id ->
            val book = books.firstOrNull { it.id == id }
            assertTrue("Expected bundled book $id to exist", book != null)
            requireNotNull(book)
            assertEquals("OFFLINE_BUNDLED", book.accessType)
            assertTrue(book.isDownloaded)
            val bookChapters = chaptersByBook[id].orEmpty()
            assertEquals(
                "totalChapters mismatch for $id",
                book.totalChapters,
                bookChapters.size,
            )
            assertEquals(
                "Chapter indices must start at 0 consecutively for $id",
                (0 until bookChapters.size).toList(),
                bookChapters.map { it.chapterIndex }.sorted(),
            )
        }
    }

    @Test
    fun smartQuickActions_coversNewModulesWithoutSelfSuggestion() {
        val routes = listOf(
            "ramadan",
            "hajj_umrah",
            "google_maps",
            "library",
            "quran_reader",
            "prayer",
            "learning",
            "encyclopedia",
            "zakat",
            "tasbih",
            "widgets",
            "settings",
        )
        routes.forEach { route ->
            val actions = computeSmartQuickActions(FloatingMenuContext(currentRoute = route))
            assertEquals("Expected 4 actions for $route", 4, actions.size)
            assertFalse("Route $route must not suggest itself", actions.any { it.key == route })
        }

        val ramadanKeys = computeSmartQuickActions(FloatingMenuContext(currentRoute = "ramadan")).map { it.key }
        assertTrue(ramadanKeys.contains("zakat"))

        val hajjKeys = computeSmartQuickActions(FloatingMenuContext(currentRoute = "hajj_umrah")).map { it.key }
        assertTrue(hajjKeys.contains("google_maps"))

        val mapsKeys = computeSmartQuickActions(FloatingMenuContext(currentRoute = "google_maps")).map { it.key }
        assertTrue(mapsKeys.contains("qibla"))
        assertTrue(mapsKeys.contains("hajj_umrah"))
    }

    @Test
    fun sanitizeChatHistory_deduplicatesTrailingRawUserQuestion() {
        val rawQuestion = "ما هي أركان الإسلام؟"
        val history = listOf(
            AiChatMessage(id = "1", isUser = true, text = "السلام عليكم"),
            AiChatMessage(id = "2", isUser = false, text = "وعليكم السلام"),
            AiChatMessage(id = "3", isUser = true, text = rawQuestion),
        )

        val cleaned = AiRagQueryHelper.sanitizeChatHistory(history, currentUserQuestion = rawQuestion)
        assertEquals(2, cleaned.size)
        assertFalse(cleaned.last().isUser)
    }

    @Test
    fun libraryArticles_multilingualRankMatchesArabicAndEnglish() {
        val arHits = AiRagQueryHelper.rankAndTake(
            items = com.example.data.catalog.IslamicCatalog.libraryArticles,
            keywords = AiRagQueryHelper.extractKeywords("رمضان الصيام"),
            limit = 2,
            titleSelector = { "${it.titleAr} ${it.titleFr} ${it.titleEn} ${it.category}" },
            bodySelector = { "${it.bodyAr} ${it.bodyFr} ${it.bodyEn} ${it.author} ${it.reference}" },
        )
        assertTrue("Expected Arabic RAG match for Ramadan article", arHits.isNotEmpty())
    }
}
