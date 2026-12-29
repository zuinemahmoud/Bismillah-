package com.example.domain

import com.example.data.catalog.EncyclopediaProphetsData
import com.example.data.catalog.IstighfarHistoryCodec
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * One real, user-logged day inside the rolling 90-day progress ledger.
 * Zero fake or simulated entries are ever created.
 */
data class DailyProgressEntry(
    val isoDate: String,
    val prayersDone: Set<String> = emptySet(),
    val quranPages: Int = 0,
    val storiesReadIds: Set<String> = emptySet(),
    val tasbihCount: Int = 0,
)

/**
 * Pure JSON codec persisting daily progress across prayers, Quran pages,
 * Quranic stories read, and Tasbih counts (capped at 90 days).
 * Safe against empty or corrupt JSON payloads.
 */
object ProgressHistoryCodec {
    private const val MAX_DAYS = 90
    val FIVE_PRAYERS: List<String> = listOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")

    fun decode(rawJson: String): List<DailyProgressEntry> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val date = o.optString("date").trim()
                    if (date.isBlank()) continue
                    val prayersArr = o.optJSONArray("prayers")
                    val prayers = buildSet {
                        if (prayersArr != null) {
                            for (j in 0 until prayersArr.length()) {
                                val p = prayersArr.optString(j).trim().uppercase(Locale.ROOT)
                                if (p in FIVE_PRAYERS) add(p)
                            }
                        }
                    }
                    val storiesArr = o.optJSONArray("stories")
                    val stories = buildSet {
                        if (storiesArr != null) {
                            for (j in 0 until storiesArr.length()) {
                                val sid = storiesArr.optString(j).trim()
                                if (sid.isNotBlank()) add(sid)
                            }
                        }
                    }
                    add(
                        DailyProgressEntry(
                            isoDate = date,
                            prayersDone = prayers,
                            quranPages = o.optInt("pages", 0).coerceAtLeast(0),
                            storiesReadIds = stories,
                            tasbihCount = o.optInt("tasbih", 0).coerceAtLeast(0),
                        )
                    )
                }
            }.sortedByDescending { it.isoDate }
        }.getOrDefault(emptyList())
    }

    fun encode(entries: List<DailyProgressEntry>): String {
        val arr = JSONArray()
        entries.sortedByDescending { it.isoDate }.take(MAX_DAYS).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("date", e.isoDate)
                    put("pages", e.quranPages.coerceAtLeast(0))
                    put("tasbih", e.tasbihCount.coerceAtLeast(0))
                    put("prayers", JSONArray(e.prayersDone.filter { it in FIVE_PRAYERS }.sorted()))
                    put("stories", JSONArray(e.storiesReadIds.filter { it.isNotBlank() }.sorted()))
                }
            )
        }
        return arr.toString()
    }

    private fun upsert(
        rawJson: String,
        isoDate: String,
        transform: (DailyProgressEntry) -> DailyProgressEntry,
    ): String {
        val list = decode(rawJson).toMutableList()
        val idx = list.indexOfFirst { it.isoDate == isoDate }
        val base = if (idx >= 0) list[idx] else DailyProgressEntry(isoDate = isoDate)
        val updated = transform(base)
        val isEmpty = updated.prayersDone.isEmpty() &&
            updated.quranPages == 0 &&
            updated.storiesReadIds.isEmpty() &&
            updated.tasbihCount == 0
        if (idx >= 0) {
            if (isEmpty) list.removeAt(idx) else list[idx] = updated
        } else if (!isEmpty) {
            list.add(updated)
        }
        return encode(list)
    }

    fun upsertPrayerSet(rawJson: String, isoDate: String, prayers: Set<String>): String {
        val clean = prayers.map { it.uppercase(Locale.ROOT) }.filter { it in FIVE_PRAYERS }.toSet()
        return upsert(rawJson, isoDate) { it.copy(prayersDone = clean) }
    }

    fun upsertQuranPages(rawJson: String, isoDate: String, pagesToday: Int): String =
        upsert(rawJson, isoDate) { it.copy(quranPages = pagesToday.coerceAtLeast(0)) }

    fun recordStoryRead(rawJson: String, isoDate: String, storyId: String): String {
        val clean = storyId.trim()
        if (clean.isBlank()) return rawJson
        return upsert(rawJson, isoDate) { it.copy(storiesReadIds = it.storiesReadIds + clean) }
    }

    fun upsertTasbihCount(rawJson: String, isoDate: String, count: Int): String =
        upsert(rawJson, isoDate) { it.copy(tasbihCount = count.coerceAtLeast(0)) }
}

