package com.example.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class AiProviderType(val key: String) {
    OPENAI_COMPATIBLE("openai"),
    GEMINI_NATIVE("gemini_native"),
    FIREBASE_GEMINI("firebase");

    companion object {
        fun fromKey(key: String): AiProviderType = entries.find { it.key == key } ?: OPENAI_COMPATIBLE
    }
}

data class AiProviderProfile(
    val slot: String, // Unique connection ID (or legacy "PRIMARY" / "FALLBACK")
    val enabled: Boolean = true,
    val type: AiProviderType = AiProviderType.OPENAI_COMPATIBLE,
    val name: String = "",
    val baseUrl: String = "",
    val endpointPath: String = "/chat/completions",
    val modelId: String = "",
    val timeoutSeconds: Int = 30,
    val temperature: Float = 0.2f,
    val maxTokens: Int = 1024,
)

data class DiscoveredModel(
    val id: String,
    val ownedBy: String = "",
    val displayName: String = id,
)

data class ModelDiscoveryResult(
    val models: List<DiscoveredModel>,
    val discoveryEndpointUsed: String,
    val discoverySupported: Boolean,
    val note: String,
)

class AiProviderException(
    message: String,
    val isTransient: Boolean,
    val httpCode: Int? = null,
    cause: Throwable? = null,
) : IOException(message, cause)

/**
 * Universal OpenAI-compatible AI client supporting ANY user-configured API endpoint.
 * Zero hardcoded vendor catalogs or fabricated model lists:
 *  - Dynamically discovers available models from the endpoint (/models, /v1/models, /api/tags)
 *  - Enforces HTTPS for remote servers (HTTP allowed only for localhost / 127.0.0.1 / private LAN)
 *  - Never logs or leaks API keys
 *  - Strictly distinguishes config/auth errors (400/401/403/404) from transient errors (408/429/5xx/timeout)
 */
class OpenAiCompatibleClient {

    private val baseClient: OkHttpClient = com.example.data.remote.AppHttpClients.newBuilder()
        .followSslRedirects(false)
        .addNetworkInterceptor { chain ->
            val req = chain.request()
            val url = req.url
            if (url.scheme.equals("http", ignoreCase = true) && !isLocalHost(url.host)) {
                throw AiProviderException(
                    "Redirection HTTP non sécurisée refusée (${url.host}).",
                    isTransient = false
                )
            }
            chain.proceed(req)
        }
        .build()

    private fun clientWithTimeout(connectSec: Long, readSec: Long, writeSec: Long): OkHttpClient =
        baseClient.newBuilder()
            .connectTimeout(connectSec, TimeUnit.SECONDS)
            .readTimeout(readSec, TimeUnit.SECONDS)
            .writeTimeout(writeSec, TimeUnit.SECONDS)
            .build()

