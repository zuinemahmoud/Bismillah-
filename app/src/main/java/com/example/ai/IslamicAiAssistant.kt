package com.example.ai

import android.util.Log
import com.example.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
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

data class AiSourceCitation(
    val type: String, // "QURAN", "HADITH", "BOOK", "ARTICLE", "SHAMELA"
    val label: String,
    val detail: String,
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sources: List<AiSourceCitation> = emptyList(),
    val providerUsed: String? = null,
    val profileId: String? = null,
    val generatedDate: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

data class AiReplyResult(
    val text: String,
    val providerUsed: String,
    val didFailover: Boolean,
)

/**
 * Multi-provider documentary Islamic research assistant.
 * Supports:
 *  - Custom OpenAI-compatible API (ANY user Base URL, model ID, key stored in Android Keystore)
 *  - Dual independent profiles (PRIMARY & FALLBACK) with automatic failover ONLY on transient errors
 *  - Optional Firebase AI Logic (Gemini) — NO LONGER MANDATORY!
 * Strictly prohibits inventing citations, fabricating fatwas, or altering Quranic text.
 */
class IslamicAiAssistant(
    private val openAiClient: OpenAiCompatibleClient = OpenAiCompatibleClient(),
    private val geminiClient: GeminiNativeClient = GeminiNativeClient(),
) {
    private val systemPromptText: String = """
        You are the documentary research assistant of Bismillah (بسم الله).
        Your role is strictly documentary and educational—NEVER act as a mufti or replace qualified scholars (ulama).
        ABSOLUTE RULES:
        1. Answer in the user's language (Arabic, French, English, or Spanish), preserving original Arabic Quranic/Hadith quotations verbatim.
        2. Distinguish clearly between: (a) verbatim quotations, (b) summaries, (c) interpretations, and (d) legal opinions.
        3. Cite ONLY verifiable sources present in the local excerpts or standard canonical references you are certain of. NEVER invent a Hadith, verse, page number, or fatwa.
        4. When scholars differ, present each view separately and neutrally.
        5. If sources are insufficient or a personal fatwa is requested, explicitly decline issuing a fatwa and advise consulting a qualified scholar or recognized scholarly council in the user's tradition/country.
        6. Keep responses clear, structured, respectful, and concise.
    """.trimIndent()

    private val firebaseSystemInstruction: Content = content { text(systemPromptText) }

    private fun createFirebaseModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String = systemPromptText,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = if (systemInstructionText == systemPromptText) {
                firebaseSystemInstruction
            } else {
                content { text(systemInstructionText) }
            },
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val firebasePrimary by lazy {
        createFirebaseModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val firebaseFallback by lazy {
        createFirebaseModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    @Volatile
    private var lastCustomPromptKey: String = ""
    @Volatile
    private var cachedCustomPrimary: GenerativeModel? = null
    @Volatile
    private var cachedCustomFallback: GenerativeModel? = null

    @Synchronized
    private fun resolveFirebaseModels(activeSystemPrompt: String): Pair<GenerativeModel, GenerativeModel> {
        val clean = activeSystemPrompt.trim()
        if (clean.isBlank() || clean == systemPromptText) {
            return firebasePrimary to firebaseFallback
        }
        val cachedP = cachedCustomPrimary
        val cachedF = cachedCustomFallback
        if (clean == lastCustomPromptKey && cachedP != null && cachedF != null) {
            return cachedP to cachedF
        }
        val p = createFirebaseModel("gemini-4-hydrogen", ThinkingLevel.LOW, clean)
        val f = createFirebaseModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, clean)
        lastCustomPromptKey = clean
        cachedCustomPrimary = p
        cachedCustomFallback = f
        return p to f
    }

    suspend fun askWithConnections(
        question: String,
        history: List<AiChatMessage>,
        lang: AppLanguage,
        contextSnippet: String,
        primary: Pair<AiProviderProfile, String>?,
        backup: Pair<AiProviderProfile, String>?,
        autoFailover: Boolean,
        systemPromptOverride: String? = null,
        onChunk: (String) -> Unit,
    ): AiReplyResult {
        val active = primary ?: throw AiProviderException(
            com.example.i18n.pickLang(
                lang,
                "لم يتم إعداد أي اتصال بالذكاء الاصطناعي. افتح الإعدادات ← الذكاء الاصطناعي ← إضافة مزوّد.",
                "Aucune connexion IA configurée. Ouvrez Paramètres → Intelligence artificielle → Ajouter une API.",
                "No AI connection configured. Open Settings → AI → Add API connection.",
                "No hay conexión de IA configurada. Abre Ajustes → IA → Añadir API."
            ),
            isTransient = false
        )
        val fallbackProfile = backup?.first?.copy(enabled = autoFailover && backup.first.enabled)
            ?: AiProviderProfile(slot = ApiKeyStore.SLOT_FALLBACK, enabled = false)
        return askWithDualProviders(
            question = question,
            history = history,
            lang = lang,
            contextSnippet = contextSnippet,
            primaryProfile = active.first,
            primaryApiKey = active.second,
            fallbackProfile = fallbackProfile,
            fallbackApiKey = backup?.second.orEmpty(),
            systemPromptOverride = systemPromptOverride,
            onChunk = onChunk,
        )
    }

    suspend fun askWithDualProviders(
        question: String,
        history: List<AiChatMessage>,
        lang: AppLanguage,
        contextSnippet: String,
        primaryProfile: AiProviderProfile,
        primaryApiKey: String,
        fallbackProfile: AiProviderProfile,
        fallbackApiKey: String,
        systemPromptOverride: String? = null,
        onChunk: (String) -> Unit,
    ): AiReplyResult {
        val activeSysPrompt = systemPromptOverride?.takeIf { it.isNotBlank() } ?: systemPromptText
        val prompt = if (contextSnippet.isNotBlank()) {
            "UI language: ${lang.nativeName}\nRelevant verified local database excerpts:\n$contextSnippet\n\nUser question:\n$question"
        } else {
            "UI language: ${lang.nativeName}\n\nUser question:\n$question"
        }

        if (!primaryProfile.enabled && !fallbackProfile.enabled) {
            throw AiProviderException(
                com.example.i18n.pickLang(
                    lang,
                    "لا يوجد اتصال ذكاء اصطناعي نشط. فعّل مزوّداً من الإعدادات ← الذكاء الاصطناعي.",
                    "Aucune connexion IA active. Configurez une API dans Paramètres → Intelligence artificielle.",
                    "No active AI connection. Configure an API in Settings → AI.",
                    "No hay conexión de IA activa. Configura una API en Ajustes → IA."
                ),
                isTransient = false
            )
        }

        // If primary is disabled but fallback is enabled, use fallback directly
        if (!primaryProfile.enabled) {
            val text = executeProfile(fallbackProfile, fallbackApiKey, history, prompt, question, activeSysPrompt, lang, onChunk)
            return AiReplyResult(text, labelFor(fallbackProfile, lang), didFailover = false)
        }

        try {
            val text = executeProfile(primaryProfile, primaryApiKey, history, prompt, question, activeSysPrompt, lang, onChunk)
            return AiReplyResult(text, labelFor(primaryProfile, lang), didFailover = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            val transient = isTransientError(e)
            if (!transient || !fallbackProfile.enabled || fallbackProfile.slot == primaryProfile.slot) {
                throw e
            }
            Log.w(TAG, "Primary AI provider failed transiently (${e.message}); failing over to backup")
            val text = executeProfile(fallbackProfile, fallbackApiKey, history, prompt, question, activeSysPrompt, lang, onChunk)
            val backupSuffix = com.example.i18n.pickLang(lang, "احتياطي", "secours", "fallback", "respaldo")
            return AiReplyResult(text, "${labelFor(fallbackProfile, lang)} ($backupSuffix)", didFailover = true)
        }
    }

    private suspend fun executeProfile(
        profile: AiProviderProfile,
        apiKey: String,
        history: List<AiChatMessage>,
        userPrompt: String,
        rawUserQuestion: String,
        activeSystemPrompt: String,
        lang: AppLanguage,
        onChunk: (String) -> Unit,
    ): String {
        return when (profile.type) {
            AiProviderType.OPENAI_COMPATIBLE -> openAiClient.chat(
                profile = profile,
                apiKey = apiKey,
                systemPrompt = activeSystemPrompt,
                history = history,
                userPrompt = userPrompt,
                onChunk = onChunk,
                rawUserQuestion = rawUserQuestion,
            )
            AiProviderType.GEMINI_NATIVE -> geminiClient.chat(
                profile = profile,
                apiKey = apiKey,
                systemPrompt = activeSystemPrompt,
                history = history,
                userPrompt = userPrompt,
                onChunk = onChunk,
                rawUserQuestion = rawUserQuestion,
            )
            AiProviderType.FIREBASE_GEMINI -> askFirebaseStream(
                history = history,
                userPrompt = userPrompt,
                rawUserQuestion = rawUserQuestion,
                activeSystemPrompt = activeSystemPrompt,
                lang = lang,
                onChunk = onChunk,
            )
        }
    }

    private suspend fun askFirebaseStream(
        history: List<AiChatMessage>,
        userPrompt: String,
        rawUserQuestion: String,
        activeSystemPrompt: String,
        lang: AppLanguage,
        onChunk: (String) -> Unit,
    ): String {
        try {
            FirebaseApp.getInstance()
        } catch (e: IllegalStateException) {
            throw AiProviderException(
                com.example.i18n.pickLang(
                    lang,
                    "الخدمة السحابية غير مفعّلة في هذه النسخة. يمكنك استخدام التطبيق دون إنترنت أو إضافة مزوّد مخصص من الإعدادات.",
                    "Gemini (Firebase) n'est pas configuré dans cette build sans google-services.json. " +
                        "L'application fonctionne hors ligne et avec toute API OpenAI-compatible (Paramètres → IA).",
                    "Gemini (Firebase) is not configured in this build. The app works offline or with any OpenAI-compatible API (Settings → AI).",
                    "Gemini (Firebase) no está configurado en esta compilación. La app funciona sin conexión o con una API compatible (Ajustes → IA)."
                ),
                isTransient = false,
                cause = e,
            )
        }
        val (primaryModel, fallbackModel) = resolveFirebaseModels(activeSystemPrompt)
        val sanitized = AiRagQueryHelper.sanitizeChatHistory(history, currentUserQuestion = rawUserQuestion)
        val chatHistory = sanitized.map { msg ->
            content(if (msg.isUser) "user" else "model") { text(msg.text) }
        }
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { streamWith(primaryModel, chatHistory, userPrompt, onChunk) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Firebase AI timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over")
            withTimeout(FALLBACK_TIMEOUT_MS) { streamWith(fallbackModel, chatHistory, userPrompt, onChunk) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            if (!isTransientError(e)) throw e
            Log.w(TAG, "Primary Firebase AI hit transient error; failing over", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamWith(fallbackModel, chatHistory, userPrompt, onChunk) }
        }
    }

    private suspend fun streamWith(
        model: GenerativeModel,
        chatHistory: List<Content>,
        prompt: String,
        onChunk: (String) -> Unit,
    ): String {
        val chat = model.startChat(history = chatHistory)
        val buffer = StringBuilder()
        chat.sendMessageStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        return buffer.toString()
    }

    private fun labelFor(profile: AiProviderProfile, lang: AppLanguage = AppLanguage.FR): String =
        profile.name.ifBlank {
            if (profile.type == AiProviderType.FIREBASE_GEMINI) {
                com.example.i18n.pickLang(lang, "المزوّد السحابي الذكي", "Gemini (Firebase)", "Gemini (Firebase)", "Gemini (Firebase)")
            } else profile.modelId.ifBlank { profile.slot }
        }

    companion object {
        private val TRANSIENT_STATUS_REGEX = Regex("\\b(?:408|429|500|502|503|504)\\b")
        private val NON_TRANSIENT_STATUS_REGEX = Regex("\\b(?:400|401|403|404)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests",
            "deadline exceeded", "timeout", "timed out"
        )

        /**
         * Determines whether an error warrants automatic failover to the backup API.
         * Configuration errors (400/401/403/404, missing URL/key/model) NEVER trigger failover.
         */
        fun isTransientError(e: Exception): Boolean {
            if (e is AiProviderException) return e.isTransient
            if (e is TimeoutCancellationException || e is RequestTimeoutException || e is QuotaExceededException) return true
            if (e is ServerException) {
                val msg = e.message.orEmpty().lowercase()
                if ("app check" in msg || NON_TRANSIENT_STATUS_REGEX.containsMatchIn(msg)) return false
                return TRANSIENT_STATUS_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
            }
            val msg = e.message.orEmpty().lowercase()
            if (NON_TRANSIENT_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_PHRASES.any { it in msg }
        }
    }
}
