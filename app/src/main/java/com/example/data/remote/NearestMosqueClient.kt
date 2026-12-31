package com.example.data.remote

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A real mosque entry retrieved from OpenStreetMap via the public Overpass API.
 */
data class NearestMosqueResult(
    val name: String,
    val nameAr: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Int,
    val address: String = "",
    val source: String = "OpenStreetMap / Overpass",
) {
    fun displayName(lang: AppLanguage): String {
        val candidate = when (lang) {
            AppLanguage.AR -> nameAr.ifBlank { name }
            else -> name.ifBlank { nameAr }
        }.trim()
        if (candidate.isNotBlank()) return candidate
        return pickLang(lang, "مسجد قريب", "Mosquée proche", "Nearby mosque", "Mezquita cercana")
    }
}

sealed class NearestMosqueSyncState {
    data object Idle : NearestMosqueSyncState()
    data object Locating : NearestMosqueSyncState()
    data object Searching : NearestMosqueSyncState()
    data class Synced(
        val mosque: NearestMosqueResult,
        val nearby: List<NearestMosqueResult> = emptyList(),
    ) : NearestMosqueSyncState()
    data object PermissionNeeded : NearestMosqueSyncState()
    data object NoSignal : NearestMosqueSyncState()
    data object NotFound : NearestMosqueSyncState()
    data class Error(val message: String) : NearestMosqueSyncState()
}

/**
 * Real HTTPS client querying OpenStreetMap's public Overpass API for the nearest
 * mosque (`amenity=place_of_worship` + `religion=muslim`) around the device's
 * real foreground GPS/network coordinates. Zero mock or fallback fake mosques.
 */
object NearestMosqueClient {

