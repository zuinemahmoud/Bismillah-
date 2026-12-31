package com.example.domain

import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToLong

enum class RamadanDayStatus {
    NONE,
    FASTED,
    MISSED_QADA,
}

data class RamadanJuzEntry(
    val juz: Int,
    val startSurah: Int,
    val startAyah: Int,
    val titleAr: String,
    val titleLatin: String,
)

data class RamadanDuaItem(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val arabic: String,
    val transliteration: String,
    val fr: String,
    val en: String,
    val es: String,
    val sourceAr: String,
    val sourceLatin: String,
)

data class RamadanTrackerState(
    val hijriYear: Int = 0,
    val fastedDays: Set<Int> = emptySet(),
    val missedDays: Set<Int> = emptySet(),
    val taraweehDays: Set<Int> = emptySet(),
    val khatmJuzDone: Set<Int> = emptySet(),
    val nightChecklist: Map<Int, Set<String>> = emptyMap(),
    val prepChecklist: Set<String> = emptySet(),
    val zakatFitrPeopleCount: Int = 1,
    val zakatFitrAmountPerPerson: Double = 7.0,
    val zakatFitrCurrency: String = "€",
    val zakatFitrPaid: Boolean = false,
) {
    fun statusForDay(day: Int): RamadanDayStatus = when {
        day in fastedDays -> RamadanDayStatus.FASTED
        day in missedDays -> RamadanDayStatus.MISSED_QADA
        else -> RamadanDayStatus.NONE
    }

    val totalZakatFitr: Double
        get() = (zakatFitrPeopleCount.coerceAtLeast(0) * zakatFitrAmountPerPerson.coerceAtLeast(0.0))

    fun checklistForNight(night: Int): Set<String> = nightChecklist[night].orEmpty()

    val khatmPercent: Float
        get() = (khatmJuzDone.size / 30f).coerceIn(0f, 1f)
}

data class RamadanMomentInfo(
    val currentHijri: HijriDate,
    val targetRamadanYear: Int,
    val isRamadanNow: Boolean,
    val currentRamadanDay: Int, // 1..30 when isRamadanNow, else 0
    val daysUntilRamadan: Int, // 0 when isRamadanNow
    val isLastTenNights: Boolean,
    val isOddNightTonight: Boolean,
    val estimatedStartMillis: Long,
    val estimatedEidMillis: Long,
    val lastThirdStartMillis: Long,
    val nextMilestoneKind: RamadanMilestoneKind,
    val nextMilestoneMillis: Long,
) {
    val isNearRamadanWindow: Boolean
        get() = isRamadanNow || daysUntilRamadan in 0..RamadanCalculator.RAMADAN_APPROACH_WINDOW_DAYS

    val remainingMonthsEstimate: Int
        get() = if (isRamadanNow) 0 else daysUntilRamadan.coerceAtLeast(0) / 30

    val remainingDaysAfterMonths: Int
        get() = if (isRamadanNow) 0 else daysUntilRamadan.coerceAtLeast(0) % 30
}

enum class RamadanMilestoneKind {
    IMSAK,
    FAJR,
    IFTAR,
    LAST_THIRD,
}

object RamadanStateCodec {

    fun encode(state: RamadanTrackerState): String {
        val root = JSONObject()
        root.put("hijriYear", state.hijriYear)
        root.put("fastedDays", JSONArray(state.fastedDays.filter { it in 1..30 }.sorted()))
        root.put("missedDays", JSONArray(state.missedDays.filter { it in 1..30 }.sorted()))
        root.put("taraweehDays", JSONArray(state.taraweehDays.filter { it in 1..30 }.sorted()))
        root.put("khatmJuzDone", JSONArray(state.khatmJuzDone.filter { it in 1..30 }.sorted()))
        val nightsObj = JSONObject()
        state.nightChecklist.forEach { (night, items) ->
            if (night in 21..30 && items.isNotEmpty()) {
                nightsObj.put(night.toString(), JSONArray(items.sorted()))
            }
        }
        root.put("nightChecklist", nightsObj)
        if (state.prepChecklist.isNotEmpty()) {
            root.put("prepChecklist", JSONArray(state.prepChecklist.filter { it.isNotBlank() }.sorted()))
        }
        root.put("zakatFitrPeopleCount", state.zakatFitrPeopleCount.coerceIn(1, 50))
        root.put("zakatFitrAmountPerPerson", state.zakatFitrAmountPerPerson.coerceIn(0.0, 5000.0))
        root.put("zakatFitrCurrency", state.zakatFitrCurrency.ifBlank { "€" }.take(6))
        root.put("zakatFitrPaid", state.zakatFitrPaid)
        return root.toString()
    }

