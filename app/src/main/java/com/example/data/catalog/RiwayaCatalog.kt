package com.example.data.catalog

/**
 * Authentic Quranic Riwayat (canonical reading transmissions).
 * ONLY riwayat with a verified bundled corpus or verified download endpoint are exposed as selectable.
 * Hafs and Warsh are bundled 100% offline (114 surahs / 6,236 ayahs each).
 */
data class RiwayaInfo(
    val id: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val imamAr: String,
    val edition: String,
    val source: String,
    val license: String,
    val numberingSystem: String,
    val bundledAsset: String?, // non-null if 100% offline inside APK assets
    val downloadUrl: String?,  // verified JSON CDN URL if downloadable
    val compatibleReciterIds: List<String>,
    val availability: String,  // "BUNDLED_OFFLINE", "DOWNLOADABLE"
    val estimatedBytes: Long,
    val notes: String,
) {
    fun name(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> nameAr
        com.example.i18n.AppLanguage.FR -> nameFr
        com.example.i18n.AppLanguage.EN -> nameEn
        com.example.i18n.AppLanguage.ES -> nameEn
    }

    fun localizedNumberingSystem(lang: com.example.i18n.AppLanguage, arabicDigits: Boolean): String {
        val raw = when (lang) {
            com.example.i18n.AppLanguage.AR -> if (numberingSystem.startsWith("Kufi")) "العدّ الكوفي (6236 آية)" else "موافق لـ 6236 موضعاً (المرجع الموثق)"
            com.example.i18n.AppLanguage.FR -> numberingSystem
            com.example.i18n.AppLanguage.EN -> if (numberingSystem.startsWith("Kufi")) "Kufi count (6,236 verses)" else "Aligned to 6,236 entries (verified reference)"
            com.example.i18n.AppLanguage.ES -> if (numberingSystem.startsWith("Kufi")) "Cómputo Kufi (6.236 aleyas)" else "Alineado a 6.236 entradas (referencia verificada)"
        }
        return com.example.i18n.convertDigits(raw, arabicDigits)
    }

    fun localizedNotes(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> when (id) {
            "hafs" -> "النص الكامل (١١٤ سورة / ٦٢٣٦ آية) مدمج بالكامل دون اتصال منذ التشغيل الأول."
            "warsh" -> "الرواية المنتشرة في المغرب العربي وإفريقيا. النص الكامل مدمج دون اتصال (تنبيه: التلاوات الصوتية الافتراضية برواية حفص)."
            else -> "متاحة للتحميل للاستعمال دون اتصال (نص عربي خالص)."
        }
        com.example.i18n.AppLanguage.FR -> notes
        com.example.i18n.AppLanguage.EN -> when (id) {
            "hafs" -> "Full 114 surahs / 6,236 verses bundled 100% offline from first launch."
            "warsh" -> "Widely recited across Morocco and the Maghreb. Full corpus bundled offline (note: default audio streams follow Hafs)."
            else -> "Available for offline download (Arabic text only)."
        }
        com.example.i18n.AppLanguage.ES -> when (id) {
            "hafs" -> "Corpus completo de 114 suras / 6.236 aleyas integrado sin conexión desde el primer inicio."
            "warsh" -> "Lectura extendida en Marruecos y el Magreb. Corpus completo sin conexión (nota: los audios predeterminados son en Hafs)."
            else -> "Disponible para descarga sin conexión (solo texto árabe)."
        }
    }
}

object RiwayaCatalog {
    const val HAFS_ID = "hafs"
    const val WARSH_ID = "warsh"

