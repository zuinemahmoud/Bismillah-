package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.DrawableRes
import com.example.R
import com.example.ui.components.InlineTypographyBar
import com.example.ui.components.SoberGeometricMotifOverlay
import com.example.ui.components.SunnahMomentCard
import com.example.ui.components.TypographyQuickActions
import com.example.domain.SunnahMomentProvider
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.DailyInspirationCard
import com.example.domain.DailyInspirationProvider
import com.example.domain.DailyPrayerTimes
import com.example.domain.HijriDate
import com.example.domain.InspirationKind
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

/**
 * Clean top segmented switch between "Normal" (minimal daily screen)
 * and "Étudiant" (full existing study dashboard).
 */
@Composable
fun HomeModeSegmentedBar(
    activeMode: String,
    lang: AppLanguage,
    onSelectMode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isStudent = activeMode == "student"
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            HomeModeTabItem(
                selected = !isStudent,
                label = pickLang(lang, "عادي", "Normal", "Normal", "Normal"),
                icon = Icons.Outlined.Home,
                testTag = "home_mode_normal",
                modifier = Modifier.weight(1f),
                onClick = { onSelectMode("normal") },
            )
            HomeModeTabItem(
                selected = isStudent,
                label = pickLang(lang, "طالب علم", "Étudiant", "Student", "Estudiante"),
                icon = Icons.Filled.School,
                testTag = "home_mode_student",
                modifier = Modifier.weight(1f),
                onClick = { onSelectMode("student") },
            )
        }
    }
}

