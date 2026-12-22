package com.example.data.remote

import com.example.data.local.PodcastEpisodeEntity
import com.example.data.local.PodcastFeedEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

data class ParsedPodcastFeed(
    val feed: PodcastFeedEntity,
    val episodes: List<PodcastEpisodeEntity>,
)

data class TranscriptCue(
    val startMs: Long,
    val endMs: Long,
    val text: String,
)

data class ArchiveAudioItem(
    val identifier: String,
    val title: String,
    val creator: String,
    val description: String,
    val language: String,
    val licenseUrl: String,
    val coverUrl: String,
    val detailsUrl: String,
)

/**
 * XXE-safe RSS 2.0 / iTunes podcast XML parser + official Internet Archive JSON search API client.
 * Never fabricates episodes or scrapes restricted websites.
 */
object PodcastRssParser {

    private const val TIMEOUT_MS = 18_000
    private const val MAX_HTTP_BODY_BYTES = 5L * 1024L * 1024L
    private const val MAX_REDIRECTS = 5
    private val UNSAFE_XML_DTD_REGEX = Regex("<!\\s*(DOCTYPE|ENTITY)\\b", RegexOption.IGNORE_CASE)

    fun validateHttpsAudioOrFeedUrl(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("URL vide"))
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
                ?: error("Protocole manquant (https:// requis)")
            val host = uri.host?.lowercase()
                ?: error("Nom d'hôte invalide")
            val isLocal = host == "localhost" || host == "127.0.0.1"
            if (scheme != "https" && !(scheme == "http" && isLocal)) {
                error("Seul HTTPS est autorisé pour les flux audio et RSS")
            }
            trimmed
        }
    }

    fun parseRssXml(
        xml: String,
        rssUrl: String,
        defaultCategory: String = "reminders",
        defaultLanguage: String = "ar",
        isKidsSafe: Boolean = false,
        contentKind: String = "podcast",
    ): Result<ParsedPodcastFeed> = runCatching {
        if (UNSAFE_XML_DTD_REGEX.containsMatchIn(xml)) {
            error("Flux XML rejeté : déclarations DTD/ENTITY interdites (protection XXE).")
        }
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isXIncludeAware = false
            isExpandEntityReferences = false
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/xml/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/xml/features/external-parameter-entities", false) }
        }
        val doc = factory.newDocumentBuilder().parse(InputSource(StringReader(xml.trimStart('\uFEFF', ' ', '\n', '\r'))))
        val channelNodes = doc.getElementsByTagName("channel")
        if (channelNodes.length == 0) error("Flux RSS invalide : balise <channel> absente")
        val channel = channelNodes.item(0) as Element

        val feedTitle = childText(channel, "title").ifBlank { "Podcast sans titre" }
        val feedAuthor = childText(channel, "itunes:author")
            .ifBlank { childText(channel, "managingEditor") }
            .ifBlank { "Auteur non précisé" }
        val feedDesc = stripHtml(childText(channel, "description"))
        val feedLang = childText(channel, "language").lowercase().take(2).ifBlank { defaultLanguage }
        val feedCover = childAttr(channel, "itunes:image", "href")
            .ifBlank { nestedChildText(channel, "image", "url") }
        val feedCopyright = childText(channel, "copyright").ifBlank { "Flux RSS officiel — droits selon l'éditeur" }
        val feedId = "rss_${sha256Short(rssUrl)}"

        val feed = PodcastFeedEntity(
            id = feedId,
            title = feedTitle,
            author = feedAuthor,
            description = feedDesc,
            rssUrl = rssUrl,
            coverUrl = if (validateHttpsAudioOrFeedUrl(feedCover).isSuccess) feedCover else "",
            category = defaultCategory,
            language = feedLang,
            license = feedCopyright,
            provenance = "Flux RSS · $feedTitle",
            isKidsSafe = isKidsSafe,
            isCustom = true,
            lastSyncedAt = System.currentTimeMillis(),
        )

        val items = channel.getElementsByTagName("item")
        val episodes = mutableListOf<PodcastEpisodeEntity>()
        for (i in 0 until items.length) {
            val item = items.item(i) as? Element ?: continue
            val audioUrl = childAttr(item, "enclosure", "url").trim()
            if (validateHttpsAudioOrFeedUrl(audioUrl).isFailure) continue

            val title = childText(item, "title").ifBlank { "Épisode ${i + 1}" }
            val desc = stripHtml(childText(item, "content:encoded").ifBlank { childText(item, "description") })
            val author = childText(item, "itunes:author").ifBlank { feedAuthor }
            val pubDate = childText(item, "pubDate")
            val durationSec = parseDurationSeconds(childText(item, "itunes:duration"))
            val cover = childAttr(item, "itunes:image", "href")
                .takeIf { validateHttpsAudioOrFeedUrl(it).isSuccess } ?: feed.coverUrl
            val transcriptUrl = childAttr(item, "podcast:transcript", "url")
                .takeIf { validateHttpsAudioOrFeedUrl(it).isSuccess }.orEmpty()
            val guid = childText(item, "guid").ifBlank { audioUrl }
            val epId = "ep_${sha256Short("$feedId|$guid")}"

            episodes.add(
                PodcastEpisodeEntity(
                    id = epId,
                    feedId = feedId,
                    title = title,
                    description = desc.take(2000),
                    author = author,
                    category = defaultCategory,
                    contentKind = contentKind,
                    language = feedLang,
                    audioUrl = audioUrl,
                    coverUrl = cover,
                    durationSec = durationSec,
                    publishedAt = pubDate,
                    transcriptUrl = transcriptUrl,
                    license = feedCopyright,
                    provenance = "Flux RSS · $feedTitle",
                    isKidsSafe = isKidsSafe,
                )
            )
        }
        ParsedPodcastFeed(feed = feed, episodes = episodes)
    }

    suspend fun fetchAndParseFeed(
        rssUrl: String,
        category: String,
        language: String,
        isKidsSafe: Boolean,
        contentKind: String,
    ): Result<ParsedPodcastFeed> = withContext(Dispatchers.IO) {
        val validUrl = validateHttpsAudioOrFeedUrl(rssUrl).getOrElse { return@withContext Result.failure(it) }
        runCatching {
            val body = httpGetText(validUrl)
            parseRssXml(body, validUrl, category, language, isKidsSafe, contentKind).getOrThrow()
        }
    }

    /**
     * Queries the official public Internet Archive search API (no scraping).
     */
    suspend fun searchArchiveAudio(query: String, rows: Int = 20): Result<List<ArchiveAudioItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val safeQ = "$query AND mediatype:(audio)"
            val encoded = URLEncoder.encode(safeQ, "UTF-8")
            val apiUrl = "https://archive.org/advancedsearch.php?q=$encoded" +
                "&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=description&fl[]=language&fl[]=licenseurl" +
                "&rows=${rows.coerceIn(1, 40)}&output=json"
            val json = JSONObject(httpGetText(apiUrl))
            val docs = json.optJSONObject("response")?.optJSONArray("docs") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until docs.length()) {
                    val d = docs.optJSONObject(i) ?: continue
                    val id = d.optString("identifier").trim()
                    if (id.isBlank()) continue
                    val title = d.optString("title").ifBlank { id }
                    val creator = d.optString("creator").ifBlank {
                        d.optJSONArray("creator")?.optString(0).orEmpty()
                    }.ifBlank { "Auteur non précisé" }
                    val desc = stripHtml(d.optString("description")).take(400)
                    val lang = d.optString("language").lowercase().take(2).ifBlank { "ar" }
                    val licenseUrl = d.optString("licenseurl").ifBlank { "Voir licence sur archive.org" }
                    add(
                        ArchiveAudioItem(
                            identifier = id,
                            title = title,
                            creator = creator,
                            description = desc,
                            language = lang,
                            licenseUrl = licenseUrl,
                            coverUrl = "https://archive.org/services/img/$id",
                            detailsUrl = "https://archive.org/details/$id",
                        )
                    )
                }
            }
        }
    }

    /**
     * Loads real downloadable MP3 episodes from a public Internet Archive audio collection.
     */
    suspend fun fetchArchiveItemEpisodes(
        item: ArchiveAudioItem,
        category: String = "stories_prophets",
        contentKind: String = "documented",
        isKidsSafe: Boolean = false,
    ): Result<ParsedPodcastFeed> = withContext(Dispatchers.IO) {
        runCatching {
            val metaUrl = "https://archive.org/metadata/${URLEncoder.encode(item.identifier, "UTF-8")}"
            val json = JSONObject(httpGetText(metaUrl))
            val files = json.optJSONArray("files") ?: error("Aucun fichier audio trouvé sur Archive.org")
            val feedId = "ia_${item.identifier}"
            val feed = PodcastFeedEntity(
                id = feedId,
                title = item.title,
                author = item.creator,
                description = item.description,
                rssUrl = item.detailsUrl,
                coverUrl = item.coverUrl,
                category = category,
                language = item.language,
                license = item.licenseUrl,
                provenance = "Internet Archive · ${item.identifier}",
                isKidsSafe = isKidsSafe,
                isCustom = false,
                lastSyncedAt = System.currentTimeMillis(),
            )
            val episodes = mutableListOf<PodcastEpisodeEntity>()
            for (i in 0 until files.length()) {
                val f = files.optJSONObject(i) ?: continue
                val name = f.optString("name")
                if (!name.endsWith(".mp3", ignoreCase = true) && !name.endsWith(".m4a", ignoreCase = true)) continue
                val encodedName = name.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
                val audioUrl = "https://archive.org/download/${item.identifier}/$encodedName"
                val epTitle = f.optString("title").ifBlank { name.substringAfterLast('/').substringBeforeLast('.') }
                val lenSec = parseDurationSeconds(f.optString("length"))
                episodes.add(
                    PodcastEpisodeEntity(
                        id = "ep_${sha256Short("$feedId|$name")}",
                        feedId = feedId,
                        title = epTitle,
                        description = item.description,
                        author = item.creator,
                        category = category,
                        contentKind = contentKind,
                        language = item.language,
                        audioUrl = audioUrl,
                        coverUrl = item.coverUrl,
                        durationSec = lenSec,
                        license = item.licenseUrl,
                        provenance = "Internet Archive · ${item.identifier}",
                        isKidsSafe = isKidsSafe,
                    )
                )
            }
            if (episodes.isEmpty()) error("Aucun fichier MP3/M4A public disponible dans cette collection.")
            ParsedPodcastFeed(feed = feed, episodes = episodes.take(150))
        }
    }

    /** Parses real SRT or WebVTT transcripts into timestamped cues. */
    fun parseSrtOrVtt(raw: String): List<TranscriptCue> {
        val cues = mutableListOf<TranscriptCue>()
        val blocks = raw.replace("\r\n", "\n").trim().split(Regex("\n\n+"))
        val tsRegex = Regex("""(\d{1,2}:)?\d{2}:\d{2}[,.]\d{3}\s*-->\s*(\d{1,2}:)?\d{2}:\d{2}[,.]\d{3}""")
        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotBlank() && it != "WEBVTT" }
            val tsLineIdx = lines.indexOfFirst { tsRegex.containsMatchIn(it) }
            if (tsLineIdx < 0) continue
            val parts = lines[tsLineIdx].split("-->")
            if (parts.size != 2) continue
            val startMs = parseTimestampMs(parts[0].trim())
            val endMs = parseTimestampMs(parts[1].trim().substringBefore(' '))
            val text = lines.drop(tsLineIdx + 1).joinToString(" ").trim()
            if (text.isNotBlank()) cues.add(TranscriptCue(startMs, endMs, text))
        }
        return cues
    }

    fun parseDurationSeconds(raw: String): Int {
        val clean = raw.trim()
        if (clean.isBlank()) return 0
        if (clean.contains(":")) {
            val parts = clean.split(":").mapNotNull { it.trim().toIntOrNull() }
            return when (parts.size) {
                3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
                2 -> parts[0] * 60 + parts[1]
                else -> 0
            }
        }
        return clean.toDoubleOrNull()?.toInt()?.coerceAtLeast(0) ?: 0
    }

    private fun parseTimestampMs(ts: String): Long {
        val norm = ts.replace(',', '.')
        val parts = norm.split(":")
        return runCatching {
            when (parts.size) {
                3 -> {
                    val h = parts[0].toLong()
                    val m = parts[1].toLong()
                    val s = parts[2].toDouble()
                    ((h * 3600 + m * 60) * 1000L) + (s * 1000.0).toLong()
                }
                2 -> {
                    val m = parts[0].toLong()
                    val s = parts[1].toDouble()
                    (m * 60 * 1000L) + (s * 1000.0).toLong()
                }
                else -> 0L
            }
        }.getOrDefault(0L)
    }

    private fun httpGetText(urlStr: String): String {
        var currentUrl = validateHttpsAudioOrFeedUrl(urlStr).getOrThrow()
        for (hop in 0..MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", "Bismillah-Android/1.0 (Podcast RSS Reader)")
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")?.trim().orEmpty()
                    if (location.isBlank()) error("Redirection HTTP sans destination ($code)")
                    val resolved = URI(currentUrl).resolve(location).toString()
                    currentUrl = validateHttpsAudioOrFeedUrl(resolved).getOrThrow()
                    continue
                }
                if (code !in 200..299) error("Erreur HTTP $code")
                conn.inputStream.use { input ->
                    val buf = ByteArray(16 * 1024)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0L
                    var read: Int
                    while (input.read(buf).also { read = it } != -1) {
                        total += read
                        if (total > MAX_HTTP_BODY_BYTES) {
                            error("Réponse RSS/JSON trop volumineuse (> 5 Mo).")
                        }
                        out.write(buf, 0, read)
                    }
                    return out.toString(Charsets.UTF_8.name())
                }
            } finally {
                conn.disconnect()
            }
        }
        error("Trop de redirections HTTP (> $MAX_REDIRECTS)")
    }

    private fun childText(parent: Element, tagName: String): String {
        val children = parent.childNodes
        for (i in 0 until children.length) {
            val n = children.item(i)
            if (n.nodeType == Node.ELEMENT_NODE && n.nodeName.equals(tagName, ignoreCase = true)) {
                return n.textContent.orEmpty().trim()
            }
        }
        return ""
    }

    private fun nestedChildText(parent: Element, parentTag: String, childTag: String): String {
        val children = parent.childNodes
        for (i in 0 until children.length) {
            val n = children.item(i)
            if (n.nodeType == Node.ELEMENT_NODE && n.nodeName.equals(parentTag, ignoreCase = true)) {
                return childText(n as Element, childTag)
            }
        }
        return ""
    }

    private fun childAttr(parent: Element, tagName: String, attr: String): String {
        val children = parent.childNodes
        for (i in 0 until children.length) {
            val n = children.item(i)
            if (n.nodeType == Node.ELEMENT_NODE && n.nodeName.equals(tagName, ignoreCase = true)) {
                return (n as Element).getAttribute(attr).orEmpty().trim()
            }
        }
        return ""
    }

    fun stripHtml(input: String): String =
        input.replace(Regex("<[^>]+>"), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun sha256Short(s: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(16)
}
