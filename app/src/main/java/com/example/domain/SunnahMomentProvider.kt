package com.example.domain

import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import java.util.Calendar
import java.util.TimeZone

enum class SunnahMomentKind {
    FRIDAY_KAHF,
    MORNING_ADHKAR,
    EVENING_ADHKAR,
    NIGHT_WITR,
    MIDDAY_DHIKR,
}

/**
 * Verified Sunni contextual Sunnah moment card driven by real daily prayer times
 * (including nearest-mosque schedule when active).
 */
data class SunnahMoment(
    val kind: SunnahMomentKind,
    val badgeAr: String,
    val badgeFr: String,
    val badgeEn: String,
    val badgeEs: String,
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
    val primaryActionRoute: String? = null,
    val primaryQuranTarget: Pair<Int, Int>? = null, // (surah, ayah)
    val primaryActionAr: String,
    val primaryActionFr: String,
    val primaryActionEn: String,
    val primaryActionEs: String,
    val secondaryActionRoute: String? = null,
    val secondaryActionAr: String? = null,
    val secondaryActionFr: String? = null,
    val secondaryActionEn: String? = null,
    val secondaryActionEs: String? = null,
) {
    fun badge(lang: AppLanguage): String = pickLang(lang, badgeAr, badgeFr, badgeEn, badgeEs)
    fun title(lang: AppLanguage): String = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun body(lang: AppLanguage): String = pickLang(lang, bodyAr, bodyFr, bodyEn, bodyEs)
    fun reference(lang: AppLanguage): String = if (lang == AppLanguage.AR) referenceAr else referenceLatin
    fun primaryActionLabel(lang: AppLanguage): String =
        pickLang(lang, primaryActionAr, primaryActionFr, primaryActionEn, primaryActionEs)

    fun secondaryActionLabel(lang: AppLanguage): String? =
        if (secondaryActionAr != null && secondaryActionFr != null && secondaryActionEn != null) {
            pickLang(lang, secondaryActionAr, secondaryActionFr, secondaryActionEn, secondaryActionEs ?: secondaryActionEn)
        } else null
}

object SunnahMomentProvider {

    /**
     * Resolves the current authentic Sunnah moment from local prayer timestamps.
     * Friday window follows the Islamic day: from Thursday Maghrib until Friday Maghrib.
     */
    fun currentMoment(
        prayerTimes: DailyPrayerTimes,
        nowMs: Long,
        timeZoneId: String,
    ): SunnahMoment {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = nowMs
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val isFridayWindow = (dow == Calendar.THURSDAY && nowMs >= prayerTimes.maghribMillis) ||
            (dow == Calendar.FRIDAY && nowMs < prayerTimes.maghribMillis)

        val kind = when {
            isFridayWindow -> SunnahMomentKind.FRIDAY_KAHF
            nowMs >= prayerTimes.fajrMillis && nowMs < prayerTimes.dhuhrMillis -> SunnahMomentKind.MORNING_ADHKAR
            nowMs >= prayerTimes.asrMillis && nowMs < prayerTimes.ishaMillis -> SunnahMomentKind.EVENING_ADHKAR
            nowMs >= prayerTimes.ishaMillis || nowMs < prayerTimes.fajrMillis -> SunnahMomentKind.NIGHT_WITR
            else -> SunnahMomentKind.MIDDAY_DHIKR
        }
        return forKind(kind)
    }

