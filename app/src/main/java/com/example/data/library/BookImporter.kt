package com.example.data.library

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.local.LibraryBookEntity
import com.example.data.local.LibraryChapterEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.StringReader
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipInputStream

/**
 * Memory-safe multi-format local book importer optimized for 4 GB RAM Android devices.
 * Uses Android Storage Access Framework (OpenDocument URI) — ZERO broad storage permissions.
 *
 * Supported formats: TXT, OpenITI mARkdown, HTML (sanitized plain text), JSON, XML (XXE-safe),
 * EPUB (Zip-Slip protected & extraction capped), and PDF (rendered page-by-page via PdfRenderer).
 */
class BookImporter(private val context: Context) {

    data class ImportedBook(
        val book: LibraryBookEntity,
        val chapters: List<LibraryChapterEntity>,
    )

    companion object {
        private const val MAX_SINGLE_FILE_BYTES = 80L * 1024L * 1024L // 80 MB safety limit
        private const val MAX_TEXT_CHARS = 8_000_000 // Cap text in DB to avoid OOM
        private const val MAX_EPUB_EXTRACTED_BYTES = 25L * 1024L * 1024L // 25 MB cap
        private const val CHUNK_SIZE_CHARS = 3800
    }

    suspend fun importFromUri(uri: Uri): Result<ImportedBook> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveDisplayName(uri)
                ?: uri.lastPathSegment?.takeIf { '.' in it }
                ?: "imported_book.txt"
            val ext = displayName.substringAfterLast('.', "").lowercase()
            val format = detectFormat(displayName, ext)
            val titleFallback = displayName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Livre importé" }

            val libDir = File(context.filesDir, "library").apply { mkdirs() }
            val bookId = "local_${UUID.randomUUID().toString().take(12)}"

            if (format == "PDF") {
                return@runCatching importPdf(uri, libDir, bookId, titleFallback, displayName)
            }

