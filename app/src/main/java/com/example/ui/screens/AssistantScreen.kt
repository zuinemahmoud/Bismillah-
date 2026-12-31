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
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.AiChatMessage
import com.example.data.catalog.QuranCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.service.ArabicSpeechManager
import com.example.ui.AiUiState
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits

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
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val currentSurah = remember(settings.lastSurah) {
        QuranCatalog.surahByNumber(settings.lastSurah) ?: QuranCatalog.allSurahs.first()
    }
    val filteredMessages = remember(messages, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) messages
        else messages.filter { m ->
            m.text.lowercase().contains(q) || m.sources.any { it.label.lowercase().contains(q) }
        }
    }

    val speech = remember { ArabicSpeechManager(context) }
    val isSpeaking by speech.isSpeaking.collectAsState()
    val isListening by speech.isListening.collectAsState()
    val availableVoices by speech.availableVoices.collectAsState()
    val selectedVoiceName by speech.selectedVoiceName.collectAsState()
    val speechRate by speech.speechRate.collectAsState()

    LaunchedEffect(settings.language) {
        speech.initTts(settings.ttsArabicVoiceName, settings.language)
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
                    AppLanguage.ES -> "es-ES"
                    AppLanguage.FR -> "fr-FR"
                },
                language = settings.language,
                onResult = { spoken -> input = if (input.isBlank()) spoken else "$input $spoken" },
                onError = { err -> voiceStatus = err }
            )
        } else {
            voiceStatus = pickLang(
                settings.language,
                "تم رفض إذن الميكروفون",
                "Permission microphone refusée",
                "Microphone permission denied",
                "Permiso de micrófono denegado"
            )
        }
    }

    val starterPrompts = remember(settings.language) {
        when (settings.language) {
            AppLanguage.AR -> listOf(
                "قارن بين تفسير ابن كثير والسعدي لسورة العصر",
                "ما هي أركان الصلاة في المذهب المالكي؟",
                "اذكر أحاديث صحيحة في فضل قراءة القرآن",
                "ضع لي خطة ميسّرة لحفظ جزء عمّ في شهر",
                "أدعية مأثورة عند الكرب والهم",
                "كيف أزيد الخشوع والطمأنينة في الصلاة؟",
            )
            AppLanguage.EN -> listOf(
                "Compare Ibn Kathir and As-Sa'di on Surah Al-Asr",
                "Summarize Maliki vs Shafi'i views on Basmala in prayer",
                "Authentic hadiths about the merit of learning the Quran",
                "Create a gentle 30-day plan to memorize Juz Amma",
                "Authentic prophetic duas during distress",
                "How to improve focus (Khushu') in daily prayer?",
            )
            AppLanguage.ES -> listOf(
                "Compara a Ibn Kathir y As-Sa'di sobre la Sura Al-Asr",
                "Resume las posturas malikí y shafi'í sobre la Basmala en la oración",
                "Hadices auténticos sobre el mérito de aprender el Corán",
                "Plan de 30 días para memorizar Yuz Amma",
                "Súplicas proféticas auténticas en momentos difíciles",
                "¿Cómo mejorar la concentración en la oración?",
            )
            AppLanguage.FR -> listOf(
                "Comparez Ibn Kathir et As-Sa'di sur Sourate Al-Asr",
                "Quels sont les avis des écoles sur la Basmala en prière ?",
                "Hadiths authentiques sur le mérite de l'apprentissage du Coran",
                "Programme simple sur 30 jours pour mémoriser Juz Amma",
                "Invocations authentiques en cas d'épreuve",
                "Comment développer le Khushu' dans la prière ?",
            )
        }
    }

    val quickModes = remember(settings.language) {
        when (settings.language) {
            AppLanguage.AR -> listOf(
                "تفسير مبسط" to "فسّر لي بإيجاز ووضوح مع ذكر المصدر: ",
                "مقارنة المذاهب" to "قارن بين آراء العلماء والمذاهب بإيجاز: ",
                "تخريج حديث" to "ما درجة صحة هذا الحديث ومصدره؟ ",
                "تدبر عملي" to "أعطني فوائد عملية للتدبر في: ",
                "خطة حفظ" to "اقترح خطة يومية ميسرة لحفظ: ",
            )
            AppLanguage.FR -> listOf(
                "Tafsir simple" to "Explique simplement avec les sources : ",
                "Avis des écoles" to "Compare les avis des écoles avec nuance : ",
                "Source Hadith" to "Quelle est l'authenticité et la source de : ",
                "Tadabbur" to "Quelles leçons pratiques tirer de : ",
                "Plan Hifz" to "Propose un plan quotidien simple pour mémoriser : ",
            )
            AppLanguage.ES -> listOf(
                "Tafsir simple" to "Explica con sencillez y fuentes: ",
                "Comparativa" to "Compara las posturas de las escuelas sobre: ",
                "Fuente Hadiz" to "¿Cuál es la autenticidad y fuente de: ",
                "Reflexión" to "¿Qué lecciones prácticas podemos extraer de: ",
                "Plan Hifz" to "Sugiere un plan diario para memorizar: ",
            )
            AppLanguage.EN -> listOf(
                "Simple Tafsir" to "Explain simply with verified sources: ",
                "Compare Views" to "Compare scholarly views neutrally on: ",
                "Hadith Source" to "What is the grading and source of: ",
                "Reflection" to "Practical reflections and lessons from: ",
                "Hifz Plan" to "Suggest a gentle daily plan to memorize: ",
            )
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val showJumpToBottom by remember(filteredMessages.size, aiState) {
        derivedStateOf {
            val total = filteredMessages.size + (if (aiState !is AiUiState.Idle) 1 else 0)
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 3 && lastVisible < (total - 2)
        }
    }

    LaunchedEffect(filteredMessages.size, aiState, searchQuery) {
        if (searchQuery.isBlank() && (filteredMessages.isNotEmpty() || aiState is AiUiState.Streaming || aiState is AiUiState.Loading)) {
            val starterItem = if (messages.isEmpty() && aiState is AiUiState.Idle) 1 else 0
            val tailItem = if (aiState !is AiUiState.Idle) 1 else 0
            val lastIdx = (starterItem + filteredMessages.size + tailItem - 1).coerceAtLeast(0)
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: lastIdx
            if (aiState !is AiUiState.Streaming || lastVisible >= lastIdx - 2) {
                listState.animateScrollToItem(lastIdx)
            }
        }
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_bg_dark_motif,
        darkAlpha = 0.34f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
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
                            text = pickLang(
                                settings.language,
                                "الفقيه · المساعد التوثيقي",
                                "الفقيه — Al-Faqih",
                                "الفقيه — Al-Faqih",
                                "الفقيه — Al-Faqih"
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(s.assistantSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showVoiceDialog = true }, modifier = Modifier.testTag("faqih_voice_settings_btn")) {
                        Icon(
                            Icons.Filled.RecordVoiceOver,
                            contentDescription = pickLang(settings.language, "الصوت العربي", "Voix arabe", "Arabic voice", "Voz árabe"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchOpen = !searchOpen
                                if (!searchOpen) searchQuery = ""
                            },
                            modifier = Modifier.testTag("faqih_search_btn")
                        ) {
                            Icon(
                                imageVector = if (searchOpen) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = pickLang(settings.language, "بحث في المحادثة", "Rechercher dans le fil", "Search chat", "Buscar en el chat"),
                                tint = if (searchOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val transcript = messages.joinToString("\n\n") { msg ->
                                    val speaker = if (msg.isUser) {
                                        pickLang(settings.language, "أنت", "Vous", "You", "Tú")
                                    } else {
                                        pickLang(settings.language, "الفقيه", "Al-Faqih", "Al-Faqih", "Al-Faqih")
                                    }
                                    "$speaker:\n${msg.text}"
                                }
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Al-Faqih Chat", transcript))
                                viewModel.showMessage(
                                    pickLang(settings.language, "تم نسخ المحادثة كاملة.", "Conversation copiée.", "Full chat copied.", "Conversación copiada.")
                                )
                            },
                            modifier = Modifier.testTag("faqih_copy_all_btn")
                        ) {
                            Icon(
                                Icons.Filled.ContentCopy,
                                contentDescription = pickLang(settings.language, "نسخ المحادثة", "Copier tout le fil", "Copy chat", "Copiar chat"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isSpeaking) {
                        IconButton(onClick = { speech.stopSpeaking() }) {
                            Icon(Icons.Filled.Stop, contentDescription = s.pause, tint = MaterialTheme.colorScheme.error)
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

                if (searchOpen) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = pickLang(settings.language, "مسح", "Effacer", "Clear", "Limpiar"), modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                pickLang(settings.language, "ابحث في الردود والمصادر...", "Filtrer les réponses et sources...", "Filter replies & sources...", "Filtrar respuestas y fuentes..."),
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("faqih_search_input")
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
                        text = pickLang(
                            settings.language,
                            "مساعد تعليمي وتوثيقي فقط — لا يُصدر فتاوى ولا يُغني عن العلماء.",
                            "Assistant documentaire uniquement — ne remplace jamais un savant / mufti.",
                            "Documentary aid only — never issues fatwas or replaces qualified scholars.",
                            "Asistente documental únicamente — nunca emite fatwas ni sustituye a los sabios."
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
                            if (settings.language == AppLanguage.AR) {
                                val badgeAr = if (it.type == com.example.ai.AiProviderType.GEMINI_NATIVE) "المزود الأساسي" else "مزود مخصص"
                                "$badgeAr : ${it.name.takeIf { n -> n.isNotBlank() && !n.any { ch -> ch in 'A'..'Z' || ch in 'a'..'z' } } ?: "الفقيه الذكي"}"
                            } else {
                                val badge = if (it.type == com.example.ai.AiProviderType.GEMINI_NATIVE) "Gemini" else "API"
                                "$badge : ${it.name.ifBlank { it.modelId }} (${it.modelId})"
                            }
                        } ?: if (settings.primaryAiType == "firebase" && settings.primaryAiEnabled) {
                            pickLang(
                                settings.language,
                                "الوضع: المساعد السحابي أو أضف مفتاحك",
                                "Mode : Firebase Gemini (ou ajoutez vos clés)",
                                "Mode: Firebase Gemini (or add your keys)",
                                "Modo: Firebase Gemini (o añade tus claves)"
                            )
                        } else {
                            pickLang(
                                settings.language,
                                "لا توجد واجهة مضافة بعد",
                                "Aucune API configurée",
                                "No API configured",
                                "Ninguna API configurada"
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeConn != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onOpenAiSettings,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("assistant_open_ai_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(pickLang(settings.language, "إعدادات المساعد", "Configurer l'IA", "AI Settings", "Ajustes de IA"), maxLines = 1)
                    }
                }
                // LOT 8: 8 Assistant Profiles (educational aids, never religious authorities)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    items(com.example.ai.AlFaqihProfile.entries, key = { it.id }) { prof ->
                        FilterChip(
                            selected = settings.aiProfileId == prof.id,
                            onClick = { viewModel.setAlFaqihPreferences(profileId = prof.id) },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(prof.title(settings.language)) },
                            modifier = Modifier.testTag("faqih_profile_${prof.id}")
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    item {
                        FilterChip(
                            selected = settings.aiSourceQuran,
                            onClick = { viewModel.setAiSourceFilters(!settings.aiSourceQuran, settings.aiSourceHadith, settings.aiSourceLibrary) },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(pickLang(settings.language, "القرآن", "Coran", "Quran", "Corán")) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.aiSourceHadith,
                            onClick = { viewModel.setAiSourceFilters(settings.aiSourceQuran, !settings.aiSourceHadith, settings.aiSourceLibrary) },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(pickLang(settings.language, "الحديث", "Hadiths", "Hadith", "Hadices")) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.aiSourceLibrary,
                            onClick = { viewModel.setAiSourceFilters(settings.aiSourceQuran, settings.aiSourceHadith, !settings.aiSourceLibrary) },
                            shape = RoundedCornerShape(6.dp),
                            label = { Text(pickLang(settings.language, "المكتبة", "Livres", "Books", "Libros")) }
                        )
                    }
                }
                // Quick AI mode templates + contextual Surah action row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "ctx_surah") {
                        val surahTitle = if (settings.language == AppLanguage.AR) currentSurah.nameArabic else currentSurah.nameLatin
                        val surahPrompt = when (settings.language) {
                            AppLanguage.AR -> "لخّص مقاصد سورة ${currentSurah.nameArabic} مع فوائد الآية ${settings.lastAyah}"
                            AppLanguage.FR -> "Résume les thèmes de Sourate ${currentSurah.nameLatin} (verset ${settings.lastAyah})"
                            AppLanguage.ES -> "Resume los temas de Sura ${currentSurah.nameLatin} (aleyas hasta ${settings.lastAyah})"
                            AppLanguage.EN -> "Summarize themes of Surah ${currentSurah.nameLatin} around ayah ${settings.lastAyah}"
                        }
                        OutlinedButton(
                            onClick = { viewModel.askAi(surahPrompt) },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("faqih_ctx_surah_btn"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                pickLang(settings.language, "سورة $surahTitle", "Sourate $surahTitle", "Surah $surahTitle", "Sura $surahTitle"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    items(quickModes, key = { it.first }) { (label, prefix) ->
                        OutlinedButton(
                            onClick = { input = prefix },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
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
                Button(onClick = { viewModel.setAiEnabled(true) }, shape = RoundedCornerShape(8.dp)) {
                    Text(s.enableAi)
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && aiState is AiUiState.Idle) {
                    item {
                        Text(
                            text = pickLang(settings.language, "أسئلة مقترحة", "Suggestions documentaires", "Suggested questions", "Preguntas sugeridas"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(starterPrompts) { prompt ->
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.askAi(prompt) },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    label = { Text(prompt) }
                                )
                            }
                        }
                    }
                }

                items(filteredMessages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = if (msg.isUser) null else BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!msg.isUser) {
                                    val prof = com.example.ai.AlFaqihProfile.fromId(msg.profileId ?: settings.aiProfileId)
                                    val datePart = msg.generatedDate?.let { " · " + formatLocalizedDigits(it, settings.useArabicIndicNumerals) }.orEmpty()
                                    Text(
                                        text = pickLang(
                                            settings.language,
                                            "خلاصة ذكاء اصطناعي (${prof.titleAr})$datePart — ليست فتوى",
                                            "Synthèse IA (${prof.titleFr})$datePart — pas une fatwa",
                                            "AI synthesis (${prof.titleEn})$datePart — not a fatwa",
                                            "Síntesis IA (${prof.titleEs})$datePart — no es fatwa"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = formatLocalizedDigits(msg.text, settings.useArabicIndicNumerals),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (!msg.isUser && msg.sources.isEmpty()) {
                                    Text(
                                        text = pickLang(
                                            settings.language,
                                            "تنبيه: لم تُرفق مقتطفات محلية موثقة بهذا الرد — تحقق من المراجع قبل الاعتماد عليها.",
                                            "Point non vérifié : aucun extrait local vérifié n'a été joint à cette réponse.",
                                            "Unverified note: no verified local excerpt was attached to this reply.",
                                            "Punto no verificado: no se adjuntó ningún extracto local verificado."
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        if (!msg.isUser) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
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
                                        contentDescription = pickLang(settings.language, "قراءة صوتية", "Écouter la réponse", "Read aloud", "Leer en voz alta"),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val fullText = buildString {
                                            append(msg.text)
                                            if (msg.sources.isNotEmpty()) {
                                                append("\n\n—\n")
                                                msg.sources.forEach { src -> append("• ${src.label}\n") }
                                            }
                                        }.trimEnd()
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Al-Faqih", fullText))
                                        viewModel.showMessage(pickLang(settings.language, "تم نسخ الرد والمصادر.", "Réponse et sources copiées.", "Reply & sources copied.", "Respuesta y fuentes copiadas."))
                                    },
                                    modifier = Modifier.testTag("faqih_copy_btn_${msg.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        contentDescription = pickLang(settings.language, "نسخ", "Copier", "Copy", "Copiar"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val fullText = buildString {
                                            append(msg.text)
                                            if (msg.sources.isNotEmpty()) {
                                                append("\n\n—\n")
                                                msg.sources.forEach { src -> append("• ${src.label}\n") }
                                            }
                                        }.trimEnd()
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, fullText)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        }
                                    },
                                    modifier = Modifier.testTag("faqih_share_btn_${msg.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.Share,
                                        contentDescription = pickLang(settings.language, "مشاركة", "Partager", "Share", "Compartir"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteAiMessage(msg.id) },
                                    modifier = Modifier.testTag("faqih_del_btn_${msg.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = s.delete,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                if (!msg.providerUsed.isNullOrBlank()) {
                                    val providerBadge = if (settings.language == AppLanguage.AR) {
                                        pickLang(settings.language, "مصدر موثق", msg.providerUsed, msg.providerUsed, msg.providerUsed)
                                    } else msg.providerUsed
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    ) {
                                        Text(
                                            text = providerBadge,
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
                                    val localizedType = when (src.type.lowercase()) {
                                        "quran", "coran" -> pickLang(settings.language, "قرآن", "Coran", "Quran", "Corán")
                                        "hadith" -> pickLang(settings.language, "حديث", "Hadith", "Hadith", "Hadiz")
                                        "library", "book", "livre" -> pickLang(settings.language, "مكتبة", "Livre", "Book", "Libro")
                                        else -> if (settings.language == AppLanguage.AR) "مرجع" else src.type
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = formatLocalizedDigits("$localizedType: ${src.label}", settings.useArabicIndicNumerals),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                pickLang(
                                    settings.language,
                                    "جاري البحث في المصادر...",
                                    "Recherche des sources vérifiées...",
                                    "Searching verified sources...",
                                    "Buscando fuentes verificadas..."
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.stopAiGeneration() },
                                modifier = Modifier.testTag("ai_inline_stop_btn")
                            ) {
                                Text(
                                    pickLang(settings.language, "إيقاف", "Arrêter", "Stop", "Detener"),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                    is AiUiState.Streaming -> item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = formatLocalizedDigits(aiState.text, settings.useArabicIndicNumerals), style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = pickLang(settings.language, "يكتب الآن…", "Rédaction en cours…", "Streaming…", "Escribiendo…"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    TextButton(
                                        onClick = { viewModel.stopAiGeneration() },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("ai_streaming_stop_btn")
                                    ) {
                                        Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            pickLang(settings.language, "إيقاف", "Arrêter", "Stop", "Detener"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is AiUiState.Error -> item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.retryLastAi() },
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.testTag("ai_retry_btn"),
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(pickLang(settings.language, "إعادة المحاولة", "Réessayer", "Retry", "Reintentar"))
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAiSettings,
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(pickLang(settings.language, "الإعدادات", "Configurer", "Settings", "Ajustes"))
                                    }
                                }
                            }
                        }
                    }
                    AiUiState.Idle -> Unit
                }
            }
            if (showJumpToBottom) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 4.dp,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("ai_jump_bottom_btn")
                ) {
                    IconButton(
                        onClick = {
                            val total = filteredMessages.size + (if (aiState !is AiUiState.Idle) 1 else 0)
                            if (total > 0) {
                                coroutineScope.launch { listState.animateScrollToItem(total - 1) }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDownward,
                            contentDescription = pickLang(settings.language, "النزول إلى الأسفل", "Aller en bas", "Scroll to bottom", "Ir al final"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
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
                                        AppLanguage.ES -> "es-ES"
                                        AppLanguage.FR -> "fr-FR"
                                    },
                                    language = settings.language,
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
                        contentDescription = pickLang(settings.language, "إدخال صوتي", "Dictée vocale", "Voice input", "Entrada de voz"),
                        tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                    placeholder = { Text(s.assistantPlaceholder) },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val busyNow = aiState is AiUiState.Loading || aiState is AiUiState.Streaming
                            if (!busyNow && input.isNotBlank()) {
                                viewModel.askAi(input)
                                input = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.width(8.dp))
                val isBusy = aiState is AiUiState.Loading || aiState is AiUiState.Streaming
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isBusy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isBusy) {
                                viewModel.stopAiGeneration()
                            } else if (input.isNotBlank()) {
                                viewModel.askAi(input)
                                input = ""
                            }
                        },
                        modifier = Modifier.testTag(if (isBusy) "ai_stop_btn" else "ai_send_btn")
                    ) {
                        Icon(
                            imageVector = if (isBusy) Icons.Filled.Stop else Icons.AutoMirrored.Filled.Send,
                            contentDescription = if (isBusy) pickLang(settings.language, "إيقاف", "Arrêter", "Stop", "Detener") else s.send,
                            tint = if (isBusy) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }

    if (showVoiceDialog) {
        AlFaqihStudioDialog(
            viewModel = viewModel,
            settings = settings,
            speech = speech,
            availableVoices = availableVoices,
            selectedVoiceName = selectedVoiceName,
            speechRate = speechRate,
            onDismiss = { showVoiceDialog = false }
        )
    }
    }
}
