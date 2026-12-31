package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.RamadanCalculator
import com.example.domain.RamadanDayStatus
import com.example.domain.RamadanDuaItem
import com.example.domain.RamadanMilestoneKind
import com.example.domain.RamadanStateCodec
import com.example.domain.RamadanTrackerState
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.components.SoberGeometricMotifOverlay
import com.example.ui.components.SoberScreenBackdrop
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.text.DecimalFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun RamadanScreen(
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    onSaveState: (RamadanTrackerState) -> Unit,
    onSetSuhurIftarReminder: (Boolean) -> Unit,
    onOpenQuranReader: (surah: Int, ayah: Int) -> Unit,
    onAskFaqih: (String) -> Unit = {},
    initialTab: Int = 0,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }
    val context = LocalContext.current
    val readingVisuals = LocalReadingVisuals.current
    val arabicUiFont = readingVisuals.arabicFontChoice.toFontFamily()
    val goldAccent = Color(0xFFD4AF37)
    val emeraldAccent = Color(0xFF4F9A7B)

    val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(1_000L)

    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters,
    ) { WorldRegionsCatalog.resolveActiveLocation(settings) }

    val moment = remember(prayerTimes, nowMs / 60_000L, activeLoc.timeZoneId, settings.hijriOffsetDays) {
        RamadanCalculator.computeMoment(
            prayerTimes = prayerTimes,
            nowMs = nowMs,
            timeZoneId = activeLoc.timeZoneId,
            hijriOffsetDays = settings.hijriOffsetDays,
        )
    }

    val trackerState = remember(settings.ramadanStateJson, moment.targetRamadanYear) {
        RamadanCalculator.ensureYear(
            RamadanStateCodec.decode(settings.ramadanStateJson),
            moment.targetRamadanYear,
        )
    }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) } // 0=Jour, 1=Suivi, 2=Khatm, 3=10 Nuits & Fitr, 4=Guide complet
    var guideCategory by remember { mutableStateOf("all") }
    var selectedDay by remember(moment.currentRamadanDay) {
        mutableIntStateOf(if (moment.currentRamadanDay in 1..30) moment.currentRamadanDay else 1)
    }
    var selectedNight by remember(moment.currentRamadanDay) {
        mutableIntStateOf(if (moment.currentRamadanDay in 21..30) moment.currentRamadanDay else 27)
    }
    var amountInput by remember(trackerState.zakatFitrAmountPerPerson) {
        mutableStateOf(
            if (trackerState.zakatFitrAmountPerPerson % 1.0 == 0.0) {
                trackerState.zakatFitrAmountPerPerson.toInt().toString()
            } else {
                trackerState.zakatFitrAmountPerPerson.toString()
            }
        )
    }

    val timeFmt = remember(settings.use24HourFormat, activeLoc.timeZoneId) {
        DateFormat.getTimeInstance(DateFormat.SHORT, if (settings.use24HourFormat) Locale.FRANCE else Locale.US).apply {
            timeZone = TimeZone.getTimeZone(activeLoc.timeZoneId)
        }
    }
    val dateFmt = remember(lang, activeLoc.timeZoneId) {
        DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag(lang.code)).apply {
            timeZone = TimeZone.getTimeZone(activeLoc.timeZoneId)
        }
    }

    val countdownSec = ((moment.nextMilestoneMillis - nowMs).coerceAtLeast(0L) / 1_000L)
    val cdH = countdownSec / 3600L
    val cdM = (countdownSec % 3600L) / 60L
    val cdS = countdownSec % 60L
    val countdownLabel = fmt("%02d:%02d:%02d".format(cdH, cdM, cdS))

    val milestoneName = when (moment.nextMilestoneKind) {
        RamadanMilestoneKind.IMSAK -> pickLang(lang, "الإمساك", "Imsak", "Imsak", "Imsak")
        RamadanMilestoneKind.FAJR -> pickLang(lang, "الفجر", "Fajr", "Fajr", "Fajr")
        RamadanMilestoneKind.IFTAR -> pickLang(lang, "الإفطار", "Iftar (Maghrib)", "Iftar (Maghrib)", "Iftar (Magreb)")
        RamadanMilestoneKind.LAST_THIRD -> pickLang(lang, "الثلث الأخير", "Dernier tiers", "Last third", "Último tercio")
    }

    val copyText: (String) -> Unit = { txt ->
        context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText("ramadan_dua", txt))
        Toast.makeText(
            context,
            pickLang(lang, "تم النسخ", "Copié", "Copied", "Copiado"),
            Toast.LENGTH_SHORT
        ).show()
    }

    val shareProgress: () -> Unit = {
        val summary = buildString {
            appendLine(pickLang(lang, "ملخص رمضان ${moment.targetRamadanYear} هـ", "Mon suivi Ramadan ${moment.targetRamadanYear} H", "My Ramadan ${moment.targetRamadanYear} H summary", "Mi seguimiento Ramadán ${moment.targetRamadanYear} H"))
            appendLine("• ${pickLang(lang, "الأيام المصامة", "Jours jeûnés", "Days fasted", "Días ayunados")} : ${trackerState.fastedDays.size}/30")
            appendLine("• ${pickLang(lang, "قضاء متبقٍ", "Jours à rattraper", "Qada' remaining", "Qada' pendiente")} : ${trackerState.missedDays.size}")
            appendLine("• ${pickLang(lang, "ليالي التراويح", "Nuits de Tarawih", "Tarawih nights", "Noches de Tarawih")} : ${trackerState.taraweehDays.size}/30")
            appendLine("• ${pickLang(lang, "ختمة القرآن", "Khatm Coran", "Quran Khatm", "Khatm Corán")} : ${trackerState.khatmJuzDone.size}/30 Juz")
            appendLine("• ${pickLang(lang, "زكاة الفطر", "Zakat al-Fitr", "Zakat al-Fitr", "Zakat al-Fitr")} : ${DecimalFormat("0.##").format(trackerState.totalZakatFitr)} ${trackerState.zakatFitrCurrency} (${if (trackerState.zakatFitrPaid) pickLang(lang, "مؤداة", "versée", "paid", "pagada") else pickLang(lang, "قيد الانتظار", "à verser", "pending", "pendiente")})")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(intent, pickLang(lang, "مشاركة ملخص رمضان", "Partager le suivi Ramadan", "Share Ramadan summary", "Compartir resumen")))
    }

    SoberScreenBackdrop(darkImageRes = R.drawable.img_ramadan_hero, darkAlpha = 0.22f) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("ramadan_back_btn"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"),
                                )
                            }
                            Column {
                                Text(
                                    text = pickLang(lang, "رمضان المبارك", "Module Ramadan", "Ramadan Hub", "Módulo Ramadán"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = activeLoc.locationWithMosqueLabel(lang, arabicDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        IconButton(
                            onClick = shareProgress,
                            modifier = Modifier.testTag("ramadan_share_btn"),
                        ) {
                            Icon(
                                Icons.Filled.Share,
                                contentDescription = pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"),
                                tint = goldAccent,
                            )
                        }
                    }
                }

                // Hero Banner with bespoke Ramadan image
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF0A0D10),
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ramadan_hero),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(0.75f),
                            )
                            SoberGeometricMotifOverlay(
                                color = goldAccent,
                                alpha = 0.14f,
                                showBottomCorner = false,
                                modifier = Modifier.matchParentSize(),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF070A0D).copy(alpha = 0.90f),
                                                Color(0xFF070A0D).copy(alpha = 0.42f),
                                            )
                                        )
                                    )
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = goldAccent.copy(alpha = 0.20f),
                                        border = BorderStroke(0.6.dp, goldAccent.copy(alpha = 0.50f)),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(
                                                Icons.Filled.NightsStay,
                                                contentDescription = null,
                                                tint = goldAccent,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = if (moment.isRamadanNow) {
                                                    fmt(
                                                        pickLang(
                                                            lang,
                                                            "اليوم ${moment.currentRamadanDay} من رمضان ${moment.targetRamadanYear}",
                                                            "Jour ${moment.currentRamadanDay} · Ramadan ${moment.targetRamadanYear} H",
                                                            "Day ${moment.currentRamadanDay} · Ramadan ${moment.targetRamadanYear} H",
                                                            "Día ${moment.currentRamadanDay} · Ramadán ${moment.targetRamadanYear} H",
                                                        )
                                                    )
                                                } else {
                                                    fmt(
                                                        pickLang(
                                                            lang,
                                                            "بعد ${moment.daysUntilRamadan} يومًا (تقديري)",
                                                            "Dans ${moment.daysUntilRamadan} j · Ramadan ${moment.targetRamadanYear} H",
                                                            "In ${moment.daysUntilRamadan} d · Ramadan ${moment.targetRamadanYear} H",
                                                            "En ${moment.daysUntilRamadan} d · Ramadán ${moment.targetRamadanYear} H",
                                                        )
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = goldAccent,
                                            )
                                        }
                                    }
                                    if (moment.isOddNightTonight) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = emeraldAccent.copy(alpha = 0.28f),
                                        ) {
                                            Text(
                                                text = pickLang(lang, "ليلة وتر", "Nuit impaire", "Odd night", "Noche impar"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = RamadanCalculator.formatRemainingUntilRamadan(moment, lang, arabicDigits),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = goldAccent,
                                        modifier = Modifier.testTag("ramadan_remaining_countdown_text"),
                                    )
                                    val seasonProgress = if (moment.isRamadanNow) {
                                        (moment.currentRamadanDay / 30f).coerceIn(0f, 1f)
                                    } else {
                                        RamadanCalculator.countdownToRamadanFraction(moment.daysUntilRamadan)
                                    }
                                    LinearProgressIndicator(
                                        progress = { seasonProgress },
                                        color = goldAccent,
                                        trackColor = Color.White.copy(alpha = 0.22f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = milestoneName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                    Text(
                                        text = countdownLabel,
                                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    RamadanTimeMiniBadge(
                                        label = pickLang(lang, "الإمساك", "Imsak", "Imsak", "Imsak"),
                                        value = fmt(timeFmt.format(Date(prayerTimes.imsakMillis))),
                                        modifier = Modifier.weight(1f),
                                    )
                                    RamadanTimeMiniBadge(
                                        label = pickLang(lang, "الإفطار", "Iftar", "Iftar", "Iftar"),
                                        value = fmt(timeFmt.format(Date(prayerTimes.iftarMillis))),
                                        accent = goldAccent,
                                        modifier = Modifier.weight(1f),
                                    )
                                    RamadanTimeMiniBadge(
                                        label = pickLang(lang, "الثلث الأخير", "Qiyam 1/3", "Last 1/3", "Últ. 1/3"),
                                        value = fmt(timeFmt.format(Date(moment.lastThirdStartMillis))),
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                Text(
                                    text = fmt(
                                        pickLang(
                                            lang,
                                            "البداية التقديرية: ${dateFmt.format(Date(moment.estimatedStartMillis))} · العيد: ${dateFmt.format(Date(moment.estimatedEidMillis))} (تُثبت بالرؤية المحلية)",
                                            "Début estimé : ${dateFmt.format(Date(moment.estimatedStartMillis))} · Aïd : ${dateFmt.format(Date(moment.estimatedEidMillis))} (selon l'observation lunaire locale)",
                                            "Est. start: ${dateFmt.format(Date(moment.estimatedStartMillis))} · Eid: ${dateFmt.format(Date(moment.estimatedEidMillis))} (confirm via local sighting)",
                                            "Inicio est.: ${dateFmt.format(Date(moment.estimatedStartMillis))} · Eid: ${dateFmt.format(Date(moment.estimatedEidMillis))} (según avistamiento lunar)",
                                        )
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.68f),
                                )
                            }
                        }
                    }
                }

                // 5 Navigation Pills
                item {
                    val tabs = listOf(
                        pickLang(lang, "اليوم", "Jour", "Today", "Hoy"),
                        pickLang(lang, "الصيام", "Suivi 30j", "30-day log", "30 días"),
                        pickLang(lang, "الختمة", "Khatm", "Khatm", "Khatm"),
                        pickLang(lang, "العشر والفطر", "10 nuits & Fitr", "Last 10 & Fitr", "10 noches"),
                        pickLang(lang, "دليل رمضان الشامل", "Guide général", "Complete Guide", "Guía general"),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs.indices.toList()) { idx ->
                            FilterChip(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                label = { Text(tabs[idx], maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ramadan_tab_$idx"),
                            )
                        }
                    }
                }

                when (selectedTab) {
                    // TAB 0: TODAY
                    0 -> {
                        item {
                            val activeDay = if (moment.isRamadanNow) moment.currentRamadanDay else selectedDay
                            val dayStatus = trackerState.statusForDay(activeDay)
                            val taraweehDone = activeDay in trackerState.taraweehDays
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = fmt(
                                            pickLang(
                                                lang,
                                                "متابعة يوم $activeDay",
                                                if (moment.isRamadanNow) "Aujourd'hui · Jour $activeDay" else "Planification · Jour $activeDay",
                                                if (moment.isRamadanNow) "Today · Day $activeDay" else "Planning · Day $activeDay",
                                                if (moment.isRamadanNow) "Hoy · Día $activeDay" else "Planificación · Día $activeDay",
                                            )
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val fastSelected = dayStatus == RamadanDayStatus.FASTED
                                        val missedSelected = dayStatus == RamadanDayStatus.MISSED_QADA
                                        FilterChip(
                                            selected = fastSelected,
                                            onClick = {
                                                val nextFasted = if (fastSelected) trackerState.fastedDays - activeDay else trackerState.fastedDays + activeDay
                                                onSaveState(
                                                    trackerState.copy(
                                                        fastedDays = nextFasted,
                                                        missedDays = trackerState.missedDays - activeDay,
                                                    )
                                                )
                                            },
                                            leadingIcon = {
                                                if (fastSelected) Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            },
                                            label = { Text(pickLang(lang, "صُمتُ اليوم", "Jeûné", "Fasted", "Ayunado")) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("ramadan_today_fasted_btn"),
                                        )
                                        FilterChip(
                                            selected = missedSelected,
                                            onClick = {
                                                val nextMissed = if (missedSelected) trackerState.missedDays - activeDay else trackerState.missedDays + activeDay
                                                onSaveState(
                                                    trackerState.copy(
                                                        fastedDays = trackerState.fastedDays - activeDay,
                                                        missedDays = nextMissed,
                                                    )
                                                )
                                            },
                                            label = { Text(pickLang(lang, "قضاء", "À rattraper", "Qada'", "Pendiente")) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("ramadan_today_qada_btn"),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Filled.WbTwilight, contentDescription = null, tint = emeraldAccent, modifier = Modifier.size(20.dp))
                                            Text(
                                                pickLang(lang, "صلاة التراويح / القيام", "Prière de Tarawih / Qiyam", "Tarawih / Qiyam prayer", "Oración Tarawih / Qiyam"),
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                        Switch(
                                            checked = taraweehDone,
                                            onCheckedChange = { checked ->
                                                val next = if (checked) trackerState.taraweehDays + activeDay else trackerState.taraweehDays - activeDay
                                                onSaveState(trackerState.copy(taraweehDays = next))
                                            },
                                            modifier = Modifier.testTag("ramadan_today_taraweeh_switch"),
                                        )
                                    }
                                }
                            }
                        }

                        // Today's Juz quick access
                        item {
                            val juzIdx = ((if (moment.isRamadanNow) moment.currentRamadanDay else selectedDay) - 1).coerceIn(0, 29)
                            val juzEntry = RamadanCalculator.JUZ_PLAN[juzIdx]
                            val done = juzEntry.juz in trackerState.khatmJuzDone
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(goldAccent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = fmt("${juzEntry.juz}"),
                                            fontWeight = FontWeight.Bold,
                                            color = goldAccent,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = fmt(pickLang(lang, "ورد اليوم · الجزء ${juzEntry.juz}", "Juz du jour · Juz ${juzEntry.juz}", "Today's Juz · Juz ${juzEntry.juz}", "Juz de hoy · Juz ${juzEntry.juz}")),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.AR) juzEntry.titleAr else juzEntry.titleLatin,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontFamily = if (lang == AppLanguage.AR) arabicUiFont else null,
                                        )
                                    }
                                    Button(
                                        onClick = { onOpenQuranReader(juzEntry.startSurah, juzEntry.startAyah) },
                                        colors = ButtonDefaults.buttonColors(containerColor = goldAccent, contentColor = Color(0xFF0A0D10)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("ramadan_open_today_juz_btn"),
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (done) pickLang(lang, "مراجعة", "Relire", "Read", "Leer") else pickLang(lang, "قراءة", "Lire", "Read", "Leer"))
                                    }
                                }
                            }
                        }

                        // Suhur & Iftar reminder switch wired to PrayerAlarmScheduler
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = goldAccent)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            pickLang(lang, "تنبيه السحور والإفطار", "Rappels Suhoor & Iftar", "Suhoor & Iftar reminders", "Recordatorios Suhoor e Iftar"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            if (settings.muteAllNotifications) {
                                                pickLang(lang, "التنبيهات مكتومة حاليًا من لوحة التقدم", "Coupure totale active dans les graphiques", "All notifications currently muted", "Notificaciones silenciadas")
                                            } else {
                                                pickLang(lang, "قبل الإمساك بـ 20 د وقبل الإفطار بـ 10 د", "20 min avant Imsak · 10 min avant Iftar", "20 min before Imsak · 10 min before Iftar", "20 min antes Imsak · 10 min antes Iftar")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Switch(
                                        checked = settings.eventRemindSuhurIftar && !settings.muteAllNotifications,
                                        enabled = !settings.muteAllNotifications,
                                        onCheckedChange = onSetSuhurIftarReminder,
                                        modifier = Modifier.testTag("ramadan_suhur_iftar_switch"),
                                    )
                                }
                            }
                        }

                        // Authentic Ramadan Duas
                        items(RamadanCalculator.RAMADAN_DUAS, key = { it.id }) { dua ->
                            RamadanDuaCard(
                                dua = dua,
                                lang = lang,
                                arabicFont = arabicUiFont,
                                goldAccent = goldAccent,
                                onCopy = { copyText("${dua.arabic}\n${dua.transliteration}") },
                            )
                        }
                    }

                    // TAB 1: 30-DAY FASTING TRACKER
                    1 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RamadanStatTile(
                                    label = pickLang(lang, "مصام", "Jeûnés", "Fasted", "Ayunados"),
                                    value = fmt("${trackerState.fastedDays.size}/30"),
                                    accent = goldAccent,
                                    modifier = Modifier.weight(1f),
                                )
                                RamadanStatTile(
                                    label = pickLang(lang, "قضاء", "Qada'", "Qada'", "Qada'"),
                                    value = fmt("${trackerState.missedDays.size}"),
                                    accent = Color(0xFFE07A5F),
                                    modifier = Modifier.weight(1f),
                                )
                                RamadanStatTile(
                                    label = pickLang(lang, "تراويح", "Tarawih", "Tarawih", "Tarawih"),
                                    value = fmt("${trackerState.taraweehDays.size}"),
                                    accent = emeraldAccent,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        pickLang(lang, "اضغط على أي يوم لتعديله", "Touchez un jour pour le modifier", "Tap any day to edit", "Toca un día para editar"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    for (rowIdx in 0 until 5) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            for (colIdx in 0 until 6) {
                                                val day = rowIdx * 6 + colIdx + 1
                                                val status = trackerState.statusForDay(day)
                                                val hasTarawih = day in trackerState.taraweehDays
                                                val isSelected = selectedDay == day
                                                val cellBg = when (status) {
                                                    RamadanDayStatus.FASTED -> goldAccent.copy(alpha = 0.26f)
                                                    RamadanDayStatus.MISSED_QADA -> Color(0xFFE07A5F).copy(alpha = 0.22f)
                                                    RamadanDayStatus.NONE -> MaterialTheme.colorScheme.surfaceContainerHigh
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = cellBg,
                                                    border = BorderStroke(
                                                        width = if (isSelected) 1.5.dp else 0.6.dp,
                                                        color = if (isSelected) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable { selectedDay = day }
                                                        .testTag("ramadan_day_$day"),
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = fmt("$day"),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = if (status != RamadanDayStatus.NONE) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (status == RamadanDayStatus.FASTED) goldAccent else MaterialTheme.colorScheme.onSurface,
                                                        )
                                                        if (hasTarawih) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomCenter)
                                                                    .padding(bottom = 5.dp)
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(emeraldAccent),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Selected day editor
                        item {
                            val st = trackerState.statusForDay(selectedDay)
                            val tr = selectedDay in trackerState.taraweehDays
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        fmt(pickLang(lang, "تعديل اليوم $selectedDay", "Jour $selectedDay de Ramadan", "Ramadan Day $selectedDay", "Día $selectedDay de Ramadán")),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = st == RamadanDayStatus.FASTED,
                                            onClick = {
                                                val next = if (st == RamadanDayStatus.FASTED) trackerState.fastedDays - selectedDay else trackerState.fastedDays + selectedDay
                                                onSaveState(trackerState.copy(fastedDays = next, missedDays = trackerState.missedDays - selectedDay))
                                            },
                                            label = { Text(pickLang(lang, "مصام", "Jeûné", "Fasted", "Ayunado")) },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        )
                                        FilterChip(
                                            selected = st == RamadanDayStatus.MISSED_QADA,
                                            onClick = {
                                                val next = if (st == RamadanDayStatus.MISSED_QADA) trackerState.missedDays - selectedDay else trackerState.missedDays + selectedDay
                                                onSaveState(trackerState.copy(fastedDays = trackerState.fastedDays - selectedDay, missedDays = next))
                                            },
                                            label = { Text(pickLang(lang, "قضاء", "Qada'", "Qada'", "Qada'")) },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        )
                                        FilterChip(
                                            selected = tr,
                                            onClick = {
                                                val next = if (tr) trackerState.taraweehDays - selectedDay else trackerState.taraweehDays + selectedDay
                                                onSaveState(trackerState.copy(taraweehDays = next))
                                            },
                                            label = { Text(pickLang(lang, "تراويح", "Tarawih", "Tarawih", "Tarawih")) },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TAB 2: 30-JUZ KHATM PLAN
                    2 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            pickLang(lang, "خطة ختمة القرآن (٣٠ جزءًا)", "Plan Khatm · 30 Juz", "Khatm Plan · 30 Juz", "Plan Khatm · 30 Juz"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            fmt("${trackerState.khatmJuzDone.size}/30"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = goldAccent,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { trackerState.khatmPercent },
                                        color = goldAccent,
                                        trackColor = goldAccent.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                    )
                                }
                            }
                        }
                        items(RamadanCalculator.JUZ_PLAN, key = { it.juz }) { entry ->
                            val isDone = entry.juz in trackerState.khatmJuzDone
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDone) goldAccent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    0.6.dp,
                                    if (isDone) goldAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = isDone,
                                        onCheckedChange = { checked ->
                                            val next = if (checked) trackerState.khatmJuzDone + entry.juz else trackerState.khatmJuzDone - entry.juz
                                            onSaveState(trackerState.copy(khatmJuzDone = next))
                                        },
                                        modifier = Modifier.testTag("ramadan_juz_check_${entry.juz}"),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            fmt(pickLang(lang, "الجزء ${entry.juz} · ${entry.titleAr}", "Juz ${entry.juz} · ${entry.titleLatin}", "Juz ${entry.juz} · ${entry.titleLatin}", "Juz ${entry.juz} · ${entry.titleLatin}")),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = if (lang == AppLanguage.AR) arabicUiFont else null,
                                        )
                                        Text(
                                            entry.titleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontFamily = arabicUiFont,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenQuranReader(entry.startSurah, entry.startAyah) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("ramadan_juz_read_${entry.juz}"),
                                    ) {
                                        Text(pickLang(lang, "قراءة", "Lire", "Read", "Leer"))
                                    }
                                }
                            }
                        }
                    }

                    // TAB 3: LAST 10 NIGHTS & ZAKAT AL-FITR
                    3 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        pickLang(lang, "العشر الأواخر وليلة القدر", "Les 10 dernières nuits", "The Last 10 Nights", "Las últimas 10 noches"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items((21..30).toList()) { night ->
                                            val isOdd = RamadanCalculator.isOddNight(night)
                                            FilterChip(
                                                selected = selectedNight == night,
                                                onClick = { selectedNight = night },
                                                leadingIcon = if (isOdd) {
                                                    { Icon(Icons.Filled.Star, contentDescription = null, tint = goldAccent, modifier = Modifier.size(14.dp)) }
                                                } else null,
                                                label = { Text(fmt("$night")) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("ramadan_night_$night"),
                                            )
                                        }
                                    }
                                    val doneSet = trackerState.checklistForNight(selectedNight)
                                    val taskLabels = mapOf(
                                        "qiyam" to pickLang(lang, "قيام الليل / التهجد", "Qiyam al-Layl / Tahajjud", "Qiyam / Tahajjud", "Qiyam / Tahajjud"),
                                        "quran" to pickLang(lang, "تلاوة وتدبر القرآن", "Lecture & méditation du Coran", "Quran recitation & reflection", "Lectura del Corán"),
                                        "dua_qadr" to pickLang(lang, "دعاء ليلة القدر", "Invocation de Laylat al-Qadr", "Laylat al-Qadr du'a", "Súplica de Laylat al-Qadr"),
                                        "sadaqa" to pickLang(lang, "صدقة ولو يسيرة", "Aumône (Sadaqa)", "Charity (Sadaqa)", "Caridad (Sadaqa)"),
                                        "istighfar" to pickLang(lang, "الاستغفار قبل الفجر", "Istighfar avant Fajr", "Istighfar before Fajr", "Istighfar antes de Fajr"),
                                    )
                                    RamadanCalculator.NIGHT_TASK_IDS.forEach { taskId ->
                                        val checked = taskId in doneSet
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    val nextSet = if (checked) doneSet - taskId else doneSet + taskId
                                                    val nextMap = trackerState.nightChecklist.toMutableMap()
                                                    nextMap[selectedNight] = nextSet
                                                    onSaveState(trackerState.copy(nightChecklist = nextMap))
                                                }
                                                .padding(horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = null,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                taskLabels[taskId].orEmpty(),
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Zakat al-Fitr calculator
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.8.dp, emeraldAccent.copy(alpha = 0.42f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Filled.VolunteerActivism, contentDescription = null, tint = emeraldAccent)
                                        Text(
                                            pickLang(lang, "حاسبة زكاة الفطر", "Calculateur Zakat al-Fitr", "Zakat al-Fitr calculator", "Calculadora Zakat al-Fitr"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        pickLang(
                                            lang,
                                            "تُخرج صاعًا من قوت البلد (نحو 2.5–3 كغ) قبل صلاة العيد. يجيز الحنفية وبعض المعاصرين إخراج قيمتها لمصلحة الفقير.",
                                            "1 Sa' (≈ 2,5 à 3 kg de nourriture de base) par personne, à verser avant la prière de l'Aïd. L'école hanafite (et certains avis contemporains) autorise le versement en valeur monétaire selon l'intérêt du pauvre.",
                                            "1 Sa' (~2.5–3 kg staple food) per person before Eid prayer. The Hanafi school permits paying its cash equivalent when beneficial for the poor.",
                                            "1 Sa' (~2,5–3 kg de alimento básico) por persona antes de la oración del Eid. La escuela hanafí permite el equivalente en dinero.",
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(pickLang(lang, "عدد الأفراد", "Personnes du foyer", "Household members", "Miembros del hogar"))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    val next = (trackerState.zakatFitrPeopleCount - 1).coerceAtLeast(1)
                                                    onSaveState(trackerState.copy(zakatFitrPeopleCount = next))
                                                },
                                                modifier = Modifier.testTag("ramadan_fitr_minus_btn"),
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "-")
                                            }
                                            Text(
                                                fmt("${trackerState.zakatFitrPeopleCount}"),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                            )
                                            IconButton(
                                                onClick = {
                                                    val next = (trackerState.zakatFitrPeopleCount + 1).coerceAtMost(50)
                                                    onSaveState(trackerState.copy(zakatFitrPeopleCount = next))
                                                },
                                                modifier = Modifier.testTag("ramadan_fitr_plus_btn"),
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "+")
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = amountInput,
                                        onValueChange = { raw ->
                                            val cleaned = raw.replace(',', '.')
                                            amountInput = cleaned
                                            val parsed = cleaned.toDoubleOrNull()
                                            if (parsed != null && parsed in 0.0..5000.0) {
                                                onSaveState(trackerState.copy(zakatFitrAmountPerPerson = parsed))
                                            }
                                        },
                                        label = {
                                            Text(pickLang(lang, "المبلغ للفرد (${trackerState.zakatFitrCurrency})", "Montant estimé / pers. (${trackerState.zakatFitrCurrency})", "Amount per person (${trackerState.zakatFitrCurrency})", "Monto por persona (${trackerState.zakatFitrCurrency})"))
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.fillMaxWidth().testTag("ramadan_fitr_amount_input"),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = emeraldAccent.copy(alpha = 0.14f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                pickLang(lang, "الإجمالي التقديري", "Total estimé", "Estimated total", "Total estimado"),
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            Text(
                                                fmt("${DecimalFormat("0.##").format(trackerState.totalZakatFitr)} ${trackerState.zakatFitrCurrency}"),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = emeraldAccent,
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onSaveState(trackerState.copy(zakatFitrPaid = !trackerState.zakatFitrPaid))
                                            },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = if (trackerState.zakatFitrPaid) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(pickLang(lang, "تم إخراج زكاة الفطر", "Marquer comme versée", "Mark as paid", "Marcar como pagada"))
                                        }
                                        Switch(
                                            checked = trackerState.zakatFitrPaid,
                                            onCheckedChange = { onSaveState(trackerState.copy(zakatFitrPaid = it)) },
                                            modifier = Modifier.testTag("ramadan_fitr_paid_switch"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TAB 4: GENERAL RAMADAN GUIDE & PREPARATION PLAN
                    4 -> {
                        ramadanGuideTabItems(
                            lang = lang,
                            arabicDigits = arabicDigits,
                            trackerState = trackerState,
                            selectedCategory = guideCategory,
                            goldAccent = goldAccent,
                            emeraldAccent = emeraldAccent,
                            onSelectCategory = { guideCategory = it },
                            onSaveState = onSaveState,
                            onOpenFaqihTopic = { topicTitle ->
                                val q = pickLang(
                                    lang,
                                    "اشرح لي باختصار وموثقًا بالمصادر السنية موضوع رمضان: $topicTitle",
                                    "Explique-moi avec des sources sunnites vérifiées ce sujet sur Ramadan : $topicTitle",
                                    "Explain with verified Sunni sources this Ramadan topic: $topicTitle",
                                    "Explícame con fuentes suníes verificadas este tema sobre Ramadán: $topicTitle",
                                )
                                onAskFaqih(q)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanTimeMiniBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.70f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RamadanStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun RamadanDuaCard(
    dua: RamadanDuaItem,
    lang: AppLanguage,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    goldAccent: Color,
    onCopy: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pickLang(lang, dua.titleAr, dua.titleFr, dua.titleEn, dua.titleEs),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = goldAccent,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCopy) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = pickLang(lang, "نسخ", "Copier", "Copy", "Copiar"),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = dua.arabic,
                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 30.sp),
                fontFamily = arabicFont,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
            if (lang != AppLanguage.AR) {
                Text(
                    text = dua.transliteration,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = pickLang(lang, "", dua.fr, dua.en, dua.es),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                text = if (lang == AppLanguage.AR) dua.sourceAr else dua.sourceLatin,
                style = MaterialTheme.typography.labelSmall,
                color = goldAccent.copy(alpha = 0.85f),
            )
        }
    }
}