    fun decode(rawJson: String): RamadanTrackerState {
        if (rawJson.isBlank()) return RamadanTrackerState()
        return runCatching {
            val root = JSONObject(rawJson)
            val fasted = parseIntSet(root.optJSONArray("fastedDays"), 1..30)
            val missed = parseIntSet(root.optJSONArray("missedDays"), 1..30) - fasted
            val taraweeh = parseIntSet(root.optJSONArray("taraweehDays"), 1..30)
            val khatm = parseIntSet(root.optJSONArray("khatmJuzDone"), 1..30)
            val nights = mutableMapOf<Int, Set<String>>()
            val nightsObj = root.optJSONObject("nightChecklist")
            if (nightsObj != null) {
                val keys = nightsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val n = k.toIntOrNull() ?: continue
                    if (n !in 21..30) continue
                    val arr = nightsObj.optJSONArray(k) ?: continue
                    val items = mutableSetOf<String>()
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i).trim()
                        if (s.isNotEmpty()) items.add(s)
                    }
                    if (items.isNotEmpty()) nights[n] = items
                }
            }
            val prepArr = root.optJSONArray("prepChecklist")
            val prep = mutableSetOf<String>()
            if (prepArr != null) {
                for (i in 0 until prepArr.length()) {
                    val s = prepArr.optString(i).trim()
                    if (s.isNotEmpty()) prep.add(s)
                }
            }
            val amtRaw = root.optDouble("zakatFitrAmountPerPerson", 7.0)
            val safeAmt = if (amtRaw.isFinite() && amtRaw >= 0.0) amtRaw.coerceAtMost(5000.0) else 7.0
            RamadanTrackerState(
                hijriYear = root.optInt("hijriYear", 0),
                fastedDays = fasted,
                missedDays = missed,
                taraweehDays = taraweeh,
                khatmJuzDone = khatm,
                nightChecklist = nights,
                prepChecklist = prep,
                zakatFitrPeopleCount = root.optInt("zakatFitrPeopleCount", 1).coerceIn(1, 50),
                zakatFitrAmountPerPerson = safeAmt,
                zakatFitrCurrency = root.optString("zakatFitrCurrency", "€").ifBlank { "€" }.take(6),
                zakatFitrPaid = root.optBoolean("zakatFitrPaid", false),
            )
        }.getOrDefault(RamadanTrackerState())
    }

    private fun parseIntSet(arr: JSONArray?, validRange: IntRange): Set<Int> {
        if (arr == null) return emptySet()
        val out = mutableSetOf<Int>()
        for (i in 0 until arr.length()) {
            val v = arr.optInt(i, -1)
            if (v in validRange) out.add(v)
        }
        return out
    }
}

object RamadanCalculator {

    val NIGHT_TASK_IDS = listOf("qiyam", "quran", "dua_qadr", "sadaqa", "istighfar")

    val ODD_LAST_TEN_NIGHTS = listOf(21, 23, 25, 27, 29)

