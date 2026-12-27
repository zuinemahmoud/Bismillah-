package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AutoStories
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
) {
    val s = LocalStrings.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val readingVisuals = LocalReadingVisuals.current
    val goldAccent = Color(0xFFD4AF37)

    // Tick every second for crisp live countdown
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Minimal top header + Normal / Étudiant toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                HomeModeSegmentedBar(
                    activeMode = settings.homeMode,
                    lang = lang,
                    onSelectMode = onSelectHomeMode,
                )
            }
        }

        // 1. NEXT PRAYER & LIVE COUNTDOWN
        item {
            val heroGradient = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
                    Color(0xFF0E2B24),
                )
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onNavigateRoute("prayer") }
                    .testTag("normal_home_prayer_card"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.55f)),
            ) {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = goldAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = activeLoc.cityLabel(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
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
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("normal_home_inspiration_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                                            fontSize = 21.sp,
                                            lineHeight = 36.sp,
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
                    testTag = "normal_home_section_hadith",
                    onClick = { onNavigateRoute("hadith") },
                )

                // Istighfar (with 1-tap inline counter + full Tasbih screen shortcut)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("normal_home_section_istighfar"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Filled.TouchApp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(26.dp),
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
}

@Composable
private fun NormalPrimarySectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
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
