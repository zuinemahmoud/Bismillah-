package com.example.data.catalog

import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang

enum class SearchResultType(
    val labelAr: String,
    val labelFr: String,
    val labelEn: String = labelFr,
    val labelEs: String = labelEn,
) {
    QURAN_SURAH("سورة قرآنية", "Sourate", "Surah", "Sura"),
    PROPHET("نبي / رسول", "Prophète", "Prophet", "Profeta"),
    COMPANION("صحابي / صحابية", "Compagnon", "Companion", "Compañero"),
    HISTORY("تاريخ الإسلام", "Histoire", "History", "Historia"),
    BATTLE_EVENT("غزوة / حدث", "Bataille / Événement", "Battle / Event", "Batalla / Evento"),
    LIBRARY_BOOK("كتاب مرجعي", "Livre", "Book", "Libro"),
    DIVINE_NAME("اسم من أسماء الله", "Nom d'Allah", "Name of Allah", "Nombre de Allah"),
    ADHKAR("أذكار وأدعية", "Adhkar / Dua", "Adhkar / Dua", "Adhkar / Súplica"),
    HADITH("حديث شريف", "Hadith (échant.)", "Hadith", "Hadiz"),
    RADIO("إذاعة إسلامية", "Radio", "Radio", "Radio"),
    PODCAST("بودكاست وقصص", "Podcast / Récit", "Podcast / Story", "Podcast / Relato"),
    LEARNING_PATH("مسار تعليمي", "Parcours", "Learning Path", "Ruta");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }

    fun label(langCode: String): String = label(AppLanguage.fromCode(langCode))
}

data class UniversalSearchResult(
    val id: String,
    val type: SearchResultType,
    val titleAr: String,
    val titleFr: String,
    val subtitle: String,
    val reference: String = "",
    val quranSurahRef: Int? = null,
    val quranAyahRef: Int? = null,
)

data class LearningPath(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String = titleEn,
    val level: String, // "Débutant", "Intermédiaire", "Avancé", "Enfants", "Tous niveaux"
    val steps: List<String>,
    val stepsAr: List<String> = emptyList(),
    val stepsEn: List<String> = emptyList(),
    val stepsEs: List<String> = emptyList(),
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
    }

    fun levelLabel(lang: AppLanguage): String = when (level) {
        "Débutant" -> pickLang(lang, "مبتدئ", "Débutant", "Beginner", "Principiante")
        "Intermédiaire" -> pickLang(lang, "متوسط", "Intermédiaire", "Intermediate", "Intermedio")
        "Avancé" -> pickLang(lang, "متقدم", "Avancé", "Advanced", "Avanzado")
        "Enfants" -> pickLang(lang, "للأطفال", "Enfants", "Kids", "Infantil")
        "Tous niveaux" -> pickLang(lang, "جميع المستويات", "Tous niveaux", "All levels", "Todos los niveles")
        else -> level
    }

    fun stepsFor(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.AR -> stepsAr.ifEmpty { steps }
        AppLanguage.EN -> stepsEn.ifEmpty { steps }
        AppLanguage.ES -> stepsEs.ifEmpty { stepsEn.ifEmpty { steps } }
        AppLanguage.FR -> steps
    }
}

data class IntegrityAuditReport(
    val totalProviders: Int,
    val validatedCount: Int,
    val needsVerificationCount: Int,
    val missingUrlProviders: List<String>,
    val prophetsCount: Int,
    val companionsCount: Int,
    val libraryBooksCount: Int,
    val isHealthy: Boolean,
)

/**
 * Moteur de recherche universelle hors ligne (tolérant aux diacritiques arabes / tashkeel,
 * au saut direct Sourate:Verset ex. 2:255 ou ٢:٢٥٥, et strictement sans alphabet latin en mode arabe).
 */
object UniversalLibrarySearch {

    private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val surahAyahRegex = Regex("^(\\d{1,3})\\s*[:/.\\-]\\s*(\\d{1,3})$")

    private data class ScoredResult(
        val score: Int,
        val result: UniversalSearchResult,
    )

