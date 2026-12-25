package com.example.domain

import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import java.util.Calendar

/**
 * Pure domain model for the Prophetic Companion (رفيق السُّنَّة النبوية).
 * Encapsulates the daily routines, Rawatib prayers, adhkar, prophetic manners (adab),
 * night rituals, and dynamic time-based recommendations of Prophet Muhammad ﷺ.
 */
object PropheticCompanionModel {

    enum class PropheticMoment(
        val id: String,
        val titleAr: String,
        val titleFr: String,
        val titleEn: String,
        val hadithQuoteAr: String,
        val hadithQuoteFr: String,
        val hadithQuoteEn: String,
        val hadithSource: String,
        val priorityActionKey: String,
        val priorityActionTitleAr: String,
        val priorityActionTitleFr: String,
        val priorityActionTitleEn: String,
        val priorityRoute: String,
        val recommendedSurah: Int? = null,
    ) {
        FAJR_BUKUR(
            id = "fajr_bukur",
            titleAr = "الفجر والتبكير · بركة أول النهار",
            titleFr = "Aube & Bénédiction matinale (Al-Bukur)",
            titleEn = "Dawn & Morning Blessings (Al-Bukur)",
            hadithQuoteAr = "« اللَّهُمَّ بَارِكْ لِأُمَّتِي فِي بُكُورِهَا »",
            hadithQuoteFr = "« Ô Allah, bénis ma communauté dans son réveil matinal »",
            hadithQuoteEn = "« O Allah, bless my nation in its early mornings »",
            hadithSource = "أبو داود 2606 · الترمذي 1212",
            priorityActionKey = "adhkar_morning",
            priorityActionTitleAr = "أذكار الصباح كاملة",
            priorityActionTitleFr = "Réciter les Adhkar du matin",
            priorityActionTitleEn = "Recite morning Adhkar",
            priorityRoute = "library",
            recommendedSurah = null
        ),
        DUHA_KASB(
            id = "duha_kasb",
            titleAr = "الضحى والسعي الحلال · صلاة الأوابين",
            titleFr = "Matinée, Duha & Travail sincère",
            titleEn = "Forenoon, Duha & Sincere Work",
            hadithQuoteAr = "« يُصْبِحُ عَلَى كُلِّ سُلَامَى مِنْ أَحَدِكُمْ صَدَقَةٌ... وَيُجْزِئُ مِنْ ذَلِكَ رَكْعَتَانِ يَرْكَعُهُمَا مِنَ الضُّحَى »",
            hadithQuoteFr = "« Chaque matin, une aumône est due pour chacune de vos articulations... et deux unités de Duha suffisent à cela »",
            hadithQuoteEn = "« Charity is due from every limb each morning... and two units of Duha suffice for all of that »",
            hadithSource = "صحيح مسلم 720",
            priorityActionKey = "sunnah_duha",
            priorityActionTitleAr = "أداء صلاة الضحى (2 إلى 8 ركعات)",
            priorityActionTitleFr = "Prier la Salât ad-Duha (2 à 8 unités)",
            priorityActionTitleEn = "Pray Salat ad-Duha (2 to 8 rak'ahs)",
            priorityRoute = "prayers",
            recommendedSurah = null
        ),
        ZAWAL_QAYLULA(
            id = "zawal_qaylula",
            titleAr = "الزوال والظهر · فتح أبواب السماء والقيلولة",
            titleFr = "Méridien, Dhuhr & Courte sieste (Al-Qaylula)",
            titleEn = "Midday, Dhuhr & Short Rest (Al-Qaylula)",
            hadithQuoteAr = "« إنَّها ساعةٌ تُفتَحُ فيها أبوابُ السماءِ وأحبُّ أن يصعدَ لي فيها عملٌ صالحٌ »",
            hadithQuoteFr = "« C'est une heure où les portes du ciel s'ouvrent, et j'aime qu'une œuvre pieuse y monte pour moi »",
            hadithQuoteEn = "« It is an hour when the gates of heaven open, and I love for a good deed to ascend for me »",
            hadithSource = "سنن الترمذي 478 (في 4 ركعات قبل الظهر)",
            priorityActionKey = "sunnah_dhuhr_before_4",
            priorityActionTitleAr = "4 ركعات سنة قبل الظهر",
            priorityActionTitleFr = "4 unités Sunnah avant Dhuhr",
            priorityActionTitleEn = "4 Sunnah units before Dhuhr",
            priorityRoute = "prayers",
            recommendedSurah = null
        ),
        ASR_MASA(
            id = "asr_masa",
            titleAr = "العصر والمساء · حصن النفس وأذكار المساء",
            titleFr = "Après-midi & Adhkar du soir (Al-Masa)",
            titleEn = "Afternoon & Evening Invocations (Al-Masa)",
            hadithQuoteAr = "« رَحِمَ اللَّهُ امْرَأً صَلَّى قَبْلَ العَصْرِ أَرْبَعاً »",
            hadithQuoteFr = "« Qu'Allah fasse miséricorde à qui prie 4 unités avant l'Asr »",
            hadithQuoteEn = "« May Allah show mercy to one who prays 4 units before Asr »",
            hadithSource = "أبو داود 1271 · الترمذي 430",
            priorityActionKey = "adhkar_evening",
            priorityActionTitleAr = "أذكار المساء والاستغفار",
            priorityActionTitleFr = "Réciter les Adhkar du soir",
            priorityActionTitleEn = "Recite evening Adhkar",
            priorityRoute = "library",
            recommendedSurah = null
        ),
        MAGHRIB_ISHA(
            id = "maghrib_isha",
            titleAr = "المغرب والعشاء · صلة الأرحام والسنن الرواتب",
            titleFr = "Crépuscule, Maghrib & Famille",
            titleEn = "Dusk, Maghrib & Family Bonds",
            hadithQuoteAr = "« مَن صلّى في يومٍ ثِنتَي عَشْرَةَ رَكعةً سِوى الفَريضَةِ بُنِيَ لَه بَيتٌ فِي الجَنَّةِ »",
            hadithQuoteFr = "« Quiconque prie 12 unités surérogatoires régulières par jour se verra bâtir une demeure au Paradis »",
            hadithQuoteEn = "« Whoever prays 12 regular voluntary units in a day will have a house built for him in Paradise »",
            hadithSource = "صحيح مسلم 728 (عن أم حبيبة)",
            priorityActionKey = "sunnah_maghrib_after_2",
            priorityActionTitleAr = "سنة المغرب وركعتا العشاء",
            priorityActionTitleFr = "Sunan de Maghrib et d'Isha",
            priorityActionTitleEn = "Sunan of Maghrib & Isha",
            priorityRoute = "prayers",
            recommendedSurah = null
        ),
        LAYL_WITR(
            id = "layl_witr",
            titleAr = "الليل والوتر وسنة النوم النبوية",
            titleFr = "Nuit, Witr & Coucher Prophétique",
            titleEn = "Night, Witr & Prophetic Sleep",
            hadithQuoteAr = "« اجْعَلُوا آخِرَ صَلَاتِكُمْ بِاللَّيْلِ وِتْراً »",
            hadithQuoteFr = "« Faites que votre dernière prière de la nuit soit le Witr (impair) »",
            hadithQuoteEn = "« Make the last of your prayers at night an odd unit (Witr) »",
            hadithSource = "صحيح البخاري 998 · مسلم 751",
            priorityActionKey = "sunnah_witr",
            priorityActionTitleAr = "صلاة الوتر وأذكار النوم النبوية",
            priorityActionTitleFr = "Prière du Witr & Adhkar du sommeil",
            priorityActionTitleEn = "Witr prayer & Prophetic sleep adhkar",
            priorityRoute = "tasbih",
            recommendedSurah = 67 // Al-Mulk
        );

        fun title(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> titleAr
            AppLanguage.EN, AppLanguage.ES -> titleEn
            else -> titleFr
        }

        fun hadithQuote(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> hadithQuoteAr
            AppLanguage.EN, AppLanguage.ES -> hadithQuoteEn
            else -> hadithQuoteFr
        }

        fun priorityActionTitle(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> priorityActionTitleAr
            AppLanguage.EN, AppLanguage.ES -> priorityActionTitleEn
            else -> priorityActionTitleFr
        }
    }

