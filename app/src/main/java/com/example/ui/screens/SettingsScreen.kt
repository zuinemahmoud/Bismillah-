package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.CorrectionReportEntity
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.service.PrayerQuietModeManager
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.ThemeMode
import java.util.Calendar
import java.util.TimeZone

private enum class SettingsSection {
    GENERAL,
    PRAYER,
    QUIET_AUTOMATIONS,
    APPEARANCE,
    QURAN,
    AI,
    BACKUP,
    PRIVACY,
    DIAGNOSTICS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    reports: List<CorrectionReportEntity>,
    onOpenWidgets: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var activeSection by remember { mutableStateOf<SettingsSection?>(null) }
    var showConfirmDelete by remember { mutableStateOf(false) }

    BackHandler {
        if (activeSection != null) activeSection = null else onBack()
    }

    val headerTitle = when (activeSection) {
        null -> s.settings
        SettingsSection.GENERAL -> pickLang(lang, "إعدادات عامة", "Paramètres généraux", "General Settings", "Ajustes generales")
        SettingsSection.PRAYER -> pickLang(lang, "إعدادات الموقع والصلاة", "Localisation & Prières", "Location & Prayer Times", "Ubicación y horarios")
        SettingsSection.QUIET_AUTOMATIONS -> pickLang(lang, "الوضع الصامت والتذكيرات", "Mode silencieux & Rappels", "Quiet Mode & Reminders", "Modo silencio y avisos")
        SettingsSection.APPEARANCE -> pickLang(lang, "المظهر والخطوط والودجات", "Thèmes, Polices & Widgets", "Appearance, Fonts & Widgets", "Temas, fuentes y widgets")
        SettingsSection.QURAN -> pickLang(lang, "إعدادات القرآن والرواية", "Coran & Riwāya", "Quran & Riwaya Settings", "Corán y Riwaya")
        SettingsSection.AI -> pickLang(lang, "الفقيه — الذكاء الاصطناعي", "Al-Faqih · Connexions IA", "Al-Faqih · AI Connections", "Al-Faqih · Conexiones IA")
        SettingsSection.BACKUP -> pickLang(lang, "النسخ الاحتياطي", "Sauvegardes SHA-256", "Independent Backups", "Copias de seguridad")
        SettingsSection.PRIVACY -> pickLang(lang, "إعدادات الخصوصية والبيانات", "Confidentialité & Données", "Privacy & Local Data", "Privacidad y datos")
        SettingsSection.DIAGNOSTICS -> pickLang(lang, "فحوصات النظام", "Diagnostics système", "System Diagnostics", "Diagnóstico del sistema")
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_bg_dark_motif,
        darkAlpha = 0.34f,
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (activeSection != null) activeSection = null else onBack() },
                    modifier = Modifier.testTag("settings_back_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        when (activeSection) {
            null -> {
                // Category 1: عام (General & Adhkar)
                item { SettingsCategoryHeader(pickLang(lang, "عام", "Général", "General", "General")) }
                item {
                    val hijriCal = remember(settings.hijriOffsetDays) {
                        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, settings.hijriOffsetDays) }
                    }
                    val hijri = remember(settings.hijriOffsetDays) { PrayerTimeCalculator.gregorianToHijri(hijriCal) }
                    val numSample = if (arabicDigits) "١، ٢، ٣..." else "1, 2, 3..."
                    SettingsHubRow(
                        icon = Icons.Filled.Settings,
                        title = pickLang(lang, "إعدادات عامة", "Paramètres généraux", "General Settings", "Ajustes generales"),
                        subtitle = pickLang(
                            lang,
                            "${lang.nativeName} · ${hijri.format(lang.code, arabicDigits)} · الأرقام ($numSample)",
                            "${lang.nativeName} · ${hijri.format(lang.code, arabicDigits)} · Chiffres ($numSample)",
                            "${lang.nativeName} · ${hijri.format(lang.code, arabicDigits)} · Numerals ($numSample)",
                            "${lang.nativeName} · ${hijri.format(lang.code, arabicDigits)} · Dígitos ($numSample)"
                        ),
                        testTag = "settings_cat_general",
                        onClick = { activeSection = SettingsSection.GENERAL }
                    )
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.Schedule,
                        title = pickLang(lang, "تذكير بالأذكار والوضع الصامت", "Rappels Adhkar & Mode silencieux", "Adhkar Reminders & Quiet Mode", "Avisos Adhkar y modo silencio"),
                        subtitle = formatLocalizedDigits(
                            pickLang(
                                lang,
                                if (settings.muteAllNotifications) "جميع التنبيهات معطّلة حاليًا"
                                else if (settings.quietModeEnabled) "الوضع الصامت مفعّل (${settings.quietModeDurationMin} د)"
                                else "التحكم في التذكيرات التلقائية والقائمة العائمة",
                                "Rappels quotidiens et mode calme automatique",
                                "Daily reminders, Quiet Mode & floating quick menu",
                                "Avisos diarios, modo silencio y menú flotante"
                            ),
                            arabicDigits
                        ),
                        testTag = "settings_cat_automations",
                        onClick = { activeSection = SettingsSection.QUIET_AUTOMATIONS }
                    )
                }

                // Category 2: حساب أوقات الصلاة والإشعارات
                item {
                    Spacer(Modifier.height(4.dp))
                    SettingsCategoryHeader(pickLang(lang, "حساب أوقات الصلاة والإشعارات", "Calcul des prières & notifications", "Prayer Calculation & Alerts", "Cálculo de oración y alertas"))
                }
                item {
                    val loc = remember(
                        settings.useCustomLocation, settings.selectedCityId,
                        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
                        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
                        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
                        settings.nearestMosqueDistanceMeters,
                    ) { com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings) }
                    val method = remember(settings.calculationMethodId) { PrayerMethod.fromId(settings.calculationMethodId) }
                    val srcTag = if (settings.prayerSource == "aladhan") {
                        pickLang(lang, " · مباشر", " · AlAdhan", " · AlAdhan", " · AlAdhan")
                    } else ""
                    SettingsHubRow(
                        icon = Icons.Filled.LocationOn,
                        title = pickLang(lang, "الموقع، الخريطة وطريقة الحساب", "Localisation, Carte & Prières", "Location, Map & Prayer Method", "Ubicación, mapa y método"),
                        subtitle = "${loc.fullLabel(lang)} · ${method.label(lang.code)}$srcTag",
                        testTag = "settings_cat_prayer",
                        onClick = { activeSection = SettingsSection.PRAYER }
                    )
                }

                // Category 3: القرآن والمظهر والذكاء الاصطناعي
                item {
                    Spacer(Modifier.height(4.dp))
                    SettingsCategoryHeader(pickLang(lang, "القرآن والمظهر والذكاء الاصطناعي", "Coran, Thèmes & IA", "Quran, Themes & AI", "Corán, temas e IA"))
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.Palette,
                        title = pickLang(lang, "المظهر والخطوط والودجات", "Thèmes (14), Polices (10) & Widgets", "Themes (14), Fonts (10) & Widgets", "Temas (14), fuentes (10) y widgets"),
                        subtitle = "${settings.themePalette.label(lang.code)} · ${settings.arabicFont.localizedLabel(lang.code)}",
                        testTag = "settings_cat_appearance",
                        onClick = { activeSection = SettingsSection.APPEARANCE }
                    )
                }
                item {
                    val activeRiwaya = remember(settings.activeRiwayaId) { RiwayaCatalog.byId(settings.activeRiwayaId) }
                    val sizeNum = formatLocalizedDigits(settings.arabicFontSizeSp.toInt().toString(), arabicDigits)
                    SettingsHubRow(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = pickLang(lang, "إعدادات القرآن والرواية", "Paramètres du Coran & Riwāya", "Quran & Riwaya Settings", "Ajustes del Corán y Riwaya"),
                        subtitle = "${activeRiwaya.name(lang)} · " + pickLang(lang, "$sizeNum نقطة", "$sizeNum sp", "$sizeNum sp", "$sizeNum sp"),
                        testTag = "settings_cat_quran",
                        onClick = { activeSection = SettingsSection.QURAN }
                    )
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = pickLang(lang, "الفقيه — اتصالات الذكاء الاصطناعي", "Al-Faqih · Connexions IA", "Al-Faqih · AI Providers", "Al-Faqih · Conexiones IA"),
                        subtitle = pickLang(
                            lang,
                            if (settings.aiEnabled) "مفعّل · اتصالات مشفّرة بالمخزن الآمن" else "معطّل حاليًا",
                            if (settings.aiEnabled) "Activé · Clés chiffrées Keystore" else "Désactivé",
                            if (settings.aiEnabled) "Enabled · Keystore encrypted" else "Disabled",
                            if (settings.aiEnabled) "Activado · Cifrado Keystore" else "Desactivado"
                        ),
                        testTag = "settings_cat_ai",
                        onClick = { activeSection = SettingsSection.AI }
                    )
                }

                // Category 4: أخرى (Backups, Privacy, Diagnostics)
                item {
                    Spacer(Modifier.height(4.dp))
                    SettingsCategoryHeader(pickLang(lang, "أخرى", "Autres", "Other", "Otros"))
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.Backup,
                        title = pickLang(lang, "النسخ الاحتياطي والبيانات", "Sauvegardes indépendantes (SHA-256)", "Dual Backups (SHA-256)", "Copias de seguridad (SHA-256)"),
                        subtitle = pickLang(lang, "نسخة رئيسية ونسخة احتياطية مستقلة", "Sauvegardes principale & secours vérifiées", "Primary & secondary verified snapshots", "Copias principal y secundaria verificadas"),
                        testTag = "settings_cat_backup",
                        onClick = { activeSection = SettingsSection.BACKUP }
                    )
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.PrivacyTip,
                        title = pickLang(lang, "إعدادات الخصوصية والبيانات", "Confidentialité & réinitialisation", "Privacy & Local Data", "Privacidad y datos locales"),
                        subtitle = pickLang(lang, "التحميل عبر الواي فاي وحذف البيانات المحلية", "Wi-Fi uniquement & gestion des données", "Wi-Fi only downloads & local reset", "Solo Wi-Fi y gestión de datos"),
                        testTag = "settings_cat_privacy",
                        onClick = { activeSection = SettingsSection.PRIVACY }
                    )
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.BugReport,
                        title = pickLang(lang, "فحوصات النظام", "Diagnostics système", "System Diagnostics", "Diagnóstico del sistema"),
                        subtitle = pickLang(lang, "فحص التنبيهات، القرآن دون اتصال، عدم الإزعاج والودجات", "Vérifier permissions, corpus & widgets", "Inspect permissions, corpus, DND & widgets", "Revisar permisos, corpus y widgets"),
                        testTag = "settings_cat_diagnostics",
                        onClick = { activeSection = SettingsSection.DIAGNOSTICS }
                    )
                }
                item {
                    SettingsHubRow(
                        icon = Icons.Filled.Refresh,
                        title = pickLang(lang, "إعادة دليل البداية", "Revoir l'introduction interactive", "Replay First-Launch Setup", "Repetir configuración inicial"),
                        subtitle = pickLang(lang, "اختيار الدولة والخريطة واللغة والمظهر من جديد", "Reconfigurer pays, carte, langue et thème", "Reconfigure country, map, language & theme", "Reconfigurar país, mapa, idioma y tema"),
                        testTag = "settings_replay_onboarding",
                        onClick = onReplayOnboarding
                    )
                }
            }

            SettingsSection.GENERAL -> {
                // Master Notification Mute (matching Salaat First Screenshot 233040 / 233048)
                item {
                    SettingsCard(title = pickLang(lang, "التنبيهات العامة", "Alertes globales", "Global Alerts", "Alertas globales")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = pickLang(lang, "تعطيل جميع التنبيهات", "Désactiver toutes les alertes", "Disable All Notifications", "Desactivar todas las alertas"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = pickLang(
                                        lang,
                                        "تعطيل جميع تنبيهات التطبيق، بما في ذلك إدارة الوضع الصامت",
                                        "Désactive toutes les alarmes Adhan et la gestion du mode silencieux",
                                        "Disables all prayer notifications and Quiet Mode automation",
                                        "Desactiva todas las alertas de Adhan y el modo silencioso automático"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.muteAllNotifications,
                                onCheckedChange = { viewModel.setMuteAllNotifications(it) },
                                modifier = Modifier.testTag("settings_mute_all_switch")
                            )
                        }
                    }
                }

                // Floating in-app notifications & sober beep tones
                item {
                    SettingsCard(title = pickLang(lang, "الإشعارات العائمة والصوت الهادئ", "Notifications flottantes & bips sobres", "Floating Alerts & Sober Beeps", "Avisos flotantes y tonos discretos")) {
                        ToggleRow(
                            label = pickLang(lang, "إظهار الإشعارات العائمة أعلى الشاشة", "Afficher les bannières flottantes", "Show floating notification banners", "Mostrar avisos flotantes"),
                            checked = settings.floatingNotifEnabled
                        ) { viewModel.setFloatingNotifEnabled(it) }
                        ToggleRow(
                            label = pickLang(lang, "تفعيل صوت البيب الهادئ", "Bip sonore discret à l'affichage", "Enable subtle sober beep sound", "Activar sonido discreto"),
                            checked = settings.floatingNotifSoundEnabled
                        ) { viewModel.setFloatingNotifSoundEnabled(it) }
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "soft_chime" to pickLang(lang, "نغمة ناعمة", "Carillon doux", "Soft chime", "Campana suave"),
                                "subtle_tick" to pickLang(lang, "نقرة خفيفة", "Tic discret", "Subtle tick", "Toque sutil"),
                                "alert_bell" to pickLang(lang, "تنبيه هادئ", "Double bip", "Calm double beep", "Doble tono"),
                            ).forEach { (key, lbl) ->
                                FilterChip(
                                    selected = settings.floatingNotifSoundStyle == key,
                                    onClick = {
                                        viewModel.setFloatingNotifSoundStyle(key)
                                        viewModel.previewSoberBeep(key)
                                    },
                                    label = { Text(lbl) },
                                    modifier = Modifier.testTag("beep_style_$key")
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                viewModel.previewSoberBeep(settings.floatingNotifSoundStyle)
                                viewModel.showMessage(
                                    pickLang(
                                        lang,
                                        "تجربة الإشعار العائم مع الصوت الهادئ.",
                                        "Test de notification flottante avec bip sobre.",
                                        "Preview of floating notification with sober beep.",
                                        "Prueba de aviso flotante con tono discreto."
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("test_floating_notif_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(pickLang(lang, "تجربة الإشعار والصوت", "Tester notification & bip", "Test alert & beep", "Probar aviso y sonido"))
                        }
                    }
                }

                // Hijri Calendar + ±2 offset
                item {
                    val hijriCal = remember(settings.hijriOffsetDays) {
                        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, settings.hijriOffsetDays) }
                    }
                    val hijri = remember(settings.hijriOffsetDays) { PrayerTimeCalculator.gregorianToHijri(hijriCal) }
                    SettingsCard(title = pickLang(lang, "التقويم الهجري", "Calendrier Hégirien", "Hijri Calendar", "Calendario hégira")) {
                        Text(
                            text = formatLocalizedDigits(
                                "${hijri.year}-${"%02d".format(hijri.month)}-${"%02d".format(hijri.day)} · ${hijri.format(lang.code, arabicDigits)}",
                                arabicDigits
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = pickLang(lang, "تصحيح التاريخ الهجري (± يومين):", "Ajustement hégirien (±2 jours) :", "Hijri offset (±2 days):", "Ajuste hégira (±2 días):"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(-2, -1, 0, 1, 2).forEach { off ->
                                FilterChip(
                                    selected = settings.hijriOffsetDays == off,
                                    onClick = { viewModel.setHijriOffsetDays(off) },
                                    label = {
                                        val txt = if (off > 0) "+$off" else off.toString()
                                        Text(formatLocalizedDigits(txt, arabicDigits))
                                    }
                                )
                            }
                        }
                    }
                }

                // Language selector (Arabic primary default)
                item {
                    SettingsCard(title = s.languageLabel) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AppLanguage.entries.forEach { l ->
                                FilterChip(
                                    selected = settings.language == l,
                                    onClick = { viewModel.setLanguage(l) },
                                    label = { Text(l.nativeName) },
                                    modifier = Modifier.testTag("lang_${l.code}")
                                )
                            }
                        }
                    }
                }

                // Numeral System (1, 2, 3... vs ١, ٢, ٣...)
                item {
                    SettingsCard(title = pickLang(lang, "نظام الأرقام", "Système numérique", "Numeral System", "Sistema numérico")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !settings.useArabicIndicNumerals,
                                onClick = { viewModel.setUseArabicIndicNumerals(false) },
                                label = { Text("1, 2, 3...") },
                                modifier = Modifier.testTag("settings_numerals_latin")
                            )
                            FilterChip(
                                selected = settings.useArabicIndicNumerals,
                                onClick = { viewModel.setUseArabicIndicNumerals(true) },
                                label = { Text("١، ٢، ٣...") },
                                modifier = Modifier.testTag("settings_numerals_arabic")
                            )
                        }
                    }
                }
                // Time Format (24h vs 12h)
                item {
                    SettingsCard(title = pickLang(lang, "صيغة الساعة", "Format de l'heure", "Clock Format", "Formato horario")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.use24HourFormat,
                                onClick = { viewModel.setUse24HourFormat(true) },
                                label = { Text(pickLang(lang, "٢٤ ساعة", "24h (18:30)", "24-hour (18:30)", "24h (18:30)")) },
                                modifier = Modifier.testTag("settings_time_24h")
                            )
                            FilterChip(
                                selected = !settings.use24HourFormat,
                                onClick = { viewModel.setUse24HourFormat(false) },
                                label = { Text(pickLang(lang, "١٢ ساعة", "12h (6:30 PM)", "12-hour (6:30 PM)", "12h (6:30 PM)")) },
                                modifier = Modifier.testTag("settings_time_12h")
                            )
                        }
                    }
                }
            }

            SettingsSection.QUIET_AUTOMATIONS -> {
                item {
                    QuietModeAndAutomationsCard(
                        settings = settings,
                        onUpdateQuietMode = { enabled, duration, useDnd ->
                            viewModel.updateQuietMode(enabled, duration, useDnd)
                        },
                        onToggleAutomation = { key, enabled -> viewModel.setAutomationEnabled(key, enabled) },
                        onToggleFloatingMenu = { viewModel.setFloatingMenuEnabled(it) }
                    )
                }
                item {
                    FloatingMenuSettingsCard(
                        settings = settings,
                        onToggleEnabled = { viewModel.setFloatingMenuEnabled(it) },
                        onSelectSide = { side -> viewModel.setFloatingMenuPosition(side, settings.floatingMenuVerticalBias) },
                        onResetPosition = { viewModel.resetFloatingMenuPosition() },
                        onToggleOption = { key, enabled -> viewModel.setFloatingMenuOption(key, enabled) },
                        onToggleShortcut = { key -> viewModel.toggleFloatingMenuShortcut(key) },
                    )
                }
            }

            SettingsSection.PRAYER -> {
                item {
                    val activeLoc = remember(
                        settings.useCustomLocation, settings.selectedCityId,
                        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
                        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
                        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
                        settings.nearestMosqueDistanceMeters, settings.nearestMosqueUpdatedAtMs,
                    ) { com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings) }
                    val syncState by viewModel.nearestMosqueSyncState.collectAsStateWithLifecycle()
                    val nearbyMosques by viewModel.nearbyMosques.collectAsStateWithLifecycle()
                    val ctx = LocalContext.current
                    val locLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
                    ) { grants ->
                        val granted = grants[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                            grants[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
                        if (granted) {
                            viewModel.syncNearestMosque(forceRefresh = true, silent = false)
                        }
                    }
                    val onSync: () -> Unit = {
                        if (com.example.data.remote.NearestMosqueClient.hasLocationPermission(ctx)) {
                            viewModel.syncNearestMosque(forceRefresh = true, silent = false)
                        } else {
                            locLauncher.launch(
                                arrayOf(
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                                )
                            )
                        }
                    }
                    com.example.ui.components.NearestMosqueSyncCard(
                        settings = settings,
                        activeLoc = activeLoc,
                        syncState = syncState,
                        nearbyMosques = nearbyMosques,
                        onToggleAutoSync = { enabled ->
                            viewModel.setAutoSyncNearestMosque(enabled)
                            if (enabled) onSync()
                        },
                        onSyncNow = onSync,
                        onSelectMosque = { viewModel.selectNearbyMosque(it) },
                    )
                }
                item {
                    SettingsCard(title = pickLang(lang, "البلد، المنطقة، الخريطة والموقع", "Pays, Région, Carte & GPS", "Country, Region, Map & GPS", "País, región, mapa y GPS")) {
                        com.example.ui.components.LeafletMapLocationPicker(
                            settings = settings,
                            lang = lang,
                            onApplyLocation = { selected, autoApply ->
                                viewModel.setCustomWorldLocation(selected, autoApply)
                            },
                            compactMode = false,
                        )
                    }
                }
                item {
                    SettingsCard(title = pickLang(lang, "مصدر حساب المواقيت", "Moteur de calcul des horaires", "Prayer Times Engine", "Motor de cálculo")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.prayerSource != "aladhan",
                                onClick = { viewModel.setPrayerSource("local") },
                                label = { Text(pickLang(lang, "فلكي محلي (دون إنترنت)", "Adhan local (hors ligne)", "Local offline engine", "Local sin conexión")) },
                                modifier = Modifier.testTag("settings_prayer_src_local")
                            )
                            FilterChip(
                                selected = settings.prayerSource == "aladhan",
                                onClick = { viewModel.setPrayerSource("aladhan") },
                                label = { Text(pickLang(lang, "مباشر اختياري", "AlAdhan (en ligne)", "AlAdhan (online)", "AlAdhan (en línea)")) },
                                modifier = Modifier.testTag("settings_prayer_src_aladhan")
                            )
                        }
                        if (settings.prayerSource == "aladhan") {
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { viewModel.refreshAlAdhanTimes(silent = false) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("settings_sync_aladhan_btn"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pickLang(lang, "تحديث المواقيت الآن", "Synchroniser maintenant", "Sync now", "Sincronizar ahora"))
                            }
                            Text(
                                text = pickLang(
                                    lang,
                                    "في حال انقطاع الاتصال يتم الاعتماد تلقائيًا على الحساب الفلكي المحلي.",
                                    "En cas d'absence de réseau, le moteur astronomique local prend automatiquement le relais.",
                                    "If offline, the local astronomical engine automatically takes over.",
                                    "Si no hay red, el motor local se usa automáticamente."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                item {
                    SettingsCard(title = pickLang(lang, "طريقة حساب المواقيت والمذهب", "Méthode de calcul & Asr", "Calculation Method & Asr", "Método de cálculo y Asr")) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PrayerMethod.entries.forEach { m ->
                                FilterChip(
                                    selected = settings.calculationMethodId == m.id,
                                    onClick = { viewModel.setCalculationMethod(m.id) },
                                    label = { Text(m.label(lang.code)) }
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsrJuristic.entries.forEach { j ->
                                FilterChip(
                                    selected = settings.asrJuristic == j.id,
                                    onClick = { viewModel.setAsrJuristic(j.id) },
                                    label = { Text(j.label(lang.code)) }
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = pickLang(lang, "قاعدة خطوط العرض العليا", "Règle hautes latitudes", "High-Latitude Rule", "Regla de altas latitudes"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HighLatitudeRule.entries.forEach { rule ->
                                FilterChip(
                                    selected = settings.highLatitudeRule.equals(rule.id, ignoreCase = true),
                                    onClick = { viewModel.setHighLatitudeRule(rule.id) },
                                    label = { Text(rule.label(lang.code)) },
                                    modifier = Modifier.testTag("settings_highlat_${rule.id.lowercase()}")
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = pickLang(lang, "المذهب الفقهي (اختياري)", "École juridique (Fiqh, optionnel)", "Jurisprudence School (optional)", "Escuela jurídica (opcional)"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = settings.selectedMadhhabId == com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID,
                                onClick = { viewModel.setSelectedMadhhab(com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID) },
                                label = { Text(com.example.data.catalog.FiqhSchoolCatalog.unspecifiedLabel.get(lang)) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("settings_madhhab_unspecified")
                            )
                            com.example.data.catalog.FiqhSchoolCatalog.schools.forEach { school ->
                                FilterChip(
                                    selected = settings.selectedMadhhabId == school.id,
                                    onClick = { viewModel.setSelectedMadhhab(school.id) },
                                    label = { Text(school.name.get(lang)) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("settings_madhhab_${school.id}")
                                )
                            }
                        }
                    }
                }
                item {
                    SettingsCard(title = pickLang(lang, "تنبيهات الصلوات", "Alertes par prière", "Per-Prayer Alerts", "Alertas por oración")) {
                        listOf(
                            PrayerName.FAJR to pickLang(lang, "الفجر", "Fajr", "Fajr", "Fajr"),
                            PrayerName.DHUHR to pickLang(lang, "الظهر", "Dhuhr", "Dhuhr", "Dhuhr"),
                            PrayerName.ASR to pickLang(lang, "العصر", "Asr", "Asr", "Asr"),
                            PrayerName.MAGHRIB to pickLang(lang, "المغرب", "Maghrib", "Maghrib", "Maghrib"),
                            PrayerName.ISHA to pickLang(lang, "العشاء", "Isha", "Isha", "Isha"),
                        ).forEach { (pName, pLabel) ->
                            val isOn = when (pName) {
                                PrayerName.FAJR -> settings.adhanFajr
                                PrayerName.DHUHR -> settings.adhanDhuhr
                                PrayerName.ASR -> settings.adhanAsr
                                PrayerName.MAGHRIB -> settings.adhanMaghrib
                                else -> settings.adhanIsha
                            }
                            ToggleRow(pLabel, isOn) { viewModel.setPrayerAdhanEnabled(pName, it) }
                        }
                    }
                }
                item {
                    PersistentPrayerNotificationCard(
                        settings = settings,
                        onUpdateConfig = { enabled, showFollowing, showCity, useChrono ->
                            viewModel.setPersistentPrayerNotifConfig(
                                enabled = enabled,
                                showFollowing = showFollowing,
                                showCity = showCity,
                                useChronometer = useChrono,
                            )
                        },
                        onRefreshNow = { viewModel.republishPersistentPrayerNotification() },
                        onShowMessage = { viewModel.showMessage(it) },
                    )
                }
                item {
                    AlarmsSettingsSection(
                        settings = settings,
                        onUpdateSmartAlarm = { exact, fajrOn, fajrMin, lastThirdOn, lastThirdOff, fastingOn, kahfOn, sound ->
                            viewModel.updateSmartAlarmConfig(
                                useExactAlarms = exact,
                                fajrWakeEnabled = fajrOn,
                                fajrWakeMinBefore = fajrMin,
                                lastThirdEnabled = lastThirdOn,
                                lastThirdOffsetMin = lastThirdOff,
                                fastingMonThuEnabled = fastingOn,
                                fridayKahfEnabled = kahfOn,
                                soundMode = sound,
                            )
                        },
                        onUpsertCustomAlarm = { viewModel.upsertCustomAlarm(it) },
                        onToggleCustomAlarm = { id, on -> viewModel.toggleCustomAlarm(id, on) },
                        onDeleteCustomAlarm = { id -> viewModel.deleteCustomAlarm(id) },
                    )
                }
            }

            SettingsSection.APPEARANCE -> {
                item {
                    SettingsCard(title = s.appearance) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                ThemeMode.SYSTEM to s.themeSystem,
                                ThemeMode.LIGHT to s.themeLight,
                                ThemeMode.DARK to s.themeDark,
                                ThemeMode.OLED to s.themeOled,
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("theme_${mode.key}")
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        ToggleRow(s.highContrast, settings.highContrast) { viewModel.setHighContrast(it) }
                        ToggleRow(s.nightComfort, settings.nightComfortWarmth) { viewModel.setNightComfort(it) }
                    }
                }
                item {
                    ThemeAndFontGalleryCard(
                        settings = settings,
                        onSelectPalette = { viewModel.setThemePalette(it) },
                        onSelectFont = { viewModel.setArabicFont(it) },
                        onOpenWidgets = onOpenWidgets,
                        onReplayOnboarding = {
                            viewModel.setOnboardingCompleted(false)
                            onReplayOnboarding()
                        }
                    )
                }
            }

            SettingsSection.QURAN -> {
                item {
                    SettingsCard(title = s.arabicSize) {
                        val arabicSpNum = formatLocalizedDigits(settings.arabicFontSizeSp.toInt().toString(), arabicDigits)
                        val fontUnit = pickLang(lang, "نقطة", "sp", "sp", "sp")
                        Text("${s.arabicSize}: $arabicSpNum $fontUnit", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = settings.arabicFontSizeSp,
                            onValueChange = { viewModel.setArabicFontSize(it) },
                            valueRange = 20f..40f
                        )
                        Text("${s.textSize}: ${formatLocalizedDigits((settings.latinFontScale * 100).toInt().toString(), arabicDigits)}%", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = settings.latinFontScale,
                            onValueChange = { viewModel.setLatinFontScale(it) },
                            valueRange = 0.85f..1.25f
                        )
                        Text("${s.lineSpacing}: ${formatLocalizedDigits("%.2f×".format(settings.lineHeightMultiplier), arabicDigits)}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = settings.lineHeightMultiplier,
                            onValueChange = { viewModel.setLineHeightMultiplier(it) },
                            valueRange = 1.55f..2.5f
                        )
                        val spacingNum = formatLocalizedDigits(settings.ayahSpacingDp.toInt().toString(), arabicDigits)
                        Text(
                            pickLang(
                                lang,
                                "المسافة بين الآيات: $spacingNum نقطة",
                                "Espacement entre versets : $spacingNum dp",
                                "Ayah spacing: $spacingNum dp",
                                "Espaciado entre aleyas: $spacingNum dp"
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = settings.ayahSpacingDp,
                            onValueChange = { viewModel.setAyahSpacingDp(it) },
                            valueRange = 6f..28f
                        )
                        Text("${s.dailyGoalPages}: ${formatLocalizedDigits(settings.dailyGoalPages.toString(), arabicDigits)}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = settings.dailyGoalPages.toFloat(),
                            onValueChange = { viewModel.setDailyGoal(it.toInt()) },
                            valueRange = 1f..20f
                        )
                    }
                }
                item {
                    RiwayaSettingsCard(viewModel = viewModel, settings = settings)
                }
            }

            SettingsSection.AI -> {
                item {
                    SettingsCard(title = s.aiSettings) {
                        ToggleRow(s.assistantTitle, settings.aiEnabled) { viewModel.setAiEnabled(it) }
                    }
                }
                item {
                    DualAiSettingsSection(viewModel = viewModel, settings = settings)
                }
            }

            SettingsSection.BACKUP -> {
                item {
                    DualBackupSettingsSection(viewModel = viewModel, settings = settings)
                }
            }

            SettingsSection.PRIVACY -> {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_data_safety_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.PrivacyTip,
                                    contentDescription = pickLang(
                                        lang,
                                        "أمان البيانات والخصوصية",
                                        "Sécurité des données",
                                        "Data Safety",
                                        "Seguridad de datos"
                                    ),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "الالتزام بالخصوصية وأمان البيانات",
                                        "Transparence & Sécurité des données",
                                        "Privacy & Data Safety Summary",
                                        "Transparencia y seguridad de datos"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                pickLang(
                                    lang,
                                    "• بدون إعلانات نهائياً وبدون متتبّعات تسويقية أو بيع للبيانات.\n" +
                                        "• تُحفَظ أوقات الصلاة والقرآن والأذكار وتقدّمك محلياً على جهازك.\n" +
                                        "• مفاتيح الاتصال الخاصة مشفّرة ومستثناة من النسخ السحابي.\n" +
                                        "• كل الاتصالات بالشبكة مشفّرة بالكامل ولا تُجرى إلا بطلبك.",
                                    "• Zéro publicité, zéro traceur marketing et aucune revente de données.\n" +
                                        "• Le Coran, les horaires de prière, les adhkar et votre progression restent stockés localement sur votre appareil.\n" +
                                        "• Les clés IA personnelles sont chiffrées via Android Keystore et exclues des sauvegardes cloud.\n" +
                                        "• Trafic réseau exclusivement HTTPS, déclenché uniquement à votre demande.",
                                    "• Zero ads, zero ad trackers, and no sale or sharing of personal data.\n" +
                                        "• Quran text, prayer times, Adhkar, and study progress stay locally on your device.\n" +
                                        "• Custom AI API keys are encrypted via Android Keystore and excluded from cloud backups.\n" +
                                        "• All network requests enforce HTTPS and run only upon explicit user action.",
                                    "• Cero anuncios, cero rastreadores publicitarios y sin venta de datos.\n" +
                                        "• El Corán, los horarios de oración, adhkar y tu progreso permanecen en tu dispositivo.\n" +
                                        "• Las claves API personales se cifran con Android Keystore y se excluyen de copias en la nube.\n" +
                                        "• Todo el tráfico de red exige HTTPS y solo se inicia bajo acción explícita."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item {
                    val context = LocalContext.current
                    SettingsCard(
                        title = pickLang(
                            lang,
                            "الأذونات الاختيارية والتحكم بالنظام",
                            "Autorisations optionnelles",
                            "Optional App Permissions",
                            "Permisos opcionales"
                        )
                    ) {
                        Column(
                            modifier = Modifier.testTag("privacy_permissions_card"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                pickLang(
                                    lang,
                                    "• الموقع الجغرافي: اختياري لحساب القبلة والمواقيت بدقة (يمكنك اختيار المدينة يدوياً).\n" +
                                        "• الميكروفون: اختياري للتدريب على التلاوة والإملاء الصوتي عند الضغط فقط.\n" +
                                        "• الإشعارات والمنبّهات: لتنبيهات الأذان والأذكار والتقويم الهجري.",
                                    "• Localisation : optionnelle pour Qibla et horaires GPS (sélection manuelle toujours disponible).\n" +
                                        "• Microphone : optionnel pour la vérification de récitation et la dictée, activé uniquement à la demande.\n" +
                                        "• Notifications & alarmes : pour l'Adhan, les rappels et les événements hégiriens.",
                                    "• Location: optional for GPS prayer times and Qibla compass (manual city selection always works).\n" +
                                        "• Microphone: optional for recitation check and voice dictation, only active when tapped.\n" +
                                        "• Notifications & alarms: used only for scheduled Adhan, prayer reminders, and audio playback.",
                                    "• Ubicación: opcional para horarios GPS y brújula Qibla (selección manual siempre disponible).\n" +
                                        "• Micrófono: opcional para verificación de recitación y dictado por voz solo al pulsar.\n" +
                                        "• Notificaciones y alarmas: para el Adhan, recordatorios y reproducción de audio."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_app_permissions_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    pickLang(
                                        lang,
                                        "إدارة أذونات التطبيق في النظام",
                                        "Gérer les autorisations Android",
                                        "Manage Android Permissions",
                                        "Gestionar permisos en Android"
                                    )
                                )
                            }
                        }
                    }
                }
                item {
                    SettingsCard(title = pickLang(lang, "الشبكة والبيانات الشخصية", "Réseau & Données locales", "Network & Local Data", "Red y datos locales")) {
                        ToggleRow(s.wifiOnly, settings.wifiOnlyDownloads) { viewModel.setWifiOnlyDownloads(it) }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showConfirmDelete = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("delete_personal_data_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(s.deletePersonalData, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_app_version_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        val verText = if (lang == AppLanguage.AR) {
                            "بِسْمِ اللَّهِ · الإصدار ${formatLocalizedDigits(BuildConfig.VERSION_NAME, arabicDigits)} (${formatLocalizedDigits(BuildConfig.VERSION_CODE.toString(), arabicDigits)})"
                        } else {
                            "Bismillah · v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · ${BuildConfig.APPLICATION_ID}"
                        }
                        Text(
                            text = verText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
                if (reports.isNotEmpty()) {
                    item {
                        SettingsCard(
                            title = formatLocalizedDigits(
                                pickLang(
                                    lang,
                                    "بلاغات المراجعة المصدرية (${reports.size})",
                                    "Signalements documentaires (${reports.size})",
                                    "Documentary reports (${reports.size})",
                                    "Informes documentales (${reports.size})"
                                ),
                                arabicDigits
                            )
                        ) {
                            reports.forEach { r ->
                                Text("• ${r.reference} (${r.status}): ${r.description}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            SettingsSection.DIAGNOSTICS -> {
                item {
                    SystemDiagnosticsPanel(
                        viewModel = viewModel,
                        settings = settings,
                        onOpenWidgets = onOpenWidgets
                    )
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text(s.deletePersonalData) },
            text = {
                Text(
                    pickLang(
                        lang,
                        "هل تريد حذف جميع الإشارات المرجعية والملاحظات وسجل القراءة المحفوظة محليًا؟ تبقى نصوص القرآن والصوتيات المحمّلة سليمة.",
                        "Supprimer tous les favoris, notes et l'historique local ? Les textes coraniques et audios téléchargés restent intacts.",
                        "Delete all locally stored bookmarks, notes, and reading history? Downloaded Quran texts and audio remain intact.",
                        "¿Eliminar todos los marcadores, notas e historial local? Los textos del Corán y audios descargados permanecen intactos."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearPersonalData()
                    showConfirmDelete = false
                }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showConfirmDelete = false }) { Text(s.cancelBtn) } }
        )
    }
    }
}

@Composable
private fun SystemDiagnosticsPanel(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenWidgets: () -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val corpusReady by viewModel.isQuranCorpusReady.collectAsStateWithLifecycle()
    val hasDnd = PrayerQuietModeManager.hasPolicyAccess(context)
    val hasNotifPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val tzOffsetHours = remember {
        val raw = TimeZone.getDefault().rawOffset / 3_600_000.0
        val sign = if (raw >= 0) "+" else ""
        if (raw % 1.0 == 0.0) "$sign${raw.toInt()}" else "$sign$raw"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsCard(title = pickLang(lang, "حالة الأنظمة الأساسية", "État des composants", "Core System Health", "Estado del sistema")) {
            DiagnosticRow(
                label = formatLocalizedDigits(
                    pickLang(lang, "مصحف القرآن الكامل دون اتصال (6236 آية)", "Corpus coranique hors ligne (6 236 versets)", "Offline Quran Corpus (6,236 verses)", "Corpus coránico sin conexión (6236 aleyas)"),
                    arabicDigits
                ),
                ok = corpusReady,
                statusText = if (corpusReady) pickLang(lang, "جاهز", "Prêt", "Ready", "Listo") else pickLang(lang, "قيد التحميل", "En cours", "Loading", "Cargando")
            )
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "الرواية النشطة", "Riwāya active", "Active Riwaya", "Riwaya activa"),
                ok = true,
                statusText = RiwayaCatalog.byId(settings.activeRiwayaId).name(lang)
            )
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "إذن الإشعارات (الأذان والتذكيرات)", "Permission Notifications", "Notification Permission", "Permiso de notificaciones"),
                ok = hasNotifPerm,
                statusText = if (hasNotifPerm) pickLang(lang, "ممنوح", "Accordé", "Granted", "Concedido") else pickLang(lang, "مطلوب", "Requis", "Required", "Requerido")
            )
            if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                OutlinedButton(onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text(pickLang(lang, "منح إذن الإشعارات", "Autoriser les notifications", "Grant Permission", "Conceder permiso"))
                }
            }
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "إذن عدم الإزعاج (الوضع الصامت)", "Accès Ne pas déranger (DND)", "DND Policy Access", "Acceso No Molestar"),
                ok = hasDnd,
                statusText = if (hasDnd) pickLang(lang, "مفعّل", "Accordé", "Granted", "Concedido") else pickLang(lang, "غير ممنوح", "Non accordé", "Not Granted", "No concedido")
            )
            if (!hasDnd) {
                OutlinedButton(onClick = { context.startActivity(PrayerQuietModeManager.openPolicyAccessSettings(context)) }) {
                    Text(pickLang(lang, "فتح إعدادات عدم الإزعاج", "Ouvrir paramètres DND", "Open DND Settings", "Abrir ajustes No Molestar"))
                }
            }
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "حالة التنبيهات العامة", "Alertes globales", "Master Notifications", "Notificaciones generales"),
                ok = !settings.muteAllNotifications,
                statusText = if (settings.muteAllNotifications) pickLang(lang, "معطّلة", "Désactivées", "Muted", "Silenciadas") else pickLang(lang, "نشطة", "Actives", "Active", "Activas")
            )
            if (settings.muteAllNotifications) {
                OutlinedButton(onClick = { viewModel.setMuteAllNotifications(false) }) {
                    Icon(Icons.Filled.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(pickLang(lang, "إعادة تفعيل التنبيهات", "Réactiver les alertes", "Re-enable Notifications", "Reactivar alertas"))
                }
            }
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "الإشعار الدائم قبل الصلاة", "Notification compte à rebours", "Persistent prayer countdown", "Notificación permanente"),
                ok = settings.persistentPrayerNotifEnabled && hasNotifPerm && !settings.muteAllNotifications && !settings.silentMode,
                statusText = if (settings.persistentPrayerNotifEnabled && hasNotifPerm && !settings.muteAllNotifications && !settings.silentMode) {
                    pickLang(lang, "نشط", "Actif", "Active", "Activo")
                } else {
                    pickLang(lang, "متوقف", "Inactif", "Inactive", "Inactivo")
                }
            )
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "المنطقة الزمنية للجهاز", "Fuseau horaire", "Device Timezone", "Zona horaria"),
                ok = true,
                statusText = if (lang == AppLanguage.AR) {
                    formatLocalizedDigits("توقيت النظام ($tzOffsetHours)", arabicDigits)
                } else {
                    formatLocalizedDigits(TimeZone.getDefault().id, arabicDigits)
                }
            )
        }

        val compat = remember { com.example.util.AndroidCompatHelper.computeCompatProfile() }
        val batteryUnrestricted = remember(context) { com.example.util.AndroidCompatHelper.isIgnoringBatteryOptimizations(context) }
        SettingsCard(
            title = pickLang(
                lang,
                "توافق أندرويد (8.0 إلى أحدث إصدار)",
                "Compatibilité Android (8.0 à récent)",
                "Android Compatibility (8.0 to latest)",
                "Compatibilidad Android (8.0 a reciente)"
            )
        ) {
            DiagnosticRow(
                label = pickLang(lang, "إصدار النظام المكتشف", "Version Android détectée", "Detected Android version", "Versión Android detectada"),
                ok = compat.isSupportedRange,
                statusText = formatLocalizedDigits(
                    com.example.util.AndroidCompatHelper.compatBadgeLabel(lang, compat.sdkInt),
                    arabicDigits
                )
            )
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "النطاق المدعوم بالكامل", "Plage prise en charge", "Full supported range", "Rango compatible"),
                ok = true,
                statusText = formatLocalizedDigits(
                    pickLang(lang, "أندرويد 8.0+ ← 16+", "Android 8.0+ → 16+", "Android 8.0+ → 16+", "Android 8.0+ → 16+"),
                    arabicDigits
                )
            )
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "قنوات الإشعارات وتثبيت الودجات", "Canaux d'alerte & widgets épinglés", "Notification channels & widget pinning", "Canales de avisos y widgets"),
                ok = compat.notificationChannelsSupported,
                statusText = if (compat.notificationChannelsSupported) {
                    pickLang(lang, "مفعّل", "Disponible", "Active", "Activo")
                } else {
                    pickLang(lang, "وضع التوافق", "Mode compatible", "Legacy mode", "Modo clásico")
                }
            )
            HorizontalDivider()
            DiagnosticRow(
                label = pickLang(lang, "استقرار التنبيهات في الخلفية", "Stabilité batterie (Adhan)", "Background battery mode", "Batería en segundo plano"),
                ok = batteryUnrestricted,
                statusText = if (batteryUnrestricted) {
                    pickLang(lang, "مثالي", "Optimal", "Optimal", "Óptimo")
                } else {
                    pickLang(lang, "مقيّد جزئيًا", "Optimisé par le système", "System-optimized", "Optimizado")
                }
            )
            OutlinedButton(
                onClick = { com.example.util.AndroidCompatHelper.openAppNotificationSettings(context) },
                modifier = Modifier.fillMaxWidth().testTag("diag_open_notif_settings_btn")
            ) {
                Text(
                    pickLang(
                        lang,
                        "فتح إعدادات إشعارات التطبيق بالنظام",
                        "Ouvrir les réglages notifications système",
                        "Open system notification settings",
                        "Abrir ajustes de notificaciones del sistema"
                    )
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    viewModel.refreshWidgetsNow()
                    viewModel.showMessage(
                        formatLocalizedDigits(
                            pickLang(lang, "تم تحديث جميع الودجات (10)", "Les 10 widgets ont été actualisés", "All 10 widgets refreshed", "Los 10 widgets actualizados"),
                            arabicDigits
                        )
                    )
                },
                modifier = Modifier.weight(1f).testTag("diag_refresh_widgets_btn")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(pickLang(lang, "تحديث الودجات", "Actualiser Widgets", "Refresh Widgets", "Actualizar widgets"))
            }
            OutlinedButton(onClick = onOpenWidgets, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(pickLang(lang, "معرض الودجات", "Galerie Widgets", "Widget Gallery", "Galería widgets"))
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, ok: Boolean, statusText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = if (ok) Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun SettingsCategoryHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFD4A024),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun SettingsHubRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFD4A024), modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = Color(0xFFD4A024)
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
