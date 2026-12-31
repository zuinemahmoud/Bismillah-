package com.example.ai

import java.text.Normalizer
import java.util.Locale

/**
 * Pure Kotlin multilingual keyword extraction, Arabic/Latin search normalization,
 * relevance scoring, chat history sanitization, and context budget helper for local Sunni RAG.
 */
object AiRagQueryHelper {

    const val MAX_KEYWORDS = 6
    const val MAX_EXCERPT_CHARS = 380
    const val MAX_TOTAL_CONTEXT_CHARS = 3_200
    const val DEFAULT_MAX_HISTORY_TURNS = 8
    const val DEFAULT_MAX_TURN_CHARS = 1_200

    private val SPLIT_REGEX = Regex("[\\s,.;:?!؟،؛'’\"()\\[\\]{}/\\\\]+")
    private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val ARABIC_DIACRITICS_REGEX = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")

    private val STOPWORDS: Set<String> = setOf(
        // French
        "les", "des", "une", "est", "sont", "que", "qui", "quoi", "pour", "dans",
        "sur", "par", "avec", "sans", "plus", "tout", "tous", "cette", "cet", "ces",
        "mon", "ton", "son", "nos", "vos", "leur", "aux", "comment", "estce", "peut",
        "quel", "quelle", "quels", "quelles", "entre", "chez",
        // English
        "the", "and", "for", "are", "but", "not", "you", "all", "can", "had",
        "her", "was", "one", "our", "out", "what", "when", "who", "how", "why",
        "with", "from", "that", "this", "have", "about", "which", "does",
        // Spanish
        "los", "las", "una", "uno", "del", "por", "para", "con", "sin", "como",
        "que", "cual", "sus", "este", "esta", "eso", "mas", "muy", "entre",
        // Arabic (pre-normalized forms)
        "في", "من", "علي", "الي", "عن", "مع", "هل", "ما", "ماذا", "كيف", "متي", "اين", "هذا", "هذه", "ذلك", "هو", "هي",
    )