    enum class PropheticSunnahCategory(
        val id: String,
        val labelAr: String,
        val labelFr: String,
        val labelEn: String,
    ) {
        ALL("all", "الكل", "Toutes", "All"),
        PRAYERS_RAWATIB("prayers", "السنن والرواتب", "Prières & Rawâtib", "Sunnah Prayers"),
        DHIKR_ADHKAR("dhikr", "الأذكار والأوراد", "Adhkâr & Évocations", "Dhikr & Remembrance"),
        AKHLAQ_ADAB("adab", "الأخلاق والآداب", "Comportement & Adab", "Character & Ethics"),
        SLEEP_NIGHT("sleep", "النوم وقيام الليل", "Nuit & Coucher", "Night & Sleep");

        fun label(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> labelAr
            AppLanguage.EN -> labelEn
            AppLanguage.ES -> when (this) {
                ALL -> "Todas"
                PRAYERS_RAWATIB -> "Oraciones Sunnah"
                DHIKR_ADHKAR -> "Dhikr y Súplicas"
                AKHLAQ_ADAB -> "Carácter y Modales"
                SLEEP_NIGHT -> "Noche y Sueño"
            }
            else -> labelFr
        }
    }

    data class PropheticSunnahItem(
        val id: String,
        val category: PropheticSunnahCategory,
        val titleAr: String,
        val titleFr: String,
        val titleEn: String,
        val descriptionAr: String,
        val descriptionFr: String,
        val descriptionEn: String,
        val hadithProof: String,
        val actionRoute: String? = null,
        val actionSurah: Int? = null,
        val isRawatib: Boolean = false,
        val isFridayOnly: Boolean = false,
        val isFastingSunnah: Boolean = false,
    ) {
        fun title(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> titleAr
            AppLanguage.EN, AppLanguage.ES -> titleEn
            else -> titleFr
        }

        fun description(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> descriptionAr
            AppLanguage.EN, AppLanguage.ES -> descriptionEn
            else -> descriptionFr
        }
    }

