package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatMessage
import com.example.ai.AiProviderException
import com.example.ai.AiProviderProfile
import com.example.ai.AiProviderType
import com.example.ai.IslamicAiAssistant
import com.example.ai.OpenAiCompatibleClient
import com.example.data.preferences.UserPreferencesRepository
import com.example.i18n.AppLanguage
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetSocketAddress
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiUniversalClientTest {

    private fun startServer(handler: (path: String, headers: Map<String, List<String>>, body: String) -> Pair<Int, String>): HttpServer {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = Executors.newCachedThreadPool()
        server.createContext("/") { ex ->
            val reqBody = ex.requestBody.bufferedReader(Charsets.UTF_8).readText()
            val (code, respBody) = handler(ex.requestURI.path, ex.requestHeaders, reqBody)
            val bytes = respBody.toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(code, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        server.start()
        return server
    }

    @Test
    fun discoverModelsParsesOpenAiAndOllamaAndHandles404Gracefully() = runBlocking {
        val openAiServer = startServer { path, _, _ ->
            when (path) {
                "/models" -> 404 to """{"error":{"message":"not found"}}"""
                "/v1/models" -> 200 to """{"data":[{"id":"gpt-4o-mini","owned_by":"openai"},{"id":"mistral-large","owned_by":"mistral"}]}"""
                else -> 404 to "{}"
            }
        }
        val ollamaServer = startServer { path, _, _ ->
            when (path) {
                "/api/tags" -> 200 to """{"models":[{"name":"qwen2.5:7b"},{"model":"llama3.2:latest"}]}"""
                else -> 404 to "{}"
            }
        }
        val noDiscoveryServer = startServer { _, _, _ -> 404 to "{}" }

        try {
            val client = OpenAiCompatibleClient()

            val res1 = client.discoverModels("http://127.0.0.1:${openAiServer.address.port}", apiKey = "sk-test")
            assertTrue(res1.isSuccess)
            val d1 = res1.getOrThrow()
            assertTrue(d1.discoverySupported)
            assertEquals(listOf("gpt-4o-mini", "mistral-large"), d1.models.map { it.id })

            val res2 = client.discoverModels("http://127.0.0.1:${ollamaServer.address.port}", apiKey = "")
            assertTrue(res2.isSuccess)
            val d2 = res2.getOrThrow()
            assertTrue(d2.discoverySupported)
            assertEquals(listOf("qwen2.5:7b", "llama3.2:latest"), d2.models.map { it.id })

            val res3 = client.discoverModels("http://127.0.0.1:${noDiscoveryServer.address.port}", apiKey = "")
            assertTrue(res3.isSuccess)
            assertFalse(res3.getOrThrow().discoverySupported)
            assertTrue(res3.getOrThrow().models.isEmpty())
        } finally {
            openAiServer.stop(0)
            ollamaServer.stop(0)
            noDiscoveryServer.stop(0)
        }
    }

    @Test
    fun remoteHttpUrlAndInsecureRedirectAreRejectedFailClosed() = runBlocking {
        val client = OpenAiCompatibleClient()
        assertTrue(client.validateBaseUrl("https://api.openai.com/v1/").isSuccess)
        assertTrue(client.validateBaseUrl("http://127.0.0.1:11434").isSuccess)
        assertTrue(client.validateBaseUrl("http://localhost:8000/v1").isSuccess)
        assertTrue(client.validateBaseUrl("http://192.168.1.25:1234/v1").isSuccess)
        assertTrue(client.validateBaseUrl("http://public-api.example.com/v1").isFailure)
        assertTrue(client.validateBaseUrl("file:///etc/passwd").isFailure)

        val redirectServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        redirectServer.createContext("/v1/chat/completions") { ex ->
            ex.responseHeaders.add("Location", "http://public-attacker.example.com/steal")
            ex.sendResponseHeaders(302, -1)
            ex.close()
        }
        redirectServer.start()
        try {
            val profile = AiProviderProfile(
                slot = "test_redirect",
                name = "RedirectTest",
                baseUrl = "http://127.0.0.1:${redirectServer.address.port}/v1",
                endpointPath = "/chat/completions",
                modelId = "test-model",
                timeoutSeconds = 10,
            )
            try {
                client.chat(
                    profile = profile,
                    apiKey = "secret-should-not-leak",
                    systemPrompt = "system",
                    history = emptyList(),
                    userPrompt = "hello"
                )
                fail("Expected HTTP redirect to remote non-TLS host to fail")
            } catch (e: Exception) {
                assertFalse("Error message must never leak API key", e.message.orEmpty().contains("secret-should-not-leak"))
            }
        } finally {
            redirectServer.stop(0)
        }
    }

    @Test
    fun assistantFailsOverOnTransient429AndNeverFailsOverOnAuth401() = runBlocking {
        val transientServer = startServer { _, _, _ ->
            429 to """{"error":{"message":"Too many requests"}}"""
        }
        val authFailServer = startServer { _, _, _ ->
            401 to """{"error":{"message":"Unauthorized key"}}"""
        }
        val backupHits = AtomicInteger(0)
        val backupServer = startServer { _, _, _ ->
            backupHits.incrementAndGet()
            200 to """{"choices":[{"message":{"content":"Réponse documentée depuis le secours."}}]}"""
        }

        try {
            val assistant = IslamicAiAssistant(OpenAiCompatibleClient())
            val backupProfile = AiProviderProfile(
                slot = "backup",
                enabled = true,
                type = AiProviderType.OPENAI_COMPATIBLE,
                name = "Backup Local",
                baseUrl = "http://127.0.0.1:${backupServer.address.port}/v1",
                modelId = "backup-model",
                timeoutSeconds = 10,
            )

            // 1. Transient 429 MUST trigger automatic failover to backup
            val primaryTransient = AiProviderProfile(
                slot = "primary_429",
                enabled = true,
                type = AiProviderType.OPENAI_COMPATIBLE,
                name = "Primary 429",
                baseUrl = "http://127.0.0.1:${transientServer.address.port}/v1",
                modelId = "primary-model",
                timeoutSeconds = 10,
            )
            val result = assistant.askWithConnections(
                question = "Qu'est-ce que la patience en islam ?",
                history = emptyList(),
                lang = AppLanguage.FR,
                contextSnippet = "Coran 2:153",
                primary = primaryTransient to "sk-primary-123",
                backup = backupProfile to "sk-backup-456",
                autoFailover = true,
                onChunk = {},
            )
            assertTrue(result.didFailover)
            assertTrue(result.providerUsed.contains("secours"))
            assertEquals("Réponse documentée depuis le secours.", result.text)
            assertEquals(1, backupHits.get())

            // 2. Auth error 401 MUST NOT trigger failover to backup
            val primaryAuthFail = primaryTransient.copy(
                slot = "primary_401",
                baseUrl = "http://127.0.0.1:${authFailServer.address.port}/v1",
            )
            try {
                assistant.askWithConnections(
                    question = "Test 401",
                    history = emptyList(),
                    lang = AppLanguage.FR,
                    contextSnippet = "",
                    primary = primaryAuthFail to "bad-key-xyz",
                    backup = backupProfile to "sk-backup-456",
                    autoFailover = true,
                    onChunk = {},
                )
                fail("Expected 401 auth failure without failover")
            } catch (e: AiProviderException) {
                assertFalse(e.isTransient)
                assertEquals(401, e.httpCode)
                assertFalse(e.message.orEmpty().contains("bad-key-xyz"))
            }
            assertEquals("Backup server must NOT be called after 401 auth failure", 1, backupHits.get())
        } finally {
            transientServer.stop(0)
            authFailServer.stop(0)
            backupServer.stop(0)
        }
    }

    @Test
    fun cancellingCoroutineCancelsPendingOkHttpCallImmediately() = runBlocking {
        val slowServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        slowServer.executor = Executors.newCachedThreadPool()
        slowServer.createContext("/v1/chat/completions") { ex ->
            Thread.sleep(4000)
            val bytes = """{"choices":[{"message":{"content":"late"}}]}""".toByteArray()
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        slowServer.start()
        try {
            val client = OpenAiCompatibleClient()
            val profile = AiProviderProfile(
                slot = "slow",
                name = "Slow",
                baseUrl = "http://127.0.0.1:${slowServer.address.port}/v1",
                modelId = "slow-model",
                timeoutSeconds = 20,
            )
            val start = System.currentTimeMillis()
            val job = launch {
                client.chat(profile, "key", "sys", listOf(AiChatMessage("1", true, "hi")), "question")
            }
            delay(120)
            job.cancelAndJoin()
            val elapsed = System.currentTimeMillis() - start
            assertTrue("Expected prompt coroutine cancellation, took ${elapsed}ms", elapsed < 2000)
        } finally {
            slowServer.stop(0)
        }
    }

    @Test
    fun userPreferencesSavesMultipleConnectionsWithoutApiKeys() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserPreferencesRepository(ctx)
        val c1 = AiProviderProfile(
            slot = "conn_alpha",
            name = "Alpha Provider",
            baseUrl = "https://alpha.example.com/v1",
            modelId = "alpha-chat",
        )
        val c2 = AiProviderProfile(
            slot = "conn_beta",
            name = "Local Ollama",
            baseUrl = "http://127.0.0.1:11434/v1",
            modelId = "qwen2.5:7b",
        )
        repo.saveAiConnections(
            connections = listOf(c1, c2),
            activeId = "conn_alpha",
            backupId = "conn_beta",
            autoFailover = true,
        )
        val settings = repo.settingsFlow.first()
        val resolved = UserPreferencesRepository.resolveAiConnections(settings)
        assertEquals(2, resolved.size)
        assertEquals("conn_alpha", settings.activeAiConnectionId)
        assertEquals("conn_beta", settings.backupAiConnectionId)
        assertFalse(settings.aiConnectionsJson.contains("apiKey", ignoreCase = true))
    }
}