data class DashboardDayPoint(
    val isoDate: String,
    val shortLabel: String, // e.g. "Lun", "29"
    val dayNumberLabel: String, // e.g. "29"
    val prayersDone: Set<String>,
    val prayerCount: Int,
    val dhikrCount: Int,
    val dhikrTarget: Int,
    val quranPages: Int,
    val storiesReadCount: Int,
    val isToday: Boolean,
) {
    val hasAnyActivity: Boolean
        get() = prayerCount > 0 || dhikrCount > 0 || quranPages > 0 || storiesReadCount > 0
}

data class PrayerRegularityStat(
    val prayerKey: String,
    val completedDays: Int,
    val totalDays: Int,
    val rateFraction: Float,
)

data class ProgressDashboardSnapshot(
    val windowDays: Int,
    val dayPoints: List<DashboardDayPoint>, // oldest -> newest
    val activeDaysCount: Int,
    // Prayers
    val todayPrayersCount: Int,
    val totalPrayersCompleted: Int,
    val prayerRegularityFraction: Float,
    val prayerPerfectDays: Int,
    val prayerStreakDays: Int,
    val perPrayerStats: List<PrayerRegularityStat>,
    // Dhikr (Istighfar + Tasbih)
    val todayDhikrCount: Int,
    val dhikrDailyTarget: Int,
    val totalDhikrInWindow: Int,
    val averageDhikrPerActiveDay: Int,
    val dhikrGoalDays: Int,
    val dhikrStreakDays: Int,
    val dhikrPeakDayCount: Int,
    // Quran stories & reading
    val storiesReadTotal: Int,
    val storiesCatalogTotal: Int,
    val totalStoriesInWindow: Int,
    val totalQuranPagesInWindow: Int,
    val todayQuranPages: Int,
    val quranDailyGoalPages: Int,
    val khatmaPagesTotal: Int,
    val khatmaCount: Int,
) {
    val hasAnyHistory: Boolean get() = activeDaysCount > 0 || storiesReadTotal > 0 || khatmaPagesTotal > 0
}

object ProgressDashboardBuilder {

