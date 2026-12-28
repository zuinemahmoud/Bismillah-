package com.example.data.catalog

import com.example.i18n.AppLanguage
import com.example.widget.IstighfarWidgetProvider
import org.json.JSONArray
import org.json.JSONObject

data class IstighfarHistoryEntry(
    val isoDate: String,
    val count: Int,
    val target: Int,
)

/**
 * Pure JSON codec for daily Istighfar counter history (capped at 90 days).
 * Safe against corrupt/empty strings and never crashes on parse failure.
 */
object IstighfarHistoryCodec {
    private const val MAX_DAYS = 90

    fun decode(rawJson: String): List<IstighfarHistoryEntry> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val date = o.optString("date").trim()
                    if (date.isBlank()) continue
                    add(
                        IstighfarHistoryEntry(
                            isoDate = date,
                            count = o.optInt("count", 0).coerceAtLeast(0),
                            target = o.optInt("target", 100).coerceIn(1, 10_000),
                        )
                    )
                }
            }.sortedByDescending { it.isoDate }
        }.getOrDefault(emptyList())
    }

    fun encode(entries: List<IstighfarHistoryEntry>): String {
        val arr = JSONArray()
        entries.sortedByDescending { it.isoDate }.take(MAX_DAYS).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("date", e.isoDate)
                    put("count", e.count.coerceAtLeast(0))
                    put("target", e.target.coerceIn(1, 10_000))
                }
            )
        }
        return arr.toString()
    }

    fun upsertToday(rawJson: String, isoDate: String, count: Int, target: Int): String {
        val existing = decode(rawJson).filterNot { it.isoDate == isoDate }
        val updated = if (count > 0) {
            listOf(IstighfarHistoryEntry(isoDate, count, target)) + existing
        } else {
            existing
        }
        return encode(updated)
    }

    fun totalCount(entries: List<IstighfarHistoryEntry>): Int = entries.sumOf { it.count }

    fun completedDays(entries: List<IstighfarHistoryEntry>): Int =
        entries.count { it.count >= it.target && it.target > 0 }
}

enum class IstighfarCategory(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
) {
    ALL("all", "الكل", "Tous", "All", "Todos"),
    REPENTANCE("repentance", "التوبة والاستغفار", "Repentir", "Repentance", "Arrepentimiento"),
    MORNING("morning", "الصباح", "Matin", "Morning", "Mañana"),
    EVENING("evening", "المساء", "Soir", "Evening", "Tarde"),
    AFTER_PRAYER("after_prayer", "بعد الصلاة", "Après prière", "After prayer", "Tras la oración"),
    SLEEP("sleep", "النوم", "Sommeil", "Sleep", "Sueño"),
    SAHAR("sahar", "السحر", "Sahar (aube)", "Pre-dawn (Sahar)", "Sahar (alba)"),
    DISTRESS("distress", "الضيق والكرب", "Difficulté", "Distress", "Dificultad"),
    PARENTS("parents", "الوالدان", "Parents", "Parents", "Padres"),
    BELIEVERS("believers", "المؤمنون", "Croyants", "Believers", "Creyentes"),
    DECEASED("deceased", "الأموات", "Défunts", "Deceased", "Difuntos"),
    VERSES("verses", "آيات قرآنية", "Versets", "Verses", "Versículos"),
    HADITHS("hadiths", "أحاديث", "Hadiths", "Hadiths", "Hadices");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }
}

data class QuranVerseRef(
    val surah: Int,
    val ayah: Int,
    val categories: Set<IstighfarCategory>,
    val noteAr: String,
    val noteFr: String,
    val noteEn: String,
    val noteEs: String,
) {
    val key: String get() = "quran_${surah}_$ayah"
    fun note(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> noteAr
        AppLanguage.FR -> noteFr
        AppLanguage.EN -> noteEn
        AppLanguage.ES -> noteEs
    }
}

data class PendingSourceReference(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val referenceAr: String,
    val referenceLatin: String,
    val categories: Set<IstighfarCategory>,
    val statusAr: String,
    val statusFr: String,
    val statusEn: String,
    val statusEs: String,
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
    }
    fun reference(lang: AppLanguage): String = if (lang == AppLanguage.AR) referenceAr else referenceLatin
    fun status(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> statusAr
        AppLanguage.FR -> statusFr
        AppLanguage.EN -> statusEn
        AppLanguage.ES -> statusEs
    }
}

