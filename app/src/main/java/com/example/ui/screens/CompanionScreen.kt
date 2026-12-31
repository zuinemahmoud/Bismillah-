package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MemorizationProgressEntity
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PropheticCompanionModel
import com.example.domain.PropheticCompanionModel.PropheticMoment
import com.example.domain.PropheticCompanionModel.PropheticSunnahCategory
import com.example.domain.PropheticCompanionModel.PropheticSunnahItem
import com.example.domain.PropheticCompanionModel.RitualType
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import java.util.Calendar

@Composable
fun CompanionScreen(
    settings: UserSettings,
    memorization: List<MemorizationProgressEntity>,
    prayerTimes: DailyPrayerTimes? = null,
    onToggleDailyTask: (String) -> Unit = {},
    onOpenQuranSurah: (Int) -> Unit = {},
    onNavigateRoute: (String) -> Unit,
) {
    val s = LocalStrings.current
    val lang = settings.language

    val cal = remember { Calendar.getInstance() }
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val isFriday = dayOfWeek == Calendar.FRIDAY
    val isMondayOrThursday = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY

    val hijriDate = remember(settings.hijriOffsetDays) {
        val adjustedCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
        }
        PrayerTimeCalculator.gregorianToHijri(adjustedCal)
    }
    val isWhiteDays = hijriDate.day in 13..15

    // Real-time autonomous moment of the day
    val activeMoment = remember(cal, prayerTimes) {
        PropheticCompanionModel.resolveCurrentMoment(cal, prayerTimes)
    }

    // Filter relevant Sunan for today
    val relevantSunan = remember(isFriday, isMondayOrThursday) {
        PropheticCompanionModel.getRelevantSunanForToday(isFriday, isMondayOrThursday)
    }

    // Emulation score calculation
    val emulationScore = remember(settings.dailyTasksChecked, relevantSunan) {
        PropheticCompanionModel.computeEmulationScore(settings.dailyTasksChecked, relevantSunan)
    }

    // Category filter state
    var selectedCategory by remember { mutableStateOf(PropheticSunnahCategory.ALL) }

    // Instant Sunnah inspiration randomizer state
    var instantSunnahIndex by remember { mutableIntStateOf(0) }
    val currentInstantSunnah = remember(instantSunnahIndex) {
        PropheticCompanionModel.instantSunanList[instantSunnahIndex % PropheticCompanionModel.instantSunanList.size]
    }

    // Guided ritual dialog state
    var activeRitualDialog by remember { mutableStateOf<RitualType?>(null) }

    val totalAyahsMemorized = remember(memorization) { memorization.sumOf { it.ayahsMemorized } }

    val filteredSunan = remember(selectedCategory, relevantSunan) {
        if (selectedCategory == PropheticSunnahCategory.ALL) relevantSunan
        else relevantSunan.filter { it.category == selectedCategory }
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_card_hadith_book,
        darkAlpha = 0.22f,
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("companion_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- 1. EN-TÊTE PROPHÉTIQUE & DATE HÉGIRIENNE ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = pickLang(lang, "الرفيق النبوي", "Compagnon Prophétique", "Prophetic Companion", "Compañero Profético"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "على خُلق وسُنَّة رسول الله ﷺ",
                                "Suivre les pas du Prophète Muhammad ﷺ",
                                "Following the footsteps of Prophet Muhammad ﷺ",
                                "Siguiendo los pasos del Profeta Muhammad ﷺ"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Hijri Date Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = hijriDate.format(lang.code, settings.useArabicIndicNumerals),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Special Days Badges (Friday, Fasting Monday/Thursday, White Days)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isFriday) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    pickLang(
                                        lang,
                                        "يوم الجمعة المبارك · سورة الكهف والصلاة على النبي ﷺ",
                                        "Vendredi béni · Al-Kahf & Salawat",
                                        "Blessed Friday · Al-Kahf & Salawat",
                                        "Viernes bendito · Al-Kahf y Salawat"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    if (isMondayOrThursday) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.SelfImprovement, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    pickLang(
                                        lang,
                                        "سنة الصيام (عرض الأعمال)",
                                        "Jour de jeûne recommandé",
                                        "Recommended Fasting Day",
                                        "Día de ayuno recomendado"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    if (isWhiteDays) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                        ) {
                            Text(
                                formatLocalizedDigits(
                                    pickLang(
                                        lang,
                                        "الأيام البيض (13-15)",
                                        "Jours Blancs (13-15)",
                                        "White Days (13-15)",
                                        "Días Blancos (13-15)"
                                    ),
                                    settings.useArabicIndicNumerals
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // ---- 1b. SPÉCIAL RAMADAN (quand actif ou proche 3-4 mois) ----
        item {
            val activeLoc = remember(settings.selectedCityId, settings.useCustomLocation, settings.customTimeZoneId) {
                com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
            }
            val nowMs = remember { System.currentTimeMillis() }
            val effectiveTimes = prayerTimes ?: DailyPrayerTimes(
                imsakMillis = nowMs,
                fajrMillis = nowMs,
                sunriseMillis = nowMs,
                dhuhrMillis = nowMs,
                asrMillis = nowMs,
                maghribMillis = nowMs,
                ishaMillis = nowMs,
                iftarMillis = nowMs,
                timeZoneId = activeLoc.timeZoneId,
                method = com.example.domain.PrayerMethod.MWL,
            )
            val ramadanMoment = remember(effectiveTimes, settings.hijriOffsetDays, activeLoc.timeZoneId) {
                com.example.domain.RamadanCalculator.computeMoment(
                    prayerTimes = effectiveTimes,
                    nowMs = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                    hijriOffsetDays = settings.hijriOffsetDays,
                )
            }
            if (com.example.domain.RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)) {
                com.example.ui.components.SpecialRamadanBanner(
                    ramadanMoment = ramadanMoment,
                    lang = lang,
                    useArabicIndic = settings.useArabicIndicNumerals,
                    onOpenRamadan = { onNavigateRoute("ramadan") },
                    onOpenRamadanGuide = { onNavigateRoute("ramadan_guide") },
                    onOpenLearning = { onNavigateRoute("learning") },
                )
            }
        }

        // ---- 2. CARTE AUTONOME DU MOMENT PRÉSENT (Instant Prophétique) ----
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prophetic_moment_card"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val momentIcon = when (activeMoment) {
                                PropheticMoment.FAJR_BUKUR -> Icons.Filled.WbSunny
                                PropheticMoment.DUHA_KASB -> Icons.Filled.WbSunny
                                PropheticMoment.ZAWAL_QAYLULA -> Icons.Filled.WbSunny
                                PropheticMoment.ASR_MASA -> Icons.Filled.WbSunny
                                PropheticMoment.MAGHRIB_ISHA -> Icons.Filled.Nightlight
                                PropheticMoment.LAYL_WITR -> Icons.Filled.Bedtime
                            }
                            Icon(momentIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = pickLang(lang, "لحظتك النبوية الحالية", "En ce moment prophétique", "Current Prophetic Phase", "Fase Profética Actual"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Badge
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = formatLocalizedDigits(activeMoment.title(lang), settings.useArabicIndicNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Hadith Quote for this moment
                    Text(
                        text = formatLocalizedDigits(activeMoment.hadithQuote(lang), settings.useArabicIndicNumerals),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = formatLocalizedDigits(activeMoment.hadithSource, settings.useArabicIndicNumerals),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )

                    // Immediate Action Button
                    val isActionChecked = activeMoment.priorityActionKey in settings.dailyTasksChecked
                    Button(
                        onClick = {
                            if (activeMoment.recommendedSurah != null) {
                                onOpenQuranSurah(activeMoment.recommendedSurah)
                            } else if (activeMoment.priorityRoute.isNotBlank()) {
                                onNavigateRoute(activeMoment.priorityRoute)
                            } else {
                                onToggleDailyTask(activeMoment.priorityActionKey)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("moment_priority_action_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isActionChecked) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = activeMoment.priorityActionTitle(lang) + if (isActionChecked) " (✓)" else "",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ---- 3. JAUGE D'ÉMULATION PROPHÉTIQUE DU JOUR ----
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("emulation_score_card"),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = pickLang(lang, "مؤشر الاتباع النبوي اليومي", "Fidélité à la Sunnah aujourd'hui", "Daily Prophetic Emulation", "Emulación Profética Diaria"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = emulationScore.rank(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Percentage pill
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = formatLocalizedDigits(
                                    if (lang == AppLanguage.AR) "${emulationScore.percentage}٪" else "${emulationScore.percentage}%",
                                    settings.useArabicIndicNumerals
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { emulationScore.percentage / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )

                    // Summary Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${emulationScore.checkedCount.formatLocalized(settings.useArabicIndicNumerals)} / ${emulationScore.totalCount.formatLocalized(settings.useArabicIndicNumerals)} ${pickLang(lang, "سُنّة مكتملة", "Sunan accomplies", "Sunan completed", "Sunan completadas")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "${emulationScore.rawatibCompleted.formatLocalized(settings.useArabicIndicNumerals)}/${emulationScore.totalRawatib.formatLocalized(settings.useArabicIndicNumerals)} ${pickLang(lang, "رواتب (قصر الجنة)", "Rawâtib (Palais)", "Rawatib (Palace)", "Rawatib (Palacio)")}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (emulationScore.hasCompletedRawatibPalace) FontWeight.Bold else FontWeight.Normal,
                            color = if (emulationScore.hasCompletedRawatibPalace) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Encouraging Hadith
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = formatLocalizedDigits(emulationScore.encouragement(lang), settings.useArabicIndicNumerals),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // ---- 4. INSPIRATION PROPHÉTIQUE INSTANTANÉE ("Une Sunnah maintenant 🎲") ----
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("instant_sunnah_card"),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = pickLang(lang, "سنة نبوية فورية للإحياء", "Une Sunnah à appliquer maintenant", "Instant Sunnah to Revive", "Una Sunnah para aplicar ahora"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        // Next Inspiration Button (Dice)
                        OutlinedButton(
                            onClick = { instantSunnahIndex++ },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("draw_instant_sunnah_btn")
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(pickLang(lang, "أخرى", "Autre", "Next", "Otra"), style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Text(
                        text = formatLocalizedDigits(currentInstantSunnah.title(lang), settings.useArabicIndicNumerals),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    Text(
                        text = formatLocalizedDigits(currentInstantSunnah.prompt(lang), settings.useArabicIndicNumerals),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                    )

                    Text(
                        text = formatLocalizedDigits(currentInstantSunnah.hadithProof, settings.useArabicIndicNumerals),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // ---- 5. RITUELS GUIDÉS PAS-À-PAS DU PROPHÈTE ﷺ ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitleRow(
                    title = pickLang(lang, "الأدلة والطقوس النبوية الموجهة", "Rituels Prophétiques Guidés", "Guided Prophetic Rituals", "Rituales Proféticos Guiados")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Sleep Ritual Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeRitualDialog = RitualType.SLEEP }
                            .testTag("sleep_ritual_btn"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                pickLang(lang, "سُنّة النوم", "Coucher Prophétique", "Prophetic Sleep", "Sueño Profético"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                formatLocalizedDigits(
                                    pickLang(lang, "6 خطوات نبوية قبل النوم", "6 étapes avant de dormir", "6 steps before sleep", "6 pasos antes de dormir"),
                                    settings.useArabicIndicNumerals
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Friday Ritual Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeRitualDialog = RitualType.FRIDAY }
                            .testTag("friday_ritual_btn"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                pickLang(lang, "سُنّة الجمعة", "Vendredi Prophétique", "Prophetic Friday", "Viernes Profético"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                formatLocalizedDigits(
                                    pickLang(lang, "5 خطوات لبركة الجمعة", "5 étapes pour le Vendredi", "5 steps for Friday", "5 pasos para el Viernes"),
                                    settings.useArabicIndicNumerals
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // ---- 6. FILTRES DES SUNAN DU PROPHÈTE ﷺ ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitleRow(
                    title = pickLang(lang, "برنامج السنن اليومية", "Programme des Sunan quotidiennes", "Daily Sunnah Program", "Programa Diario de la Sunnah")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PropheticSunnahCategory.entries.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label(lang), style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_sunnah_${cat.id}")
                        )
                    }
                }
            }
        }

        // ---- 7. LISTE DES SUNAN AVEC CASES À COCHER & RACCOURCIS ----
        items(filteredSunan, key = { it.id }) { item ->
            val isChecked = item.id in settings.dailyTasksChecked

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDailyTask(item.id) }
                    .testTag("sunnah_item_${item.id}"),
                shape = RoundedCornerShape(16.dp),
                color = if (isChecked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    if (isChecked) 1.dp else 0.6.dp,
                    if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                if (isChecked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = formatLocalizedDigits(item.title(lang), settings.useArabicIndicNumerals),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isChecked) FontWeight.Bold else FontWeight.SemiBold
                                )
                                if (item.isRawatib) {
                                    Text(
                                        text = formatLocalizedDigits(
                                            pickLang(
                                                lang,
                                                "من السنن الرواتب (12 ركعة لبناء بيت في الجنة)",
                                                "Sunnah Rawâtib (Palais au Paradis)",
                                                "Rawatib Sunnah (Palace in Jannah)",
                                                "Sunnah Rawatib (Palacio en el Paraíso)"
                                            ),
                                            settings.useArabicIndicNumerals
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // Direct Action Shortcut Button (if applicable)
                        if (item.actionRoute != null || item.actionSurah != null) {
                            IconButton(
                                onClick = {
                                    if (item.actionSurah != null) {
                                        onOpenQuranSurah(item.actionSurah)
                                    } else if (item.actionRoute != null) {
                                        onNavigateRoute(item.actionRoute)
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                val actionIcon: ImageVector = when (item.actionRoute) {
                                    "tasbih" -> Icons.Filled.TouchApp
                                    "quran" -> Icons.AutoMirrored.Filled.MenuBook
                                    "library" -> Icons.Filled.AutoStories
                                    "prayers" -> Icons.Filled.WbSunny
                                    "calendar" -> Icons.Filled.CalendarMonth
                                    "zakat" -> Icons.Filled.Calculate
                                    else -> Icons.AutoMirrored.Filled.ArrowForward
                                }
                                Icon(
                                    actionIcon,
                                    contentDescription = pickLang(lang, "فتح", "Ouvrir", "Open", "Abrir"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Description & Virtue
                    Text(
                        text = formatLocalizedDigits(item.description(lang), settings.useArabicIndicNumerals),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Hadith Proof
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = formatLocalizedDigits(item.hadithProof, settings.useArabicIndicNumerals),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // ---- 8. CENTRE D'OUTILS ET ACCÈS RAPIDES ----
        item {
            SectionTitleRow(title = s.quickTools)
        }
        item {
            val rows = listOf(
                Triple("podcasts", pickLang(lang, "البودكاست والقصص الإسلامية", "Podcasts & Histoires islamiques", "Islamic Podcasts & Stories", "Pódcasts e Historias Islámicas"), Icons.Filled.Podcasts),
                Triple("encyclopedia", pickLang(lang, "موسوعة الإسلام", "Encyclopédie islamique", "Islamic Encyclopedia", "Enciclopedia Islámica"), Icons.Filled.AutoStories),
                Triple("calendar", s.hijriCalendar, Icons.Filled.CalendarMonth),
                Triple("ramadan", pickLang(lang, "رمضان (الصيام والختمة وزكاة الفطر)", "Module Ramadan (Jeûne, Khatm & Fitr)", "Ramadan Hub (Fast, Khatm & Fitr)", "Módulo Ramadán"), Icons.Filled.NightsStay),
                Triple("hajj_umrah", pickLang(lang, "الحج والعمرة (مناسك وعدّاد الطواف)", "Hajj & Omra (Guide & Compteurs)", "Hajj & Umrah (Guide & Counters)", "Hajj y Umrah"), Icons.Filled.Mosque),
                Triple("learning", pickLang(lang, "التعلم التفاعلي (الوضوء والصلاة والاختبارات)", "Apprentissage (Ablutions, Prière & Quiz)", "Learning (Wudu, Prayer & Quiz)", "Aprendizaje (Wudu, Oración y Quiz)"), Icons.Filled.School),
                Triple("tajwid", s.tajwid, Icons.Filled.Palette),
                Triple("memorization", s.memorization, Icons.Filled.RecordVoiceOver),
                Triple("tasbih", s.tasbih, Icons.Filled.TouchApp),
                Triple("asma", s.asmaUlHusna, Icons.Filled.Star),
                Triple("zakat", s.zakat, Icons.Filled.Calculate),
                Triple("audio_hub", s.radio, Icons.Filled.Radio),
                Triple("widgets", pickLang(lang, "استوديو الودجات الشفافة المتحركة", "Studio de Widgets Transparents", "Animated Glass Widgets", "Estudio de Widgets Transparentes"), Icons.Filled.Star),
                Triple("mosques", s.mosques, Icons.Filled.Mosque),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { (route, label, icon) ->
                    ToolNavRow(icon = icon, label = label) { onNavigateRoute(route) }
                }
            }
        }

        // ---- 9. MÉMORISATION DU CORAN HIFZ ----
        if (memorization.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateRoute("memorization") },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = formatLocalizedDigits(
                                pickLang(
                                    lang,
                                    "حفظ القرآن الكريم (${memorization.size} سورة)",
                                    "Mémorisation du Coran (${memorization.size} sourates)",
                                    "Quran Memorization (${memorization.size} surahs)",
                                    "Memorización del Corán (${memorization.size} suras)"
                                ),
                                settings.useArabicIndicNumerals
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${totalAyahsMemorized.formatLocalized(settings.useArabicIndicNumerals)} ${pickLang(lang, "آية مسجلة في المراجعة · اضغط للفتح", "versets enregistrés en suivi Hifz · Toucher pour ouvrir", "verses tracked in review · Tap to open", "aleyas registradas en repaso · Toca para abrir")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // ---- RITUAL DIALOG (Sleep or Friday step-by-step modal) ----
    activeRitualDialog?.let { ritualType ->
        val steps = if (ritualType == RitualType.SLEEP) PropheticCompanionModel.sleepRitualSteps else PropheticCompanionModel.fridayRitualSteps
        val title = if (ritualType == RitualType.SLEEP) {
            pickLang(lang, "دليل سُنَّة النوم النبوية", "Le Coucher Prophétique (Pas-à-pas)", "The Prophetic Sleep Guide", "Guía del Sueño Profético")
        } else {
            pickLang(lang, "دليل سُنَّة يوم الجمعة المبارك", "Le Vendredi Prophétique (Pas-à-pas)", "The Prophetic Friday Guide", "Guía del Viernes Profético")
        }

        AlertDialog(
            onDismissRequest = { activeRitualDialog = null },
            confirmButton = {
                Button(
                    onClick = { activeRitualDialog = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(pickLang(lang, "تم الاستفادة والحمد لله", "Fermer & Appliquer", "Close & Apply", "Cerrar y aplicar"))
                }
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { activeRitualDialog = null }) {
                        Icon(Icons.Filled.Close, contentDescription = s.close)
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(steps, key = { it.order }) { step ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = step.order.formatLocalized(settings.useArabicIndicNumerals),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = step.title(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = formatLocalizedDigits(step.detail(lang), settings.useArabicIndicNumerals),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (step.dhikrTextAr != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ) {
                                        Text(
                                            text = step.dhikrTextAr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = formatLocalizedDigits(step.source, settings.useArabicIndicNumerals),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            shape = RoundedCornerShape(10.dp)
        )
    }
    }
}

@Composable
private fun ToolNavRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
