package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Sober, dignified acoustic cues for floating in-app notifications.
 * Synthesized directly in memory (zero bundled audio bloat, zero clicks/pops via smooth cosine envelope).
 */
enum class SoberBeepKind(val key: String) {
    SOFT_CHIME("soft_chime"),
    SUBTLE_TICK("subtle_tick"),
    ALERT_BELL("alert_bell"),
    SUCCESS("success"),
    WARNING("warning");

    companion object {
        fun fromKey(key: String): SoberBeepKind = entries.find { it.key == key } ?: SOFT_CHIME
    }
}

object SoberSoundNotifier {
    private const val SAMPLE_RATE = 24000
    private val audioExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "bismillah-sober-beep").apply { isDaemon = true }
    }

    /**
     * Pure testable gating check ensuring we never emit sound when muted, disabled, or phone is silent/vibrate.
     */
    fun shouldPlayBeep(
        muteAllNotifications: Boolean,
        floatingNotifSoundEnabled: Boolean,
        ringerMode: Int,
    ): Boolean {
        if (muteAllNotifications) return false
        if (!floatingNotifSoundEnabled) return false
        return ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    /**
     * Plays a short, refined, non-intrusive beep on a background thread.
     * Safely ignores audio hardware issues on restricted/headless environments.
     */
    fun playBeep(
        context: Context,
        kind: SoberBeepKind = SoberBeepKind.SOFT_CHIME,
        muteAllNotifications: Boolean = false,
        floatingNotifSoundEnabled: Boolean = true,
        forcePreview: Boolean = false,
    ) {
        val appCtx = context.applicationContext
        val am = runCatching { appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()
        val ringerMode = am?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        if (!forcePreview && !shouldPlayBeep(muteAllNotifications, floatingNotifSoundEnabled, ringerMode)) {
            return
        }
        if (forcePreview && muteAllNotifications) return

        audioExecutor.execute {
            val samples = synthesize(kind)
            var track: AudioTrack? = null
            runCatching {
                val bufferBytes = samples.size * 2
                val built = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track = built
                built.write(samples, 0, samples.size)
                built.play()
                val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 45L
                Thread.sleep(durationMs)
            }.onFailure {
                // Swallow audio hardware errors cleanly so UI stays completely stable
            }
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    /**
     * Generates smooth PCM-16 sine chime samples with gentle attack/release envelope.
     */
    internal fun synthesize(kind: SoberBeepKind): ShortArray = when (kind) {
        SoberBeepKind.SOFT_CHIME -> concat(
            tone(freqHz = 523.25, durationMs = 68, amplitude = 0.22),
            silence(18),
            tone(freqHz = 659.25, durationMs = 95, amplitude = 0.16),
        )
        SoberBeepKind.SUBTLE_TICK -> tone(freqHz = 440.0, durationMs = 46, amplitude = 0.14)
        SoberBeepKind.ALERT_BELL -> concat(
            tone(freqHz = 587.33, durationMs = 90, amplitude = 0.24),
            silence(55),
            tone(freqHz = 587.33, durationMs = 110, amplitude = 0.20),
        )
        SoberBeepKind.SUCCESS -> concat(
            tone(freqHz = 493.88, durationMs = 62, amplitude = 0.18),
            silence(16),
            tone(freqHz = 659.25, durationMs = 62, amplitude = 0.18),
            silence(16),
            tone(freqHz = 783.99, durationMs = 105, amplitude = 0.14),
        )
        SoberBeepKind.WARNING -> concat(
            tone(freqHz = 369.99, durationMs = 85, amplitude = 0.20),
            silence(30),
            tone(freqHz = 329.63, durationMs = 110, amplitude = 0.17),
        )
    }

    private fun tone(freqHz: Double, durationMs: Int, amplitude: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        val attackSamples = (count * 0.14).toInt().coerceAtLeast(1)
        val releaseSamples = (count * 0.45).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val env = when {
                i < attackSamples -> 0.5 * (1.0 - kotlin.math.cos(PI * i / attackSamples))
                i > count - releaseSamples -> {
                    val pos = (count - i).toDouble() / releaseSamples
                    0.5 * (1.0 - kotlin.math.cos(PI * pos))
                }
                else -> 1.0
            }
            val wave = sin(2.0 * PI * freqHz * i / SAMPLE_RATE) +
                0.15 * sin(4.0 * PI * freqHz * i / SAMPLE_RATE)
            val sample = (wave * amplitude * env * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun silence(durationMs: Int): ShortArray =
        ShortArray((SAMPLE_RATE * durationMs) / 1000)

    private fun concat(vararg parts: ShortArray): ShortArray {
        val total = parts.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (p in parts) {
            p.copyInto(result, offset)
            offset += p.size
        }
        return result
    }
}
