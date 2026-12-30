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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang

/**
 * Side-by-side compact obsidian-gold seasonal access cards for Ramadan and Hajj & Omra,
 * wired to live Hijri date, nearest-mosque prayer times, and active location.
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
) {
    val fmt: (String) -> String = { raw -> convertDigits(raw, useArabicIndic) }
    val ramadanMoment = remember(prayerTimes, nowMs / 60_000L, timeZoneId, hijriOffsetDays) {
        RamadanCalculator.computeMoment(prayerTimes, nowMs, timeZoneId, hijriOffsetDays)
    }
    val daysToHajj = remember(timeZoneId, hijriOffsetDays, nowMs / 3_600_000L) {
        HajjUmrahCatalog.daysUntilHajj(timeZoneId, hijriOffsetDays, nowMs)
    }

    val ramadanSubtitle = if (ramadanMoment.isRamadanNow) {
        fmt(pickLang(lang, "اليوم ${ramadanMoment.currentRamadanDay} · الصيام والختمة", "Jour ${ramadanMoment.currentRamadanDay} · Jeûne & Khatm", "Day ${ramadanMoment.currentRamadanDay} · Fast & Khatm", "Día ${ramadanMoment.currentRamadanDay} · Ayuno"))
    } else {
        fmt(pickLang(lang, "بعد ${ramadanMoment.daysUntilRamadan} يومًا · تحضير", "Dans ${ramadanMoment.daysUntilRamadan} j · Préparer", "In ${ramadanMoment.daysUntilRamadan} d · Prepare", "En ${ramadanMoment.daysUntilRamadan} d · Prep."))
    }

    val hajjSubtitle = if (daysToHajj == 0) {
        pickLang(lang, "أيام الحج · الطواف والسعي", "Jours du Hajj · Guides", "Hajj days · Guides", "Días del Hajj")
    } else {
        fmt(pickLang(lang, "مناسك وتعداد الطواف", "Omra & Hajj · Dans $daysToHajj j", "Umrah & Hajj · In $daysToHajj d", "Umrah y Hajj · $daysToHajj d"))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SeasonalCardTile(
            title = pickLang(lang, "رمضان", "Ramadan", "Ramadan", "Ramadán"),
            subtitle = ramadanSubtitle,
            icon = Icons.Filled.NightsStay,
            backdropRes = R.drawable.img_ramadan_hero,
            testTag = "home_ramadan_card",
            onClick = onOpenRamadan,
            modifier = Modifier.weight(1f),
        )
        SeasonalCardTile(
            title = pickLang(lang, "الحج والعمرة", "Hajj & Omra", "Hajj & Umrah", "Hajj y Umrah"),
            subtitle = hajjSubtitle,
            icon = Icons.Filled.Mosque,
            backdropRes = R.drawable.img_kaaba_night,
            testTag = "home_hajj_umrah_card",
            onClick = onOpenHajjUmrah,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SeasonalCardTile(
    title: String,
    subtitle: String,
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
            .heightIn(min = 82.dp)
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = goldAccent,
                    modifier = Modifier.size(18.dp),
                )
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
                    color = Color.White.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
