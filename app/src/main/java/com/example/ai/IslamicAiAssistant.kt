package com.example.ai

import android.util.Log
import com.example.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "IslamicAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiSourceCitation(
    val type: String, // "QURAN", "HADITH", "BOOK", "ARTICLE"
    val label: String,
    val detail: String,
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sources: List<AiSourceCitation> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
)

/**
 * Multilingual documentary Islamic research assistant using Firebase AI Logic.
 * Strictly prohibits inventing citations, fabricating fatwas, or altering Quranic text.
 */
class IslamicAiAssistant {

    private val systemInstruction: Content = content {
        text(
            """
            You are the documentary research assistant of Rafiq Islam (رفيق المسلم).
            Your role is strictly documentary and educational—NEVER replace qualified Islamic scholars (ulama / muftis).
            ABSOLUTE RULES:
            1. Always answer in the same language as the user's message (Arabic, French, or English), keeping original Arabic Quranic/Hadith quotations intact whenever citing them.
            2. Every religious claim MUST cite its exact verifiable source (e.g., Surah name & number:ayah, Tafsir author, Hadith collection & number + grading when well-known).
            3. NEVER invent a Quran verse, Hadith, narration, page number, or fatwa.
            4. When scholars differ (e.g., Maliki, Hanafi, Shafi'i, Hanbali, or Tafsir authors like Ibn Kathir, At-Tabari, Al-Qurtubi, As-Sa'di), present each view separately and neutrally without merging them.
            5. If sources are insufficient or a personal fatwa is requested, explicitly state that you cannot issue fatwas and advise consulting a qualified scholar or official council (e.g., Conseil Supérieur des Oulémas in Morocco).
            6. Keep responses clear, structured, respectful, and concise.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun askStream(
        question: String,
        history: List<AiChatMessage>,
        lang: AppLanguage,
        contextSnippet: String,
        onChunk: (String) -> Unit,
    ): String {
        val chatHistory = history.takeLast(8).map { msg ->
            content(if (msg.isUser) "user" else "model") { text(msg.text) }
        }
        val prompt = if (contextSnippet.isNotBlank()) {
            "UI language: ${lang.nativeName}\nRelevant verified local database excerpts:\n$contextSnippet\n\nUser question:\n$question"
        } else {
            "UI language: ${lang.nativeName}\n\nUser question:\n$question"
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
