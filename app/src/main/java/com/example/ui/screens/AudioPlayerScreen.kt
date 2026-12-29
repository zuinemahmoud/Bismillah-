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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AudioPlaylistCodec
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
    val playlists = remember(settings.audioPlaylistsJson) { AudioPlaylistCodec.decode(settings.audioPlaylistsJson) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text(pickLang(lang, "قائمة تشغيل جديدة", "Nouvelle liste de lecture", "New playlist", "Nueva lista")) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    singleLine = true,
                    label = { Text(pickLang(lang, "اسم القائمة", "Nom de la liste", "Playlist name", "Nombre")) },
                    modifier = Modifier.fillMaxWidth().testTag("audio_playlist_name_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPlaylistName.isNotBlank()) {
                            viewModel.createAudioPlaylist(newPlaylistName, listOf(currentSurah.number))
                            newPlaylistName = ""
                            showCreatePlaylistDialog = false
                        }
                    },
                    modifier = Modifier.testTag("audio_playlist_save_btn")
                ) { Text(pickLang(lang, "حفظ", "Créer", "Create", "Crear")) }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
                }
            }
        )
    }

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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { spd ->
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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    listOf(
                        0 to pickLang(lang, "إيقاف", "Arrêt", "Off", "Apagado"),
                        10 to fmt(pickLang(lang, "10 د", "10m", "10m", "10m")),
                        20 to fmt(pickLang(lang, "20 د", "20m", "20m", "20m")),
                        30 to fmt(pickLang(lang, "30 د", "30m", "30m", "30m")),
                        45 to fmt(pickLang(lang, "45 د", "45m", "45m", "45m")),
                        60 to fmt(pickLang(lang, "60 د", "60m", "60m", "60m")),
                    )
                ) { (min, label) ->
                    FilterChip(
                        selected = (min == 0 && audioState.sleepTimerRemainingSec == 0) ||
                            (min > 0 && audioState.sleepTimerRemainingSec in ((min - 1) * 60 + 1)..(min * 60)),
                        onClick = { viewModel.audio.setSleepTimer(min) },
                        label = { Text(label) }
                    )
                }
            }
        }

        // LOT 7: Listening resume & custom surah playlists
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                pickLang(lang, "المتابعة وقوائم الاستماع", "Reprise & listes d'écoute", "Resume & playlists", "Reanudar y listas"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { showCreatePlaylistDialog = true },
                            modifier = Modifier.testTag("audio_add_playlist_btn")
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = pickLang(lang, "إنشاء قائمة", "Créer une liste", "Create playlist", "Crear lista")
                            )
                        }
                    }

                    if (settings.lastAudioSurah in 1..114) {
                        val lastSurahMeta = QuranCatalog.surahByNumber(settings.lastAudioSurah)
                        val lastName = if (lang == AppLanguage.AR) lastSurahMeta?.nameArabic ?: "" else lastSurahMeta?.nameLatin ?: ""
                        val posText = fmt(AudioPlaylistCodec.formatPosition(settings.lastAudioPositionMs))
                        Surface(
                            modifier = Modifier.fillMaxWidth().testTag("audio_resume_card"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text(
                                            pickLang(lang, "متابعة: $lastName", "Reprendre : $lastName", "Resume: $lastName", "Reanudar: $lastName"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            posText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                TextButton(onClick = { viewModel.resumeLastAudio() }) {
                                    Text(pickLang(lang, "استماع", "Lire", "Play", "Oír"))
                                }
                            }
                        }
                    }

                    if (audioState.surahNumber in 1..114 && !audioState.isRadio && !audioState.isPodcast) {
                        OutlinedButton(
                            onClick = { viewModel.saveAudioResume(audioState.surahNumber, audioState.reciterId, audioState.positionMs) },
                            modifier = Modifier.fillMaxWidth().testTag("audio_save_pos_btn")
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(pickLang(lang, "حفظ موضع الاستماع الحالي", "Mémoriser la position actuelle", "Bookmark current position", "Guardar posición actual"))
                        }
                    }

                    Text(
                        pickLang(lang, "قوائم مقترحة", "Sélections rapides", "Quick selections", "Selecciones rápidas"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AudioPlaylistCodec.presets, key = { it.id }) { preset ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    viewModel.audio.playSurahPlaylist(preset.title(lang), preset.surahs, settings.activeReciterId)
                                },
                                label = { Text(preset.title(lang)) },
                                modifier = Modifier.testTag("audio_preset_${preset.id}")
                            )
                        }
                    }

                    if (playlists.isNotEmpty()) {
                        playlists.forEach { pl ->
                            val hasCurrent = currentSurah.number in pl.surahs
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        fmt(pickLang(lang, "${pl.surahs.size} سورة", "${pl.surahs.size} sourate(s)", "${pl.surahs.size} surah(s)", "${pl.surahs.size} sura(s)")),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { viewModel.toggleSurahInAudioPlaylist(pl.id, currentSurah.number) }) {
                                        Icon(
                                            imageVector = if (hasCurrent) Icons.Filled.CheckCircle else Icons.Filled.Add,
                                            contentDescription = pickLang(lang, "إضافة/إزالة السورة الحالية", "Ajouter/Retirer sourate actuelle", "Toggle current surah", "Alternar sura actual"),
                                            tint = if (hasCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { viewModel.audio.playSurahPlaylist(pl.name, pl.surahs, settings.activeReciterId) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = pickLang(lang, "تشغيل القائمة", "Lire la liste", "Play playlist", "Reproducir"))
                                    }
                                    IconButton(onClick = { viewModel.deleteAudioPlaylist(pl.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = pickLang(lang, "حذف القائمة", "Supprimer", "Delete", "Eliminar"))
                                    }
                                }
                            }
                        }
                    }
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
