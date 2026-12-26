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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.screens.prayerDisplayName
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette

/**
 * Classy, high-contrast Quick Actions pop-up dialogs accessible from the Floating Quick Menu
 * and Home header without losing reading position.
 */
@Composable
fun QuickThemePopupDialog(
    settings: UserSettings,
    onSelectPalette: (ThemePalette) -> Unit,
    onSelectMode: (ThemeMode) -> Unit,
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
    onTogglePrayerChecked: (String) -> Unit,
    onOpenQibla: () -> Unit,
    onOpenFullPrayers: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val s = LocalStrings.current
    val goldAccent = Color(0xFFD4AF37)
    val nowMs = System.currentTimeMillis()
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
                    Column {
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
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                    }
                }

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
    val duas = remember { IslamicCatalogExtras.allAdhkar.filter { it.category == "dua" || it.category == "morning" || it.category == "evening" } }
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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