    /**
     * Master catalog of authentic Prophetic Sunan to guide users throughout their day.
     */
    val allSunanItems: List<PropheticSunnahItem> = listOf(
        // ---- 1. PRIÈRES RAWATIB & NAWAFIL (Palais au Paradis: 12 unités) ----
        PropheticSunnahItem(
            id = "sunnah_fajr_2",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "سنة الفجر (ركعتان خفيفتان)",
            titleFr = "2 unités Sunnah avant Fajr",
            titleEn = "2 Sunnah units before Fajr",
            descriptionAr = "ركعتان خفيفتان قبل صلاة الصبح، يقرأ فيهما بالكافرون والإخلاص.",
            descriptionFr = "Deux unités légères avant la prière du Fajr (avec sourates Al-Kafirun et Al-Ikhlas).",
            descriptionEn = "Two light units before Fajr prayer (reciting Al-Kafirun and Al-Ikhlas).",
            hadithProof = "« ركعتا الفجر خيرٌ من الدنيا وما فيها » — صحيح مسلم 725",
            actionRoute = "prayers",
            isRawatib = true
        ),
        PropheticSunnahItem(
            id = "sunnah_dhuhr_before_4",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "4 ركعات سنة قبل الظهر",
            titleFr = "4 unités Sunnah avant Dhuhr",
            titleEn = "4 Sunnah units before Dhuhr",
            descriptionAr = "أربع ركعات بتسليمتين بعد الزوال وقبل فرض الظهر.",
            descriptionFr = "Quatre unités en deux salutations après le méridien et avant l'obligation de Dhuhr.",
            descriptionEn = "Four units in pairs after the zenith and before the Dhuhr prayer.",
            hadithProof = "« ساعة تفتح فيها أبواب السماء وأحب أن يصعد لي فيها عمل صالح » — الترمذي 478",
            actionRoute = "prayers",
            isRawatib = true
        ),
        PropheticSunnahItem(
            id = "sunnah_dhuhr_after_2",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "ركعتان سنة بعد الظهر",
            titleFr = "2 unités Sunnah après Dhuhr",
            titleEn = "2 Sunnah units after Dhuhr",
            descriptionAr = "ركعتان راتبتان بعد فرض الظهر تكملة لسنن اليوم.",
            descriptionFr = "Deux unités régulières après le Dhuhr pour parfaire la Sunnah quotidienne.",
            descriptionEn = "Two regular units after Dhuhr completing the daily rawatib.",
            hadithProof = "« من حافظ على أربع قبل الظهر وأربع بعدها حرّمه الله على النار » — الترمذي 428",
            actionRoute = "prayers",
            isRawatib = true
        ),
        PropheticSunnahItem(
            id = "sunnah_duha",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "صلاة الضحى (2 إلى 8 ركعات)",
            titleFr = "Salât ad-Duha (2 à 8 unités)",
            titleEn = "Salat ad-Duha (2 to 8 units)",
            descriptionAr = "صلاة الأوابين في الضحى تؤدي شكر الـ 360 مفصلاً في جسد الإنسان.",
            descriptionFr = "La prière des repentants en milieu de matinée, aumône pour les 360 articulations.",
            descriptionEn = "Prayer of the penitent in forenoon, charity for all 360 bodily joints.",
            hadithProof = "« أوصاني خليلي بثلاث... وركعتي الضحى » — صحيح البخاري 1981",
            actionRoute = "prayers",
            isRawatib = false
        ),
        PropheticSunnahItem(
            id = "sunnah_asr_before_4",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "4 ركعات سنة قبل العصر",
            titleFr = "4 unités Sunnah avant l'Asr",
            titleEn = "4 Sunnah units before Asr",
            descriptionAr = "سنة مستحبة ينال فاعلها دعاء النبي ﷺ بالرحمة.",
            descriptionFr = "Sunnah hautement recommandée bénéficiant de l'invocation de miséricorde du Prophète ﷺ.",
            descriptionEn = "Recommended Sunnah rewarded with the Prophet's ﷺ supplication of mercy.",
            hadithProof = "« رحم الله امرأً صلّى قبل العصر أربعاً » — أبو داود 1271",
            actionRoute = "prayers",
            isRawatib = false
        ),
        PropheticSunnahItem(
            id = "sunnah_maghrib_after_2",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "ركعتان سنة بعد المغرب",
            titleFr = "2 unités Sunnah après Maghrib",
            titleEn = "2 Sunnah units after Maghrib",
            descriptionAr = "من الرواتب المؤكدة التي حافظ عليها النبي ﷺ حضراً وسفراً.",
            descriptionFr = "Parmi les Rawatib confirmées que le Prophète ﷺ accomplissait régulièrement.",
            descriptionEn = "Confirmed regular Sunnah constantly performed by the Prophet ﷺ.",
            hadithProof = "« كان يصلي بعد المغرب ركعتين في بيته » — صحيح البخاري 937",
            actionRoute = "prayers",
            isRawatib = true
        ),
        PropheticSunnahItem(
            id = "sunnah_isha_after_2",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "ركعتان سنة بعد العشاء",
            titleFr = "2 unités Sunnah après l'Isha",
            titleEn = "2 Sunnah units after Isha",
            descriptionAr = "الركعتان الأخيرتان من الـ 12 ركعة راتبة لبناء بيت في الجنة.",
            descriptionFr = "Les deux dernières unités des 12 Rawatib garantissant une demeure au Paradis.",
            descriptionEn = "The concluding two units of the 12 daily Rawatib for a palace in Jannah.",
            hadithProof = "« وركعتين بعد العشاء » — صحيح البخاري 1180 · مسلم 729",
            actionRoute = "prayers",
            isRawatib = true
        ),
        PropheticSunnahItem(
            id = "sunnah_witr",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "صلاة الوتر (ختام صلاة الليل)",
            titleFr = "Prière du Witr (1 à 3 unités impaires)",
            titleEn = "Witr Prayer (1 to 3 odd units)",
            descriptionAr = "أكد السنن النبوية، تختم بها صلوات الليل قبل النوم أو في السحر.",
            descriptionFr = "La plus confirmée des prières volontaires, clôturant les prières de la nuit.",
            descriptionEn = "The most confirmed voluntary prayer, concluding all night prayers.",
            hadithProof = "« اجعلوا آخر صلاتكم بالليل وتراً » — صحيح البخاري 998",
            actionRoute = "prayers",
            isRawatib = false
        ),
        PropheticSunnahItem(
            id = "sunnah_tahajjud",
            category = PropheticSunnahCategory.PRAYERS_RAWATIB,
            titleAr = "قيام الليل والتهجد في السحر",
            titleFr = "Qiyâm al-Layl & Tahajjud en fin de nuit",
            titleEn = "Qiyam al-Layl & Tahajjud before dawn",
            descriptionAr = "شرف المؤمن ودأب الصالحين في الثلث الأخير من الليل.",
            descriptionFr = "L'honneur du croyant et la coutume des vertueux dans le dernier tiers de la nuit.",
            descriptionEn = "The honor of the believer and the habit of the righteous in the last third of the night.",
            hadithProof = "« أفضل الصلاة بعد الفريضة صلاة الليل » — صحيح مسلم 1163",
            actionRoute = "prayers",
            isRawatib = false
        ),

        // ---- 2. ADHKAR & ÉVOCATIONS DU PROPHÈTE ﷺ ----
        PropheticSunnahItem(
            id = "adhkar_morning",
            category = PropheticSunnahCategory.DHIKR_ADHKAR,
            titleAr = "أذكار الصباح كاملة",
            titleFr = "Adhkar du matin (Protection & Tawheed)",
            titleEn = "Morning Adhkar (Protection & Tawheed)",
            descriptionAr = "سيد الاستغفار، آية الكرسي، المعوذات، وأدعية الصباح النبوية.",
            descriptionFr = "Sayyid al-Istighfar, Ayat al-Kursi, les 3 protectrices et invocations du matin.",
            descriptionEn = "Sayyid al-Istighfar, Ayat al-Kursi, the 3 protective surahs and morning duas.",
            hadithProof = "« مَن قالها حين يصبح موقناً بها فمات من يومه دخل الجنة » — صحيح البخاري 6306",
            actionRoute = "library"
        ),
        PropheticSunnahItem(
            id = "adhkar_evening",
            category = PropheticSunnahCategory.DHIKR_ADHKAR,
            titleAr = "أذكار المساء والاستعاذة",
            titleFr = "Adhkar du soir (Protection jusqu'à l'aube)",
            titleEn = "Evening Adhkar (Protection until dawn)",
            descriptionAr = "حصن المسلم اليومي قبل غروب الشمس وبعد العصر.",
            descriptionFr = "La forteresse du musulman avant le coucher du soleil et après l'Asr.",
            descriptionEn = "The daily fortress of the Muslim before sunset and after Asr.",
            hadithProof = "« أَعُوذُ بِكَلِمَاتِ اللهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ » — صحيح مسلم 2709",
            actionRoute = "library"
        ),
        PropheticSunnahItem(
            id = "dhikr_istighfar_100",
            category = PropheticSunnahCategory.DHIKR_ADHKAR,
            titleAr = "الاستغفار اليومي (100 مرة)",
            titleFr = "100x Istighfâr quotidien",
            titleEn = "100x Daily Istighfar",
            descriptionAr = "«أستغفر الله وأتوب إليه» كفارة للذنوب وتفريج للكروب.",
            descriptionFr = "« Astaghfirullah wa atoobu ilayh » pour effacer les péchés et dissiper les soucis.",
            descriptionEn = "« Astaghfirullah wa atoobu ilayh » to forgive sins and remove worries.",
            hadithProof = "« وإني لأستغفر الله في اليوم مائة مرة » — صحيح مسلم 2075",
            actionRoute = "tasbih"
        ),
        PropheticSunnahItem(
            id = "dhikr_salawat_100",
            category = PropheticSunnahCategory.DHIKR_ADHKAR,
            titleAr = "الصلاة على النبي ﷺ (100 مرة)",
            titleFr = "100x Prières sur le Prophète ﷺ (Salawat)",
            titleEn = "100x Prayers upon the Prophet ﷺ",
            descriptionAr = "«اللهم صل وسلم على نبينا محمد» تنال بها شفاعته و10 صلوات من الله.",
            descriptionFr = "« Allahumma salli wa sallim 'ala nabiyyina Muhammad » garantissant son intercession.",
            descriptionEn = "« Allahumma salli wa sallim 'ala nabiyyina Muhammad » earning his intercession.",
            hadithProof = "« مَن صلّى عليّ صلاةً واحدة صلّى الله عليه بها عشراً » — صحيح مسلم 384",
            actionRoute = "tasbih"
        ),
        PropheticSunnahItem(
            id = "dhikr_tasbih_100",
            category = PropheticSunnahCategory.DHIKR_ADHKAR,
            titleAr = "100 مرة سبحان الله وبحمده",
            titleFr = "100x « Subhân Allâhi wa bihamdih »",
            titleEn = "100x « Subhan Allahi wa bihamdih »",
            descriptionAr = "تُغفر بها الخطايا وإن كانت كزبد البحر، وخير ما يأتي به عبد يوم القيامة.",
            descriptionFr = "Pardonne les péchés même nombreux comme l'écume de la mer.",
            descriptionEn = "Forgives sins even if like the foam of the sea.",
            hadithProof = "« حُطّت خطاياه وإن كانت مثل زبد البحر » — صحيح مسلم 2691",
            actionRoute = "tasbih"
        ),

        // ---- 3. ADAB & COMPORTEMENT PROPHÉTIQUE ----
        PropheticSunnahItem(
            id = "adab_smile",
            category = PropheticSunnahCategory.AKHLAQ_ADAB,
            titleAr = "التبسم في وجه الناس ولين الجانب",
            titleFr = "Sourire fraternel & douceur (Sadaqah)",
            titleEn = "Brotherly Smile & Gentle Manner",
            descriptionAr = "كان النبي ﷺ أكثر الناس تبسماً وبشاشة وطلاقة وجه.",
            descriptionFr = "Le Prophète ﷺ était le plus souriant et accueillant des hommes.",
            descriptionEn = "The Prophet ﷺ was the most smiling and cheerful of people.",
            hadithProof = "« تبسُّمك في وجه أخيك لك صدقة » — جامع الترمذي 1956",
            actionRoute = null
        ),
        PropheticSunnahItem(
            id = "adab_sadaqah",
            category = PropheticSunnahCategory.AKHLAQ_ADAB,
            titleAr = "صدقة يومية (ولو بشق تمرة أو مساعدة)",
            titleFr = "Aumône ou entraide quotidienne",
            titleEn = "Daily Charity or Helping Hand",
            descriptionAr = "بذل المعروف أو مساعدة محتاج أو إطعام طعام ولو يسيراً.",
            descriptionFr = "Faire le bien, aider quelqu'un dans le besoin ou donner ne serait-ce qu'une demi-datte.",
            descriptionEn = "Doing good, helping someone in need or giving even half a date.",
            hadithProof = "« اتّقوا النار ولو بشقّ تمرة » — صحيح البخاري 1417",
            actionRoute = "zakat"
        ),
        PropheticSunnahItem(
            id = "adab_siwak",
            category = PropheticSunnahCategory.AKHLAQ_ADAB,
            titleAr = "استعمال السواك عند الوضوء والصلاة",
            titleFr = "Usage du Siwak (Ablutions & Prière)",
            titleEn = "Using the Siwak (Wudu & Prayer)",
            descriptionAr = "مطهرة للفم ومرضاة للرب وسنة دائمة للنبي ﷺ.",
            descriptionFr = "Purification pour la bouche, satisfaction pour le Seigneur et Sunnah constante.",
            descriptionEn = "Purification for the mouth, pleasing to the Lord and constant Sunnah.",
            hadithProof = "« لولا أن أشقّ على أمتي لأمرتهم بالسواك عند كل صلاة » — صحيح البخاري 887",
            actionRoute = null
        ),
        PropheticSunnahItem(
            id = "adab_silat_rahim",
            category = PropheticSunnahCategory.AKHLAQ_ADAB,
            titleAr = "صلة الرحم والتواصل مع الوالدين والأقارب",
            titleFr = "Maintien des liens de parenté (Silat ar-Rahim)",
            titleEn = "Maintaining Family Ties (Silat ar-Rahim)",
            descriptionAr = "الاتصال بالوالدين أو تفقد ذوي الرحم والقرابة وتطييب خواطرهم.",
            descriptionFr = "Appeler ses parents, prendre des nouvelles d'un proche et réjouir son cœur.",
            descriptionEn = "Calling parents, checking on relatives and bringing joy to their hearts.",
            hadithProof = "« مَن أحبّ أن يُبسط له في رزقه ويُنسأ له في أثره فليصل رحمه » — صحيح البخاري 5986",
            actionRoute = null
        ),
        PropheticSunnahItem(
            id = "adab_good_word",
            category = PropheticSunnahCategory.AKHLAQ_ADAB,
            titleAr = "الكلمة الطيبة وحفظ اللسان",
            titleFr = "Bonne parole & retenue de la langue",
            titleEn = "Kind Words & Guarding the Tongue",
            descriptionAr = "قول الخير والنصح والتسبيح، واجتناب الغيبة والجدال واللغو.",
            descriptionFr = "Dire du bien, conseiller avec bienveillance, éviter la médisance et les vaines querelles.",
            descriptionEn = "Speaking good, giving sincere advice, avoiding backbiting and futile arguments.",
            hadithProof = "« مَن كان يؤمن بالله واليوم الآخر فليقل خيراً أو ليصمت » — صحيح البخاري 6018",
            actionRoute = null
        ),
        PropheticSunnahItem(
            id = "adab_visit_sick",
            category = PropheticSunnahCategory.AKHLAQ_ADAB,
            titleAr = "عيادة مريض أو الدعاء لأخ بظهر الغيب",
            titleFr = "Invocation secrète pour un frère / Visite de malade",
            titleEn = "Secret Dua for a Brother / Visiting the Sick",
            descriptionAr = "دعوة مستجابة بظهر الغيب يقول لها المَلَك: «ولك بمثل».",
            descriptionFr = "Une invocation secrète exaucée à laquelle l'ange répond : « Et à toi la même chose ».",
            descriptionEn = "An answered prayer in secret where the angel responds: « And to you the same ».",
            hadithProof = "« دعوة المرء المسلم لأخيه بظهر الغيب مستجابة » — صحيح مسلم 2732",
            actionRoute = null
        ),

        // ---- 4. NUIT & COUCHER PROPHÉTIQUE ----
        PropheticSunnahItem(
            id = "sleep_wudu",
            category = PropheticSunnahCategory.SLEEP_NIGHT,
            titleAr = "الوضوء قبل النوم",
            titleFr = "Faire ses ablutions avant de dormir",
            titleEn = "Performing Wudu before sleeping",
            descriptionAr = "النوم على طهارة كاملة كطهارة الصلاة تبيت الملائكة في شعاره.",
            descriptionFr = "Dormir en état de pureté rituelle comme pour la prière, sous la garde d'un ange.",
            descriptionEn = "Sleeping in complete ritual purity with an angel remaining with you.",
            hadithProof = "« إذا أتيتَ مضجعك فتوضأ وضوءك للصلاة » — صحيح البخاري 247",
            actionRoute = "learning"
        ),
        PropheticSunnahItem(
            id = "sleep_kursi",
            category = PropheticSunnahCategory.SLEEP_NIGHT,
            titleAr = "آية الكرسي عند النوم (حارس من الله)",
            titleFr = "Réciter Ayat al-Kursi (Garde angélique)",
            titleEn = "Reciting Ayat al-Kursi (Divine Protection)",
            descriptionAr = "لا يزال عليك من الله حافظ ولا يقربك شيطان حتى تصبح.",
            descriptionFr = "Un protecteur d'Allah veille sur vous et aucun diable ne s'approche jusqu'au matin.",
            descriptionEn = "A protector from Allah remains over you and no devil approaches until morning.",
            hadithProof = "« إذا أويتَ إلى فراشك فاقرأ آية الكرسي... » — صحيح البخاري 2311",
            actionRoute = "quran",
            actionSurah = 2
        ),
        PropheticSunnahItem(
            id = "sleep_fatima_33",
            category = PropheticSunnahCategory.SLEEP_NIGHT,
            titleAr = "تسبيح فاطمة (33 سبحان الله، 33 الحمد لله، 34 الله أكبر)",
            titleFr = "Tasbih de Fâtima (33 / 33 / 34)",
            titleEn = "Tasbih of Fatima (33 / 33 / 34)",
            descriptionAr = "وصية النبي ﷺ لعلي وفاطمة رضي الله عنهما، خير من خادم وقوة للبدن.",
            descriptionFr = "Conseil du Prophète ﷺ à Ali et Fâtima, meilleur qu'un serviteur et force pour le corps.",
            descriptionEn = "The Prophet's ﷺ advice to Ali and Fatima, better than a servant and strength for the day.",
            hadithProof = "« ألا أدلكما على ما هو خير لكما من خادم؟... » — صحيح البخاري 5361",
            actionRoute = "tasbih"
        ),
        PropheticSunnahItem(
            id = "sleep_muawwidhat",
            category = PropheticSunnahCategory.SLEEP_NIGHT,
            titleAr = "المعوذات والنفث والمسح على الجسد (3 مرات)",
            titleFr = "Les 3 Qul avec souffle et passage sur le corps (3x)",
            titleEn = "The 3 Qul with blowing & wiping over the body (3x)",
            descriptionAr = "جمع الكفين والنفث فيهما وقراءة الإخلاص والفلق والناس ومسح ما استطاع من الجسد.",
            descriptionFr = "Joindre les paumes, souffler dedans, réciter Al-Ikhlas, Al-Falaq, An-Nas et passer 3x sur soi.",
            descriptionEn = "Cupping hands, blowing into them, reciting the 3 Qul and wiping over the body 3x.",
            hadithProof = "« كان إذا أوى إلى فراشه كل ليلة جمع كفيه ثم نفث فيهما... » — صحيح البخاري 5017",
            actionRoute = "quran",
            actionSurah = 112
        ),
        PropheticSunnahItem(
            id = "sleep_mulk",
            category = PropheticSunnahCategory.SLEEP_NIGHT,
            titleAr = "قراءة سورة الملك (المانعة من عذاب القبر)",
            titleFr = "Lecture de Sourate Al-Mulk (67)",
            titleEn = "Reciting Surah Al-Mulk (67)",
            descriptionAr = "ثلاثون آية شفعت لرجل حتى غفر له وهي المنجية من عذاب القبر.",
            descriptionFr = "Trente versets intercédant pour le serviteur et le protégeant du châtiment de la tombe.",
            descriptionEn = "Thirty verses interceding for the believer and saving from the grave's trial.",
            hadithProof = "« سورة من القرآن ثلاثون آية شفعت لرجل حتى غُفر له » — سنن الترمذي 2891",
            actionRoute = "quran",
            actionSurah = 67
        ),
        PropheticSunnahItem(
            id = "sleep_right_side",
            category = PropheticSunnahCategory.SLEEP_NIGHT,
            titleAr = "الاضطجاع على الشق الأيمن ودعاء النوم",
            titleFr = "Coucher sur le flanc droit avec l'invocation",
            titleEn = "Sleeping on the right side with supplication",
            descriptionAr = "«باسمك ربي وضعت جنبي وبك أرفعه...» على الشق الأيمن كما كان ينام ﷺ.",
            descriptionFr = "« Bismi-ka Rabbi wada'tu janbi... » sur le côté droit selon la posture du Prophète ﷺ.",
            descriptionEn = "« In Your name my Lord I lie down... » on the right flank as the Prophet ﷺ slept.",
            hadithProof = "« ثم اضطجع على شقك الأيمن » — صحيح البخاري 6314",
            actionRoute = null
        ),

        // ---- 5. SPÉCIAUX VENDREDI & JEÛNES SUNNAH ----
        PropheticSunnahItem(
            id = "friday_surah_kahf",
            category = PropheticSunnahCategory.ALL,
            titleAr = "قراءة سورة الكهف (18) يوم الجمعة",
            titleFr = "Lire Sourate Al-Kahf (18) le Vendredi",
            titleEn = "Recite Surah Al-Kahf (18) on Friday",
            descriptionAr = "نور يضيء للمسلم ما بين الجمعتين وعصمة من فتنة المسيح الدجال.",
            descriptionFr = "Lumière éclairant le croyant d'un vendredi à l'autre et préservation contre le Dajjal.",
            descriptionEn = "Light illuminating the believer between two Fridays and safety from the Dajjal.",
            hadithProof = "« مَن قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين » — البيهقي / الحاكم",
            actionRoute = "quran",
            actionSurah = 18,
            isFridayOnly = true
        ),
        PropheticSunnahItem(
            id = "fasting_monday_thursday",
            category = PropheticSunnahCategory.ALL,
            titleAr = "صيام الإثنين أو الخميس (عرض الأعمال)",
            titleFr = "Jeûne de la Sunnah (Lundi / Jeudi)",
            titleEn = "Sunnah Fasting (Monday / Thursday)",
            descriptionAr = "الأعمال تعرض على الله يومي الإثنين والخميس وسنة مؤكدة لمن استطاع.",
            descriptionFr = "Les œuvres sont présentées à Allah les lundis et jeudis, jours aimés pour jeûner.",
            descriptionEn = "Deeds are presented to Allah on Mondays and Thursdays, beloved days for fasting.",
            hadithProof = "« تُعرض الأعمال يوم الإثنين والخميس، فأحب أن يُعرض عملي وأنا صائم » — جامع الترمذي 747",
            actionRoute = "calendar",
            isFastingSunnah = true
        )
    )