@Composable
private fun HomeModeTabItem(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Phase 2 — Minimalist, serene, high-contrast "Mode Normal" home screen.
 * Exact top-to-bottom structure:
 * 1. Next prayer & live countdown.
 * 2. Center rotating verified content (Hadith, Sîra linked to Hijri date, short Quranic stories).
 * 3. Three large sections: Coran, Hadith, Istighfar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NormalHomeView(
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    onSelectHomeMode: (String) -> Unit,
    onOpenQuranReader: (surah: Int, ayah: Int) -> Unit,
    onNavigateRoute: (String) -> Unit,
    onQuickIstighfarPlusOne: () -> Unit,
    typographyActions: TypographyQuickActions = TypographyQuickActions(
        onOpenPopup = { onNavigateRoute("quick_typography") }
    ),
    nearestMosqueSyncState: com.example.data.remote.NearestMosqueSyncState = com.example.data.remote.NearestMosqueSyncState.Idle,
    onSyncNearestMosque: () -> Unit = {},
    encyclopediaReadProphetIds: Set<String> = emptySet(),
    onMarkStoryRead: (String) -> Unit = {},
) {
    val s = LocalStrings.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val readingVisuals = LocalReadingVisuals.current
    val goldAccent = Color(0xFFD4AF37)
    var showInlineTypography by remember { mutableStateOf(false) }

    // Tick every second for crisp live countdown
    val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(1_000L)

    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters,
    ) { WorldRegionsCatalog.resolveActiveLocation(settings) }

    val hijri: HijriDate = remember(nowMs / 60_000L, settings.hijriOffsetDays, activeLoc.timeZoneId) {
        val c = Calendar.getInstance(TimeZone.getTimeZone(activeLoc.timeZoneId)).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
        }
        PrayerTimeCalculator.gregorianToHijri(c)
    }

    val daySeed = remember(hijri.year, hijri.month, hijri.day) {
        hijri.year * 400 + hijri.month * 32 + hijri.day
    }

    val fullPool = remember(hijri.month, hijri.day) { DailyInspirationProvider.buildPool(hijri) }
    var filterKind by remember { mutableStateOf<InspirationKind?>(null) }
    val activePool = remember(fullPool, filterKind) {
        if (filterKind == null) fullPool else fullPool.filter { it.kind == filterKind }
    }
    var currentCard by remember(activePool, daySeed) {
        mutableStateOf(DailyInspirationProvider.pickInitial(activePool, daySeed))
    }

    val (nextPrayerName, nextPrayerMs) = prayerTimes.nextPrayer(nowMs)
    val remainingSec = ((nextPrayerMs - nowMs).coerceAtLeast(0L) / 1_000L)
    val remH = remainingSec / 3600L
    val remM = (remainingSec % 3600L) / 60L
    val remS = remainingSec % 60L
    val countdownClock = fmt("%02d:%02d:%02d".format(remH, remM, remS))

    val nextPrayerLabel = when (nextPrayerName) {
        PrayerName.FAJR -> s.fajr
        PrayerName.SUNRISE -> s.sunrise
        PrayerName.DHUHR -> s.dhuhr
        PrayerName.ASR -> s.asr
        PrayerName.MAGHRIB -> s.maghrib
        PrayerName.ISHA -> s.isha
    }

    val progressFraction = remember(prayerTimes, nowMs) {
        val five = prayerTimes.listOfFive().map { it.second }
        val prevMs = five.lastOrNull { it <= nowMs } ?: (prayerTimes.fajrMillis - 8 * 3_600_000L)
        val totalSpan = (nextPrayerMs - prevMs).coerceAtLeast(60_000L).toFloat()
        ((nowMs - prevMs).coerceAtLeast(0L).toFloat() / totalSpan).coerceIn(0f, 1f)
    }

    val lastSurah = QuranCatalog.surahByNumber(settings.lastSurah) ?: QuranCatalog.allSurahs.first()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Subtle full-screen dark geometric motif backdrop
        Image(
            painter = painterResource(
                id = if (readingVisuals.isDark) R.drawable.img_bg_dark_motif else R.drawable.img_bg_geometric_lattice
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (readingVisuals.isDark) 0.55f else 0.08f),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Minimal top header + subtle motif backdrop + inline typography toggle + Normal / Étudiant toggle
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (readingVisuals.isDark) 0.72f else 0.85f)),
                    ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bg_geometric_lattice),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.11f),
                    )
                    SoberGeometricMotifOverlay(
                        color = goldAccent,
                        alpha = 0.18f,
                        showBottomCorner = false,
                        modifier = Modifier.matchParentSize(),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = hijri.format(lang.code, arabicDigits),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { showInlineTypography = !showInlineTypography },
                            modifier = Modifier.testTag("normal_home_typography_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FormatSize,
                                contentDescription = pickLang(
                                    lang,
                                    "التحكم في الخط",
                                    "Contrôle de l'écriture",
                                    "Font controls",
                                    "Control de escritura"
                                ),
                                tint = if (showInlineTypography) goldAccent else MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        IconButton(
                            onClick = { onNavigateRoute("settings") },
                            modifier = Modifier.testTag("normal_home_settings_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = s.settings,
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
                AnimatedVisibility(
                    visible = showInlineTypography,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
                ) {
                    InlineTypographyBar(
                        settings = settings,
                        actions = typographyActions,
                    )
                }
                HomeModeSegmentedBar(
                    activeMode = settings.homeMode,
                    lang = lang,
                    onSelectMode = onSelectHomeMode,
                )
            }
        }

        // 1. NEXT PRAYER & LIVE COUNTDOWN (sleek dark starry desert photo & subtle motif)
        item {
            val heroGradient = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0A0B0E).copy(alpha = 0.42f),
                    Color(0xFF0D0B08).copy(alpha = 0.80f),
                )
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigateRoute("prayer") }
                    .testTag("normal_home_prayer_card"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_card_desert_stars),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.72f),
                    )
                    SoberGeometricMotifOverlay(
                        color = goldAccent,
                        alpha = 0.14f,
                        showBottomCorner = true,
                        modifier = Modifier.matchParentSize(),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroGradient)
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        com.example.ui.components.NearestMosqueBadgePill(
                            activeLoc = activeLoc,
                            syncState = nearestMosqueSyncState,
                            lang = lang,
                            useArabicDigits = arabicDigits,
                            goldAccent = goldAccent,
                            onClick = onSyncNearestMosque,
                            modifier = Modifier.weight(1f, fill = false),
                            testTag = "normal_home_mosque_badge",
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.28f),
                        ) {
                            Text(
                                text = s.nextPrayer,
                                style = MaterialTheme.typography.labelMedium,
                                color = goldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = nextPrayerLabel,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF6D982),
                            )
                            Text(
                                text = pickLang(
                                    lang,
                                    "المتبقي على الأذان",
                                    "Temps restant",
                                    "Time remaining",
                                    "Tiempo restante"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                        Text(
                            text = fmt(prayerTimes.formatTimeLocalized(nextPrayerMs, settings.use24HourFormat, lang.code)),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = countdownClock,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = goldAccent,
                        trackColor = Color.White.copy(alpha = 0.25f),
                    )
                    }
                }
            }
        }

        // 1b. CONTEXTUAL SUNNAH MOMENT (Matin / Soir / Vendredi Sourate Al-Kahf / Nuit)
        item {
            val activeSunnahMoment = remember(prayerTimes, nowMs / 60_000L, activeLoc.timeZoneId) {
                SunnahMomentProvider.currentMoment(
                    prayerTimes = prayerTimes,
                    nowMs = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                )
            }
            SunnahMomentCard(
                moment = activeSunnahMoment,
                lang = lang,
                onOpenQuran = onOpenQuranReader,
                onNavigateRoute = onNavigateRoute,
            )
        }

        // 1c. RAMADAN (shown in Simple mode only within 3-4 months or active) & HAJJ/OMRA QUICK ACCESS CARDS
        item {
            com.example.ui.components.SeasonalModulesRow(
                prayerTimes = prayerTimes,
                timeZoneId = activeLoc.timeZoneId,
                hijriOffsetDays = settings.hijriOffsetDays,
                nowMs = nowMs,
                lang = lang,
                useArabicIndic = arabicDigits,
                onOpenRamadan = { onNavigateRoute("ramadan") },
                onOpenHajjUmrah = { onNavigateRoute("hajj_umrah") },
                homeMode = settings.homeMode,
            )
        }

        // 1d. SPÉCIAL RAMADAN BANNER (Simple mode: ONLY when Ramadan is within ~3-4 months or active)
        item {
            val ramadanMoment = remember(prayerTimes, nowMs / 60_000L, activeLoc.timeZoneId, settings.hijriOffsetDays) {
                com.example.domain.RamadanCalculator.computeMoment(
                    prayerTimes = prayerTimes,
                    nowMs = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                    hijriOffsetDays = settings.hijriOffsetDays,
                )
            }
            if (com.example.domain.RamadanCalculator.shouldShowRamadanModule(settings.homeMode, ramadanMoment) &&
                com.example.domain.RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)
            ) {
                com.example.ui.components.SpecialRamadanBanner(
                    ramadanMoment = ramadanMoment,
                    lang = lang,
                    useArabicIndic = arabicDigits,
                    onOpenRamadan = { onNavigateRoute("ramadan") },
                    onOpenRamadanGuide = { onNavigateRoute("ramadan_guide") },
                    onOpenLearning = { onNavigateRoute("learning") },
                )
            }
        }

        // 2. CENTER: VERIFIED RANDOM CONTENT (Hadith, Hijri-linked Sîra, Short Stories)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pickLang(
                            lang,
                            "فائدة اليوم الموثّقة",
                            "Lecture vérifiée du moment",
                            "Verified Daily Reading",
                            "Lectura verificada del momento"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    OutlinedButton(
                        onClick = {
                            currentCard = DailyInspirationProvider.pickNextRandom(activePool, currentCard?.id)
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("normal_home_shuffle_btn"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "تغيير", "Autre", "Next", "Otro"))
                    }
                }

                // Category filter chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = filterKind == null,
                        onClick = { filterKind = null },
                        label = { Text(pickLang(lang, "الكل", "Tout", "All", "Todo")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    FilterChip(
                        selected = filterKind == InspirationKind.HADITH,
                        onClick = { filterKind = InspirationKind.HADITH },
                        label = { Text(pickLang(lang, "أحاديث", "Hadiths", "Hadiths", "Hadices")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    FilterChip(
                        selected = filterKind == InspirationKind.SIRA_DATE,
                        onClick = { filterKind = InspirationKind.SIRA_DATE },
                        label = { Text(pickLang(lang, "السيرة", "Sîra", "Sira", "Sira")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    FilterChip(
                        selected = filterKind == InspirationKind.PROPHET_STORY,
                        onClick = { filterKind = InspirationKind.PROPHET_STORY },
                        label = { Text(pickLang(lang, "قصص", "Récits", "Stories", "Relatos")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }

                val card = currentCard
                if (card == null) {
                    // Mandatory honesty slot when no verified source matches
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = pickLang(
                                    lang,
                                    "لا يوجد محتوى موثّق لهذا التصنيف حاليًا.",
                                    "Aucune source vérifiée disponible pour cette sélection pour le moment.",
                                    "No verified source is currently available for this filter.",
                                    "No hay fuente verificada disponible para este filtro."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = card,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                        label = "normal_inspiration_card",
                    ) { shown: DailyInspirationCard ->
                        val cardBackdropRes = when (shown.kind) {
                            InspirationKind.HADITH -> R.drawable.img_card_hadith_book
                            InspirationKind.SIRA_DATE -> R.drawable.img_card_sira_lantern
                            InspirationKind.PROPHET_STORY -> R.drawable.img_card_desert_stars
                        }
                        val cardScrim = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (readingVisuals.isDark) 0.72f else 0.88f),
                                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (readingVisuals.isDark) 0.90f else 0.95f),
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("normal_home_inspiration_card"),
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = cardBackdropRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .alpha(if (readingVisuals.isDark) 0.36f else 0.16f),
                                )
                                SoberGeometricMotifOverlay(
                                    color = goldAccent,
                                    alpha = 0.13f,
                                    showBottomCorner = false,
                                    modifier = Modifier.matchParentSize(),
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(cardScrim)
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = cardBackdropRes),
                                            contentDescription = shown.kindBadge(lang),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp)),
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                imageVector = when (shown.kind) {
                                                    InspirationKind.HADITH -> Icons.Outlined.AutoStories
                                                    InspirationKind.SIRA_DATE -> Icons.Outlined.HistoryEdu
                                                    InspirationKind.PROPHET_STORY -> Icons.AutoMirrored.Filled.MenuBook
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(14.dp),
                                            )
                                                Text(
                                                    text = shown.kindBadge(lang),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val shareText = buildString {
                                                appendLine(shown.title(lang))
                                                appendLine()
                                                appendLine(shown.body(lang))
                                                appendLine()
                                                append("${shown.reference(lang)} — ${shown.authenticity(lang)}")
                                            }
                                            runCatching {
                                                val send = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(send, null))
                                            }
                                        },
                                        modifier = Modifier.testTag("normal_home_share_btn"),
                                    ) {
                                        Icon(
                                            Icons.Filled.Share,
                                            contentDescription = pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                Text(
                                    text = shown.title(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )

                                if (lang == AppLanguage.AR) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = shown.bodyAr,
                                            fontFamily = readingVisuals.arabicFontChoice.toFontFamily(),
                                            fontSize = (settings.arabicFontSizeSp * 0.85f).coerceIn(18f, 36f).sp,
                                            lineHeight = (settings.arabicFontSizeSp * 0.85f * settings.lineHeightMultiplier).coerceIn(28f, 78f).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                } else {
                                    Text(
                                        text = shown.body(lang),
                                        style = MaterialTheme.typography.bodyLarge,
                                        lineHeight = 25.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                // Mandatory verifiable reference & authenticity grading row
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "${shown.reference(lang)} · ${shown.authenticity(lang)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }

                                val isProphetStory = shown.kind == InspirationKind.PROPHET_STORY
                                val isStoryAlreadyRead = isProphetStory && (
                                    shown.id in settings.readQuranStoryIds || shown.id in encyclopediaReadProphetIds
                                )
                                if (shown.quranTarget != null || isProphetStory) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        shown.quranTarget?.let { (surahNum, ayahNum) ->
                                            Button(
                                                onClick = { onOpenQuranReader(surahNum, ayahNum) },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.heightIn(min = 48.dp),
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    fmt(
                                                        pickLang(
                                                            lang,
                                                            "قراءة السورة ($surahNum:$ayahNum)",
                                                            "Ouvrir le verset ($surahNum:$ayahNum)",
                                                            "Open verse ($surahNum:$ayahNum)",
                                                            "Abrir versículo ($surahNum:$ayahNum)"
                                                        )
                                                    )
                                                )
                                            }
                                        }
                                        if (isProphetStory) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (!isStoryAlreadyRead) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onMarkStoryRead(shown.id)
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("normal_home_mark_story_read_btn"),
                                            ) {
                                                Icon(
                                                    imageVector = if (isStoryAlreadyRead) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (isStoryAlreadyRead) Color(0xFF34A87F) else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (isStoryAlreadyRead) {
                                                        pickLang(lang, "مقروء", "Lu", "Read", "Leído")
                                                    } else {
                                                        pickLang(lang, "تحديد كمقروء", "Marquer lu", "Mark read", "Marcar leído")
                                                    },
                                                    color = if (isStoryAlreadyRead) Color(0xFF34A87F) else MaterialTheme.colorScheme.primary,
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
        }

        // 3. THREE LARGE SECTIONS: CORAN, HADITH, ISTIGHFAR
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = pickLang(lang, "الأبواب الأساسية", "Essentiels du quotidien", "Daily Essentials", "Esenciales diarios"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                // Coran
                NormalPrimarySectionCard(
                    title = s.navQuran,
                    subtitle = fmt(
                        pickLang(
                            lang,
                            "متابعة القراءة: ${lastSurah.nameArabic} · صفحة ${settings.lastPage}",
                            "Continuer : ${lastSurah.nameLatin} · page ${settings.lastPage}",
                            "Continue: ${lastSurah.nameLatin} · page ${settings.lastPage}",
                            "Continuar: ${lastSurah.nameLatin} · página ${settings.lastPage}"
                        )
                    ),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accentColor = MaterialTheme.colorScheme.primary,
                    backdropRes = R.drawable.img_quran_mushaf_banner,
                    testTag = "normal_home_section_quran",
                    onClick = { onNavigateRoute("quran") },
                )

                // Hadith
                NormalPrimarySectionCard(
                    title = pickLang(lang, "الحديث النبوي", "Hadith", "Hadith", "Hadiz"),
                    subtitle = pickLang(
                        lang,
                        "صحيح البخاري، مسلم، الموطأ، الأربعون النووية",
                        "Sahih Al-Bukhari, Muslim, Muwatta, An-Nawawi",
                        "Sahih Al-Bukhari, Muslim, Muwatta, An-Nawawi",
                        "Sahih Al-Bujari, Muslim, Muwatta, An-Nawawi"
                    ),
                    icon = Icons.AutoMirrored.Filled.LibraryBooks,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    backdropRes = R.drawable.img_card_hadith_book,
                    testTag = "normal_home_section_hadith",
                    onClick = { onNavigateRoute("hadith") },
                )

                // Istighfar (with moody lantern photo backdrop, rounded thumbnail, motif & 1-tap counter)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("normal_home_section_istighfar"),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_card_sira_lantern),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(if (readingVisuals.isDark) 0.28f else 0.14f),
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
                                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.90f),
                                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f),
                                        )
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateRoute("tasbih") },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_card_sira_lantern),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.30f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Filled.TouchApp,
                                            contentDescription = null,
                                            tint = Color(0xFFF6D982),
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = pickLang(lang, "الاستغفار والذكر", "Istighfar", "Istighfar", "Istighfar"),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
                                            "Astaghfirullah al-'Azim wa atubu ilayh",
                                            "Astaghfirullah al-'Azim wa atubu ilayh",
                                            "Astaghfirullah al-'Azim wa atubu ilayh"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Text(
                                text = fmt("${settings.tasbihCount}/${settings.tasbihTarget}"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onQuickIstighfarPlusOne()
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("normal_home_istighfar_plus_btn"),
                            ) {
                                Text(
                                    text = pickLang(lang, "أستغفر الله (+١)", "Astaghfirullah (+1)", "Astaghfirullah (+1)", "Astaghfirullah (+1)"),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            OutlinedButton(
                                onClick = { onNavigateRoute("tasbih") },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(s.tasbih)
                            }
                        }
                        }
                    }
                }
            }
        }

        // 4. Compact live progress dashboard preview card
        item {
            DashboardPreviewCard(
                settings = settings,
                encyclopediaReadProphetIds = encyclopediaReadProphetIds,
                onClick = { onNavigateRoute("dashboard") },
            )
        }
        }
    }
}

@Composable
private fun NormalPrimarySectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    @DrawableRes backdropRes: Int,
    testTag: String,
    onClick: () -> Unit,
) {
    val goldAccent = Color(0xFFD4AF37)
    val scrim = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.78f),
        )
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.30f),
            )
            SoberGeometricMotifOverlay(
                color = goldAccent,
                alpha = 0.14f,
                showBottomCorner = false,
                modifier = Modifier.matchParentSize(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scrim)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = backdropRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.34f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = Color(0xFFF6D982), modifier = Modifier.size(24.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
