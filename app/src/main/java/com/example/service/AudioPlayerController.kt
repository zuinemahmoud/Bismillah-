package com.example.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class AudioRepeatMode { OFF, REPEAT_ONE, REPEAT_ALL }

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isRadio: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val reciterId: String = "ar.alafasy",
    val surahNumber: Int = 0,
    val currentAyahNumber: Int = 0,
    val globalAyahNumber: Int = 0,
    val isAyahSyncMode: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.OFF,
    val sleepTimerRemainingSec: Int = 0,
    val errorMessage: String? = null,
    val isPodcast: Boolean = false,
    val isOffline: Boolean = false,
    val activeEpisodeId: String? = null,
    val activeRadioId: String? = null,
    val queueCount: Int = 0,
) {
    val hasActiveTrack: Boolean get() = title.isNotBlank()

    fun displayTitle(lang: com.example.i18n.AppLanguage, arabicDigits: Boolean): String {
        val raw = if (lang == com.example.i18n.AppLanguage.AR && surahNumber > 0) {
            val surah = QuranCatalog.surahByNumber(surahNumber)
            val base = if (surah != null) "سورة ${surah.nameArabic}" else "سورة $surahNumber"
            if (currentAyahNumber > 0) "$base · $surahNumber:$currentAyahNumber" else base
        } else {
            title
        }
        return com.example.i18n.convertDigits(raw, arabicDigits)
    }

    fun displaySubtitle(lang: com.example.i18n.AppLanguage): String {
        if (!isRadio && !isPodcast && surahNumber > 0) {
            val reciter = IslamicCatalog.reciters.find { it.id == reciterId }
            if (reciter != null) {
                val baseName = if (lang == com.example.i18n.AppLanguage.AR) reciter.nameArabic else reciter.nameLatin
                val offlineTag = if (isOffline) {
                    " · " + com.example.i18n.pickLang(lang, "دون اتصال", "Hors ligne", "Offline", "Sin conexión")
                } else ""
                return "$baseName$offlineTag"
            }
        }
        if (lang == com.example.i18n.AppLanguage.AR) {
            return subtitle
                .replace("Bismillah Audio", "صوتيات بسم الله")
                .replace(" · Hors ligne", " · دون اتصال")
                .replace(" · Offline", " · دون اتصال")
        }
        return subtitle
    }

    fun localizedError(lang: com.example.i18n.AppLanguage): String? {
        val err = errorMessage ?: return null
        return when {
            err == "INVALID_RADIO_URL" -> com.example.i18n.pickLang(
                lang,
                "رابط البث الإذاعي غير صالح.",
                "Lien radio invalide.",
                "Invalid radio stream URL.",
                "URL de radio no válida."
            )
            err == "AUDIO_SERVICE_UNAVAILABLE" -> com.example.i18n.pickLang(
                lang,
                "خدمة الصوت غير متوفرة حالياً.",
                "Service audio indisponible.",
                "Audio service unavailable.",
                "Servicio de audio no disponible."
            )
            err.startsWith("STREAM_UNAVAILABLE") -> com.example.i18n.pickLang(
                lang,
                "تعذّر تشغيل البث الصوتي — تحقق من الاتصال.",
                "Flux audio indisponible — vérifiez votre connexion.",
                "Audio stream unavailable — check connection.",
                "Flujo de audio no disponible — revisa tu conexión."
            )
            else -> err
        }
    }
}

