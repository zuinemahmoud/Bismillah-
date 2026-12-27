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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.WorldRadioStation
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import kotlin.math.roundToInt

enum class AudioPopupMode {
    HIDDEN,
    MINIMIZED,
    EXPANDED,
}

val FloatingAudioSpeeds: List<Float> = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
val FloatingAudioSleepOptionsMin: List<Int> = listOf(0, 10, 20, 30, 45, 60)

/** Pure helper: canonical favorite key across Radio, Quran Surah, and Podcast tracks. */
fun buildFavoriteAudioKey(state: AudioPlaybackState): String? = when {
    !state.hasActiveTrack -> null
    state.isRadio && !state.activeRadioId.isNullOrBlank() -> "radio:${state.activeRadioId}"
    state.isPodcast && !state.activeEpisodeId.isNullOrBlank() -> "podcast:${state.activeEpisodeId}"
    state.surahNumber in 1..114 -> "surah:${state.surahNumber}"
    else -> "track:${state.title.take(40)}"
}

/** Pure helper: format sleep timer countdown as MM:SS in localized digits. */
fun formatSleepTimerCountdown(remainingSec: Int, useArabicIndic: Boolean): String {
    val safe = remainingSec.coerceAtLeast(0)
    val mm = safe / 60
    val ss = safe % 60
    val raw = "%02d:%02d".format(mm, ss)
    return convertDigits(raw, useArabicIndic)
}

fun clampAudioPopupXFrac(value: Float): Float = value.coerceIn(0f, 1f)
fun clampAudioPopupYBias(value: Float): Float = value.coerceIn(0f, 0.72f)

