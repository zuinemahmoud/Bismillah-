package com.example.ai

import java.util.Locale

/**
 * Pure Kotlin multilingual keyword extraction & context budget helper for local Sunni RAG.
 * Prevents dropping meaningful 3-letter Islamic terms (dua, aïd, eid, foi, haj, dîn)
 * while removing noisy stopwords and capping excerpt/context size for lower latency & token usage.
 */
object AiRagQueryHelper {

    const val MAX_KEYWORDS = 6
    const val MAX_EXCERPT_CHARS = 380
    const val MAX_TOTAL_CONTEXT_CHARS = 3_200

    private val SPLIT_REGEX = Regex("[\\s,.;:?!؟،؛'’\"()\\[\\]{}/\\\\]+")

    private val STOPWORDS: Set<String> = setOf(
        // French
        "les", "des", "une", "est", "sont", "que", "qui", "quoi", "pour", "dans",
        "sur", "par", "avec", "sans", "plus", "tout", "tous", "cette", "cet", "ces",
        "mon", "ton", "son", "nos", "vos", "leur", "aux", "comment", "estce", "peut",
        // English
        "the", "and", "for", "are", "but", "not", "you", "all", "can", "had",
        "her", "was", "one", "our", "out", "what", "when", "who", "how", "why",
        "with", "from", "that", "this", "have", "about",
        // Spanish
        "los", "las", "una", "uno", "del", "por", "para", "con", "sin", "como",
        "qué", "que", "cual", "sus", "este", "esta", "eso", "mas", "muy",
        // Arabic
        "في", "من", "على", "إلى", "عن", "مع", "هل", "ما", "ماذا", "كيف", "متى", "أين", "هذا", "هذه", "ذلك", "هو", "هي",
    )

    fun extractKeywords(query: String): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val lower = trimmed.lowercase(Locale.ROOT)
        return lower
            .split(SPLIT_REGEX)
            .map { it.trim() }
            .filter { token ->
                val isArabic = token.any { it in '\u0600'..'\u06FF' }
                val minLen = if (isArabic) 2 else 3
                token.length >= minLen && token !in STOPWORDS
            }
            .distinct()
            .take(MAX_KEYWORDS)
    }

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