            // Copy stream safely with size cap & compute SHA-256
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
                readWithLimit(input, MAX_SINGLE_FILE_BYTES)
            } ?: error("Impossible d'ouvrir le fichier sélectionné.")

            val sha256 = sha256Hex(rawBytes)
            val destFile = File(libDir, "${bookId}.${ext.ifBlank { "txt" }}")
            val (title, author, chapters) = try {
                FileOutputStream(destFile).use { it.write(rawBytes) }
                when (format) {
                    "OPENITI_MD" -> parseOpenItiMarkdown(bookId, rawBytes.toString(Charsets.UTF_8), titleFallback)
                    "HTML" -> Triple(titleFallback, "Import local", splitTextIntoChapters(bookId, stripHtmlSafely(rawBytes.toString(Charsets.UTF_8)), "Section"))
                    "JSON" -> parseJsonBook(bookId, rawBytes.toString(Charsets.UTF_8), titleFallback)
                    "XML" -> parseXmlBook(bookId, rawBytes.toString(Charsets.UTF_8), titleFallback)
                    "EPUB" -> parseEpubSafely(bookId, destFile, titleFallback)
                    else -> Triple(titleFallback, "Import local", splitTextIntoChapters(bookId, rawBytes.toString(Charsets.UTF_8), "Page"))
                }
            } catch (e: Exception) {
                if (destFile.exists()) destFile.delete()
                throw e
            }

            val isArabic = containsArabic(title) || chapters.firstOrNull()?.content?.let { containsArabic(it.take(200)) } == true
            val safeChapters = if (chapters.isEmpty()) {
                listOf(LibraryChapterEntity(bookId, 0, title, "Page 1", "(Contenu vide ou format texte non lisible)"))
            } else {
                chapters
            }

            val book = LibraryBookEntity(
                id = bookId,
                titleAr = if (isArabic) title else title,
                titleLatin = title,
                authorAr = author,
                authorLatin = author,
                category = "reference",
                language = if (isArabic) "ar" else "fr",
                sourceId = "local",
                sourceName = "Import local (${displayName})",
                edition = "Fichier personnel ($format)",
                license = "Copie personnelle importée par l'utilisateur",
                rightsNote = "Stocké uniquement sur cet appareil. Vérifiez vos droits d'utilisation.",
                accessType = "LOCAL_IMPORT",
                format = format,
                description = "Ouvrage importé localement (${safeChapters.size} sections, ${formatSize(rawBytes.size.toLong())}).",
                localPath = destFile.absolutePath,
                sha256 = sha256,
                fileSizeBytes = destFile.length(),
                totalChapters = safeChapters.size,
                isDownloaded = true,
                verificationStatus = "user_import"
            )
            ImportedBook(book, safeChapters)
        }
    }

    private fun importPdf(
        uri: Uri,
        libDir: File,
        bookId: String,
        titleFallback: String,
        displayName: String,
    ): ImportedBook {
        val destFile = File(libDir, "$bookId.pdf")
        val md = MessageDigest.getInstance("SHA-256")
        var totalBytes = 0L

        val pageCount = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buf).also { read = it } != -1) {
                        totalBytes += read
                        if (totalBytes > MAX_SINGLE_FILE_BYTES) {
                            error("PDF trop volumineux (> 80 Mo) pour la sécurité mémoire.")
                        }
                        output.write(buf, 0, read)
                        md.update(buf, 0, read)
                    }
                }
            } ?: error("Impossible de lire le fichier PDF.")

            ParcelFileDescriptor.open(destFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer -> renderer.pageCount }
            }
        } catch (e: Exception) {
            if (destFile.exists()) destFile.delete()
            throw e
        }

        val book = LibraryBookEntity(
            id = bookId,
            titleAr = titleFallback,
            titleLatin = titleFallback,
            authorAr = "Import local PDF",
            authorLatin = "Import local PDF",
            category = "reference",
            language = if (containsArabic(titleFallback)) "ar" else "fr",
            sourceId = "local",
            sourceName = "Import local ($displayName)",
            edition = "PDF ($pageCount pages)",
            license = "Copie personnelle importée par l'utilisateur",
            rightsNote = "Rendu page par page (PdfRenderer) pour préserver la RAM.",
            accessType = "LOCAL_IMPORT",
            format = "PDF",
            description = "Document PDF stocké localement ($pageCount pages).",
            localPath = destFile.absolutePath,
            sha256 = md.digest().joinToString("") { "%02x".format(it) },
            fileSizeBytes = totalBytes,
            totalChapters = pageCount,
            isDownloaded = true,
            verificationStatus = "user_import"
        )
        return ImportedBook(book, emptyList())
    }

    private fun parseOpenItiMarkdown(
        bookId: String,
        raw: String,
        titleFallback: String,
    ): Triple<String, String, List<LibraryChapterEntity>> {
        var title = titleFallback
        var author = "OpenITI"
        val chapters = mutableListOf<LibraryChapterEntity>()
        var currentTitle = "Introduction"
        var currentPage = ""
        val buf = StringBuilder()

        fun flush() {
            val text = buf.toString().trim()
            if (text.isNotEmpty()) {
                chapters += LibraryChapterEntity(
                    bookId = bookId,
                    chapterIndex = chapters.size,
                    title = currentTitle.take(120),
                    pageLabel = currentPage,
                    content = text
                )
            }
            buf.clear()
        }

        var totalChars = 0
        for (line in raw.lineSequence()) {
            if (totalChars > MAX_TEXT_CHARS) break
            when {
                line.startsWith("#META#") -> {
                    val lower = line.lowercase()
                    val value = line.substringAfter("::", "").trim()
                    if (value.isNotEmpty()) {
                        if ("title" in lower) title = value
                        if ("author" in lower) author = value
                    }
                }
                line.startsWith("### |") -> {
                    flush()
                    currentTitle = line.removePrefix("### |").trim().ifBlank { "Section ${chapters.size + 1}" }
                }
                line.contains("PageV") -> {
                    val cleaned = line.replace(Regex("PageV\\d+P\\d+"), "").trim()
                    val match = Regex("PageV(\\d+)P(\\d+)").find(line)
                    if (match != null) {
                        currentPage = "V${match.groupValues[1]} P${match.groupValues[2]}"
                    }
                    if (cleaned.isNotEmpty()) {
                        buf.append(cleaned).append('\n')
                        totalChars += cleaned.length
                    }
                }
                line.startsWith("# ") || line.startsWith("~~") -> {
                    val cleaned = line.removePrefix("# ").removePrefix("~~").trim()
                    if (cleaned.isNotEmpty()) {
                        buf.append(cleaned).append('\n')
                        totalChars += cleaned.length
                    }
                }
                line.startsWith("######OpenITI#") || line.startsWith("#META#Header#End#") -> Unit
                else -> {
                    val cleaned = line.trim()
                    if (cleaned.isNotEmpty()) {
                        buf.append(cleaned).append('\n')
                        totalChars += cleaned.length
                    }
                }
            }
            if (buf.length >= CHUNK_SIZE_CHARS) {
                flush()
            }
        }
        flush()
        return Triple(title, author, chapters)
    }

    private fun parseJsonBook(
        bookId: String,
        raw: String,
        titleFallback: String,
    ): Triple<String, String, List<LibraryChapterEntity>> {
        val obj = JSONObject(raw)
        val title = obj.optString("title").ifBlank { titleFallback }
        val author = obj.optString("author").ifBlank { "Import JSON" }
        val chapters = mutableListOf<LibraryChapterEntity>()
        val arr = obj.optJSONArray("chapters")
        if (arr != null) {
            for (i in 0 until arr.length().coerceAtMost(2000)) {
                val c = arr.optJSONObject(i) ?: continue
                val cTitle = c.optString("title").ifBlank { "Chapitre ${i + 1}" }
                val cBody = c.optString("content")
                if (cBody.isNotBlank()) {
                    chapters += LibraryChapterEntity(
                        bookId = bookId,
                        chapterIndex = chapters.size,
                        title = cTitle.take(120),
                        pageLabel = c.optString("page", "Ch. ${i + 1}"),
                        content = cBody.trim()
                    )
                }
            }
        } else {
            val content = obj.optString("content", raw)
            chapters += splitTextIntoChapters(bookId, content, "Section")
        }
        return Triple(title, author, chapters)
    }

    private fun parseXmlBook(
        bookId: String,
        raw: String,
        titleFallback: String,
    ): Triple<String, String, List<LibraryChapterEntity>> {
        if (Regex("<!\\s*(DOCTYPE|ENTITY)\\b", RegexOption.IGNORE_CASE).containsMatchIn(raw)) {
            error("Fichier XML rejeté : déclarations DTD/ENTITY interdites (protection XXE).")
        }
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
            // Disable DTD/entity expansion for XXE safety
            setFeature("http://xmlpull.org/v1/doc/features.html#process-docdecl", false)
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(raw))
        val textBuf = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && textBuf.length < MAX_TEXT_CHARS) {
            if (event == XmlPullParser.TEXT) {
                val t = parser.text?.trim().orEmpty()
                if (t.isNotEmpty()) textBuf.append(t).append('\n')
            }
            event = parser.next()
        }
        return Triple(titleFallback, "Import XML", splitTextIntoChapters(bookId, textBuf.toString(), "Section"))
    }

    private fun parseEpubSafely(
        bookId: String,
        epubFile: File,
        titleFallback: String,
    ): Triple<String, String, List<LibraryChapterEntity>> {
        val chapters = mutableListOf<LibraryChapterEntity>()
        var extractedTotal = 0L
        var title = titleFallback
        val entries = mutableListOf<Pair<String, String>>()

        ZipInputStream(epubFile.inputStream().buffered()).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                val name = entry.name
                val normalized = name.replace('\\', '/')
                // Zip Slip protection: reject absolute paths, drive letters, backslashes, and parent traversals
                val hasUnsafeSegment = normalized.startsWith("/") ||
                    normalized.contains(":") ||
                    normalized.split('/').any { it == ".." }
                if (entry.isDirectory || hasUnsafeSegment) {
                    zis.closeEntry()
                    continue
                }
                val lower = name.lowercase()
                if (lower.endsWith(".xhtml") || lower.endsWith(".html") || lower.endsWith(".htm") || lower.endsWith(".opf")) {
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var read: Int
                    while (zis.read(buf).also { read = it } != -1) {
                        extractedTotal += read
                        if (extractedTotal > MAX_EPUB_EXTRACTED_BYTES) break
                        out.write(buf, 0, read)
                    }
                    val content = out.toString("UTF-8")
                    if (lower.endsWith(".opf")) {
                        Regex("<dc:title[^>]*>([^<]+)</dc:title>", RegexOption.IGNORE_CASE)
                            .find(content)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() }?.let { title = it }
                    } else {
                        entries += name to stripHtmlSafely(content)
                    }
                }
                zis.closeEntry()
                if (extractedTotal > MAX_EPUB_EXTRACTED_BYTES) break
            }
        }

        entries.sortedBy { it.first }.forEach { (name, text) ->
            val trimmed = text.trim()
            if (trimmed.length > 20) {
                val chapterLabel = name.substringAfterLast('/').substringBeforeLast('.')
                splitTextIntoChapters(bookId, trimmed, chapterLabel, startIdx = chapters.size)
                    .forEach { chapters += it }
            }
        }
        return Triple(title, "EPUB importé", chapters)
    }

    private fun stripHtmlSafely(html: String): String {
        return html
            .replace(Regex("<(script|style)[^>]*>[\\s\\S]*?</\\1>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("</?(p|div|br|h[1-6]|li|tr)[^>]*>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun splitTextIntoChapters(
        bookId: String,
        text: String,
        labelPrefix: String,
        startIdx: Int = 0,
    ): List<LibraryChapterEntity> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()
        val result = mutableListOf<LibraryChapterEntity>()
        var cursor = 0
        var idx = startIdx
        while (cursor < cleaned.length && result.size < 1500) {
            var end = (cursor + CHUNK_SIZE_CHARS).coerceAtMost(cleaned.length)
            if (end < cleaned.length) {
                val nl = cleaned.lastIndexOf('\n', end)
                if (nl > cursor + CHUNK_SIZE_CHARS / 2) end = nl
            }
            val slice = cleaned.substring(cursor, end).trim()
            if (slice.isNotEmpty()) {
                result += LibraryChapterEntity(
                    bookId = bookId,
                    chapterIndex = idx,
                    title = "$labelPrefix ${idx + 1}",
                    pageLabel = "p. ${idx + 1}",
                    content = slice
                )
                idx++
            }
            cursor = end
        }
        return result
    }

    private fun detectFormat(name: String, ext: String): String = when {
        ext == "pdf" -> "PDF"
        ext == "epub" -> "EPUB"
        ext == "json" -> "JSON"
        ext == "xml" -> "XML"
        ext == "html" || ext == "htm" || ext == "xhtml" -> "HTML"
        ext == "markdown" || name.lowercase().contains("openiti") -> "OPENITI_MD"
        else -> "TXT"
    }

    private fun resolveDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    private fun readWithLimit(input: java.io.InputStream, maxBytes: Long): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var total = 0L
        var read: Int
        while (input.read(buf).also { read = it } != -1) {
            total += read
            if (total > maxBytes) error("Fichier trop volumineux (> ${maxBytes / (1024 * 1024)} Mo).")
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun containsArabic(s: String): Boolean =
        s.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }

    private fun formatSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes o"
        bytes < 1024 * 1024 -> "${bytes / 1024} Ko"
        else -> "%.1f Mo".format(bytes / (1024.0 * 1024.0))
    }
}
