package com.example.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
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

/**
 * Native Gemini REST API client for independent Primary & Fallback Al-Faqih connections.
 * Security & honesty contract:
 *  - API key is passed strictly in the `x-goog-api-key` HTTP header (never in query URLs or logs).
 *  - Zero hardcoded model names: users configure or dynamically discover their own modelId.
 *  - Enforces HTTPS for remote hosts and caps response payload size at 4 MB.
 *  - Clearly classifies transient (408/429/5xx/timeout) vs configuration/auth errors (400/401/403/404).
 */
class GeminiNativeClient {

    private val baseClient: OkHttpClient = com.example.data.remote.AppHttpClients.newBuilder()
        .followSslRedirects(false)
        .addNetworkInterceptor { chain ->
            val req = chain.request()
            if (req.url.scheme.equals("http", ignoreCase = true) && !OpenAiCompatibleClient.isLocalHost(req.url.host)) {
                throw AiProviderException("Redirection HTTP non sécurisée refusée.", isTransient = false)
            }
            chain.proceed(req)
        }
        .build()

    private fun clientWithTimeout(timeoutSec: Long): OkHttpClient =
        baseClient.newBuilder()
            .connectTimeout(timeoutSec.coerceAtMost(20), TimeUnit.SECONDS)
            .readTimeout(timeoutSec, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

    fun validateGenerateUrl(baseUrl: String, modelId: String, stream: Boolean = false): Result<String> {
        val rawBase = baseUrl.trim().ifBlank { DEFAULT_GEMINI_BASE_URL }.trimEnd('/')
        val cleanModel = modelId.trim().removePrefix("models/")
        if (cleanModel.isBlank()) {
            return Result.failure(AiProviderException("Identifiant de modèle Gemini manquant.", isTransient = false))
        }
        val uri = runCatching { URI(rawBase) }.getOrNull()
            ?: return Result.failure(AiProviderException("URL Gemini invalide.", isTransient = false))
        val host = uri.host?.lowercase().orEmpty()
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (host.isBlank() || (scheme != "https" && !(scheme == "http" && OpenAiCompatibleClient.isLocalHost(host)))) {
            return Result.failure(AiProviderException("HTTPS obligatoire pour l'API Gemini.", isTransient = false))
        }
        val action = if (stream) "streamGenerateContent?alt=sse" else "generateContent"
        return Result.success("$rawBase/models/$cleanModel:$action")
    }

    suspend fun discoverModels(baseUrl: String, apiKey: String, timeoutSeconds: Int = 20): Result<ModelDiscoveryResult> =
        withContext(Dispatchers.IO) {
            val rawBase = baseUrl.trim().ifBlank { DEFAULT_GEMINI_BASE_URL }.trimEnd('/')
            val trimmedKey = apiKey.trim()
            if (trimmedKey.isBlank()) {
                return@withContext Result.failure(AiProviderException("Clé API Gemini requise.", isTransient = false))
            }
            val url = "$rawBase/models"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("x-goog-api-key", trimmedKey)
                .get()
                .build()
            try {
                val (code, body) = execute(clientWithTimeout(timeoutSeconds.coerceIn(5, 60).toLong()), req)
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        AiProviderException(safeError(body, code), isTransient = OpenAiCompatibleClient.isTransientHttpStatus(code), httpCode = code)
                    )
                }
                val models = parseModels(body)
                Result.success(
                    ModelDiscoveryResult(
                        models = models,
                        discoveryEndpointUsed = url,
                        discoverySupported = models.isNotEmpty(),
                        note = if (models.isNotEmpty()) "${models.size} modèle(s) Gemini détecté(s)" else "Aucun modèle retourné ; saisissez l'identifiant manuellement."
                    )
                )
            } catch (e: AiProviderException) {
                Result.failure(e)
            } catch (e: SocketTimeoutException) {
                Result.failure(AiProviderException("Délai dépassé lors de la détection Gemini.", isTransient = true, cause = e))
            } catch (e: UnknownHostException) {
                Result.failure(AiProviderException("Serveur Gemini introuvable ou hors ligne.", isTransient = true, cause = e))
            } catch (e: IOException) {
                Result.failure(AiProviderException("Erreur réseau Gemini : ${e.localizedMessage ?: "inconnue"}", isTransient = true, cause = e))
            }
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
        val wantStream = onChunk != null
        val url = validateGenerateUrl(profile.baseUrl, profile.modelId, stream = wantStream).getOrThrow()
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isBlank()) {
            throw AiProviderException("Clé API Gemini manquante pour « ${profile.name.ifBlank { profile.slot }} ».", isTransient = false)
        }

        val cleanHistory = AiRagQueryHelper.sanitizeChatHistory(history, currentUserQuestion = rawUserQuestion ?: userPrompt)
        val contents = JSONArray().apply {
            cleanHistory.forEach { msg ->
                put(
                    JSONObject()
                        .put("role", if (msg.isUser) "user" else "model")
                        .put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                )
            }
            put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            )
        }

        val payload = JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            put("contents", contents)
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", profile.temperature.toDouble().coerceIn(0.0, 2.0))
                    .put("maxOutputTokens", profile.maxTokens.coerceIn(64, 8192))
            )
        }

        val req = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("Accept", if (wantStream) "text/event-stream, application/json" else "application/json")
            .header("x-goog-api-key", trimmedKey)
            .post(payload.toString().toRequestBody(JSON_MEDIA))
            .build()

        val timeoutSec = profile.timeoutSeconds.coerceIn(5, 120).toLong()
        try {
            executeChat(clientWithTimeout(timeoutSec), req, wantStream, onChunk)
        } catch (e: AiProviderException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw AiProviderException("Délai dépassé (${timeoutSec}s) pour Gemini.", isTransient = true, cause = e)
        } catch (e: UnknownHostException) {
            throw AiProviderException("Hôte Gemini introuvable ou hors ligne.", isTransient = true, cause = e)
        } catch (e: IOException) {
            throw AiProviderException("Erreur réseau Gemini : ${e.localizedMessage ?: "inconnue"}", isTransient = true, cause = e)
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
            Result.success("Gemini OK (${profile.modelId}) : ${reply.take(40)}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private suspend fun execute(client: OkHttpClient, request: Request): Pair<Int, String> =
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
                            val body = resp.body
                            if (body == null) {
                                if (cont.isActive) cont.resume(resp.code to "")
                                return
                            }
                            val out = ByteArrayOutputStream()
                            body.byteStream().use { inp ->
                                val buf = ByteArray(16 * 1024)
                                var total = 0L
                                var read: Int
                                while (inp.read(buf).also { read = it } != -1) {
                                    total += read
                                    if (total > MAX_RESPONSE_BYTES) {
                                        throw AiProviderException("Réponse Gemini trop volumineuse (> 4 Mo).", isTransient = false)
                                    }
                                    out.write(buf, 0, read)
                                }
                            }
                            if (cont.isActive) cont.resume(resp.code to out.toString(Charsets.UTF_8.name()))
                        } catch (e: Exception) {
                            if (cont.isActive) cont.resumeWithException(e)
                        }
                    }
                }
            })
        }

    private suspend fun executeChat(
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
                                safeError(errBody, code),
                                isTransient = OpenAiCompatibleClient.isTransientHttpStatus(code),
                                httpCode = code
                            )
                        }
                        if (body == null) {
                            throw AiProviderException("Réponse Gemini vide.", isTransient = false)
                        }

                        val isEventStream = resp.header("Content-Type").orEmpty().contains("event-stream", ignoreCase = true)
                        if (!expectStream && !isEventStream) {
                            val raw = readCappedString(body.byteStream())
                            val parsed = parseResponseText(raw)
                                ?: throw AiProviderException("Réponse Gemini vide ou format inattendu.", isTransient = false)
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
                                if (totalBytes > MAX_RESPONSE_BYTES) {
                                    throw AiProviderException("Réponse Gemini trop volumineuse (> 4 Mo).", isTransient = false)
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
                            val parsed = parseResponseText(fallbackJsonBuf.toString())
                            if (!parsed.isNullOrBlank()) onChunk?.invoke(parsed)
                            parsed
                        } ?: throw AiProviderException("Réponse Gemini vide ou format inattendu.", isTransient = false)

                        if (cont.isActive) cont.resume(finalText)
                    } catch (e: Exception) {
                        if (cont.isActive) cont.resumeWithException(e)
                    }
                }
            }
        })
    }

    private fun readCappedString(inp: java.io.InputStream): String {
        val out = ByteArrayOutputStream()
        inp.use { stream ->
            val buf = ByteArray(16 * 1024)
            var total = 0L
            var read: Int
            while (stream.read(buf).also { read = it } != -1) {
                total += read
                if (total > MAX_RESPONSE_BYTES) {
                    throw AiProviderException("Réponse Gemini trop volumineuse (> 4 Mo).", isTransient = false)
                }
                out.write(buf, 0, read)
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }

    companion object {
        const val DEFAULT_GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
        private const val MAX_RESPONSE_BYTES = 4L * 1024L * 1024L
        private const val STREAM_EMIT_INTERVAL_MS = 45L
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        internal fun parseModels(rawJson: String): List<DiscoveredModel> = runCatching {
            val arr = JSONObject(rawJson).optJSONArray("models") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("name").trim().removePrefix("models/")
                    if (id.isBlank()) continue
                    val methods = o.optJSONArray("supportedGenerationMethods")
                    val supportsGenerate = if (methods == null) true else (0 until methods.length()).any {
                        methods.optString(it) == "generateContent"
                    }
                    if (!supportsGenerate) continue
                    val display = o.optString("displayName").ifBlank { id }
                    add(DiscoveredModel(id = id, ownedBy = "Gemini API", displayName = display))
                }
            }
        }.getOrDefault(emptyList())

        internal fun parseStreamDelta(rawJson: String): String? = runCatching {
            val candidates = JSONObject(rawJson).optJSONArray("candidates") ?: return@runCatching null
            if (candidates.length() == 0) return@runCatching null
            val parts = candidates.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
                ?: return@runCatching null
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                if (part.optBoolean("thought", false)) continue
                val txt = part.optString("text").orEmpty()
                if (txt.isNotEmpty()) sb.append(txt)
            }
            sb.toString().takeIf { it.isNotEmpty() }
        }.getOrNull()

        internal fun parseResponseText(rawJson: String): String? = runCatching {
            val trimmed = rawJson.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                val sb = StringBuilder()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    parseStreamDelta(obj.toString())?.let { sb.append(it) }
                }
                return@runCatching sb.toString().trim().takeIf { it.isNotEmpty() }
            }
            val candidates = JSONObject(trimmed).optJSONArray("candidates") ?: return@runCatching null
            if (candidates.length() == 0) return@runCatching null
            val parts = candidates.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
                ?: return@runCatching null
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                if (part.optBoolean("thought", false)) continue
                val txt = part.optString("text").orEmpty()
                if (txt.isNotBlank()) sb.append(txt)
            }
            sb.toString().trim().takeIf { it.isNotEmpty() }
        }.getOrNull()

        internal fun safeError(rawBody: String, httpCode: Int): String {
            val msg = runCatching {
                JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
            }.getOrDefault("").take(140)
            return when (httpCode) {
                400 -> if (msg.isNotBlank()) "Requête Gemini invalide (400) : $msg" else "Requête Gemini invalide (400)."
                401, 403 -> "Clé API Gemini invalide ou refusée (HTTP $httpCode)."
                404 -> "Modèle Gemini introuvable (HTTP 404)."
                429 -> "Quota Gemini atteint / trop de requêtes (HTTP 429)."
                503 -> "Serveur Gemini surchargé, réessayez (HTTP 503)."
                504 -> "Délai de réponse Gemini dépassé (HTTP 504)."
                else -> if (msg.isNotBlank()) "HTTP $httpCode : $msg" else "Erreur Gemini HTTP $httpCode."
            }
        }
    }
}
