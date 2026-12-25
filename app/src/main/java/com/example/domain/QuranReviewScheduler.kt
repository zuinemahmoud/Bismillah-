package com.example.domain

import org.json.JSONArray
import org.json.JSONObject

enum class HifzMasteryLevel(
    val key: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
) {
    LEARNING("learning", "قيد الحفظ", "En cours d'apprentissage", "Learning"),
    REVIEWING("reviewing", "قيد المراجعة", "En révision", "Reviewing"),
    MASTERED("mastered", "مُتقَن", "Consolidé", "Mastered");

    fun label(lang: String): String = when (lang) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            LEARNING -> "En aprendizaje"
            REVIEWING -> "En repaso"
            MASTERED -> "Consolidado"
        }
        else -> labelFr
    }

    companion object {
        fun fromKey(key: String): HifzMasteryLevel = entries.find { it.key == key } ?: LEARNING
    }
}

enum class ReviewQuality(val key: String, val labelAr: String, val labelFr: String, val labelEn: String) {
    HARD("hard", "يحتاج تكرارًا", "À revoir vite", "Needs practice"),
    GOOD("good", "جيد", "Bien", "Good"),
    EASY("easy", "سهل وثابت", "Solide", "Solid");

    fun label(lang: String): String = when (lang) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            HARD -> "Requiere práctica"
            GOOD -> "Bien"
            EASY -> "Firme"
        }
        else -> labelFr
    }
}

data class HifzReviewEntry(
    val key: String, // e.g. "surah:1:1-7" or "page:1"
    val surah: Int,
    val ayahStart: Int,
    val ayahEnd: Int,
    val titleAr: String,
    val titleLatin: String,
    val mastery: HifzMasteryLevel = HifzMasteryLevel.LEARNING,
    val intervalStep: Int = 0, // index into INTERVAL_DAYS
    val reviewCount: Int = 0,
    val lastReviewedMs: Long = 0L,
    val nextReviewMs: Long = 0L,
    val hasRecording: Boolean = false,
)

/**
 * Pure, deterministic spaced-repetition scheduler for Quran memorization (Hifz).
 * Intervals follow a calm, encouraging cycle: J+1, J+3, J+7, J+14, J+30.
 * Never conflates passive reading with memorization and never emits guilt scores.
 */
object QuranReviewScheduler {

    val INTERVAL_DAYS: List<Int> = listOf(1, 3, 7, 14, 30)
    private const val DAY_MS = 86_400_000L

    fun scheduleNext(
        entry: HifzReviewEntry,
        quality: ReviewQuality,
        nowMs: Long = System.currentTimeMillis(),
    ): HifzReviewEntry {
        val nextStep = when (quality) {
            ReviewQuality.HARD -> (entry.intervalStep - 1).coerceAtLeast(0)
            ReviewQuality.GOOD -> (entry.intervalStep + 1).coerceAtMost(INTERVAL_DAYS.lastIndex)
            ReviewQuality.EASY -> (entry.intervalStep + 2).coerceAtMost(INTERVAL_DAYS.lastIndex)
        }
        val days = when (quality) {
            ReviewQuality.HARD -> 1
            ReviewQuality.GOOD -> INTERVAL_DAYS[entry.intervalStep.coerceIn(0, INTERVAL_DAYS.lastIndex)]
            ReviewQuality.EASY -> INTERVAL_DAYS[nextStep]
        }
        val newMastery = when {
            quality == ReviewQuality.HARD -> HifzMasteryLevel.LEARNING
            nextStep >= INTERVAL_DAYS.lastIndex && entry.reviewCount + 1 >= 3 -> HifzMasteryLevel.MASTERED
            else -> HifzMasteryLevel.REVIEWING
        }
        return entry.copy(
            mastery = newMastery,
            intervalStep = nextStep,
            reviewCount = entry.reviewCount + 1,
            lastReviewedMs = nowMs,
            nextReviewMs = nowMs + days * DAY_MS,
        )
    }

    fun isDue(entry: HifzReviewEntry, nowMs: Long = System.currentTimeMillis()): Boolean =
        entry.nextReviewMs <= nowMs

