package com.example.data.catalog

import org.json.JSONObject

data class HadithSanadMatn(
    val sanad: String,
    val matn: String,
    val isHeuristicSplit: Boolean,
)

/**
 * LOT 9 — Study helpers for Hadith collections:
 * - Indicative Sanad / Matn visual separation (clearly labeled heuristic, never presented as certified isnad criticism).
 * - Opening narrator hint extracted directly from text without inventing biographies.
 * - Safe JSON codec for persistent personal Hadith notes.
 */
object HadithStudyHelper {

    const val MAX_NOTES = 200
    const val MAX_NOTE_LENGTH = 1500

    private val arabicMatnMarkers = listOf(
        "قَالَ رَسُولُ اللَّهِ",
        "قال رسول الله",
        "سَمِعْتُ رَسُولَ اللَّهِ",
        "سمعت رسول الله",
        "أَنَّ رَسُولَ اللَّهِ",
        "أن رسول الله",
        "أَنَّ النَّبِيَّ",
        "أن النبي",
        "عَنِ النَّبِيِّ",
        "عن النبي",
    )

    private val latinMatnMarkers = listOf(
        "The Messenger of Allah",
        "Allah's Messenger",
        "The Prophet (",
        "The Prophet said",
        "Le Messager d'Allah",
        "Le Prophète (",
        "Le Prophète a dit",
        "El Mensajero de Allah",
        "El Profeta (",
    )

    fun splitSanadMatn(rawText: String, isArabic: Boolean): HadithSanadMatn {
        val text = rawText.trim()
        if (text.length < 40) return HadithSanadMatn("", text, false)

        val markers = if (isArabic) arabicMatnMarkers else latinMatnMarkers
        var bestIdx = -1
        for (marker in markers) {
            val idx = text.indexOf(marker, ignoreCase = !isArabic)
            if (idx in 6 until (text.length - 12)) {
                if (bestIdx == -1 || idx < bestIdx) bestIdx = idx
            }
        }
        return if (bestIdx > 0) {
            val sanadPart = text.substring(0, bestIdx).trim().trimEnd(':', '،', ',')
            val matnPart = text.substring(bestIdx).trim()
            if (sanadPart.isNotEmpty() && matnPart.isNotEmpty()) {
                HadithSanadMatn(sanad = sanadPart, matn = matnPart, isHeuristicSplit = true)
            } else {
                HadithSanadMatn("", text, false)
            }
        } else {
            HadithSanadMatn("", text, false)
        }
    }

    fun extractNarratorHint(sanad: String, isArabic: Boolean): String {
        val s = sanad.trim()
        if (s.isBlank()) return ""
        return if (isArabic) {
            val idx = s.lastIndexOf("عَنْ ").takeIf { it >= 0 } ?: s.lastIndexOf("عن ")
            if (idx >= 0) {
                s.substring(idx).trim().take(70).trimEnd('،', ',')
            } else {
                s.take(60)
            }
        } else {
            val narrMatch = Regex(
                "(?:Narrated|Rapporté par|Narrado por)\\s+([^:;.,]{2,55})",
                RegexOption.IGNORE_CASE
            ).find(s)
            narrMatch?.groupValues?.getOrNull(1)?.trim() ?: s.take(60)
        }
    }

    fun decodeNotes(rawJson: String): Map<String, String> {
        if (rawJson.isBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(rawJson)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next().trim()
                    val value = obj.optString(key, "").trim()
                    if (key.isNotEmpty() && value.isNotEmpty() && size < MAX_NOTES) {
                        put(key, value.take(MAX_NOTE_LENGTH))
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun encodeNotes(notes: Map<String, String>): String {
        val obj = JSONObject()
        notes.entries
            .filter { it.key.isNotBlank() && it.value.isNotBlank() }
            .take(MAX_NOTES)
            .forEach { (k, v) -> obj.put(k.trim(), v.trim().take(MAX_NOTE_LENGTH)) }
        return if (obj.length() == 0) "" else obj.toString()
    }

    fun upsertNote(rawJson: String, hadithKey: String, noteText: String): String {
        val key = hadithKey.trim()
        if (key.isEmpty()) return rawJson
        val map = decodeNotes(rawJson).toMutableMap()
        val clean = noteText.trim().take(MAX_NOTE_LENGTH)
        if (clean.isEmpty()) {
            map.remove(key)
        } else {
            if (!map.containsKey(key) && map.size >= MAX_NOTES) {
                map.keys.firstOrNull()?.let { map.remove(it) }
            }
            map[key] = clean
        }
        return encodeNotes(map)
    }
}
