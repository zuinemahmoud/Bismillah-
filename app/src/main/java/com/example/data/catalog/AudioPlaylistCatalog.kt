package com.example.data.catalog

import com.example.i18n.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AudioPlaylist(
    val id: String,
    val name: String,
    val surahs: List<Int>,
    val createdAtMs: Long = 0L,
)

data class PresetAudioPlaylist(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val surahs: List<Int>,
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
    }
}

/**
 * LOT 7 — Pure offline JSON codec for user Quran audio playlists + listening resume helpers.
 * Safe against corrupt/malformed JSON and bounded to preserve memory on 4 GB RAM devices.
 */
object AudioPlaylistCodec {
    const val MAX_PLAYLISTS = 30
    const val MAX_NAME_LENGTH = 60

    val presets: List<PresetAudioPlaylist> = listOf(
        PresetAudioPlaylist(
            id = "preset_kahf",
            titleAr = "سورة الكهف",
            titleFr = "Sourate Al-Kahf",
            titleEn = "Surah Al-Kahf",
            titleEs = "Sura Al-Kahf",
            surahs = listOf(18),
        ),
        PresetAudioPlaylist(
            id = "preset_muawwidhat",
            titleAr = "الإخلاص والمعوذتان",
            titleFr = "Al-Ikhlâs & Protectrices",
            titleEn = "Al-Ikhlas & Mu'awwidhat",
            titleEs = "Al-Ijlás y protectoras",
            surahs = listOf(112, 113, 114),
        ),
        PresetAudioPlaylist(
            id = "preset_short",
            titleAr = "قصار السور (٩٣–١١٤)",
            titleFr = "Courtes sourates (93–114)",
            titleEn = "Short surahs (93–114)",
            titleEs = "Suras cortas (93–114)",
            surahs = (93..114).toList(),
        ),
        PresetAudioPlaylist(
            id = "preset_selected_night",
            titleAr = "الملك والسجدة",
            titleFr = "Al-Mulk & As-Sajda",
            titleEn = "Al-Mulk & As-Sajdah",
            titleEs = "Al-Mulk y As-Sajda",
            surahs = listOf(67, 32),
        ),
    )

    fun normalizeSurahs(raw: List<Int>): List<Int> =
        raw.filter { it in 1..114 }.distinct().take(114)

    fun decode(rawJson: String): List<AudioPlaylist> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val name = o.optString("name").trim().take(MAX_NAME_LENGTH)
                    if (id.isBlank() || name.isBlank()) continue
                    val sArr = o.optJSONArray("surahs")
                    val surahs = buildList {
                        if (sArr != null) {
                            for (j in 0 until sArr.length()) {
                                val n = sArr.optInt(j, -1)
                                if (n in 1..114) add(n)
                            }
                        }
                    }
                    add(
                        AudioPlaylist(
                            id = id,
                            name = name,
                            surahs = normalizeSurahs(surahs),
                            createdAtMs = o.optLong("createdAtMs", 0L),
                        )
                    )
                }
            }.take(MAX_PLAYLISTS)
        }.getOrDefault(emptyList())
    }

    fun encode(playlists: List<AudioPlaylist>): String {
        val arr = JSONArray()
        playlists.take(MAX_PLAYLISTS).forEach { pl ->
            arr.put(
                JSONObject().apply {
                    put("id", pl.id)
                    put("name", pl.name.trim().take(MAX_NAME_LENGTH))
                    put("createdAtMs", pl.createdAtMs)
                    val sArr = JSONArray()
                    normalizeSurahs(pl.surahs).forEach { sArr.put(it) }
                    put("surahs", sArr)
                }
            )
        }
        return arr.toString()
    }

    fun createPlaylist(
        rawJson: String,
        name: String,
        initialSurahs: List<Int> = emptyList(),
        nowMs: Long = System.currentTimeMillis(),
        idOverride: String? = null,
    ): String {
        val cleanedName = name.trim().take(MAX_NAME_LENGTH)
        if (cleanedName.isBlank()) return rawJson
        val existing = decode(rawJson)
        if (existing.size >= MAX_PLAYLISTS) return encode(existing)
        val newItem = AudioPlaylist(
            id = idOverride ?: "pl_${UUID.randomUUID().toString().take(8)}",
            name = cleanedName,
            surahs = normalizeSurahs(initialSurahs),
            createdAtMs = nowMs,
        )
        return encode(listOf(newItem) + existing)
    }

    fun deletePlaylist(rawJson: String, playlistId: String): String =
        encode(decode(rawJson).filterNot { it.id == playlistId })

    fun toggleSurah(rawJson: String, playlistId: String, surahNumber: Int): String {
        if (surahNumber !in 1..114) return rawJson
        val updated = decode(rawJson).map { pl ->
            if (pl.id != playlistId) pl
            else if (surahNumber in pl.surahs) pl.copy(surahs = pl.surahs - surahNumber)
            else pl.copy(surahs = normalizeSurahs(pl.surahs + surahNumber))
        }
        return encode(updated)
    }

    fun formatPosition(positionMs: Long): String {
        val totalSec = (positionMs.coerceAtLeast(0L) / 1000L)
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return if (h > 0L) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }
}
