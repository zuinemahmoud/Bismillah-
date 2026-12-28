package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerMethod(
    val id: String,
    val labelFr: String,
    val labelEn: String,
    val labelAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMin: Int? = null,
    val dhuhrMarginMin: Int = 0,
    val maghribMarginMin: Int = 0,
    val alAdhanMethodId: Int = 3,
) {
    MWL("MWL", "Ligue Islamique Mondiale", "Muslim World League", "رابطة العالم الإسلامي", 18.0, 17.0, null, 0, 0, 3),
    UMM_AL_QURA("UMM_AL_QURA", "Umm al-Qura (La Mecque)", "Umm al-Qura (Makkah)", "أم القرى (مكة المكرمة)", 18.5, 0.0, 90, 0, 0, 4),
    HABOUS_MOROCCO("HABOUS_MOROCCO", "Maroc (Ministère des Habous)", "Morocco (Habous Ministry)", "المغرب (وزارة الأوقاف)", 19.0, 17.0, null, 5, 5, 21),
    EGYPT("EGYPT", "Égypte (Autorité Générale)", "Egyptian General Authority", "الهيئة المصرية العامة", 19.5, 17.5, null, 0, 0, 5),
    ISNA("ISNA", "ISNA (Amérique du Nord)", "ISNA (North America)", "أمريكا الشمالية", 15.0, 15.0, null, 0, 0, 2),
    KARACHI("KARACHI", "Karachi (Univ. des Sciences)", "Karachi University", "جامعة العلوم بكراتشي", 18.0, 18.0, null, 0, 0, 1),
    ALGERIA("ALGERIA", "Algérie (Min. des Affaires religieuses)", "Algeria (Ministry of Religious Affairs)", "الجزائر (وزارة الشؤون الدينية)", 18.0, 17.0, null, 0, 0, 19),
    TUNISIA("TUNISIA", "Tunisie (Min. des Affaires religieuses)", "Tunisia (Ministry of Religious Affairs)", "تونس (وزارة الشؤون الدينية)", 18.0, 18.0, null, 0, 0, 18),
    UOIF_FRANCE("UOIF_FRANCE", "France (UOIF · 12°/12°)", "France (UOIF · 12°/12°)", "فرنسا (اتحاد المنظمات)", 12.0, 12.0, null, 0, 0, 12),
    DIYANET_TURKEY("DIYANET_TURKEY", "Turquie (Diyanet)", "Turkey (Diyanet)", "تركيا (رئاسة الشؤون الدينية)", 18.0, 17.0, null, 0, 0, 13),
    GULF_UAE("GULF_UAE", "Émirats / Golfe (Dubaï)", "UAE / Gulf (Dubai)", "الإمارات والخليج (دبي)", 18.2, 18.2, null, 0, 0, 16),
    KUWAIT("KUWAIT", "Koweït (Ministère des Awqaf)", "Kuwait (Awqaf)", "الكويت (وزارة الأوقاف)", 18.0, 17.5, null, 0, 0, 9),
    QATAR("QATAR", "Qatar (Calendrier officiel)", "Qatar (Official Calendar)", "قطر (التقويم الرسمي)", 18.0, 0.0, 90, 0, 0, 10),
    JAKIM_MALAYSIA("JAKIM_MALAYSIA", "Malaisie (JAKIM)", "Malaysia (JAKIM)", "ماليزيا (الهيئة الرسمية)", 20.0, 18.0, null, 0, 0, 17),
    KEMENAG_INDONESIA("KEMENAG_INDONESIA", "Indonésie (KEMENAG)", "Indonesia (KEMENAG)", "إندونيسيا (وزارة الشؤون الدينية)", 20.0, 18.0, null, 0, 0, 20),
    MUIS_SINGAPORE("MUIS_SINGAPORE", "Singapour (MUIS)", "Singapore (MUIS)", "سنغافورة (المجلس الإسلامي)", 20.0, 18.0, null, 0, 0, 11),
    TEHRAN("TEHRAN", "Téhéran (Inst. Géophysique)", "Tehran (Inst. of Geophysics)", "طهران (معهد الجيوفيزياء)", 17.7, 14.0, null, 0, 0, 7);

    fun label(langCode: String): String = when (langCode) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            HABOUS_MOROCCO -> "Marruecos (Ministerio de Habous)"
            MWL -> "Liga Mundial Islámica"
            UMM_AL_QURA -> "Umm al-Qura (La Meca)"
            EGYPT -> "Autoridad General Egipcia"
            ISNA -> "ISNA (Norteamérica)"
            KARACHI -> "Universidad de Karachi"
            ALGERIA -> "Argelia (Asuntos Religiosos)"
            TUNISIA -> "Túnez (Asuntos Religiosos)"
            UOIF_FRANCE -> "Francia (UOIF · 12°/12°)"
            DIYANET_TURKEY -> "Turquía (Diyanet)"
            GULF_UAE -> "Emiratos / Golfo (Dubái)"
            KUWAIT -> "Kuwait (Awqaf)"
            QATAR -> "Catar (Calendario oficial)"
            JAKIM_MALAYSIA -> "Malasia (JAKIM)"
            KEMENAG_INDONESIA -> "Indonesia (KEMENAG)"
            MUIS_SINGAPORE -> "Singapur (MUIS)"
            TEHRAN -> "Teherán (Geofísica)"
        }
        else -> labelFr
    }

    companion object {
        fun fromId(id: String): PrayerMethod = entries.find { it.id == id } ?: MWL
        fun fromAlAdhanId(apiId: Int): PrayerMethod = entries.find { it.alAdhanMethodId == apiId } ?: MWL
    }
}

