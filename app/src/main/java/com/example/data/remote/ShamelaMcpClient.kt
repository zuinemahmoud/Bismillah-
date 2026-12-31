package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Verified Model Context Protocol (MCP 2025-03-26) client for Al-Maktaba Al-Shamela.
 * Endpoint: https://mcp.shamela.ws (public, read-only, no API key required).
 * Exposes verified server tools:
 *  - shamela_find: live Arabic/Islamic corpus search returning exact citations & page IDs
 *  - shamela_open: reads one full source page with neighboring page navigation IDs
 *
 * NOTE: Read-only scholarly consultation. Does NOT perform bulk redistribution.
 */
data class ShamelaHit(
    val bookId: Int,
    val pageId: Int,
    val text: String,
    val citationLabel: String,
    val citationUrl: String,
    val prevPageId: Int?,
    val nextPageId: Int?,
)

data class ShamelaPage(
    val bookId: Int,
    val pageId: Int,
    val text: String,
    val citationLabel: String,
    val citationUrl: String,
    val prevPageId: Int?,
    val nextPageId: Int?,
    val nextCursor: String?,
)

class ShamelaMcpClient(
    private val endpoint: String = OFFICIAL_MCP_ENDPOINT,
    private val httpClient: OkHttpClient = AppHttpClients.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
) {
    private val requestId = AtomicInteger(1)

    suspend fun search(
        query: String,
        authorQuery: String = "",
        bookQuery: String = "",
        difficulty: String = "easy",
    ): Result<List<ShamelaHit>> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return@withContext Result.success(emptyList())

        val args = JSONObject().apply {
            put("keywords", JSONArray().put(cleanQuery))
            put("difficulty", difficulty)
            if (authorQuery.isNotBlank()) put("author_queries", JSONArray().put(authorQuery.trim()))
            if (bookQuery.isNotBlank()) put("book_queries", JSONArray().put(bookQuery.trim()))
        }

        callTool("shamela_find", args).mapCatching { payload ->
            parseFindResponse(payload)
        }
    }

    suspend fun openPage(
        bookId: Int,
        pageId: Int,
        maxChars: Int = 6000,
    ): Result<ShamelaPage> = withContext(Dispatchers.IO) {
        val args = JSONObject().apply {
            put("book_id", bookId)
            put("page_id", pageId)
            put("max_chars", maxChars)
        }
        callTool("shamela_open", args).mapCatching { payload ->
            parseOpenResponse(bookId, pageId, payload)
        }
    }

    private fun callTool(toolName: String, arguments: JSONObject): Result<JSONObject> {
        val bodyJson = JSONObject().apply {
            put("jsonrpc", "2.0")
            put("id", requestId.incrementAndGet())
            put("method", "tools/call")
            put("params", JSONObject().apply {
                put("name", toolName)
                put("arguments", arguments)
            })
        }
        return try {
            val req = Request.Builder()
                .url(endpoint)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json, text/event-stream")
                .post(bodyJson.toString().toRequestBody(JSON_MEDIA))
                .build()

            val raw = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return Result.failure(IOException("Shamela MCP HTTP ${resp.code}"))
                }
                resp.body?.string() ?: return Result.failure(IOException("Empty Shamela MCP response"))
            }

            val outer = JSONObject(raw)
            if (outer.has("error")) {
                val msg = outer.optJSONObject("error")?.optString("message") ?: "MCP error"
                return Result.failure(IOException(msg))
            }
            val contentArr = outer.optJSONObject("result")?.optJSONArray("content")
                ?: return Result.failure(IOException("Invalid MCP result structure"))
            if (contentArr.length() == 0) {
                return Result.failure(IOException("No content returned by Shamela MCP"))
            }
            val textPayload = contentArr.getJSONObject(0).optString("text", "")
            if (textPayload.isBlank()) {
                return Result.failure(IOException("Empty tool text payload"))
            }
            Result.success(JSONObject(textPayload))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val OFFICIAL_MCP_ENDPOINT = "https://mcp.shamela.ws"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        private val MD_LINK_REGEX = Regex("\\[([^\\]]+)]\\((https?://[^\\)]+)\\)")

        internal fun parseFindResponse(payload: JSONObject): List<ShamelaHit> {
            val evidence = payload.optJSONObject("evidence") ?: return emptyList()
            val sources = evidence.optJSONArray("sources") ?: return emptyList()
            val results = ArrayList<ShamelaHit>(sources.length())
            for (i in 0 until sources.length()) {
                val s = sources.optJSONObject(i) ?: continue
                val bookId = s.optInt("book_id", -1)
                val pageId = s.optInt("page_id", -1)
                if (bookId <= 0 || pageId <= 0) continue
                val text = s.optString("text").trim()
                val md = s.optJSONObject("citation")?.optString("markdown").orEmpty()
                val match = MD_LINK_REGEX.find(md)
                val label = match?.groupValues?.get(1)?.trim() ?: "Shamela #$bookId (p. $pageId)"
                val url = match?.groupValues?.get(2)?.trim() ?: "https://shamela.ws/book/$bookId/$pageId"
                val nav = s.optJSONObject("navigation")
                val prevId = nav?.optInt("previous_page_id", -1)?.takeIf { it > 0 }
                val nextId = nav?.optInt("next_page_id", -1)?.takeIf { it > 0 }
                results.add(
                    ShamelaHit(
                        bookId = bookId,
                        pageId = pageId,
                        text = text,
                        citationLabel = label,
                        citationUrl = url,
                        prevPageId = prevId,
                        nextPageId = nextId,
                    )
                )
            }
            return results
        }

        internal fun parseOpenResponse(fallbackBookId: Int, fallbackPageId: Int, payload: JSONObject): ShamelaPage {
            val text = payload.optString("text").ifBlank {
                payload.optJSONObject("page")?.optString("text").orEmpty()
            }.trim()
            val md = payload.optJSONObject("citation")?.optString("markdown").orEmpty()
            val match = MD_LINK_REGEX.find(md)
            val label = match?.groupValues?.get(1)?.trim() ?: "Shamela #$fallbackBookId (p. $fallbackPageId)"
            val url = match?.groupValues?.get(2)?.trim() ?: "https://shamela.ws/book/$fallbackBookId/$fallbackPageId"
            val nav = payload.optJSONObject("navigation")
            val prevId = nav?.optInt("previous_page_id", -1)?.takeIf { it > 0 }
            val nextId = nav?.optInt("next_page_id", -1)?.takeIf { it > 0 }
            val nextCursor = payload.optString("next_cursor").takeIf { it.isNotBlank() && it != "null" }
            return ShamelaPage(
                bookId = payload.optInt("book_id", fallbackBookId),
                pageId = payload.optInt("page_id", fallbackPageId),
                text = text,
                citationLabel = label,
                citationUrl = url,
                prevPageId = prevId,
                nextPageId = nextId,
                nextCursor = nextCursor,
            )
        }
    }
}