    fun currentIsoDate(cal: Calendar = Calendar.getInstance()): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(Locale.US, y, m, d)
    }

    fun buildSnapshot(
        settings: UserSettings,
        encyclopediaReadProphetIds: Set<String> = emptySet(),
        windowDays: Int = 7,
        lang: AppLanguage = settings.language,
        nowCal: Calendar = Calendar.getInstance(),
    ): ProgressDashboardSnapshot {
        val safeWindow = if (windowDays >= 20) 30 else 7
        val todayIso = currentIsoDate(nowCal)

        val progressByDate = ProgressHistoryCodec.decode(settings.progressHistoryJson)
            .associateBy { it.isoDate }
        val istighfarByDate = IstighfarHistoryCodec.decode(settings.istighfarHistoryJson)
            .associateBy { it.isoDate }

        val locale = Locale.forLanguageTag(lang.code)
        val weekdayFmt = SimpleDateFormat("EEE", locale)

        val dayPoints = buildList {
            for (offset in (safeWindow - 1) downTo 0) {
                val c = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -offset) }
                val iso = currentIsoDate(c)
                val isToday = iso == todayIso
                val entry = progressByDate[iso]
                val istEntry = istighfarByDate[iso]

                val prayersSet = buildSet {
                    entry?.prayersDone?.let { addAll(it) }
                    if (isToday) {
                        settings.dailyPrayersChecked
                            .map { it.uppercase(Locale.ROOT) }
                            .filter { it in ProgressHistoryCodec.FIVE_PRAYERS }
                            .forEach { add(it) }
                    }
                }

                val istCount = if (isToday) maxOf(settings.istighfarCount, istEntry?.count ?: 0) else (istEntry?.count ?: 0)
                val tasbihCount = if (isToday) maxOf(settings.tasbihCount, entry?.tasbihCount ?: 0) else (entry?.tasbihCount ?: 0)
                val dhikrTotal = istCount + tasbihCount
                val dhikrTarget = if (isToday) settings.istighfarTarget.coerceAtLeast(1) else (istEntry?.target ?: settings.istighfarTarget).coerceAtLeast(1)

                val pages = if (isToday) maxOf(settings.pagesReadToday, entry?.quranPages ?: 0) else (entry?.quranPages ?: 0)
                val storiesCount = entry?.storiesReadIds?.size ?: 0

                val shortLabel = weekdayFmt.format(c.time).replace(".", "").take(3)
                val dayNum = c.get(Calendar.DAY_OF_MONTH).toString()

                add(
                    DashboardDayPoint(
                        isoDate = iso,
                        shortLabel = shortLabel,
                        dayNumberLabel = dayNum,
                        prayersDone = prayersSet,
                        prayerCount = prayersSet.size,
                        dhikrCount = dhikrTotal,
                        dhikrTarget = dhikrTarget,
                        quranPages = pages,
                        storiesReadCount = storiesCount,
                        isToday = isToday,
                    )
                )
            }
        }

        // Union of all story IDs ever read (DataStore ledger + Room Encyclopedia progress)
        val allStoriesRead = buildSet {
            addAll(settings.readQuranStoryIds)
            progressByDate.values.forEach { addAll(it.storiesReadIds) }
            encyclopediaReadProphetIds.forEach { add(it) }
        }
        val storiesCatalogTotal = EncyclopediaProphetsData.all25QuranicProphets.size.coerceAtLeast(1)

        val activeDays = dayPoints.count { it.hasAnyActivity }

        // Prayer metrics
        val todayPoint = dayPoints.lastOrNull()
        val todayPrayersCount = todayPoint?.prayerCount ?: 0
        val totalPrayers = dayPoints.sumOf { it.prayerCount }
        val prayerDenom = (safeWindow * 5).coerceAtLeast(1)
        val prayerRegFraction = (totalPrayers.toFloat() / prayerDenom.toFloat()).coerceIn(0f, 1f)
        val prayerPerfectDays = dayPoints.count { it.prayerCount == 5 }
        val prayerStreak = computeTrailingStreak(dayPoints) { it.prayerCount == 5 }
        val perPrayerStats = ProgressHistoryCodec.FIVE_PRAYERS.map { pKey ->
            val count = dayPoints.count { pKey in it.prayersDone }
            PrayerRegularityStat(
                prayerKey = pKey,
                completedDays = count,
                totalDays = safeWindow,
                rateFraction = (count.toFloat() / safeWindow.toFloat()).coerceIn(0f, 1f),
            )
        }

        // Dhikr metrics
        val todayDhikr = todayPoint?.dhikrCount ?: 0
        val totalDhikr = dayPoints.sumOf { it.dhikrCount }
        val dhikrActiveDays = dayPoints.count { it.dhikrCount > 0 }
        val avgDhikr = if (dhikrActiveDays > 0) totalDhikr / dhikrActiveDays else 0
        val dhikrGoalDays = dayPoints.count { it.dhikrCount >= it.dhikrTarget && it.dhikrTarget > 0 }
        val dhikrStreak = computeTrailingStreak(dayPoints) { it.dhikrCount > 0 }
        val dhikrPeak = dayPoints.maxOfOrNull { it.dhikrCount } ?: 0

        return ProgressDashboardSnapshot(
            windowDays = safeWindow,
            dayPoints = dayPoints,
            activeDaysCount = activeDays,
            todayPrayersCount = todayPrayersCount,
            totalPrayersCompleted = totalPrayers,
            prayerRegularityFraction = prayerRegFraction,
            prayerPerfectDays = prayerPerfectDays,
            prayerStreakDays = prayerStreak,
            perPrayerStats = perPrayerStats,
            todayDhikrCount = todayDhikr,
            dhikrDailyTarget = settings.istighfarTarget.coerceAtLeast(1),
            totalDhikrInWindow = totalDhikr,
            averageDhikrPerActiveDay = avgDhikr,
            dhikrGoalDays = dhikrGoalDays,
            dhikrStreakDays = dhikrStreak,
            dhikrPeakDayCount = dhikrPeak,
            storiesReadTotal = allStoriesRead.size.coerceAtMost(storiesCatalogTotal),
            storiesCatalogTotal = storiesCatalogTotal,
            totalStoriesInWindow = dayPoints.sumOf { it.storiesReadCount },
            totalQuranPagesInWindow = dayPoints.sumOf { it.quranPages },
            todayQuranPages = todayPoint?.quranPages ?: 0,
            quranDailyGoalPages = settings.dailyGoalPages.coerceAtLeast(1),
            khatmaPagesTotal = settings.totalPagesRead.coerceIn(0, 604),
            khatmaCount = settings.khatmaCount.coerceAtLeast(0),
        )
    }

    /** Counts consecutive active days walking backwards from today (allows today to be still in progress). */
    private fun computeTrailingStreak(
        pointsOldestToNewest: List<DashboardDayPoint>,
        predicate: (DashboardDayPoint) -> Boolean,
    ): Int {
        if (pointsOldestToNewest.isEmpty()) return 0
        var streak = 0
        var idx = pointsOldestToNewest.lastIndex
        // If today isn't done yet, check from yesterday so active streaks stay encouraging
        if (idx >= 0 && pointsOldestToNewest[idx].isToday && !predicate(pointsOldestToNewest[idx])) {
            idx--
        }
        while (idx >= 0 && predicate(pointsOldestToNewest[idx])) {
            streak++
            idx--
        }
        return streak
    }
}