enum class HighLatitudeRule(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
) {
    ANGLE_BASED("ANGLE_BASED", "حسب الزاوية (جزء/٦٠)", "Basée sur l'angle", "Angle-Based", "Basado en el ángulo"),
    ONE_SEVENTH("ONE_SEVENTH", "سُبع الليل (١/٧)", "Un septième de la nuit", "One-Seventh of Night", "Un séptimo de la noche"),
    MIDDLE_OF_NIGHT("MIDDLE_OF_NIGHT", "منتصف الليل (١/٢)", "Milieu de la nuit", "Middle of the Night", "Mitad de la noche"),
    NONE("NONE", "دون تعديل", "Aucun ajustement", "No Adjustment", "Sin ajuste");

    fun label(langCode: String): String = when (langCode) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> labelEs
        else -> labelFr
    }

    fun nightPortion(angle: Double): Double = when (this) {
        MIDDLE_OF_NIGHT -> 0.5
        ONE_SEVENTH -> 1.0 / 7.0
        ANGLE_BASED -> (angle / 60.0).coerceIn(0.0, 0.5)
        NONE -> 0.0
    }

    companion object {
        fun fromId(id: String): HighLatitudeRule = entries.find { it.id.equals(id, ignoreCase = true) } ?: ANGLE_BASED
    }
}

enum class AsrJuristic(
    val id: String,
    val labelFr: String,
    val labelEn: String,
    val labelAr: String,
    val shadowFactor: Double,
    val alAdhanSchoolId: Int = 0,
) {
    STANDARD("STANDARD", "Majorité (Maliki / Chafi'i / Hanbali)", "Standard (Shafi'i / Maliki / Hanbali)", "الجمهور (مالكي / شافعي / حنبلي)", 1.0, 0),
    HANAFI("HANAFI", "Hanafi (ombre ×2)", "Hanafi (2× shadow)", "الحنفي (ضعف الظل)", 2.0, 1);

    fun label(langCode: String): String = when (langCode) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            STANDARD -> "Mayoría (Malikí / Shafi'í / Hanbalí)"
            HANAFI -> "Hanafí (sombra ×2)"
        }
        else -> labelFr
    }

    companion object {
        fun fromId(id: String): AsrJuristic = entries.find { it.id.equals(id, ignoreCase = true) } ?: STANDARD
    }
}

enum class PrayerName { FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA }

