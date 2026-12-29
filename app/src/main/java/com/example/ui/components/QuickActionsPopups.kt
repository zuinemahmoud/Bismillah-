package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brightness4
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.ai.AiChatMessage
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.catalog.QuranCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.ui.AiUiState
import com.example.ui.screens.prayerDisplayName
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Classy, high-contrast Quick Actions pop-up dialogs accessible from the Floating Quick Menu
 * and Home header without losing reading position.
 */
@Composable
fun QuickThemePopupDialog(
    settings: UserSettings,
    onSelectPalette: (ThemePalette) -> Unit,
    onSelectMode: (ThemeMode) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit = {},
    onToggleNightComfort: (Boolean) -> Unit = {},
    onResetTheme: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val goldAccent = Color(0xFFD4AF37)
    var toneFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Light, 2=Dark
    var searchQuery by remember { mutableStateOf("") }

    val filteredPalettes = remember(toneFilter, searchQuery, lang) {
        val q = searchQuery.trim().lowercase()
        ThemePalette.entries.filter { p ->
            val isDark = p.suggestedMode == ThemeMode.DARK || p.suggestedMode == ThemeMode.OLED
            val toneMatch = when (toneFilter) {
                1 -> !isDark
                2 -> isDark
                else -> true
            }
            val queryMatch = q.isEmpty() ||
                p.label(lang.code).lowercase().contains(q) ||
                p.description(lang.code).lowercase().contains(q) ||
                p.labelAr.contains(q)
            toneMatch && queryMatch
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.65f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 620.dp)
                .testTag("quick_theme_popup_dialog"),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = goldAccent, modifier = Modifier.size(22.dp))
                        Text(
                            text = pickLang(
                                lang,
                                "تغيير الثيم السريع (${convertDigits(ThemePalette.entries.size.toString(), settings.useArabicIndicNumerals)})",
                                "Thèmes rapides (${ThemePalette.entries.size})",
                                "Quick Themes (${ThemePalette.entries.size})",
                                "Temas rápidos (${ThemePalette.entries.size})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("quick_theme_close_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                    }
                }

                // Mode selector (System / Light / Dark / OLED)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ThemeMode.entries, key = { it.key }) { mode ->
                        val label = when (mode) {
                            ThemeMode.SYSTEM -> pickLang(lang, "تلقائي", "Auto", "System", "Auto")
                            ThemeMode.LIGHT -> pickLang(lang, "فاتح", "Clair", "Light", "Claro")
                            ThemeMode.DARK -> pickLang(lang, "داكن", "Sombre", "Dark", "Oscuro")
                            ThemeMode.OLED -> pickLang(lang, "أسود خالص", "Noir pur", "OLED", "Negro puro")
                        }
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSelectMode(mode) },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                }

                // Quick Visual Contrast & Warmth switches
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = settings.highContrast,
                            onClick = { onToggleHighContrast(!settings.highContrast) },
                            shape = RoundedCornerShape(6.dp),
                            leadingIcon = { Icon(Icons.Outlined.Contrast, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(pickLang(lang, "تباين عالٍ", "Contraste élevé", "High Contrast", "Alto contraste"), maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.nightComfortWarmth,
                            onClick = { onToggleNightComfort(!settings.nightComfortWarmth) },
                            shape = RoundedCornerShape(6.dp),
                            leadingIcon = { Icon(Icons.Outlined.NightsStay, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(pickLang(lang, "راحة ليلية دافئة", "Confort chaud", "Warm Night", "Noche cálida"), maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onResetTheme,
                            shape = RoundedCornerShape(6.dp),
                            leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(pickLang(lang, "افتراضي", "Défaut", "Default", "Por defecto"), maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                }

                // Search bar & Light/Dark palette filter
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            pickLang(lang, "ابحث عن مظهر...", "Rechercher un thème...", "Search theme...", "Buscar tema..."),
                            maxLines = 1,
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "مسح", "Effacer", "Clear", "Limpiar"), modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quick_theme_search_input"),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val filters = listOf(
                        0 to pickLang(lang, "الكل (${convertDigits(ThemePalette.entries.size.toString(), settings.useArabicIndicNumerals)})", "Tous (${ThemePalette.entries.size})", "All (${ThemePalette.entries.size})", "Todos (${ThemePalette.entries.size})"),
                        1 to pickLang(lang, "فاتحة", "Clairs", "Light", "Claros"),
                        2 to pickLang(lang, "داكنة", "Sombres", "Dark", "Oscuros"),
                    )
                    items(filters, key = { it.first }) { (key, label) ->
                        FilterChip(
                            selected = toneFilter == key,
                            onClick = { toneFilter = key },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("quick_theme_filter_$key"),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (filteredPalettes.isEmpty()) {
                    Text(
                        text = pickLang(lang, "لا توجد نتائج مطابقة.", "Aucun thème trouvé.", "No matching theme.", "No se encontraron temas."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false),
                    ) {
                        items(filteredPalettes, key = { it.key }) { palette ->
                            val isSelected = settings.themePalette == palette
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.4.dp else 0.7.dp,
                                    color = if (isSelected) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectPalette(palette) }
                                    .testTag("quick_theme_item_${palette.key}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(palette.swatchHex))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(palette.accentHex))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(palette.paperHex))
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = palette.label(lang.code),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = palette.description(lang.code),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = goldAccent, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickPrayerPopupDialog(
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    syncState: com.example.data.remote.NearestMosqueSyncState = com.example.data.remote.NearestMosqueSyncState.Idle,
    onSyncNearestMosque: () -> Unit = {},
    onTogglePrayerChecked: (String) -> Unit,
    onOpenQibla: () -> Unit,
    onOpenFullPrayers: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val s = LocalStrings.current
    val goldAccent = Color(0xFFD4AF37)
    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters,
    ) { com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val (nextPrayerName, nextPrayerMs) = prayerTimes.nextPrayer(nowMs)
    val remMin = ((nextPrayerMs - nowMs).coerceAtLeast(0L) / 60_000L)
    val countdown = convertDigits(
        if (lang == AppLanguage.AR) "${remMin / 60} س %02d د".format(remMin % 60)
        else "${remMin / 60}h %02dm".format(remMin % 60),
        settings.useArabicIndicNumerals
    )

    val rows = listOf(
        PrayerName.FAJR to prayerTimes.fajrMillis,
        PrayerName.SUNRISE to prayerTimes.sunriseMillis,
        PrayerName.DHUHR to prayerTimes.dhuhrMillis,
        PrayerName.ASR to prayerTimes.asrMillis,
        PrayerName.MAGHRIB to prayerTimes.maghribMillis,
        PrayerName.ISHA to prayerTimes.ishaMillis,
    )

    val checkedKeys = settings.dailyPrayersChecked
    val completedCount = rows.count { (p, _) -> p != PrayerName.SUNRISE && p.name in checkedKeys }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.7f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("quick_prayer_popup_dialog"),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prayerDisplayName(nextPrayerName, s),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = countdown,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = goldAccent,
                        )
                        Text(
                            text = convertDigits(
                                pickLang(
                                    lang,
                                    "صلوات اليوم: $completedCount / 5",
                                    "Prières du jour : $completedCount / 5",
                                    "Today's prayers: $completedCount / 5",
                                    "Oraciones de hoy: $completedCount / 5"
                                ),
                                settings.useArabicIndicNumerals
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        com.example.ui.components.NearestMosqueBadgePill(
                            activeLoc = activeLoc,
                            syncState = syncState,
                            lang = lang,
                            useArabicDigits = settings.useArabicIndicNumerals,
                            goldAccent = goldAccent,
                            onClick = onSyncNearestMosque,
                            testTag = "quick_prayer_mosque_badge",
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                    }
                }
                LinearProgressIndicator(
                    progress = { (completedCount / 5f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = goldAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                rows.forEach { (pName, ms) ->
                    val key = pName.name
                    val isNext = pName == nextPrayerName
                    val isCheckable = pName != PrayerName.SUNRISE
                    val isChecked = key in checkedKeys
                    val timeText = convertDigits(
                        java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date(ms)),
                        settings.useArabicIndicNumerals
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isNext) goldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (isNext) 1.2.dp else 0.7.dp,
                            if (isNext) goldAccent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(enabled = isCheckable) { onTogglePrayerChecked(key) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isCheckable) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = prayerDisplayName(pName, s),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isNext) goldAccent else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenQibla()
                        },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.qibla, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenFullPrayers()
                        },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(pickLang(lang, "التفاصيل", "Détails", "Details", "Detalles"), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickDuaPopupDialog(
    settings: UserSettings,
    onTasbihPlusOne: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val goldAccent = Color(0xFFD4AF37)
    var category by remember { mutableStateOf("all") }
    val allDuas = remember {
        IslamicCatalogExtras.allAdhkar.filter {
            it.category == "dua" || it.category == "morning" || it.category == "evening"
        }
    }
    val duas = remember(category) {
        if (category == "all") allDuas else allDuas.filter { it.category == category }
    }.ifEmpty { allDuas }
    var idx by remember { mutableIntStateOf(0) }
    val item = duas.getOrNull(idx % duas.size.coerceAtLeast(1)) ?: return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.7f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("quick_dua_popup_dialog"),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, tint = goldAccent, modifier = Modifier.size(22.dp))
                        Text(
                            text = pickLang(lang, "دعاء وذكر سريع", "Invocation rapide", "Quick Dua & Dhikr", "Súplica rápida"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val cats = listOf(
                        "all" to pickLang(lang, "الكل", "Tout", "All", "Todo"),
                        "morning" to pickLang(lang, "الصباح", "Matin", "Morning", "Mañana"),
                        "evening" to pickLang(lang, "المساء", "Soir", "Evening", "Tarde"),
                        "dua" to pickLang(lang, "أدعية", "Douas", "Duas", "Súplicas"),
                    )
                    items(cats, key = { it.first }) { (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = {
                                category = key
                                idx = 0
                            },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = item.arabic,
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = com.example.ui.theme.AmiriQuranFamily,
                            textAlign = TextAlign.Center,
                            lineHeight = 38.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (lang != AppLanguage.AR) {
                            Text(
                                text = if (lang == AppLanguage.FR) item.fr else item.en,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.sourceLabel(lang, settings.useArabicIndicNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                color = goldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = convertDigits("×${item.repeatCount}", settings.useArabicIndicNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            copyPlainText(context, item.arabic)
                            onCopyMessage(pickLang(lang, "تم نسخ الدعاء.", "Invocation copiée.", "Dua copied.", "Súplica copiada."))
                        },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = { sharePlainText(context, item.arabic) },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = { idx = (idx + 1) % duas.size },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                Button(
                    onClick = onTasbihPlusOne,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = convertDigits("+1", settings.useArabicIndicNumerals) + " " +
                            pickLang(lang, "تسبيح", "Tasbih", "Tasbih", "Tasbih"),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun QuickAiPopupDialog(
    settings: UserSettings,
    onAskAiAndOpen: (String) -> Unit,
    onOpenFullAssistant: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val goldAccent = Color(0xFFD4AF37)
    var prompt by remember { mutableStateOf("") }
    val quickTemplates = remember(lang) {
        when (lang) {
            AppLanguage.AR -> listOf(
                "تلخيص سورة الكهف وأهم دروسها",
                "فضل الاستغفار في القرآن والسنة",
                "كيفية الخشوع في الصلاة",
                "أدعية مأثورة عند الهم والضيق",
            )
            AppLanguage.FR -> listOf(
                "Résume Sourate Al-Kahf et ses leçons",
                "Mérite de l'Istighfar (Coran & Sunna)",
                "Comment atteindre le Khushu' en prière ?",
                "Invocations authentiques en cas d'épreuve",
            )
            AppLanguage.ES -> listOf(
                "Resume la Sura Al-Kahf y sus lecciones",
                "Mérito del Istighfar en Corán y Sunna",
                "¿Cómo lograr concentración en la oración?",
                "Súplicas auténticas ante la dificultad",
            )
            AppLanguage.EN -> listOf(
                "Summarize Surah Al-Kahf and its lessons",
                "Virtue of Istighfar in Quran & Sunnah",
                "How to attain Khushu' in prayer?",
                "Authentic duas during hardship",
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.7f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("quick_ai_popup_dialog"),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = goldAccent, modifier = Modifier.size(22.dp))
                        Text(
                            text = pickLang(lang, "اسأل الفقيه فوراً", "Question rapide — Al-Faqih", "Quick Ask — Al-Faqih", "Consulta rápida"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickTemplates.forEach { q ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    onDismiss()
                                    onAskAiAndOpen(q)
                                },
                        ) {
                            Text(
                                text = q,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        placeholder = { Text(pickLang(lang, "اكتب سؤالك هنا...", "Votre question...", "Type your question...", "Tu pregunta...")) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            if (prompt.isNotBlank()) {
                                val text = prompt.trim()
                                prompt = ""
                                onDismiss()
                                onAskAiAndOpen(text)
                            } else {
                                onDismiss()
                                onOpenFullAssistant()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/**
 * Unified Context-Aware Smart Pop-up ("Popup Intelligent").
 * Adapts to time of day, next prayer countdown, current Surah, live audio/radio,
 * quick visual/sound toggles, and embeds live in-popup Al-Faqih AI responses.
 */
@Composable
fun SmartIntelligentPopupDialog(
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    audioState: AudioPlaybackState,
    aiState: AiUiState,
    latestAiReply: AiChatMessage?,
    onTogglePrayerChecked: (String) -> Unit,
    onToggleAudioPlay: () -> Unit,
    onQuickTasbihPlusOne: () -> Unit,
    onAskAiInline: (String) -> Unit,
    onStopAi: () -> Unit,
    onRetryAi: () -> Unit,
    onCycleThemeMode: () -> Unit,
    onToggleArabicDigits: () -> Unit,
    onToggleSoundBeep: () -> Unit,
    onToggleNightComfort: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onCopyMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val s = LocalStrings.current
    val goldAccent = Color(0xFFD4AF37)

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val (nextPrayerName, nextPrayerMs) = prayerTimes.nextPrayer(nowMs)
    val remMin = ((nextPrayerMs - nowMs).coerceAtLeast(0L) / 60_000L)
    val countdown = convertDigits(
        if (lang == AppLanguage.AR) "${remMin / 60} س %02d د".format(remMin % 60)
        else "${remMin / 60}h %02dm".format(remMin % 60),
        settings.useArabicIndicNumerals
    )

    val cal = remember(nowMs / 3_600_000L) { Calendar.getInstance() }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val isPrayerSoon = remMin in 0..25
    val nextPrayerChecked = nextPrayerName.name in settings.dailyPrayersChecked
    val lastSurah = remember(settings.lastSurah) {
        QuranCatalog.surahByNumber(settings.lastSurah) ?: QuranCatalog.allSurahs.first()
    }

    val momentInsight = remember(hour, isFriday, isPrayerSoon, lang) {
        when {
            isPrayerSoon -> pickLang(
                lang,
                "اقترب وقت الصلاة — استعد للوضوء والقبلة",
                "Prière imminente — préparez-vous & vérifiez la Qibla",
                "Prayer is near — prepare & check Qibla",
                "La oración se acerca — prepárate y revisa la Qibla"
            )
            isFriday -> pickLang(
                lang,
                "يوم الجمعة المبارك — لا تنس سورة الكهف والصلاة على النبي ﷺ",
                "Jour du Joumou'a — Sourate Al-Kahf & salutations sur le Prophète ﷺ",
                "Blessed Friday — Surah Al-Kahf & Salawat upon the Prophet ﷺ",
                "Viernes bendito — Sura Al-Kahf y bendiciones al Profeta ﷺ"
            )
            hour in 4..10 -> pickLang(
                lang,
                "وقت الصباح المبارك — ابدأ بأذكار الصباح ووردك اليومي",
                "Matin béni — commencez par les Adhkar du matin & votre Wird",
                "Blessed morning — begin with Morning Adhkar & daily Wird",
                "Mañana bendita — empieza con Adhkar y tu lectura diaria"
            )
            hour in 16..20 -> pickLang(
                lang,
                "وقت المساء — حافظ على أذكار المساء والسكينة",
                "Fin d'après-midi — récitez les Adhkar du soir",
                "Evening window — keep your Evening Adhkar",
                "Tarde — recita los Adhkar de la tarde"
            )
            else -> pickLang(
                lang,
                "السكينة والذكر — واصل وردك أو راجع سورة الملك قبل النوم",
                "Sérénité nocturne — poursuivez votre lecture ou Sourate Al-Mulk",
                "Peaceful night — resume reading or Surah Al-Mulk",
                "Noche serena — continúa tu lectura o Sura Al-Mulk"
            )
        }
    }

    var inlinePrompt by remember { mutableStateOf("") }
    var activeReplyTarget by remember(latestAiReply?.id) { mutableStateOf(latestAiReply) }
    val smartAiChipPrompts = remember(lang, lastSurah.number, isFriday) {
        when (lang) {
            AppLanguage.AR -> listOf(
                "فوائد وتدبر سورة ${lastSurah.nameArabic}",
                if (isFriday) "فضائل يوم الجمعة وسورة الكهف" else "دعاء قصير للطمأنينة من السنة",
                "خطة سريعة لإتمام الورد اليومي",
            )
            AppLanguage.FR -> listOf(
                "Leçons clés de Sourate ${lastSurah.nameLatin}",
                if (isFriday) "Mérites du vendredi & Sourate Al-Kahf" else "Doua authentique pour la sérénité",
                "Plan simple pour finir mon Wird du jour",
            )
            AppLanguage.ES -> listOf(
                "Lecciones clave de Sura ${lastSurah.nameLatin}",
                if (isFriday) "Méritos del viernes y Sura Al-Kahf" else "Súplica auténtica para la calma",
                "Plan sencillo para completar mi Wird",
            )
            AppLanguage.EN -> listOf(
                "Key lessons of Surah ${lastSurah.nameLatin}",
                if (isFriday) "Virtues of Friday & Surah Al-Kahf" else "Authentic dua for peace of heart",
                "Quick plan to complete today's Wird",
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.3.dp, goldAccent.copy(alpha = 0.78f)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 650.dp)
                .testTag("smart_intelligent_popup_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header with Smart Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = goldAccent.copy(alpha = 0.18f),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = goldAccent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column {
                            Text(
                                text = pickLang(lang, "النافذة الذكية السريعة", "Pop-up Intelligent", "Smart Quick Hub", "Ventana Inteligente"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = momentInsight,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("smart_popup_close_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                    }
                }

                // Live Next Prayer + Check-off + Qibla Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPrayerSoon) goldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isPrayerSoon) 1.3.dp else 0.8.dp,
                        if (isPrayerSoon) goldAccent else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prayerDisplayName(nextPrayerName, s),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = countdown,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = goldAccent,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onNavigateRoute("qibla")
                                },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.qibla, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            if (nextPrayerName != PrayerName.SUNRISE) {
                                IconButton(
                                    onClick = { onTogglePrayerChecked(nextPrayerName.name) },
                                    modifier = Modifier.testTag("smart_popup_mark_prayer_btn"),
                                ) {
                                    Icon(
                                        imageVector = if (nextPrayerChecked) Icons.Filled.CheckCircle else Icons.Filled.Check,
                                        contentDescription = pickLang(lang, "تسجيل الصلاة", "Valider prière", "Mark prayed", "Marcar oración"),
                                        tint = if (nextPrayerChecked) MaterialTheme.colorScheme.primary else goldAccent,
                                    )
                                }
                            }
                        }
                    }
                }

                // Contextual Quick Actions Row: Resume Quran + +1 Tasbih + Audio Play/Pause
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .clickable {
                                onDismiss()
                                onNavigateRoute("resume_quran")
                            }
                            .testTag("smart_popup_resume_quran"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Column {
                                Text(
                                    text = if (lang == AppLanguage.AR) lastSurah.nameArabic else lastSurah.nameLatin,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = convertDigits("${settings.lastSurah}:${settings.lastAyah}", settings.useArabicIndicNumerals),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { onQuickTasbihPlusOne() }
                            .testTag("smart_popup_tasbih_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = convertDigits("${settings.tasbihCount}/${settings.tasbihTarget} +1", settings.useArabicIndicNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(0.75f)
                            .heightIn(min = 48.dp)
                            .clickable {
                                if (audioState.hasActiveTrack) onToggleAudioPlay()
                                else {
                                    onDismiss()
                                    onNavigateRoute("radio_popup")
                                }
                            }
                            .testTag("smart_popup_audio_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = pickLang(lang, "الصوت", "Audio", "Audio", "Audio"),
                                tint = goldAccent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // 1-Tap System Controls Strip (Theme Mode / Digits / Beep / Night Comfort)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        val modeName = when (settings.themeMode) {
                            ThemeMode.SYSTEM -> pickLang(lang, "تلقائي", "Auto", "Auto", "Auto")
                            ThemeMode.LIGHT -> pickLang(lang, "فاتح", "Clair", "Light", "Claro")
                            ThemeMode.DARK -> pickLang(lang, "داكن", "Sombre", "Dark", "Oscuro")
                            ThemeMode.OLED -> pickLang(lang, "أسود", "OLED", "OLED", "OLED")
                        }
                        FilterChip(
                            selected = settings.themeMode != ThemeMode.SYSTEM,
                            onClick = onCycleThemeMode,
                            shape = RoundedCornerShape(6.dp),
                            leadingIcon = { Icon(Icons.Outlined.Brightness4, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(modeName, maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("smart_popup_cycle_mode"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.useArabicIndicNumerals,
                            onClick = onToggleArabicDigits,
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(if (settings.useArabicIndicNumerals) "١٢٣" else "123", maxLines = 1, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("smart_popup_digits_toggle"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.floatingNotifSoundEnabled && !settings.muteAllNotifications,
                            onClick = onToggleSoundBeep,
                            shape = RoundedCornerShape(6.dp),
                            leadingIcon = {
                                Icon(
                                    if (settings.floatingNotifSoundEnabled) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = { Text(pickLang(lang, "صوت", "Bip", "Beep", "Sonido"), maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("smart_popup_beep_toggle"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.nightComfortWarmth,
                            onClick = onToggleNightComfort,
                            shape = RoundedCornerShape(6.dp),
                            leadingIcon = { Icon(Icons.Outlined.NightsStay, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(pickLang(lang, "دفء ليلي", "Chaud", "Warmth", "Cálido"), maxLines = 1) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                }

                // Quick Pop-up & Module Jump Chips
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Triple("quick_themes", Icons.Outlined.Palette, pickLang(lang, "الثيمات", "Thèmes", "Themes", "Temas")),
                        Triple("quick_typography", Icons.Outlined.FormatSize, pickLang(lang, "الخط", "Texte", "Font", "Letra")),
                        Triple("quick_prayers", Icons.Outlined.AccessTime, pickLang(lang, "الصلوات", "Prières", "Prayers", "Horas")),
                        Triple("quick_dua", Icons.Outlined.VolunteerActivism, pickLang(lang, "الأدعية", "Douas", "Duas", "Súplicas")),
                        Triple("radio_popup", Icons.Outlined.Radio, pickLang(lang, "الراديو", "Radio", "Radio", "Radio")),
                        Triple("library", Icons.Outlined.LocalLibrary, pickLang(lang, "المكتبة", "Livres", "Library", "Biblioteca")),
                    ).forEach { (route, icon, lbl) ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable {
                                    onDismiss()
                                    onNavigateRoute(route)
                                },
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(icon, contentDescription = lbl, tint = goldAccent, modifier = Modifier.size(16.dp))
                                Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Live Inline Al-Faqih AI Mini-Assistant inside the Pop-up
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pickLang(lang, "اسأل الفقيه دون مغادرة الشاشة", "Al-Faqih en direct dans le pop-up", "Live Al-Faqih in Pop-up", "Al-Faqih directo aquí"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onNavigateRoute("assistant")
                        },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(pickLang(lang, "فتح الكامل", "Plein écran", "Full Chat", "Chat completo"), style = MaterialTheme.typography.labelSmall)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(smartAiChipPrompts, key = { it }) { chipPrompt ->
                        FilterChip(
                            selected = false,
                            onClick = { onAskAiInline(chipPrompt) },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(chipPrompt, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                }

                when (aiState) {
                    is AiUiState.Loading -> Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = pickLang(lang, "جاري استخراج الجواب الموثق...", "Recherche documentaire...", "Searching verified sources...", "Buscando fuentes..."),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onStopAi) {
                                Icon(Icons.Filled.Stop, contentDescription = pickLang(lang, "إيقاف", "Arrêter", "Stop", "Detener"), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    is AiUiState.Streaming -> Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = convertDigits(aiState.text, settings.useArabicIndicNumerals),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis,
                            )
                            OutlinedButton(onClick = onStopAi, shape = RoundedCornerShape(6.dp)) {
                                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "إيقاف", "Arrêter", "Stop", "Detener"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    is AiUiState.Error -> Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(onClick = onRetryAi, shape = RoundedCornerShape(6.dp)) {
                                Text(pickLang(lang, "إعادة", "Réessayer", "Retry", "Reintentar"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    AiUiState.Idle -> {
                        activeReplyTarget?.let { reply ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = convertDigits(reply.text, settings.useArabicIndicNumerals),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 5,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(
                                            onClick = {
                                                copyPlainText(context, reply.text)
                                                onCopyMessage(pickLang(lang, "تم نسخ الجواب.", "Réponse copiée.", "Answer copied.", "Respuesta copiada."))
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(pickLang(lang, "نسخ", "Copier", "Copy", "Copiar"), style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (reply.sources.isNotEmpty()) {
                                            Text(
                                                text = reply.sources.take(2).joinToString(" · ") { it.label },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = goldAccent,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Inline Ask Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = inlinePrompt,
                        onValueChange = { inlinePrompt = it },
                        placeholder = { Text(pickLang(lang, "اسأل مباشرة هنا...", "Question directe ici...", "Ask directly here...", "Pregunta aquí..."), maxLines = 1) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("smart_popup_ai_input"),
                    )
                    Button(
                        onClick = {
                            if (inlinePrompt.isNotBlank()) {
                                val q = inlinePrompt.trim()
                                inlinePrompt = ""
                                onAskAiInline(q)
                            }
                        },
                        enabled = inlinePrompt.isNotBlank(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("smart_popup_ai_send_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = pickLang(lang, "إرسال", "Envoyer", "Send", "Enviar"), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private fun copyPlainText(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("Bismillah", text))
}

private fun sharePlainText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
