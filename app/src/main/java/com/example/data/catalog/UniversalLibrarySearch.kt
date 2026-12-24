package com.example.data.catalog

enum class SearchResultType(val labelAr: String, val labelFr: String) {
    QURAN_SURAH("سورة قرآنية", "Sourate"),
    PROPHET("نبي / رسول", "Prophète"),
    COMPANION("صحابي / صحابية", "Compagnon"),
    HISTORY("تاريخ الإسلام", "Histoire"),
    BATTLE_EVENT("غزوة / حدث", "Bataille / Événement"),
    LIBRARY_BOOK("كتاب مرجعي", "Livre"),
    DIVINE_NAME("اسم من أسماء الله", "Nom d'Allah"),
    ADHKAR("أذكار وأدعية", "Adhkar / Dua"),
    HADITH("حديث شريف", "Hadith (échant.)"),
    RADIO("إذاعة إسلامية", "Radio"),
    PODCAST("بودكاست وقصص", "Podcast / Récit"),
    LEARNING_PATH("مسار تعليمي", "Parcours"),
}

data class UniversalSearchResult(
    val id: String,
    val type: SearchResultType,
    val titleAr: String,
    val titleFr: String,
    val subtitle: String,
    val reference: String = "",
    val quranSurahRef: Int? = null,
)

data class LearningPath(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val level: String, // "Débutant", "Intermédiaire", "Avancé", "Enfants"
    val steps: List<String>,
)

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
 * Moteur de recherche universelle hors ligne (tolérant aux diacritiques arabes / tashkeel
 * et aux variantes orthographiques alef/ya/ta-marbuta) + 9 parcours d'apprentissage + audit documentaire.
 */
object UniversalLibrarySearch {