    private val OVERPASS_ENDPOINTS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
    )

    private val http: OkHttpClient by lazy {
        AppHttpClients.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    /** Computes great-circle distance in meters using the Haversine formula. */
    fun haversineMeters(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double,
    ): Double {
        val earthRadiusMeters = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2.0) * sin(dLng / 2.0)
        return 2.0 * earthRadiusMeters * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
    }

    /** Builds a strict Overpass QL query for Muslim places of worship around (lat, lng). */
    fun buildOverpassQuery(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int,
        limit: Int = 35,
    ): String {
        val safeRadius = radiusMeters.coerceIn(500, 30_000)
        val latStr = "%.5f".format(Locale.US, latitude)
        val lngStr = "%.5f".format(Locale.US, longitude)
        return buildString {
            append("[out:json][timeout:10];(")
            append("node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:")
            append(safeRadius).append(',').append(latStr).append(',').append(lngStr).append(");")
            append("way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:")
            append(safeRadius).append(',').append(latStr).append(',').append(lngStr).append(");")
            append("relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:")
            append(safeRadius).append(',').append(latStr).append(',').append(lngStr).append(");")
            append(");out center tags ").append(limit.coerceIn(5, 100)).append(';')
        }
    }

    /**
     * Parses an Overpass JSON payload into deduplicated mosques sorted by distance ascending.
     * Safely skips malformed or incomplete elements.
     */
    fun parseOverpassJson(
        rawJson: String,
        originLat: Double,
        originLng: Double,
    ): List<NearestMosqueResult> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(rawJson)
            val elements = root.optJSONArray("elements") ?: return@runCatching emptyList()
            val parsed = mutableListOf<NearestMosqueResult>()
            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val center = el.optJSONObject("center")
                val lat = when {
                    el.has("lat") -> el.optDouble("lat", Double.NaN)
                    center != null -> center.optDouble("lat", Double.NaN)
                    else -> Double.NaN
                }
                val lng = when {
                    el.has("lon") -> el.optDouble("lon", Double.NaN)
                    center != null -> center.optDouble("lon", Double.NaN)
                    else -> Double.NaN
                }
                if (!lat.isFinite() || !lng.isFinite() || lat !in -90.0..90.0 || lng !in -180.0..180.0) {
                    continue
                }
                val tags = el.optJSONObject("tags")
                val nameAr = tags?.optString("name:ar", "")?.trim().orEmpty()
                val nameLatin = listOfNotNull(
                    tags?.optString("name:fr", "")?.trim()?.takeIf { it.isNotBlank() },
                    tags?.optString("name:en", "")?.trim()?.takeIf { it.isNotBlank() },
                    tags?.optString("name", "")?.trim()?.takeIf { it.isNotBlank() },
                    tags?.optString("official_name", "")?.trim()?.takeIf { it.isNotBlank() },
                ).firstOrNull().orEmpty()

                val resolvedNameAr = nameAr.ifBlank {
                    nameLatin.takeIf { chHasArabic(it) }.orEmpty()
                }
                val resolvedName = nameLatin.ifBlank { resolvedNameAr }

                val street = listOfNotNull(
                    tags?.optString("addr:housenumber", "")?.trim()?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:street", "")?.trim()?.takeIf { it.isNotBlank() },
                ).joinToString(" ")
                val city = listOfNotNull(
                    tags?.optString("addr:suburb", "")?.trim()?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:city", "")?.trim()?.takeIf { it.isNotBlank() },
                ).firstOrNull().orEmpty()
                val address = listOf(street, city).filter { it.isNotBlank() }.joinToString(", ")

                val dist = haversineMeters(originLat, originLng, lat, lng).toInt().coerceAtLeast(0)
                parsed += NearestMosqueResult(
                    name = resolvedName,
                    nameAr = resolvedNameAr,
                    latitude = lat,
                    longitude = lng,
                    distanceMeters = dist,
                    address = address,
                )
            }

            // Sort nearest first, prioritize named entries when distances are nearly identical (<10m)
            val sorted = parsed.sortedWith(
                compareBy<NearestMosqueResult> { it.distanceMeters }
                    .thenByDescending { it.name.isNotBlank() || it.nameAr.isNotBlank() }
            )

            // Deduplicate node + building outline pairs representing the same mosque,
            // merging richer tags (Arabic name, Latin name, street address) when present.
            val deduped = mutableListOf<NearestMosqueResult>()
            for (item in sorted) {
                val dupIdx = deduped.indexOfFirst { existing ->
                    val sameCoord = haversineMeters(
                        existing.latitude,
                        existing.longitude,
                        item.latitude,
                        item.longitude,
                    ) < 40.0
                    val sameName = item.name.isNotBlank() &&
                        existing.name.equals(item.name, ignoreCase = true)
                    sameCoord && (sameName || item.name.isBlank() || existing.name.isBlank())
                }
                if (dupIdx < 0) {
                    deduped += item
                } else {
                    val existing = deduped[dupIdx]
                    deduped[dupIdx] = existing.copy(
                        name = existing.name.ifBlank { item.name },
                        nameAr = existing.nameAr.ifBlank { item.nameAr },
                        address = existing.address.ifBlank { item.address },
                    )
                }
            }
            deduped.take(15)
        }.getOrDefault(emptyList())
    }

    /**
     * Queries OpenStreetMap Overpass mirrors over HTTPS for nearby mosques.
     * Widens radius once if no mosque is found within [initialRadiusMeters].
     */
    suspend fun findNearestMosques(
        latitude: Double,
        longitude: Double,
        initialRadiusMeters: Int = 5_000,
        maxRadiusMeters: Int = 15_000,
    ): Result<List<NearestMosqueResult>> = withContext(Dispatchers.IO) {
        if (!latitude.isFinite() || !longitude.isFinite() || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
            return@withContext Result.failure(IllegalArgumentException("Invalid coordinates"))
        }
        val radii = if (maxRadiusMeters > initialRadiusMeters) {
            listOf(initialRadiusMeters, maxRadiusMeters)
        } else {
            listOf(initialRadiusMeters)
        }
        var lastError: Throwable? = null
        var gotSuccessfulEmpty = false

        for (radius in radii) {
            val query = buildOverpassQuery(latitude, longitude, radius)
            var radiusSucceeded = false
            for (endpoint in OVERPASS_ENDPOINTS) {
                try {
                    val body = FormBody.Builder()
                        .add("data", query)
                        .build()
                    val req = Request.Builder()
                        .url(endpoint)
                        .post(body)
                        .header("Accept", "application/json")
                        .header("User-Agent", "BismillahIslamApp/1.0 (https://openstreetmap.org)")
                        .build()
                    http.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            lastError = IllegalStateException("HTTP ${resp.code}")
                            return@use
                        }
                        val payload = resp.body?.string().orEmpty()
                        val list = parseOverpassJson(payload, latitude, longitude)
                        radiusSucceeded = true
                        if (list.isNotEmpty()) {
                            return@withContext Result.success(list)
                        }
                        gotSuccessfulEmpty = true
                    }
                    if (radiusSucceeded) break
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    lastError = t
                }
            }
        }

        if (gotSuccessfulEmpty) {
            Result.success(emptyList())
        } else {
            Result.failure(lastError ?: IllegalStateException("Overpass API unavailable"))
        }
    }

    fun formatDistance(
        meters: Int,
        lang: AppLanguage,
        useArabicDigits: Boolean = false,
    ): String {
        if (meters < 0) return ""
        val raw = if (meters < 1_000) {
            val rounded = ((meters + 5) / 10) * 10
            val shown = rounded.coerceAtLeast(10)
            if (lang == AppLanguage.AR) "$shown م" else "$shown m"
        } else {
            val km = meters / 1_000.0
            val num = "%.1f".format(Locale.US, km)
            if (lang == AppLanguage.AR) "$num كم" else "$num km"
        }
        return convertDigits(raw, useArabicDigits)
    }

    fun hasLocationPermission(context: Context): Boolean {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return hasFine || hasCoarse
    }

    @SuppressLint("MissingPermission")
    fun fetchBestLastKnownLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val providers = buildList {
            if (hasFine) add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        val candidates = providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }
        if (candidates.isEmpty()) return null
        val now = System.currentTimeMillis()
        // Prefer recent accurate fixes (within 2 hours) over stale ones
        val fresh = candidates.filter { (now - it.time) in 0L..(2L * 3_600_000L) }
        val pool = fresh.ifEmpty { candidates }
        return pool.minByOrNull { it.accuracy }
    }

    private fun chHasArabic(text: String): Boolean =
        text.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
}
