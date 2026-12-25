package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.service.AudioRepeatMode
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.components.formatMillisMmSs
import com.example.ui.theme.LocalReadingVisuals

@Composable
fun AudioPlayerScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val lang = settings.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("audio_player_back_btn")) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver")
                )
            }
            Text(s.audioPlayer, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        AudioPlayerContent(
            viewModel = viewModel,
            settings = settings,
            audioState = audioState,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun AudioPlayerContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val activeReciter = IslamicCatalog.reciters.find { it.id == settings.activeReciterId } ?: IslamicCatalog.reciters.first()
    val currentSurah = QuranCatalog.surahByNumber(if (audioState.surahNumber > 0) audioState.surahNumber else settings.lastSurah)
        ?: QuranCatalog.allSurahs.first()
    val fmt: (String) -> String = { raw -> formatLocalizedDigits(raw, arabicDigits) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Now Playing Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val accent = LocalReadingVisuals.current.mushafBorder
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    val defaultSurahTitle = if (lang == AppLanguage.AR) {
                        "سورة ${currentSurah.nameArabic}"
                    } else {
                        "${currentSurah.nameLatin} · ${currentSurah.nameArabic}"
                    }
                    Text(
                        text = if (audioState.hasActiveTrack) audioState.displayTitle(lang, arabicDigits) else fmt(defaultSurahTitle),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = if (audioState.hasActiveTrack) audioState.displaySubtitle(lang)
                        else "${activeReciter.name(lang)} · ${activeReciter.styleLabel(lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = s.backgroundPlayingNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )

                    val localizedErr = audioState.localizedError(lang)
                    if (localizedErr != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = localizedErr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.errorContainer
                        )
                    }

                    if (!audioState.isRadio) {
                        Spacer(Modifier.height(14.dp))
                        val dur = audioState.durationMs.coerceAtLeast(1L)
                        Slider(
                            value = audioState.positionMs.coerceIn(0L, dur).toFloat(),
                            onValueChange = { viewModel.audio.seekTo(it.toLong()) },
                            valueRange = 0f..dur.toFloat(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(fmt(formatMillisMmSs(audioState.positionMs)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
                            Text(fmt(formatMillisMmSs(audioState.durationMs)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(onClick = { viewModel.audio.cycleRepeatMode() }) {
                            Icon(
                                imageVector = if (audioState.repeatMode == AudioRepeatMode.REPEAT_ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                contentDescription = s.repeatMode,
                                tint = if (audioState.repeatMode == AudioRepeatMode.OFF) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.55f) else LocalReadingVisuals.current.mushafBorder
                            )
                        }
                        IconButton(onClick = { viewModel.audio.skipPrevious() }) {
                            Icon(
                                Icons.Filled.SkipPrevious,
                                contentDescription = pickLang(lang, "السابق", "Précédent", "Previous", "Anterior"),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(62.dp)
                                .clickable {
                                    if (audioState.hasActiveTrack) viewModel.audio.togglePlayPause()
                                    else viewModel.audio.playSurah(currentSurah.number, settings.activeReciterId)
                                }
                                .testTag("full_player_play_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) s.pause else s.play,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.audio.skipNext() }) {
                            Icon(
                                Icons.Filled.SkipNext,
                                contentDescription = pickLang(lang, "التالي", "Suivant", "Next", "Siguiente"),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(onClick = { viewModel.audio.stopAndClear() }) {
                            Icon(Icons.Filled.Stop, contentDescription = s.stop, tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }

        // Quick Surah audio selector
        item {
            Text(
                pickLang(lang, "تشغيل سريع لسورة", "Lecture rapide d'une sourate", "Quick Surah playback", "Reproducción rápida de sura"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            val quickSurahs = listOf(1, 2, 18, 36, 55, 56, 67, 78, 87, 112, 113, 114)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickSurahs, key = { "qsur_$it" }) { num ->
                    val meta = QuranCatalog.surahByNumber(num) ?: return@items
                    val label = if (lang == AppLanguage.AR) {
                        fmt("${meta.number}. ${meta.nameArabic}")
                    } else {
                        fmt("${meta.number}. ${meta.nameLatin}")
                    }
                    FilterChip(
                        selected = audioState.hasActiveTrack && audioState.surahNumber == num,
                        onClick = { viewModel.audio.playSurah(num, settings.activeReciterId) },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Playback speed & Sleep timer
        item {
            Text(s.playbackSpeed, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                    FilterChip(
                        selected = settings.playbackSpeed == spd,
                        onClick = { viewModel.setPlaybackSpeed(spd) },
                        label = { Text(fmt("${spd}×")) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val timerRemText = if (audioState.sleepTimerRemainingSec > 0) {
                val m = audioState.sleepTimerRemainingSec / 60
                val sec = audioState.sleepTimerRemainingSec % 60
                fmt(pickLang(lang, " ($m د $sec ث)", " (${m}m ${sec}s)", " (${m}m ${sec}s)", " (${m}m ${sec}s)"))
            } else ""
            Text(
                "${s.sleepTimer}$timerRemText",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    0 to pickLang(lang, "إيقاف", "Arrêt", "Off", "Apagado"),
                    10 to fmt(pickLang(lang, "10 د", "10m", "10m", "10m")),
                    20 to fmt(pickLang(lang, "20 د", "20m", "20m", "20m")),
                    30 to fmt(pickLang(lang, "30 د", "30m", "30m", "30m"))
                ).forEach { (min, label) ->
                    FilterChip(
                        selected = (min == 0 && audioState.sleepTimerRemainingSec == 0) ||
                            (min > 0 && audioState.sleepTimerRemainingSec in ((min - 1) * 60 + 1)..(min * 60)),
                        onClick = { viewModel.audio.setSleepTimer(min) },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Reciters Catalog
        item {
            Text(s.reciters, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(IslamicCatalog.reciters, key = { it.id }) { reciter ->
            val selected = reciter.id == settings.activeReciterId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.setReciter(reciter.id)
                        viewModel.audio.playSurah(currentSurah.number, reciter.id)
                    }
                    .testTag("reciter_${reciter.id}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(if (selected) 1.2.dp else 0.6.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.AR) reciter.nameArabic else "${reciter.nameLatin} · ${reciter.nameArabic}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(reciter.description(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(reciter.rightsNoteLabel(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (selected) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