    private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    fun normalizeArabic(input: String): String {
        return input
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

    private fun matches(queryNorm: String, vararg fields: String): Boolean {
        if (queryNorm.isEmpty()) return false
        return fields.any { normalizeArabic(it).contains(queryNorm) }
    }

    fun search(query: String, limit: Int = 40): List<UniversalSearchResult> {
        val q = normalizeArabic(query)
        if (q.length < 2) return emptyList()
        val results = mutableListOf<UniversalSearchResult>()

        // 1. Sourates du Coran (114)
        for (s in QuranCatalog.allSurahs) {
            if (matches(q, s.nameArabic, s.nameLatin, s.meaningFr, s.meaningEn)) {
                results.add(
                    UniversalSearchResult(
                        id = "surah_${s.number}",
                        type = SearchResultType.QURAN_SURAH,
                        titleAr = s.nameArabic,
                        titleFr = "${s.number}. ${s.nameLatin} — ${s.meaningFr}",
                        subtitle = "${s.ayahCount} versets · ${if (s.revelationType == "meccan") "Mecquoise" else "Médinoise"}",
                        reference = "Coran ${s.number}:1",
                        quranSurahRef = s.number
                    )
                )
            }
        }

        // 2. Les 25 Prophètes coraniques
        for (p in EncyclopediaProphetsData.all25QuranicProphets) {
            if (matches(q, p.nameAr, p.nameFr, p.nameEn, p.transliteration, p.peopleAndEra.fr, p.mission.fr)) {
                val firstRef = p.quranRefs.firstOrNull()
                results.add(
                    UniversalSearchResult(
                        id = "prophet_${p.id}",
                        type = SearchResultType.PROPHET,
                        titleAr = p.nameAr,
                        titleFr = p.nameFr,
                        subtitle = p.peopleAndEra.fr,
                        reference = firstRef?.let { "${it.surah}:${it.ayah}" } ?: "",
                        quranSurahRef = firstRef?.surah
                    )
                )
            }
        }

        // 3. Compagnons & Compagnes
        for (c in EncyclopediaCompanionsData.profiles) {
            if (matches(q, c.nameAr, c.nameFr, c.nameEn, c.transliteration, c.eraLabel.fr, c.majorEvents.joinToString(" "))) {
                results.add(
                    UniversalSearchResult(
                        id = "companion_${c.id}",
                        type = SearchResultType.COMPANION,
                        titleAr = c.nameAr,
                        titleFr = c.nameFr,
                        subtitle = c.eraLabel.fr,
                        reference = c.sources
                    )
                )
            }
        }

        // 4. Chronologie de l'Islam (incl. Maroc / Al-Qarawiyyin & Al-Andalus)
        for (h in EncyclopediaHistoryData.timelineEvents) {
            if (matches(q, h.title.ar, h.title.fr, h.title.en, h.summary.fr, h.keyFigures)) {
                results.add(
                    UniversalSearchResult(
                        id = "history_${h.id}",
                        type = SearchResultType.HISTORY,
                        titleAr = h.title.ar,
                        titleFr = h.title.fr,
                        subtitle = h.dateLabel.fr,
                        reference = h.sources
                    )
                )
            }
        }

        // 5. Batailles & Traités
        for (b in EncyclopediaHistoryData.battlesAndEvents) {
            if (matches(q, b.name.ar, b.name.fr, b.name.en, b.location.fr, b.actors.fr)) {
                results.add(
                    UniversalSearchResult(
                        id = "battle_${b.id}",
                        type = SearchResultType.BATTLE_EVENT,
                        titleAr = b.name.ar,
                        titleFr = b.name.fr,
                        subtitle = "${b.dateLabel.fr} · ${b.location.fr}",
                        reference = b.sources
                    )
                )
            }
        }

        // 6. Catalogue des livres classiques
        for (book in LibraryCatalog.seedBooks()) {
            if (matches(q, book.titleAr, book.titleLatin, book.authorAr, book.authorLatin, book.category)) {
                results.add(
                    UniversalSearchResult(
                        id = "book_${book.id}",
                        type = SearchResultType.LIBRARY_BOOK,
                        titleAr = book.titleAr,
                        titleFr = book.titleLatin,
                        subtitle = "${book.authorLatin} · ${book.category}",
                        reference = book.sourceName
                    )
                )
            }
        }

        // 7. 99 Noms d'Allah
        for (n in AsmaUlHusnaCatalog.names) {
            if (matches(q, n.arabic, n.transliteration, n.fr, n.en)) {
                results.add(
                    UniversalSearchResult(
                        id = "name_${n.number}",
                        type = SearchResultType.DIVINE_NAME,
                        titleAr = n.arabic,
                        titleFr = "${n.transliteration} — ${n.fr}",
                        subtitle = n.en,
                        reference = "Asma ul-Husna #${n.number}"
                    )
                )
            }
        }

        // 8. Adhkar & Duas authentiques (catalogue enrichi)
        for (d in IslamicCatalogExtras.allAdhkar) {
            if (matches(q, d.arabic, d.transliteration, d.fr, d.en, d.source, d.category)) {
                results.add(
                    UniversalSearchResult(
                        id = "dhikr_${d.id}",
                        type = SearchResultType.ADHKAR,
                        titleAr = d.arabic.take(70),
                        titleFr = d.fr.take(90),
                        subtitle = d.transliteration,
                        reference = d.source
                    )
                )
            }
        }

        // 9. Hadiths embarqués (échantillons vérifiés clairement signalés)
        for (h in IslamicCatalog.hadiths) {
            if (matches(q, h.arabic, h.fr, h.en, h.collection, h.reference, h.grading)) {
                results.add(
                    UniversalSearchResult(
                        id = "hadith_${h.id}",
                        type = SearchResultType.HADITH,
                        titleAr = h.arabic.take(70),
                        titleFr = h.fr.take(90),
                        subtitle = "${h.collection} · ${h.grading}",
                        reference = h.reference
                    )
                )
            }
        }

        // 10. Radios islamiques mondiales HTTPS vérifiées
        for (r in IslamicRadioCatalog.bundledStations) {
            if (matches(q, r.nameAr, r.nameFr, r.nameEn, r.descAr, r.descFr, r.source)) {
                results.add(
                    UniversalSearchResult(
                        id = "radio_${r.id}",
                        type = SearchResultType.RADIO,
                        titleAr = r.nameAr,
                        titleFr = r.nameFr,
                        subtitle = r.descFr,
                        reference = r.source
                    )
                )
            }
        }

        // 11. Podcasts & Histoires islamiques (thèmes & presets Archive.org)
        for (p in PodcastCatalog.archivePresets) {
            if (matches(q, p.labelAr, p.labelFr, p.query, p.category, p.language)) {
                results.add(
                    UniversalSearchResult(
                        id = "podcast_${p.id}",
                        type = SearchResultType.PODCAST,
                        titleAr = p.labelAr,
                        titleFr = p.labelFr,
                        subtitle = "Archive.org · ${p.language.uppercase()}",
                        reference = PodcastCatalog.contentKindLabel(p.contentKind)
                    )
                )
            }
        }

        // 12. Parcours d'apprentissage structurés
        for (lp in learningPaths) {
            if (matches(q, lp.titleAr, lp.titleFr, lp.titleEn, lp.level, lp.steps.joinToString(" "))) {
                results.add(
                    UniversalSearchResult(
                        id = "learning_${lp.id}",
                        type = SearchResultType.LEARNING_PATH,
                        titleAr = lp.titleAr,
                        titleFr = lp.titleFr,
                        subtitle = "${lp.level} · ${lp.steps.size} étapes",
                        reference = "Module Apprentissage"
                    )
                )
            }
        }

        return results.take(limit)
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
            level = "Débutant",
            steps = listOf("Sourate Al-Fatiha (1)", "Sourates courtes (112, 113, 114)", "Comprendre la révélation (Mekka / Madina)", "Suivre un plan de lecture quotidien (Khatma)")
        ),
        LearningPath(
            id = "path_25_prophets",
            titleAr = "الأنبياء الخمسة والعشرون",
            titleFr = "Les 25 Prophètes du Coran",
            titleEn = "The 25 Quranic Prophets",
            level = "Tous niveaux",
            steps = listOf("Adam à Nuh (ص)", "Ibrahim et sa descendance", "Musa et Harun", "Isa et Muhammad (ﷺ)")
        ),
        LearningPath(
            id = "path_sira",
            titleAr = "السيرة النبوية الشريفة",
            titleFr = "La Sira du Prophète ﷺ",
            titleEn = "Prophetic Biography (Sira)",
            level = "Débutant",
            steps = listOf("Contexte pré-islamique", "Période mecquoise et patience", "L'Hégire et la constitution de Médine", "Traité d'Al-Hudaybiyyah et Fath Makkah")
        ),
        LearningPath(
            id = "path_companions",
            titleAr = "سير الصحابة والصحابيات",
            titleFr = "Compagnons et Compagnes",
            titleEn = "Companions (Sahaba & Sahabiyyat)",
            level = "Intermédiaire",
            steps = listOf("Les 4 califes bien guidés", "Khadijah, Aishah et Fatimah", "Les transmetteurs du hadith (Abu Hurayrah, Ibn Abbas)", "Le rôle des savants et scribes (Zayd ibn Thabit)")
        ),
        LearningPath(
            id = "path_hadith_sciences",
            titleAr = "مدخل إلى علوم الحديث",
            titleFr = "Introduction aux sciences du hadith",
            titleEn = "Intro to Hadith Sciences",
            level = "Intermédiaire",
            steps = listOf("Distinguer Coran et Hadith", "Comprendre les degrés Sahih / Hasan / Da'if", "Les 6 recueils canoniques", "Vérifier les chaînes et références")
        ),
        LearningPath(
            id = "path_worship_prayer",
            titleAr = "الطهارة والصلاة اليومية",
            titleFr = "Purification et prière quotidienne",
            titleEn = "Purification & Daily Prayer",
            level = "Débutant",
            steps = listOf("Wudu et propreté", "Les 5 prières et leurs horaires", "Rappels et Adhkar après la prière", "Orientation Qibla et régularité")
        ),
        LearningPath(
            id = "path_ramadan",
            titleAr = "الاستعداد لرمضان والصيام",
            titleFr = "Préparer Ramadan et le jeûne",
            titleEn = "Preparing for Ramadan",
            level = "Tous niveaux",
            steps = listOf("Suivre le calendrier lunaire (et observation)", "Planifier Suhur et Iftar", "Récitation du Coran (1 Juz / jour)", "Jours blancs et jeûnes surérogatoires")
        ),
        LearningPath(
            id = "path_history_maghreb",
            titleAr = "تاريخ الإسلام والمغرب والأندلس",
            titleFr = "Histoire de l'Islam, Maroc & Al-Andalus",
            titleEn = "Islamic History, Morocco & Al-Andalus",
            level = "Avancé",
            steps = listOf("Califats Rashidun, Omeyyade et Abbasside", "Fondation d'Al-Qarawiyyin à Fès (859)", "Sciences et échanges en Al-Andalus", "Patrimoine manuscrit et époque contemporaine")
        ),
        LearningPath(
            id = "path_kids_family",
            titleAr = "مسار الأطفال والأسرة",
            titleFr = "Parcours Enfants & Famille",
            titleEn = "Kids & Family Path",
            level = "Enfants",
            steps = listOf("Histoires adaptées des prophètes", "Les 99 Noms d'Allah en douceur", "Invocations du matin et du soir", "Podcasts et récits éducatifs vérifiés")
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