enum class HisnCategory(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
) {
    ALL("all", "الكل", "Tous", "All", "Todos"),
    FAVORITES("favorites", "المفضلة", "Favoris", "Favorites", "Favoritos"),
    MORNING("morning", "الصباح", "Matin", "Morning", "Mañana"),
    EVENING("evening", "المساء", "Soir", "Evening", "Tarde"),
    AFTER_PRAYER("after_prayer", "بعد الصلاة", "Après prière", "After prayer", "Tras la oración"),
    MEALS("meals", "الطعام والشراب", "Repas", "Meals", "Comidas"),
    HOME("home", "المنزل", "Maison", "Home", "Hogar"),
    MOSQUE("mosque", "المسجد", "Mosquée", "Mosque", "Mezquita"),
    TRAVEL("travel", "السفر", "Voyage", "Travel", "Viaje"),
    SLEEP("sleep", "النوم", "Sommeil", "Sleep", "Sueño"),
    ILLNESS("illness", "المرض والرقية", "Maladie & Ruqya", "Illness & Ruqyah", "Enfermedad"),
    DISTRESS("distress", "الكرب والحزن", "Difficulté", "Distress", "Dificultad"),
    DUA("dua", "أدعية جامعة", "Invocations", "Duas", "Súplicas");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }
}

data class HisnEnrichedEntry(
    val id: String,
    val raw: DhikrEntry,
    val categories: Set<HisnCategory>,
    val authenticityAr: String,
    val authenticityLatin: String,
    val contextAr: String,
    val contextFr: String,
    val contextEn: String,
    val contextEs: String,
    val vocabularyAr: String,
    val vocabularyLatin: String,
) {
    fun authenticity(lang: AppLanguage): String = if (lang == AppLanguage.AR) authenticityAr else authenticityLatin
    fun context(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> contextAr
        AppLanguage.FR -> contextFr
        AppLanguage.EN -> contextEn
        AppLanguage.ES -> contextEs
    }
    fun vocabulary(lang: AppLanguage): String = if (lang == AppLanguage.AR) vocabularyAr else vocabularyLatin
}

/**
 * LOT 6 — Unified Istighfar & Hisn al-Muslim Catalog.
 *
 * Strict Religious Integrity Rule:
 * - Zero Quranic verses or hadiths written from memory!
 * - Quran verses are stored strictly as `(surah, ayah)` coordinates and loaded verbatim
 *   from the verified offline Room Quran database (`ayahs` table).
 * - All adhkar and formulas reuse ONLY verified entries already bundled in the repository
 *   (`IstighfarWidgetProvider.FORMULAS` and `IslamicCatalogExtras.allAdhkar`).
 * - Any requested category or canonical text absent from the local verified corpus
 *   (e.g., Sayyid al-Istighfar full text Bukhari 6306, Meals/Home/Mosque/Travel adhkar)
 *   is transparently marked as pending verified source import.
 */
object IstighfarAndHisnCatalog {

    val PERSONAL_GOAL_PRESETS: List<Int> = listOf(33, 100, 500, 1000)

    val coreFormulas = IstighfarWidgetProvider.FORMULAS

