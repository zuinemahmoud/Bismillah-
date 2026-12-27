package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.PrayerQuietModeManager
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemePalette

private fun sTr(lang: AppLanguage, ar: String, fr: String, en: String, es: String) =
    pickLang(lang, ar, fr, en, es)

/**
 * Modular rich Theme Gallery (dynamic curated themes + revert previous + tone filter + search)
 * and Authentic Arabic Font Studio (10 local bundled TTF fonts including Amiri Quran & Maghrebi-inspired scripts).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeAndFontGalleryCard(
    settings: UserSettings,
    onSelectPalette: (ThemePalette) -> Unit,
    onSelectFont: (ArabicFontChoice) -> Unit,
    onOpenWidgets: () -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val prevPalette = remember(settings.previousThemePaletteKey) {
        ThemePalette.fromKey(settings.previousThemePaletteKey)
    }
    var toneFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Light, 2=Dark
    var searchQuery by remember { mutableStateOf("") }
    val paletteCount = ThemePalette.entries.size
    val filteredPalettes = remember(toneFilter, searchQuery, lang) {
        val q = searchQuery.trim().lowercase()
        ThemePalette.entries.filter { p ->
            val isDark = p.suggestedMode == com.example.ui.theme.ThemeMode.DARK ||
                p.suggestedMode == com.example.ui.theme.ThemeMode.OLED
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

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Dynamic Curated Theme Gallery
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatLocalizedDigits(
                            sTr(
                                lang,
                                "معرض المظاهر ($paletteCount مظهرًا)",
                                "Galerie de thèmes ($paletteCount palettes)",
                                "Theme Gallery ($paletteCount palettes)",
                                "Galería de temas ($paletteCount paletas)"
                            ),
                            arabicDigits
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (prevPalette != settings.themePalette) {
                        OutlinedButton(
                            onClick = { onSelectPalette(prevPalette) },
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(sTr(lang, "تراجع", "Précédent", "Revert", "Anterior"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            sTr(lang, "ابحث عن مظهر...", "Rechercher un thème...", "Search theme...", "Buscar tema..."),
                            maxLines = 1,
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = sTr(lang, "مسح", "Effacer", "Clear", "Limpiar"), modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_theme_search_input"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        0 to formatLocalizedDigits(sTr(lang, "الكل ($paletteCount)", "Tous ($paletteCount)", "All ($paletteCount)", "Todos ($paletteCount)"), arabicDigits),
                        1 to sTr(lang, "فاتحة", "Clairs", "Light", "Claros"),
                        2 to sTr(lang, "داكنة", "Sombres", "Dark", "Oscuros"),
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = toneFilter == key,
                            onClick = { toneFilter = key },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_theme_filter_$key"),
                        )
                    }
                }
                if (filteredPalettes.isEmpty()) {
                    Text(
                        text = sTr(lang, "لا توجد نتائج مطابقة.", "Aucun thème trouvé.", "No matching theme.", "No se encontraron temas."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredPalettes.forEach { p ->
                            val selected = settings.themePalette == p
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 0.8.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectPalette(p) }
                                    .testTag("theme_gallery_${p.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(p.swatchHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(p.accentHex))
                                    )
                                    Text(
                                        p.label(lang.code),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Authentic Arabic & Moroccan/Quranic Font Studio (10 bundled TTF scripts)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = formatLocalizedDigits(
                        sTr(lang, "خطوط المصحف والخط المغربي الأصيل (10 خطوط)", "Écritures coraniques & style maghrébin (10 polices)", "Authentic Quranic & Maghrebi-style scripts (10 fonts)", "Escrituras coránicas y estilo magrebí (10 fuentes)"),
                        arabicDigits
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                            fontFamily = settings.arabicFont.toFontFamily(),
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${settings.arabicFont.localizedLabel(lang.code)} · ${settings.arabicFont.localizedTag(lang.code)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ArabicFontChoice.entries.forEach { font ->
                        FilterChip(
                            selected = settings.arabicFont == font,
                            onClick = { onSelectFont(font) },
                            label = { Text(font.localizedLabel(lang.code), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("font_choice_${font.key}")
                        )
                    }
                }
            }
        }

        // Quick navigation to Widget Gallery & Replay Onboarding
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onOpenWidgets, modifier = Modifier.weight(1f).testTag("settings_open_widgets_btn")) {
                Icon(Icons.Filled.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(formatLocalizedDigits(sTr(lang, "الودجات (7)", "Widgets (7)", "Widgets (7)", "Widgets (7)"), arabicDigits))
            }
            OutlinedButton(onClick = onReplayOnboarding, modifier = Modifier.weight(1f).testTag("settings_replay_onboarding_btn")) {
                Text(sTr(lang, "إعادة الدليل", "Revoir le guide", "Replay Guide", "Ver guía"))
            }
        }
    }
}

/**
 * Modular opt-in Prayer Quiet Mode (وضع الهدوء للصلاة) & Daily Automations card.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuietModeAndAutomationsCard(
    settings: UserSettings,
    onUpdateQuietMode: (enabled: Boolean?, durationMin: Int?, useDnd: Boolean?) -> Unit,
    onToggleAutomation: (key: String, enabled: Boolean) -> Unit,
    onToggleFloatingMenu: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var hasDndAccess by remember { mutableStateOf(PrayerQuietModeManager.hasPolicyAccess(context)) }
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun ensureNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Prayer Quiet Mode
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.DoNotDisturbOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            sTr(lang, "وضع الهدوء للصلاة (عدم الإزعاج)", "Mode calme prière (DND)", "Prayer Quiet Mode (DND)", "Modo silencio oración (No Molestar)"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Switch(
                        checked = settings.quietModeEnabled,
                        onCheckedChange = { want ->
                            hasDndAccess = PrayerQuietModeManager.hasPolicyAccess(context)
                            if (want && !hasDndAccess) {
                                runCatching { context.startActivity(PrayerQuietModeManager.openPolicyAccessSettings(context)) }
                            } else {
                                onUpdateQuietMode(want, null, null)
                            }
                        },
                        modifier = Modifier.testTag("quiet_mode_switch")
                    )
                }
                Text(
                    text = sTr(
                        lang,
                        "يُفعّل الوضع الصامت/عدم الإزعاج مؤقتًا عند الصلاة ثم يعيد وضع هاتفك السابق تلقائيًا دون المساس بتغييراتك اليدوية.",
                        "Active le mode silencieux / Ne pas déranger pendant la prière puis restaure votre profil précédent automatiquement.",
                        "Temporarily activates silent / DND during prayer and safely restores your previous sound profile afterwards.",
                        "Activa temporalmente el modo silencio / No Molestar durante la oración y restaura tu perfil anterior automáticamente."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!hasDndAccess) {
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(PrayerQuietModeManager.openPolicyAccessSettings(context)) }
                    }, shape = RoundedCornerShape(6.dp)) {
                        Text(sTr(lang, "منح إذن عدم الإزعاج من النظام", "Autoriser l'accès Ne pas déranger", "Grant DND Access in Settings", "Conceder permiso No Molestar"))
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 15, 20, 30, 45).forEach { min ->
                        val minLabel = formatLocalizedDigits(
                            sTr(lang, "$min د", "$min min", "$min min", "$min min"),
                            arabicDigits
                        )
                        FilterChip(
                            selected = settings.quietModeDurationMin == min,
                            onClick = { onUpdateQuietMode(null, min, null) },
                            label = { Text(minLabel) }
                        )
                    }
                }
                if (PrayerQuietModeManager.isQuietWindowActive(context)) {
                    OutlinedButton(onClick = { PrayerQuietModeManager.restorePreviousMode(context, force = true) }) {
                        Text(sTr(lang, "إنهاء وضع الهدوء الآن", "Restaurer le son maintenant", "Restore sound now", "Restaurar sonido ahora"))
                    }
                }
            }
        }

        // Daily Spiritual Automations
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        sTr(lang, "المهام والتذكيرات التلقائية", "Tâches & rappels automatiques", "Daily Automations", "Automatizaciones diarias"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                val items = listOf(
                    Triple("morning_adhkar", settings.autoAdhkarMorning, formatLocalizedDigits(sTr(lang, "أذكار الصباح (07:15)", "Adhkar du matin (07:15)", "Morning Adhkar (07:15)", "Adhkar de la mañana (07:15)"), arabicDigits)),
                    Triple("quran_daily", settings.autoQuranDaily, formatLocalizedDigits(sTr(lang, "ورد القرآن اليومي (08:00)", "Lecture Coran (08:00)", "Daily Quran (08:00)", "Corán diario (08:00)"), arabicDigits)),
                    Triple("evening_adhkar", settings.autoAdhkarEvening, formatLocalizedDigits(sTr(lang, "أذكار المساء (18:00)", "Adhkar du soir (18:00)", "Evening Adhkar (18:00)", "Adhkar de la tarde (18:00)"), arabicDigits)),
                    Triple("hifz_review", settings.autoHifzReminder, formatLocalizedDigits(sTr(lang, "مراجعة الحفظ (20:00)", "Révision Hifz (20:00)", "Hifz Review (20:00)", "Repaso Hifz (20:00)"), arabicDigits)),
                    Triple("friday_kahf", settings.autoFridayKahf, formatLocalizedDigits(sTr(lang, "سورة الكهف الجمعة (10:00)", "Sourate Al-Kahf vendredi (10:00)", "Friday Al-Kahf (10:00)", "Sura Al-Kahf viernes (10:00)"), arabicDigits)),
                    Triple("sleep_reminder", settings.autoSleepReminder, formatLocalizedDigits(sTr(lang, "أذكار النوم (22:30)", "Invocations du sommeil (22:30)", "Sleep Adhkar (22:30)", "Adhkar del sueño (22:30)"), arabicDigits)),
                )
                items.forEach { (key, checked, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = checked,
                            onCheckedChange = {
                                if (it) ensureNotifPermission()
                                onToggleAutomation(key, it)
                            },
                            modifier = Modifier.testTag("auto_toggle_$key")
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        sTr(lang, "القائمة العائمة للوصول السريع", "Menu flottant d'accès rapide", "Floating quick-access menu", "Menú flotante de acceso rápido"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = settings.floatingMenuEnabled,
                        onCheckedChange = onToggleFloatingMenu,
                        modifier = Modifier.testTag("floating_menu_toggle")
                    )
                }
            }
        }
    }
}

/**
 * Phase 3: Dedicated customization card for the draggable smart floating quick menu.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingMenuSettingsCard(
    settings: UserSettings,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectSide: (String) -> Unit,
    onResetPosition: () -> Unit,
    onToggleOption: (optionKey: String, enabled: Boolean) -> Unit,
    onToggleShortcut: (key: String) -> Unit,
) {
    val lang = settings.language
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        sTr(lang, "القائمة العائمة الذكية", "Menu flottant intelligent", "Smart floating menu", "Menú flotante inteligente"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        sTr(lang, "اسحب الزر لليسار أو اليمين لتثبيت مكانه", "Glissez le bouton à gauche ou à droite (position mémorisée)", "Drag the button left or right (position memorized)", "Arrastra el botón a izquierda o derecha"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.floatingMenuEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("floating_menu_master_toggle"),
                )
            }

            if (settings.floatingMenuEnabled) {
                HorizontalDivider()

                // Dock side selector (Left / Right) + Reset
                Text(
                    sTr(lang, "الجهة المفضّلة", "Côté d'ancrage", "Dock side", "Lado de anclaje"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = settings.floatingMenuSide == "left",
                        onClick = { onSelectSide("left") },
                        label = { Text(sTr(lang, "يسار", "Gauche", "Left", "Izquierda")) },
                        modifier = Modifier.testTag("floating_menu_side_left"),
                    )
                    FilterChip(
                        selected = settings.floatingMenuSide != "left",
                        onClick = { onSelectSide("right") },
                        label = { Text(sTr(lang, "يمين", "Droite", "Right", "Derecha")) },
                        modifier = Modifier.testTag("floating_menu_side_right"),
                    )
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onResetPosition,
                        modifier = Modifier.testTag("floating_menu_reset_pos"),
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(sTr(lang, "إعادة", "Réinit.", "Reset", "Restab."), maxLines = 1)
                    }
                }

                HorizontalDivider()

                // Contextual strip & discreetness options
                val optionRows = listOf(
                    Triple("mode_switch", settings.floatingMenuShowModeSwitch, sTr(lang, "زر التبديل بين عادي وطالب", "Bascule Normal / Étudiant", "Normal / Student switch", "Cambio Normal / Estudiante")),
                    Triple("prayer_strip", settings.floatingMenuShowPrayerStrip, sTr(lang, "عرض الصلاة القادمة والعد التنازلي", "Prochaine prière & compte à rebours", "Next prayer & countdown", "Próxima oración y cuenta atrás")),
                    Triple("last_read", settings.floatingMenuShowLastRead, sTr(lang, "اختصار آخر قراءة للقرآن", "Raccourci dernière lecture", "Last reading shortcut", "Acceso última lectura")),
                    Triple("audio_strip", settings.floatingMenuShowAudioStrip, sTr(lang, "شريط الصوت قيد التشغيل", "Contrôle audio en cours", "Active audio strip", "Control de audio activo")),
                    Triple("auto_dim", settings.floatingMenuAutoDim, sTr(lang, "تعتيم خفيف للزر عند عدم الاستخدام", "Opacité réduite au repos (ne masque pas le contenu)", "Subtle dim when idle", "Atenuación sutil en reposo")),
                )
                optionRows.forEach { (key, checked, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                        )
                        Switch(
                            checked = checked,
                            onCheckedChange = { onToggleOption(key, it) },
                            modifier = Modifier.testTag("floating_menu_opt_$key"),
                        )
                    }
                }

                HorizontalDivider()

                // Pinned shortcuts selector
                Text(
                    sTr(lang, "الاختصارات المثبّتة", "Raccourcis épinglés", "Pinned shortcuts", "Atajos fijados"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                val editableKeys = listOf("quran", "hadith", "resume_quran", "library", "radio_popup", "audio_hub", "prayers", "qibla", "adhkar", "tasbih", "faqih", "search", "calendar", "settings")
                val catalogMap = remember { com.example.ui.components.AllQuickMenuItems.associateBy { it.key } }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    editableKeys.forEach { key ->
                        val item = catalogMap[key] ?: return@forEach
                        val selected = key in settings.floatingMenuShortcuts
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleShortcut(key) },
                            label = { Text(item.label(lang), maxLines = 1) },
                            modifier = Modifier.testTag("floating_menu_shortcut_$key"),
                        )
                    }
                }
            }
        }
    }
}

