package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.AiChatMessage
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.service.ArabicSpeechManager
import com.example.ui.AiUiState
import com.example.ui.RafiqViewModel

private fun tr(lang: AppLanguage, ar: String, fr: String, en: String) = when (lang) {
    AppLanguage.AR -> ar
    AppLanguage.EN -> en
    AppLanguage.FR -> fr
}

@Composable
fun AssistantScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    messages: List<AiChatMessage>,
    aiState: AiUiState,
    onOpenAiSettings: () -> Unit = {},
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val speech = remember { ArabicSpeechManager(context) }
    val isSpeaking by speech.isSpeaking.collectAsState()
    val isListening by speech.isListening.collectAsState()
    val availableVoices by speech.availableVoices.collectAsState()
    val selectedVoiceName by speech.selectedVoiceName.collectAsState()
    val speechRate by speech.speechRate.collectAsState()

    LaunchedEffect(Unit) {
        speech.initTts(settings.ttsArabicVoiceName)
        speech.setSpeechRate(settings.ttsSpeechRate)
    }
    DisposableEffect(Unit) {
        onDispose { speech.release() }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speech.startDictation(
                localeTag = when (settings.language) {
                    AppLanguage.AR -> "ar-MA"
                    AppLanguage.EN -> "en-US"
                    AppLanguage.FR -> "fr-FR"
                },
                onResult = { spoken -> input = if (input.isBlank()) spoken else "$input $spoken" },
                onError = { err -> voiceStatus = err }
            )
        } else {
            voiceStatus = tr(settings.language, "تم رفض إذن الميكروفون", "Permission microphone refusée", "Microphone permission denied")
        }
    }

    val starterPrompts = when (settings.language) {
        AppLanguage.AR -> listOf(
            "قارن بين تفسير ابن كثير والسعدي لسورة العصر",
            "ما هي أركان الصلاة في المذهب المالكي؟",
            "اذكر أحاديث صحيحة في فضل قراءة القرآن",
        )
        AppLanguage.EN -> listOf(
            "Compare Ibn Kathir and As-Sa'di on Surah Al-Asr",
            "Summarize Maliki vs Shafi'i views on Basmala in prayer",
            "Authentic hadiths about the merit of learning the Quran",
        )
        AppLanguage.FR -> listOf(
            "Comparez Ibn Kathir et As-Sa'di sur Sourate Al-Asr",
            "Quels sont les avis des écoles sur la Basmala en prière ?",
            "Hadiths authentiques sur le mérite de l'apprentissage du Coran",
        )
    }

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty() || aiState is AiUiState.Streaming) {
            listState.animateScrollToItem((messages.size).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header: الفقيه — Al-Faqih
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(settings.language, "الفقيه · المساعد التوثيقي", "الفقيه — Al-Faqih", "الفقيه — Al-Faqih"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(s.assistantSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showVoiceDialog = true }, modifier = Modifier.testTag("faqih_voice_settings_btn")) {
                        Icon(
                            Icons.Filled.RecordVoiceOver,
                            contentDescription = tr(settings.language, "الصوت العربي", "Voix arabe", "Arabic voice"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (isSpeaking) {
                        IconButton(onClick = { speech.stopSpeaking() }) {
                            Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearAiChat() }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = s.delete)
                        }
                    }
                    Switch(
                        checked = settings.aiEnabled,
                        onCheckedChange = { viewModel.setAiEnabled(it) },
                        modifier = Modifier.testTag("ai_enable_switch")
                    )
                }

                val configuredConnections = remember(settings) {
                    UserPreferencesRepository.resolveAiConnections(settings).filter { it.enabled }
                }
                val activeConn = remember(configuredConnections, settings.activeAiConnectionId) {
                    configuredConnections.find { it.slot == settings.activeAiConnectionId }
                        ?: configuredConnections.firstOrNull()
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = tr(
                            settings.language,
                            "مساعد تعليمي وتوثيقي فقط — لا يُصدر فتاوى ولا يُغني عن العلماء.",
                            "Assistant documentaire uniquement — ne remplace jamais un savant / mufti.",
                            "Documentary aid only — never issues fatwas or replaces qualified scholars."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeConn?.let {
                            val badge = if (it.type == com.example.ai.AiProviderType.GEMINI_NATIVE) "Gemini" else "API"
                            "$badge : ${it.name.ifBlank { it.modelId }} (${it.modelId})"
                        } ?: if (settings.primaryAiType == "firebase" && settings.primaryAiEnabled) {
                            tr(settings.language, "الوضع: Firebase Gemini أو أضف مفتاحك", "Mode : Firebase Gemini (ou ajoutez vos clés)", "Mode: Firebase Gemini (or add your keys)")
                        } else {
                            tr(settings.language, "لا توجد واجهة API مضافة", "Aucune API configurée", "No API configured")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeConn != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onOpenAiSettings,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("assistant_open_ai_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr(settings.language, "إعدادات API", "Configurer l'IA", "AI Settings"), maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = settings.aiSourceQuran,
                        onClick = { viewModel.setAiSourceFilters(!settings.aiSourceQuran, settings.aiSourceHadith, settings.aiSourceLibrary) },
                        label = { Text(tr(settings.language, "القرآن", "Coran", "Quran")) }
                    )
                    FilterChip(
                        selected = settings.aiSourceHadith,
                        onClick = { viewModel.setAiSourceFilters(settings.aiSourceQuran, !settings.aiSourceHadith, settings.aiSourceLibrary) },
                        label = { Text(tr(settings.language, "الحديث", "Hadiths", "Hadith")) }
                    )
                    FilterChip(
                        selected = settings.aiSourceLibrary,
                        onClick = { viewModel.setAiSourceFilters(settings.aiSourceQuran, settings.aiSourceHadith, !settings.aiSourceLibrary) },
                        label = { Text(tr(settings.language, "المكتبة", "Livres", "Books")) }
                    )
                }
            }
        }

        if (!settings.aiEnabled) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text(s.assistantDisabledMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { viewModel.setAiEnabled(true) }, shape = RoundedCornerShape(14.dp)) {
                    Text(s.enableAi)
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && aiState is AiUiState.Idle) {
                    item {
                        Text(
                            text = tr(settings.language, "أسئلة مقترحة", "Suggestions documentaires", "Suggested questions"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(starterPrompts) { prompt ->
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.askAi(prompt) },
                                    label = { Text(prompt) }
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = if (msg.isUser) null else BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(0.90f)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        if (!msg.isUser) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) speech.stopSpeaking()
                                        else speech.speakArabic(msg.text)
                                    },
                                    modifier = Modifier.testTag("faqih_tts_btn_${msg.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = tr(settings.language, "قراءة صوتية", "Écouter la réponse", "Read aloud"),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (!msg.providerUsed.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    ) {
                                        Text(
                                            text = msg.providerUsed,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (!msg.isUser && msg.sources.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth(0.95f)
                            ) {
                                items(msg.sources, key = { "${msg.id}_${it.label}" }) { src ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = "${src.type}: ${src.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                when (aiState) {
                    is AiUiState.Loading -> item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(tr(settings.language, "جاري البحث في المصادر...", "Recherche des sources vérifiées...", "Searching verified sources..."), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    is AiUiState.Streaming -> item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Text(text = aiState.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                        }
                    }
                    is AiUiState.Error -> item {
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                            Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                        }
                    }
                    AiUiState.Idle -> Unit
                }
            }

            voiceStatus?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            // Input bar with explicit-tap voice dictation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        voiceStatus = null
                        if (isListening) {
                            speech.stopListening()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                speech.startDictation(
                                    localeTag = when (settings.language) {
                                        AppLanguage.AR -> "ar-MA"
                                        AppLanguage.EN -> "en-US"
                                        AppLanguage.FR -> "fr-FR"
                                    },
                                    onResult = { spoken -> input = if (input.isBlank()) spoken else "$input $spoken" },
                                    onError = { err -> voiceStatus = err }
                                )
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.testTag("faqih_mic_btn")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = tr(settings.language, "إدخال صوتي", "Dictée vocale", "Voice input"),
                        tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                    placeholder = { Text(s.assistantPlaceholder) },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (input.isNotBlank()) {
                                viewModel.askAi(input)
                                input = ""
                            }
                        },
                        enabled = aiState !is AiUiState.Loading && aiState !is AiUiState.Streaming,
                        modifier = Modifier.testTag("ai_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = s.send, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }

    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            title = { Text(tr(settings.language, "إعدادات الصوت العربي", "Voix arabe (TTS)", "Arabic Voice (TTS)")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (availableVoices.isEmpty()) {
                        Text(
                            text = tr(
                                settings.language,
                                "لم يبلغ النظام عن أصوات عربية مثبتة حاليًا. يمكنك تثبيت حزمة الصوت العربي من إعدادات TTS في الهاتف.",
                                "Aucune voix arabe installée détectée sur cet appareil. Installez un pack vocal arabe dans les paramètres Android TTS.",
                                "No Arabic TTS voices reported by this device yet. Install an Arabic voice pack in Android TTS settings."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        availableVoices.take(6).forEach { v ->
                            FilterChip(
                                selected = selectedVoiceName == v.name,
                                onClick = {
                                    speech.selectVoice(v.name)
                                    viewModel.setTtsPreferences(v.name, speechRate)
                                },
                                label = {
                                    Text(
                                        (if (v.likelyMale) "♂ " else "") + v.displayLabel,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                    Text(
                        text = tr(
                            settings.language,
                            "سرعة القراءة: ${"%.2f".format(speechRate)}×",
                            "Vitesse : ${"%.2f".format(speechRate)}×",
                            "Speed: ${"%.2f".format(speechRate)}×"
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = speechRate,
                        onValueChange = {
                            speech.setSpeechRate(it)
                            viewModel.setTtsPreferences(selectedVoiceName, it)
                        },
                        valueRange = 0.6f..1.4f
                    )
                    OutlinedButton(onClick = {
                        speech.speakArabic("السَّلَامُ عَلَيْكُمْ، أَنَا الفَقِيهُ، مُسَاعِدُكَ التَّوْثِيقِيُّ فِي بِسْمِ اللَّهِ.")
                    }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(settings.language, "تجربة الصوت", "Tester la voix", "Test voice"))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceDialog = false }) {
                    Text(tr(settings.language, "تم", "Fermer", "Done"))
                }
            }
        )
    }
}
