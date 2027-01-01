package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.catalog.AdhanAudioLicenseStatus
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.MuezzinCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.formatLocalized
import com.example.i18n.pickLang
import com.example.service.AdhanAudioPlayer
import com.example.service.PrayerAlarmScheduler
import com.example.ui.RafiqViewModel
import com.example.util.AndroidCompatHelper
import com.example.util.MonthlyCalendarMeta
import com.example.util.MonthlyPrayerExporter
import com.example.util.MonthlyPrayerRow

private val Lot5GoldAccent = Color(0xFFD4A024)
private val Lot5OkGreen = Color(0xFF16A34A)
private val Lot5WarnAmber = Color(0xFFD97706)

/**
 * LOT 5 — Monthly timetable metadata banner + view mode toggle (Grid / Table) + Share & PDF export.
 */
@Composable
fun MonthlyMetaAndActionsCard(
    meta: MonthlyCalendarMeta,
    rows: List<MonthlyPrayerRow>,
    lang: AppLanguage,
    showFullTable: Boolean,
    onToggleTable: (Boolean) -> Unit,
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_meta_actions_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "${meta.cityLabel} · ${meta.countryLabel} (${meta.timeZoneId})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${meta.methodLabel} · ${meta.asrLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${meta.highLatLabel} · ${meta.prayerOffsetsLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = meta.hijriOffsetLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Lot5GoldAccent,
                fontWeight = FontWeight.SemiBold,
            )

            HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)

            // Grid vs Full monthly table toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !showFullTable,
                    onClick = { onToggleTable(false) },
                    label = {
                        Text(
                            pickLang(lang, "شبكة", "Grille", "Grid", "Cuadrícula"),
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.CalendarViewMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("monthly_view_grid_chip"),
                )
                FilterChip(
                    selected = showFullTable,
                    onClick = { onToggleTable(true) },
                    label = {
                        Text(
                            pickLang(lang, "الجدول الكامل", "Tableau complet", "Full Table", "Tabla completa"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.TableRows, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("monthly_view_table_chip"),
                )
            }

            // Share text & Export PDF actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val txt = MonthlyPrayerExporter.formatMonthlyShareText(meta, rows, lang)
                        MonthlyPrayerExporter.shareMonthlyText(
                            context = context,
                            text = txt,
                            chooserTitle = pickLang(lang, "مشاركة الحصة الشهرية", "Partager le calendrier", "Share monthly timetable", "Compartir calendario"),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("monthly_share_text_btn"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = {
                        val res = MonthlyPrayerExporter.exportMonthlyPdf(context, meta, rows, lang)
                        res.onSuccess { uri ->
                            MonthlyPrayerExporter.shareMonthlyPdf(
                                context = context,
                                pdfUri = uri,
                                chooserTitle = pickLang(lang, "تصدير ملف الحصة الشهرية", "Exporter le PDF mensuel", "Export monthly PDF", "Exportar PDF mensual"),
                            )
                        }.onFailure {
                            Toast.makeText(
                                context,
                                pickLang(lang, "تعذر إنشاء الملف الآن.", "Impossible de générer le PDF.", "Could not generate PDF.", "No se pudo generar el PDF."),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("monthly_export_pdf_btn"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        pickLang(lang, "تصدير وثيقة", "Export PDF", "Export PDF", "Exportar PDF"),
                        maxLines = 1,
                    )
                }
            }

            Text(
                text = meta.offlineNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * LOT 5 — Full offline monthly prayer timetable (all days of selected month, dual dates, 6 times).
 */
@Composable
fun MonthlyFullTimetableCard(
    rows: List<MonthlyPrayerRow>,
    lang: AppLanguage,
    onSelectRow: (MonthlyPrayerRow) -> Unit,
) {
    val s = LocalStrings.current
    val hScroll = rememberScrollState()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_full_table_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .horizontalScroll(hScroll)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Header row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TableCell(pickLang(lang, "ميلادي", "Grég.", "Greg.", "Greg."), 56.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(pickLang(lang, "هجري", "Hég.", "Hijri", "Hég."), 50.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(prayerLabelShort(PrayerName.FAJR, s), 58.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(prayerLabelShort(PrayerName.SUNRISE, s), 58.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(prayerLabelShort(PrayerName.DHUHR, s), 58.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(prayerLabelShort(PrayerName.ASR, s), 58.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(prayerLabelShort(PrayerName.MAGHRIB, s), 58.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                    TableCell(prayerLabelShort(PrayerName.ISHA, s), 58.dp, true, MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            rows.forEachIndexed { idx, row ->
                val bgColor = when {
                    row.isToday -> Lot5GoldAccent.copy(alpha = 0.24f)
                    idx % 2 == 1 -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.35f)
                    else -> Color.Transparent
                }
                Surface(
                    modifier = Modifier
                        .heightIn(min = 42.dp)
                        .clickable { onSelectRow(row) },
                    shape = RoundedCornerShape(8.dp),
                    color = bgColor,
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val txtColor = MaterialTheme.colorScheme.onSurface
                        TableCell(row.gregorianShortDate, 56.dp, row.isToday, txtColor)
                        TableCell(row.hijriShortDate, 50.dp, row.isToday, MaterialTheme.colorScheme.onSurfaceVariant)
                        TableCell(row.fajr, 58.dp, row.isToday, txtColor)
                        TableCell(row.sunrise, 58.dp, row.isToday, MaterialTheme.colorScheme.onSurfaceVariant)
                        TableCell(row.dhuhr, 58.dp, row.isToday, txtColor)
                        TableCell(row.asr, 58.dp, row.isToday, txtColor)
                        TableCell(row.maghrib, 58.dp, row.isToday, txtColor)
                        TableCell(row.isha, 58.dp, row.isToday, txtColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    bold: Boolean,
    color: Color,
) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        style = MaterialTheme.typography.labelSmall,
        fontSize = 11.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun prayerLabelShort(prayer: PrayerName, s: com.example.i18n.AppStrings): String = when (prayer) {
    PrayerName.FAJR -> s.fajr
    PrayerName.SUNRISE -> s.sunrise
    PrayerName.DHUHR -> s.dhuhr
    PrayerName.ASR -> s.asr
    PrayerName.MAGHRIB -> s.maghrib
    PrayerName.ISHA -> s.isha
}

/**
 * LOT 5 — Complete Adhan, International Muezzin Catalog, SAF Local Audio Import/Preview,
 * Per-Prayer Alert Mode Matrix (silent / vibrate / full), Morning & Evening Reminders,
 * Honest Post-Adhan Invocation Notice, and Diagnostic Card.
 */
@Composable
fun AdhanAndRemindersPanel(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    useArabicDigits: Boolean,
    onRequestNotifPermission: () -> Unit,
) {
    val context = LocalContext.current
    val s = LocalStrings.current
    val lang = settings.language

    var isPreviewPlaying by remember { mutableStateOf(false) }
    var diagRefreshTick by remember { mutableIntStateOf(0) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importCustomAdhanAudio(uri)
            diagRefreshTick++
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            AdhanAudioPlayer.stop()
        }
    }

    val diagnostic = remember(settings, diagRefreshTick) {
        PrayerAlarmScheduler.inspectAdhanDiagnostic(context, settings)
    }

    val afterPrayerVerified = remember {
        IslamicCatalog.adhkar.firstOrNull { it.id == "ap1" }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Master Adhan + Per-Prayer Silent / Vibrate / Full Matrix + Pre-reminder
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("adhan_settings_panel"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        s.adhanNotifications,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = settings.adhanEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                onRequestNotifPermission()
                            } else {
                                viewModel.setAdhanEnabled(enable)
                                diagRefreshTick++
                            }
                        },
                        modifier = Modifier.testTag("adhan_master_switch"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(s.fajrSpecialSound, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.fajrAdhanSpecial,
                        onCheckedChange = { viewModel.setFajrAdhanSpecial(it) },
                    )
                }

                if (settings.adhanEnabled) {
                    HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        pickLang(
                            lang,
                            "وضع التنبيه لكل صلاة:",
                            "Mode d'alerte par prière :",
                            "Alert mode per prayer:",
                            "Modo de alerta por oración:",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    val fivePrayers = listOf(
                        PrayerName.FAJR,
                        PrayerName.DHUHR,
                        PrayerName.ASR,
                        PrayerName.MAGHRIB,
                        PrayerName.ISHA,
                    )
                    fivePrayers.forEach { pName ->
                        val currentMode = settings.adhanModeFor(pName)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                prayerLabelShort(pName, s),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.width(72.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                            ) {
                                listOf(
                                    Triple("silent", Icons.AutoMirrored.Filled.VolumeOff, pickLang(lang, "صامت", "Sil.", "Mute", "Sil.")),
                                    Triple("vibrate", Icons.Filled.Vibration, pickLang(lang, "اهتزاز", "Vib.", "Vib.", "Vib.")),
                                    Triple("full", Icons.AutoMirrored.Filled.VolumeUp, pickLang(lang, "كامل", "Son", "Full", "Son.")),
                                ).forEach { (mode, icon, lbl) ->
                                    FilterChip(
                                        selected = currentMode == mode,
                                        onClick = { viewModel.setPrayerAdhanMode(pName, mode) },
                                        label = { Text(lbl, maxLines = 1, fontSize = 11.sp) },
                                        leadingIcon = {
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("adhan_mode_${pName.name.lowercase()}_$mode"),
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    "${s.preReminder} : ${
                        if (settings.preReminderMinutes == 0) pickLang(lang, "متوقف", "Désactivé", "Off", "Desactivado")
                        else pickLang(
                            lang,
                            "قبل ${settings.preReminderMinutes.formatLocalized(useArabicDigits)} دقيقة",
                            "${settings.preReminderMinutes} min avant",
                            "${settings.preReminderMinutes} min before",
                            "${settings.preReminderMinutes} min antes",
                        )
                    }",
                    style = MaterialTheme.typography.labelLarge,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(0, 5, 10, 15, 30, 45)) { min ->
                        FilterChip(
                            selected = settings.preReminderMinutes == min,
                            onClick = { viewModel.setPreReminderMinutes(min) },
                            label = {
                                Text(
                                    if (min == 0) pickLang(lang, "إيقاف", "Off", "Off", "No")
                                    else "${min.formatLocalized(useArabicDigits)} ${pickLang(lang, "د", "min", "m", "min")}"
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                if (settings.preReminderMinutes > 0) {
                    Slider(
                        value = settings.preReminderMinutes.toFloat(),
                        onValueChange = { viewModel.setPreReminderMinutes(it.toInt()) },
                        valueRange = 1f..120f,
                        modifier = Modifier.testTag("pre_reminder_slider"),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val prePerPrayer = listOf(
                            PrayerName.FAJR to settings.preRemindFajr,
                            PrayerName.DHUHR to settings.preRemindDhuhr,
                            PrayerName.ASR to settings.preRemindAsr,
                            PrayerName.MAGHRIB to settings.preRemindMaghrib,
                            PrayerName.ISHA to settings.preRemindIsha,
                        )
                        items(prePerPrayer, key = { "pre_${it.first.name}" }) { (pName, enabled) ->
                            FilterChip(
                                selected = enabled,
                                onClick = { viewModel.setPrayerPreReminderEnabled(pName, !enabled) },
                                label = { Text(prayerLabelShort(pName, s)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pre_remind_${pName.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Morning & Evening Adhkar reminders wired to AutomationScheduler
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    pickLang(lang, "تذكيرات الأذكار اليومية", "Rappels Adhkar matin & soir", "Morning & Evening Adhkar Reminders", "Recordatorios de Adhkar"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        pickLang(lang, "أذكار الصباح (٠٧:١٥)", "Adhkar du matin (07:15)", "Morning Adhkar (07:15)", "Adhkar de la mañana (07:15)"),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = settings.autoAdhkarMorning,
                        onCheckedChange = { enabled ->
                            if (enabled && !AndroidCompatHelper.hasNotificationPermission(context)) {
                                onRequestNotifPermission()
                            }
                            viewModel.setAutomationEnabled("morning_adhkar", enabled)
                        },
                        modifier = Modifier.testTag("adhan_morning_adhkar_switch"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        pickLang(lang, "أذكار المساء (١٨:٠٠)", "Adhkar du soir (18:00)", "Evening Adhkar (18:00)", "Adhkar de la tarde (18:00)"),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = settings.autoAdhkarEvening,
                        onCheckedChange = { enabled ->
                            if (enabled && !AndroidCompatHelper.hasNotificationPermission(context)) {
                                onRequestNotifPermission()
                            }
                            viewModel.setAutomationEnabled("evening_adhkar", enabled)
                        },
                        modifier = Modifier.testTag("adhan_evening_adhkar_switch"),
                    )
                }

                // Alert test button
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            onRequestNotifPermission()
                        } else {
                            viewModel.testAdhanAlert()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("test_adhan_btn"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.testAdhan)
                }
            }
        }

        // 2. International Muezzin Traditions + Licensed Local Audio Import (SAF) & Preview
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("muezzin_catalog_card"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Lot5GoldAccent)
                    Text(
                        pickLang(lang, "المؤذنون وتقاليد الأذان العالمية", "Muezzins & traditions du monde", "Global Muezzin Traditions", "Muecines y tradiciones mundiales"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    pickLang(
                        lang,
                        "لا يُفرض مؤذن أو بلد واحد. لتجنّب الملفات غير المرخّصة، لا يضم التطبيق تسجيلات مرفقة غير موثقة، ولا يستخدم النطق الآلي بديلًا عن الأذان.",
                        "Aucun pays ni muezzin n'est imposé. Par respect des licences, aucun MP3 non vérifié n'est embarqué et aucune voix de synthèse ne remplace l'Adhan.",
                        "No single country or muezzin is imposed. No unlicensed audio is bundled, and synthetic TTS never replaces the Adhan.",
                        "No se impone ningún país ni muecín. No se incluyen audios sin licencia ni se usa voz sintética para el Adhan.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Import & Preview controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adhan_import_audio_btn"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            pickLang(lang, "استيراد أذان محلي", "Importer audio", "Import audio", "Importar audio"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (isPreviewPlaying) {
                                AdhanAudioPlayer.stop()
                                isPreviewPlaying = false
                            } else {
                                val started = AdhanAudioPlayer.playPreviewOrAlert(
                                    context = context,
                                    customFilePath = settings.customAdhanFilePath,
                                    useAlarmUsage = false,
                                    respectRingerMode = false,
                                    onStarted = { isPreviewPlaying = true },
                                    onFinished = { isPreviewPlaying = false },
                                )
                                if (!started) {
                                    isPreviewPlaying = false
                                    Toast.makeText(
                                        context,
                                        pickLang(lang, "تعذر تشغيل المعاينة على هذا الجهاز.", "Aperçu audio indisponible sur cet appareil.", "Audio preview unavailable on this device.", "Vista previa de audio no disponible."),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adhan_preview_btn"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            if (isPreviewPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isPreviewPlaying) pickLang(lang, "إيقاف", "Arrêter", "Stop", "Detener")
                            else pickLang(lang, "معاينة", "Aperçu", "Preview", "Probar"),
                            maxLines = 1,
                        )
                    }
                }

                if (diagnostic.customAudioAvailable) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Lot5OkGreen.copy(alpha = 0.12f),
                        border = BorderStroke(0.6.dp, Lot5OkGreen.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Lot5OkGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = diagnostic.customAudioName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            IconButton(
                                onClick = {
                                    isPreviewPlaying = false
                                    viewModel.clearCustomAdhanAudio()
                                    diagRefreshTick++
                                },
                                modifier = Modifier.testTag("adhan_clear_audio_btn"),
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = pickLang(lang, "حذف الملف الصوتي", "Supprimer l'audio importé", "Delete imported audio", "Eliminar audio importado"),
                                )
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MuezzinCatalog.entries, key = { it.id }) { entry ->
                        val selected = settings.muezzinId == entry.id
                        val badge = MuezzinCatalog.licenseBadge(entry.licenseStatus, lang)
                        Surface(
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { viewModel.setMuezzin(entry.id) }
                                .testTag("muezzin_${entry.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                            border = BorderStroke(
                                if (selected) 1.4.dp else 0.6.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    entry.regionLabel(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Lot5GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    entry.titleLabel(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (entry.licenseStatus) {
                                        AdhanAudioLicenseStatus.SYSTEM_TONE,
                                        AdhanAudioLicenseStatus.USER_IMPORTED -> Lot5OkGreen
                                        AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT -> Lot5WarnAmber
                                    },
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Honest Post-Adhan Invocation & Verified After-Prayer Remembrance
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("post_adhan_dua_card"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    pickLang(lang, "الدعاء بعد الأذان والذكر بعد الصلاة", "Invocation après l'Adhan & rappel après prière", "Post-Adhan Invocation & After-Prayer Dhikr", "Súplica tras el Adhan y recuerdo"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    pickLang(
                        lang,
                        "الأمانة العلمية: نص دعاء ما بعد الأذان المروي في صحيح البخاري غير مستورد بعد في قاعدة النصوص الموثقة المحلية؛ لذا لا يُكتب من الذاكرة حتى استيراده من مصدر معتمد.",
                        "Honnêteté documentaire : le texte intégral de l'invocation après l'Adhan (Sahih al-Bukhari 614) n'est pas encore importé depuis un corpus local vérifié et n'est donc pas écrit de mémoire.",
                        "Source integrity: the full post-Adhan invocation (Sahih al-Bukhari 614) is not yet imported into the local verified corpus, so it is not recited from memory here.",
                        "Integridad de fuentes: el texto completo de la súplica tras el Adhan (Sahih al-Bukhari 614) aún no está importado en el corpus local verificado.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Lot5WarnAmber,
                )
                if (afterPrayerVerified != null) {
                    HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        pickLang(lang, "ذكر موثق بعد الصلاة:", "Rappel vérifié après la prière :", "Verified after-prayer dhikr:", "Recuerdo verificado tras la oración:"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        afterPrayerVerified.arabic,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                    )
                    if (lang != AppLanguage.AR) {
                        Text(
                            if (lang == AppLanguage.EN) afterPrayerVerified.en else afterPrayerVerified.fr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        afterPrayerVerified.sourceLabel(lang, useArabicDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = Lot5GoldAccent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // 4. Adhan & Notification Diagnostic Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("adhan_diagnostic_card"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        pickLang(lang, "تشخيص الأذان والإشعارات", "Diagnostic Adhan & alertes", "Adhan & Alert Diagnostic", "Diagnóstico de Adhan"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { diagRefreshTick++ }) {
                        Text(pickLang(lang, "تحديث", "Actualiser", "Refresh", "Actualizar"))
                    }
                }

                DiagnosticStatusRow(
                    label = pickLang(lang, "إذن الإشعارات", "Permission notifications", "Notifications permission", "Permiso notificaciones"),
                    ok = diagnostic.postNotificationsGranted,
                    okText = pickLang(lang, "مفعّل", "Accordée", "Granted", "Concedido"),
                    failText = pickLang(lang, "مرفوض", "Refusée", "Denied", "Denegado"),
                )
                DiagnosticStatusRow(
                    label = pickLang(lang, "المنبهات الدقيقة", "Alarmes exactes", "Exact alarms", "Alarmas exactas"),
                    ok = diagnostic.exactAlarmGranted,
                    okText = pickLang(lang, "متاحة", "Disponibles", "Available", "Disponibles"),
                    failText = pickLang(lang, "بديل تقريبي", "Mode approximatif", "Fallback mode", "Modo aproximado"),
                )
                DiagnosticStatusRow(
                    label = pickLang(lang, "تحسين البطارية", "Optimisation batterie", "Battery optimization", "Optimización batería"),
                    ok = diagnostic.ignoringBatteryOptimizations,
                    okText = pickLang(lang, "مستثنى", "Ignorée (optimal)", "Unrestricted", "Sin restricción"),
                    failText = pickLang(lang, "قد يؤخر التنبيه", "Peut retarder", "May delay", "Puede retrasar"),
                )
                DiagnosticStatusRow(
                    label = pickLang(lang, "قنوات الأذان والفجر", "Canaux Adhan / Fajr", "Adhan / Fajr channels", "Canales Adhan / Fajr"),
                    ok = diagnostic.adhanChannelEnabled && diagnostic.fajrChannelEnabled,
                    okText = pickLang(lang, "نشطة", "Actifs", "Active", "Activos"),
                    failText = pickLang(lang, "معطّلة من النظام", "Bloqués", "Blocked", "Bloqueados"),
                )
                DiagnosticStatusRow(
                    label = pickLang(lang, "الوضع الصامت العام", "Sourdine globale", "Global mute", "Silencio global"),
                    ok = !diagnostic.globalMuted,
                    okText = pickLang(lang, "مغلق", "Désactivée", "Off", "No"),
                    failText = pickLang(lang, "مفعّل (لا تنبيهات)", "Activée", "On", "Sí"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { AndroidCompatHelper.openAppNotificationSettings(context) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(),
                    ) {
                        Text(
                            pickLang(lang, "الإشعارات", "Notifications", "Notifications", "Notificaciones"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 12.sp,
                        )
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                pickLang(lang, "الدقة", "Alarmes", "Exactness", "Alarmas"),
                                maxLines = 1,
                                fontSize = 12.sp,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.BatteryAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            pickLang(lang, "البطارية", "Batterie", "Battery", "Batería"),
                            maxLines = 1,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticStatusRow(
    label: String,
    ok: Boolean,
    okText: String,
    failText: String,
) {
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
            Icon(
                imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = if (ok) Lot5OkGreen else Lot5WarnAmber,
                modifier = Modifier.size(18.dp),
            )
            Text(label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = if (ok) okText else failText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (ok) Lot5OkGreen else Lot5WarnAmber,
        )
    }
}