    /** Standard 30-Juz Mushaf starting Surah & Ayah mapping. */
    val JUZ_PLAN: List<RamadanJuzEntry> = listOf(
        RamadanJuzEntry(1, 1, 1, "آلم", "Al-Fatiha · 1:1"),
        RamadanJuzEntry(2, 2, 142, "سيقول", "Al-Baqarah · 2:142"),
        RamadanJuzEntry(3, 2, 253, "تلك الرسل", "Al-Baqarah · 2:253"),
        RamadanJuzEntry(4, 3, 93, "لن تنالوا", "Al-Imran · 3:93"),
        RamadanJuzEntry(5, 4, 24, "والمحصنات", "An-Nisa · 4:24"),
        RamadanJuzEntry(6, 4, 148, "لا يحب الله", "An-Nisa · 4:148"),
        RamadanJuzEntry(7, 5, 82, "وإذا سمعوا", "Al-Ma'idah · 5:82"),
        RamadanJuzEntry(8, 6, 111, "ولو أننا", "Al-An'am · 6:111"),
        RamadanJuzEntry(9, 7, 88, "قال الملأ", "Al-A'raf · 7:88"),
        RamadanJuzEntry(10, 8, 41, "واعلموا", "Al-Anfal · 8:41"),
        RamadanJuzEntry(11, 9, 93, "يعتذرون", "At-Tawbah · 9:93"),
        RamadanJuzEntry(12, 11, 6, "وما من دابة", "Hud · 11:6"),
        RamadanJuzEntry(13, 12, 53, "وما أبرئ", "Yusuf · 12:53"),
        RamadanJuzEntry(14, 15, 1, "ربما", "Al-Hijr · 15:1"),
        RamadanJuzEntry(15, 17, 1, "سبحان الذي", "Al-Isra · 17:1"),
        RamadanJuzEntry(16, 18, 75, "قال ألم", "Al-Kahf · 18:75"),
        RamadanJuzEntry(17, 21, 1, "اقترب", "Al-Anbiya · 21:1"),
        RamadanJuzEntry(18, 23, 1, "قد أفلح", "Al-Mu'minun · 23:1"),
        RamadanJuzEntry(19, 25, 21, "وقال الذين", "Al-Furqan · 25:21"),
        RamadanJuzEntry(20, 27, 56, "أمن خلق", "An-Naml · 27:56"),
        RamadanJuzEntry(21, 29, 46, "اتل ما أوحي", "Al-'Ankabut · 29:46"),
        RamadanJuzEntry(22, 33, 31, "ومن يقنت", "Al-Ahzab · 33:31"),
        RamadanJuzEntry(23, 36, 28, "وما لي", "Ya-Sin · 36:28"),
        RamadanJuzEntry(24, 39, 32, "فمن أظلم", "Az-Zumar · 39:32"),
        RamadanJuzEntry(25, 41, 47, "إليه يرد", "Fussilat · 41:47"),
        RamadanJuzEntry(26, 46, 1, "حم", "Al-Ahqaf · 46:1"),
        RamadanJuzEntry(27, 51, 31, "قال فما خطبكم", "Adh-Dhariyat · 51:31"),
        RamadanJuzEntry(28, 58, 1, "قد سمع الله", "Al-Mujadila · 58:1"),
        RamadanJuzEntry(29, 67, 1, "تبارك الذي", "Al-Mulk · 67:1"),
        RamadanJuzEntry(30, 78, 1, "عمّ", "An-Naba · 78:1"),
    )

    /** Authentic Sunni Ramadan invocations. */
    val RAMADAN_DUAS: List<RamadanDuaItem> = listOf(
        RamadanDuaItem(
            id = "iftar",
            titleAr = "دعاء الإفطار",
            titleFr = "Invocation de la rupture (Iftar)",
            titleEn = "Iftar invocation",
            titleEs = "Súplica de la ruptura (Iftar)",
            arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            transliteration = "Dhahaba adh-dhama'u wabtallatil-'urooqu, wa thabatal-ajru in sha'Allah",
            fr = "La soif est partie, les veines sont humidifiées et la récompense est confirmée, si Allah le veut.",
            en = "The thirst has gone, the veins are moistened, and the reward is assured, if Allah wills.",
            es = "La sed se ha ido, las venas se han humedecido y la recompensa está asegurada, si Dios quiere.",
            sourceAr = "سنن أبي داود ٢٣٥٧",
            sourceLatin = "Sunan Abi Dawud 2357",
        ),
        RamadanDuaItem(
            id = "laylat_al_qadr",
            titleAr = "دعاء ليلة القدر",
            titleFr = "Invocation de Laylat al-Qadr",
            titleEn = "Laylat al-Qadr invocation",
            titleEs = "Súplica de Laylat al-Qadr",
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni",
            fr = "Ô Allah, Tu es Indulgent, Tu aimes le pardon, alors pardonne-moi.",
            en = "O Allah, You are Pardoning and love to pardon, so pardon me.",
            es = "Oh Dios, Tú eres Indulgente y amas perdonar, así que perdóname.",
            sourceAr = "سنن الترمذي ٣٥١٣",
            sourceLatin = "Jami' at-Tirmidhi 3513",
        ),
        RamadanDuaItem(
            id = "breaking_fast_host",
            titleAr = "الدعاء لمن أفطر عنده",
            titleFr = "Pour celui qui offre le repas",
            titleEn = "For the host who provides Iftar",
            titleEs = "Para quien ofrece la cena de Iftar",
            arabic = "أَفْطَرَ عِنْدَكُمُ الصَّائِمُونَ، وَأَكَلَ طَعَامَكُمُ الأَبْرَارُ، وَصَلَّتْ عَلَيْكُمُ الْمَلائِكَةُ",
            transliteration = "Aftara 'indakumus-sa'imun, wa akala ta'amakumul-abrar, wa sallat 'alaykumul-mala'ikah",
            fr = "Que les jeûneurs rompent leur jeûne chez vous, que les pieux mangent votre nourriture et que les anges invoquent la bénédiction sur vous.",
            en = "May the fasting break their fast with you, may the righteous eat your food, and may the angels send blessings upon you.",
            es = "Que los ayunantes rompan su ayuno con vosotros, que los piadosos coman vuestra comida y que los ángeles pidan bendiciones para vosotros.",
            sourceAr = "سنن أبي داود ٣٨٥٤",
            sourceLatin = "Sunan Abi Dawud 3854",
        ),
    )

