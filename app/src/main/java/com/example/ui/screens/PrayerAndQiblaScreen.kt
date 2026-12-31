package com.example.ui.screens

import android.Manifest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.catalog.HadithEntry
import com.example.data.catalog.IslamicCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.DailyPrayerTimes
import com.example.domain.HighLatitudeRule
import com.example.domain.HijriDate
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AlignedGreen
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private val SalaatGold = Color(0xFFD4A024)
private val SalaatGoldBright = Color(0xFFE5BA47)
private val SalaatObsidianDeep = Color(0xFF121218)
private val SalaatObsidianCard = Color(0xFF1C1C26)

@Composable
fun PrayerAndQiblaScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    startOnQibla: Boolean = false,
    onOpenWidgets: () -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(if (startOnQibla) 2 else 0) }
    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters, settings.nearestMosqueUpdatedAtMs,
    ) { com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings) }
    val city = remember(activeLoc) {
        com.example.data.catalog.CityPreset(
            id = settings.selectedCityId,
            nameAr = activeLoc.cityNameAr,
            nameLatin = activeLoc.cityNameLatin,
            country = activeLoc.countryNameLatin,
            latitude = activeLoc.latitude,
            longitude = activeLoc.longitude,
            timeZoneId = activeLoc.timeZoneId,
            defaultMethodId = settings.calculationMethodId,
        )
    }
    val useArabicDigits = settings.useArabicIndicNumerals
    val syncState by viewModel.nearestMosqueSyncState.collectAsStateWithLifecycle()
    val nearbyMosques by viewModel.nearbyMosques.collectAsStateWithLifecycle()

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.setAdhanEnabled(true)
            viewModel.scheduleAdhanNotifications()
        }
    }
    val locationPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.syncNearestMosque(forceRefresh = true, silent = false)
        } else {
            viewModel.showMessage(
                pickLang(
                    settings.language,
                    "تم رفض إذن الموقع — يمكنك اختيار مدينتك يدويًا.",
                    "Permission GPS refusée — votre ville reste active.",
                    "Location denied — keeping your current city.",
                    "Permiso denegado — ciudad actual activa."
                )
            )
        }
    }
    val triggerMosqueSync: () -> Unit = {
        if (com.example.data.remote.NearestMosqueClient.hasLocationPermission(context)) {
            viewModel.syncNearestMosque(forceRefresh = true, silent = false)
        } else {
            locationPermLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = R.drawable.img_bg_dark_motif,
        darkAlpha = 0.34f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("prayer_back_btn")) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = pickLang(settings.language, "رجوع", "Retour", "Back", "Atrás")
                )
            }
            Text(
                text = when (tabIndex) {
                    0 -> s.prayerTimes
                    1 -> pickLang(settings.language, "الحصة الشهرية", "Calendrier mensuel", "Monthly Timetable", "Calendario mensual")
                    else -> s.qiblaDirection
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        PrimaryTabRow(selectedTabIndex = tabIndex) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text(s.prayerTimes, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("prayer_tab_daily")
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = {
                    Text(
                        pickLang(settings.language, "الحصة الشهرية", "Mensuel", "Monthly", "Mensual"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("prayer_tab_monthly")
            )
            Tab(
                selected = tabIndex == 2,
                onClick = { tabIndex = 2 },
                text = { Text(s.qibla, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("prayer_tab_qibla")
            )
        }

        when (tabIndex) {
            0 -> DailyPrayerScheduleTab(
                viewModel = viewModel,
                settings = settings,
                todayPrayerTimes = prayerTimes,
                activeLoc = activeLoc,
                city = city,
                syncState = syncState,
                nearbyMosques = nearbyMosques,
                onSyncNearestMosque = triggerMosqueSync,
                useArabicDigits = useArabicDigits,
                onRequestNotifPermission = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                onOpenWidgets = onOpenWidgets,
            )
            1 -> MonthlyPrayerCalendarTab(
                viewModel = viewModel,
                settings = settings,
                city = city,
                useArabicDigits = useArabicDigits,
            )
            else -> QiblaCompassView(
                cityLat = city.latitude,
                cityLng = city.longitude,
                cityName = if (settings.language == AppLanguage.AR) city.nameAr else city.nameLatin,
                language = settings.language,
                useArabicDigits = useArabicDigits
            )
        }
    }
    }
}

@Composable
private fun DailyPrayerScheduleTab(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    todayPrayerTimes: DailyPrayerTimes,
    activeLoc: com.example.data.catalog.ActiveLocation,
    city: com.example.data.catalog.CityPreset,
    syncState: com.example.data.remote.NearestMosqueSyncState,
    nearbyMosques: List<com.example.data.remote.NearestMosqueResult>,
    onSyncNearestMosque: () -> Unit,
    useArabicDigits: Boolean,
    onRequestNotifPermission: () -> Unit,
    onOpenWidgets: () -> Unit,
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(1_000L)
    var dayOffset by remember { mutableIntStateOf(0) }
    var showHadithQuoteModal by remember { mutableStateOf(false) }

    val cityTz = remember(city.timeZoneId) { TimeZone.getTimeZone(city.timeZoneId) }
    val selectedCal = remember(dayOffset, city.timeZoneId) {
        Calendar.getInstance(cityTz).apply { add(Calendar.DAY_OF_MONTH, dayOffset) }
    }
    val adjustedHijriCal = remember(dayOffset, settings.hijriOffsetDays, city.timeZoneId) {
        Calendar.getInstance(cityTz).apply {
            add(Calendar.DAY_OF_MONTH, dayOffset + settings.hijriOffsetDays)
        }
    }
    val hijriSelected = remember(adjustedHijriCal.timeInMillis) {
        PrayerTimeCalculator.gregorianToHijri(adjustedHijriCal)
    }
    val displayedPrayers = remember(dayOffset, settings, todayPrayerTimes) {
        if (dayOffset == 0) todayPrayerTimes else viewModel.computePrayersForDate(settings, selectedCal)
    }

    val nextPair = todayPrayerTimes.nextPrayer(nowMs)
    val diffSec = ((nextPair.second - nowMs).coerceAtLeast(0L) / 1000L)
    val hrs = diffSec / 3600L
    val mins = (diffSec % 3600L) / 60L
    val secs = diffSec % 60L
    val countdownRaw = "-%02d:%02d:%02d".format(hrs, mins, secs)
    val countdownText = formatLocalizedDigits(countdownRaw, useArabicDigits)

    val dayOfYear = remember(dayOffset) { selectedCal.get(Calendar.DAY_OF_YEAR) }
    val hadithsList = IslamicCatalog.hadiths
    var activeHadithIdx by remember(dayOfYear) {
        mutableIntStateOf(if (hadithsList.isNotEmpty()) dayOfYear % hadithsList.size else 0)
    }
    val todayHadith = hadithsList.getOrNull(activeHadithIdx)
    val adhkarList = IslamicCatalog.adhkar
    val todayDhikr = adhkarList.getOrNull(if (adhkarList.isNotEmpty()) dayOfYear % adhkarList.size else 0)

    val gregFormatter = remember(settings.language) {
        val loc = Locale.forLanguageTag(settings.language.code)
        SimpleDateFormat("EEE d MMM yyyy", loc).apply { timeZone = cityTz }
    }
    val gregDateLabel = formatLocalizedDigits(gregFormatter.format(selectedCal.time), useArabicDigits)
    val hijriDateLabel = hijriSelected.format(settings.language.code, useArabicDigits)

    val scheduleRows = remember(displayedPrayers) {
        listOf(
            PrayerName.FAJR to displayedPrayers.fajrMillis,
            PrayerName.SUNRISE to displayedPrayers.sunriseMillis,
            PrayerName.DHUHR to displayedPrayers.dhuhrMillis,
            PrayerName.ASR to displayedPrayers.asrMillis,
            PrayerName.MAGHRIB to displayedPrayers.maghribMillis,
            PrayerName.ISHA to displayedPrayers.ishaMillis,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Salaat First Style Mosque Hero Card with Live 1s Countdown
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .testTag("prayer_hero_card"),
                shape = RoundedCornerShape(10.dp),
                color = SalaatObsidianDeep,
                border = BorderStroke(1.dp, SalaatGold.copy(alpha = 0.4f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_dawn),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xCC121218),
                                        Color(0xD9161622),
                                        Color(0xF2121218)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            com.example.ui.components.NearestMosqueBadgePill(
                                activeLoc = activeLoc,
                                syncState = syncState,
                                lang = settings.language,
                                useArabicDigits = useArabicDigits,
                                goldAccent = SalaatGoldBright,
                                onClick = onSyncNearestMosque,
                                modifier = Modifier.weight(1f, fill = false),
                                testTag = "prayer_hero_mosque_badge",
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${s.imsak} ${formatLocalizedDigits(todayPrayerTimes.formatTimeLocalized(todayPrayerTimes.imsakMillis, settings.use24HourFormat, settings.language.code), useArabicDigits)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SalaatGoldBright.copy(alpha = 0.9f)
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${prayerDisplayName(nextPair.first, s)} · ${formatLocalizedDigits(todayPrayerTimes.formatTimeLocalized(nextPair.second, settings.use24HourFormat, settings.language.code), useArabicDigits)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SalaatGoldBright
                            )
                            Spacer(Modifier.height(2.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = countdownText,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.testTag("prayer_live_countdown")
                                )
                            }
                        }

                        Text(
                            text = if (settings.muteAllNotifications) {
                                pickLang(settings.language, "التنبيهات معطلة مؤقتاً", "Notifications désactivées", "Notifications muted", "Notificaciones silenciadas")
                            } else if (activeLoc.isNearestMosqueSynced) {
                                pickLang(
                                    settings.language,
                                    "مضبوط على أقرب مسجد · ${activeLoc.mosqueLabel(settings.language)}",
                                    "Aligné sur ${activeLoc.mosqueLabel(settings.language)}",
                                    "Synced to ${activeLoc.mosqueLabel(settings.language)}",
                                    "Alineado con ${activeLoc.mosqueLabel(settings.language)}"
                                )
                            } else {
                                pickLang(
                                    settings.language,
                                    "الصلاة القادمة حسب توقيت ${city.nameAr}",
                                    "Prochaine prière · ${city.nameLatin}",
                                    "Next prayer · ${city.nameLatin}",
                                    "Próxima oración · ${city.nameLatin}"
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }

        // Nearest Mosque Auto-Sync Card
        item {
            com.example.ui.components.NearestMosqueSyncCard(
                settings = settings,
                activeLoc = activeLoc,
                syncState = syncState,
                nearbyMosques = nearbyMosques,
                onToggleAutoSync = { enabled ->
                    viewModel.setAutoSyncNearestMosque(enabled)
                    if (enabled) onSyncNearestMosque()
                },
                onSyncNow = onSyncNearestMosque,
                onSelectMosque = { mosque -> viewModel.selectNearbyMosque(mosque) },
            )
        }

        // Salaat First Date Stepper Bar (< Hijri · Gregorian >)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { dayOffset -= 1 },
                        modifier = Modifier.testTag("prayer_date_prev")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = pickLang(settings.language, "اليوم السابق", "Jour précédent", "Previous day", "Día anterior"),
                            tint = SalaatGold
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = dayOffset != 0) { dayOffset = 0 }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = hijriDateLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = gregDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (dayOffset != 0) {
                                Text(
                                    text = pickLang(settings.language, "(اليوم)", "(Aujourd'hui)", "(Today)", "(Hoy)"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SalaatGold
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { dayOffset += 1 },
                        modifier = Modifier.testTag("prayer_date_next")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = pickLang(settings.language, "اليوم التالي", "Jour suivant", "Next day", "Día siguiente"),
                            tint = SalaatGold
                        )
                    }
                }
            }
        }

        // 6-row Prayer Schedule with Bell Toggle + Check-Off
        items(scheduleRows, key = { it.first.name }) { (name, ms) ->
            val isNext = dayOffset == 0 && name == nextPair.first
            val isFivePrayer = name != PrayerName.SUNRISE
            val isChecked = isFivePrayer && name.name in settings.dailyPrayersChecked
            val bellActive = !settings.muteAllNotifications && settings.adhanEnabled && when (name) {
                PrayerName.FAJR -> settings.adhanFajr
                PrayerName.DHUHR -> settings.adhanDhuhr
                PrayerName.ASR -> settings.adhanAsr
                PrayerName.MAGHRIB -> settings.adhanMaghrib
                PrayerName.ISHA -> settings.adhanIsha
                PrayerName.SUNRISE -> false
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isFivePrayer) { viewModel.toggleDailyPrayerChecked(name.name) },
                shape = RoundedCornerShape(16.dp),
                color = when {
                    isNext -> SalaatGold.copy(alpha = 0.16f)
                    isChecked -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    if (isNext) 1.4.dp else 0.6.dp,
                    if (isNext) SalaatGold else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isFivePrayer) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isChecked) SalaatGold.copy(alpha = 0.22f)
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isChecked) "✓" else "○",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isChecked) SalaatGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(SalaatGold.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.WbSunny,
                                    contentDescription = null,
                                    tint = SalaatGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = prayerDisplayName(name, s),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                            color = if (isNext) SalaatGold else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatLocalizedDigits(displayedPrayers.formatTimeLocalized(ms, settings.use24HourFormat, settings.language.code), useArabicDigits),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext) SalaatGold else MaterialTheme.colorScheme.onSurface
                        )
                        if (isFivePrayer) {
                            IconButton(
                                onClick = {
                                    if (!bellActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        onRequestNotifPermission()
                                    } else {
                                        if (settings.muteAllNotifications) {
                                            viewModel.setMuteAllNotifications(false)
                                        }
                                        if (!settings.adhanEnabled) {
                                            viewModel.setAdhanEnabled(true)
                                        }
                                        viewModel.setPrayerAdhanEnabled(name, !bellActive)
                                    }
                                },
                                modifier = Modifier.testTag("prayer_bell_${name.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = if (bellActive) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                    contentDescription = if (bellActive) {
                                        pickLang(settings.language, "إيقاف تنبيه ${prayerDisplayName(name, s)}", "Désactiver Adhan ${prayerDisplayName(name, s)}", "Disable Adhan ${prayerDisplayName(name, s)}", "Desactivar Adhan ${prayerDisplayName(name, s)}")
                                    } else {
                                        pickLang(settings.language, "تفعيل تنبيه ${prayerDisplayName(name, s)}", "Activer Adhan ${prayerDisplayName(name, s)}", "Enable Adhan ${prayerDisplayName(name, s)}", "Activar Adhan ${prayerDisplayName(name, s)}")
                                    },
                                    tint = if (bellActive) SalaatGoldBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(48.dp))
                        }
                    }
                }
            }
        }

        // Salaat First Hadith of the Day Card -> Opens Centered Quote Modal
        if (todayHadith != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHadithQuoteModal = true }
                        .testTag("prayer_daily_hadith_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, SalaatGold.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pickLang(settings.language, "حديث اليوم", "Hadith du jour", "Hadith of the Day", "Hadiz del día"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SalaatGold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SalaatGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = todayHadith.gradingLabel(settings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SalaatGoldBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = todayHadith.arabic,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 26.sp
                        )
                        if (settings.showTranslationFr) {
                            Text(
                                text = todayHadith.fr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else if (settings.showTranslationEn) {
                            Text(
                                text = todayHadith.en,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${todayHadith.collectionLabel(settings.language)} · ${todayHadith.referenceLabel(settings.language, useArabicDigits)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = pickLang(settings.language, "عرض ببطاقة الحديث ←", "Ouvrir la carte →", "Open Quote Card →", "Abrir tarjeta →"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = SalaatGold
                            )
                        }
                    }
                }
            }
        }

        // Salaat First Dhikr of the Day Card
        if (todayDhikr != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pickLang(settings.language, "ذكر اليوم", "Dhikr du jour", "Dhikr of the Day", "Dhikr del día"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = todayDhikr.sourceLabel(settings.language, useArabicDigits),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = todayDhikr.arabic,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 28.sp
                        )
                        if (settings.showTranslationFr) {
                            Text(
                                text = todayDhikr.fr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (settings.showTranslationEn) {
                            Text(
                                text = todayDhikr.en,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // City selector
        item {
            Spacer(Modifier.height(4.dp))
            Text(s.cityLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(com.example.data.catalog.IslamicCatalogExtras.allCities, key = { it.id }) { c ->
                    FilterChip(
                        selected = c.id == settings.selectedCityId,
                        onClick = { viewModel.setCity(c.id) },
                        label = { Text(if (settings.language == AppLanguage.AR) c.nameAr else c.nameLatin) }
                    )
                }
            }
        }

        // Method & Asr juristic selector
        item {
            Text(s.methodLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PrayerMethod.entries, key = { it.id }) { m ->
                    FilterChip(
                        selected = m.id == settings.calculationMethodId,
                        onClick = { viewModel.setCalculationMethod(m.id) },
                        label = { Text(m.label(settings.language.code)) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                pickLang(settings.language, "المذهب الفقهي للعصر", "École juridique pour Asr", "Juristic school for Asr", "Escuela jurídica del Asr"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AsrJuristic.entries.forEach { school ->
                    FilterChip(
                        selected = settings.asrJuristic.equals(school.id, ignoreCase = true),
                        onClick = { viewModel.setAsrJuristic(school.id) },
                        label = { Text(school.label(settings.language.code), maxLines = 1) },
                        modifier = Modifier.testTag("asr_school_${school.id.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                pickLang(settings.language, "قاعدة خطوط العرض العليا", "Règle hautes latitudes", "High-Latitude Rule", "Regla de altas latitudes"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HighLatitudeRule.entries, key = { it.id }) { rule ->
                    FilterChip(
                        selected = settings.highLatitudeRule.equals(rule.id, ignoreCase = true),
                        onClick = { viewModel.setHighLatitudeRule(rule.id) },
                        label = { Text(rule.label(settings.language.code), maxLines = 1) },
                        modifier = Modifier.testTag("prayer_highlat_${rule.id.lowercase()}")
                    )
                }
            }
        }

        // LOT 5: Adhan Modes, International Muezzins, SAF Audio Import/Preview, Reminders, Post-Adhan Notice & Diagnostic
        item {
            AdhanAndRemindersPanel(
                viewModel = viewModel,
                settings = settings,
                useArabicDigits = useArabicDigits,
                onRequestNotifPermission = onRequestNotifPermission,
            )
        }

        // Widget Studio Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenWidgets)
                    .testTag("prayer_open_widget_studio_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            pickLang(
                                settings.language,
                                "استوديو الودجات الشفافة المتحركة",
                                "Studio de widgets transparents animés",
                                "Animated Transparent Widget Studio",
                                "Estudio de widgets transparentes animados"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            pickLang(
                                settings.language,
                                "عدّ تنازلي مباشر، شريط التقدم الذهبي، وودجات دائرية وشريطية",
                                "Compte à rebours en direct, barre de progression dorée et widgets compacts",
                                "Live countdown, gold progress bar, and compact/circular widgets",
                                "Cuenta regresiva en vivo, barra dorada y widgets compactos"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showHadithQuoteModal && todayHadith != null) {
        HadithQuoteModal(
            hadith = todayHadith,
            isFavorite = todayHadith.id in settings.favoriteHadithIds,
            settings = settings,
            onToggleFavorite = { viewModel.toggleFavoriteHadith(todayHadith.id) },
            onPrev = {
                activeHadithIdx = (activeHadithIdx - 1 + hadithsList.size) % hadithsList.size
            },
            onNext = {
                activeHadithIdx = (activeHadithIdx + 1) % hadithsList.size
            },
            onDismiss = { showHadithQuoteModal = false }
        )
    }
}

/**
 * Centered dark obsidian Hadith Quote Dialog inspired by Salaat First (screenshot 232950).
 */
@Composable
fun HadithQuoteModal(
    hadith: HadithEntry,
    isFavorite: Boolean,
    settings: UserSettings,
    onToggleFavorite: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val useArabicDigits = settings.useArabicIndicNumerals
    val s = LocalStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SalaatObsidianDeep)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = s.close, tint = SalaatGoldBright)
                }
                Text(
                    text = pickLang(settings.language, "أحاديث", "Hadiths", "Hadiths", "Hadices"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = pickLang(settings.language, "تفضيل الحديث", "Mettre en favori", "Favorite Hadith", "Marcar hadiz"),
                        tint = SalaatGoldBright
                    )
                }
            }

            // Centered Obsidian Quote Card with golden quotation marks
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                shape = RoundedCornerShape(10.dp),
                color = SalaatObsidianCard,
                border = BorderStroke(0.8.dp, SalaatGold.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text("❞", fontSize = 32.sp, color = SalaatGoldBright, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = hadith.arabic,
                        style = MaterialTheme.typography.headlineSmall,
                        fontSize = 21.sp,
                        lineHeight = 34.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    if (settings.showTranslationFr) {
                        Text(
                            text = hadith.fr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center
                        )
                    } else if (settings.showTranslationEn) {
                        Text(
                            text = hadith.en,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Text("❝", fontSize = 32.sp, color = SalaatGoldBright, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "${hadith.collectionLabel(settings.language)} · ${hadith.referenceLabel(settings.language, useArabicDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SalaatGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = hadith.gradingLabel(settings.language),
                            style = MaterialTheme.typography.labelLarge,
                            color = SalaatGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom prev/next + Floating Share Gold FAB
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onPrev) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = pickLang(settings.language, "السابق", "Précédent", "Previous", "Anterior"),
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onNext) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = pickLang(settings.language, "التالي", "Suivant", "Next", "Siguiente"),
                            tint = Color.White
                        )
                    }
                }
                FloatingActionButton(
                    onClick = {
                        val shareText = buildString {
                            append(hadith.arabic)
                            append("\n\n— ")
                            append("${hadith.collectionLabel(settings.language)} (${hadith.referenceLabel(settings.language, useArabicDigits)}) [${hadith.gradingLabel(settings.language)}]")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    },
                    containerColor = SalaatGoldBright,
                    contentColor = Color(0xFF1A1404),
                    shape = CircleShape,
                    modifier = Modifier.testTag("hadith_quote_share_fab")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = s.share)
                }
            }
        }
    }
}

private data class MonthlyCalendarCell(
    val gregorianCal: Calendar,
    val hijri: HijriDate,
    val isToday: Boolean,
)

@Composable
private fun MonthlyPrayerCalendarTab(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    city: com.example.data.catalog.CityPreset,
    useArabicDigits: Boolean,
) {
    val s = LocalStrings.current
    val tz = remember(city.timeZoneId) { TimeZone.getTimeZone(city.timeZoneId) }
    var monthOffset by remember { mutableIntStateOf(0) }
    var primaryHijri by remember { mutableStateOf(true) }
    var showFullTable by remember { mutableStateOf(false) }
    var selectedEpochDay by remember {
        mutableStateOf(
            Calendar.getInstance(tz).let {
                "${it.get(Calendar.YEAR)}-${it.get(Calendar.MONTH) + 1}-${it.get(Calendar.DAY_OF_MONTH)}"
            }
        )
    }

    val todayCal = remember(city.timeZoneId) { Calendar.getInstance(tz) }
    val todayKey = "${todayCal.get(Calendar.YEAR)}-${todayCal.get(Calendar.MONTH) + 1}-${todayCal.get(Calendar.DAY_OF_MONTH)}"

    // Build month cells anchored either around Gregorian month or around a 29/30-day Hijri month
    val monthCells = remember(monthOffset, primaryHijri, settings.hijriOffsetDays, city.timeZoneId) {
        if (!primaryHijri) {
            val cal = (todayCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, monthOffset)
            }
            val targetMonth = cal.get(Calendar.MONTH)
            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            (1..daysInMonth).map { dayNum ->
                val dayCal = (cal.clone() as Calendar).apply {
                    set(Calendar.MONTH, targetMonth)
                    set(Calendar.DAY_OF_MONTH, dayNum)
                }
                val adjCal = (dayCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
                }
                val key = "${dayCal.get(Calendar.YEAR)}-${dayCal.get(Calendar.MONTH) + 1}-$dayNum"
                MonthlyCalendarCell(
                    gregorianCal = dayCal,
                    hijri = PrayerTimeCalculator.gregorianToHijri(adjCal),
                    isToday = key == todayKey
                )
            }
        } else {
            // Find the start of the current Hijri month shifted by monthOffset * ~29.5 days,
            // then scan backward/forward cleanly to capture all exact days of that Hijri month.
            val probe = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, monthOffset * 29 + (monthOffset / 2))
            }
            val probeAdj = (probe.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
            val targetHijri = PrayerTimeCalculator.gregorianToHijri(probeAdj)
            var cursor = (probe.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -(targetHijri.day - 1)) }
            // Align precisely to day 1 of targetHijri.month
            repeat(4) {
                val cAdj = (cursor.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
                val h = PrayerTimeCalculator.gregorianToHijri(cAdj)
                if (h.month == targetHijri.month && h.day > 1) cursor.add(Calendar.DAY_OF_MONTH, -(h.day - 1))
                else if (h.month != targetHijri.month) cursor.add(Calendar.DAY_OF_MONTH, 1)
            }
            val list = mutableListOf<MonthlyCalendarCell>()
            for (i in 0 until 31) {
                val dayCal = (cursor.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, i) }
                val adjCal = (dayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
                val h = PrayerTimeCalculator.gregorianToHijri(adjCal)
                if (h.month == targetHijri.month && h.year == targetHijri.year) {
                    val key = "${dayCal.get(Calendar.YEAR)}-${dayCal.get(Calendar.MONTH) + 1}-${dayCal.get(Calendar.DAY_OF_MONTH)}"
                    list += MonthlyCalendarCell(dayCal, h, key == todayKey)
                } else if (list.isNotEmpty()) {
                    break
                }
            }
            list
        }
    }

    val firstCell = monthCells.firstOrNull()
    val leadingBlanks = remember(monthCells) {
        if (firstCell == null) 0 else {
            // Monday = 0 ... Sunday = 6 (matches RTL Sat/Fri/Thu/... or Mon-Sun cleanly)
            (firstCell.gregorianCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
        }
    }

    val selectedCell = remember(selectedEpochDay, monthCells) {
        monthCells.find {
            "${it.gregorianCal.get(Calendar.YEAR)}-${it.gregorianCal.get(Calendar.MONTH) + 1}-${it.gregorianCal.get(Calendar.DAY_OF_MONTH)}" == selectedEpochDay
        } ?: monthCells.find { it.isToday } ?: monthCells.firstOrNull()
    }
    val selectedPrayers = remember(selectedCell, settings) {
        selectedCell?.let { viewModel.computePrayersForDate(settings, it.gregorianCal) }
    }

    val headerPrimaryTitle = remember(monthCells, primaryHijri, settings.language, useArabicDigits) {
        if (firstCell == null) "" else if (primaryHijri) {
            formatLocalizedDigits(
                "${firstCell.hijri.monthName(settings.language.code)} ${firstCell.hijri.year}",
                useArabicDigits
            )
        } else {
            val loc = Locale.forLanguageTag(settings.language.code)
            formatLocalizedDigits(
                SimpleDateFormat("MMMM yyyy", loc).apply { timeZone = tz }.format(firstCell.gregorianCal.time),
                useArabicDigits
            )
        }
    }

    val gregMonthSub = remember(monthCells, settings.language, useArabicDigits) {
        if (firstCell == null) "" else {
            val loc = Locale.forLanguageTag(settings.language.code)
            val fmt = SimpleDateFormat("MMMM yyyy", loc).apply { timeZone = tz }
            val startStr = fmt.format(firstCell.gregorianCal.time)
            val endStr = fmt.format(monthCells.last().gregorianCal.time)
            formatLocalizedDigits(if (startStr == endStr) startStr else "$startStr / $endStr", useArabicDigits)
        }
    }

    val weekdays = remember(settings.language) {
        when (settings.language) {
            AppLanguage.AR -> listOf("ن", "ث", "ر", "خ", "ج", "س", "ح")
            AppLanguage.FR -> listOf("L", "M", "M", "J", "V", "S", "D")
            AppLanguage.EN -> listOf("M", "T", "W", "T", "F", "S", "S")
            AppLanguage.ES -> listOf("L", "M", "X", "J", "V", "S", "D")
        }
    }

    val secondaryMonthTitle = remember(firstCell, primaryHijri, gregMonthSub, settings.language, useArabicDigits) {
        if (primaryHijri) gregMonthSub else formatLocalizedDigits(
            "${firstCell?.hijri?.monthName(settings.language.code).orEmpty()} ${firstCell?.hijri?.year ?: ""}",
            useArabicDigits
        )
    }

    val monthlyRows = remember(monthCells, settings, city, todayKey, useArabicDigits) {
        com.example.util.MonthlyPrayerExporter.buildMonthlyRows(
            settings = settings,
            city = city,
            days = monthCells.map { it.gregorianCal },
            todayKey = todayKey,
            useArabicDigits = useArabicDigits,
        )
    }

    val monthlyMeta = remember(settings, city, headerPrimaryTitle, secondaryMonthTitle, useArabicDigits) {
        com.example.util.MonthlyPrayerExporter.buildMonthlyMeta(
            settings = settings,
            city = city,
            monthTitle = headerPrimaryTitle,
            secondaryMonthTitle = secondaryMonthTitle,
            useArabicDigits = useArabicDigits,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Month navigation & Hijri <-> Gregorian primary toggle
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { monthOffset -= 1 }, modifier = Modifier.testTag("monthly_prev_btn")) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = pickLang(settings.language, "الشهر السابق", "Mois précédent", "Previous month", "Mes anterior"),
                            tint = SalaatGold
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = headerPrimaryTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = secondaryMonthTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { primaryHijri = !primaryHijri },
                        modifier = Modifier.testTag("monthly_swap_calendar_btn")
                    ) {
                        Icon(
                            Icons.Filled.SwapVert,
                            contentDescription = pickLang(settings.language, "تبديل الهجري والميلادي", "Basculer Hégirien / Grégorien", "Swap Hijri and Gregorian", "Cambiar Hégira / Gregoriano"),
                            tint = SalaatGoldBright
                        )
                    }
                    if (monthOffset != 0) {
                        IconButton(onClick = { monthOffset = 0 }) {
                            Icon(
                                Icons.Filled.Today,
                                contentDescription = pickLang(settings.language, "العودة لليوم", "Aujourd'hui", "Jump to today", "Ir a hoy"),
                                tint = SalaatGold
                            )
                        }
                    }
                    IconButton(onClick = { monthOffset += 1 }, modifier = Modifier.testTag("monthly_next_btn")) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = pickLang(settings.language, "الشهر التالي", "Mois suivant", "Next month", "Mes siguiente"),
                            tint = SalaatGold
                        )
                    }
                }
            }
        }

        // LOT 5: Metadata banner (city, method, Asr, High-Lat, offsets, Hijri offset) + Grid/Table + Share/PDF
        item {
            MonthlyMetaAndActionsCard(
                meta = monthlyMeta,
                rows = monthlyRows,
                lang = settings.language,
                showFullTable = showFullTable,
                onToggleTable = { showFullTable = it },
            )
        }

        if (showFullTable) {
            item {
                MonthlyFullTimetableCard(
                    rows = monthlyRows,
                    lang = settings.language,
                    onSelectRow = { row ->
                        val matched = monthCells.firstOrNull {
                            it.gregorianCal.get(Calendar.DAY_OF_MONTH) == row.gregorianDay &&
                                it.hijri.day == row.hijri.day
                        }
                        if (matched != null) {
                            selectedEpochDay = "${matched.gregorianCal.get(Calendar.YEAR)}-${matched.gregorianCal.get(Calendar.MONTH) + 1}-${matched.gregorianCal.get(Calendar.DAY_OF_MONTH)}"
                        }
                    },
                )
            }
        } else {
            // Weekday column headers + 7-column calendar cells
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEach { dayLbl ->
                                Text(
                                    text = dayLbl,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = SalaatGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val padded = List<MonthlyCalendarCell?>(leadingBlanks) { null } + monthCells
                        val rows = padded.chunked(7)
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (i in 0 until 7) {
                                    val cell = week.getOrNull(i)
                                    if (cell == null) {
                                        Spacer(modifier = Modifier.weight(1f).height(50.dp))
                                    } else {
                                        val cellKey = "${cell.gregorianCal.get(Calendar.YEAR)}-${cell.gregorianCal.get(Calendar.MONTH) + 1}-${cell.gregorianCal.get(Calendar.DAY_OF_MONTH)}"
                                        val isSelected = selectedCell == cell
                                        val primaryNum = if (primaryHijri) cell.hijri.day else cell.gregorianCal.get(Calendar.DAY_OF_MONTH)
                                        val secondaryNum = if (primaryHijri) cell.gregorianCal.get(Calendar.DAY_OF_MONTH) else cell.hijri.day

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clickable { selectedEpochDay = cellKey },
                                            shape = RoundedCornerShape(12.dp),
                                            color = when {
                                                cell.isToday -> SalaatGold
                                                isSelected -> SalaatGold.copy(alpha = 0.22f)
                                                else -> Color.Transparent
                                            },
                                            border = if (isSelected && !cell.isToday) {
                                                BorderStroke(1.2.dp, SalaatGold)
                                            } else null
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = primaryNum.formatLocalized(useArabicDigits),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (cell.isToday) Color(0xFF191202) else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = secondaryNum.formatLocalized(useArabicDigits),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 10.sp,
                                                    color = if (cell.isToday) Color(0xFF191202).copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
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
        }

        // Selected Date Prayer Times Breakdown Bar (matching 233008 bottom card)
        if (selectedCell != null && selectedPrayers != null) {
            item {
                val loc = Locale.forLanguageTag(settings.language.code)
                val gregTitle = formatLocalizedDigits(
                    SimpleDateFormat("EEEE d MMM yyyy", loc).apply { timeZone = tz }.format(selectedCell.gregorianCal.time),
                    useArabicDigits
                )
                val hijriTitle = selectedCell.hijri.format(settings.language.code, useArabicDigits)
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("monthly_selected_day_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = SalaatObsidianCard,
                    border = BorderStroke(1.dp, SalaatGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = hijriTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SalaatGoldBright
                            )
                            Text(
                                text = gregTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                        val itemsList = listOf(
                            PrayerName.FAJR to selectedPrayers.fajrMillis,
                            PrayerName.SUNRISE to selectedPrayers.sunriseMillis,
                            PrayerName.DHUHR to selectedPrayers.dhuhrMillis,
                            PrayerName.ASR to selectedPrayers.asrMillis,
                            PrayerName.MAGHRIB to selectedPrayers.maghribMillis,
                            PrayerName.ISHA to selectedPrayers.ishaMillis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            itemsList.forEach { (pName, ms) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = prayerDisplayName(pName, s),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SalaatGoldBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = formatLocalizedDigits(selectedPrayers.formatTimeLocalized(ms, settings.use24HourFormat, settings.language.code), useArabicDigits),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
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

@Composable
private fun QiblaCompassView(
    cityLat: Double,
    cityLng: Double,
    cityName: String,
    language: AppLanguage,
    useArabicDigits: Boolean,
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val qiblaBearing = remember(cityLat, cityLng) { PrayerTimeCalculator.qiblaBearingDegrees(cityLat, cityLng).toFloat() }
    val distanceKm = remember(cityLat, cityLng) { PrayerTimeCalculator.distanceToKaabaKm(cityLat, cityLng).toInt() }

    var azimuth by remember { mutableFloatStateOf(0f) }
    var lowAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var hasSensor by remember { mutableStateOf(true) }
    val animatedAzimuth by animateFloatAsState(targetValue = -azimuth, animationSpec = spring(), label = "azimuth")
    val view = LocalView.current

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(context, lifecycleOwner) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        hasSensor = rotSensor != null || (accel != null && mag != null)
        val gValues = FloatArray(3)
        val mValues = FloatArray(3)
        val rMat = FloatArray(9)
        val remapMat = FloatArray(9)
        val orient = FloatArray(3)
        var hasLast = false
        var smoothedDeg = 0f
        var registered = false

        fun updateSmoothed(rawDeg: Float) {
            val normalized = (rawDeg + 360f) % 360f
            if (!hasLast) {
                smoothedDeg = normalized
                hasLast = true
            } else {
                var delta = normalized - smoothedDeg
                while (delta > 180f) delta -= 360f
                while (delta < -180f) delta += 360f
                smoothedDeg = (smoothedDeg + delta * 0.18f + 360f) % 360f
            }
            azimuth = smoothedDeg
        }

        fun applyDisplayRemap(src: FloatArray, dst: FloatArray): FloatArray {
            val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                ?: view.display?.rotation
                ?: AndroidSurface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            return if (SensorManager.remapCoordinateSystem(src, axisX, axisY, dst)) dst else src
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, event.values)
                        val mapped = applyDisplayRemap(rMat, remapMat)
                        SensorManager.getOrientation(mapped, orient)
                        updateSmoothed(Math.toDegrees(orient[0].toDouble()).toFloat())
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gValues, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gValues, mValues)) {
                            val mapped = applyDisplayRemap(rMat, remapMat)
                            SensorManager.getOrientation(mapped, orient)
                            updateSmoothed(Math.toDegrees(orient[0].toDouble()).toFloat())
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, mValues, 0, 3)
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                lowAccuracy = accuracy
            }
        }

        fun registerSensors() {
            if (registered) return
            if (rotSensor != null) {
                registered = sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            } else if (accel != null && mag != null) {
                val okA = sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                val okM = sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
                registered = okA || okM
            }
        }

        fun unregisterSensors() {
            if (!registered) return
            sm.unregisterListener(listener)
            registered = false
        }

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            registerSensors()
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> registerSensors()
                Lifecycle.Event.ON_PAUSE -> unregisterSensors()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregisterSensors()
        }
    }

    val diffToQibla = abs(((azimuth - qiblaBearing + 540f) % 360f) - 180f)
    val aligned = hasSensor && diffToQibla < 8f
    val accentColor = LocalReadingVisuals.current.mushafBorder

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(170.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Box {
                Image(
                    painter = painterResource(id = R.drawable.img_kaaba_night),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                LocalReadingVisuals.current.heroScrimStart,
                            )
                        )
                    )
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                ) {
                    Text(cityName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        pickLang(
                            language,
                            "القبلة: ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° · ${distanceKm.formatLocalized(useArabicDigits)} كم ← الكعبة",
                            "Qibla : ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° · ${distanceKm.formatLocalized(useArabicDigits)} km → Kaaba",
                            "Qibla: ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° · ${distanceKm.formatLocalized(useArabicDigits)} km → Kaaba",
                            "Qibla: ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° · ${distanceKm.formatLocalized(useArabicDigits)} km → Kaaba"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
            }
        }

        if (!hasSensor) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        pickLang(
                            language,
                            "مستشعر البوصلة غير متوفر في هذا الجهاز. الاتجاه الجغرافي: ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° (${distanceKm.formatLocalized(useArabicDigits)} كم نحو الكعبة).",
                            "Capteur boussole absent sur cet appareil. Relèvement géographique : ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° (${distanceKm.formatLocalized(useArabicDigits)} km vers la Kaaba).",
                            "Compass sensor unavailable on this device. True bearing: ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° (${distanceKm.formatLocalized(useArabicDigits)} km toward the Kaaba).",
                            "Sensor de brújula no disponible en este dispositivo. Rumbo geográfico: ${qiblaBearing.toInt().formatLocalized(useArabicDigits)}° (${distanceKm.formatLocalized(useArabicDigits)} km hacia la Kaaba)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val outlineColor = MaterialTheme.colorScheme.outline
            val northColor = MaterialTheme.colorScheme.error
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f - 12f
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = if (aligned) AlignedGreen.copy(alpha = 0.14f) else primaryColor.copy(alpha = 0.06f),
                    radius = radius
                )
                drawCircle(
                    color = if (aligned) AlignedGreen else outlineColor.copy(alpha = 0.5f),
                    radius = radius,
                    style = Stroke(width = 4f)
                )
                rotate(degrees = if (hasSensor) animatedAzimuth else 0f, pivot = Offset(cx, cy)) {
                    drawLine(
                        color = northColor,
                        start = Offset(cx, cy - radius),
                        end = Offset(cx, cy - radius + 24f),
                        strokeWidth = 8f
                    )
                    rotate(degrees = qiblaBearing, pivot = Offset(cx, cy)) {
                        drawLine(
                            color = accentColor,
                            start = Offset(cx, cy),
                            end = Offset(cx, cy - radius + 28f),
                            strokeWidth = 10f
                        )
                        drawCircle(color = accentColor, radius = 16f, center = Offset(cx, cy - radius + 30f))
                    }
                }
                drawCircle(color = primaryColor, radius = 12f, center = Offset(cx, cy))
            }
            Text(
                text = if (aligned) pickLang(language, "✓ القبلة", "✓ QIBLA", "✓ QIBLA", "✓ QIBLA") else "${qiblaBearing.toInt().formatLocalized(useArabicDigits)}°",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (aligned) AlignedGreen else MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
            )
        }

        if (hasSensor && lowAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(s.qiblaCalibrationTip, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Text(s.qiblaCalibrationTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