data class DailyPrayerTimes(
    val imsakMillis: Long,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val iftarMillis: Long,
    val timeZoneId: String,
    val method: PrayerMethod,
    val tomorrowFajrMillis: Long = fajrMillis + 86_400_000L,
    val sourceTag: String = "local",
) {
    fun listOfFive(): List<Pair<PrayerName, Long>> = listOf(
        PrayerName.FAJR to fajrMillis,
        PrayerName.DHUHR to dhuhrMillis,
        PrayerName.ASR to asrMillis,
        PrayerName.MAGHRIB to maghribMillis,
        PrayerName.ISHA to ishaMillis,
    )

    fun nextPrayer(nowMillis: Long): Pair<PrayerName, Long> {
        val five = listOfFive()
        for (pair in five) {
            if (pair.second > nowMillis) return pair
        }
        // After Isha, next prayer is exact tomorrow's Fajr
        return PrayerName.FAJR to tomorrowFajrMillis
    }

    /** Timestamp of the start of the last third of the night (between Maghrib and tomorrow's Fajr). */
    fun lastThirdOfNightMillis(): Long {
        val nightDuration = (tomorrowFajrMillis - maghribMillis).coerceAtLeast(3_600_000L)
        return maghribMillis + (nightDuration * 2L) / 3L
    }

    fun formatTime(millis: Long): String = formatTime(millis, use24Hour = true)

    fun formatTime(millis: Long, use24Hour: Boolean): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply { timeInMillis = millis }
        val h24 = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        return if (use24Hour) {
            "%02d:%02d".format(h24, m)
        } else {
            val h12 = when (val mod = h24 % 12) {
                0 -> 12
                else -> mod
            }
            val suffix = if (h24 < 12) "AM" else "PM"
            "%d:%02d %s".format(h12, m, suffix)
        }
    }

    fun formatTimeLocalized(millis: Long, use24Hour: Boolean, langCode: String): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply { timeInMillis = millis }
        val h24 = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        if (use24Hour) return "%02d:%02d".format(h24, m)
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val suffix = if (langCode == "ar") {
            if (h24 < 12) "ص" else "م"
        } else {
            if (h24 < 12) "AM" else "PM"
        }
        return "%d:%02d %s".format(h12, m, suffix)
    }
}

