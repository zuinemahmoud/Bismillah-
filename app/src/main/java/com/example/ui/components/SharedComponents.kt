package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.AudioPlaybackState
import com.example.ui.theme.LocalReadingVisuals
import com.example.ui.theme.TajwidGhunna
import com.example.ui.theme.TajwidMadd
import com.example.ui.theme.TajwidQalqala

/**
 * Converts Western digits to Eastern Arabic-Indic digits for authentic Mushaf ayah markers.
 */
fun Int.toArabicIndicDigits(): String {
    val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return toString().map { if (it in '0'..'9') map[it - '0'] else it }.joinToString("")
}

/**
 * Formats Western numerals or preserves Arabic-Indic numerals depending on user preference.
 */
fun formatLocalizedDigits(text: String, useArabicIndic: Boolean): String =
    com.example.i18n.convertDigits(text, useArabicIndic)

fun Int.formatLocalized(useArabicIndic: Boolean): String =
    if (useArabicIndic) toArabicIndicDigits() else toString()

/**
 * Builds an AnnotatedString with optional indicative Tajwid letter coloring
 * (Qalqala, Ghunna on doubled Nun/Mim, Madd al-laazim/muttasil signs).
 */
fun formatArabicWithTajwid(
    text: String,
    enabled: Boolean,
    darkInkTealStyle: Boolean = false,
): AnnotatedString {
    if (!enabled) return AnnotatedString(text)
    val qalqalaLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
    // El-Mohafez dark-ink palette uses calm serene teal/gold accents for crisp legibility on obsidian ink
    val ghunnaColor = if (darkInkTealStyle) Color(0xFF43C6B9) else TajwidGhunna
    val qalqalaColor = if (darkInkTealStyle) Color(0xFF39B2A8) else TajwidQalqala
    val maddColor = if (darkInkTealStyle) Color(0xFFE0B454) else TajwidMadd
    return buildAnnotatedString {
        append(text)
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            val next = text.getOrNull(i + 1)
            val next2 = text.getOrNull(i + 2)
            // Shaddah on Nun or Mim => Ghunna
            if ((ch == 'ن' || ch == 'م') && (next == '\u0651' || next2 == '\u0651')) {
                val end = (i + 3).coerceAtMost(text.length)
                addStyle(SpanStyle(color = ghunnaColor), i, end)
            }
            // Sukun on Qalqala letters
            if (ch in qalqalaLetters && next == '\u0652') {
                addStyle(SpanStyle(color = qalqalaColor), i, (i + 2).coerceAtMost(text.length))
            }
            // Maddah sign
            if (ch == '\u0653' || ch == 'آ' || ch == '\u0670') {
                addStyle(SpanStyle(color = maddColor), (i - 1).coerceAtLeast(0), (i + 1).coerceAtMost(text.length))
            }
            i++
        }
    }
}

/**
 * Strict RTL Arabic Quran renderer using the user's selected Mushaf font,
 * independent Arabic size, and line height. NEVER replaced by translation.
 */
@Composable
fun ArabicQuranText(
    text: String,
    ayahNumber: Int? = null,
    tajwidEnabled: Boolean = false,
    darkInkTealStyle: Boolean = false,
    textAlign: TextAlign = TextAlign.Right,
    fontSizeOverrideSp: Float? = null,
    textColorOverride: Color? = null,
    fontFamilyOverride: androidx.compose.ui.text.font.FontFamily? = null,
    modifier: Modifier = Modifier,
) {
    val visuals = LocalReadingVisuals.current
    val fontSizeSp = fontSizeOverrideSp ?: visuals.arabicFontSizeSp
    val display = if (ayahNumber != null) {
        "$text  ﴿${ayahNumber.toArabicIndicDigits()}﴾"
    } else {
        text
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = formatArabicWithTajwid(display, tajwidEnabled, darkInkTealStyle),
            fontFamily = fontFamilyOverride ?: visuals.arabicFontChoice.toFontFamily(),
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * visuals.lineHeightMultiplier).sp,
            textAlign = textAlign,
            color = textColorOverride ?: MaterialTheme.colorScheme.onSurface,
            modifier = modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ProvenancePill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    state: AudioPlaybackState,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    useArabicIndic: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (!state.hasActiveTrack) return

    val progress = if (state.durationMs > 0L && !state.isRadio) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val accent = LocalReadingVisuals.current.mushafBorder
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onOpenFullPlayer)
            .testTag("mini_audio_player"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 6.dp,
        tonalElevation = 4.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val s = com.example.i18n.LocalStrings.current
                    val livePrefix = com.example.i18n.pickLang(s.lang, "مباشر · ", "EN DIRECT · ", "LIVE · ", "EN VIVO · ")
                    val subtitleDisplay = state.displaySubtitle(s.lang)
                    Text(
                        text = state.displayTitle(s.lang, useArabicIndic),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (state.isRadio) "$livePrefix$subtitleDisplay" else subtitleDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val s = com.example.i18n.LocalStrings.current
                IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("mini_player_toggle")) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (state.isPlaying) s.pause else s.play,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                if (!state.isRadio) {
                    IconButton(onClick = onNext, modifier = Modifier.testTag("mini_player_next")) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = com.example.i18n.pickLang(s.lang, "التالي", "Suivant", "Next", "Siguiente"),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("mini_player_close")) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = s.stop,
                        tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
            if (!state.isRadio && progress > 0f) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = accent,
                    trackColor = Color.Transparent,
                )
            }
        }
    }
}

@Composable
fun SectionTitleRow(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
    }
}

fun formatMillisMmSs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}

fun formatBytes(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> "%.1f MB".format(bytes / (1024f * 1024f))
    }
}