    fun dueEntries(entries: List<HifzReviewEntry>, nowMs: Long = System.currentTimeMillis()): List<HifzReviewEntry> =
        entries.filter { isDue(it, nowMs) }.sortedBy { it.nextReviewMs }

    fun encode(entries: List<HifzReviewEntry>): String {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("key", e.key)
                    put("surah", e.surah)
                    put("ayahStart", e.ayahStart)
                    put("ayahEnd", e.ayahEnd)
                    put("titleAr", e.titleAr)
                    put("titleLatin", e.titleLatin)
                    put("mastery", e.mastery.key)
                    put("intervalStep", e.intervalStep)
                    put("reviewCount", e.reviewCount)
                    put("lastReviewedMs", e.lastReviewedMs)
                    put("nextReviewMs", e.nextReviewMs)
                    put("hasRecording", e.hasRecording)
                }
            )
        }
        return arr.toString()
    }

    fun decode(rawJson: String): List<HifzReviewEntry> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val key = o.optString("key").trim()
                    if (key.isEmpty()) continue
                    add(
                        HifzReviewEntry(
                            key = key,
                            surah = o.optInt("surah", 1).coerceIn(1, 114),
                            ayahStart = o.optInt("ayahStart", 1).coerceAtLeast(1),
                            ayahEnd = o.optInt("ayahEnd", 1).coerceAtLeast(1),
                            titleAr = o.optString("titleAr", ""),
                            titleLatin = o.optString("titleLatin", ""),
                            mastery = HifzMasteryLevel.fromKey(o.optString("mastery", "learning")),
                            intervalStep = o.optInt("intervalStep", 0).coerceIn(0, INTERVAL_DAYS.lastIndex),
                            reviewCount = o.optInt("reviewCount", 0).coerceAtLeast(0),
                            lastReviewedMs = o.optLong("lastReviewedMs", 0L),
                            nextReviewMs = o.optLong("nextReviewMs", 0L),
                            hasRecording = o.optBoolean("hasRecording", false),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Pedagogical masking helper for guided Hifz (never alters stored Quranic text).
     */
    fun maskArabicVerse(text: String, mode: HifzMaskMode, revealed: Boolean = false): String {
        if (revealed || mode == HifzMaskMode.VISIBLE) return text
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return text
        return when (mode) {
            HifzMaskMode.VISIBLE -> text
            HifzMaskMode.FIRST_WORDS -> words.mapIndexed { idx, w -> if (idx < 2) w else "ـ ـ ـ" }.joinToString(" ")
            HifzMaskMode.ALTERNATE_WORDS -> words.mapIndexed { idx, w -> if (idx % 2 == 0) w else "ـ ـ ـ" }.joinToString(" ")
            HifzMaskMode.FIRST_AND_LAST -> words.mapIndexed { idx, w ->
                if (idx == 0 || idx == words.lastIndex) w else "ـ ـ ـ"
            }.joinToString(" ")
            HifzMaskMode.HIDDEN -> words.joinToString(" ") { "ـ ـ ـ" }
        }
    }
}

enum class HifzMaskMode(val key: String, val labelAr: String, val labelFr: String, val labelEn: String) {
    VISIBLE("visible", "ظاهر بالكامل", "Texte complet", "Full text"),
    FIRST_WORDS("first_words", "بداية الآية فقط", "Début du verset", "Start only"),
    ALTERNATE_WORDS("alternate", "كلمة بكلمة", "1 mot sur 2", "Every 2nd word"),
    FIRST_AND_LAST("ends", "البداية والنهاية", "Début & fin", "First & last"),
    HIDDEN("hidden", "مخفي بالكامل", "Totalement masqué", "Fully hidden");

    fun label(lang: String): String = when (lang) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            VISIBLE -> "Texto completo"
            FIRST_WORDS -> "Inicio de aleya"
            ALTERNATE_WORDS -> "1 palabra de cada 2"
            FIRST_AND_LAST -> "Inicio y fin"
            HIDDEN -> "Oculto"
        }
        else -> labelFr
    }
}
