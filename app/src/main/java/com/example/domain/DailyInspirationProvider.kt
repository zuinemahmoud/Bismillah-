package com.example.domain

import com.example.data.catalog.EditorialTag
import com.example.data.catalog.EncyclopediaHistoryData
import com.example.data.catalog.EncyclopediaProphetsData
import com.example.data.catalog.IslamicCatalog
import com.example.i18n.AppLanguage
import kotlin.random.Random

enum class InspirationKind {
    HADITH,
    SIRA_DATE,
    PROPHET_STORY,
}

data class DailyInspirationCard(
    val id: String,
    val kind: InspirationKind,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val bodyAr: String,
    val bodyFr: String,
    val bodyEn: String,
    val bodyEs: String,
    val referenceAr: String,
    val referenceLatin: String,
    val authenticityAr: String,
    val authenticityLatin: String,
    val isHijriDateMatch: Boolean = false,
    val quranTarget: Pair<Int, Int>? = null,
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
    }

    fun body(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> bodyAr
        AppLanguage.FR -> bodyFr
        AppLanguage.EN -> bodyEn
        AppLanguage.ES -> bodyEs
    }

    fun reference(lang: AppLanguage): String = if (lang == AppLanguage.AR) referenceAr else referenceLatin
    fun authenticity(lang: AppLanguage): String = if (lang == AppLanguage.AR) authenticityAr else authenticityLatin

    fun kindBadge(lang: AppLanguage): String = when (kind) {
        InspirationKind.HADITH -> when (lang) {
            AppLanguage.AR -> "حديث نبوي"
            AppLanguage.FR -> "Hadith"
            AppLanguage.EN -> "Hadith"
            AppLanguage.ES -> "Hadiz"
        }
        InspirationKind.SIRA_DATE -> when (lang) {
            AppLanguage.AR -> if (isHijriDateMatch) "السيرة · هذا الشهر الهجري" else "من السيرة النبوية"
            AppLanguage.FR -> if (isHijriDateMatch) "Sîra · mois hégirien actuel" else "Repère de la Sîra"
            AppLanguage.EN -> if (isHijriDateMatch) "Sira · current Hijri month" else "Sira landmark"
            AppLanguage.ES -> if (isHijriDateMatch) "Sira · mes hiyri actual" else "Hito de la Sira"
        }
        InspirationKind.PROPHET_STORY -> when (lang) {
            AppLanguage.AR -> "قصص الأنبياء"
            AppLanguage.FR -> "Récit coranique"
            AppLanguage.EN -> "Quranic story"
            AppLanguage.ES -> "Relato coránico"
        }
    }
}

/**
 * Curated rotating content provider for Mode Normal.
 * Strictly reuses ONLY existing verified catalogs (IslamicCatalog.hadiths,
 * EncyclopediaHistoryData, and EncyclopediaProphetsData).
 * Never invents or rephrases verses, hadiths, or uncertain calendar dates.
 */
object DailyInspirationProvider {

    private val battleHijriMonthDay: Map<String, Pair<Int, Int?>> = mapOf(
        "badr" to (9 to 17),
        "fath_makkah" to (9 to null), // exact day differs across reports; match month 9 honestly
        "uhud" to (10 to null),
        "khandaq" to (10 to null),
        "hudaybiyyah" to (11 to null),
    )

    private val timelineHijriMonth: Map<String, Int> = mapOf(
        "sira_hijrah" to 1,
        "sira_birth" to 3,
        "sira_revelation" to 9,
        "sira_farewell" to 12,
    )

    private fun authenticityArForGrade(grade: String): String {
        val g = grade.lowercase()
        return when {
            g.contains("hasan sahih") -> "حسن صحيح"
            g.contains("sahih") -> "صحيح"
            g.contains("hasan") -> "حسن"
            else -> "موثّق"
        }
    }

    private fun authenticityForTag(tag: EditorialTag): Pair<String, String> = when (tag) {
        EditorialTag.CORAN -> "مصدر قرآني" to "Source coranique"
        EditorialTag.HADITH_AUTHENTIFIE -> "حديث صحيح موثّق" to "Hadith authentifié"
        EditorialTag.HADITH_DISCUTE -> "حديث مختلف في صحته" to "Hadith discuté"
        EditorialTag.ESTIMATION_HISTORIQUE -> "تقدير تاريخي موثّق" to "Repère historique (date discutée)"
        EditorialTag.BIOGRAPHIE_HISTORIQUE -> "مصدر سيرة وتاريخ" to "Source historique / Sîra"
        EditorialTag.RECIT_TRADITIONNEL -> "رواية تراثية" to "Récit traditionnel"
        EditorialTag.NON_VERIFIE -> "غير محقق تاريخياً" to "Non établi / inconnu"
    }

    private fun stripLatinForAr(value: String, fallback: String): String {
        val cleaned = value.replace(Regex("[A-Za-z]"), "").replace(Regex("\\s+"), " ").trim()
        return if (cleaned.any { it in '\u0600'..'\u06FF' }) cleaned else fallback
    }

