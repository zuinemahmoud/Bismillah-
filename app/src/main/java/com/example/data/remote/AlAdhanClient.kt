package com.example.data.remote

import com.example.domain.AsrJuristic
import com.example.domain.DailyPrayerTimes
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class AlAdhanTimingsResult(
    val isoDate: String,
    val timeZoneId: String,
    val lat: Double,
    val lng: Double,
    val methodId: String,
    val asrJuristicId: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val imsak: String,
    val rawJson: String,
)

/**
 * Optional online prayer timings client powered by the public AlAdhan REST API over HTTPS.
 * Local Adhan calculation remains the default offline source and automatic fallback.
 */
object AlAdhanClient {

    private val http: OkHttpClient by lazy {
        AppHttpClients.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun currentIsoDate(timeZoneId: String, nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply { timeInMillis = nowMs }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    suspend fun fetchTodayTimings(
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: PrayerMethod,
        asrJuristic: AsrJuristic,
        nowMs: Long = System.currentTimeMillis(),
    ): Result<AlAdhanTimingsResult> = withContext(Dispatchers.IO) {
        try {
            val epochSec = nowMs / 1000L
            val latStr = "%.5f".format(java.util.Locale.US, latitude)
            val lngStr = "%.5f".format(java.util.Locale.US, longitude)
            val encodedTz = java.net.URLEncoder.encode(timeZoneId, "UTF-8")
            val url = "https://api.aladhan.com/v1/timings/$epochSec" +
                "?latitude=$latStr&longitude=$lngStr" +
                "&method=${method.alAdhanMethodId}" +
                "&school=${asrJuristic.alAdhanSchoolId}" +
                "&timezonestring=$encodedTz"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                val parsed = parseTimingsJson(
                    rawJson = body,
                    fallbackDate = currentIsoDate(timeZoneId, nowMs),
                    fallbackTimeZoneId = timeZoneId,
                    lat = latitude,
                    lng = longitude,
                    methodId = method.id,
                    asrJuristicId = asrJuristic.id,
                ) ?: return@withContext Result.failure(IllegalStateException("Invalid AlAdhan payload"))
                Result.success(parsed)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun parseTimingsJson(
        rawJson: String,
        fallbackDate: String,
        fallbackTimeZoneId: String,
        lat: Double,
        lng: Double,
        methodId: String,
        asrJuristicId: String,
    ): AlAdhanTimingsResult? {
        if (rawJson.isBlank()) return null
        return runCatching {
            val root = JSONObject(rawJson)
            if (root.optInt("code", 200) != 200) return@runCatching null
            val data = root.optJSONObject("data") ?: return@runCatching null
            val timings = data.optJSONObject("timings") ?: return@runCatching null
            val meta = data.optJSONObject("meta")
            val resolvedTz = meta?.optString("timezone")?.takeIf { it.isNotBlank() } ?: fallbackTimeZoneId
            val clean = { key: String ->
                timings.optString(key, "").trim().substringBefore(" ").take(5)
            }
            val fajr = clean("Fajr")
            val sunrise = clean("Sunrise")
            val dhuhr = clean("Dhuhr")
            val asr = clean("Asr")
            val maghrib = clean("Maghrib")
            val isha = clean("Isha")
            val imsak = clean("Imsak").ifBlank { fajr }
            if (!isValidHHmm(fajr) || !isValidHHmm(dhuhr) || !isValidHHmm(asr) || !isValidHHmm(maghrib) || !isValidHHmm(isha)) {
                return@runCatching null
            }
            val normalizedJson = JSONObject().apply {
                put("isoDate", fallbackDate)
                put("timeZoneId", resolvedTz)
                put("lat", lat)
                put("lng", lng)
                put("methodId", methodId)
                put("asrJuristicId", asrJuristicId)
                put("fajr", fajr)
                put("sunrise", if (isValidHHmm(sunrise)) sunrise else fajr)
                put("dhuhr", dhuhr)
                put("asr", asr)
                put("maghrib", maghrib)
                put("isha", isha)
                put("imsak", if (isValidHHmm(imsak)) imsak else fajr)
            }.toString()
            AlAdhanTimingsResult(
                isoDate = fallbackDate,
                timeZoneId = resolvedTz,
                lat = lat,
                lng = lng,
                methodId = methodId,
                asrJuristicId = asrJuristicId,
                fajr = fajr,
                sunrise = if (isValidHHmm(sunrise)) sunrise else fajr,
                dhuhr = dhuhr,
                asr = asr,
                maghrib = maghrib,
                isha = isha,
                imsak = if (isValidHHmm(imsak)) imsak else fajr,
                rawJson = normalizedJson,
            )
        }.getOrNull()
    }

    fun decodeCachedJson(cachedJson: String): AlAdhanTimingsResult? {
        if (cachedJson.isBlank()) return null
        return runCatching {
            val o = JSONObject(cachedJson)
            val fajr = o.optString("fajr")
            val dhuhr = o.optString("dhuhr")
            val asr = o.optString("asr")
            val maghrib = o.optString("maghrib")
            val isha = o.optString("isha")
            if (!isValidHHmm(fajr) || !isValidHHmm(dhuhr) || !isValidHHmm(asr) || !isValidHHmm(maghrib) || !isValidHHmm(isha)) {
                return@runCatching null
            }
            AlAdhanTimingsResult(
                isoDate = o.optString("isoDate"),
                timeZoneId = o.optString("timeZoneId", "UTC"),
                lat = o.optDouble("lat", 0.0),
                lng = o.optDouble("lng", 0.0),
                methodId = o.optString("methodId", PrayerMethod.MWL.id),
                asrJuristicId = o.optString("asrJuristicId", AsrJuristic.STANDARD.id),
                fajr = fajr,
                sunrise = o.optString("sunrise", fajr),
                dhuhr = dhuhr,
                asr = asr,
                maghrib = maghrib,
                isha = isha,
                imsak = o.optString("imsak", fajr),
                rawJson = cachedJson,
            )
        }.getOrNull()
    }

    /** Converts cached AlAdhan HH:mm strings into epoch millis with manual offsets applied. */
    fun toDailyPrayerTimes(
        cached: AlAdhanTimingsResult,
        fajrOffsetMin: Int = 0,
        dhuhrOffsetMin: Int = 0,
        asrOffsetMin: Int = 0,
        maghribOffsetMin: Int = 0,
        ishaOffsetMin: Int = 0,
        dateCalendar: Calendar? = null,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    ): DailyPrayerTimes {
        val tz = TimeZone.getTimeZone(cached.timeZoneId)
        val baseCal = (dateCalendar?.clone() as? Calendar) ?: Calendar.getInstance(tz)
        baseCal.timeZone = tz
        val year = baseCal.get(Calendar.YEAR)
        val month = baseCal.get(Calendar.MONTH)
        val day = baseCal.get(Calendar.DAY_OF_MONTH)
        fun parseMs(hhmm: String, extraMin: Int): Long {
            val parts = hhmm.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            return Calendar.getInstance(tz).apply {
                set(year, month, day, h, m, 0)
                set(Calendar.MILLISECOND, 0)
                if (extraMin != 0) add(Calendar.MINUTE, extraMin)
            }.timeInMillis
        }
        val method = PrayerMethod.fromId(cached.methodId)
        val fajrMs = parseMs(cached.fajr, fajrOffsetMin)
        val maghribMs = parseMs(cached.maghrib, maghribOffsetMin)
        val tomorrowCal = Calendar.getInstance(tz).apply {
            set(year, month, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val tomorrowFajr = PrayerTimeCalculator.calculate(
            latitude = cached.lat,
            longitude = cached.lng,
            timeZoneId = cached.timeZoneId,
            method = method,
            fajrOffsetMin = fajrOffsetMin,
            dhuhrOffsetMin = dhuhrOffsetMin,
            asrOffsetMin = asrOffsetMin,
            maghribOffsetMin = maghribOffsetMin,
            ishaOffsetMin = ishaOffsetMin,
            dateCalendar = tomorrowCal,
            computeTomorrow = false,
            asrJuristic = AsrJuristic.fromId(cached.asrJuristicId),
            highLatitudeRule = highLatitudeRule,
        ).fajrMillis
        return DailyPrayerTimes(
            imsakMillis = parseMs(cached.imsak, fajrOffsetMin),
            fajrMillis = fajrMs,
            sunriseMillis = parseMs(cached.sunrise, 0),
            dhuhrMillis = parseMs(cached.dhuhr, dhuhrOffsetMin),
            asrMillis = parseMs(cached.asr, asrOffsetMin),
            maghribMillis = maghribMs,
            ishaMillis = parseMs(cached.isha, ishaOffsetMin),
            iftarMillis = maghribMs,
            timeZoneId = cached.timeZoneId,
            method = method,
            tomorrowFajrMillis = tomorrowFajr,
            sourceTag = "aladhan",
        )
    }

    private fun isValidHHmm(value: String): Boolean {
        val m = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$").matchEntire(value)
        return m != null
    }
}
