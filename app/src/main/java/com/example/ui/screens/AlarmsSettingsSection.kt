package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.CustomAlarmEntry
import com.example.domain.CustomAlarmsCodec
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.service.PrayerAlarmScheduler
import java.util.Calendar

private data class DayOption(val calendarDay: Int, val ar: String, val fr: String, val en: String, val es: String) {
    fun shortLabel(lang: AppLanguage): String = pickLang(lang, ar, fr, en, es)
}

private val WeekDaysOrdered = listOf(
    DayOption(Calendar.MONDAY, "إث", "L", "M", "L"),
    DayOption(Calendar.TUESDAY, "ثل", "M", "T", "M"),
    DayOption(Calendar.WEDNESDAY, "أر", "M", "W", "X"),
    DayOption(Calendar.THURSDAY, "خم", "J", "T", "J"),
    DayOption(Calendar.FRIDAY, "جم", "V", "F", "V"),
    DayOption(Calendar.SATURDAY, "سب", "S", "S", "S"),
    DayOption(Calendar.SUNDAY, "أح", "D", "S", "D"),
)

private fun soundModeLabel(mode: String, lang: AppLanguage): String = when (mode) {
    "alarm" -> pickLang(lang, "منبّه", "Alarme", "Alarm", "Alarma")
    "silent" -> pickLang(lang, "صامت", "Silencieux", "Silent", "Silencio")
    else -> pickLang(lang, "تنبيه", "Notification", "Default", "Aviso")
}

