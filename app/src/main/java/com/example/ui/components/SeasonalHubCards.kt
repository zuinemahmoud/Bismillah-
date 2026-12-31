package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DailyPrayerTimes
import com.example.domain.HajjUmrahCatalog
import com.example.domain.RamadanCalculator
import com.example.domain.RamadanMomentInfo
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang

/**
 * Side-by-side obsidian-gold seasonal access cards for Ramadan and Hajj & Omra.
 * - Student mode ("student"): Ramadan card is ALWAYS shown with exact remaining countdown.
 * - Simple/Normal mode: Ramadan card appears ONLY when Ramadan is within ~3-4 months (<= 120 days) or currently active.
 */
@Composable
fun SeasonalModulesRow(
    prayerTimes: DailyPrayerTimes,
    timeZoneId: String,
    hijriOffsetDays: Int,
    nowMs: Long,
    lang: AppLanguage,
    useArabicIndic: Boolean,
    onOpenRamadan: () -> Unit,
    onOpenHajjUmrah: () -> Unit,
    modifier: Modifier = Modifier,
    homeMode: String = "student",
) {
    val fmt: (String) -> String = { raw -> convertDigits(raw, useArabicIndic) }
    val ramadanMoment = remember(prayerTimes, nowMs / 60_000L, timeZoneId, hijriOffsetDays) {
        RamadanCalculator.computeMoment(prayerTimes, nowMs, timeZoneId, hijriOffsetDays)
    }
    val daysToHajj = remember(timeZoneId, hijriOffsetDays, nowMs / 3_600_000L) {
        HajjUmrahCatalog.daysUntilHajj(timeZoneId, hijriOffsetDays, nowMs)
    }
    val showRamadan = RamadanCalculator.shouldShowRamadanModule(homeMode, ramadanMoment)
    val isSpecialSeason = RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)

    val ramadanSubtitle = RamadanCalculator.formatRemainingUntilRamadan(ramadanMoment, lang, useArabicIndic)
    val ramadanBadge = if (isSpecialSeason) {
        pickLang(lang, "خاص برمضان", "Spécial Ramadan", "Special", "Especial")
    } else null

    val hajjSubtitle = if (daysToHajj == 0) {
        pickLang(lang, "أيام الحج · الطواف والسعي", "Jours du Hajj · Guides", "Hajj days · Guides", "Días del Hajj")
    } else {
        fmt(pickLang(lang, "مناسك وتعداد الطواف", "Omra & Hajj · Dans $daysToHajj j", "Umrah & Hajj · In $daysToHajj d", "Umrah y Hajj · $daysToHajj d"))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showRamadan) {
            SeasonalCardTile(
                title = pickLang(lang, "رمضان", "Ramadan", "Ramadan", "Ramadán"),
                subtitle = ramadanSubtitle,
                badge = ramadanBadge,
                icon = Icons.Filled.NightsStay,
                backdropRes = R.drawable.img_ramadan_hero,
                testTag = "home_ramadan_card",
                onClick = onOpenRamadan,
                modifier = Modifier.weight(1f),
            )
        }
        SeasonalCardTile(
            title = pickLang(lang, "الحج والعمرة", "Hajj & Omra", "Hajj & Umrah", "Hajj y Umrah"),
            subtitle = hajjSubtitle,
            badge = null,
            icon = Icons.Filled.Mosque,
            backdropRes = R.drawable.img_kaaba_night,
            testTag = "home_hajj_umrah_card",
            onClick = onOpenHajjUmrah,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Transversal "Spécial Ramadan" banner surfaced across the app whenever Ramadan is active
 * or approaching within the 3-4 month window (<= 120 days), plus in Student Mode.
 */
@Composable
fun SpecialRamadanBanner(
    ramadanMoment: RamadanMomentInfo,
    lang: AppLanguage,
    useArabicIndic: Boolean,
    onOpenRamadan: () -> Unit,
    onOpenRamadanGuide: (() -> Unit)? = null,
    onOpenLearning: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val goldAccent = Color(0xFFD4AF37)
    val countdownText = RamadanCalculator.formatRemainingUntilRamadan(ramadanMoment, lang, useArabicIndic)
    val progress = if (ramadanMoment.isRamadanNow) {
        (ramadanMoment.currentRamadanDay / 30f).coerceIn(0f, 1f)
    } else {
        RamadanCalculator.countdownToRamadanFraction(ramadanMoment.daysUntilRamadan)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A0D10),
        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.52f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("special_ramadan_banner"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_ramadan_hero),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.32f),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF080B0E).copy(alpha = 0.62f),
                                Color(0xFF080B0E).copy(alpha = 0.92f),
                            )
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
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
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "خاص برمضان",
                                "Spécial Ramadan",
                                "Ramadan Special",
                                "Especial Ramadán"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = goldAccent,
                            maxLines = 1,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = goldAccent.copy(alpha = 0.18f),
                        border = BorderStroke(0.6.dp, goldAccent.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                        )
                    }
                }

                Text(
                    text = if (ramadanMoment.isRamadanNow) {
                        pickLang(
                            lang,
                            "العداد اليومي والصيام والختمة والليالي الوترية ودليل رمضان الشامل في متناولك.",
                            "Suivi du jeûne, prières de nuit, Khatma du jour et guide général de Ramadan à portée de main.",
                            "Fast tracking, night prayers, daily Khatmah, and the complete Ramadan guide ready to open.",
                            "Seguimiento del ayuno, oración nocturna, Khatma diaria y guía general de Ramadán."
                        )
                    } else {
                        pickLang(
                            lang,
                            "استعدّ للشهر الكريم: الدليل الشامل، أحكام الصيام، خطة الختمة وقائمة الجاهزية.",
                            "Préparez le mois béni : guide général complet, règles du jeûne, plan Khatma et liste de préparation.",
                            "Prepare for the blessed month: complete guide, fasting rulings, Khatmah plan, and checklist.",
                            "Prepárate para el mes bendito: guía general completa, normas del ayuno y lista de preparación."
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = goldAccent,
                    trackColor = Color.White.copy(alpha = 0.2f),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onOpenRamadan,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = goldAccent, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("special_ramadan_open_btn"),
                    ) {
                        Text(
                            pickLang(lang, "وحدة رمضان", "Module", "Ramadan Hub", "Módulo"),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    if (onOpenRamadanGuide != null) {
                        OutlinedButton(
                            onClick = onOpenRamadanGuide,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("special_ramadan_guide_btn"),
                        ) {
                            Text(
                                pickLang(lang, "الدليل العام", "Guide général", "Full Guide", "Guía general"),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                    if (onOpenLearning != null) {
                        OutlinedButton(
                            onClick = onOpenLearning,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("special_ramadan_learn_btn"),
                        ) {
                            Text(
                                pickLang(lang, "تعلّم", "Apprendre", "Learn", "Aprender"),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonalCardTile(
    title: String,
    subtitle: String,
    badge: String?,
    icon: ImageVector,
    @DrawableRes backdropRes: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val goldAccent = Color(0xFFD4AF37)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A0D10),
        border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.40f)),
        modifier = modifier
            .heightIn(min = 86.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.58f),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF080B0E).copy(alpha = 0.56f),
                                Color(0xFF080B0E).copy(alpha = 0.88f),
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    if (!badge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = goldAccent.copy(alpha = 0.22f),
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = goldAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.84f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