data class HijriDate(val day: Int, val month: Int, val year: Int) {
    fun monthName(langCode: String): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (langCode) {
            "ar" -> MONTHS_AR[idx]
            "en" -> MONTHS_EN[idx]
            "es" -> MONTHS_ES[idx]
            else -> MONTHS_FR[idx]
        }
    }

    fun format(langCode: String, useArabicIndic: Boolean = false): String {
        val raw = "$day ${monthName(langCode)} $year" + if (langCode == "ar") " هـ" else " H"
        return com.example.i18n.convertDigits(raw, useArabicIndic)
    }

    companion object {
        private val MONTHS_AR = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الثاني", "جمادى الأولى", "جمادى الآخرة",
            "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        private val MONTHS_FR = listOf(
            "Mouharram", "Safar", "Rabi' al-Awwal", "Rabi' ath-Thani", "Joumada al-Oula", "Joumada ath-Thania",
            "Rajab", "Cha'ban", "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
        )
        private val MONTHS_EN = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula", "Jumada al-Thani",
            "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        private val MONTHS_ES = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Yumada al-Ula", "Yumada al-Thania",
            "Rayab", "Sha'ban", "Ramadán", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hiyyah"
        )
    }
}

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    /** Great Circle bearing in degrees clockwise from True North (0..360) toward the Kaaba. */
    fun qiblaBearingDegrees(lat: Double, lng: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LNG - lng)
        val y = sin(dLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(dLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    /** Approximate distance in km to Makkah (Kaaba). */
    fun distanceToKaabaKm(lat: Double, lng: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLon = Math.toRadians(KAABA_LNG - lng)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return r * c
    }

    /** Calculate civil/tabular Hijri date compatible with all Android API levels (minSdk 24+). */
    fun gregorianToHijri(cal: Calendar = Calendar.getInstance()): HijriDate {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val jd = gregorianToJulian(y, m, d)
        val l0 = jd - 1948440 + 10632
        val n = floor((l0 - 1) / 10631.0).toInt()
        var l = l0 - 10631 * n + 354
        val j = (floor((10985 - l) / 5316.0).toInt()) * (floor((50 * l) / 17719.0).toInt()) +
            (floor(l / 5670.0).toInt()) * (floor((43 * l) / 15238.0).toInt())
        l = l - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val month = floor((24 * l) / 709.0).toInt()
        val day = l - floor((709 * month) / 24.0).toInt()
        val year = 30 * n + j - 30
        return HijriDate(day.coerceIn(1, 30), month.coerceIn(1, 12), year)
    }

    private fun gregorianToJulian(year: Int, month: Int, day: Int): Int {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0).toInt()
        val b = 2 - a + floor(a / 4.0).toInt()
        return floor(365.25 * (y + 4716)).toInt() + floor(30.6001 * (m + 1)).toInt() + day + b - 1524
    }

    /** Compute solar prayer times for a date, location, timezone, calculation method, madhhab, and high-latitude rule. */
    fun calculate(
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: PrayerMethod,
        fajrOffsetMin: Int = 0,
        dhuhrOffsetMin: Int = 0,
        asrOffsetMin: Int = 0,
        maghribOffsetMin: Int = 0,
        ishaOffsetMin: Int = 0,
        dateCalendar: Calendar? = null,
        computeTomorrow: Boolean = true,
        asrJuristic: AsrJuristic = AsrJuristic.STANDARD,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    ): DailyPrayerTimes {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = (dateCalendar?.clone() as? Calendar) ?: Calendar.getInstance(tz)
        cal.timeZone = tz
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val noonCal = Calendar.getInstance(tz).apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(noonCal.timeInMillis) / 3_600_000.0

        val jd = julianDateDouble(year, month, day) - longitude / (15.0 * 24.0)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqt = q / 15.0 - ra

        val dhuhrBase = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqt)
        val sunHA = hourAngleRaw(latitude, decl, -0.833) ?: run {
            val denom = cosDeg(latitude) * cosDeg(decl)
            val ratio = if (abs(denom) < 1e-9) 0.0 else (sinDeg(-0.833) - sinDeg(latitude) * sinDeg(decl)) / denom
            if (ratio < -1.0) 172.5 else 7.5
        }
        val sunriseBase = dhuhrBase - sunHA / 15.0
        val sunsetBase = dhuhrBase + sunHA / 15.0
        val nightHours = (24.0 - (sunsetBase - sunriseBase)).coerceAtLeast(1.0)

        val rawFajrHA = hourAngleRaw(latitude, decl, -method.fajrAngle)
        val fajrRaw = rawFajrHA?.let { dhuhrBase - it / 15.0 }
        val fajrBase = if (highLatitudeRule != HighLatitudeRule.NONE) {
            val maxDiff = highLatitudeRule.nightPortion(method.fajrAngle) * nightHours
            if (fajrRaw == null || (sunriseBase - fajrRaw) > maxDiff) {
                sunriseBase - maxDiff
            } else {
                fajrRaw
            }
        } else {
            dhuhrBase - hourAngle(latitude, decl, -method.fajrAngle) / 15.0
        }

        val asrAlt = Math.toDegrees(atan(1.0 / (asrJuristic.shadowFactor + tanDeg(abs(latitude - decl)))))
        val asrHA = hourAngleRaw(latitude, decl, asrAlt) ?: (sunHA * 0.6)
        val asrBase = (dhuhrBase + asrHA / 15.0).coerceAtMost(sunsetBase - 0.05)

        val ishaBase = if (method.ishaIntervalMin != null) {
            val intervalHours = method.ishaIntervalMin / 60.0
            if (highLatitudeRule != HighLatitudeRule.NONE && intervalHours > nightHours * 0.5) {
                sunsetBase + (nightHours * 0.5)
            } else {
                sunsetBase + intervalHours
            }
        } else {
            val rawIshaHA = hourAngleRaw(latitude, decl, -method.ishaAngle)
            val ishaRaw = rawIshaHA?.let { dhuhrBase + it / 15.0 }
            if (highLatitudeRule != HighLatitudeRule.NONE) {
                val maxDiff = highLatitudeRule.nightPortion(method.ishaAngle) * nightHours
                if (ishaRaw == null || (ishaRaw - sunsetBase) > maxDiff) {
                    sunsetBase + maxDiff
                } else {
                    ishaRaw
                }
            } else {
                dhuhrBase + hourAngle(latitude, decl, -method.ishaAngle) / 15.0
            }
        }

        // Compute wall-clock timestamps relative to local solar noon so DST transitions
        // at 02:00/03:00 never shift Dhuhr, Asr, Maghrib, or Isha by one full hour.
        val noonMs = noonCal.timeInMillis
        fun toMs(hours: Double, extraMin: Int): Long {
            val totalMin = kotlin.math.round(hours * 60.0).toLong() + extraMin
            val targetCal = Calendar.getInstance(tz).apply {
                set(year, month - 1, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
                val modMin = totalMin % 1440L
                val extraDays = (totalMin / 1440L).toInt()
                if (extraDays > 0) add(Calendar.DAY_OF_MONTH, extraDays)
                set(Calendar.HOUR_OF_DAY, (modMin / 60L).toInt())
                set(Calendar.MINUTE, (modMin % 60L).toInt())
            }
            return if (totalMin < 0L) noonMs + (totalMin - 720L) * 60_000L else targetCal.timeInMillis
        }

        val fajrMs = toMs(fajrBase, fajrOffsetMin)
        val sunriseMs = toMs(sunriseBase, 0).coerceAtLeast(fajrMs + 60_000L)
        val dhuhrMs = toMs(dhuhrBase, method.dhuhrMarginMin + dhuhrOffsetMin).coerceAtLeast(sunriseMs + 60_000L)
        val asrMs = toMs(asrBase, asrOffsetMin).coerceAtLeast(dhuhrMs + 60_000L)
        val maghribMs = toMs(sunsetBase, method.maghribMarginMin + maghribOffsetMin).coerceAtLeast(asrMs + 60_000L)
        var ishaFinal = toMs(ishaBase, ishaOffsetMin).coerceAtLeast(maghribMs + 60_000L)
        var tomorrowFajr = if (computeTomorrow) {
            val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            calculate(
                latitude = latitude,
                longitude = longitude,
                timeZoneId = timeZoneId,
                method = method,
                fajrOffsetMin = fajrOffsetMin,
                dhuhrOffsetMin = dhuhrOffsetMin,
                asrOffsetMin = asrOffsetMin,
                maghribOffsetMin = maghribOffsetMin,
                ishaOffsetMin = ishaOffsetMin,
                dateCalendar = tomorrowCal,
                computeTomorrow = false,
                asrJuristic = asrJuristic,
                highLatitudeRule = highLatitudeRule,
            ).fajrMillis
        } else {
            fajrMs + 86_400_000L
        }
        if (tomorrowFajr <= ishaFinal) {
            if (tomorrowFajr > maghribMs + 60_000L) {
                ishaFinal = tomorrowFajr - 60_000L
            } else {
                tomorrowFajr = ishaFinal + 60_000L
            }
        }

        return DailyPrayerTimes(
            imsakMillis = fajrMs - 10 * 60_000L,
            fajrMillis = fajrMs,
            sunriseMillis = sunriseMs,
            dhuhrMillis = dhuhrMs,
            asrMillis = asrMs,
            maghribMillis = maghribMs,
            ishaMillis = ishaFinal,
            iftarMillis = maghribMs,
            timeZoneId = timeZoneId,
            method = method,
            tomorrowFajrMillis = tomorrowFajr,
        )
    }

    private fun julianDateDouble(y: Int, m: Int, d: Int): Double {
        var yr = y
        var mo = m
        if (mo <= 2) {
            yr -= 1
            mo += 12
        }
        val a = floor(yr / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (yr + 4716)) + floor(30.6001 * (mo + 1)) + d + b - 1524.5
    }

    private fun hourAngleRaw(lat: Double, decl: Double, altitude: Double): Double? {
        val numerator = sinDeg(altitude) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        if (abs(denominator) < 1e-9) return null
        val ratio = numerator / denominator
        if (ratio < -1.0 || ratio > 1.0) return null
        return Math.toDegrees(acos(ratio))
    }

    private fun hourAngle(lat: Double, decl: Double, altitude: Double): Double {
        val numerator = sinDeg(altitude) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val ratio = if (abs(denominator) < 1e-9) 0.0 else (numerator / denominator).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(ratio))
    }

    /** Returns true if Daylight Saving Time is active for [timeZoneId] at [atMs]. */
    fun isDstActive(timeZoneId: String, atMs: Long = System.currentTimeMillis()): Boolean {
        val tz = TimeZone.getTimeZone(timeZoneId)
        return tz.inDaylightTime(java.util.Date(atMs))
    }

    /** Formats UTC offset like "UTC+1" or "UTC-5:30" for [timeZoneId] at [atMs]. */
    fun timeZoneOffsetLabel(timeZoneId: String, atMs: Long = System.currentTimeMillis()): String {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val offsetMin = tz.getOffset(atMs) / 60_000
        val sign = if (offsetMin >= 0) "+" else "-"
        val absMin = abs(offsetMin)
        val h = absMin / 60
        val m = absMin % 60
        return if (m == 0) "UTC$sign$h" else "UTC$sign$h:%02d".format(m)
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(a: Double): Double = ((a % 24.0) + 24.0) % 24.0
}
