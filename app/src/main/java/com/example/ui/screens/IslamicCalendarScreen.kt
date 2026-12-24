package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserSettings
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.LocalStrings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale

private data class IslamicCalendarEvent(
    val id: String,
    val titleFr: String,
    val titleAr: String,
    val hijriLabel: String,
    val category: String,
    val description: String,
    val reference: String,
)

private val islamicKeyEvents = listOf(
    IslamicCalendarEvent("muharram_1", "Nouvel An Hégirien", "رأس السنة الهجرية", "1 Mouharram", "Repère", "Début de l'année lunaire islamique (réf. Hégire).", "Calendrier hégirien"),
    IslamicCalendarEvent("ashura", "Jour d'Achoura (jeûne recommandé)", "يوم عاشوراء", "10 Mouharram", "Jeûne", "Jeûne recommandé (avec le 9 Mouharram pour se distinguer).", "Sahih Muslim 1134 / 1162"),
    IslamicCalendarEvent("ramadan", "Début du mois de Ramadan", "بداية شهر رمضان", "1 Ramadan", "Obligation", "Jeûne obligatoire du mois béni (dépend de l'observation lunaire locale).", "Coran 2:183-185"),
    IslamicCalendarEvent("laylat_qadr", "Dix dernières nuits (Laylat al-Qadr)", "العشر الأواخر وليلة القدر", "21-29 Ramadan", "Mérite", "À rechercher dans les nuits impaires des dix dernières nuits.", "Sahih Al-Bukhari 2017"),
    IslamicCalendarEvent("eid_fitr", "Aïd al-Fitr", "عيد الفطر", "1 Chawwal", "Fête", "Fête de la rupture du jeûne ; jeûne interdit ce jour.", "Sahih Al-Bukhari 1991"),
    IslamicCalendarEvent("shawwal_6", "Six jours de Chawwal", "ست من شوال", "2-30 Chawwal", "Jeûne", "Jeûne surérogatoire recommandé après l'Aïd al-Fitr.", "Sahih Muslim 1164"),
    IslamicCalendarEvent("arafat", "Jour d'Arafat", "يوم عرفة", "9 Dhou al-Hijja", "Jeûne", "Jeûne fortement recommandé pour les non-pèlerins.", "Sahih Muslim 1162"),
    IslamicCalendarEvent("eid_adha", "Aïd al-Adha", "عيد الأضحى", "10 Dhou al-Hijja", "Fête", "Fête du sacrifice (et jours de Tachriq 11-13 Dhou al-Hijja).", "Sahih Muslim 1141"),
    IslamicCalendarEvent("white_days", "Jours blancs (Ayyam al-Bid)", "الأيام البيض", "13, 14 et 15 / mois", "Jeûne", "Trois jours de jeûne recommandés chaque mois lunaire.", "Sahih Al-Bukhari 1981"),
    IslamicCalendarEvent("mon_thu", "Lundis et Jeudis", "الإثنين والخميس", "Chaque semaine", "Jeûne", "Jeûne surérogatoire pratiqué par le Prophète ﷺ.", "Jami' at-Tirmidhi 747"),
)