/**
 * Phase 5: Complete Smart & Personal Alarms section with honest closed-app status banner,
 * city-aware Fajr/Last-Third/Mon-Thu fasting/Friday Al-Kahf alarms, and custom alarm CRUD.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmsSettingsSection(
    settings: UserSettings,
    onUpdateSmartAlarm: (
        useExactAlarms: Boolean?,
        fajrWakeEnabled: Boolean?,
        fajrWakeMinBefore: Int?,
        lastThirdEnabled: Boolean?,
        lastThirdOffsetMin: Int?,
        fastingMonThuEnabled: Boolean?,
        fridayKahfEnabled: Boolean?,
        soundMode: String?,
    ) -> Unit,
    onUpsertCustomAlarm: (CustomAlarmEntry) -> Unit,
    onToggleCustomAlarm: (String, Boolean) -> Unit,
    onDeleteCustomAlarm: (String) -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { convertDigits(it, arabicDigits) }
    val exactGranted = remember { PrayerAlarmScheduler.canScheduleExactAlarms(context) }

    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customLat, settings.customLng, settings.customTimeZoneId,
    ) { WorldRegionsCatalog.resolveActiveLocation(settings) }

    val todayTimes = remember(
        activeLoc,
        settings.calculationMethodId,
        settings.asrJuristic,
        settings.highLatitudeRule,
        settings.fajrOffsetMin,
        settings.dhuhrOffsetMin,
        settings.asrOffsetMin,
        settings.maghribOffsetMin,
        settings.ishaOffsetMin,
    ) {
        PrayerTimeCalculator.calculate(
            latitude = activeLoc.latitude,
            longitude = activeLoc.longitude,
            timeZoneId = activeLoc.timeZoneId,
            method = PrayerMethod.fromId(settings.calculationMethodId),
            fajrOffsetMin = settings.fajrOffsetMin,
            dhuhrOffsetMin = settings.dhuhrOffsetMin,
            asrOffsetMin = settings.asrOffsetMin,
            maghribOffsetMin = settings.maghribOffsetMin,
            ishaOffsetMin = settings.ishaOffsetMin,
            asrJuristic = AsrJuristic.fromId(settings.asrJuristic),
            highLatitudeRule = HighLatitudeRule.fromId(settings.highLatitudeRule),
        )
    }
    val lastThirdLabel = remember(todayTimes, settings.use24HourFormat, lang) {
        todayTimes.formatTimeLocalized(todayTimes.lastThirdOfNightMillis(), settings.use24HourFormat, lang.code)
    }
    val customAlarms = remember(settings.customAlarmsJson) {
        CustomAlarmsCodec.decode(settings.customAlarmsJson)
    }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Closed-app exact alarm capability status banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = if (exactGranted && settings.useExactAlarms)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(
                0.9.dp,
                if (exactGranted && settings.useExactAlarms)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            ),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = if (exactGranted && settings.useExactAlarms) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (exactGranted && settings.useExactAlarms) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = if (exactGranted && settings.useExactAlarms) {
                            pickLang(lang, "المنبّهات الدقيقة مفعّلة (التطبيق مغلق)", "Alarmes exactes actives (app fermée)", "Exact alarms active (closed app)", "Alarmas exactas activas")
                        } else {
                            pickLang(lang, "الوضع القياسي (قد تتأخر بضع دقائق)", "Mode standard (délai possible en veille)", "Standard mode (possible Doze delay)", "Modo estándar")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (exactGranted && settings.useExactAlarms) {
                        pickLang(
                            lang,
                            "تعمل المنبّهات حتى عند إغلاق التطبيق أو قفل الشاشة، وتُعاد جدولتها تلقائياً بعد إعادة تشغيل الهاتف أو تغيير المدينة. الإيقاف القسري من النظام يوقفها حتى تفتح التطبيق.",
                            "Les alarmes sonnent même application fermée et écran éteint, et se reprogramment après redémarrage ou changement de ville. Un « forcer l'arrêt » les suspend jusqu'à la réouverture.",
                            "Alarms fire even when the app is closed or screen is off, and reschedule after reboot or city change. Force-stopping suspends alarms until reopened.",
                            "Las alarmas suenan con la app cerrada y se reprograman tras reiniciar o cambiar de ciudad."
                        )
                    } else {
                        pickLang(
                            lang,
                            "دون إذن المنبّه الدقيق، يستخدم النظام جدولة قياسية قد تتأخر بضع دقائق أثناء وضع توفير الطاقة.",
                            "Sans l'autorisation « Alarmes exactes » sur Android 12+, le système applique un repli standard qui peut décaler l'alarme de quelques minutes en veille.",
                            "Without Exact Alarms permission on Android 12+, Android uses standard fallback scheduling that may delay alarms briefly in Doze mode.",
                            "Sin permiso de alarmas exactas, Android puede retrasar unos minutos la alarma."
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        pickLang(lang, "استخدام المنبّه الدقيق", "Activer les alarmes exactes", "Prefer exact alarms", "Usar alarmas exactas"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                    Switch(
                        checked = settings.useExactAlarms,
                        onCheckedChange = { onUpdateSmartAlarm(it, null, null, null, null, null, null, null) },
                        modifier = Modifier.testTag("alarms_exact_toggle"),
                    )
                }
                if (!exactGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = "package:${context.packageName}".toUri()
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("alarms_request_exact_btn"),
                    ) {
                        Text(pickLang(lang, "فتح إذن المنبّهات الدقيقة", "Autoriser les alarmes exactes", "Grant exact alarm permission", "Permitir alarmas exactas"))
                    }
                }
            }
        }

        // 2. Smart Alarms Card (city-aware & automatically recalculated)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            pickLang(lang, "المنبّهات الذكية", "Alarmes intelligentes", "Smart Alarms", "Alarmas inteligentes"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            pickLang(lang, "تُعاد حسابها تلقائياً عند تغيير المدينة", "Recalculées automatiquement si la ville change", "Auto-recalculated when city changes", "Se recalculan al cambiar de ciudad"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Fajr wake
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        pickLang(lang, "الاستيقاظ قبل الفجر", "Réveil avant le Fajr", "Wake before Fajr", "Despertar antes del Fajr"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Switch(
                        checked = settings.smartFajrWakeEnabled,
                        onCheckedChange = { onUpdateSmartAlarm(null, it, null, null, null, null, null, null) },
                        modifier = Modifier.testTag("alarm_smart_fajr_toggle"),
                    )
                }
                if (settings.smartFajrWakeEnabled) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 20, 30, 45, 60).forEach { min ->
                            FilterChip(
                                selected = settings.smartFajrWakeMinutesBefore == min,
                                onClick = { onUpdateSmartAlarm(null, null, min, null, null, null, null, null) },
                                label = { Text(fmt(pickLang(lang, "$min د قبل", "$min min avant", "$min m before", "$min m antes"))) },
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Last third of night
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            pickLang(lang, "الثلث الأخير من الليل", "Dernier tiers de la nuit", "Last third of the night", "Último tercio de la noche"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            fmt(pickLang(lang, "الليلة عند $lastThirdLabel", "Cette nuit à $lastThirdLabel", "Tonight at $lastThirdLabel", "Esta noche a las $lastThirdLabel")),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Switch(
                        checked = settings.smartLastThirdWakeEnabled,
                        onCheckedChange = { onUpdateSmartAlarm(null, null, null, it, null, null, null, null) },
                        modifier = Modifier.testTag("alarm_smart_last_third_toggle"),
                    )
                }

                HorizontalDivider()

                // Mon / Thu Fasting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            pickLang(lang, "صيام الإثنين والخميس", "Jeûne du lundi et du jeudi", "Monday & Thursday fasting", "Ayuno lunes y jueves"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            fmt(pickLang(lang, "تذكير المساء السابق على 20:00", "Rappel la veille à 20:00 (Tirmidhi 747)", "Evening before at 20:00 (Tirmidhi 747)", "Víspera a las 20:00")),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.smartFastingMonThuEnabled,
                        onCheckedChange = { onUpdateSmartAlarm(null, null, null, null, null, it, null, null) },
                        modifier = Modifier.testTag("alarm_smart_fasting_toggle"),
                    )
                }

                HorizontalDivider()

                // Friday Surah Al-Kahf
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            pickLang(lang, "سورة الكهف يوم الجمعة", "Sourate Al-Kahf le vendredi", "Friday Surah Al-Kahf", "Sura Al-Kahf viernes"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            fmt(pickLang(lang, "كل جمعة على 10:00", "Chaque vendredi à 10:00", "Every Friday at 10:00", "Cada viernes a las 10:00")),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.smartFridayKahfEnabled,
                        onCheckedChange = { onUpdateSmartAlarm(null, null, null, null, null, null, it, null) },
                        modifier = Modifier.testTag("alarm_smart_kahf_toggle"),
                    )
                }

                HorizontalDivider()

                // Sound mode selector
                Text(
                    pickLang(lang, "صوت المنبّهات الذكية", "Son des alarmes intelligentes", "Smart alarm sound", "Sonido de alarmas"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("alarm", "default", "silent").forEach { mode ->
                        FilterChip(
                            selected = settings.smartAlarmSoundMode == mode,
                            onClick = { onUpdateSmartAlarm(null, null, null, null, null, null, null, mode) },
                            label = { Text(soundModeLabel(mode, lang)) },
                            modifier = Modifier.testTag("alarm_smart_sound_$mode"),
                        )
                    }
                }
            }
        }

        // 3. Personal Custom Alarms Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        pickLang(lang, "المنبّهات الشخصية", "Alarmes personnelles", "Personal Alarms", "Alarmas personales"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("alarms_add_custom_btn"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(pickLang(lang, "إضافة", "Ajouter", "Add", "Añadir"))
                    }
                }

                if (customAlarms.isEmpty()) {
                    Text(
                        pickLang(lang, "لا توجد منبّهات شخصية بعد.", "Aucune alarme personnelle enregistrée.", "No personal alarms yet.", "Sin alarmas personales."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    customAlarms.forEach { alarm ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fmt(alarm.formattedTime(settings.use24HourFormat)),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (alarm.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    val daysText = if (alarm.daysOfWeek.isEmpty()) {
                                        pickLang(lang, "يومياً", "Tous les jours", "Every day", "Todos los días")
                                    } else {
                                        WeekDaysOrdered.filter { it.calendarDay in alarm.daysOfWeek }.joinToString(" ") { it.shortLabel(lang) }
                                    }
                                    val desc = listOfNotNull(
                                        alarm.label.takeIf { it.isNotBlank() },
                                        daysText,
                                        soundModeLabel(alarm.soundMode, lang),
                                    ).joinToString(" · ")
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (alarm.soundMode == "silent") {
                                    Icon(
                                        Icons.Filled.NotificationsOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp).padding(end = 4.dp),
                                    )
                                }
                                Switch(
                                    checked = alarm.enabled,
                                    onCheckedChange = { onToggleCustomAlarm(alarm.id, it) },
                                    modifier = Modifier.testTag("custom_alarm_toggle_${alarm.id}"),
                                )
                                IconButton(
                                    onClick = { onDeleteCustomAlarm(alarm.id) },
                                    modifier = Modifier.testTag("custom_alarm_delete_${alarm.id}"),
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCustomAlarmDialog(
            lang = lang,
            useArabicIndic = arabicDigits,
            onDismiss = { showAddDialog = false },
            onSave = { entry ->
                onUpsertCustomAlarm(entry)
                showAddDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCustomAlarmDialog(
    lang: AppLanguage,
    useArabicIndic: Boolean,
    onDismiss: () -> Unit,
    onSave: (CustomAlarmEntry) -> Unit,
) {
    var label by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(6) }
    var minute by remember { mutableIntStateOf(0) }
    var selectedDays by remember { mutableStateOf(setOf<Int>()) }
    var soundMode by remember { mutableStateOf("alarm") }
    var vibrate by remember { mutableStateOf(true) }
    val fmt: (String) -> String = { convertDigits(it, useArabicIndic) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(pickLang(lang, "منبّه شخصي جديد", "Nouvelle alarme", "New personal alarm", "Nueva alarma"))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(60) },
                    label = { Text(pickLang(lang, "الاسم (مثال: ورد الفجر)", "Nom (ex. Lecture)", "Label", "Nombre")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_alarm_label_input"),
                )

                // Hour / Minute Steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(pickLang(lang, "الساعة", "Heure", "Hour", "Hora"), style = MaterialTheme.typography.labelSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { hour = (hour + 23) % 24 }) { Icon(Icons.Filled.Remove, contentDescription = null) }
                            Text(fmt("%02d".format(hour)), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { hour = (hour + 1) % 24 }) { Icon(Icons.Filled.Add, contentDescription = null) }
                        }
                    }
                    Text(":", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(pickLang(lang, "الدقيقة", "Minute", "Minute", "Min"), style = MaterialTheme.typography.labelSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { minute = (minute + 55) % 60 }) { Icon(Icons.Filled.Remove, contentDescription = null) }
                            Text(fmt("%02d".format(minute)), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { minute = (minute + 5) % 60 }) { Icon(Icons.Filled.Add, contentDescription = null) }
                        }
                    }
                }

                Text(
                    pickLang(lang, "الأيام (فارغ = يومياً)", "Jours (vide = tous les jours)", "Days (empty = daily)", "Días (vacío = diario)"),
                    style = MaterialTheme.typography.labelSmall,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    WeekDaysOrdered.forEach { d ->
                        val active = d.calendarDay in selectedDays
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(0.7.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable {
                                    selectedDays = if (active) selectedDays - d.calendarDay else selectedDays + d.calendarDay
                                },
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = d.shortLabel(lang),
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("alarm", "default", "silent").forEach { mode ->
                        FilterChip(
                            selected = soundMode == mode,
                            onClick = { soundMode = mode },
                            label = { Text(soundModeLabel(mode, lang)) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(pickLang(lang, "الاهتزاز", "Vibration", "Vibrate", "Vibrar"), style = MaterialTheme.typography.bodySmall)
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        CustomAlarmEntry(
                            label = label.trim(),
                            hour = hour,
                            minute = minute,
                            daysOfWeek = selectedDays,
                            soundMode = soundMode,
                            vibrate = vibrate,
                            enabled = true,
                        )
                    )
                },
                modifier = Modifier.testTag("custom_alarm_save_btn"),
            ) {
                Text(pickLang(lang, "حفظ", "Enregistrer", "Save", "Guardar"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
            }
        },
    )
}