/**
 * Unified, draggable floating player for Live Radio, Quran recitations, Podcasts, and all audio.
 * Supports two sizes (mini pill and expanded panel), continuous playback across screens,
 * playback speed, sleep timer, and unified favorites.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingAudioPopup(
    mode: AudioPopupMode,
    audioState: AudioPlaybackState,
    stations: List<WorldRadioStation>,
    favoriteRadioIds: Set<String> = emptySet(),
    favoriteAudioKeys: Set<String> = emptySet(),
    xFraction: Float = 0.0f,
    yBias: Float = 0.0f,
    bottomClearanceDp: Float = 14f,
    lang: AppLanguage,
    useArabicIndic: Boolean,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSetSpeed: (Float) -> Unit = {},
    onSetSleepTimer: (Int) -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onPositionChanged: (xFrac: Float, yBias: Float) -> Unit = { _, _ -> },
    onPlayStation: (WorldRadioStation) -> Unit,
    onOpenFullAudio: (tabIdx: Int) -> Unit,
    onSetMode: (AudioPopupMode) -> Unit,
    onStopAndClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val goldAccent = Color(0xFFD4AF37)
    val liveRed = Color(0xFFE53935)
    val cardShape = RoundedCornerShape(10.dp)
    val density = LocalDensity.current
    val appDirection = LocalLayoutDirection.current

    val activeFavKey = remember(audioState) { buildFavoriteAudioKey(audioState) }
    val isCurrentFavorite = remember(activeFavKey, audioState.activeRadioId, favoriteRadioIds, favoriteAudioKeys) {
        when {
            audioState.isRadio && !audioState.activeRadioId.isNullOrBlank() ->
                audioState.activeRadioId in favoriteRadioIds || (activeFavKey != null && activeFavKey in favoriteAudioKeys)
            activeFavKey != null -> activeFavKey in favoriteAudioKeys
            else -> false
        }
    }
    val orderedStations = remember(stations, favoriteRadioIds) {
        stations.sortedByDescending { it.id in favoriteRadioIds }
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragXPx by remember { mutableFloatStateOf(0f) }
    var dragBottomPx by remember { mutableFloatStateOf(0f) }
    var popupSize by remember { mutableStateOf(IntSize.Zero) }
    var showTimerPicker by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = mode != AudioPopupMode.HIDDEN,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(200)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(160)),
        modifier = modifier,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boxMaxWidth = maxWidth
                val boxMaxHeight = maxHeight
                val containerW = with(density) { boxMaxWidth.toPx() }
                val containerH = with(density) { boxMaxHeight.toPx() }
                val marginPx = with(density) { 12.dp.toPx() }
                val topSafePx = with(density) { 12.dp.toPx() }
                val bottomClearPx = with(density) { bottomClearanceDp.dp.toPx() }

                val itemW = if (popupSize.width > 0) popupSize.width.toFloat() else with(density) {
                    (if (mode == AudioPopupMode.MINIMIZED) 248.dp else 348.dp).toPx()
                }
                val itemH = if (popupSize.height > 0) popupSize.height.toFloat() else with(density) {
                    (if (mode == AudioPopupMode.MINIMIZED) 56.dp else 360.dp).toPx()
                }
                val maxXPx = (containerW - itemW - marginPx * 2f).coerceAtLeast(0f)
                val maxBottomPx = (containerH - itemH - bottomClearPx - topSafePx).coerceAtLeast(0f)

                val persistedXPx = marginPx + clampAudioPopupXFrac(xFraction) * maxXPx
                val persistedBottomPx = clampAudioPopupYBias(yBias) * maxBottomPx

                val activeXPx = if (isDragging) {
                    dragXPx.coerceIn(marginPx, (marginPx + maxXPx).coerceAtLeast(marginPx))
                } else {
                    persistedXPx.coerceIn(marginPx, (marginPx + maxXPx).coerceAtLeast(marginPx))
                }
                val activeBottomPx = if (isDragging) {
                    dragBottomPx.coerceIn(0f, maxBottomPx)
                } else {
                    persistedBottomPx.coerceIn(0f, maxBottomPx)
                }
                val activeTopPx = (containerH - bottomClearPx - itemH - activeBottomPx)
                    .coerceIn(topSafePx, (containerH - bottomClearPx - itemH).coerceAtLeast(topSafePx))

                val dragModifier = Modifier.pointerInput(containerW, containerH, maxXPx, maxBottomPx, persistedXPx, persistedBottomPx) {
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragXPx = persistedXPx
                            dragBottomPx = persistedBottomPx
                        },
                        onDragCancel = { isDragging = false },
                        onDragEnd = {
                            if (isDragging) {
                                val nextX = if (maxXPx > 0f) clampAudioPopupXFrac((dragXPx - marginPx) / maxXPx) else 0f
                                val nextY = if (maxBottomPx > 0f) clampAudioPopupYBias(dragBottomPx / maxBottomPx) else 0f
                                isDragging = false
                                onPositionChanged(nextX, nextY)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragXPx += dragAmount.x
                            dragBottomPx -= dragAmount.y
                        },
                    )
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(activeXPx.roundToInt(), activeTopPx.roundToInt()) }
                        .onSizeChanged { popupSize = it }
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides appDirection) {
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
                                    modifier = dragModifier
                                        .widthIn(min = 200.dp, max = 264.dp)
                                        .clickable { onSetMode(AudioPopupMode.EXPANDED) }
                                        .testTag("floating_audio_popup_pill"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 6.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.DragIndicator,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (audioState.isPlaying) liveRed else goldAccent)
                                        )
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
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
                                            )
                                            if (audioState.sleepTimerRemainingSec > 0) {
                                                Text(
                                                    text = formatSleepTimerCountdown(audioState.sleepTimerRemainingSec, useArabicIndic),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = goldAccent,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                if (audioState.hasActiveTrack) onTogglePlay()
                                                else orderedStations.firstOrNull()?.let(onPlayStation)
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
                                val maxExpandedW = (boxMaxWidth - 24.dp).coerceAtMost(368.dp)
                                val maxExpandedH = (boxMaxHeight - bottomClearanceDp.dp - 28.dp).coerceIn(280.dp, 540.dp)
                                Surface(
                                    shape = cardShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.78f)),
                                    shadowElevation = 10.dp,
                                    modifier = Modifier
                                        .widthIn(min = 290.dp, max = maxExpandedW)
                                        .heightIn(max = maxExpandedH)
                                        .testTag("floating_audio_popup_expanded"),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .verticalScroll(rememberScrollState())
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        // Draggable Header Row: grip + icon + title + favorite + minimize + close
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .then(dragModifier),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Icon(
                                                    Icons.Filled.DragIndicator,
                                                    contentDescription = pickLang(lang, "سحب المشغّل", "Déplacer le lecteur", "Drag player", "Arrastrar reproductor"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                                    modifier = Modifier.size(18.dp),
                                                )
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
                                                            pickLang(lang, "المشغّل الصوتي الموحّد", "Lecteur audio unifié", "Unified Floating Player", "Reproductor flotante")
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
                                                            pickLang(lang, "قرآن · إذاعات · بودكاست", "Coran · Radios · Podcasts", "Quran · Radio · Podcasts", "Corán · Radios · Pódcasts")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (audioState.hasActiveTrack) {
                                                    IconButton(
                                                        onClick = onToggleFavorite,
                                                        modifier = Modifier.testTag("floating_popup_favorite"),
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isCurrentFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                            contentDescription = pickLang(lang, "مفضّل", "Favori", "Favorite", "Favorito"),
                                                            tint = if (isCurrentFavorite) liveRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(20.dp),
                                                        )
                                                    }
                                                }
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

                                        // Playback progress bar (for non-live tracks)
                                        if (audioState.hasActiveTrack && !audioState.isRadio && audioState.durationMs > 0L) {
                                            val progress = (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                            )
                                        }

                                        // Main Transport Controls Row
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
                                                        else orderedStations.firstOrNull()?.let(onPlayStation)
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

                                        // Speed & Sleep Timer Toolbar
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (!audioState.isRadio) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .clickable {
                                                            val curIdx = FloatingAudioSpeeds.indexOfFirst { kotlin.math.abs(it - audioState.playbackSpeed) < 0.05f }
                                                            val nextSpeed = FloatingAudioSpeeds[(curIdx + 1) % FloatingAudioSpeeds.size]
                                                            onSetSpeed(nextSpeed)
                                                        }
                                                        .testTag("floating_popup_speed_btn"),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Icon(Icons.Outlined.Speed, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(
                                                            text = convertDigits(
                                                                "${if (audioState.playbackSpeed % 1f == 0f) audioState.playbackSpeed.toInt() else audioState.playbackSpeed}×",
                                                                useArabicIndic
                                                            ),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                    }
                                                }
                                            }
                                            val hasTimer = audioState.sleepTimerRemainingSec > 0
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (hasTimer) goldAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                                                border = BorderStroke(
                                                    if (hasTimer) 1.dp else 0.7.dp,
                                                    if (hasTimer) goldAccent else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .clickable { showTimerPicker = !showTimerPicker }
                                                    .testTag("floating_popup_sleep_timer_btn"),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Timer,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = if (hasTimer) goldAccent else MaterialTheme.colorScheme.primary,
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = if (hasTimer) {
                                                            formatSleepTimerCountdown(audioState.sleepTimerRemainingSec, useArabicIndic)
                                                        } else {
                                                            pickLang(lang, "المؤقّت", "Minuterie", "Sleep Timer", "Temporizador")
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }

                                        if (showTimerPicker) {
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                FloatingAudioSleepOptionsMin.forEach { min ->
                                                    val label = if (min == 0) {
                                                        pickLang(lang, "إيقاف", "Arrêt", "Off", "Off")
                                                    } else {
                                                        convertDigits(
                                                            pickLang(lang, "$min د", "$min min", "$min m", "$min m"),
                                                            useArabicIndic
                                                        )
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (min == 0 && audioState.sleepTimerRemainingSec == 0)
                                                            MaterialTheme.colorScheme.secondaryContainer
                                                        else MaterialTheme.colorScheme.surface,
                                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .clickable {
                                                                onSetSleepTimer(min)
                                                                showTimerPicker = false
                                                            }
                                                            .testTag("floating_popup_sleep_$min"),
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                        )
                                                    }
                                                }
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

                                        // Quick Radio Stations Carousel (favorites shown first)
                                        if (orderedStations.isNotEmpty()) {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(orderedStations.take(10), key = { it.id }) { st ->
                                                    val isFavSt = st.id in favoriteRadioIds
                                                    val isCurrent = audioState.hasActiveTrack &&
                                                        audioState.isRadio &&
                                                        audioState.activeRadioId == st.id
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
                                                                imageVector = if (isFavSt) Icons.Filled.Favorite else Icons.Filled.Radio,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(14.dp),
                                                                tint = if (isFavSt) liveRed else if (isCurrent) goldAccent else MaterialTheme.colorScheme.primary,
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
                                                .clickable { onOpenFullAudio(if (audioState.isPodcast) 2 else if (audioState.isRadio) 1 else 0) },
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
            }
        }
    }
}