@Composable
fun IslamicCalendarScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val context = LocalContext.current
    var viewMode by remember { mutableIntStateOf(0) } // 0=Événements, 1=30 jours, 2=Jeûnes

    val calAdjusted = remember(settings.hijriOffsetDays) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
    }
    val hijriRaw = remember { PrayerTimeCalculator.gregorianToHijri() }
    val hijriAdjusted = remember(settings.hijriOffsetDays) { PrayerTimeCalculator.gregorianToHijri(calAdjusted) }
    val gregFormatted = remember(settings.language) {
        DateFormat.getDateInstance(DateFormat.FULL, Locale.forLanguageTag(settings.language.code)).format(Calendar.getInstance().time)
    }

    val isWhiteDay = hijriAdjusted.day in 13..15
    val dayOfWeek = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) }
    val isMonOrThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
    val next30Days = remember(settings.hijriOffsetDays, settings.language) {
        val df = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag(settings.language.code))
        (0..29).map { offset ->
            val g = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset) }
            val hCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset + settings.hijriOffsetDays) }
            val h = PrayerTimeCalculator.gregorianToHijri(hCal)
            val dow = g.get(Calendar.DAY_OF_WEEK)
            Triple(df.format(g.time), h, dow)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calendar_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                    Text(s.hijriCalendar, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = {
                    val exportText = buildString {
                        appendLine("Calendrier Hégirien — BISMILLAH")
                        appendLine("Aujourd'hui (ajusté ${settings.hijriOffsetDays} j) : ${hijriAdjusted.format(settings.language.code)}")
                        appendLine("Note : dates estimées par calcul tabulaire ; confirmez selon l'observation lunaire locale.")
                        appendLine()
                        islamicKeyEvents.forEach { ev ->
                            appendLine("• ${ev.titleFr} (${ev.hijriLabel}) — ${ev.reference}")
                        }
                    }
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, exportText)
                    }
                    context.startActivity(Intent.createChooser(share, "Exporter les événements"))
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "Exporter")
                }
            }
        }

        // Hero Date Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        Text(
                            text = hijriAdjusted.format(settings.language.code),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = gregFormatted.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                    if (isWhiteDay || isMonOrThu) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = when {
                                    isWhiteDay && isMonOrThu -> "Aujourd'hui : Jour blanc + Lundi/Jeudi (jeûne recommandé)"
                                    isWhiteDay -> "Aujourd'hui : Jour blanc (${hijriAdjusted.day}e jour lunaire)"
                                    else -> "Aujourd'hui : Lundi/Jeudi (jeûne recommandé)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Manual lunar observation correction card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Correction manuelle (observation lunaire)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            "Date calculée (tabulaire) : ${hijriRaw.format(settings.language.code)}. Ajustez ci-dessous si l'annonce officielle locale (ex. Ministère des Habous) diffère.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.setHijriOffsetDays(settings.hijriOffsetDays - 1) },
                            enabled = settings.hijriOffsetDays > -2,
                            modifier = Modifier.testTag("hijri_offset_minus")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Retirer 1 jour", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("-1 j")
                        }
                        Text(
                            text = if (settings.hijriOffsetDays == 0) "0 jour" else "${if (settings.hijriOffsetDays > 0) "+" else ""}${settings.hijriOffsetDays} j",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = { viewModel.setHijriOffsetDays(settings.hijriOffsetDays + 1) },
                            enabled = settings.hijriOffsetDays < 2,
                            modifier = Modifier.testTag("hijri_offset_plus")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Ajouter 1 jour", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+1 j")
                        }
                    }
                }
            }
        }

        // Configurable Islamic calendar & fasting reminders
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Rappels des dates islamiques",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Les dates liées à la nouvelle lune (Ramadan, Aïd, Arafat) sont marquées comme estimées jusqu'à confirmation officielle locale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CalendarToggleRow("Début du Ramadan (obs. lunaire)", settings.eventRemindRamadan) {
                        viewModel.setEventReminders(ramadan = it)
                    }
                    CalendarToggleRow("Suhur & Iftar (pendant Ramadan)", settings.eventRemindSuhurIftar) {
                        viewModel.setEventReminders(suhurIftar = it)
                    }
                    CalendarToggleRow("Aïd al-Fitr & Aïd al-Adha (obs. lunaire)", settings.eventRemindEid) {
                        viewModel.setEventReminders(eid = it)
                    }
                    CalendarToggleRow("Arafat & Achoura", settings.eventRemindArafatAshura) {
                        viewModel.setEventReminders(arafatAshura = it)
                    }
                    CalendarToggleRow("Jours blancs & Lundis/Jeudis", settings.eventRemindFastingDays) {
                        viewModel.setEventReminders(fastingDays = it)
                    }
                }
            }
        }

        // View Mode Selector
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Événements", "30 jours", "Jeûnes").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = viewMode == idx,
                        onClick = { viewMode = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("calendar_mode_$idx")
                    )
                }
            }
        }

        when (viewMode) {
            1 -> {
                item {
                    Text(
                        "Prochains 30 jours (estimations tabulaires — à confirmer par observation lunaire locale)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(next30Days.indices.toList(), key = { it }) { i ->
                    val (gregStr, hDate, dow) = next30Days[i]
                    val white = hDate.day in 13..15
                    val monThu = dow == Calendar.MONDAY || dow == Calendar.THURSDAY
                    val fri = dow == Calendar.FRIDAY
                    val badge = when {
                        fri -> "Jumu'ah"
                        white && monThu -> "Jour blanc + L/J"
                        white -> "Jour blanc"
                        monThu -> "Jeûne Sunna"
                        else -> ""
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (i == 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(if (i == 0) 1.dp else 0.5.dp, if (i == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hDate.format(settings.language.code), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(gregStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (badge.isNotEmpty()) ProvenancePill(text = badge)
                        }
                    }
                }
            }
            2 -> {
                items(islamicKeyEvents.filter { it.category == "Jeûne" || it.category == "Obligation" || it.category == "Mérite" }, key = { it.id }) { ev ->
                    CalendarEventCard(ev)
                }
            }
            else -> {
                items(islamicKeyEvents, key = { it.id }) { ev ->
                    CalendarEventCard(ev)
                }
            }
        }
    }
}

@Composable
private fun CalendarEventCard(ev: IslamicCalendarEvent) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ev.titleFr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(ev.titleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                ProvenancePill(text = ev.hijriLabel)
            }
            Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${ev.category} · ${ev.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun CalendarToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