    /** Verified Quranic verse references loaded live from offline Room `ayahs` (Hafs + FR + EN). */
    val quranVerseRefs: List<QuranVerseRef> = listOf(
        QuranVerseRef(
            surah = 3, ayah = 135,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.VERSES),
            noteAr = "آية في سورة آل عمران تتعلق بطلب المغفرة",
            noteFr = "Verset de la sourate Âl-'Imrân sur la demande de pardon",
            noteEn = "Verse in Surah Al-Imran on seeking forgiveness",
            noteEs = "Versículo de la sura Ál 'Imrán sobre pedir perdón",
        ),
        QuranVerseRef(
            surah = 4, ayah = 110,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.VERSES),
            noteAr = "آية في سورة النساء عن الاستغفار والمغفرة",
            noteFr = "Verset de la sourate An-Nisâ' sur l'istighfar et le pardon",
            noteEn = "Verse in Surah An-Nisa on seeking Allah's forgiveness",
            noteEs = "Versículo de la sura An-Nisá sobre el perdón",
        ),
        QuranVerseRef(
            surah = 11, ayah = 3,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.VERSES),
            noteAr = "آية في سورة هود حول الاستغفار والتوبة",
            noteFr = "Verset de la sourate Hûd sur l'istighfar et le repentir",
            noteEn = "Verse in Surah Hud on forgiveness and repentance",
            noteEs = "Versículo de la sura Hud sobre el arrepentimiento",
        ),
        QuranVerseRef(
            surah = 14, ayah = 41,
            categories = setOf(IstighfarCategory.PARENTS, IstighfarCategory.BELIEVERS, IstighfarCategory.VERSES),
            noteAr = "دعاء قرآني بالمغفرة للوالدين وللمؤمنين",
            noteFr = "Invocation coranique pour le pardon des parents et des croyants",
            noteEn = "Quranic supplication for parents and believers",
            noteEs = "Súplica coránica por los padres y los creyentes",
        ),
        QuranVerseRef(
            surah = 39, ayah = 53,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.DISTRESS, IstighfarCategory.VERSES),
            noteAr = "آية الرجاء في سورة الزمر",
            noteFr = "Verset d'espérance et de miséricorde (sourate Az-Zumar)",
            noteEn = "Verse of hope and mercy in Surah Az-Zumar",
            noteEs = "Versículo de esperanza y misericordia (Az-Zumar)",
        ),
        QuranVerseRef(
            surah = 59, ayah = 10,
            categories = setOf(IstighfarCategory.BELIEVERS, IstighfarCategory.DECEASED, IstighfarCategory.VERSES),
            noteAr = "دعاء قرآني للمؤمنين السابقين بالإيمان",
            noteFr = "Invocation coranique pour les croyants qui nous ont précédés",
            noteEn = "Quranic supplication for believers who preceded us",
            noteEs = "Súplica coránica por los creyentes que nos precedieron",
        ),
        QuranVerseRef(
            surah = 66, ayah = 8,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.VERSES),
            noteAr = "آية التوبة النصوح في سورة التحريم",
            noteFr = "Verset sur le repentir sincère (sourate At-Tahrîm)",
            noteEn = "Verse on sincere repentance (Surah At-Tahrim)",
            noteEs = "Versículo sobre el arrepentimiento sincero (At-Tahrim)",
        ),
        QuranVerseRef(
            surah = 71, ayah = 10,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.VERSES),
            noteAr = "دعوة نوح عليه السلام إلى الاستغفار",
            noteFr = "Appel du prophète Noé à l'istighfar (sourate Nûh)",
            noteEn = "Prophet Nuh's call to seek forgiveness (Surah Nuh)",
            noteEs = "Llamado del profeta Noé al perdón (sura Nuh)",
        ),
        QuranVerseRef(
            surah = 110, ayah = 3,
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.VERSES),
            noteAr = "الأمر بالتسبيح والاستغفار في سورة النصر",
            noteFr = "Exhortation à la louange et au pardon (sourate An-Nasr)",
            noteEn = "Command to glorify and seek forgiveness (Surah An-Nasr)",
            noteEs = "Exhortación a la alabanza y al perdón (An-Nasr)",
        ),
    )

    /** Canonical texts explicitly pending verified local corpus import (NEVER written from memory). */
    val pendingReferences: List<PendingSourceReference> = listOf(
        PendingSourceReference(
            id = "sayyid_al_istighfar",
            titleAr = "سيد الاستغفار",
            titleFr = "Sayyid al-Istighfar (Maîtresse invocation de pardon)",
            titleEn = "Sayyid al-Istighfar (Chief supplication for forgiveness)",
            titleEs = "Sayyid al-Istighfar (Súplica principal de perdón)",
            referenceAr = "صحيح البخاري ٦٣٠٦",
            referenceLatin = "Sahih al-Bukhari 6306",
            categories = setOf(IstighfarCategory.REPENTANCE, IstighfarCategory.MORNING, IstighfarCategory.EVENING, IstighfarCategory.HADITHS),
            statusAr = "مرجع موثق قيد الاستيراد — لا يُكتب النص الكامل من الذاكرة حتى إضافته من مصدر معتمد.",
            statusFr = "Référence identifiée — le texte intégral n'est pas encore importé dans le corpus local vérifié et n'est donc pas écrit de mémoire.",
            statusEn = "Reference identified — full text is pending import from a verified primary corpus and is not recited from memory.",
            statusEs = "Referencia identificada — el texto completo está pendiente de importación desde un corpus verificado.",
        ),
        PendingSourceReference(
            id = "sahar_istighfar_hadith",
            titleAr = "أذكار وأحاديث الاستغفار في وقت السحر",
            titleFr = "Invocations & hadiths dédiés au temps de Sahar",
            titleEn = "Pre-dawn (Sahar) istighfar hadith texts",
            titleEs = "Textos de istighfar del alba (Sahar)",
            referenceAr = "مصادر الحديث المعتمدة (قيد الاستيراد)",
            referenceLatin = "Primary Hadith collections (import pending)",
            categories = setOf(IstighfarCategory.SAHAR, IstighfarCategory.HADITHS),
            statusAr = "يمكن قراءة الآيات المحملة محليًا مثل آل عمران ١٣٥ أو الذاريات من المصحف، بينما تبقى الأحاديث الكاملة قيد الاستيراد.",
            statusFr = "Consultez les versets locaux vérifiés ou le Coran hors ligne ; les textes complets de hadiths dédiés au Sahar restent à importer.",
            statusEn = "Use the verified offline Quran verses while dedicated Sahar hadith texts await corpus import.",
            statusEs = "Consulte los versículos verificados sin conexión mientras se importan los hadices de Sahar.",
        ),
        PendingSourceReference(
            id = "deceased_dua_bundle",
            titleAr = "أدعية الاستغفار للمتوفى",
            titleFr = "Invocations de pardon pour les défunts",
            titleEn = "Supplications for the deceased",
            titleEs = "Súplicas por los difuntos",
            referenceAr = "صحيح مسلم ٩٦٣ — قيد الاستيراد",
            referenceLatin = "Sahih Muslim 963 (import pending)",
            categories = setOf(IstighfarCategory.DECEASED, IstighfarCategory.HADITHS),
            statusAr = "الآية ٥٩:١٠ متوفرة مباشرة من المصحف المحلي، بينما النص الكامل للحديث قيد الاستيراد من مصدر موثق.",
            statusFr = "Le verset 59:10 est chargé localement depuis le Coran ; le texte intégral de l'invocation funéraire sera importé avec le module Janazah.",
            statusEn = "Verse 59:10 is loaded directly from the local Quran; the full funeral supplication awaits verified import.",
            statusEs = "El versículo 59:10 se carga del Corán local; la súplica funeraria completa espera importación verificada.",
        ),
    )

    /** Builds the enriched Hisn al-Muslim list exclusively from verified `IslamicCatalogExtras.allAdhkar`. */
    val hisnEntries: List<HisnEnrichedEntry> by lazy {
        IslamicCatalogExtras.allAdhkar.map { d ->
            val cats = mutableSetOf<HisnCategory>()
            when (d.category) {
                "morning" -> cats += HisnCategory.MORNING
                "evening" -> cats += HisnCategory.EVENING
                "after_prayer" -> cats += HisnCategory.AFTER_PRAYER
                "sleep" -> cats += HisnCategory.SLEEP
                "ruqya" -> cats += HisnCategory.ILLNESS
                "dua" -> cats += HisnCategory.DUA
            }
            if (d.id == "d4") cats += HisnCategory.DISTRESS
            if (d.id == "m5") cats += HisnCategory.EVENING

            val (authAr, authLatin) = parseAuthenticity(d.source)
            val (ctxAr, ctxFr, ctxEn, ctxEs) = contextForCategory(d.category, d.repeatCount)
            val (vocAr, vocLat) = vocabHintFor(d.id)

            HisnEnrichedEntry(
                id = d.id,
                raw = d,
                categories = cats,
                authenticityAr = authAr,
                authenticityLatin = authLatin,
                contextAr = ctxAr,
                contextFr = ctxFr,
                contextEn = ctxEn,
                contextEs = ctxEs,
                vocabularyAr = vocAr,
                vocabularyLatin = vocLat,
            )
        }
    }

    /** Categories explicitly shown as pending verified corpus import rather than fabricated. */
    val pendingHisnCategories: Set<HisnCategory> = setOf(
        HisnCategory.MEALS,
        HisnCategory.HOME,
        HisnCategory.MOSQUE,
        HisnCategory.TRAVEL,
    )

    private fun parseAuthenticity(source: String): Pair<String, String> = when {
        source.contains("Coran", ignoreCase = true) || source.contains("Quran", ignoreCase = true) ->
            "نص قرآني" to "Quranic text"
        source.contains("Bukhari", ignoreCase = true) || source.contains("Muslim", ignoreCase = true) ->
            "صحيح (الشيخان)" to "Sahih (Bukhari/Muslim)"
        source.contains("(Sahih)", ignoreCase = true) ->
            "موثق: صحيح" to "Documented: Sahih"
        source.contains("(Hasan)", ignoreCase = true) ->
            "موثق: حسن" to "Documented: Hasan"
        else ->
            "راجع المصدر المذكور" to "Check cited source"
    }

    private fun contextForCategory(cat: String, repeat: Int): Array<String> = when (cat) {
        "morning" -> arrayOf(
            "ذِكر يُقال صباحًا؛ العدد المدوّن ($repeat) بحسب المصدر المرفق أعلاه.",
            "Rappel du matin ; le nombre indiqué ($repeat) provient de la source citée.",
            "Morning remembrance; listed count ($repeat) follows the cited source.",
            "Recuerdo matutino; la repetición ($repeat) sigue la fuente citada.",
        )
        "evening" -> arrayOf(
            "ذِكر يُقال مساءً؛ العدد المدوّن ($repeat) بحسب المصدر المرفق أعلاه.",
            "Rappel du soir ; le nombre indiqué ($repeat) provient de la source citée.",
            "Evening remembrance; listed count ($repeat) follows the cited source.",
            "Recuerdo vespertino; la repetición ($repeat) sigue la fuente citada.",
        )
        "after_prayer" -> arrayOf(
            "ذِكر مأثور بعد التسليم من الصلاة المكتوبة.",
            "Rappel prophétique après le salam final de la prière obligatoire.",
            "Prophetic remembrance recited after concluding the obligatory prayer.",
            "Recuerdo profético tras concluir la oración obligatoria.",
        )
        "sleep" -> arrayOf(
            "ذِكر يُقال عند النوم؛ مع التثبت من التكرار في المصدر المرجعي.",
            "Invocation du coucher ; vérifier les variantes éventuelles dans l'édition source.",
            "Bedtime remembrance; check variants in the cited primary collection.",
            "Recuerdo al dormir; verifique variantes en la fuente citada.",
        )
        "ruqya" -> arrayOf(
            "من أذكار الرقية وطلب الشفاء بإذن الله مع التوكل والأخذ بالأسباب.",
            "Invocation de protection et de guérison (Ruqya) avec confiance en Allah.",
            "Supplication for protection and healing (Ruqyah) alongside worldly care.",
            "Súplica de protección y sanación (Ruqyah) con confianza en Allah.",
        )
        else -> arrayOf(
            "دعاء مأثور؛ يمكن حفظه في المفضلة ومراجعته مع المصدر.",
            "Invocation documentée ; ajoutable aux favoris avec sa référence.",
            "Documented supplication; saveable to favorites with its source reference.",
            "Súplica documentada; guardable en favoritos con su referencia.",
        )
    }

    private fun vocabHintFor(id: String): Pair<String, String> = when (id) {
        "ap1" -> "السلام: اسم من أسماء الله يدل على السلامة والكمال." to "As-Salam : nom divin évoquant la paix et l'intégrité parfaite."
        "ap2" -> "التسبيح تنزيه الله، والتحميد شكره والثناء عليه، والتكبير تعظيمه." to "Tasbih (glorification), Tahmid (louange), Takbir (grandeur divine)."
        "m1", "e1" -> "الملك لله: اعتراف بتمام تدبير الله للكون في الصباح والمساء." to "Al-mulku lillah : reconnaissance de la souveraineté divine."
        "m2" -> "سبحان الله وبحمده: جمع بين تنزيه الله وحمده." to "SubhanAllah wa bihamdihi : unit glorification et louange."
        "d4" -> "الهم يتعلق بالمستقبل، والحزن يتعلق بما مضى." to "Hamm : souci du futur ; Hazan : tristesse du passé."
        "d6" -> "الموازنة بين الذكر والشكر وإحسان العبادة." to "Équilibre entre rappel (dhikr), gratitude (shukr) et excellence ('ibadah)."
        else -> "تأمل معاني الألفاظ العربية مع مراجعة الشرح المعتمد في كتب شروح الحديث." to "Méditez le vocabulaire arabe en vous référant aux commentaires classiques."
    }
}
