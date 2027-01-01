package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ActiveLocation
import com.example.data.preferences.UserSettings
import com.example.data.remote.NearestMosqueClient
import com.example.data.remote.NearestMosqueResult
import com.example.data.remote.NearestMosqueSyncState
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Compact mosque location pill for Hero Prayer cards across Home & Prayer screens.
 * Always reserves >= 48.dp touch height when clickable.
 */
@Composable
fun NearestMosqueBadgePill(
    activeLoc: ActiveLocation,
    syncState: NearestMosqueSyncState,
    lang: AppLanguage,
    useArabicDigits: Boolean,
    goldAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "nearest_mosque_badge",
) {
    val isBusy = syncState is NearestMosqueSyncState.Locating || syncState is NearestMosqueSyncState.Searching
    val label = when {
        isBusy -> pickLang(lang, "جارٍ البحث عن أقرب مسجد…", "Recherche mosquée…", "Finding mosque…", "Buscando mezquita…")
        activeLoc.isNearestMosqueSynced -> activeLoc.locationWithMosqueLabel(lang, useArabicDigits)
        syncState is NearestMosqueSyncState.PermissionNeeded -> pickLang(lang, "ضبط على أقرب مسجد", "Régler sur mosquée", "Sync nearest mosque", "Ajustar a mezquita")
        else -> activeLoc.cityLabel(lang)
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.Black.copy(alpha = 0.34f),
        border = BorderStroke(
            0.9.dp,
            if (activeLoc.isNearestMosqueSynced) goldAccent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = goldAccent,
                )
            } else {
                Icon(
                    imageVector = if (activeLoc.isNearestMosqueSynced) Icons.Filled.Mosque else Icons.Filled.MyLocation,
                    contentDescription = pickLang(
                        lang,
                        "مزامنة أقرب مسجد",
                        "Synchroniser la mosquée la plus proche",
                        "Sync nearest mosque",
                        "Sincronizar mezquita más cercana"
                    ),
                    tint = goldAccent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Full adaptive card for automatic nearest-mosque prayer synchronization.
 * Used inside PrayerAndQiblaScreen and SettingsScreen.
 */
@Composable
fun NearestMosqueSyncCard(
    settings: UserSettings,
    activeLoc: ActiveLocation,
    syncState: NearestMosqueSyncState,
    nearbyMosques: List<NearestMosqueResult>,
    onToggleAutoSync: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSelectMosque: (NearestMosqueResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val isBusy = syncState is NearestMosqueSyncState.Locating || syncState is NearestMosqueSyncState.Searching
    val goldAccent = MaterialTheme.colorScheme.primary

    val updatedLabel = if (activeLoc.isNearestMosqueSynced && activeLoc.nearestMosqueUpdatedAtMs > 0L) {
        val fmt = SimpleDateFormat("HH:mm", Locale.forLanguageTag(lang.code))
        convertDigits(fmt.format(Date(activeLoc.nearestMosqueUpdatedAtMs)), arabicDigits)
    } else ""

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearest_mosque_sync_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            if (activeLoc.isNearestMosqueSynced) 1.2.dp else 0.8.dp,
            if (activeLoc.isNearestMosqueSynced) goldAccent.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = goldAccent.copy(alpha = 0.14f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mosque,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.padding(9.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(
                                lang,
                                "مواقيت أقرب مسجد تلقائيًا",
                                "Mosquée la plus proche (auto)",
                                "Auto-sync nearest mosque",
                                "Mezquita más cercana (auto)"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (settings.autoSyncNearestMosque) {
                                pickLang(
                                    lang,
                                    "مطبّقة على التطبيق والمنبهات والإشعارات والودجات",
                                    "Appliqué partout : app, alarmes, notif. & widgets",
                                    "Applied everywhere: app, alarms, notif. & widgets",
                                    "Aplicado en todo: app, alarmas, notif. y widgets"
                                )
                            } else {
                                pickLang(
                                    lang,
                                    "معطّل — يتم استخدام المدينة المحددة يدويًا",
                                    "Désactivé — ville manuelle utilisée",
                                    "Disabled — using manual city",
                                    "Desactivado — usando ciudad manual"
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = settings.autoSyncNearestMosque,
                    onCheckedChange = onToggleAutoSync,
                    modifier = Modifier.testTag("nearest_mosque_auto_switch"),
                )
            }

            if (activeLoc.isNearestMosqueSynced) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = goldAccent.copy(alpha = 0.10f),
                    border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = goldAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = activeLoc.mosqueLabel(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            val dist = NearestMosqueClient.formatDistance(
                                activeLoc.nearestMosqueDistanceMeters, lang, arabicDigits
                            )
                            if (dist.isNotBlank()) {
                                Text(
                                    text = dist,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = goldAccent,
                                )
                            }
                        }
                        if (activeLoc.nearestMosqueAddress.isNotBlank()) {
                            Text(
                                text = activeLoc.nearestMosqueAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (updatedLabel.isNotBlank()) {
                            Text(
                                text = pickLang(
                                    lang,
                                    "${activeLoc.cityLabel(lang)} · آخر مزامنة $updatedLabel",
                                    "${activeLoc.cityLabel(lang)} · Synchronisé à $updatedLabel",
                                    "${activeLoc.cityLabel(lang)} · Synced at $updatedLabel",
                                    "${activeLoc.cityLabel(lang)} · Sincronizado $updatedLabel",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Live status banner for non-synced states
            val statusMessage = when (syncState) {
                is NearestMosqueSyncState.Locating -> pickLang(
                    lang, "جارٍ تحديد موقعك الحالي…", "Localisation GPS en cours…", "Locating device…", "Localizando…"
                )
                is NearestMosqueSyncState.Searching -> pickLang(
                    lang, "جارٍ البحث عن أقرب مسجد في خرائط الشوارع المفتوحة…", "Recherche de la mosquée la plus proche (OpenStreetMap)…", "Searching OpenStreetMap for nearest mosque…", "Buscando la mezquita más cercana…"
                )
                is NearestMosqueSyncState.PermissionNeeded -> pickLang(
                    lang, "اسمح بالوصول إلى الموقع لمزامنة أقرب مسجد تلقائيًا.", "Autorisez la localisation pour synchroniser la mosquée la plus proche.", "Allow location permission to auto-sync to the nearest mosque.", "Permite la ubicación para sincronizar la mezquita más cercana."
                )
                is NearestMosqueSyncState.NoSignal -> pickLang(
                    lang, "إشارة الموقع غير متاحة حاليًا — يتم اعتماد موقعك الحالي.", "Signal GPS indisponible — votre ville actuelle reste active.", "GPS signal unavailable — keeping your active city.", "Señal GPS no disponible — ciudad actual activa."
                )
                is NearestMosqueSyncState.NotFound -> pickLang(
                    lang, "لم يُعثر على مسجد قريب ضمن ١٥ كم في خرائط الشوارع المفتوحة.", "Aucune mosquée trouvée dans un rayon de 15 km sur OpenStreetMap.", "No mosque found within 15 km on OpenStreetMap.", "Sin mezquitas en 15 km en OpenStreetMap."
                )
                is NearestMosqueSyncState.Error -> pickLang(
                    lang, "تعذر الاتصال الآن — يتم استخدام الحساب المحلي لموقعك الحالي.", "Hors ligne — votre ville actuelle reste utilisée.", "Offline — using current location coordinates.", "Sin conexión — usando ubicación actual."
                )
                else -> null
            }

            if (statusMessage != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = goldAccent)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.LocationOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onSyncNow,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nearest_mosque_sync_btn"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        pickLang(
                            lang,
                            "تحديد أقرب مسجد الآن",
                            "Synchroniser maintenant",
                            "Sync nearest mosque",
                            "Sincronizar ahora"
                        ),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (nearbyMosques.size > 1) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Text(
                    text = pickLang(
                        lang,
                        "مساجد قريبة أخرى (خرائط الشوارع المفتوحة)",
                        "Autres mosquées proches (OpenStreetMap)",
                        "Other nearby mosques (OpenStreetMap)",
                        "Otras mezquitas cercanas (OpenStreetMap)"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                nearbyMosques.take(5).forEach { mosque ->
                    val isSelected = activeLoc.isNearestMosqueSynced &&
                        kotlin.math.abs(activeLoc.latitude - mosque.latitude) < 0.0001 &&
                        kotlin.math.abs(activeLoc.longitude - mosque.longitude) < 0.0001
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) goldAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (isSelected) 1.dp else 0.7.dp,
                            if (isSelected) goldAccent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelectMosque(mosque) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.Mosque,
                                    contentDescription = null,
                                    tint = if (isSelected) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = mosque.displayName(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = NearestMosqueClient.formatDistance(mosque.distanceMeters, lang, arabicDigits),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Text(
                text = pickLang(
                    lang,
                    "البيانات من خرائط الشوارع المفتوحة — قد تختلف أوقات الإقامة داخل المسجد المحلي عن الحساب الفلكي.",
                    "Source : OpenStreetMap / Overpass — les horaires d'iqamah propres au tableau de la mosquée peuvent légèrement varier.",
                    "Source: OpenStreetMap / Overpass — local in-mosque iqamah schedules may differ slightly.",
                    "Fuente: OpenStreetMap / Overpass — los horarios de iqamah locales pueden variar."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            )
        }
    }
}
