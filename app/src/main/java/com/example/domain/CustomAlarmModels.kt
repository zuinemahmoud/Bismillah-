package com.example.domain

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

/**
 * User-authored personal alarm entry persisted locally via DataStore JSON.
 * `daysOfWeek` uses java.util.Calendar day constants (Calendar.SUNDAY=1 .. Calendar.SATURDAY=7).
 * Empty set means repeat every day.
 */
data class CustomAlarmEntry(
    val id: String = UUID.randomUUID().toString().take(8),
    val label: String = "",
    val hour: Int = 6,
    val minute: Int = 0,
    val daysOfWeek: Set<Int> = emptySet(),
    val soundMode: String = "alarm", // "alarm", "default", "silent"
    val vibrate: Boolean = true,
    val enabled: Boolean = true,
) {
    fun formattedTime(use24Hour: Boolean): String {
        val safeH = hour.coerceIn(0, 23)
        val safeM = minute.coerceIn(0, 59)
        return if (use24Hour) {
            "%02d:%02d".format(safeH, safeM)
        } else {
            val h12 = when {
                safeH == 0 -> 12
                safeH > 12 -> safeH - 12
                else -> safeH
            }
            val suffix = if (safeH < 12) "AM" else "PM"
            "%d:%02d %s".format(h12, safeM, suffix)
        }
    }

    /**
     * Pure calculation returning the next future trigger timestamp in the active city's timezone.
     */
    fun nextTriggerMillis(nowMs: Long, timeZoneId: String): Long? {
        if (!enabled) return null
        val tz = TimeZone.getTimeZone(timeZoneId.ifBlank { TimeZone.getDefault().id })
        val safeH = hour.coerceIn(0, 23)
        val safeM = minute.coerceIn(0, 59)
        val base = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        for (dayOffset in 0..7) {
            val candidate = (base.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, dayOffset)
                set(Calendar.HOUR_OF_DAY, safeH)
                set(Calendar.MINUTE, safeM)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (candidate.timeInMillis <= nowMs) continue
            val dow = candidate.get(Calendar.DAY_OF_WEEK)
            if (daysOfWeek.isEmpty() || dow in daysOfWeek) {
                return candidate.timeInMillis
            }
        }
        return null
    }
}

object CustomAlarmsCodec {
    private const val MAX_ALARMS = 20

    fun encode(alarms: List<CustomAlarmEntry>): String {
        val arr = JSONArray()
        alarms.take(MAX_ALARMS).forEach { a ->
            val daysArr = JSONArray()
            a.daysOfWeek.sorted().forEach { daysArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("label", a.label)
                    put("hour", a.hour.coerceIn(0, 23))
                    put("minute", a.minute.coerceIn(0, 59))
                    put("days", daysArr)
                    put("soundMode", a.soundMode)
                    put("vibrate", a.vibrate)
                    put("enabled", a.enabled)
                }
            )
        }
        return arr.toString()
    }

    fun decode(rawJson: String): List<CustomAlarmEntry> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length().coerceAtMost(MAX_ALARMS)) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    if (id.isEmpty()) continue
                    val daysSet = mutableSetOf<Int>()
                    val daysArr = o.optJSONArray("days")
                    if (daysArr != null) {
                        for (j in 0 until daysArr.length()) {
                            val d = daysArr.optInt(j, -1)
                            if (d in Calendar.SUNDAY..Calendar.SATURDAY) daysSet.add(d)
                        }
                    }
                    val soundRaw = o.optString("soundMode", "alarm")
                    val soundMode = if (soundRaw in setOf("alarm", "default", "silent")) soundRaw else "alarm"
                    add(
                        CustomAlarmEntry(
                            id = id,
                            label = o.optString("label", "").take(60),
                            hour = o.optInt("hour", 6).coerceIn(0, 23),
                            minute = o.optInt("minute", 0).coerceIn(0, 59),
                            daysOfWeek = daysSet,
                            soundMode = soundMode,
                            vibrate = o.optBoolean("vibrate", true),
                            enabled = o.optBoolean("enabled", true),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

/** Pure helpers for Phase 5 smart alarm trigger times. */
object SmartAlarmCalculator {
    fun nextFajrWakeMillis(
        today: DailyPrayerTimes,
        tomorrow: DailyPrayerTimes,
        minutesBefore: Int,
        nowMs: Long,
    ): Long? {
        val leadMs = minutesBefore.coerceIn(5, 90) * 60_000L
        val todayTrigger = today.fajrMillis - leadMs
        if (todayTrigger > nowMs) return todayTrigger
        val tomorrowTrigger = tomorrow.fajrMillis - leadMs
        return if (tomorrowTrigger > nowMs) tomorrowTrigger else null
    }

    fun nextLastThirdWakeMillis(
        today: DailyPrayerTimes,
        tomorrow: DailyPrayerTimes,
        offsetMinutes: Int,
        nowMs: Long,
    ): Long? {
        val offsetMs = offsetMinutes.coerceIn(-45, 45) * 60_000L
        val todayNight = today.lastThirdOfNightMillis() + offsetMs
        if (todayNight > nowMs) return todayNight
        val tomorrowNight = tomorrow.lastThirdOfNightMillis() + offsetMs
        return if (tomorrowNight > nowMs) tomorrowNight else null
    }

    fun nextWeeklyDaysMillis(
        targetDaysOfWeek: Set<Int>,
        hour: Int,
        minute: Int,
        nowMs: Long,
        timeZoneId: String,
    ): Long? {
        if (targetDaysOfWeek.isEmpty()) return null
        val tz = TimeZone.getTimeZone(timeZoneId.ifBlank { TimeZone.getDefault().id })
        val base = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        for (offset in 0..7) {
            val cal = (base.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, offset)
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis > nowMs && cal.get(Calendar.DAY_OF_WEEK) in targetDaysOfWeek) {
                return cal.timeInMillis
            }
        }
        return null
    }
}
