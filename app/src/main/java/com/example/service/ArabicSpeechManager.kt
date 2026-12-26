package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class ArabicVoiceOption(
    val name: String,
    val displayLabel: String,
    val localeTag: String,
    val isOffline: Boolean,
    val likelyMale: Boolean,
)

/**
 * Manages Arabic Text-to-Speech (TTS) and optional explicit-tap Speech-to-Text (STT)
 * for Al-Faqih (الفقيه).
 *
 * Honesty contract:
 * - Lists ONLY genuine voices reported by the device's installed TTS engine.
 * - Never claims a male Arabic voice is available when none is installed on the device.
 * - Never starts the microphone automatically; STT runs only on explicit user action
 *   after RECORD_AUDIO permission is granted.
 */
class ArabicSpeechManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<ArabicVoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<ArabicVoiceOption>> = _availableVoices.asStateFlow()

    private val _selectedVoiceName = MutableStateFlow("")
    val selectedVoiceName: StateFlow<String> = _selectedVoiceName.asStateFlow()

    private val _speechRate = MutableStateFlow(0.95f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _sttError = MutableStateFlow<String?>(null)
    val sttError: StateFlow<String?> = _sttError.asStateFlow()

    fun initTts(preferredVoiceName: String = "", language: AppLanguage = AppLanguage.AR) {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val offlineTag = pickLang(language, "دون اتصال", "Hors ligne", "Offline", "Sin conexión")
                val voices = engine.voices.orEmpty()
                    .filter { it.locale.language.equals("ar", ignoreCase = true) }
                    .map { voice ->
                        val lower = voice.name.lowercase(Locale.ROOT)
                        val maleHint = lower.contains("male") || lower.contains("-m-") ||
                            lower.contains("#male") || lower.endsWith("m") ||
                            lower.contains("ard") || lower.contains("are") || lower.contains("arc")
                        val offline = !voice.isNetworkConnectionRequired
                        val label = buildString {
                            val displayLoc = if (language == AppLanguage.AR) {
                                voice.locale.getDisplayName(Locale.forLanguageTag("ar"))
                            } else {
                                voice.locale.displayName
                            }
                            append(displayLoc.ifBlank { if (language == AppLanguage.AR) "العربية" else voice.locale.toLanguageTag() })
                            if (language != AppLanguage.AR) {
                                append(" · ")
                                append(voice.name.substringAfterLast('-').take(16))
                            }
                            if (offline) append(" ($offlineTag)")
                        }
                        ArabicVoiceOption(
                            name = voice.name,
                            displayLabel = label,
                            localeTag = voice.locale.toLanguageTag(),
                            isOffline = offline,
                            likelyMale = maleHint,
                        )
                    }
                    .sortedWith(compareByDescending<ArabicVoiceOption> { it.likelyMale }.thenByDescending { it.isOffline })

                _availableVoices.value = voices

                val targetVoice: Voice? = when {
                    preferredVoiceName.isNotBlank() -> engine.voices?.find { it.name == preferredVoiceName }
                    voices.isNotEmpty() -> engine.voices?.find { it.name == voices.first().name }
                    else -> null
                }
                if (targetVoice != null) {
                    engine.voice = targetVoice
                    _selectedVoiceName.value = targetVoice.name
                } else {
                    engine.language = Locale.forLanguageTag("ar-SA")
                }

                engine.setSpeechRate(_speechRate.value)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { _isSpeaking.value = true }
                    override fun onDone(utteranceId: String?) { _isSpeaking.value = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { _isSpeaking.value = false }
                    override fun onError(utteranceId: String?, errorCode: Int) { _isSpeaking.value = false }
                })
                _ttsReady.value = true
            }
        }
    }

    fun selectVoice(voiceName: String) {
        val engine = tts ?: return
        val match = engine.voices?.find { it.name == voiceName } ?: return
        engine.voice = match
        _selectedVoiceName.value = match.name
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.6f, 1.5f)
        _speechRate.value = clamped
        tts?.setSpeechRate(clamped)
    }

    fun speakArabic(text: String, pitch: Float = 0.96f) {
        val cleaned = text.replace(Regex("[*_#`>]+"), " ").trim()
        if (cleaned.isEmpty()) return
        if (tts == null) initTts()
        val engine = tts ?: return
        engine.setPitch(pitch.coerceIn(0.7f, 1.3f))
        engine.setSpeechRate(_speechRate.value)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, UUID.randomUUID().toString())
        _isSpeaking.value = true
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun startDictation(
        localeTag: String = "ar-MA",
        language: AppLanguage = AppLanguage.AR,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        _sttError.value = null
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            val msg = pickLang(
                language,
                "التعرف الصوتي غير متاح على هذا الجهاز.",
                "Reconnaissance vocale indisponible sur cet appareil.",
                "Speech recognition is unavailable on this device.",
                "Reconocimiento de voz no disponible en este dispositivo."
            )
            _sttError.value = msg
            onError(msg)
            return
        }
        stopListening()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { _isListening.value = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { _isListening.value = false }
            override fun onError(error: Int) {
                _isListening.value = false
                val msg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> pickLang(language, "خطأ في صوت الميكروفون", "Erreur audio du microphone", "Microphone audio error", "Error de audio del micrófono")
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> pickLang(language, "إذن الميكروفون مطلوب", "Permission microphone requise", "Microphone permission required", "Se requiere permiso de micrófono")
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> pickLang(language, "الاتصال بالشبكة مطلوب للإملاء الصوتي", "Réseau requis pour la dictée vocale", "Network required for voice dictation", "Se requiere red para el dictado de voz")
                    SpeechRecognizer.ERROR_NO_MATCH -> pickLang(language, "لم يتم التعرف على أي كلام", "Aucune parole reconnue", "No speech recognized", "No se reconoció ningún discurso")
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> pickLang(language, "انتهت مهلة الاستماع", "Temps d'écoute écoulé", "Listening timed out", "Tiempo de escucha agotado")
                    else -> pickLang(language, "خطأ في الإملاء الصوتي", "Erreur de dictée ($error)", "Dictation error ($error)", "Error de dictado ($error)")
                }
                _sttError.value = msg
                onError(msg)
            }
            override fun onResults(results: Bundle?) {
                _isListening.value = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty().trim()
                if (text.isNotEmpty()) onResult(text)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        recognizer.startListening(intent)
    }

    fun stopListening() {
        runCatching { speechRecognizer?.stopListening() }
        runCatching { speechRecognizer?.cancel() }
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        _isListening.value = false
    }

    fun release() {
        stopListening()
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        _ttsReady.value = false
    }
}
