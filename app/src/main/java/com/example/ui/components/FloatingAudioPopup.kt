package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldRadioStation
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState

enum class AudioPopupMode {
    HIDDEN,
    MINIMIZED,
    EXPANDED,
}

/**
 * Classy, high-contrast floating pop-up player for Live Radio, Podcasts & Quran Audio.
 * Supports minimizing to a compact pill, expanding to switch stations/sources,
 * and jumping straight to the full screen player.
 */
@Composable
fun FloatingAudioPopup(
    mode: AudioPopupMode,
    audioState: AudioPlaybackState,
    stations: List<WorldRadioStation>,
    lang: AppLanguage,
    useArabicIndic: Boolean,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPlayStation: (WorldRadioStation) -> Unit,
    onOpenFullAudio: (tabIdx: Int) -> Unit,
    onSetMode: (AudioPopupMode) -> Unit,
    onStopAndClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val goldAccent = Color(0xFFD4AF37)
    val liveRed = Color(0xFFE53935)
    val cardShape = RoundedCornerShape(10.dp)

    AnimatedVisibility(
        visible = mode != AudioPopupMode.HIDDEN,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(200)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(160)),
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
            label = "floating_audio_popup_mode",
        ) { currentMode ->
            if (currentMode == AudioPopupMode.MINIMIZED) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.72f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .clickable { onSetMode(AudioPopupMode.EXPANDED) }
                        .testTag("floating_audio_popup_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (audioState.isPlaying) liveRed else goldAccent)
                        )
                        Text(
                            text = if (audioState.hasActiveTrack) {
                                audioState.displayTitle(lang, useArabicIndic)
                            } else {
                                pickLang(lang, "راديو وصوتيات", "Radio & Audio", "Radio & Audio", "Radio y Audio")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        IconButton(
                            onClick = {
                                if (audioState.hasActiveTrack) onTogglePlay()
                                else stations.firstOrNull()?.let(onPlayStation)
                            },
                            modifier = Modifier.testTag("floating_popup_pill_play"),
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = pickLang(lang, "تشغيل أو إيقاف", "Lecture / Pause", "Play / Pause", "Reproducir / Pausar"),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { onSetMode(AudioPopupMode.EXPANDED) },
                            modifier = Modifier.testTag("floating_popup_expand"),
                        ) {
                            Icon(
                                Icons.Filled.OpenInFull,
                                contentDescription = pickLang(lang, "تكبير", "Agrandir", "Expand", "Ampliar"),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = cardShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.78f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        .testTag("floating_audio_popup_expanded"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Header row: icon + live status + minimize + close
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                audioState.isRadio -> Icons.Filled.Radio
                                                audioState.isPodcast -> Icons.Filled.Podcasts
                                                else -> Icons.Filled.GraphicEq
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (audioState.hasActiveTrack) {
                                            audioState.displayTitle(lang, useArabicIndic)
                                        } else {
                                            pickLang(lang, "المشغّل العائم المباشر", "Lecteur flottant direct", "Live Floating Player", "Reproductor flotante")
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (audioState.hasActiveTrack) {
                                            audioState.displaySubtitle(lang)
                                        } else {
                                            pickLang(lang, "اختر إذاعة أو بودكاست أو تلاوة", "Choisissez une radio, podcast ou sourate", "Pick a live radio, podcast or recitation", "Elige radio, pódcast o recitación")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onSetMode(AudioPopupMode.MINIMIZED) },
                                    modifier = Modifier.testTag("floating_popup_minimize"),
                                ) {
                                    Icon(
                                        Icons.Filled.CloseFullscreen,
                                        contentDescription = pickLang(lang, "تصغير", "Réduire", "Minimize", "Minimizar"),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = onStopAndClose,
                                    modifier = Modifier.testTag("floating_popup_close"),
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        // Playback Controls Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onPrev,
                                enabled = audioState.hasActiveTrack,
                                modifier = Modifier.testTag("floating_popup_prev"),
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = pickLang(lang, "السابق", "Précédent", "Previous", "Anterior"))
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable {
                                        if (audioState.hasActiveTrack) onTogglePlay()
                                        else stations.firstOrNull()?.let(onPlayStation)
                                    }
                                    .testTag("floating_popup_play_pause"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = pickLang(lang, "تشغيل أو إيقاف", "Lecture / Pause", "Play / Pause", "Reproducir / Pausar"),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            IconButton(
                                onClick = onNext,
                                enabled = audioState.hasActiveTrack,
                                modifier = Modifier.testTag("floating_popup_next"),
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = pickLang(lang, "التالي", "Suivant", "Next", "Siguiente"))
                            }
                        }

                        HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outlineVariant)

                        // Quick source switcher (Quran / Radio / Podcasts)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val tabs = listOf(
                                Triple(0, Icons.Filled.Headphones, pickLang(lang, "التلاوات", "Coran", "Quran", "Corán")),
                                Triple(1, Icons.Filled.Radio, pickLang(lang, "الإذاعات", "Radios", "Radios", "Radios")),
                                Triple(2, Icons.Filled.Podcasts, pickLang(lang, "البودكاست", "Podcasts", "Podcasts", "Pódcasts")),
                            )
                            tabs.forEach { (idx, icon, label) ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { onOpenFullAudio(idx) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Radio Stations Carousel
                        if (stations.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(stations.take(10), key = { it.id }) { st ->
                                    val isCurrent = audioState.hasActiveTrack &&
                                        audioState.isRadio &&
                                        audioState.title.contains(st.nameAr.take(8))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (isCurrent) 1.2.dp else 0.7.dp,
                                            color = if (isCurrent) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable { onPlayStation(st) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                Icons.Filled.Radio,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = if (isCurrent) goldAccent else MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = st.name(lang),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 150.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Footer link to open full Audio Hub
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onOpenFullAudio(if (audioState.isPodcast) 2 else 1) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = pickLang(lang, "فتح مركز الصوتيات والإذاعة الكامل", "Ouvrir le lecteur complet", "Open full Audio & Radio Hub", "Abrir centro completo"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