class AudioPlayerController(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var progressJob: Job? = null
    private var sleepJob: Job? = null
    private var ayahQueueStartGlobal: Int = 0
    private var ayahQueueEndGlobal: Int = 0
    private var ayahQueueSurah: Int = 0
    private var ayahQueueStartAyah: Int = 1
    var onPodcastPositionUpdate: ((episodeId: String, positionMs: Long) -> Unit)? = null
    private var lastReportedPodcastTick = 0L

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var controllerFuture: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    private val pendingOnConnected = mutableListOf<() -> Unit>()

    private fun connectController(onConnected: (() -> Unit)? = null) {
        val existing = controller
        if (existing != null) {
            onConnected?.invoke()
            return
        }
        if (onConnected != null) pendingOnConnected.add(onConnected)
        if (controllerFuture != null) return
        val token = SessionToken(context, ComponentName(context, QuranAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val c = future.get()
                controller = c
                controllerFuture = null
                c.addListener(playerListener)
                syncFromPlayer(c)
                val callbacks = pendingOnConnected.toList()
                pendingOnConnected.clear()
                callbacks.forEach { it.invoke() }
            }.onFailure {
                controllerFuture = null
                pendingOnConnected.clear()
                _state.update { it.copy(errorMessage = "AUDIO_SERVICE_UNAVAILABLE") }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying, errorMessage = null) }
            if (isPlaying) startProgressLoop() else progressJob?.cancel()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = controller?.duration?.coerceAtLeast(0L) ?: 0L
                )
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val extras = mediaItem?.mediaMetadata?.extras
            if (extras != null) {
                val surah = extras.getInt("surah", _state.value.surahNumber)
                val ayah = extras.getInt("ayah", 0)
                val global = extras.getInt("global", 0)
                val epId = extras.getString("episode_id")
                val title = mediaItem.mediaMetadata.title?.toString().orEmpty()
                val subtitle = mediaItem.mediaMetadata.artist?.toString().orEmpty()
                _state.update {
                    it.copy(
                        surahNumber = surah,
                        currentAyahNumber = ayah,
                        globalAyahNumber = global,
                        isPodcast = epId != null,
                        activeEpisodeId = epId,
                        title = title.ifBlank { it.title },
                        subtitle = subtitle.ifBlank { it.subtitle },
                        queueCount = controller?.mediaItemCount ?: it.queueCount,
                    )
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "STREAM_UNAVAILABLE:${error.errorCodeName}"
                )
            }
        }
    }

    private fun syncFromPlayer(c: MediaController) {
        _state.update {
            it.copy(
                isPlaying = c.isPlaying,
                isBuffering = c.playbackState == Player.STATE_BUFFERING,
                positionMs = c.currentPosition.coerceAtLeast(0L),
                durationMs = c.duration.coerceAtLeast(0L),
            )
        }
        if (c.isPlaying) startProgressLoop()
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val c = controller
                if (c != null && !_state.value.isRadio) {
                    val pos = c.currentPosition.coerceAtLeast(0L)
                    _state.update {
                        it.copy(
                            positionMs = pos,
                            durationMs = c.duration.coerceAtLeast(0L),
                        )
                    }
                    val epId = _state.value.activeEpisodeId
                    if (_state.value.isPodcast && epId != null) {
                        val now = System.currentTimeMillis()
                        if (now - lastReportedPodcastTick >= 5_000L) {
                            lastReportedPodcastTick = now
                            onPodcastPositionUpdate?.invoke(epId, pos)
                        }
                    } else if (!_state.value.isRadio && !_state.value.isAyahSyncMode && _state.value.surahNumber in 1..114 && pos > 1_000L) {
                        val now = System.currentTimeMillis()
                        if (now - lastReportedSurahTick >= 5_000L) {
                            lastReportedSurahTick = now
                            onSurahPositionUpdate?.invoke(_state.value.surahNumber, _state.value.reciterId, pos)
                        }
                    }
                }
                delay(1_000L)
            }
        }
    }

    var onSurahPositionUpdate: ((surahNumber: Int, reciterId: String, positionMs: Long) -> Unit)? = null
    private var lastReportedSurahTick: Long = 0L

    /** Play a full Surah (uses offline local MP3 file first if downloaded & verified). */
    fun playSurah(surahNumber: Int, reciterId: String) {
        val surah = QuranCatalog.surahByNumber(surahNumber) ?: return
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val offlineFile = File(context.filesDir, "audio/${reciter.id}_$surahNumber.mp3")
        val uri = if (offlineFile.exists() && offlineFile.length() > 10_000L) {
            Uri.fromFile(offlineFile)
        } else {
            reciter.surahUrl(surahNumber).toUri()
        }
        val offlineReady = offlineFile.exists() && offlineFile.length() > 10_000L
        val label = "${surah.nameLatin} · ${surah.nameArabic}"
        val subtitle = "${reciter.nameLatin}${if (offlineReady) " · Offline" else ""}"
        val extras = Bundle().apply {
            putInt("surah", surahNumber)
            putInt("ayah", 0)
            putInt("global", 0)
        }
        val item = MediaItem.Builder()
            .setUri(uri)
            .setMediaId("surah_${reciter.id}_$surahNumber")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(label)
                    .setArtist(subtitle)
                    .setExtras(extras)
                    .build()
            )
            .build()

        connectController {
            val c = controller ?: return@connectController
            _state.update {
                it.copy(
                    isRadio = false,
                    isPodcast = false,
                    isOffline = offlineReady,
                    isAyahSyncMode = false,
                    activeRadioId = null,
                    activeEpisodeId = null,
                    reciterId = reciter.id,
                    surahNumber = surahNumber,
                    currentAyahNumber = 0,
                    globalAyahNumber = 0,
                    title = label,
                    subtitle = subtitle,
                    errorMessage = null,
                )
            }
            c.setMediaItem(item)
            c.setPlaybackSpeed(_state.value.playbackSpeed)
            c.prepare()
            c.play()
        }
    }

    /** Resume a Surah at a saved playback position (offline local MP3 first). */
    fun playSurahAtPosition(surahNumber: Int, reciterId: String, positionMs: Long) {
        val surah = QuranCatalog.surahByNumber(surahNumber) ?: return
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val offlineFile = File(context.filesDir, "audio/${reciter.id}_$surahNumber.mp3")
        val offlineReady = offlineFile.exists() && offlineFile.length() > 10_000L
        val uri = if (offlineReady) Uri.fromFile(offlineFile) else reciter.surahUrl(surahNumber).toUri()
        val label = "${surah.nameLatin} · ${surah.nameArabic}"
        val subtitle = "${reciter.nameLatin}${if (offlineReady) " · Offline" else ""}"
        val safePos = positionMs.coerceAtLeast(0L)
        val extras = Bundle().apply {
            putInt("surah", surahNumber)
            putInt("ayah", 0)
            putInt("global", 0)
        }
        val item = MediaItem.Builder()
            .setUri(uri)
            .setMediaId("surah_${reciter.id}_$surahNumber")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(label)
                    .setArtist(subtitle)
                    .setExtras(extras)
                    .build()
            )
            .build()

        connectController {
            val c = controller ?: return@connectController
            _state.update {
                it.copy(
                    isRadio = false,
                    isPodcast = false,
                    isOffline = offlineReady,
                    isAyahSyncMode = false,
                    activeRadioId = null,
                    activeEpisodeId = null,
                    reciterId = reciter.id,
                    surahNumber = surahNumber,
                    currentAyahNumber = 0,
                    globalAyahNumber = 0,
                    positionMs = safePos,
                    title = label,
                    subtitle = subtitle,
                    errorMessage = null,
                )
            }
            c.setMediaItem(item, safePos)
            c.setPlaybackSpeed(_state.value.playbackSpeed)
            c.prepare()
            c.play()
        }
    }

    /** Play an ordered Quran surah playlist via Media3 queue (offline files preferred). */
    fun playSurahPlaylist(playlistTitle: String, surahs: List<Int>, reciterId: String) {
        val valid = com.example.data.catalog.AudioPlaylistCodec.normalizeSurahs(surahs)
        if (valid.isEmpty()) return
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val items = valid.mapNotNull { num ->
            val surah = QuranCatalog.surahByNumber(num) ?: return@mapNotNull null
            val offlineFile = File(context.filesDir, "audio/${reciter.id}_$num.mp3")
            val offlineReady = offlineFile.exists() && offlineFile.length() > 10_000L
            val uri = if (offlineReady) Uri.fromFile(offlineFile) else reciter.surahUrl(num).toUri()
            val extras = Bundle().apply {
                putInt("surah", num)
                putInt("ayah", 0)
                putInt("global", 0)
            }
            MediaItem.Builder()
                .setUri(uri)
                .setMediaId("surah_${reciter.id}_$num")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("${surah.nameLatin} · ${surah.nameArabic}")
                        .setArtist("${reciter.nameLatin}${if (offlineReady) " · Offline" else ""}")
                        .setExtras(extras)
                        .build()
                )
                .build()
        }
        if (items.isEmpty()) return
        val firstNum = valid.first()
        val firstSurah = QuranCatalog.surahByNumber(firstNum) ?: return
        val firstOffline = File(context.filesDir, "audio/${reciter.id}_$firstNum.mp3").let { it.exists() && it.length() > 10_000L }

        connectController {
            val c = controller ?: return@connectController
            _state.update {
                it.copy(
                    isRadio = false,
                    isPodcast = false,
                    isOffline = firstOffline,
                    isAyahSyncMode = false,
                    activeRadioId = null,
                    activeEpisodeId = null,
                    reciterId = reciter.id,
                    surahNumber = firstNum,
                    currentAyahNumber = 0,
                    globalAyahNumber = 0,
                    queueCount = items.size,
                    title = "${firstSurah.nameLatin} · ${firstSurah.nameArabic}",
                    subtitle = "$playlistTitle · ${reciter.nameLatin}",
                    errorMessage = null,
                )
            }
            c.setMediaItems(items)
            c.setPlaybackSpeed(_state.value.playbackSpeed)
            c.prepare()
            c.play()
        }
    }

    /** Play continuous ayah-by-ayah queue for true ayah-level highlight & scroll sync. */
    fun playAyahQueue(surahNumber: Int, startAyah: Int, endAyah: Int? = null, reciterId: String) {
        val surah = QuranCatalog.surahByNumber(surahNumber) ?: return
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val from = startAyah.coerceIn(1, surah.ayahCount)
        val to = (endAyah ?: surah.ayahCount).coerceIn(from, surah.ayahCount)

        ayahQueueSurah = surahNumber
        ayahQueueStartAyah = from
        ayahQueueStartGlobal = surah.startGlobalAyah + (from - 1)
        ayahQueueEndGlobal = surah.startGlobalAyah + (to - 1)

        val items = (from..to).map { ayahNum ->
            val global = surah.startGlobalAyah + (ayahNum - 1)
            val extras = Bundle().apply {
                putInt("surah", surahNumber)
                putInt("ayah", ayahNum)
                putInt("global", global)
            }
            MediaItem.Builder()
                .setUri(reciter.ayahUrl(global).toUri())
                .setMediaId("ayah_${reciter.id}_$global")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("${surah.nameLatin} · $surahNumber:$ayahNum")
                        .setArtist(reciter.nameLatin)
                        .setExtras(extras)
                        .build()
                )
                .build()
        }

        connectController {
            val c = controller ?: return@connectController
            _state.update {
                it.copy(
                    isRadio = false,
                    isPodcast = false,
                    isOffline = false,
                    isAyahSyncMode = true,
                    activeRadioId = null,
                    activeEpisodeId = null,
                    reciterId = reciter.id,
                    surahNumber = surahNumber,
                    currentAyahNumber = from,
                    globalAyahNumber = ayahQueueStartGlobal,
                    title = "${surah.nameLatin} · $surahNumber:$from",
                    subtitle = reciter.nameLatin,
                    errorMessage = null,
                )
            }
            c.setMediaItems(items)
            c.setPlaybackSpeed(_state.value.playbackSpeed)
            c.prepare()
            c.play()
        }
    }

    fun playRadio(
        title: String,
        subtitle: String,
        url: String,
        stationId: String? = null,
    ) {
        if (!com.example.data.catalog.IslamicRadioCatalog.isValidHttpsStreamUrl(url)) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "INVALID_RADIO_URL"
                )
            }
            return
        }
        val item = MediaItem.Builder()
            .setUri(url.toUri())
            .setMediaId("radio_${stationId ?: title}")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(subtitle)
                    .build()
            )
            .build()

        connectController {
            val c = controller ?: return@connectController
            _state.update {
                it.copy(
                    isRadio = true,
                    isPodcast = false,
                    activeEpisodeId = null,
                    activeRadioId = stationId,
                    isAyahSyncMode = false,
                    surahNumber = 0,
                    currentAyahNumber = 0,
                    title = title,
                    subtitle = subtitle,
                    errorMessage = null,
                    positionMs = 0L,
                    durationMs = 0L,
                )
            }
            c.setMediaItem(item)
            c.setPlaybackSpeed(1.0f)
            c.prepare()
            c.play()
        }
    }

    /** Play a Podcast or Islamic Story episode (uses verified offline local file first when downloaded). */
    fun playPodcastEpisodes(
        episodes: List<com.example.data.local.PodcastEpisodeEntity>,
        startIndex: Int = 0,
    ) {
        if (episodes.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, episodes.lastIndex)
        val firstEp = episodes[safeIdx]
        val items = episodes.map { ep ->
            val localFile = ep.localPath?.let { File(it) }
            val uri = if (ep.isDownloaded && localFile != null && localFile.exists() && localFile.length() > 4_096L) {
                Uri.fromFile(localFile)
            } else {
                ep.audioUrl.toUri()
            }
            val extras = Bundle().apply {
                putString("episode_id", ep.id)
            }
            MediaItem.Builder()
                .setUri(uri)
                .setMediaId("podcast_${ep.id}")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(ep.title)
                        .setArtist("${ep.author.ifBlank { "Bismillah Audio" }}${if (ep.isDownloaded) " · Hors ligne" else ""}")
                        .setExtras(extras)
                        .build()
                )
                .build()
        }

        connectController {
            val c = controller ?: return@connectController
            _state.update {
                it.copy(
                    isRadio = false,
                    isAyahSyncMode = false,
                    isPodcast = true,
                    activeRadioId = null,
                    activeEpisodeId = firstEp.id,
                    surahNumber = 0,
                    currentAyahNumber = 0,
                    globalAyahNumber = 0,
                    title = firstEp.title,
                    subtitle = "${firstEp.author.ifBlank { "Bismillah Audio" }}${if (firstEp.isDownloaded) " · Hors ligne" else ""}",
                    positionMs = firstEp.lastPositionMs,
                    queueCount = items.size,
                    errorMessage = null,
                )
            }
            c.setMediaItems(items, safeIdx, firstEp.lastPositionMs.coerceAtLeast(0L))
            c.setPlaybackSpeed(_state.value.playbackSpeed)
            c.prepare()
            c.play()
        }
    }

    fun appendPodcastToQueue(ep: com.example.data.local.PodcastEpisodeEntity) {
        val c = controller ?: return
        val localFile = ep.localPath?.let { File(it) }
        val uri = if (ep.isDownloaded && localFile != null && localFile.exists() && localFile.length() > 4_096L) {
            Uri.fromFile(localFile)
        } else {
            ep.audioUrl.toUri()
        }
        val item = MediaItem.Builder()
            .setUri(uri)
            .setMediaId("podcast_${ep.id}")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(ep.title)
                    .setArtist(ep.author.ifBlank { "Bismillah Audio" })
                    .setExtras(Bundle().apply { putString("episode_id", ep.id) })
                    .build()
            )
            .build()
        c.addMediaItem(item)
        _state.update { it.copy(queueCount = c.mediaItemCount) }
    }

    fun togglePlayPause() {
        val c = controller ?: return
        if (c.isPlaying) {
            val epId = _state.value.activeEpisodeId
            if (_state.value.isPodcast && epId != null) {
                onPodcastPositionUpdate?.invoke(epId, c.currentPosition.coerceAtLeast(0L))
            }
            c.pause()
        } else {
            c.play()
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
    }

    fun seekBy(deltaMs: Long) {
        val c = controller ?: return
        val dur = c.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = (c.currentPosition + deltaMs).coerceIn(0L, dur)
        c.seekTo(target)
        _state.update { it.copy(positionMs = target) }
    }

    fun skipNext() {
        val c = controller ?: return
        if (c.hasNextMediaItem()) {
            c.seekToNextMediaItem()
        } else if (!_state.value.isRadio && _state.value.surahNumber in 1..113) {
            playSurah(_state.value.surahNumber + 1, _state.value.reciterId)
        }
    }

    fun skipPrevious() {
        val c = controller ?: return
        if (c.hasPreviousMediaItem()) {
            c.seekToPreviousMediaItem()
        } else if (!_state.value.isRadio && _state.value.surahNumber in 2..114) {
            playSurah(_state.value.surahNumber - 1, _state.value.reciterId)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safe = speed.coerceIn(0.5f, 2.0f)
        controller?.setPlaybackSpeed(safe)
        _state.update { it.copy(playbackSpeed = safe) }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            AudioRepeatMode.OFF -> AudioRepeatMode.REPEAT_ONE
            AudioRepeatMode.REPEAT_ONE -> AudioRepeatMode.REPEAT_ALL
            AudioRepeatMode.REPEAT_ALL -> AudioRepeatMode.OFF
        }
        val exoMode = when (next) {
            AudioRepeatMode.OFF -> Player.REPEAT_MODE_OFF
            AudioRepeatMode.REPEAT_ONE -> Player.REPEAT_MODE_ONE
            AudioRepeatMode.REPEAT_ALL -> Player.REPEAT_MODE_ALL
        }
        controller?.repeatMode = exoMode
        _state.update { it.copy(repeatMode = next) }
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0) }
            return
        }
        sleepJob = scope.launch {
            var remaining = minutes * 60
            while (remaining > 0) {
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
                delay(1000L)
                remaining--
            }
            controller?.pause()
            _state.update { it.copy(sleepTimerRemainingSec = 0) }
        }
    }

    fun stopAndClear() {
        sleepJob?.cancel()
        progressJob?.cancel()
        controller?.stop()
        controller?.clearMediaItems()
        _state.value = AudioPlaybackState(reciterId = _state.value.reciterId)
    }

    fun release() {
        progressJob?.cancel()
        sleepJob?.cancel()
        pendingOnConnected.clear()
        controllerFuture?.cancel(false)
        controllerFuture = null
        controller?.release()
        controller = null
    }
}
