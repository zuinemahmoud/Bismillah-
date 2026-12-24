package com.example.service

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Private on-device voice recorder for guided Quran Hifz self-evaluation.
 * Recordings are stored EXCLUSIVELY in app-private storage (filesDir/hifz_recordings)
 * and are only created when the user explicitly taps Record after granting RECORD_AUDIO.
 */
class QuranRecordingManager(context: Context) {
    private val dir = File(context.applicationContext.filesDir, "hifz_recordings").apply { mkdirs() }
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var activeKey: String? = null
    private val appContext = context.applicationContext

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun fileFor(key: String): File {
        val safe = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(dir, "$safe.m4a")
    }

    fun hasRecording(key: String): Boolean {
        val f = fileFor(key)
        return f.exists() && f.length() > 0L
    }

    fun listRecordingKeys(): Set<String> =
        dir.listFiles()?.filter { it.isFile && it.extension == "m4a" && it.length() > 0L }
            ?.map { it.nameWithoutExtension }?.toSet().orEmpty()

    fun startRecording(key: String): Boolean {
        stopPlayback()
        stopRecording()
        val dest = fileFor(key)
        return runCatching {
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(22050)
            r.setAudioEncodingBitRate(48000)
            r.setOutputFile(dest.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            activeKey = key
            _isRecording.value = true
            true
        }.getOrElse {
            runCatching { dest.delete() }
            stopRecording()
            false
        }
    }

    fun stopRecording(): File? {
        val key = activeKey
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        activeKey = null
        _isRecording.value = false
        return key?.let { fileFor(it) }?.takeIf { it.exists() && it.length() > 0L }
    }

    fun playRecording(key: String, onDone: () -> Unit = {}): Boolean {
        val f = fileFor(key)
        if (!f.exists() || f.length() == 0L) return false
        stopRecording()
        stopPlayback()
        return runCatching {
            val p = MediaPlayer().apply {
                setDataSource(f.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                    onDone()
                }
                prepare()
                start()
            }
            player = p
            _isPlaying.value = true
            true
        }.getOrElse {
            stopPlayback()
            false
        }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        _isPlaying.value = false
    }

    fun deleteRecording(key: String): Boolean {
        stopPlayback()
        return runCatching { fileFor(key).delete() }.getOrDefault(false)
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
