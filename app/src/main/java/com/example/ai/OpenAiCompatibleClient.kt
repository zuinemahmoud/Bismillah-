package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

enum class AiProviderType(val key: String) {
    OPENAI_COMPATIBLE("openai"),
    FIREBASE_GEMINI("firebase");

    companion object {
        fun fromKey(key: String): AiProviderType = entries.find { it.key == key } ?: OPENAI_COMPATIBLE
    }
}

data class AiProviderProfile(
    val slot: String, // "PRIMARY" or "FALLBACK"
    val enabled: Boolean = false,
    val type: AiProviderType = AiProviderType.OPENAI_COMPATIBLE,
    val name: String = "",
    val baseUrl: String = "",
    val endpointPath: String = "/chat/completions",
    val modelId: String = "",
    val timeoutSeconds: Int = 30,
    val temperature: Float = 0.2f,
    val maxTokens: Int = 1024,
)

class AiProviderException(
    message: String,
    val isTransient: Boolean,
    val httpCode: Int? = null,
    cause: Throwable? = null,
) : IOException(message, cause)

/**
 * OpenAI-compatible Chat Completions client supporting ANY custom provider or self-hosted server.
 * Zero hardcoded vendors or endpoints. Validates URL schemes safely before sending credentials.
 * Never triggers failover on configuration errors (400/401/403/404 invalid key or model).
 */
class OpenAiCompatibleClient {

    fun validateEndpointUrl(baseUrl: String, endpointPath: String): Result<String> {
        val trimmedBase = baseUrl.trim().trimEnd('/')
        if (trimmedBase.isBlank()) {
            return Result.failure(AiProviderException("Base URL manquante.", isTransient = false))
        }
        val path = endpointPath.trim().let {
            if (it.isBlank()) "/chat/completions"
            else if (it.startsWith("/")) it else "/$it"
        }
        val fullUrl = "$trimmedBase$path"
        val uri = runCatching { URI(fullUrl) }.getOrNull()
            ?: return Result.failure(AiProviderException("URL invalide.", isTransient = false))
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase().orEmpty()
        if (host.isBlank()) {
            return Result.failure(AiProviderException("Nom d'hôte invalide dans la Base URL.", isTransient = false))
        }
        if (scheme == "http") {
            val isLocalHost = host == "localhost" || host == "127.0.0.1" || host.startsWith("192.168.") || host.startsWith("10.")
            if (!isLocalHost) {
                return Result.failure(
                    AiProviderException("HTTPS obligatoire pour les serveurs distants (HTTP autorisé uniquement en réseau local).", isTransient = false)
                )
            }
        } else if (scheme != "https") {
            return Result.failure(AiProviderException("Schéma URL non pris en charge (utilisez https://).", isTransient = false))
        }
        return Result.success(fullUrl)
    }

    suspend fun chat(
        profile: AiProviderProfile,
        apiKey: String,
        systemPrompt: String,
        history: List<AiChatMessage>,
        userPrompt: String,
        onChunk: ((String) -> Unit)? = null,
    ): String = withContext(Dispatchers.IO) {
        val url = validateEndpointUrl(profile.baseUrl, profile.endpointPath).getOrThrow()
        if (profile.modelId.isBlank()) {
            throw AiProviderException("Identifiant de modèle (Model ID) manquant.", isTransient = false)
        }
        if (apiKey.isBlank()) {
            throw AiProviderException("Clé API manquante pour « ${profile.name.ifBlank { profile.slot }} ».", isTransient = false)
        }

        val timeoutSec = profile.timeoutSeconds.coerceIn(5, 120).toLong()
        val client = OkHttpClient.Builder()
            .connectTimeout(timeoutSec.coerceAtMost(20), TimeUnit.SECONDS)
            .readTimeout(timeoutSec, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            history.takeLast(8).forEach { m ->
                put(JSONObject().put("role", if (m.isUser) "user" else "assistant").put("content", m.text))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }

        val bodyJson = JSONObject().apply {
            put("model", profile.modelId.trim())
            put("messages", messages)
            put("temperature", profile.temperature.toDouble().coerceIn(0.0, 2.0))
            put("max_tokens", profile.maxTokens.coerceIn(64, 8192))
            put("stream", false)
        }

        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${apiKey.trim()}")
            .header("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody(JSON_MEDIA))
            .build()

        try {
            client.newCall(req).execute().use { resp ->
                val rawBody = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val code = resp.code
                    val isTransient = isTransientHttpStatus(code)
                    val safeDetail = extractSafeErrorMessage(rawBody, code)
                    throw AiProviderException(safeDetail, isTransient = isTransient, httpCode = code)
                }
                val parsed = parseChatCompletionText(rawBody)
                    ?: throw AiProviderException("Réponse vide ou format JSON non compatible OpenAI.", isTransient = false)
                onChunk?.invoke(parsed)
                parsed
            }
        } catch (e: AiProviderException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw AiProviderException("Délai dépassé (${timeoutSec}s) pour ${profile.name.ifBlank { profile.slot }}.", isTransient = true, cause = e)
        } catch (e: UnknownHostException) {
            throw AiProviderException("Hôte introuvable ou hors ligne.", isTransient = true, cause = e)
        } catch (e: IOException) {
            throw AiProviderException("Erreur réseau : ${e.localizedMessage ?: "inconnue"}", isTransient = true, cause = e)
        }
    }

    suspend fun testConnection(profile: AiProviderProfile, apiKey: String): Result<String> =
        runCatching {
            val reply = chat(
                profile = profile.copy(maxTokens = 64, timeoutSeconds = profile.timeoutSeconds.coerceIn(8, 25)),
                apiKey = apiKey,
                systemPrompt = "You are a connectivity probe. Reply briefly with OK.",
                history = emptyList(),
                userPrompt = "Reply OK."
            )
            "Connexion réussie (${profile.modelId}) : ${reply.take(48)}"
        }

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun isTransientHttpStatus(code: Int): Boolean =
            code == 408 || code == 429 || code == 500 || code == 502 || code == 503 || code == 504

        internal fun parseChatCompletionText(rawJson: String): String? {
            return runCatching {
                val root = JSONObject(rawJson)
                val choices = root.optJSONArray("choices") ?: return null
                if (choices.length() == 0) return null
                val first = choices.getJSONObject(0)
                val msg = first.optJSONObject("message")
                val content = msg?.optString("content")?.takeIf { it.isNotBlank() }
                    ?: first.optString("text").takeIf { it.isNotBlank() }
                content?.trim()
            }.getOrNull()
        }

        private fun extractSafeErrorMessage(rawBody: String, httpCode: Int): String {
            val serverMsg = runCatching {
                JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
            }.getOrDefault("").take(140)
            return when (httpCode) {
                401 -> "Clé API invalide ou non autorisée (HTTP 401)."
                403 -> "Accès refusé par le fournisseur (HTTP 403)."
                404 -> "Endpoint ou modèle introuvable (HTTP 404)."
                429 -> "Quota atteint / trop de requêtes (HTTP 429)."
                else -> if (serverMsg.isNotBlank()) "HTTP $httpCode : $serverMsg" else "Erreur HTTP $httpCode."
            }
        }
    }
}
