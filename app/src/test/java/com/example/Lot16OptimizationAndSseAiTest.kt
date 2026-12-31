package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatMessage
import com.example.ai.AiProviderProfile
import com.example.ai.AiProviderType
import com.example.ai.AiRagQueryHelper
import com.example.ai.GeminiNativeClient
import com.example.ai.OpenAiCompatibleClient
import com.example.data.remote.AppHttpClients
import com.example.service.AudioPlayerController
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetSocketAddress
import java.util.concurrent.Executors

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot16OptimizationAndSseAiTest {

    @Test
    fun openAiClientStreamsIncrementalSseChunksAndHandlesJsonFallback() = runBlocking {
        val sseServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        sseServer.executor = Executors.newCachedThreadPool()
        sseServer.createContext("/v1/chat/completions") { ex ->
            val req = ex.requestBody.bufferedReader(Charsets.UTF_8).readText()
            assertTrue("Expected stream=true when onChunk provided", req.contains("\"stream\":true"))
            ex.responseHeaders.add("Content-Type", "text/event-stream; charset=utf-8")
            ex.sendResponseHeaders(200, 0)
            ex.responseBody.bufferedWriter(Charsets.UTF_8).use { w ->
                w.write("data: {\"choices\":[{\"delta\":{\"content\":\"As-salâm \"}}]}\n\n")
                w.flush()
                Thread.sleep(60)
                w.write("data: {\"choices\":[{\"delta\":{\"content\":\"'alaykum \"}}]}\n\n")
                w.flush()
                Thread.sleep(60)
                w.write("data: {\"choices\":[{\"delta\":{\"content\":\"wa rahmatullah.\"}}]}\n\n")
                w.flush()
                w.write("data: [DONE]\n\n")
                w.flush()
            }
        }
        sseServer.start()

        val jsonFallbackServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        jsonFallbackServer.executor = Executors.newCachedThreadPool()
        jsonFallbackServer.createContext("/v1/chat/completions") { ex ->
            val bytes = """{"choices":[{"message":{"content":"Réponse JSON directe."}}]}""".toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        jsonFallbackServer.start()

        try {
            val client = OpenAiCompatibleClient()
            val seenChunks = mutableListOf<String>()
            val reply = client.chat(
                profile = AiProviderProfile(
                    slot = "sse",
                    name = "SSE",
                    baseUrl = "http://127.0.0.1:${sseServer.address.port}/v1",
                    modelId = "gpt-test",
                ),
                apiKey = "sk-test",
                systemPrompt = "sys",
                history = emptyList(),
                userPrompt = "Salam",
                onChunk = { partial -> seenChunks.add(partial) },
            )
            assertEquals("As-salâm 'alaykum wa rahmatullah.", reply)
            assertTrue("Expected >= 2 incremental SSE updates, got ${seenChunks.size}", seenChunks.size >= 2)
            assertEquals("As-salâm 'alaykum wa rahmatullah.", seenChunks.last())

            val fallbackChunks = mutableListOf<String>()
            val fallbackReply = client.chat(
                profile = AiProviderProfile(
                    slot = "fallback_json",
                    name = "JSON",
                    baseUrl = "http://127.0.0.1:${jsonFallbackServer.address.port}/v1",
                    modelId = "gpt-test",
                ),
                apiKey = "sk-test",
                systemPrompt = "sys",
                history = emptyList(),
                userPrompt = "Test",
                onChunk = { fallbackChunks.add(it) },
            )
            assertEquals("Réponse JSON directe.", fallbackReply)
            assertEquals(listOf("Réponse JSON directe."), fallbackChunks)
        } finally {
            sseServer.stop(0)
            jsonFallbackServer.stop(0)
        }
    }

    @Test
    fun geminiNativeClientStreamsSseAndIgnoresThoughtParts() = runBlocking {
        var requestedPath = ""
        val geminiServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        geminiServer.executor = Executors.newCachedThreadPool()
        geminiServer.createContext("/") { ex ->
            requestedPath = ex.requestURI.path + (ex.requestURI.rawQuery?.let { "?$it" } ?: "")
            ex.responseHeaders.add("Content-Type", "text/event-stream; charset=utf-8")
            ex.sendResponseHeaders(200, 0)
            ex.responseBody.bufferedWriter(Charsets.UTF_8).use { w ->
                w.write("data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"internal reasoning\",\"thought\":true},{\"text\":\"Sourate \"},{\"text\":\"Al-Fatiha\"}]}}]}\n\n")
                w.flush()
                Thread.sleep(60)
                w.write("data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\" est l'ouverture du Coran.\"}]}}]}\n\n")
                w.flush()
            }
        }
        geminiServer.start()

        try {
            val client = GeminiNativeClient()
            val chunks = mutableListOf<String>()
            val reply = client.chat(
                profile = AiProviderProfile(
                    slot = "gemini_sse",
                    type = AiProviderType.GEMINI_NATIVE,
                    name = "Gemini SSE",
                    baseUrl = "http://127.0.0.1:${geminiServer.address.port}/v1beta",
                    modelId = "gemini-2.5-flash",
                ),
                apiKey = "AIzaTestKey",
                systemPrompt = "sys",
                history = emptyList(),
                userPrompt = "Parle de Al-Fatiha",
                onChunk = { chunks.add(it) },
            )
            assertTrue(requestedPath.endsWith(":streamGenerateContent?alt=sse"))
            assertEquals("Sourate Al-Fatiha est l'ouverture du Coran.", reply)
            assertFalse(reply.contains("internal reasoning"))
            assertTrue(chunks.size >= 2)
        } finally {
            geminiServer.stop(0)
        }
    }

    @Test
    fun sanitizeChatHistoryMergesConsecutiveRolesDropsBlankAndCapsLength() {
        val raw = listOf(
            AiChatMessage("1", true, "   "),
            AiChatMessage("2", true, "Première question"),
            AiChatMessage("3", true, "Précision suivante"),
            AiChatMessage("4", false, "Réponse longue ".repeat(200)),
            AiChatMessage("5", true, "Même question"),
        )
        val sanitized = AiRagQueryHelper.sanitizeChatHistory(
            history = raw,
            currentUserQuestion = "Même question",
            maxTurns = 8,
            maxTurnChars = 100,
        )
        assertEquals(2, sanitized.size)
        assertTrue(sanitized[0].isUser)
        assertEquals("Première question\n\nPrécision suivante", sanitized[0].text)
        assertFalse(sanitized[1].isUser)
        assertTrue(sanitized[1].text.length <= 100)
        assertTrue(sanitized[1].text.endsWith("…"))
    }

    @Test
    fun ragHelperNormalizesArabicTashkeelAndRanksMultiKeywordMatchesFirst() {
        val query = "فَضْلُ الصَّبْرِ وَالدُّعَاءِ"
        val keywords = AiRagQueryHelper.extractKeywords(query)
        assertTrue(keywords.contains("فضل"))
        assertTrue(keywords.contains("الصبر"))

        val docs = listOf(
            "Doc A" to "حديث عن فضل العلم والتعلم.",
            "Doc B" to "فضل الصبر والدعاء عند الشدائد في السنة النبوية.",
            "Doc C" to "مقدمة عامة.",
        )
        val ranked = AiRagQueryHelper.rankAndTake(
            items = docs,
            keywords = keywords,
            limit = 2,
            titleSelector = { it.first },
            bodySelector = { it.second },
        )
        assertEquals(2, ranked.size)
        assertEquals("Doc B", ranked.first().first)
        assertEquals("Doc A", ranked[1].first)
    }

    @Test
    fun appHttpClientsSharesSingleConnectionPoolAndLazyAudioControllerWorksCleanly() {
        val c1 = AppHttpClients.newBuilder().build()
        val c2 = AppHttpClients.newBuilder().build()
        assertSame(AppHttpClients.sharedBase.connectionPool, c1.connectionPool)
        assertSame(c1.connectionPool, c2.connectionPool)
        assertSame(c1.dispatcher, c2.dispatcher)

        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val controller = AudioPlayerController(ctx)
        controller.setPlaybackSpeed(1.5f)
        assertEquals(1.5f, controller.state.value.playbackSpeed)
        assertFalse(controller.state.value.isPlaying)
        controller.release()
    }
}