    val allRiwayat: List<RiwayaInfo> = listOf(
        RiwayaInfo(
            id = HAFS_ID,
            nameAr = "حفص عن عاصم",
            nameFr = "Hafs 'an 'Asim",
            nameEn = "Hafs 'an 'Asim",
            imamAr = "عاصم الكوفي",
            edition = "quran-uthmani",
            source = "Al-Quran Cloud / Tanzil Uthmani (réf. Complexe du Roi Fahd)",
            license = "CC-BY Tanzil / Référence religieuse publique",
            numberingSystem = "Kufi (6 236 versets)",
            bundledAsset = "quran_hafs.json.gz",
            downloadUrl = "https://api.alquran.cloud/v1/quran/quran-uthmani",
            compatibleReciterIds = listOf("ar.alafasy", "ar.husary", "ar.minshawi", "ar.abdulbasitmurattal", "ar.abdurrahmaansudais", "ar.shaatree", "ar.yasseraldossari"),
            availability = "BUNDLED_OFFLINE",
            estimatedBytes = 1_523_811L,
            notes = "Corpus intégral 114 sourates / 6 236 versets intégré hors ligne dès le premier lancement."
        ),
        RiwayaInfo(
            id = WARSH_ID,
            nameAr = "ورش عن نافع",
            nameFr = "Warsh 'an Nafi'",
            nameEn = "Warsh 'an Nafi'",
            imamAr = "نافع المدني",
            edition = "ara-quranwarsh",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Aligné sur 6 236 entrées (référence api)",
            bundledAsset = "quran_warsh.json.gz",
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-quranwarsh.min.json",
            compatibleReciterIds = listOf("ar.husary", "ar.alafasy"),
            availability = "BUNDLED_OFFLINE",
            estimatedBytes = 1_504_944L,
            notes = "Lecture répandue au Maroc et au Maghreb. Corpus intégral 114 sourates / 6 236 versets intégré hors ligne. Note : les flux audio Al-Quran Cloud par défaut sont en Hafs."
        ),
        RiwayaInfo(
            id = "qaloon",
            nameAr = "قالون عن نافع",
            nameFr = "Qaloon 'an Nafi'",
            nameEn = "Qaloon 'an Nafi'",
            imamAr = "نافع المدني",
            edition = "ara-quranqaloon",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Aligné sur 6 236 entrées (référence api)",
            bundledAsset = null,
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-quranqaloon.min.json",
            compatibleReciterIds = emptyList(),
            availability = "DOWNLOADABLE",
            estimatedBytes = 1_550_000L,
            notes = "Disponible au téléchargement hors ligne (texte arabe seul). Aucun audio Qaloon vérifié intégré."
        ),
        RiwayaInfo(
            id = "shuba",
            nameAr = "شعبة عن عاصم",
            nameFr = "Shu'bah 'an 'Asim",
            nameEn = "Shu'bah 'an 'Asim",
            imamAr = "عاصم الكوفي",
            edition = "ara-quranshouba",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Kufi (6 236 versets)",
            bundledAsset = null,
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-quranshouba.min.json",
            compatibleReciterIds = emptyList(),
            availability = "DOWNLOADABLE",
            estimatedBytes = 1_520_000L,
            notes = "Disponible au téléchargement hors ligne (texte arabe seul)."
        ),
        RiwayaInfo(
            id = "doori",
            nameAr = "الدوري عن أبي عمرو",
            nameFr = "Ad-Duri 'an Abi 'Amr",
            nameEn = "Ad-Duri 'an Abi 'Amr",
            imamAr = "أبو عمرو البصري",
            edition = "ara-qurandoori",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Aligné sur 6 236 entrées (référence api)",
            bundledAsset = null,
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-qurandoori.min.json",
            compatibleReciterIds = emptyList(),
            availability = "DOWNLOADABLE",
            estimatedBytes = 1_520_000L,
            notes = "Disponible au téléchargement hors ligne (texte arabe seul)."
        ),
        RiwayaInfo(
            id = "soosi",
            nameAr = "السوسي عن أبي عمرو",
            nameFr = "As-Susi 'an Abi 'Amr",
            nameEn = "As-Susi 'an Abi 'Amr",
            imamAr = "أبو عمرو البصري",
            edition = "ara-quransoosi",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Aligné sur 6 236 entrées (référence api)",
            bundledAsset = null,
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-quransoosi.min.json",
            compatibleReciterIds = emptyList(),
            availability = "DOWNLOADABLE",
            estimatedBytes = 1_520_000L,
            notes = "Disponible au téléchargement hors ligne (texte arabe seul)."
        ),
        RiwayaInfo(
            id = "bazzi",
            nameAr = "البزي عن ابن كثير",
            nameFr = "Al-Bazzi 'an Ibn Kathir",
            nameEn = "Al-Bazzi 'an Ibn Kathir",
            imamAr = "ابن كثير المكي",
            edition = "ara-quranbazzi",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Aligné sur 6 236 entrées (référence api)",
            bundledAsset = null,
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-quranbazzi.min.json",
            compatibleReciterIds = emptyList(),
            availability = "DOWNLOADABLE",
            estimatedBytes = 1_520_000L,
            notes = "Disponible au téléchargement hors ligne (texte arabe seul)."
        ),
        RiwayaInfo(
            id = "qumbul",
            nameAr = "قنبل عن ابن كثير",
            nameFr = "Qunbul 'an Ibn Kathir",
            nameEn = "Qunbul 'an Ibn Kathir",
            imamAr = "ابن كثير المكي",
            edition = "ara-quranqumbul",
            source = "Complexe du Roi Fahd via fawazahmed0/quran-api",
            license = "Référence religieuse publique / Open Quran API",
            numberingSystem = "Aligné sur 6 236 entrées (référence api)",
            bundledAsset = null,
            downloadUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/ara-quranqumbul.min.json",
            compatibleReciterIds = emptyList(),
            availability = "DOWNLOADABLE",
            estimatedBytes = 1_520_000L,
            notes = "Disponible au téléchargement hors ligne (texte arabe seul)."
        ),
    )

    /**
     * Other canonical transmissions studied but NOT yet exposed as selectable because
     * no verified digital text file is currently integrated from the CDN.
     */
    val unavailableStudyNote = "Autres transmissions des dix lectures (Ibn 'Amir : Hisham/Ibn Dhakwan, Hamzah : Khalaf/Khallad, Al-Kisa'i, Abu Ja'far, Ya'qub, Khalaf al-'Ashir) : non proposées à la sélection tant qu'un corpus numérique vérifié n'est pas intégré."

    fun unavailableStudyNoteFor(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> "بقية القراءات العشر (ابن عامر: هشام وابن ذكوان، وحمزة: خلف وخلاد، والكسائي، وأبو جعفر، ويعقوب، وخلف العاشر): غير متاحة للاختيار حتى يُعتمد لها نص رقمي موثق بالكامل."
        com.example.i18n.AppLanguage.FR -> unavailableStudyNote
        com.example.i18n.AppLanguage.EN -> "Other transmissions of the Ten Qira'at (Ibn 'Amir, Hamzah, Al-Kisa'i, Abu Ja'far, Ya'qub, Khalaf): not offered for selection until a verified digital corpus is integrated."
        com.example.i18n.AppLanguage.ES -> "Otras transmisiones de las diez lecturas (Ibn 'Amir, Hamzah, Al-Kisa'i, Abu Ya'far, Ya'qub, Jalaf): no disponibles hasta integrar un corpus digital verificado."
    }

    fun byId(id: String): RiwayaInfo = allRiwayat.find { it.id == id } ?: allRiwayat.first()
}
