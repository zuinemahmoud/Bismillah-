package com.example.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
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
) {
    val hasActiveTrack: Boolean get() = title.isNotBlank()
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

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    init {
        connectController()
    }

    private fun connectController(onConnected: (() -> Unit)? = null) {
        if (controller != null) {
            onConnected?.invoke()
            return
        }
        val token = SessionToken(context, ComponentName(context, QuranAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            runCatching {
                val c = future.get()
                controller = c
                c.addListener(playerListener)
                syncFromPlayer(c)
                onConnected?.invoke()
            }.onFailure { e ->
                _state.update { it.copy(errorMessage = e.localizedMessage ?: "Audio service unavailable") }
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
                val title = mediaItem.mediaMetadata.title?.toString().orEmpty()
                val subtitle = mediaItem.mediaMetadata.artist?.toString().orEmpty()
                _state.update {
                    it.copy(
                        surahNumber = surah,
                        currentAyahNumber = ayah,
                        globalAyahNumber = global,
                        title = title.ifBlank { it.title },
                        subtitle = subtitle.ifBlank { it.subtitle },
                    )
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Audio error: ${error.errorCodeName}. Check network or download for offline listening."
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
                    _state.update {
                        it.copy(
                            positionMs = c.currentPosition.coerceAtLeast(0L),
                            durationMs = c.duration.coerceAtLeast(0L),
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    /** Play a full Surah (uses offline local MP3 file first if downloaded & verified). */
    fun playSurah(surahNumber: Int, reciterId: String) {
        val surah = QuranCatalog.surahByNumber(surahNumber) ?: return
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val offlineFile = File(context.filesDir, "audio/${reciter.id}_$surahNumber.mp3")
        val uri = if (offlineFile.exists() && offlineFile.length() > 10_000L) {
            Uri.fromFile(offlineFile)
        } else {
            Uri.parse(reciter.surahUrl(surahNumber))
        }
        val label = "${surah.nameLatin} · ${surah.nameArabic}"
        val subtitle = "${reciter.nameLatin}${if (offlineFile.exists()) " · Offline" else ""}"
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
                    isAyahSyncMode = false,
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
                .setUri(Uri.parse(reciter.ayahUrl(global)))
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
                    isAyahSyncMode = true,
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

    fun playRadio(title: String, subtitle: String, url: String) {
        val item = MediaItem.Builder()
            .setUri(Uri.parse(url))
            .setMediaId("radio_$title")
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

    fun togglePlayPause() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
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
        controller?.release()
        controller = null
    }
}