    private fun readCappedString(inp: java.io.InputStream): String {
        val out = ByteArrayOutputStream()
        inp.use { stream ->
            val buf = ByteArray(16 * 1024)
            var total = 0L
            var read: Int
            while (stream.read(buf).also { read = it } != -1) {
                total += read
                if (total > MAX_AI_RESPONSE_BYTES) {
                    throw AiProviderException(
                        "Réponse IA trop volumineuse (> 4 Mo).",
                        isTransient = false
                    )
                }
                out.write(buf, 0, read)
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }

    private suspend fun executeCancellable(client: OkHttpClient, request: Request): Pair<Int, String> =
        suspendCancellableCoroutine { cont ->
            val call = client.newCall(request)
            cont.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (cont.isActive) cont.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { resp ->
                        try {
                            val code = resp.code
                            val text = resp.body?.let { readCappedString(it.byteStream()) }.orEmpty()
                            if (cont.isActive) cont.resume(code to text)
                        } catch (e: Exception) {
                            if (cont.isActive) cont.resumeWithException(e)
                        }
                    }
                }
            })
        }

    private suspend fun executeChatCancellable(
        client: OkHttpClient,
        request: Request,
        expectStream: Boolean,
        onChunk: ((String) -> Unit)?,
    ): String = suspendCancellableCoroutine { cont ->
        val call = client.newCall(request)
        cont.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isActive) cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    try {
                        val code = resp.code
                        val body = resp.body
                        if (code !in 200..299) {
                            val errBody = body?.let { readCappedString(it.byteStream()) }.orEmpty()
                            throw AiProviderException(
                                extractSafeErrorMessage(errBody, code),
                                isTransient = isTransientHttpStatus(code),
                                httpCode = code
                            )
                        }
                        if (body == null) {
                            throw AiProviderException("Réponse IA vide.", isTransient = false)
                        }

                        val contentType = resp.header("Content-Type").orEmpty()
                        val isEventStream = contentType.contains("event-stream", ignoreCase = true)

                        if (!expectStream && !isEventStream) {
                            val raw = readCappedString(body.byteStream())
                            val parsed = parseChatCompletionText(raw)
                                ?: throw AiProviderException("Réponse vide ou format JSON non compatible OpenAI.", isTransient = false)
                            onChunk?.invoke(parsed)
                            if (cont.isActive) cont.resume(parsed)
                            return
                        }

                        val acc = StringBuilder()
                        val fallbackJsonBuf = StringBuilder()
                        var seenSse = isEventStream
                        var totalBytes = 0L
                        var lastEmitAt = 0L
                        var lastEmittedLen = 0

                        body.byteStream().bufferedReader(Charsets.UTF_8).use { reader ->
                            while (cont.isActive) {
                                val line = reader.readLine() ?: break
                                totalBytes += line.length.toLong() + 1L
                                if (totalBytes > MAX_AI_RESPONSE_BYTES) {
                                    throw AiProviderException("Réponse IA trop volumineuse (> 4 Mo).", isTransient = false)
                                }
                                val trimmed = line.trim()
                                if (trimmed.isEmpty()) continue
                                if (!seenSse && (trimmed.startsWith("data:") || trimmed.startsWith("event:"))) {
                                    seenSse = true
                                }
                                if (seenSse) {
                                    if (!trimmed.startsWith("data:")) continue
                                    val payload = trimmed.removePrefix("data:").trim()
                                    if (payload == "[DONE]") break
                                    val delta = parseStreamDelta(payload)
                                    if (!delta.isNullOrEmpty()) {
                                        acc.append(delta)
                                        val now = System.currentTimeMillis()
                                        if (lastEmittedLen == 0 || now - lastEmitAt >= STREAM_EMIT_INTERVAL_MS) {
                                            onChunk?.invoke(acc.toString())
                                            lastEmitAt = now
                                            lastEmittedLen = acc.length
                                        }
                                    }
                                } else {
                                    fallbackJsonBuf.append(line).append('\n')
                                }
                            }
                        }

                        val finalText = if (seenSse) {
                            val built = acc.toString().trim()
                            if (built.isNotEmpty() && acc.length != lastEmittedLen) {
                                onChunk?.invoke(built)
                            }
                            built.takeIf { it.isNotEmpty() }
                        } else {
                            val parsed = parseChatCompletionText(fallbackJsonBuf.toString())
                            if (!parsed.isNullOrBlank()) {
                                onChunk?.invoke(parsed)
                            }
                            parsed
                        } ?: throw AiProviderException("Réponse vide ou format JSON non compatible OpenAI.", isTransient = false)

                        if (cont.isActive) cont.resume(finalText)
                    } catch (e: Exception) {
                        if (cont.isActive) cont.resumeWithException(e)
                    }
                }
            }
        })
    }

    fun validateBaseUrl(baseUrl: String): Result<String> {
        val trimmedBase = baseUrl.trim().trimEnd('/')
        if (trimmedBase.isBlank()) {
            return Result.failure(AiProviderException("Base URL manquante.", isTransient = false))
        }
        val uri = runCatching { URI(trimmedBase) }.getOrNull()
            ?: return Result.failure(AiProviderException("URL invalide.", isTransient = false))
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase().orEmpty()
        if (host.isBlank()) {
            return Result.failure(AiProviderException("Nom d'hôte invalide dans la Base URL.", isTransient = false))
        }
        if (scheme == "http") {
            if (!isLocalHost(host)) {
                return Result.failure(
                    AiProviderException(
                        "HTTPS obligatoire pour les serveurs distants (HTTP autorisé uniquement en réseau local).",
                        isTransient = false
                    )
                )
            }
        } else if (scheme != "https") {
            return Result.failure(
                AiProviderException("Schéma URL non pris en charge (utilisez https://).", isTransient = false)
            )
        }
        return Result.success(trimmedBase)
    }

    fun validateEndpointUrl(baseUrl: String, endpointPath: String): Result<String> {
        val validatedBase = validateBaseUrl(baseUrl).getOrElse { return Result.failure(it) }
        val normalizedPath = endpointPath.trim().let {
            if (it.isBlank()) "/chat/completions"
            else if (it.startsWith("/")) it else "/$it"
        }
        // Avoid doubling endpoint path if user pasted a full chat/completions URL into Base URL
        val baseStripped = stripKnownChatSuffix(validatedBase)
        val fullUrl = if (validatedBase.endsWith(normalizedPath, ignoreCase = true)) {
            validatedBase
        } else {
            "$baseStripped$normalizedPath"
        }
        return Result.success(fullUrl)
    }

    suspend fun discoverModels(
        baseUrl: String,
        apiKey: String,
        timeoutSeconds: Int = 20,
    ): Result<ModelDiscoveryResult> = withContext(Dispatchers.IO) {
        val validatedBase = validateBaseUrl(baseUrl).getOrElse { return@withContext Result.failure(it) }
        val uri = URI(validatedBase)
        val local = isLocalHost(uri.host?.lowercase().orEmpty())
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isBlank() && !local) {
            return@withContext Result.failure(
                AiProviderException("Clé API requise pour interroger ce serveur distant.", isTransient = false)
            )
        }

        val candidates = buildModelDiscoveryUrls(validatedBase)
        val timeoutSec = timeoutSeconds.coerceIn(5, 60).toLong()
        val client = clientWithTimeout(
            connectSec = timeoutSec.coerceAtMost(15),
            readSec = timeoutSec,
            writeSec = 15L
        )

        var lastNotFoundUrl = candidates.first()

        for (candidateUrl in candidates) {
            currentCoroutineContext().ensureActive()
            val reqBuilder = Request.Builder()
                .url(candidateUrl)
                .header("Accept", "application/json")
                .get()
            if (trimmedKey.isNotBlank()) {
                reqBuilder.header("Authorization", "Bearer $trimmedKey")
            }

            try {
                val (code, rawBody) = executeCancellable(client, reqBuilder.build())
                if (code in 200..299) {
                    val models = parseDiscoveredModels(rawBody)
                    return@withContext if (models.isNotEmpty()) {
                        Result.success(
                            ModelDiscoveryResult(
                                models = models,
                                discoveryEndpointUsed = candidateUrl,
                                discoverySupported = true,
                                note = "${models.size} modèle(s) détecté(s) depuis $candidateUrl"
                            )
                        )
                    } else {
                        Result.success(
                            ModelDiscoveryResult(
                                models = emptyList(),
                                discoveryEndpointUsed = candidateUrl,
                                discoverySupported = false,
                                note = "Aucun modèle renvoyé par le serveur ; saisissez l'identifiant du modèle manuellement."
                            )
                        )
                    }
                }

                if (code == 404 || code == 405 || code == 501) {
                    lastNotFoundUrl = candidateUrl
                } else {
                    val transient = isTransientHttpStatus(code)
                    val detail = extractSafeErrorMessage(rawBody, code)
                    return@withContext Result.failure(
                        AiProviderException(detail, isTransient = transient, httpCode = code)
                    )
                }
            } catch (e: AiProviderException) {
                return@withContext Result.failure(e)
            } catch (e: SocketTimeoutException) {
                return@withContext Result.failure(
                    AiProviderException("Délai dépassé (${timeoutSec}s) lors de la détection des modèles.", isTransient = true, cause = e)
                )
            } catch (e: UnknownHostException) {
                return@withContext Result.failure(
                    AiProviderException("Serveur introuvable ou hors ligne.", isTransient = true, cause = e)
                )
            } catch (e: IOException) {
                return@withContext Result.failure(
                    AiProviderException("Erreur réseau : ${e.localizedMessage ?: "inconnue"}", isTransient = true, cause = e)
                )
            }
        }

        Result.success(
            ModelDiscoveryResult(
                models = emptyList(),
                discoveryEndpointUsed = lastNotFoundUrl,
                discoverySupported = false,
                note = "Cet endpoint ne supporte pas la détection automatique (/models). Saisissez l'identifiant du modèle manuellement."
            )
        )
    }

    suspend fun chat(
        profile: AiProviderProfile,
        apiKey: String,
        systemPrompt: String,
        history: List<AiChatMessage>,
        userPrompt: String,
        onChunk: ((String) -> Unit)? = null,
        rawUserQuestion: String? = null,
    ): String = withContext(Dispatchers.IO) {
        val url = validateEndpointUrl(profile.baseUrl, profile.endpointPath).getOrThrow()
        if (profile.modelId.isBlank()) {
            throw AiProviderException("Identifiant de modèle (Model ID) manquant.", isTransient = false)
        }
        val uri = URI(url)
        val local = isLocalHost(uri.host?.lowercase().orEmpty())
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isBlank() && !local) {
            throw AiProviderException("Clé API manquante pour « ${profile.name.ifBlank { profile.slot }} ».", isTransient = false)
        }

        val timeoutSec = profile.timeoutSeconds.coerceIn(5, 120).toLong()
        val client = clientWithTimeout(
            connectSec = timeoutSec.coerceAtMost(20),
            readSec = timeoutSec,
            writeSec = 20L
        )

        val cleanHistory = AiRagQueryHelper.sanitizeChatHistory(history, currentUserQuestion = rawUserQuestion ?: userPrompt)
        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            cleanHistory.forEach { m ->
                put(JSONObject().put("role", if (m.isUser) "user" else "assistant").put("content", m.text))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }

        val wantStream = onChunk != null
        val bodyJson = JSONObject().apply {
            put("model", profile.modelId.trim())
            put("messages", messages)
            put("temperature", profile.temperature.toDouble().coerceIn(0.0, 2.0))
            put("max_tokens", profile.maxTokens.coerceIn(64, 8192))
            put("stream", wantStream)
        }

        val reqBuilder = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("Accept", if (wantStream) "text/event-stream, application/json" else "application/json")
            .post(bodyJson.toString().toRequestBody(JSON_MEDIA))
        if (trimmedKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer $trimmedKey")
        }

        try {
            executeChatCancellable(client, reqBuilder.build(), wantStream, onChunk)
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
        try {
            val reply = chat(
                profile = profile.copy(maxTokens = 64, timeoutSeconds = profile.timeoutSeconds.coerceIn(8, 25)),
                apiKey = apiKey,
                systemPrompt = "You are a connectivity probe. Reply briefly with OK.",
                history = emptyList(),
                userPrompt = "Reply OK."
            )
            Result.success("Connexion réussie (${profile.modelId}) : ${reply.take(48)}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    companion object {
        private const val MAX_AI_RESPONSE_BYTES = 4L * 1024L * 1024L
        private const val STREAM_EMIT_INTERVAL_MS = 45L
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        private val CHAT_SUFFIXES = listOf("/chat/completions", "/completions", "/responses", "/messages", "/api/chat")

        fun isLocalHost(host: String): Boolean {
            val h = host.lowercase()
            return h == "localhost" || h == "127.0.0.1" || h == "::1" || h.startsWith("192.168.") || h.startsWith("10.")
        }

        fun isTransientHttpStatus(code: Int): Boolean =
            code == 408 || code == 429 || code == 500 || code == 502 || code == 503 || code == 504

        internal fun stripKnownChatSuffix(baseUrl: String): String {
            var current = baseUrl.trim().trimEnd('/')
            for (suffix in CHAT_SUFFIXES) {
                if (current.endsWith(suffix, ignoreCase = true)) {
                    current = current.dropLast(suffix.length).trimEnd('/')
                    break
                }
            }
            return current
        }

        internal fun buildModelDiscoveryUrls(baseUrl: String): List<String> {
            val root = stripKnownChatSuffix(baseUrl)
            val uri = URI(root)
            val origin = buildString {
                append(uri.scheme)
                append("://")
                append(uri.host)
                if (uri.port != -1) append(":${uri.port}")
            }
            val list = linkedSetOf<String>()
            if (root.endsWith("/models", ignoreCase = true) || root.endsWith("/api/tags", ignoreCase = true)) {
                list.add(root)
            } else {
                list.add("$root/models")
                if (!root.endsWith("/v1", ignoreCase = true) && !root.contains("/v1beta/openai", ignoreCase = true)) {
                    list.add("$root/v1/models")
                }
                if (origin.isNotBlank()) {
                    list.add("$origin/api/tags")
                }
            }
            return list.toList()
        }

        internal fun parseDiscoveredModels(rawJson: String): List<DiscoveredModel> {
            return runCatching {
                val root = JSONObject(rawJson)
                val out = linkedMapOf<String, DiscoveredModel>()

                // Standard OpenAI-compatible: { "data": [ { "id": "...", "owned_by": "..." } ] }
                root.optJSONArray("data")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        if (id.isNotBlank()) {
                            val ownedBy = obj.optString("owned_by", "").trim()
                            val display = obj.optString("display_name").ifBlank { obj.optString("name", id) }.trim()
                            out.putIfAbsent(id, DiscoveredModel(id = id, ownedBy = ownedBy, displayName = display.ifBlank { id }))
                        }
                    }
                }

                // Alternative list formats (e.g., Ollama /api/tags {"models":[{"name":...}]} or Gemini OpenAI / OpenRouter)
                root.optJSONArray("models")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").ifBlank {
                            obj.optString("model").ifBlank { obj.optString("name") }
                        }.trim().removePrefix("models/")
                        if (id.isNotBlank()) {
                            val display = obj.optString("displayName").ifBlank { obj.optString("name", id) }.trim()
                            val ownedBy = obj.optString("owned_by", "").trim()
                            out.putIfAbsent(id, DiscoveredModel(id = id, ownedBy = ownedBy, displayName = display.ifBlank { id }))
                        }
                    }
                }

                out.values.toList()
            }.getOrDefault(emptyList())
        }

        internal fun parseStreamDelta(rawJson: String): String? = runCatching {
            val root = JSONObject(rawJson)
            val choices = root.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                val first = choices.getJSONObject(0)
                val delta = first.optJSONObject("delta")
                if (delta != null) {
                    val content = delta.opt("content")
                    if (content is String && content.isNotEmpty()) return@runCatching content
                    if (content is JSONArray) {
                        val sb = StringBuilder()
                        for (i in 0 until content.length()) {
                            val txt = content.optJSONObject(i)?.optString("text").orEmpty()
                            if (txt.isNotEmpty()) sb.append(txt)
                        }
                        if (sb.isNotEmpty()) return@runCatching sb.toString()
                    }
                }
                val msg = first.optJSONObject("message")?.optString("content")
                if (!msg.isNullOrEmpty()) return@runCatching msg
                val text = first.optString("text")
                if (text.isNotEmpty()) return@runCatching text
            }
            // OpenAI Responses API or Ollama /api/chat chunk fallback
            root.optString("delta").takeIf { it.isNotEmpty() }
                ?: root.optJSONObject("message")?.optString("content")?.takeIf { it.isNotEmpty() }
        }.getOrNull()

        internal fun parseChatCompletionText(rawJson: String): String? {
            return runCatching {
                val root = JSONObject(rawJson)
                val choices = root.optJSONArray("choices")
                if (choices != null && choices.length() > 0) {
                    val first = choices.getJSONObject(0)
                    val msg = first.optJSONObject("message")
                    if (msg != null) {
                        val rawContent = msg.opt("content")
                        when (rawContent) {
                            is String -> if (rawContent.isNotBlank()) return@runCatching rawContent.trim()
                            is JSONArray -> {
                                val sb = StringBuilder()
                                for (i in 0 until rawContent.length()) {
                                    val part = rawContent.optJSONObject(i)
                                    val txt = part?.optString("text").orEmpty()
                                    if (txt.isNotBlank()) sb.append(txt)
                                }
                                if (sb.isNotBlank()) return@runCatching sb.toString().trim()
                            }
                        }
                    }
                    val text = first.optString("text").takeIf { it.isNotBlank() }
                    if (text != null) return@runCatching text.trim()
                }
                // Ollama native / Responses fallback
                root.optString("output_text").takeIf { it.isNotBlank() }?.trim()
                    ?: root.optJSONObject("message")?.optString("content")?.takeIf { it.isNotBlank() }?.trim()
            }.getOrNull()
        }

        internal fun extractSafeErrorMessage(rawBody: String, httpCode: Int): String {
            val serverMsg = runCatching {
                val root = JSONObject(rawBody)
                val err = root.opt("error")
                if (err is JSONObject) {
                    err.optString("message").orEmpty()
                } else if (err is String) {
                    err
                } else {
                    root.optString("message").orEmpty()
                }
            }.getOrDefault("").trim().take(140)
            return when (httpCode) {
                401 -> "Clé API invalide ou non autorisée (HTTP 401)."
                403 -> "Accès refusé par le fournisseur (HTTP 403)."
                404 -> "Endpoint ou modèle introuvable (HTTP 404)."
                429 -> "Quota atteint / trop de requêtes (HTTP 429)."
                503 -> "Service IA temporairement indisponible (HTTP 503)."
                504 -> "Délai de réponse dépassé côté serveur (HTTP 504)."
                else -> if (serverMsg.isNotBlank()) "HTTP $httpCode : $serverMsg" else "Erreur HTTP $httpCode."
            }
        }
    }
}
