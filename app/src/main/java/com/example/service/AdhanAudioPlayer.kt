package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

/**
 * LOT 5 — Safe Local Adhan Audio Importer & Player.
 *
 * - Copies user-selected licensed local audio files (audio MIME types) from Android SAF (`OpenDocument`)
 *   into app-private `filesDir/adhan/` with strict size limit (25 MB) and extension check.
 * - Plays ONLY real user-imported local audio files or the system notification/alarm tone.
 * - NEVER synthesizes an Adhan with TTS.
 */
object AdhanAudioPlayer {
    const val MAX_AUDIO_BYTES = 25L * 1024L * 1024L
    private const val ADHAN_DIR = "adhan"
    private const val CUSTOM_AUDIO_BASE = "custom_adhan"

    @Volatile
    private var activePlayer: MediaPlayer? = null

    data class ImportResult(
        val filePath: String,
        val displayName: String,
        val sizeBytes: Long,
    )

    fun importFromUri(context: Context, uri: Uri): Result<ImportResult> = runCatching {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri).orEmpty().lowercase()
        if (mime.isNotEmpty() && !mime.startsWith("audio/")) {
            throw IllegalArgumentException("INVALID_MIME:$mime")
        }

        var displayName = "adhan_audio"
        var reportedSize = -1L
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0 && !c.isNull(nameIdx)) displayName = c.getString(nameIdx)
                if (sizeIdx >= 0 && !c.isNull(sizeIdx)) reportedSize = c.getLong(sizeIdx)
            }
        }
        if (reportedSize > MAX_AUDIO_BYTES) {
            throw IllegalArgumentException("FILE_TOO_LARGE")
        }

        val ext = when {
            displayName.endsWith(".ogg", true) || mime.contains("ogg") -> "ogg"
            displayName.endsWith(".wav", true) || mime.contains("wav") -> "wav"
            displayName.endsWith(".m4a", true) || mime.contains("mp4") || mime.contains("aac") -> "m4a"
            displayName.endsWith(".flac", true) || mime.contains("flac") -> "flac"
            else -> "mp3"
        }

        val dir = File(context.filesDir, ADHAN_DIR).apply { mkdirs() }
        // Remove previous imported copies cleanly so filesDir never accumulates orphaned audio.
        dir.listFiles()?.forEach { old -> if (old.name.startsWith(CUSTOM_AUDIO_BASE)) old.delete() }

        val target = File(dir, "$CUSTOM_AUDIO_BASE.$ext")
        var copied = 0L
        val input = resolver.openInputStream(uri) ?: throw IllegalStateException("UNREADABLE_URI")
        input.use { src ->
            FileOutputStream(target).use { dst ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val read = src.read(buf)
                    if (read <= 0) break
                    copied += read
                    if (copied > MAX_AUDIO_BYTES) {
                        dst.close()
                        target.delete()
                        throw IllegalArgumentException("FILE_TOO_LARGE")
                    }
                    dst.write(buf, 0, read)
                }
            }
        }
        if (copied == 0L) {
            target.delete()
            throw IllegalStateException("EMPTY_FILE")
        }

        ImportResult(
            filePath = target.absolutePath,
            displayName = displayName,
            sizeBytes = copied,
        )
    }

    fun deleteCustomAudio(context: Context, filePath: String) {
        stop()
        if (filePath.isNotBlank()) {
            runCatching { File(filePath).delete() }
        }
        val dir = File(context.filesDir, ADHAN_DIR)
        runCatching {
            dir.listFiles()?.forEach { old -> if (old.name.startsWith(CUSTOM_AUDIO_BASE)) old.delete() }
        }
    }

    fun isCustomAudioValid(filePath: String): Boolean {
        if (filePath.isBlank()) return false
        val file = File(filePath)
        return file.exists() && file.isFile && file.canRead() && file.length() > 0L
    }

    /**
     * Plays a custom local Adhan file if valid, or falls back to the system notification/alarm tone.
     * Respects silent/vibrate ringer modes for notification usage.
     */
    fun playPreviewOrAlert(
        context: Context,
        customFilePath: String,
        useAlarmUsage: Boolean = false,
        respectRingerMode: Boolean = true,
        onStarted: () -> Unit = {},
        onFinished: () -> Unit = {},
    ): Boolean {
        stop()
        if (respectRingerMode && !useAlarmUsage) {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (am != null && am.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                onFinished()
                return false
            }
        }
        val sourceUri: Uri = if (isCustomAudioValid(customFilePath)) {
            Uri.fromFile(File(customFilePath))
        } else {
            val fallbackType = if (useAlarmUsage) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION
            RingtoneManager.getDefaultUri(fallbackType)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return false
        }

        return runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(if (useAlarmUsage) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(context.applicationContext, sourceUri)
                setOnCompletionListener {
                    stop()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onFinished()
                    true
                }
                prepare()
                start()
            }
            activePlayer = player
            onStarted()
            true
        }.getOrElse {
            stop()
            onFinished()
            false
        }
    }

    fun isPlaying(): Boolean = runCatching { activePlayer?.isPlaying == true }.getOrDefault(false)

    fun stop() {
        val current = activePlayer
        activePlayer = null
        if (current != null) {
            runCatching { if (current.isPlaying) current.stop() }
            runCatching { current.release() }
        }
    }
}