    /**
     * Normalizes multilingual text for matching:
     *  - removes Arabic tashkeel/diacritics & tatweel
     *  - unifies Alef forms (أ إ آ ٱ -> ا), Ta Marbuta (ة -> ه), Alef Maqsura (ى -> ي)
     *  - strips Latin combining accents (é -> e, à -> a) and lowercases
     */
    fun normalizeForSearch(raw: String): String {
        if (raw.isBlank()) return ""
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        val noLatinAccents = COMBINING_MARKS_REGEX.replace(decomposed, "")
        val noArabicMarks = ARABIC_DIACRITICS_REGEX.replace(noLatinAccents, "")
        val sb = StringBuilder(noArabicMarks.length)
        for (ch in noArabicMarks.lowercase(Locale.ROOT)) {
            sb.append(
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                    'ة' -> 'ه'
                    'ى' -> 'ي'
                    'ؤ' -> 'و'
                    'ئ' -> 'ي'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun extractKeywords(query: String): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val noArabicMarks = ARABIC_DIACRITICS_REGEX.replace(trimmed, "")
        val lower = noArabicMarks.lowercase(Locale.ROOT)
        return lower
            .split(SPLIT_REGEX)
            .map { it.trim() }
            .filter { token ->
                val isArabic = token.any { it in '\u0600'..'\u06FF' }
                val minLen = if (isArabic) 2 else 3
                val normToken = normalizeForSearch(token)
                token.length >= minLen && token !in STOPWORDS && normToken !in STOPWORDS
            }
            .distinct()
            .take(MAX_KEYWORDS)
    }

    /**
     * Scores a candidate document against extracted keywords (Arabic & Latin accent/tashkeel-insensitive).
     * Rewards multiple distinct keyword matches and matches in title/topic metadata.
     */
    fun scoreRelevance(
        keywords: List<String>,
        bodyText: String,
        titleText: String = "",
    ): Int {
        if (keywords.isEmpty()) return 0
        val normBody = normalizeForSearch(bodyText)
        val normTitle = normalizeForSearch(titleText)
        var score = 0
        var hits = 0
        for (rawKw in keywords) {
            val kw = normalizeForSearch(rawKw)
            if (kw.isEmpty()) continue
            val inTitle = normTitle.isNotEmpty() && kw in normTitle
            val inBody = kw in normBody
            if (inTitle || inBody) {
                hits++
                score += if (inBody) 10 else 0
                score += if (inTitle) 14 else 0
            }
        }
        if (hits >= 2) {
            score += hits * 6
        }
        return score
    }

    inline fun <T> rankAndTake(
        items: Iterable<T>,
        keywords: List<String>,
        limit: Int,
        crossinline titleSelector: (T) -> String = { "" },
        crossinline bodySelector: (T) -> String,
    ): List<T> {
        if (keywords.isEmpty() || limit <= 0) return emptyList()
        return items
            .mapIndexedNotNull { index, item ->
                val score = scoreRelevance(keywords, bodySelector(item), titleSelector(item))
                if (score > 0) Triple(score, index, item) else null
            }
            .sortedWith(compareByDescending<Triple<Int, Int, T>> { it.first }.thenBy { it.second })
            .take(limit)
            .map { it.third }
    }

    /**
     * Sanitizes chat history before sending to LLM providers:
     *  - removes blank turns
     *  - merges consecutive same-role turns (prevents Gemini 400 alternating-role errors)
     *  - trims oversized prior turns and caps history to [maxTurns]
     *  - avoids repeating a trailing user turn identical to the active [currentUserQuestion]
     */
    fun sanitizeChatHistory(
        history: List<AiChatMessage>,
        currentUserQuestion: String? = null,
        maxTurns: Int = DEFAULT_MAX_HISTORY_TURNS,
        maxTurnChars: Int = DEFAULT_MAX_TURN_CHARS,
    ): List<AiChatMessage> {
        if (history.isEmpty()) return emptyList()
        val nonBlank = history.filter { it.text.isNotBlank() }
        if (nonBlank.isEmpty()) return emptyList()

        val merged = ArrayList<AiChatMessage>(nonBlank.size)
        for (msg in nonBlank) {
            val cleanText = msg.text.trim()
            val prev = merged.lastOrNull()
            if (prev != null && prev.isUser == msg.isUser) {
                val combined = "${prev.text}\n\n$cleanText"
                merged[merged.lastIndex] = prev.copy(text = capTurnText(combined, maxTurnChars))
            } else {
                merged.add(msg.copy(text = capTurnText(cleanText, maxTurnChars)))
            }
        }

        val capped = merged.takeLast(maxTurns.coerceAtLeast(1)).toMutableList()
        val currentTrimmed = currentUserQuestion?.trim()
        if (!currentTrimmed.isNullOrBlank()) {
            val last = capped.lastOrNull()
            if (last != null && last.isUser && last.text.trim() == currentTrimmed) {
                capped.removeAt(capped.lastIndex)
            }
        }
        return capped
    }

    private fun capTurnText(text: String, maxChars: Int): String =
        if (text.length <= maxChars) text else text.take(maxChars - 1).trimEnd() + "…"

    fun compactSnippet(raw: String, maxChars: Int = MAX_EXCERPT_CHARS): String {
        val singleSpace = raw.replace(Regex("\\s+"), " ").trim()
        return if (singleSpace.length <= maxChars) singleSpace else singleSpace.take(maxChars - 1).trimEnd() + "…"
    }

    fun joinWithBudget(lines: List<String>, maxTotalChars: Int = MAX_TOTAL_CONTEXT_CHARS): String {
        if (lines.isEmpty()) return ""
        val sb = StringBuilder()
        for (line in lines) {
            val clean = line.trim()
            if (clean.isEmpty()) continue
            val nextLen = if (sb.isEmpty()) clean.length else sb.length + 1 + clean.length
            if (nextLen > maxTotalChars) {
                val remaining = maxTotalChars - sb.length - (if (sb.isEmpty()) 0 else 1)
                if (remaining > 60) {
                    if (sb.isNotEmpty()) sb.append('\n')
                    sb.append(clean.take(remaining - 1).trimEnd()).append('…')
                }
                break
            }
            if (sb.isNotEmpty()) sb.append('\n')
            sb.append(clean)
        }
        return sb.toString()
    }
}