    /**
     * Resolves the active Prophetic moment of the day using real prayer times or local clock.
     */
    fun resolveCurrentMoment(
        cal: Calendar = Calendar.getInstance(),
        prayerTimes: DailyPrayerTimes? = null
    ): PropheticMoment {
        val nowMs = cal.timeInMillis

        if (prayerTimes != null) {
            val fajr = prayerTimes.fajrMillis
            val shuruq = prayerTimes.sunriseMillis
            val dhuhr = prayerTimes.dhuhrMillis
            val asr = prayerTimes.asrMillis
            val maghrib = prayerTimes.maghribMillis
            val isha = prayerTimes.ishaMillis

            return when {
                nowMs < fajr -> PropheticMoment.LAYL_WITR
                nowMs in fajr until shuruq -> PropheticMoment.FAJR_BUKUR
                nowMs in shuruq until dhuhr -> PropheticMoment.DUHA_KASB
                nowMs in dhuhr until asr -> PropheticMoment.ZAWAL_QAYLULA
                nowMs in asr until maghrib -> PropheticMoment.ASR_MASA
                nowMs in maghrib until isha -> PropheticMoment.MAGHRIB_ISHA
                else -> PropheticMoment.LAYL_WITR
            }
        }

        // Fallback by hour of day (0..23)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..6 -> PropheticMoment.FAJR_BUKUR
            in 7..11 -> PropheticMoment.DUHA_KASB
            in 12..15 -> PropheticMoment.ZAWAL_QAYLULA
            in 16..18 -> PropheticMoment.ASR_MASA
            in 19..21 -> PropheticMoment.MAGHRIB_ISHA
            else -> PropheticMoment.LAYL_WITR
        }
    }

    /**
     * Filter Sunan items appropriate for today (taking into account Friday and fasting days).
     */
    fun getRelevantSunanForToday(
        isFriday: Boolean,
        isMondayOrThursday: Boolean
    ): List<PropheticSunnahItem> {
        return allSunanItems.filter { item ->
            if (item.isFridayOnly && !isFriday) false
            else if (item.isFastingSunnah && !isMondayOrThursday) false
            else true
        }
    }

    data class EmulationScoreResult(
        val checkedCount: Int,
        val totalCount: Int,
        val percentage: Int,
        val rankAr: String,
        val rankFr: String,
        val rankEn: String,
        val encouragementAr: String,
        val encouragementFr: String,
        val encouragementEn: String,
        val rawatibCompleted: Int,
        val totalRawatib: Int,
        val hasCompletedRawatibPalace: Boolean
    ) {
        fun rank(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> rankAr
            AppLanguage.EN, AppLanguage.ES -> rankEn
            else -> rankFr
        }

        fun encouragement(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> encouragementAr
            AppLanguage.EN, AppLanguage.ES -> encouragementEn
            else -> encouragementFr
        }
    }

    /**
     * Calculates the daily prophetic emulation score based on checked tasks in DataStore.
     */
    fun computeEmulationScore(
        checkedTaskKeys: Set<String>,
        relevantSunan: List<PropheticSunnahItem>
    ): EmulationScoreResult {
        val relevantKeys = relevantSunan.map { it.id }.toSet()
        val checkedCount = checkedTaskKeys.count { it in relevantKeys }
        val totalCount = relevantSunan.size.coerceAtLeast(1)
        val percentage = ((checkedCount.toFloat() / totalCount.toFloat()) * 100f).toInt().coerceIn(0, 100)

        val rawatibItems = relevantSunan.filter { it.isRawatib }
        val rawatibCompleted = rawatibItems.count { it.id in checkedTaskKeys }
        val totalRawatib = rawatibItems.size
        val hasCompletedRawatibPalace = totalRawatib > 0 && rawatibCompleted >= totalRawatib

        val (rankAr, rankFr, rankEn) = when {
            percentage >= 75 -> Triple("أسوة نبوية مباركة · سابق بالخيرات", "Émulation Prophétique Remarquable (Sâbiq)", "Exemplary Prophetic Follower")
            percentage >= 50 -> Triple("مقتصد على خطى الحبيب ﷺ", "Fidèle Assidu à la Sunnah", "Diligent Sunnah Follower")
            percentage >= 25 -> Triple("سائر في طريق السنة", "En Marche sur la Voie Prophétique", "Walking the Prophetic Path")
            else -> Triple("بداية موفقة مع الحبيب ﷺ", "Premier Pas sur la Sunnah", "First Steps on the Sunnah")
        }

        val (encAr, encFr, encEn) = when {
            hasCompletedRawatibPalace -> Triple(
                "هنيئاً لك! أتممت السنن الرواتب اليوم وبشارتك قصر في الجنة بإذن الله (مسلم 728).",
                "Félicitations ! Vous avez accompli les 12 Rawatib aujourd'hui : promesse d'une demeure au Paradis (Muslim 728).",
                "Congratulations! You completed all 12 Rawatib today: promise of a house in Paradise (Muslim 728)."
            )
            percentage >= 50 -> Triple(
                "« مَن أحيا سُنَّتي فقد أحبَّني، ومَن أحبَّني كان معي في الجنة » — الترمذي 2678.",
                "« Celui qui fait revivre ma Sunnah m'a aimé, et celui qui m'aime sera avec moi au Paradis » — Tirmidhi 2678.",
                "« Whoever revives my Sunnah has loved me, and whoever loves me will be with me in Paradise » — Tirmidhi 2678."
            )
            else -> Triple(
                "« أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ » — صحيح البخاري 6464.",
                "« L'œuvre la plus aimée d'Allah est la plus régulière, même si elle est modeste » — Bukhari 6464.",
                "« The deeds most loved by Allah are those done regularly, even if small » — Bukhari 6464."
            )
        }

        return EmulationScoreResult(
            checkedCount = checkedCount,
            totalCount = totalCount,
            percentage = percentage,
            rankAr = rankAr,
            rankFr = rankFr,
            rankEn = rankEn,
            encouragementAr = encAr,
            encouragementFr = encFr,
            encouragementEn = encEn,
            rawatibCompleted = rawatibCompleted,
            totalRawatib = totalRawatib,
            hasCompletedRawatibPalace = hasCompletedRawatibPalace
        )
    }

    /**
     * Instant Sunnah Inspirations (Inspiration Prophétique Instantanée).
     * 20 authentic actionable Sunan to draw at random when the user wants an immediate good deed.
     */
    data class InstantSunnah(
        val id: String,
        val titleAr: String,
        val titleFr: String,
        val titleEn: String,
        val actionPromptAr: String,
        val actionPromptFr: String,
        val actionPromptEn: String,
        val hadithProof: String,
        val relatedTaskId: String? = null
    ) {
        fun title(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> titleAr
            AppLanguage.EN, AppLanguage.ES -> titleEn
            else -> titleFr
        }

        fun prompt(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> actionPromptAr
            AppLanguage.EN, AppLanguage.ES -> actionPromptEn
            else -> actionPromptFr
        }
    }

    val instantSunanList: List<InstantSunnah> = listOf(
        InstantSunnah(
            id = "inst_bismillah_right_hand",
            titleAr = "الأكل باليمين والتسمية",
            titleFr = "Manger avec la main droite et dire Bismillah",
            titleEn = "Eating with the right hand & saying Bismillah",
            actionPromptAr = "عند أي طعام أو شراب: سَمِّ اللهَ، وكُلْ بيمينك، وكُلْ ممَّا يليك، واحمد الله عند الفراغ.",
            actionPromptFr = "À chaque repas ou boisson : dis Bismillah, mange avec la main droite, prends ce qui est devant toi et dis Alhamdulillah à la fin.",
            actionPromptEn = "At every meal: say Bismillah, eat with your right hand, eat from what is nearest and say Alhamdulillah at the end.",
            hadithProof = "« يا غلام، سمِّ الله، وكُلْ بيمينك، وكُلْ مما يليك » — صحيح البخاري 5376"
        ),
        InstantSunnah(
            id = "inst_salam_spread",
            titleAr = "إفشاء السلام على مَن عرفت ومَن لم تعرف",
            titleFr = "Passer le Salâm à ceux qu'on connaît et qu'on ne connaît pas",
            titleEn = "Spreading Salam to those you know and those you don't",
            actionPromptAr = "ألقِ السلام بصوت طيب وابتسامة صادقة على أول مسلم تقابله أو راسله الآن برسالة سلام ومودة.",
            actionPromptFr = "Saluez avec le Salâm complet et un sourire sincère la prochaine personne que vous croisez, ou envoyez un message bienveillant.",
            actionPromptEn = "Greet the next Muslim you meet with complete Salam and a warm smile, or text a warm greeting to a loved one.",
            hadithProof = "« تقرأ السلام على من عرفت ومن لم تعرف » — صحيح البخاري 12 · مسلم 39"
        ),
        InstantSunnah(
            id = "inst_remove_harm",
            titleAr = "إماطة الأذى عن الطريق صدقة",
            titleFr = "Écarter un obstacle ou déchet du chemin",
            titleEn = "Removing an obstacle from the path",
            actionPromptAr = "إذا رأيت حجراً أو غصناً أو قذى أو عائقاً في ممر الناس، أزله بنية الصدقة لوجه الله.",
            actionPromptFr = "Si vous voyez un caillou, déchet ou obstacle sur la voie publique, retirez-le avec l'intention d'une aumône pour Allah.",
            actionPromptEn = "If you spot trash or an obstacle on the path, remove it with the intention of charity for Allah.",
            hadithProof = "« وإماطة الأذى عن الطريق صدقة » — صحيح مسلم 1009"
        ),
        InstantSunnah(
            id = "inst_sneezing_alhamdulillah",
            titleAr = "حمد الله عند العطاس وتشميت العاطس",
            titleFr = "Dire Alhamdulillah après un éternuement",
            titleEn = "Praising Allah upon sneezing",
            actionPromptAr = "إذا عطست فقل «الحمد لله»، وإذا عطس أخوك فقل له «يرحمك الله»، فيرد «يهديكم الله ويصلح بالكم».",
            actionPromptFr = "En éternuant, dites « Al-Hamdulillah ». Pour un frère qui éternue, répondez « Yarhamuka-Llah ».",
            actionPromptEn = "When sneezing, say « Alhamdulillah ». If your brother sneezes and praises Allah, say « Yarhamuk-Allah ».",
            hadithProof = "« إذا عطس أحدكم فليقل: الحمد لله... » — صحيح البخاري 6224"
        ),
        InstantSunnah(
            id = "inst_tasbih_fingers",
            titleAr = "عقد التسبيح بالأنامل اليمنى",
            titleFr = "Compter le Tasbih avec les phalanges de la main droite",
            titleEn = "Counting Tasbih on the fingers of the right hand",
            actionPromptAr = "سبّح الله بأصابع يدك اليمنى فإنها مَسؤولاتٌ مُستَنطَقاتٌ يوم القيامة تشهد لك.",
            actionPromptFr = "Comptez votre dhikr sur les phalanges de votre main droite, car elles seront interrogées et témoigneront en votre faveur le Jour du Jugement.",
            actionPromptEn = "Count your dhikr on the fingers of your right hand; they will be questioned and testify for you on Judgment Day.",
            hadithProof = "« واعقدن بالأنامل فإنهن مسؤولات مستنطقات » — أبو داود 1501 · الترمذي 3583"
        ),
        InstantSunnah(
            id = "inst_drink_sitting",
            titleAr = "الشرب جالساً وعلى ثلاث دفعات",
            titleFr = "Boire assis et en trois gorgées avec Bismillah",
            titleEn = "Drinking while seated in three sips",
            actionPromptAr = "اجلس قبل أن تشرب، سَمِّ الله، واشرب الماء على ثلاث دفعات، وتنفّس خارج الإناء، ثم احمد الله.",
            actionPromptFr = "Asseyez-vous avant de boire, dites Bismillah, buvez en 3 gorgées en respirant hors du récipient, puis dites Alhamdulillah.",
            actionPromptEn = "Sit down before drinking, say Bismillah, drink in 3 sips breathing outside the vessel, and praise Allah afterwards.",
            hadithProof = "« كان يتنفس في الشراب ثلاثاً » — صحيح البخاري 5631 · مسلم 2028"
        ),
        InstantSunnah(
            id = "inst_supplication_enter_home",
            titleAr = "ذكر الله والسلام عند دخول البيت",
            titleFr = "Mention d'Allah et Salâm en entrant chez soi",
            titleEn = "Mentioning Allah & Salam when entering home",
            actionPromptAr = "عند دخولك منزلك: اذكر الله، وسلّم على أهلك، يفر الشيطان ولا يجد مبيتاً في بيتك.",
            actionPromptFr = "En entrant chez vous : dites Bismillah et passez le Salâm à votre famille. Le diable dit alors : « Pas de gîte ici ».",
            actionPromptEn = "When entering your home: say Bismillah and greet your household with Salam. Satan departs having no lodging.",
            hadithProof = "« إذا دخل الرجل بيته فذكر الله عند دخوله... قال الشيطان: لا مبيت لكم » — صحيح مسلم 2018"
        ),
        InstantSunnah(
            id = "inst_dua_market_step",
            titleAr = "دعاء السوق أو الشارع",
            titleFr = "Dhikr en entrant au marché ou lieu public",
            titleEn = "Dhikr when entering the market or public places",
            actionPromptAr = "«لا إله إلا الله وحده لا شريك له، له الملك وله الحمد، يُحيي ويُميت وهو حي لا يموت، بيده الخير وهو على كل شيء قدير».",
            actionPromptFr = "« Lâ ilâha illa-Llâhu wahdahu lâ sharîka lah... » : un million de bonnes actions inscrites et péchés effacés.",
            actionPromptEn = "« La ilaha illa-Allahu wahdahu la sharika lah... »: a million good deeds written and a million sins expiated.",
            hadithProof = "« مَن دخل السوق فقال: لا إله إلا الله وحده لا شريك له... كتب الله له ألف ألف حسنة » — الترمذي 3428"
        )
    )

    /**
     * Interactive step-by-step prophetic rituals.
     */
    enum class RitualType(val id: String) {
        SLEEP("sleep"),
        MORNING("morning"),
        FRIDAY("friday")
    }

    data class RitualStep(
        val order: Int,
        val titleAr: String,
        val titleFr: String,
        val titleEn: String,
        val detailAr: String,
        val detailFr: String,
        val detailEn: String,
        val dhikrTextAr: String? = null,
        val source: String
    ) {
        fun title(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> titleAr
            AppLanguage.EN, AppLanguage.ES -> titleEn
            else -> titleFr
        }

        fun detail(lang: AppLanguage): String = when (lang) {
            AppLanguage.AR -> detailAr
            AppLanguage.EN, AppLanguage.ES -> detailEn
            else -> detailFr
        }
    }

    val sleepRitualSteps: List<RitualStep> = listOf(
        RitualStep(
            order = 1,
            titleAr = "الوضوء الكامل كوضوء الصلاة",
            titleFr = "Ablutions complètes avant le sommeil",
            titleEn = "Complete Wudu before sleeping",
            detailAr = "توضأ وضوءك المعتاد للصلاة حتى تبيت على طهارة تامة تحرسك الملائكة.",
            detailFr = "Faites vos ablutions complètes comme pour la prière afin de vous endormir en état de pureté sous la garde d'un ange.",
            detailEn = "Perform complete wudu as for prayer to sleep in total purity guarded by an angel.",
            source = "صحيح البخاري 247"
        ),
        RitualStep(
            order = 2,
            titleAr = "نفض الفراش ثلاث مرات",
            titleFr = "Épousseter son lit 3 fois avec Bismillah",
            titleEn = "Dusting the bed three times",
            detailAr = "انفض فراشك بداخلة إزارك أو طرف ثوبك ثلاثاً وسمِّ الله، فإنه لا يدري ما خلَفَه عليه.",
            detailFr = "Secouez le drap de votre lit 3 fois avec l'extrémité de votre vêtement en disant Bismillah.",
            detailEn = "Dust your bedding three times saying Bismillah, for one does not know what came upon it.",
            source = "صحيح البخاري 6320 · مسلم 2714"
        ),
        RitualStep(
            order = 3,
            titleAr = "جمع الكفين وقراءة المعوذات والمسح (3 مرات)",
            titleFr = "3 Qul dans les paumes avec souffle et passage sur soi (3x)",
            titleEn = "3 Qul in cupped hands, blowing & wiping over body (3x)",
            detailAr = "اجمع كفيك، انفث فيهما ريقاً خفيفاً، اقرأ الإخلاص والفلق والناس، وامسح بهما وجهك ورأسك وما أقبل من جسدك.",
            detailFr = "Joignez vos paumes, soufflez-y légèrement, récitez Al-Ikhlas, Al-Falaq et An-Nas, puis passez vos mains sur votre tête, visage et corps (répétez 3 fois).",
            detailEn = "Cup hands, blow lightly, recite Al-Ikhlas, Al-Falaq and An-Nas, and wipe over head, face and body (repeat 3 times).",
            source = "صحيح البخاري 5017"
        ),
        RitualStep(
            order = 4,
            titleAr = "قراءة آية الكرسي كاملة",
            titleFr = "Récitation d'Ayat Al-Kursi (Sourate 2:255)",
            titleEn = "Reciting Ayat al-Kursi (Surah 2:255)",
            detailAr = "اقرأ آية الكرسي من سورة البقرة، لا يزال عليك من الله حافظ حتى تصبح.",
            detailFr = "Récitez le verset du Trône (Ayat al-Kursi) : protection divine garantie jusqu'au matin.",
            detailEn = "Recite the Throne verse (Ayat al-Kursi): divine guardian remains over you until dawn.",
            dhikrTextAr = "﴿ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ﴾",
            source = "صحيح البخاري 2311"
        ),
        RitualStep(
            order = 5,
            titleAr = "تسبيح فاطمة النبوي (33 / 33 / 34)",
            titleFr = "Tasbih de Fâtima (33 / 33 / 34)",
            titleEn = "Tasbih of Fatima (33 / 33 / 34)",
            detailAr = "سبّح 33 مرة، واحمد 33 مرة، وكبّر 34 مرة. خير لك من خادم وقوة ليومك التالي.",
            detailFr = "Dites 33x Subhân Allâh, 33x Al-Hamdu li-Llâh, 34x Allâhu Akbar. Meilleur qu'un serviteur et force pour la journée.",
            detailEn = "Say 33x Subhan Allah, 33x Alhamdulillah, 34x Allahu Akbar. Better than a helper and revitalizing strength.",
            source = "صحيح البخاري 5361"
        ),
        RitualStep(
            order = 6,
            titleAr = "الاضطجاع على الشق الأيمن ودعاء النوم",
            titleFr = "S'allonger sur le côté droit avec l'invocation finale",
            titleEn = "Lie on right flank with final supplication",
            detailAr = "ضع يدك اليمنى تحت خدك الأيمن واضطجع نحو القبلة وقل دعاء النبي ﷺ.",
            detailFr = "Posez la main droite sous votre joue droite, allongez-vous sur le côté droit et récitez l'invocation prophétique.",
            detailEn = "Place right hand under right cheek, lie on right side and recite the prophetic dua.",
            dhikrTextAr = "« بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا » · « بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ »",
            source = "صحيح البخاري 6314 · 6320"
        )
    )

    val fridayRitualSteps: List<RitualStep> = listOf(
        RitualStep(
            order = 1,
            titleAr = "الغسل الكامل يوم الجمعة والتطيب",
            titleFr = "Grandes ablutions (Ghusl) & parfum / Siwak",
            titleEn = "Full Ghusl, perfume and Siwak on Friday",
            detailAr = "الاغتسال، قص الأظافر، استعمال السواك، والتطيب بأحسن الطيب ولبس أحسن الثياب.",
            detailFr = "Prendre un bain rituel complet (Ghusl), couper ses ongles, utiliser le Siwak et porter ses plus beaux vêtements.",
            detailEn = "Perform full ritual bath (Ghusl), trim nails, use Siwak, wear perfume and clean clothes.",
            source = "صحيح البخاري 877 · مسلم 846"
        ),
        RitualStep(
            order = 2,
            titleAr = "التبكير إلى صلاة الجمعة والإنصات للخطبة",
            titleFr = "Se rendre tôt à la mosquée & silence durant la Khutbah",
            titleEn = "Early arrival at the mosque & listening to Khutbah",
            detailAr = "المشي بسكينة والتبكير إلى المسجد وصلاة ما تيسر والإنصات التام لخطبة الإمام دون لغو.",
            detailFr = "Marcher avec sérénité, arriver tôt à la mosquée, prier les salutations et écouter attentivement l'imam.",
            detailEn = "Walk serenely, arrive early, pray tahiyyat al-masjid, and listen attentively to the khutbah.",
            source = "صحيح البخاري 881 · 934"
        ),
        RitualStep(
            order = 3,
            titleAr = "قراءة سورة الكهف (18) كاملة",
            titleFr = "Lecture intégrale de Sourate Al-Kahf (18)",
            titleEn = "Full recitation of Surah Al-Kahf (18)",
            detailAr = "قراءة الـ 110 آيات من سورة الكهف، نور لك ما بين الجمعتين وحفظ من فتنة الدجال.",
            detailFr = "Lire les 110 versets de Sourate Al-Kahf : une lumière d'un vendredi à l'autre et préservation du Dajjal.",
            detailEn = "Recite all 110 verses of Surah Al-Kahf: light between two Fridays and protection from trials.",
            source = "البيهقي في السنن الكبرى 5996"
        ),
        RitualStep(
            order = 4,
            titleAr = "الإكثار من الصلاة على النبي ﷺ (100 مرة أو أكثر)",
            titleFr = "Multiplier les prières sur le Prophète ﷺ (100+)",
            titleEn = "Abundant Salawat upon the Prophet ﷺ (100+)",
            detailAr = "«إن من أفضل أيامكم يوم الجمعة فأكثروا عليّ من الصلاة فيه فإن صلاتكم معروضة عليّ».",
            detailFr = "« Certes le vendredi est parmi vos meilleurs jours, multipliez-y les prières sur moi car vos prières me sont présentées ».",
            detailEn = "« Indeed Friday is among your best days, so multiply prayers upon me for your prayers are presented to me ».",
            dhikrTextAr = "« اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ »",
            source = "سنن أبي داود 1047 · سنن النسائي 1374"
        ),
        RitualStep(
            order = 5,
            titleAr = "تحري ساعة الإجابة (بين العصر والمغرب)",
            titleFr = "Chercher l'heure de l'exaucement (entre Asr et Maghrib)",
            titleEn = "Seeking the hour of answered prayers (Asr to Maghrib)",
            detailAr = "ساعة في يوم الجمعة لا يوافقها عبد مسلم يسأل الله خيراً إلا أعطاه إياه، والراجح أنها آخر ساعة بعد العصر.",
            detailFr = "Une heure bénie où toute invocation sincère est exaucée par Allah, particulièrement avant le coucher du soleil.",
            detailEn = "A blessed hour where no Muslim asks Allah for good except that He grants it, especially before sunset.",
            source = "صحيح البخاري 935 · سنن أبي داود 1048"
        )
    )
}
