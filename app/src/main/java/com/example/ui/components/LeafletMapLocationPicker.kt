package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.catalog.WorldCityPreset
import com.example.data.catalog.WorldCountryPreset
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class SelectedWorldLocation(
    val countryCode: String,
    val regionName: String,
    val cityNameLatin: String,
    val cityNameAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val suggestedMethodId: String,
    val suggestedAsrJuristic: String,
    val suggestedLangCode: String,
    val suggestedUse24Hour: Boolean,
)

private class MapCoordBridge(
    private val onPick: (Double, Double) -> Unit,
) {
    @JavascriptInterface
    fun onLocationPicked(lat: Double, lng: Double) {
        if (lat.isFinite() && lng.isFinite() && lat in -90.0..90.0 && lng in -180.0..180.0) {
            onPick(lat, lng)
        }
    }
}

/**
 * Reusable Phase 1 geographic selector supporting:
 * 1) Searchable offline lists (Country -> Region -> City) covering ALL ISO countries.
 * 2) Hardened HTTPS WebView Leaflet / OpenStreetMap interactive pin selector.
 * 3) Optional GPS button with runtime permission handling and graceful manual fallback.
 * Displays an auto-adaptation summary (timezone/DST, official method, Asr madhhab, Hijri, 12h/24h).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeafletMapLocationPicker(
    settings: UserSettings,
    lang: AppLanguage,
    onApplyLocation: (SelectedWorldLocation, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
) {
    val context = LocalContext.current
    val activeLoc = remember(
        settings.useCustomLocation,
        settings.selectedCityId,
        settings.customCountryCode,
        settings.customCityName,
        settings.customLat,
        settings.customLng,
        settings.customTimeZoneId,
        settings.autoSyncNearestMosque,
        settings.nearestMosqueActive,
        settings.nearestMosqueLat,
        settings.nearestMosqueLng,
        settings.nearestMosqueName,
        settings.nearestMosqueDistanceMeters,
    ) { WorldRegionsCatalog.resolveActiveLocation(settings) }

    var inputMode by remember { mutableStateOf("list") } // "list" | "map"
    var searchQuery by remember { mutableStateOf("") }
    var selectedCountry by remember(activeLoc.countryCode) {
        mutableStateOf(
            WorldRegionsCatalog.findCountry(activeLoc.countryCode)
                ?: WorldRegionsCatalog.allCountries.first()
        )
    }
    var selectedRegionKey by remember(selectedCountry.isoCode) { mutableStateOf("") }
    var draftLat by remember(activeLoc.latitude) { mutableDoubleStateOf(activeLoc.latitude) }
    var draftLng by remember(activeLoc.longitude) { mutableDoubleStateOf(activeLoc.longitude) }
    var mapError by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var autoApplyPrefs by remember { mutableStateOf(true) }

    val filteredCountries = remember(searchQuery) {
        WorldRegionsCatalog.searchCountries(searchQuery)
    }
    val regions = remember(selectedCountry) { selectedCountry.distinctRegions() }
    val visibleCities = remember(selectedCountry, selectedRegionKey) {
        if (selectedRegionKey.isBlank()) selectedCountry.cities
        else selectedCountry.cities.filter { it.regionNameLatin == selectedRegionKey }
    }

    fun applyFromCoords(lat: Double, lng: Double, sourceLabel: String) {
        draftLat = lat
        draftLng = lng
        val (country, nearestCity) = WorldRegionsCatalog.nearestLocation(lat, lng)
        selectedCountry = country
        selectedRegionKey = nearestCity.regionNameLatin
        val selected = SelectedWorldLocation(
            countryCode = country.isoCode,
            regionName = nearestCity.regionNameLatin,
            cityNameLatin = nearestCity.nameLatin,
            cityNameAr = nearestCity.nameAr,
            latitude = lat,
            longitude = lng,
            timeZoneId = nearestCity.timeZoneId.ifBlank { country.timeZoneId },
            suggestedMethodId = country.defaultMethodId,
            suggestedAsrJuristic = country.defaultAsrJuristic,
            suggestedLangCode = country.defaultLangCode,
            suggestedUse24Hour = country.defaultUse24Hour,
        )
        onApplyLocation(selected, autoApplyPrefs)
        gpsStatus = "$sourceLabel: ${if (lang == AppLanguage.AR) nearestCity.nameAr else nearestCity.nameLatin}"
    }

    fun applyCity(country: WorldCountryPreset, city: WorldCityPreset) {
        selectedCountry = country
        selectedRegionKey = city.regionNameLatin
        draftLat = city.lat
        draftLng = city.lng
        onApplyLocation(
            SelectedWorldLocation(
                countryCode = country.isoCode,
                regionName = city.regionNameLatin,
                cityNameLatin = city.nameLatin,
                cityNameAr = city.nameAr,
                latitude = city.lat,
                longitude = city.lng,
                timeZoneId = city.timeZoneId.ifBlank { country.timeZoneId },
                suggestedMethodId = country.defaultMethodId,
                suggestedAsrJuristic = country.defaultAsrJuristic,
                suggestedLangCode = country.defaultLangCode,
                suggestedUse24Hour = country.defaultUse24Hour,
            ),
            autoApplyPrefs,
        )
        gpsStatus = null
    }

    fun fetchBestLastKnownLocation(ctx: Context): Location? {
        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val hasFine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) return null
        val providers = buildList {
            if (hasFine) add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.minByOrNull { it.accuracy }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (!granted) {
            gpsStatus = pickLang(
                lang,
                "تم رفض إذن الموقع — يمكنك الاختيار يدويًا من القائمة أو الخريطة.",
                "Permission GPS refusée — sélectionnez manuellement via la liste ou la carte.",
                "GPS permission denied — select manually from the list or map.",
                "Permiso GPS denegado — elige manualmente en la lista o el mapa."
            )
            return@rememberLauncherForActivityResult
        }
        val loc = fetchBestLastKnownLocation(context)
        if (loc != null) {
            applyFromCoords(
                loc.latitude,
                loc.longitude,
                pickLang(lang, "تم تحديد الموقع", "Position GPS", "GPS position", "Posición GPS"),
            )
        } else {
            gpsStatus = pickLang(
                lang,
                "إشارة الموقع غير متاحة حاليًا — اختر مدينتك يدويًا.",
                "Signal GPS indisponible pour le moment — choisissez votre ville manuellement.",
                "GPS signal currently unavailable — please choose your city manually.",
                "Señal GPS no disponible — elige tu ciudad manualmente."
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Method switcher: Offline searchable list | Leaflet/OSM Map | GPS button
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = inputMode == "list",
                onClick = { inputMode = "list" },
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.ListAlt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                label = { Text(pickLang(lang, "قائمة الدول والمدن", "Liste & recherche", "Searchable list", "Lista y búsqueda")) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("loc_mode_list"),
            )
            FilterChip(
                selected = inputMode == "map",
                onClick = {
                    mapError = false
                    inputMode = "map"
                },
                leadingIcon = { Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp)) },
                label = { Text(pickLang(lang, "خريطة تفاعلية", "Carte interactive", "Interactive map", "Mapa interactivo")) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("loc_mode_map"),
            )
            OutlinedButton(
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        val loc = fetchBestLastKnownLocation(context)
                        if (loc != null) {
                            applyFromCoords(
                                loc.latitude,
                                loc.longitude,
                                pickLang(lang, "تم تحديد الموقع", "Position GPS", "GPS position", "Posición GPS"),
                            )
                        } else {
                            gpsStatus = pickLang(
                                lang,
                                "لا توجد إشارة موقع محفوظة — اختر من القائمة أو الخريطة.",
                                "Aucune position GPS en cache — utilisez la liste ou la carte.",
                                "No cached GPS fix — please use the list or map.",
                                "Sin señal GPS guardada — usa la lista o el mapa."
                            )
                        }
                    } else {
                        gpsPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION,
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("loc_gps_btn"),
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(pickLang(lang, "موقعي", "GPS", "Use GPS", "GPS"))
            }
        }

        if (!gpsStatus.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = gpsStatus.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        // Toggle for automatic regional configuration
        FilterChip(
            selected = autoApplyPrefs,
            onClick = { autoApplyPrefs = !autoApplyPrefs },
            leadingIcon = {
                Icon(
                    if (autoApplyPrefs) Icons.Filled.CheckCircle else Icons.Outlined.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            },
            label = {
                Text(
                    pickLang(
                        lang,
                        "تكييف تلقائي للمنطقة الزمنية والطريقة والمذهب والتوقيت",
                        "Adapter auto : fuseau, méthode, Asr et format 12h/24h",
                        "Auto-adapt timezone, method, Asr & 12h/24h format",
                        "Auto-ajustar zona, método, Asr y formato 12h/24h"
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("loc_auto_adapt_toggle"),
        )

        if (inputMode == "list") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "مسح", "Effacer", "Clear", "Borrar"))
                        }
                    }
                },
                placeholder = {
                    Text(
                        pickLang(
                            lang,
                            "ابحث عن دولة أو مدينة (${WorldRegionsCatalog.allCountries.size})",
                            "Rechercher un pays ou une ville (${WorldRegionsCatalog.allCountries.size} pays)",
                            "Search country or city (${WorldRegionsCatalog.allCountries.size} countries)",
                            "Buscar país o ciudad (${WorldRegionsCatalog.allCountries.size} países)"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("loc_search_input"),
            )

            // Countries list (bounded scrollable container)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().height(if (compactMode) 170.dp else 210.dp),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(vertical = 4.dp),
                ) {
                    items(filteredCountries, key = { it.isoCode }) { country ->
                        val isSel = country.isoCode == selectedCountry.isoCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .background(
                                    if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow
                                )
                                .clickable {
                                    selectedCountry = country
                                    selectedRegionKey = ""
                                    val firstCity = country.cities.firstOrNull()
                                    if (firstCity != null) {
                                        applyCity(country, firstCity)
                                    } else {
                                        applyCity(
                                            country,
                                            WorldCityPreset(
                                                id = "iso_${country.isoCode.lowercase(Locale.ROOT)}",
                                                nameAr = country.nameAr,
                                                nameLatin = country.nameFr,
                                                regionNameAr = country.nameAr,
                                                regionNameLatin = country.nameFr,
                                                lat = country.defaultLat,
                                                lng = country.defaultLng,
                                                timeZoneId = country.timeZoneId,
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("loc_country_${country.isoCode}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    Icons.Outlined.Public,
                                    contentDescription = null,
                                    tint = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = country.name(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = country.continentLabel(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (isSel) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }
            }

            // Region chips (when country has multiple regions)
            if (regions.size > 1) {
                Text(
                    pickLang(lang, "الجهة / المنطقة", "Région", "Region", "Región"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = selectedRegionKey.isBlank(),
                        onClick = { selectedRegionKey = "" },
                        label = { Text(pickLang(lang, "الكل", "Toutes", "All", "Todas")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    regions.forEach { (rLat, rAr) ->
                        FilterChip(
                            selected = selectedRegionKey == rLat,
                            onClick = { selectedRegionKey = rLat },
                            label = { Text(if (lang == AppLanguage.AR) rAr else rLat, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }

            // City chips
            if (visibleCities.isNotEmpty()) {
                Text(
                    pickLang(lang, "المدينة", "Ville", "City", "Ciudad"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    visibleCities.forEach { city ->
                        val isCityActive = activeLoc.cityNameLatin.equals(city.nameLatin, ignoreCase = true) ||
                            activeLoc.cityNameAr == city.nameAr
                        FilterChip(
                            selected = isCityActive,
                            onClick = { applyCity(selectedCountry, city) },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(city.name(lang), maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("loc_city_${city.id}"),
                        )
                    }
                }
            }
        } else {
            // Hardened HTTPS Leaflet + OpenStreetMap WebView
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().height(if (compactMode) 240.dp else 280.dp).clip(RoundedCornerShape(10.dp)),
            ) {
                if (mapError) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Outlined.WifiOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            pickLang(
                                lang,
                                "تعذّر تحميل الخريطة حاليًا. يمكنك استخدام قائمة الدول والمدن دون إنترنت.",
                                "Impossible de charger la carte (hors ligne ou réseau restreint). Utilisez la liste hors ligne.",
                                "Unable to load the map (offline or restricted network). Please use the offline list.",
                                "No se pudo cargar el mapa. Usa la lista sin conexión."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { inputMode = "list" },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(pickLang(lang, "العودة إلى القائمة", "Revenir à la liste", "Back to list", "Volver a la lista"))
                        }
                    }
                } else {
                    LeafletMapWebView(
                        initialLat = draftLat,
                        initialLng = draftLng,
                        onPickCoords = { lat, lng ->
                            applyFromCoords(
                                lat,
                                lng,
                                pickLang(lang, "نقطة على الخريطة", "Point carte", "Map pin", "Punto mapa"),
                            )
                        },
                        onLoadError = { mapError = true },
                    )
                }
            }
            Text(
                text = pickLang(
                    lang,
                    "اضغط على الخريطة أو اسحب العلامة لتحديد موقعك بدقة.",
                    "Touchez la carte ou déplacez le marqueur pour choisir vos coordonnées exactes.",
                    "Tap anywhere on the map or drag the pin to set your exact coordinates.",
                    "Toca el mapa o mueve el marcador para fijar tus coordenadas."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Auto-Adaptation Summary Card
        val method = PrayerMethod.fromId(settings.calculationMethodId)
        val asr = AsrJuristic.fromId(settings.asrJuristic)
        val dstActive = remember(activeLoc.timeZoneId) { PrayerTimeCalculator.isDstActive(activeLoc.timeZoneId) }
        val utcOffset = remember(activeLoc.timeZoneId) { PrayerTimeCalculator.timeZoneOffsetLabel(activeLoc.timeZoneId) }
        val hijriCal = remember(activeLoc.timeZoneId, settings.hijriOffsetDays) {
            Calendar.getInstance(TimeZone.getTimeZone(activeLoc.timeZoneId)).apply {
                add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
            }
        }
        val hijriStr = remember(hijriCal, lang, settings.useArabicIndicNumerals) {
            PrayerTimeCalculator.gregorianToHijri(hijriCal).format(lang.code, settings.useArabicIndicNumerals)
        }
        val dstLabel = if (dstActive) {
            pickLang(lang, "التوقيت الصيفي مفعّل", "Heure d'été active", "DST active", "Horario de verano")
        } else {
            pickLang(lang, "التوقيت القياسي", "Heure standard", "Standard time", "Hora estándar")
        }
        val clockFormatLabel = if (settings.use24HourFormat) {
            pickLang(lang, "نظام ٢٤ ساعة", "Format 24h", "24-hour format", "Formato 24h")
        } else {
            pickLang(lang, "نظام ١٢ ساعة", "Format 12h", "12-hour format", "Formato 12h")
        }
        val tzLine = if (lang == AppLanguage.AR) {
            "$dstLabel"
        } else {
            "${activeLoc.timeZoneId} ($utcOffset) · $dstLabel"
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = activeLoc.fullLabel(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = tzLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${method.label(lang.code)} · ${asr.label(lang.code)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$hijriStr · $clockFormatLabel",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LeafletMapWebView(
    initialLat: Double,
    initialLng: Double,
    onPickCoords: (Double, Double) -> Unit,
    onLoadError: () -> Unit,
) {
    val context = LocalContext.current
    val safeLat = initialLat.coerceIn(-85.0, 85.0)
    val safeLng = initialLng.coerceIn(-180.0, 180.0)
    val html = remember(safeLat, safeLng) {
        val latFmt = String.format(Locale.US, "%.5f", safeLat)
        val lngFmt = String.format(Locale.US, "%.5f", safeLng)
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>
            html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; background: #e8eef0; }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <script>
            try {
              var map = L.map('map').setView([$latFmt, $lngFmt], 6);
              L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                maxZoom: 18,
                attribution: '&copy; OpenStreetMap'
              }).addTo(map);
              var marker = L.marker([$latFmt, $lngFmt], { draggable: true }).addTo(map);
              function report(lat, lng) {
                if (window.BismillahMapBridge && window.BismillahMapBridge.onLocationPicked) {
                  window.BismillahMapBridge.onLocationPicked(lat, lng);
                }
              }
              marker.on('dragend', function(e) {
                var p = marker.getLatLng();
                report(p.lat, p.lng);
              });
              map.on('click', function(e) {
                marker.setLatLng(e.latlng);
                report(e.latlng.lat, e.latlng.lng);
              });
            } catch (err) {
              console.error(err);
            }
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                removeJavascriptInterface("BismillahMapBridge")
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize().testTag("leaflet_webview"),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                @Suppress("DEPRECATION")
                settings.allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                settings.allowUniversalAccessFromFileURLs = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                addJavascriptInterface(
                    MapCoordBridge { lat, lng ->
                        post { onPickCoords(lat, lng) }
                    },
                    "BismillahMapBridge"
                )
                webViewClient = object : WebViewClient() {
                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?,
                    ) {
                        if (request?.isForMainFrame == true) {
                            post { onLoadError() }
                        }
                    }
                }
                loadDataWithBaseURL("https://unpkg.com/", html, "text/html", "UTF-8", null)
                webViewRef = this
            }
        },
        update = { wv ->
            val latFmt = String.format(Locale.US, "%.5f", safeLat)
            val lngFmt = String.format(Locale.US, "%.5f", safeLng)
            wv.evaluateJavascript(
                "if (typeof marker !== 'undefined' && typeof map !== 'undefined') { marker.setLatLng([$latFmt, $lngFmt]); map.panTo([$latFmt, $lngFmt]); }",
                null
            )
        }
    )
}