    fun buildPool(hijri: HijriDate): List<DailyInspirationCard> {
        val cards = mutableListOf<DailyInspirationCard>()

        // 1. Verified Hadiths (with collection, number, grading)
        IslamicCatalog.hadiths.forEach { h ->
            cards += DailyInspirationCard(
                id = "hadith_${h.id}",
                kind = InspirationKind.HADITH,
                titleAr = stripLatinForAr(h.collectionAr, "حديث نبوي"),
                titleFr = h.collection,
                titleEn = h.collection,
                titleEs = h.collection,
                bodyAr = h.arabic,
                bodyFr = h.fr,
                bodyEn = h.en,
                bodyEs = h.en,
                referenceAr = stripLatinForAr(
                    "${h.collectionAr} (${h.reference.replace(Regex("[^0-9·\\-]"), " ").replace(Regex("\\s+"), " ").trim()})",
                    h.collectionAr
                ),
                referenceLatin = h.reference,
                authenticityAr = authenticityArForGrade(h.grading),
                authenticityLatin = h.grading,
                isHijriDateMatch = false,
            )
        }

        // 2. Sîra timeline events matched honestly to the Hijri month
        EncyclopediaHistoryData.timelineEvents
            .filter { it.periodId == "sira" }
            .forEach { ev ->
                val matchedMonth = timelineHijriMonth[ev.id]
                val isMonthMatch = matchedMonth != null && matchedMonth == hijri.month
                val (authAr, authLatin) = authenticityForTag(ev.tag)
                val qRef = if (ev.id == "sira_revelation") 96 to 1 else null
                cards += DailyInspirationCard(
                    id = "sira_${ev.id}",
                    kind = InspirationKind.SIRA_DATE,
                    titleAr = ev.title.ar,
                    titleFr = ev.title.fr,
                    titleEn = ev.title.en,
                    titleEs = ev.title.fr,
                    bodyAr = ev.summary.ar,
                    bodyFr = ev.summary.fr,
                    bodyEn = ev.summary.en,
                    bodyEs = ev.summary.fr,
                    referenceAr = stripLatinForAr(ev.dateLabel.ar, "السيرة النبوية"),
                    referenceLatin = "${ev.dateLabel.fr} · ${ev.sources}",
                    authenticityAr = authAr,
                    authenticityLatin = authLatin,
                    isHijriDateMatch = isMonthMatch,
                    quranTarget = qRef,
                )
            }

        // 3. Documented Prophetic Sîra events & treaties (Ramadan, Shawwal, Dhul-Qi'dah)
        EncyclopediaHistoryData.battlesAndEvents
            .filter { it.periodGroup == "prophetic" }
            .forEach { ev ->
                val match = battleHijriMonthDay[ev.id]
                val isDateMatch = match != null && match.first == hijri.month
                val (authAr, authLatin) = authenticityForTag(ev.tag)
                cards += DailyInspirationCard(
                    id = "event_${ev.id}",
                    kind = InspirationKind.SIRA_DATE,
                    titleAr = ev.name.ar,
                    titleFr = ev.name.fr,
                    titleEn = ev.name.en,
                    titleEs = ev.name.fr,
                    bodyAr = ev.overview.ar,
                    bodyFr = ev.overview.fr,
                    bodyEn = ev.overview.en,
                    bodyEs = ev.overview.fr,
                    referenceAr = stripLatinForAr(ev.dateLabel.ar, "السيرة النبوية"),
                    referenceLatin = "${ev.dateLabel.fr} · ${ev.sources}",
                    authenticityAr = authAr,
                    authenticityLatin = authLatin,
                    isHijriDateMatch = isDateMatch,
                )
            }

        // 4. Short verified Quranic prophet stories (strictly reusing EncyclopediaProphetsData)
        EncyclopediaProphetsData.all25QuranicProphets.take(12).forEach { p ->
            val firstRef = p.quranRefs.firstOrNull()
            val qTarget = if (firstRef != null) firstRef.surah to firstRef.ayah else null
            val refTextLatin = if (firstRef != null) "Coran ${firstRef.label}" else p.sources
            val refTextAr = if (firstRef != null) "القرآن الكريم (${firstRef.surah}:${firstRef.ayah})" else "القرآن الكريم"
            cards += DailyInspirationCard(
                id = "prophet_${p.id}",
                kind = InspirationKind.PROPHET_STORY,
                titleAr = "قصة نبي الله ${p.nameAr}",
                titleFr = "Prophète ${p.nameFr}",
                titleEn = "Prophet ${p.nameEn}",
                titleEs = "Profeta ${p.nameFr}",
                bodyAr = p.mission.ar,
                bodyFr = p.mission.fr,
                bodyEn = p.mission.en,
                bodyEs = p.mission.fr,
                referenceAr = refTextAr,
                referenceLatin = "$refTextLatin · ${p.sources}",
                authenticityAr = "مصدر قرآني",
                authenticityLatin = "Source coranique",
                isHijriDateMatch = false,
                quranTarget = qTarget,
            )
        }

        return cards
    }

    /** Returns only verified Sîra events tied to the current Hijri month (if any). */
    fun siraEventsForHijriMonth(hijri: HijriDate): List<DailyInspirationCard> =
        buildPool(hijri).filter { it.kind == InspirationKind.SIRA_DATE && it.isHijriDateMatch }

    /** Picks an initial card favoring a Hijri-month Sîra event when available, otherwise deterministic daily pick. */
    fun pickInitial(pool: List<DailyInspirationCard>, daySeed: Int): DailyInspirationCard? {
        if (pool.isEmpty()) return null
        val matched = pool.filter { it.isHijriDateMatch }
        if (matched.isNotEmpty() && daySeed % 3 == 0) {
            return matched[kotlin.math.abs(daySeed) % matched.size]
        }
        return pool[kotlin.math.abs(daySeed) % pool.size]
    }

    /** Picks a random card different from [currentId] when multiple entries exist. */
    fun pickNextRandom(
        pool: List<DailyInspirationCard>,
        currentId: String?,
        random: Random = Random.Default,
    ): DailyInspirationCard? {
        if (pool.isEmpty()) return null
        if (pool.size == 1) return pool.first()
        val candidates = pool.filter { it.id != currentId }
        return if (candidates.isNotEmpty()) candidates[random.nextInt(candidates.size)] else pool.first()
    }
}