    fun forKind(kind: SunnahMomentKind): SunnahMoment = when (kind) {
        SunnahMomentKind.FRIDAY_KAHF -> SunnahMoment(
            kind = SunnahMomentKind.FRIDAY_KAHF,
            badgeAr = "سُنّة الجمعة",
            badgeFr = "Sunnah du vendredi",
            badgeEn = "Friday Sunnah",
            badgeEs = "Sunnah del viernes",
            titleAr = "سورة الكهف والصلاة على النبي ﷺ",
            titleFr = "Sourate Al-Kahf & Salawat",
            titleEn = "Surah Al-Kahf & Salawat",
            titleEs = "Sura Al-Kahf y Salawat",
            bodyAr = "من قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين، وأكثر من الصلاة على النبي ﷺ.",
            bodyFr = "Celui qui récite sourate Al-Kahf le vendredi est illuminé jusqu'au vendredi suivant. Multipliez aussi la prière sur le Prophète ﷺ.",
            bodyEn = "Whoever recites Surah Al-Kahf on Friday will have a light shining until the next Friday, alongside abundant Salawat upon the Prophet ﷺ.",
            bodyEs = "Quien recita la Sura Al-Kahf el viernes tendrá una luz hasta el siguiente viernes. Multiplica también las bendiciones sobre el Profeta ﷺ.",
            referenceAr = "الحاكم والبيهقي · صححه الألباني · سورة الكهف (١٨)",
            referenceLatin = "Al-Hakim & Al-Bayhaqi (Sahih, al-Albani) · Coran 18:1",
            primaryQuranTarget = 18 to 1,
            primaryActionAr = "قراءة الكهف",
            primaryActionFr = "Lire Al-Kahf",
            primaryActionEn = "Read Al-Kahf",
            primaryActionEs = "Leer Al-Kahf",
            secondaryActionRoute = "tasbih",
            secondaryActionAr = "صلوات / تسبيح",
            secondaryActionFr = "Salawat",
            secondaryActionEn = "Salawat",
            secondaryActionEs = "Salawat",
        )

        SunnahMomentKind.MORNING_ADHKAR -> SunnahMoment(
            kind = SunnahMomentKind.MORNING_ADHKAR,
            badgeAr = "أذكار الصباح",
            badgeFr = "Adhkar du matin",
            badgeEn = "Morning Adhkar",
            badgeEs = "Adhkar de la mañana",
            titleAr = "حصّن يومك بذكر الله",
            titleFr = "Commencez la journée par le dhikr",
            titleEn = "Begin your day with remembrance",
            titleEs = "Comienza el día con recuerdo",
            bodyAr = "الوقت المستحب لأذكار الصباح بعد الفجر: آية الكرسي، المعوذات، وسيد الاستغفار.",
            bodyFr = "Le moment propice s'ouvre après le Fajr : Ayat al-Kursi, les trois sourates protectrices et Sayyid al-Istighfar.",
            bodyEn = "The recommended window follows Fajr: Ayat al-Kursi, the three protecting surahs, and Sayyid al-Istighfar.",
            bodyEs = "El momento recomendado sigue al Fajr: Ayat al-Kursi, las tres suras protectoras y Sayyid al-Istighfar.",
            referenceAr = "صحيح مسلم (٢٧٢٣) · حصن المسلم",
            referenceLatin = "Sahih Muslim 2723 · Hisn al-Muslim",
            primaryActionRoute = "hisn",
            primaryActionAr = "فتح أذكار الصباح",
            primaryActionFr = "Ouvrir les adhkar",
            primaryActionEn = "Open adhkar",
            primaryActionEs = "Abrir adhkar",
            secondaryActionRoute = "istighfar",
            secondaryActionAr = "الاستغفار",
            secondaryActionFr = "Istighfar",
            secondaryActionEn = "Istighfar",
            secondaryActionEs = "Istighfar",
        )

        SunnahMomentKind.EVENING_ADHKAR -> SunnahMoment(
            kind = SunnahMomentKind.EVENING_ADHKAR,
            badgeAr = "أذكار المساء",
            badgeFr = "Adhkar du soir",
            badgeEn = "Evening Adhkar",
            badgeEs = "Adhkar de la tarde",
            titleAr = "سكينة المساء وحفظ الله",
            titleFr = "Sérénité du soir et protection",
            titleEn = "Evening calm and protection",
            titleEs = "Calma vespertina y protección",
            bodyAr = "مع دخول المساء بعد العصر، احرص على أذكار المساء والاستغفار لختم النهار بطمأنينة.",
            bodyFr = "Après l'Asr, prenez un instant pour les adhkar du soir et l'istighfar afin de clore la journée avec sérénité.",
            bodyEn = "After Asr, pause for the evening adhkar and istighfar to close the day in tranquility.",
            bodyEs = "Después del Asr, dedica un momento a los adhkar de la tarde y al istighfar para cerrar el día en paz.",
            referenceAr = "صحيح مسلم (٢٧٢٣) · حصن المسلم",
            referenceLatin = "Sahih Muslim 2723 · Hisn al-Muslim",
            primaryActionRoute = "hisn",
            primaryActionAr = "فتح أذكار المساء",
            primaryActionFr = "Ouvrir les adhkar",
            primaryActionEn = "Open adhkar",
            primaryActionEs = "Abrir adhkar",
            secondaryActionRoute = "istighfar",
            secondaryActionAr = "الاستغفار",
            secondaryActionFr = "Istighfar",
            secondaryActionEn = "Istighfar",
            secondaryActionEs = "Istighfar",
        )

        SunnahMomentKind.NIGHT_WITR -> SunnahMoment(
            kind = SunnahMomentKind.NIGHT_WITR,
            badgeAr = "قيام الليل والوتر",
            badgeFr = "Nuit & Witr",
            badgeEn = "Night & Witr",
            badgeEs = "Noche y Witr",
            titleAr = "أذكار النوم وصلاة الوتر",
            titleFr = "Adhkar du sommeil & Witr",
            titleEn = "Sleep Adhkar & Witr prayer",
            titleEs = "Adhkar del sueño y Witr",
            bodyAr = "لا تنسَ أذكار النوم وصلاة الوتر ولو بركعة قبل الفجر، فآخر الليل وقت إجابة الدعاء.",
            bodyFr = "N'oubliez pas les adhkar du sommeil et la prière du Witr avant le Fajr, moment privilégié d'invocation.",
            bodyEn = "Remember sleep adhkar and the Witr prayer before Fajr, a blessed time for supplication.",
            bodyEs = "No olvides los adhkar antes de dormir y la oración del Witr antes del Fajr.",
            referenceAr = "صحيح البخاري (١١٤٥) · صحيح مسلم (٧٥٨)",
            referenceLatin = "Sahih al-Bukhari 1145 · Sahih Muslim 758",
            primaryActionRoute = "hisn",
            primaryActionAr = "أذكار النوم",
            primaryActionFr = "Adhkar du soir",
            primaryActionEn = "Open adhkar",
            primaryActionEs = "Abrir adhkar",
            secondaryActionRoute = "tasbih",
            secondaryActionAr = "التسبيح",
            secondaryActionFr = "Tasbih",
            secondaryActionEn = "Tasbih",
            secondaryActionEs = "Tasbih",
        )

        SunnahMomentKind.MIDDAY_DHIKR -> SunnahMoment(
            kind = SunnahMomentKind.MIDDAY_DHIKR,
            badgeAr = "ذكر منتصف اليوم",
            badgeFr = "Pause dhikr",
            badgeEn = "Midday remembrance",
            badgeEs = "Recuerdo de mediodía",
            titleAr = "جدّد قلبك بدقيقة ذكر",
            titleFr = "Quelques instants d'istighfar",
            titleEn = "A quiet minute of remembrance",
            titleEs = "Un minuto de recuerdo",
            bodyAr = "بين الظهر والعصر وقت طيب لقراءة صفحتك اليومية من القرآن وتجديد الاستغفار والتسبيح.",
            bodyFr = "Entre Dhuhr et Asr, avancez dans votre lecture du Coran ou prenez une pause d'istighfar et de tasbih.",
            bodyEn = "Between Dhuhr and Asr, read a page of the Quran or take a brief pause for istighfar and tasbih.",
            bodyEs = "Entre Dhuhr y Asr, lee una página del Corán o haz una pausa de istighfar.",
            referenceAr = "القرآن الكريم ١٣:٢٨ · صحيح البخاري (٦٤٠٧)",
            referenceLatin = "Coran 13:28 · Sahih al-Bukhari 6407",
            primaryActionRoute = "istighfar",
            primaryActionAr = "الاستغفار",
            primaryActionFr = "Istighfar",
            primaryActionEn = "Istighfar",
            primaryActionEs = "Istighfar",
            secondaryActionRoute = "quran",
            secondaryActionAr = "القرآن",
            secondaryActionFr = "Coran",
            secondaryActionEn = "Quran",
            secondaryActionEs = "Corán",
        )
    }
}