    fun normalizeArabic(input: String): String {
        return convertDigits(input, useArabicIndic = false)
            .replace(arabicDiacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .lowercase()
            .trim()
    }

    private fun matchScore(queryNorm: String, vararg fields: String): Int {
        if (queryNorm.isEmpty()) return 0
        var best = 0
        for (field in fields) {
            val f = normalizeArabic(field)
            if (f.isEmpty()) continue
            val s = when {
                f == queryNorm -> 100
                f.startsWith(queryNorm) -> 75
                f.contains(" $queryNorm") -> 55
                f.contains(queryNorm) -> 35
                else -> 0
            }
            if (s > best) best = s
        }
        return best
    }

    private fun localizeBookCategory(cat: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (cat.lowercase()) {
            "hadith" -> "الحديث الشريف"
            "tafsir" -> "التفسير"
            "fiqh" -> "الفقه"
            "aqida" -> "العقيدة"
            "grammar" -> "النحو واللغة"
            "sira_history", "sira" -> "السيرة والتاريخ"
            "spirituality" -> "التزكية والأخلاق"
            else -> "كتاب مرجعي"
        }
        AppLanguage.ES -> when (cat.lowercase()) {
            "hadith" -> "Hadiz"
            "tafsir" -> "Tafsir"
            "fiqh" -> "Fiqh"
            "aqida" -> "Aqida"
            "grammar" -> "Gramática"
            "sira_history", "sira" -> "Sira e historia"
            "spirituality" -> "Espiritualidad"
            else -> cat
        }
        else -> cat
    }

    private fun localizeBookSource(sourceId: String, sourceName: String, lang: AppLanguage): String =
        if (lang == AppLanguage.AR) {
            when (sourceId) {
                "shamela" -> "المكتبة الشاملة"
                "openiti" -> "مدونة النصوص الإسلامية المفتوحة"
                "archive" -> "أرشيف التراث المفتوح"
                "wikisource" -> "ويكي مصدر العربي"
                "rafiq_core" -> "التراث الإسلامي الحر — بسم الله"
                else -> "مصدر موثق"
            }
        } else {
            sourceName
        }

    fun search(
        query: String,
        limit: Int = 40,
        lang: AppLanguage = AppLanguage.FR,
        useArabicIndic: Boolean = (lang == AppLanguage.AR),
    ): List<UniversalSearchResult> {
        val rawLatinDigits = convertDigits(query.trim(), useArabicIndic = false)
        val surahAyahMatch = surahAyahRegex.matchEntire(rawLatinDigits)
        val pureNumber = rawLatinDigits.toIntOrNull()
        val q = normalizeArabic(rawLatinDigits)
        if (q.isEmpty()) return emptyList()
        if (surahAyahMatch == null && pureNumber == null && q.length < 2) return emptyList()

        val scored = mutableListOf<ScoredResult>()
        val isAr = lang == AppLanguage.AR

        // 0. Saut direct Sourate:Verset (ex. "2:255" ou "٢:٢٥٥")
        if (surahAyahMatch != null) {
            val surahNum = surahAyahMatch.groupValues[1].toIntOrNull()
            val ayahNum = surahAyahMatch.groupValues[2].toIntOrNull()
            val surah = surahNum?.let { n -> QuranCatalog.allSurahs.find { it.number == n } }
            if (surah != null && ayahNum != null) {
                val safeAyah = ayahNum.coerceIn(1, surah.ayahCount)
                val refStr = convertDigits("${surah.number}:$safeAyah", useArabicIndic)
                val specialTitle = if (surah.number == 2 && safeAyah == 255) {
                    pickLang(lang, "آية الكرسي — سورة البقرة", "Ayat al-Kursi · Sourate Al-Baqarah", "Ayat al-Kursi · Surah Al-Baqarah", "Ayat al-Kursi · Sura Al-Baqarah")
                } else {
                    pickLang(lang, "سورة ${surah.nameArabic} — الآية ${convertDigits(safeAyah.toString(), useArabicIndic)}", "${surah.nameLatin} ($refStr)", "${surah.nameLatin} ($refStr)", "${surah.nameLatin} ($refStr)")
                }
                val revLabel = when (surah.revelationType) {
                    "meccan" -> pickLang(lang, "مكية", "Mecquoise", "Meccan", "Meca")
                    else -> pickLang(lang, "مدنية", "Médinoise", "Medinan", "Medina")
                }
                scored.add(
                    ScoredResult(
                        1000,
                        UniversalSearchResult(
                            id = "ayah_${surah.number}_$safeAyah",
                            type = SearchResultType.QURAN_SURAH,
                            titleAr = "سورة ${surah.nameArabic} ($refStr)",
                            titleFr = if (isAr) "" else specialTitle,
                            subtitle = convertDigits(
                                pickLang(
                                    lang,
                                    "الآية $safeAyah من ${surah.ayahCount} · $revLabel",
                                    "Verset $safeAyah / ${surah.ayahCount} · $revLabel",
                                    "Verse $safeAyah / ${surah.ayahCount} · $revLabel",
                                    "Aleya $safeAyah / ${surah.ayahCount} · $revLabel"
                                ),
                                useArabicIndic
                            ),
                            reference = convertDigits(
                                pickLang(lang, "القرآن الكريم ${surah.number}:$safeAyah", "Coran ${surah.number}:$safeAyah", "Quran ${surah.number}:$safeAyah", "Corán ${surah.number}:$safeAyah"),
                                useArabicIndic
                            ),
                            quranSurahRef = surah.number,
                            quranAyahRef = safeAyah
                        )
                    )
                )
            }
        }

        // 1. Sourates du Coran (114)
        for (s in QuranCatalog.allSurahs) {
            val numberMatchScore = if (pureNumber != null && s.number == pureNumber) 900 else 0
            val textScore = matchScore(q, s.nameArabic, s.nameLatin, s.meaningFr, s.meaningEn, s.number.toString())
            val bestScore = maxOf(numberMatchScore, textScore)
            if (bestScore > 0) {
                val revLabel = if (s.revelationType == "meccan") {
                    pickLang(lang, "مكية", "Mecquoise", "Meccan", "Meca")
                } else {
                    pickLang(lang, "مدنية", "Médinoise", "Medinan", "Medina")
                }
                val numDisplay = convertDigits(s.number.toString(), useArabicIndic)
                val ayahCountDisplay = convertDigits(s.ayahCount.toString(), useArabicIndic)
                val titleLocalized = when (lang) {
                    AppLanguage.AR -> "سورة ${s.nameArabic}"
                    AppLanguage.FR -> "$numDisplay. ${s.nameLatin} — ${s.meaningFr}"
                    AppLanguage.EN -> "$numDisplay. ${s.nameLatin} — ${s.meaningEn}"
                    AppLanguage.ES -> "$numDisplay. ${s.nameLatin} — ${s.meaningEn}"
                }
                scored.add(
                    ScoredResult(
                        bestScore + 10,
                        UniversalSearchResult(
                            id = "surah_${s.number}",
                            type = SearchResultType.QURAN_SURAH,
                            titleAr = if (isAr) "$numDisplay. سورة ${s.nameArabic}" else s.nameArabic,
                            titleFr = if (isAr) "" else titleLocalized,
                            subtitle = pickLang(
                                lang,
                                "$ayahCountDisplay آيات · $revLabel",
                                "$ayahCountDisplay versets · $revLabel",
                                "$ayahCountDisplay verses · $revLabel",
                                "$ayahCountDisplay aleyas · $revLabel"
                            ),
                            reference = convertDigits(
                                pickLang(lang, "القرآن الكريم ${s.number}:1", "Coran ${s.number}:1", "Quran ${s.number}:1", "Corán ${s.number}:1"),
                                useArabicIndic
                            ),
                            quranSurahRef = s.number,
                            quranAyahRef = 1
                        )
                    )
                )
            }
        }

        // 2. Les 25 Prophètes coraniques
        for (p in EncyclopediaProphetsData.all25QuranicProphets) {
            val sScore = matchScore(q, p.nameAr, p.nameFr, p.nameEn, p.transliteration, p.peopleAndEra.ar, p.peopleAndEra.fr, p.mission.fr)
            if (sScore > 0) {
                val firstRef = p.quranRefs.firstOrNull()
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "prophet_${p.id}",
                            type = SearchResultType.PROPHET,
                            titleAr = p.nameAr,
                            titleFr = if (isAr) "" else pickLang(lang, p.nameAr, p.nameFr, p.nameEn, p.nameEn),
                            subtitle = p.peopleAndEra.get(lang.code),
                            reference = firstRef?.let {
                                convertDigits(
                                    pickLang(lang, "القرآن ${it.surah}:${it.ayah}", "Coran ${it.surah}:${it.ayah}", "Quran ${it.surah}:${it.ayah}", "Corán ${it.surah}:${it.ayah}"),
                                    useArabicIndic
                                )
                            } ?: "",
                            quranSurahRef = firstRef?.surah,
                            quranAyahRef = firstRef?.ayah
                        )
                    )
                )
            }
        }

        // 3. Compagnons & Compagnes
        for (c in EncyclopediaCompanionsData.profiles) {
            val sScore = matchScore(q, c.nameAr, c.nameFr, c.nameEn, c.transliteration, c.eraLabel.ar, c.eraLabel.fr, c.majorEvents.joinToString(" "))
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "companion_${c.id}",
                            type = SearchResultType.COMPANION,
                            titleAr = c.nameAr,
                            titleFr = if (isAr) "" else pickLang(lang, c.nameAr, c.nameFr, c.nameEn, c.nameEn),
                            subtitle = convertDigits(c.eraLabel.get(lang.code), useArabicIndic),
                            reference = if (isAr) "سير الصحابة الموثقة" else c.sources
                        )
                    )
                )
            }
        }

        // 4. Chronologie de l'Islam
        for (h in EncyclopediaHistoryData.timelineEvents) {
            val sScore = matchScore(q, h.title.ar, h.title.fr, h.title.en, h.summary.ar, h.summary.fr, h.keyFigures)
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "history_${h.id}",
                            type = SearchResultType.HISTORY,
                            titleAr = h.title.ar,
                            titleFr = if (isAr) "" else h.title.get(lang.code),
                            subtitle = convertDigits(h.dateLabel.get(lang.code), useArabicIndic),
                            reference = if (isAr) "التاريخ الإسلامي الموثق" else h.sources
                        )
                    )
                )
            }
        }

        // 4b. Patrimoine islamique mondial (20 régions à égalité)
        for (r in WorldHeritageCatalog.regions) {
            val sScore = matchScore(
                q,
                r.name.ar, r.name.fr, r.name.en, r.name.es,
                r.scholarlyCenters.ar, r.scholarlyCenters.fr, r.scholarlyCenters.en,
                r.notableScholarsAndWorks.ar, r.notableScholarsAndWorks.fr, r.notableScholarsAndWorks.en
            )
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "heritage_${r.id}",
                            type = SearchResultType.HISTORY,
                            titleAr = r.name.ar,
                            titleFr = if (isAr) "" else r.name.get(lang),
                            subtitle = convertDigits(r.scholarlyCenters.get(lang).take(95), useArabicIndic),
                            reference = convertDigits(r.sources.get(lang), useArabicIndic)
                        )
                    )
                )
            }
        }

        // 5. Batailles & Traités
        for (b in EncyclopediaHistoryData.battlesAndEvents) {
            val sScore = matchScore(q, b.name.ar, b.name.fr, b.name.en, b.location.ar, b.location.fr, b.actors.fr)
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "battle_${b.id}",
                            type = SearchResultType.BATTLE_EVENT,
                            titleAr = b.name.ar,
                            titleFr = if (isAr) "" else b.name.get(lang.code),
                            subtitle = convertDigits("${b.dateLabel.get(lang.code)} · ${b.location.get(lang.code)}", useArabicIndic),
                            reference = if (isAr) "كتب السيرة والتاريخ" else b.sources
                        )
                    )
                )
            }
        }

        // 6. Catalogue des livres classiques
        for (book in LibraryCatalog.seedBooks()) {
            val sScore = matchScore(q, book.titleAr, book.titleLatin, book.authorAr, book.authorLatin, book.category)
            if (sScore > 0) {
                val authorText = if (isAr) book.authorAr else book.authorLatin
                val catText = localizeBookCategory(book.category, lang)
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "book_${book.id}",
                            type = SearchResultType.LIBRARY_BOOK,
                            titleAr = book.titleAr,
                            titleFr = if (isAr) "" else book.titleLatin,
                            subtitle = convertDigits("$authorText · $catText", useArabicIndic),
                            reference = localizeBookSource(book.sourceId, book.sourceName, lang)
                        )
                    )
                )
            }
        }

        // 7. 99 Noms d'Allah
        for (n in AsmaUlHusnaCatalog.names) {
            val sScore = matchScore(q, n.arabic, n.transliteration, n.fr, n.en)
            if (sScore > 0) {
                val numDisplay = convertDigits(n.number.toString(), useArabicIndic)
                scored.add(
                    ScoredResult(
                        sScore + 5,
                        UniversalSearchResult(
                            id = "name_${n.number}",
                            type = SearchResultType.DIVINE_NAME,
                            titleAr = n.arabic,
                            titleFr = if (isAr) "" else "${n.transliteration} — ${if (lang == AppLanguage.FR) n.fr else n.en}",
                            subtitle = if (isAr) "الاسم رقم $numDisplay من أسماء الله الحسنى" else n.en,
                            reference = if (isAr) "أسماء الله الحسنى #$numDisplay" else "Asma ul-Husna #$numDisplay"
                        )
                    )
                )
            }
        }

        // 8. Adhkar & Duas authentiques
        for (d in IslamicCatalogExtras.allAdhkar) {
            val sScore = matchScore(q, d.arabic, d.transliteration, d.fr, d.en, d.source, d.category)
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "dhikr_${d.id}",
                            type = SearchResultType.ADHKAR,
                            titleAr = d.arabic.take(70),
                            titleFr = if (isAr) "" else (if (lang == AppLanguage.FR) d.fr else d.en).take(90),
                            subtitle = if (isAr) d.sourceLabel(lang, useArabicIndic) else d.transliteration,
                            reference = d.sourceLabel(lang, useArabicIndic)
                        )
                    )
                )
            }
        }

        // 9. Hadiths embarqués
        for (h in IslamicCatalog.hadiths) {
            val sScore = matchScore(q, h.arabic, h.fr, h.en, h.collection, h.collectionAr, h.reference, h.grading)
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "hadith_${h.id}",
                            type = SearchResultType.HADITH,
                            titleAr = h.arabic.take(70),
                            titleFr = if (isAr) "" else (if (lang == AppLanguage.FR) h.fr else h.en).take(90),
                            subtitle = "${h.collectionLabel(lang)} · ${h.gradingLabel(lang)}",
                            reference = h.referenceLabel(lang, useArabicIndic)
                        )
                    )
                )
            }
        }

        // 10. Radios islamiques mondiales HTTPS vérifiées
        for (r in IslamicRadioCatalog.bundledStations) {
            val sScore = matchScore(q, r.nameAr, r.nameFr, r.nameEn, r.descAr, r.descFr, r.source)
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "radio_${r.id}",
                            type = SearchResultType.RADIO,
                            titleAr = r.nameAr,
                            titleFr = if (isAr) "" else r.name(lang),
                            subtitle = r.desc(lang),
                            reference = r.sourceLabel(lang)
                        )
                    )
                )
            }
        }

        // 11. Podcasts & Histoires islamiques
        for (p in PodcastCatalog.archivePresets) {
            val sScore = matchScore(q, p.labelAr, p.labelFr, p.labelEn, p.query, p.category, p.language)
            if (sScore > 0) {
                val langBadge = when (p.language.lowercase()) {
                    "ar" -> pickLang(lang, "العربية", "AR", "AR", "Árabe")
                    "fr" -> pickLang(lang, "الفرنسية", "FR", "FR", "Francés")
                    "en" -> pickLang(lang, "الإنجليزية", "EN", "EN", "Inglés")
                    else -> p.language.uppercase()
                }
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "podcast_${p.id}",
                            type = SearchResultType.PODCAST,
                            titleAr = p.labelAr,
                            titleFr = if (isAr) "" else p.label(lang),
                            subtitle = pickLang(
                                lang,
                                "الأرشيف المفتوح · $langBadge",
                                "Archive.org · $langBadge",
                                "Archive.org · $langBadge",
                                "Archive.org · $langBadge"
                            ),
                            reference = PodcastCatalog.contentKindLabel(p.contentKind, lang.code)
                        )
                    )
                )
            }
        }

        // 12. Parcours d'apprentissage structurés
        for (lp in learningPaths) {
            val lpSteps = lp.stepsFor(lang)
            val sScore = matchScore(
                q,
                lp.titleAr,
                lp.titleFr,
                lp.titleEn,
                lp.level,
                lp.steps.joinToString(" "),
                lp.stepsAr.joinToString(" ")
            )
            if (sScore > 0) {
                val stepsCount = convertDigits(lpSteps.size.toString(), useArabicIndic)
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "learning_${lp.id}",
                            type = SearchResultType.LEARNING_PATH,
                            titleAr = lp.titleAr,
                            titleFr = if (isAr) "" else lp.title(lang),
                            subtitle = pickLang(
                                lang,
                                "${lp.levelLabel(lang)} · $stepsCount مراحل",
                                "${lp.levelLabel(lang)} · $stepsCount étapes",
                                "${lp.levelLabel(lang)} · $stepsCount steps",
                                "${lp.levelLabel(lang)} · $stepsCount pasos"
                            ),
                            reference = pickLang(lang, "قسم التعلّم الإسلامي", "Module Apprentissage", "Learning Module", "Módulo de aprendizaje")
                        )
                    )
                )
            }
        }

        // 12b. Les 4 écoles juridiques sunnites (Madhahib)
        for (school in FiqhSchoolCatalog.schools) {
            val sScore = matchScore(
                q,
                school.name.ar, school.name.fr, school.name.en, school.name.es,
                school.usulMethodology.ar, school.usulMethodology.fr, school.usulMethodology.en,
                school.primarySources.ar, school.primarySources.fr, school.primarySources.en
            )
            if (sScore > 0) {
                scored.add(
                    ScoredResult(
                        sScore,
                        UniversalSearchResult(
                            id = "madhhab_${school.id}",
                            type = SearchResultType.LEARNING_PATH,
                            titleAr = school.name.ar,
                            titleFr = if (isAr) "" else school.name.get(lang),
                            subtitle = convertDigits(school.eponymAndEra.get(lang).take(95), useArabicIndic),
                            reference = convertDigits(school.primarySources.get(lang).take(95), useArabicIndic)
                        )
                    )
                )
            }
        }

        return scored
            .sortedByDescending { it.score }
            .map { it.result }
            .take(limit)
    }

    /**
     * 9 parcours d'apprentissage structurés (الأقسام التعليمية).
     */
    val learningPaths: List<LearningPath> = listOf(
        LearningPath(
            id = "path_quran_basics",
            titleAr = "بداية مع القرآن الكريم",
            titleFr = "Découvrir le Coran",
            titleEn = "Starting with the Quran",
            titleEs = "Comenzar con el Corán",
            level = "Débutant",
            steps = listOf("Sourate Al-Fatiha (1)", "Sourates courtes (112, 113, 114)", "Comprendre la révélation (Mekka / Madina)", "Suivre un plan de lecture quotidien (Khatma)"),
            stepsAr = listOf("سورة الفاتحة (١)", "السور القصيرة: الإخلاص والفلق والناس (١١٢، ١١٣، ١١٤)", "التمييز بين السور المكية والمدنية", "اتباع ورد يومي للختمة"),
            stepsEn = listOf("Surah Al-Fatihah (1)", "Short Surahs (112, 113, 114)", "Understanding revelation (Makkah / Madinah)", "Following a daily reading plan (Khatma)"),
            stepsEs = listOf("Sura Al-Fatiha (1)", "Suras cortas (112, 113, 114)", "Comprender la revelación (Meca / Medina)", "Seguir un plan de lectura diario (Jatma)")
        ),
        LearningPath(
            id = "path_25_prophets",
            titleAr = "الأنبياء الخمسة والعشرون",
            titleFr = "Les 25 Prophètes du Coran",
            titleEn = "The 25 Quranic Prophets",
            titleEs = "Los 25 Profetas del Corán",
            level = "Tous niveaux",
            steps = listOf("Adam à Nuh (ص)", "Ibrahim et sa descendance", "Musa et Harun", "Isa et Muhammad (ﷺ)"),
            stepsAr = listOf("من آدم إلى نوح عليهما السلام", "إبراهيم الخليل وذريته عليهم السلام", "موسى وهارون عليهما السلام", "عيسى ومحمد خاتم الأنبياء ﷺ"),
            stepsEn = listOf("Adam to Nuh (AS)", "Ibrahim and his lineage", "Musa and Harun", "Isa and Muhammad (SAW)"),
            stepsEs = listOf("De Adán a Nuh (P)", "Ibrahim y su descendencia", "Musa y Harun", "Isa y Muhammad (ﷺ)")
        ),
        LearningPath(
            id = "path_sira",
            titleAr = "السيرة النبوية الشريفة",
            titleFr = "La Sira du Prophète ﷺ",
            titleEn = "Prophetic Biography (Sira)",
            titleEs = "Biografía Profética (Sira)",
            level = "Débutant",
            steps = listOf("Contexte pré-islamique", "Période mecquoise et patience", "L'Hégire et la constitution de Médine", "Traité d'Al-Hudaybiyyah et Fath Makkah"),
            stepsAr = listOf("أحوال العرب قبل البعثة", "العهد المكي والصبر على الأذى", "الهجرة النبوية وصحيفة المدينة", "صلح الحديبية وفتح مكة المكرمة"),
            stepsEn = listOf("Pre-Islamic context", "Makkan period and patience", "The Hijrah & Constitution of Madinah", "Treaty of Hudaybiyyah & Conquest of Makkah"),
            stepsEs = listOf("Contexto preislámico", "Período de Meca y paciencia", "La Hégira y la Carta de Medina", "Tratado de Hudaybiyyah y la apertura de La Meca")
        ),
        LearningPath(
            id = "path_companions",
            titleAr = "سير الصحابة والصحابيات",
            titleFr = "Compagnons et Compagnes",
            titleEn = "Companions (Sahaba & Sahabiyyat)",
            titleEs = "Compañeros y Compañeras",
            level = "Intermédiaire",
            steps = listOf("Les 4 califes bien guidés", "Khadijah, Aishah et Fatimah", "Les transmetteurs du hadith (Abu Hurayrah, Ibn Abbas)", "Le rôle des savants et scribes (Zayd ibn Thabit)"),
            stepsAr = listOf("الخلفاء الراشدون الأربعة رضي الله عنهم", "خديجة وعائشة وفاطمة رضي الله عنهن", "حفاظ الحديث النبوي كأبي هريرة وابن عباس", "كتبة الوحي والعلماء مثل زيد بن ثابت"),
            stepsEn = listOf("The 4 Rightly Guided Caliphs", "Khadijah, Aishah and Fatimah", "Hadith narrators (Abu Hurayrah, Ibn Abbas)", "Scholars and scribes (Zayd ibn Thabit)"),
            stepsEs = listOf("Los 4 califas bien guiados", "Jadiya, Aisha y Fátima", "Transmisores del hadiz (Abu Huraira, Ibn Abbas)", "Sabios y escribas (Zayd ibn Thabit)")
        ),
        LearningPath(
            id = "path_hadith_sciences",
            titleAr = "مدخل إلى علوم الحديث",
            titleFr = "Introduction aux sciences du hadith",
            titleEn = "Intro to Hadith Sciences",
            titleEs = "Introducción a las ciencias del hadiz",
            level = "Intermédiaire",
            steps = listOf("Distinguer Coran et Hadith", "Comprendre les degrés Sahih / Hasan / Da'if", "Les 6 recueils canoniques", "Vérifier les chaînes et références"),
            stepsAr = listOf("التمييز بين القرآن الكريم والحديث النبوي", "فهم مراتب الحديث: الصحيح والحسن والضعيف", "التعرف على الكتب الستة المعتمدة", "أهمية التثبت من الإسناد والتخريج"),
            stepsEn = listOf("Distinguishing Quran and Hadith", "Understanding Sahih / Hasan / Da'if", "The 6 canonical collections", "Verifying chains and references"),
            stepsEs = listOf("Distinguir entre Corán y Hadiz", "Comprender grados Sahih / Hasan / Daif", "Las 6 colecciones canónicas", "Verificar cadenas y referencias")
        ),
        LearningPath(
            id = "path_worship_prayer",
            titleAr = "الطهارة والصلاة اليومية",
            titleFr = "Purification et prière quotidienne",
            titleEn = "Purification & Daily Prayer",
            titleEs = "Purificación y oración diaria",
            level = "Débutant",
            steps = listOf("Wudu et propreté", "Les 5 prières et leurs horaires", "Rappels et Adhkar après la prière", "Orientation Qibla et régularité"),
            stepsAr = listOf("أحكام الوضوء والطهارة", "الصلوات الخمس ومواقيتها", "أذكار ما بعد الصلاة المفروضة", "استقبال القبلة والمواظبة على الصلاة"),
            stepsEn = listOf("Wudu and cleanliness", "The 5 daily prayers and timings", "Post-prayer remembrance (Adhkar)", "Qibla direction and consistency"),
            stepsEs = listOf("Wudu y purificación", "Las 5 oraciones y sus horarios", "Adhkar después de la oración", "Dirección de la Qibla y constancia")
        ),
        LearningPath(
            id = "path_ramadan",
            titleAr = "الاستعداد لرمضان والصيام",
            titleFr = "Préparer Ramadan et le jeûne",
            titleEn = "Preparing for Ramadan",
            titleEs = "Prepararse para Ramadán y el ayuno",
            level = "Tous niveaux",
            steps = listOf("Suivre le calendrier lunaire (et observation)", "Planifier Suhur et Iftar", "Récitation du Coran (1 Juz / jour)", "Jours blancs et jeûnes surérogatoires"),
            stepsAr = listOf("متابعة الهلال والتقويم القمري", "تنظيم السحور والإفطار", "ختمة القرآن الكريم (جزء يوميًا)", "صيام الأيام البيض والتطوع"),
            stepsEn = listOf("Following the lunar calendar & sighting", "Planning Suhoor and Iftar", "Quran completion (1 Juz / day)", "White days and voluntary fasting"),
            stepsEs = listOf("Seguir el calendario lunar y avistamiento", "Planificar Suhoor e Iftar", "Lectura del Corán (1 Juz / día)", "Días blancos y ayunos voluntarios")
        ),
        LearningPath(
            id = "path_history_maghreb",
            titleAr = "التراث الإسلامي العالمي والحواضر العلمية",
            titleFr = "Histoire de l'Islam & patrimoine mondial",
            titleEn = "Global Islamic History & Heritage",
            titleEs = "Historia del Islam y patrimonio mundial",
            level = "Avancé",
            steps = listOf("Bagdad, Damas, Le Caire et Al-Azhar", "Kairouan, Al-Qarawiyyin à Fès (859) et Cordoue", "Tombouctou, Boukhara, Istanbul, Aceh et Chine", "Diversité des 20 régions et manuscrits du monde"),
            stepsAr = listOf("بغداد ودمشق والقاهرة والجامع الأزهر", "القيروان وجامع القرويين بفاس (٨٥٩م) والأندلس", "تمبكتو وبخارى وإسطنبول وآتشيه والصين", "تنوع التراث المخطوط والمعماري عبر القارات"),
            stepsEn = listOf("Baghdad, Damascus, Cairo, and Al-Azhar", "Kairouan, Al-Qarawiyyin in Fes (859), and Cordoba", "Timbuktu, Bukhara, Istanbul, Aceh, and China", "Manuscript and architectural heritage worldwide"),
            stepsEs = listOf("Bagdad, Damasco, El Cairo y Al-Azhar", "Kairuán, Al-Qarawiyyin en Fez (859) y Córdoba", "Tombuctú, Bujará, Estambul, Aceh y China", "Patrimonio manuscrito y arquitectónico mundial")
        ),
        LearningPath(
            id = "path_kids_family",
            titleAr = "مسار الأطفال والأسرة",
            titleFr = "Parcours Enfants & Famille",
            titleEn = "Kids & Family Path",
            titleEs = "Ruta Infantil y Familiar",
            level = "Enfants",
            steps = listOf("Histoires adaptées des prophètes", "Les 99 Noms d'Allah en douceur", "Invocations du matin et du soir", "Podcasts et récits éducatifs vérifiés"),
            stepsAr = listOf("قصص الأنبياء المبسطة للناشئة", "تعلم أسماء الله الحسنى التسعة والتسعين", "أذكار الصباح والمساء اليومية", "قصص تربوية وصوتيات نافعة موثقة"),
            stepsEn = listOf("Kid-friendly stories of the Prophets", "Learning the 99 Names of Allah", "Morning and evening supplications", "Verified educational stories and audio"),
            stepsEs = listOf("Historias de los profetas para niños", "Aprender los 99 Nombres de Allah", "Súplicas de la mañana y la tarde", "Relatos educativos y audios verificados")
        ),
    )

    fun runIntegrityAudit(): IntegrityAuditReport {
        val all = SourceLicenseRegistry.providers
        val missingUrl = all.filter { !it.officialUrl.startsWith("https://") }.map { it.id }
        return IntegrityAuditReport(
            totalProviders = all.size,
            validatedCount = all.count { it.status == ProviderStatus.VALIDE },
            needsVerificationCount = all.count { it.status == ProviderStatus.A_VERIFIER },
            missingUrlProviders = missingUrl,
            prophetsCount = EncyclopediaProphetsData.all25QuranicProphets.size,
            companionsCount = EncyclopediaCompanionsData.profiles.size,
            libraryBooksCount = LibraryCatalog.seedBooks().size,
            isHealthy = missingUrl.isEmpty() && EncyclopediaProphetsData.all25QuranicProphets.size == 25
        )
    }
}
