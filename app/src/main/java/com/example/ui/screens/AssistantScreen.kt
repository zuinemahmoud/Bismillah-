package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.AiUiState
import com.example.ui.RafiqViewModel

import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.OutlinedButton
import com.example.data.preferences.UserPreferencesRepository

@Composable
fun AssistantScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    messages: List<AiChatMessage>,
    aiState: AiUiState,
    onOpenAiSettings: () -> Unit = {},
) {
    val s = LocalStrings.current
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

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
        // Header + AI toggle
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.assistantTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(s.assistantSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Text(s.assistantDisclaimer, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeConn?.let {
                            "API active : ${it.name.ifBlank { it.modelId }} (${it.modelId})"
                        } ?: if (settings.primaryAiType == "firebase" && settings.primaryAiEnabled) {
                            "Mode : Firebase Gemini (ou ajoutez votre API)"
                        } else {
                            "Aucune API configurée"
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
                        Text("Configurer l'IA", maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Sources :", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FilterChip(
                        selected = settings.aiSourceQuran,
                        onClick = { viewModel.setAiSourceFilters(!settings.aiSourceQuran, settings.aiSourceHadith, settings.aiSourceLibrary) },
                        label = { Text("Coran") }
                    )
                    FilterChip(
                        selected = settings.aiSourceHadith,
                        onClick = { viewModel.setAiSourceFilters(settings.aiSourceQuran, !settings.aiSourceHadith, settings.aiSourceLibrary) },
                        label = { Text("Hadiths") }
                    )
                    FilterChip(
                        selected = settings.aiSourceLibrary,
                        onClick = { viewModel.setAiSourceFilters(settings.aiSourceQuran, settings.aiSourceHadith, !settings.aiSourceLibrary) },
                        label = { Text("Livres") }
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
                            text = "Suggestions documentaires",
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
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        if (!msg.isUser && !msg.providerUsed.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = "Fournisseur : ${msg.providerUsed}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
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
                            Text("Recherche des sources vérifiées...", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    is AiUiState.Streaming -> item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Text(
                                text = aiState.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    is AiUiState.Error -> item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    AiUiState.Idle -> Unit
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
}
