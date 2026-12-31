package com.example.data.remote

import android.content.Context
import android.os.StatFs
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class OnlineBookResult(
    val identifier: String,
    val title: String,
    val creator: String,
    val description: String,
    val language: String,
    val licenseUrl: String,
    val detailsUrl: String
)

data class DownloadableBookFile(
    val fileName: String,
    val format: String, // TXT, EPUB, PDF, HTML
    val sizeBytes: Long,
    val downloadUrl: String
)

/**
 * Searches and downloads real public-domain / open-access Islamic books
 * directly from Internet Archive's official HTTPS APIs (advancedsearch.php & metadata).
 * Enforces HTTPS-only transfers, safe file formats, a 60 MB cap, and StatFs checks.
 */
object OnlineBookSearchClient {

    private const val TAG = "OnlineBookSearchClient"
    const val MAX_BOOK_BYTES: Long = 60L * 1024L * 1024L
    const val MAX_SEARCH_JSON_BYTES: Int = 2 * 1024 * 1024
    const val MAX_METADATA_JSON_BYTES: Int = 5 * 1024 * 1024
    private const val MIN_FREE_SPACE_BUFFER: Long = 32L * 1024L * 1024L

    fun isValidHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return false
        return runCatching {
            val uri = URI(trimmed)
            uri.scheme?.equals("https", ignoreCase = true) == true &&
                !uri.host.isNullOrBlank() &&
                uri.host.contains('.') &&
                uri.userInfo == null
        }.getOrDefault(false)
    }

    private fun readCappedUtf8(input: InputStream, maxBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw IllegalStateException("Response exceeded ${maxBytes / (1024 * 1024)} MB safety limit")
            }
            out.write(buf, 0, read)
        }
        return out.toString("UTF-8")
    }

    private val client: OkHttpClient by lazy {
        AppHttpClients.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    suspend fun searchBooks(
        query: String,
        languageFilter: String = "all"
    ): Result<List<OnlineBookResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleaned = query.trim().ifBlank { "tafsir OR hadith OR fiqh" }
            val safeQuery = cleaned.replace("\"", "").take(120)
            val langClause = when (languageFilter.lowercase()) {
                "ar", "ara", "arabic" -> " AND (language:ara OR language:Arabic)"
                "fr", "fre", "french" -> " AND (language:fre OR language:fra OR language:French)"
                "en", "eng", "english" -> " AND (language:eng OR language:English)"
                else -> ""
            }
            val fullQuery = "($safeQuery) AND mediatype:texts$langClause"
            val encoded = URLEncoder.encode(fullQuery, "UTF-8")
            val url = "https://archive.org/advancedsearch.php?q=$encoded" +
                "&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=description&fl[]=language&fl[]=licenseurl" +
                "&sort[]=downloads+desc&rows=24&page=1&output=json"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "BismillahApp/1.0 (Android)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val body = resp.body?.byteStream()?.use { readCappedUtf8(it, MAX_SEARCH_JSON_BYTES) }.orEmpty()
                parseArchiveBookSearchJson(body)
            }
        }
    }

    suspend fun fetchDownloadableFiles(identifier: String): Result<List<DownloadableBookFile>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeId = identifier.trim()
                require(safeId.isNotBlank() && safeId.matches(Regex("^[A-Za-z0-9._-]+$"))) {
                    "Invalid Archive identifier"
                }
                val url = "https://archive.org/metadata/$safeId"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "BismillahApp/1.0 (Android)")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                    val body = resp.body?.byteStream()?.use { readCappedUtf8(it, MAX_METADATA_JSON_BYTES) }.orEmpty()
                    parseArchiveBookFilesJson(safeId, body)
                }
            }
        }

    suspend fun downloadBookToTempFile(
        context: Context,
        item: OnlineBookResult,
        file: DownloadableBookFile,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(isValidHttpsUrl(file.downloadUrl)) { "Valid HTTPS URL required for downloads" }
            if (file.sizeBytes <= 0L || file.sizeBytes > MAX_BOOK_BYTES) {
                throw IllegalStateException("File size invalid or exceeds 60 MB limit")
            }

            val cacheDir = File(context.cacheDir, "online_books").apply { mkdirs() }
            val available = runCatching { StatFs(cacheDir.absolutePath).availableBytes }.getOrDefault(Long.MAX_VALUE)
            val required = (if (file.sizeBytes > 0) file.sizeBytes else 5L * 1024L * 1024L) + MIN_FREE_SPACE_BUFFER
            if (available < required) {
                throw IllegalStateException("Insufficient storage space")
            }

            val ext = file.format.lowercase().takeIf { it in setOf("txt", "epub", "pdf", "html") } ?: "txt"
            val safeBase = "${item.identifier}_${file.fileName}".replace(Regex("[^A-Za-z0-9._-]"), "_").take(80)
            val target = File(cacheDir, if (safeBase.endsWith(".$ext", ignoreCase = true)) safeBase else "$safeBase.$ext")
            val part = File(cacheDir, "${target.name}.part")

            try {
                var currentUrl = file.downloadUrl
                var redirects = 0
                var response = executeSingleGet(currentUrl)
                while (response.code in 301..308 && redirects < 5) {
                    val loc = response.header("Location").orEmpty()
                    response.close()
                    if (!isValidHttpsUrl(loc)) {
                        throw SecurityException("Blocked invalid or non-HTTPS redirect")
                    }
                    currentUrl = loc
                    redirects++
                    response = executeSingleGet(currentUrl)
                }

                response.use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                    val body = resp.body ?: throw IllegalStateException("Empty download body")
                    val total = body.contentLength().takeIf { it > 0 } ?: file.sizeBytes
                    if (total > MAX_BOOK_BYTES) {
                        throw IllegalStateException("File exceeds 60 MB limit")
                    }
                    var downloaded = 0L
                    var lastPercent = -1
                    body.byteStream().use { input ->
                        FileOutputStream(part).use { out ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                downloaded += read
                                if (downloaded > MAX_BOOK_BYTES) {
                                    throw IllegalStateException("Download exceeded 60 MB safety cap")
                                }
                                out.write(buf, 0, read)
                                if (total > 0) {
                                    val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                                    if (pct != lastPercent) {
                                        lastPercent = pct
                                        onProgress(pct)
                                    }
                                }
                            }
                            out.flush()
                        }
                    }
                }

                if (part.length() <= 0L) {
                    part.delete()
                    throw IllegalStateException("Downloaded file is empty")
                }
                if (target.exists()) target.delete()
                if (!part.renameTo(target)) {
                    part.copyTo(target, overwrite = true)
                    part.delete()
                }
                onProgress(100)
                target
            } catch (e: Exception) {
                Log.w(TAG, "Online book download failed for ${item.identifier}", e)
                if (part.exists()) part.delete()
                throw e
            }
        }
    }

    private fun executeSingleGet(url: String): okhttp3.Response {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "BismillahApp/1.0 (Android)")
            .build()
        return client.newCall(req).execute()
    }

    fun parseArchiveBookSearchJson(rawJson: String): List<OnlineBookResult> {
        val root = JSONObject(rawJson)
        val docs = root.optJSONObject("response")?.optJSONArray("docs") ?: return emptyList()
        val out = ArrayList<OnlineBookResult>(docs.length())
        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val id = doc.optString("identifier", "").trim()
            if (id.isBlank() || !id.matches(Regex("^[A-Za-z0-9._-]+$"))) continue
            val title = readStringOrFirst(doc, "title").ifBlank { id }
            val creator = readStringOrFirst(doc, "creator")
            val description = readStringOrFirst(doc, "description")
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(260)
            val language = readStringOrFirst(doc, "language")
            val licenseUrl = doc.optString("licenseurl", "").trim().takeIf { isValidHttpsUrl(it) }.orEmpty()
            out += OnlineBookResult(
                identifier = id,
                title = title,
                creator = creator,
                description = description,
                language = language,
                licenseUrl = licenseUrl,
                detailsUrl = "https://archive.org/details/$id"
            )
        }
        return out
    }

    fun parseArchiveBookFilesJson(identifier: String, rawJson: String): List<DownloadableBookFile> {
        val root = JSONObject(rawJson)
        val files = root.optJSONArray("files") ?: return emptyList()
        val candidates = ArrayList<DownloadableBookFile>()
        for (i in 0 until files.length()) {
            val obj = files.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            if (name.isBlank() || name.contains("..")) continue
            val lower = name.lowercase()
            val format = when {
                lower.endsWith("_djvu.txt") || lower.endsWith(".txt") -> "TXT"
                lower.endsWith(".epub") -> "EPUB"
                lower.endsWith(".pdf") -> "PDF"
                lower.endsWith(".html") || lower.endsWith(".htm") -> "HTML"
                else -> continue
            }
            val size = obj.optString("size", "0").toLongOrNull() ?: obj.optLong("size", 0L)
            if (size <= 0L || size > MAX_BOOK_BYTES) continue
            val encodedName = name.split("/").joinToString("/") { seg ->
                URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
            }
            candidates += DownloadableBookFile(
                fileName = name.substringAfterLast('/'),
                format = format,
                sizeBytes = size,
                downloadUrl = "https://archive.org/download/$identifier/$encodedName"
            )
        }
        // Prefer lightweight full-text formats first for smooth performance on 4 GB RAM devices
        val priority = mapOf("TXT" to 0, "EPUB" to 1, "HTML" to 2, "PDF" to 3)
        return candidates.sortedWith(
            compareBy<DownloadableBookFile>({ priority[it.format] ?: 9 }, { it.sizeBytes })
        )
    }

    private fun readStringOrFirst(obj: JSONObject, key: String): String {
        val arr = obj.optJSONArray(key)
        if (arr != null && arr.length() > 0) {
            return arr.optString(0, "").trim()
        }
        return obj.optString(key, "").trim()
    }
}