    /** Compute the start of the last third of the night between Maghrib and next Fajr. */
    fun computeLastThirdStartMillis(maghribMillis: Long, fajrMillis: Long): Long {
        val nextFajr = if (fajrMillis > maghribMillis) fajrMillis else fajrMillis + 24 * 60 * 60_000L
        val nightDuration = max(0L, nextFajr - maghribMillis)
        return maghribMillis + ((nightDuration * 2.0) / 3.0).roundToLong()
    }

    fun isOddNight(ramadanDay: Int): Boolean = ramadanDay in ODD_LAST_TEN_NIGHTS

    fun computeMoment(
        prayerTimes: DailyPrayerTimes,
        nowMs: Long,
        timeZoneId: String,
        hijriOffsetDays: Int,
    ): RamadanMomentInfo {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, hijriOffsetDays)
        }
        val currentHijri = PrayerTimeCalculator.gregorianToHijri(cal)
        val isRamadan = currentHijri.month == 9
        val targetYear = if (currentHijri.month <= 9) currentHijri.year else currentHijri.year + 1

        var daysUntil = 0
        var estimatedStartMs = nowMs
        if (!isRamadan) {
            val probe = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
            for (d in 1..370) {
                probe.add(Calendar.DAY_OF_MONTH, 1)
                val shifted = Calendar.getInstance(tz).apply {
                    timeInMillis = probe.timeInMillis
                    add(Calendar.DAY_OF_MONTH, hijriOffsetDays)
                }
                val h = PrayerTimeCalculator.gregorianToHijri(shifted)
                if (h.month == 9 && h.day == 1) {
                    daysUntil = d
                    estimatedStartMs = probe.timeInMillis
                    break
                }
            }
        } else {
            val probe = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
            probe.add(Calendar.DAY_OF_MONTH, -(currentHijri.day - 1))
            estimatedStartMs = probe.timeInMillis
        }

        // Estimated Eid al-Fitr (1st Shawwal)
        var estimatedEidMs = estimatedStartMs + 30L * 24L * 60L * 60_000L
        val eidProbe = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        for (d in 0..380) {
            val shifted = Calendar.getInstance(tz).apply {
                timeInMillis = eidProbe.timeInMillis
                add(Calendar.DAY_OF_MONTH, hijriOffsetDays)
            }
            val h = PrayerTimeCalculator.gregorianToHijri(shifted)
            if (h.month == 10 && h.day == 1 && h.year == targetYear) {
                estimatedEidMs = eidProbe.timeInMillis
                break
            }
            eidProbe.add(Calendar.DAY_OF_MONTH, 1)
        }

        val lastThirdToday = computeLastThirdStartMillis(
            maghribMillis = prayerTimes.maghribMillis,
            fajrMillis = prayerTimes.fajrMillis + 24 * 60 * 60_000L,
        )

        val (milestoneKind, milestoneMs) = when {
            nowMs < prayerTimes.imsakMillis -> RamadanMilestoneKind.IMSAK to prayerTimes.imsakMillis
            nowMs < prayerTimes.fajrMillis -> RamadanMilestoneKind.FAJR to prayerTimes.fajrMillis
            nowMs < prayerTimes.iftarMillis -> RamadanMilestoneKind.IFTAR to prayerTimes.iftarMillis
            nowMs < lastThirdToday -> RamadanMilestoneKind.LAST_THIRD to lastThirdToday
            else -> RamadanMilestoneKind.IMSAK to (prayerTimes.imsakMillis + 24 * 60 * 60_000L)
        }

        val isLastTen = isRamadan && currentHijri.day >= 20
        val isOddTonight = isRamadan && nowMs >= prayerTimes.maghribMillis && isOddNight(currentHijri.day + 1)
            || isRamadan && nowMs < prayerTimes.fajrMillis && isOddNight(currentHijri.day)

        return RamadanMomentInfo(
            currentHijri = currentHijri,
            targetRamadanYear = targetYear,
            isRamadanNow = isRamadan,
            currentRamadanDay = if (isRamadan) currentHijri.day.coerceIn(1, 30) else 0,
            daysUntilRamadan = daysUntil,
            isLastTenNights = isLastTen,
            isOddNightTonight = isOddTonight,
            estimatedStartMillis = estimatedStartMs,
            estimatedEidMillis = estimatedEidMs,
            lastThirdStartMillis = lastThirdToday,
            nextMilestoneKind = milestoneKind,
            nextMilestoneMillis = milestoneMs,
        )
    }

    /** Threshold in days (~4 lunar/gregorian months) when Ramadan appears in Simple/Normal mode too. */
    const val RAMADAN_APPROACH_WINDOW_DAYS = 120

    fun isRamadanNearOrActive(
        moment: RamadanMomentInfo,
        thresholdDays: Int = RAMADAN_APPROACH_WINDOW_DAYS,
    ): Boolean = moment.isRamadanNow || moment.daysUntilRamadan in 0..thresholdDays

    /**
     * Adaptive visibility rule:
     * - Student mode ("student"): ALWAYS visible so the student can inspect, prepare & revise year-round.
     * - Simple/Normal mode (!= "student"): visible ONLY when Ramadan is within ~3-4 months (<= 120 days) or active.
     */
    fun shouldShowRamadanModule(
        homeMode: String,
        moment: RamadanMomentInfo,
        thresholdDays: Int = RAMADAN_APPROACH_WINDOW_DAYS,
    ): Boolean = homeMode == "student" || isRamadanNearOrActive(moment, thresholdDays)

    /**
     * Whether the transversal "Spécial Ramadan" enrichments across the program are active:
     * active whenever Ramadan is within the approach window (<= 4 months) or underway.
     */
    fun isRamadanSpecialSeason(
        moment: RamadanMomentInfo,
        thresholdDays: Int = RAMADAN_APPROACH_WINDOW_DAYS,
    ): Boolean = isRamadanNearOrActive(moment, thresholdDays)

    fun countdownToRamadanFraction(daysUntil: Int): Float =
        ((355 - daysUntil.coerceIn(0, 355)) / 355f).coerceIn(0f, 1f)

    fun formatRemainingUntilRamadan(
        moment: RamadanMomentInfo,
        lang: AppLanguage,
        arabicDigits: Boolean,
    ): String {
        val raw = if (moment.isRamadanNow) {
            val remDays = (30 - moment.currentRamadanDay).coerceAtLeast(0)
            pickLang(
                lang,
                "اليوم ${moment.currentRamadanDay}/30 من رمضان · متبقٍ $remDays يومًا",
                "Jour ${moment.currentRamadanDay}/30 · Encore $remDays j avant l'Aïd",
                "Day ${moment.currentRamadanDay}/30 · $remDays d left until Eid",
                "Día ${moment.currentRamadanDay}/30 · Quedan $remDays d para el Eid",
            )
        } else {
            val total = moment.daysUntilRamadan.coerceAtLeast(0)
            val m = total / 30
            val d = total % 30
            when {
                m >= 1 && d > 0 -> pickLang(
                    lang,
                    "متبقٍ $m شهر و$d يومًا (≈ $total يومًا)",
                    "Dans $m mois et $d j (≈ $total jours)",
                    "In $m mo & $d d (~$total days)",
                    "Faltan $m meses y $d d (~$total días)",
                )
                m >= 1 -> pickLang(
                    lang,
                    "متبقٍ $m شهر بالضبط (≈ $total يومًا)",
                    "Dans $m mois environ ($total jours)",
                    "In ~$m months ($total days)",
                    "En ~$m meses ($total días)",
                )
                total == 0 -> pickLang(
                    lang,
                    "يبدأ رمضان قريبًا بإذن الله",
                    "Ramadan commence très bientôt",
                    "Ramadan starts very soon",
                    "Ramadán comienza muy pronto",
                )
                else -> pickLang(
                    lang,
                    "متبقٍ $total يومًا على رمضان",
                    "Dans $total jours avant Ramadan",
                    "In $total days until Ramadan",
                    "Faltan $total días para Ramadán",
                )
            }
        }
        return convertDigits(raw, arabicDigits)
    }

    /** Ensure state belongs to the target Ramadan year; preserves currency/people/amount settings on new year. */
    fun ensureYear(state: RamadanTrackerState, targetYear: Int): RamadanTrackerState {
        if (state.hijriYear == 0 || state.hijriYear == targetYear) {
            return if (state.hijriYear == 0) state.copy(hijriYear = targetYear) else state
        }
        return state.copy(
            hijriYear = targetYear,
            fastedDays = emptySet(),
            missedDays = emptySet(),
            taraweehDays = emptySet(),
            khatmJuzDone = emptySet(),
            nightChecklist = emptyMap(),
            prepChecklist = emptySet(),
            zakatFitrPaid = false,
        )
    }
}
