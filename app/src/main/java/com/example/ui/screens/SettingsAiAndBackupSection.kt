package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiProviderProfile
import com.example.ai.AiProviderType
import com.example.ai.DiscoveredModel
import com.example.data.backup.BackupManager
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.BackupSnapshotEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.ui.AiDiscoveryUiState
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatBytes
import java.text.DateFormat
import java.util.Date
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiwayaSettingsCard(
    viewModel: RafiqViewModel,
    settings: UserSettings,
) {
    val installed by viewModel.installedRiwayat.collectAsStateWithLifecycle()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Lecture coranique active (Riwāya)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Hafs et Warsh sont intégrés 100 % hors ligne (114 sourates / 6 236 versets chacun). Les lectures sont strictement séparées.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RiwayaCatalog.allRiwayat.forEach { info ->
                    val isInstalled = info.bundledAsset != null || installed.contains(info.id)
                    FilterChip(
                        selected = settings.activeRiwayaId == info.id,
                        onClick = { viewModel.setActiveRiwaya(info.id) },
                        label = { Text(info.nameFr.substringBefore(" '") + if (!isInstalled) " ↓" else "") },
                        modifier = Modifier.testTag("settings_riwaya_${info.id}")
                    )
                }
            }
            val current = RiwayaCatalog.byId(settings.activeRiwayaId)
            val isCurrentInstalled = current.bundledAsset != null || installed.contains(current.id)
            if (!isCurrentInstalled && current.downloadUrl != null) {
                OutlinedButton(
                    onClick = { viewModel.enqueueRiwayaDownload(current.id) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Télécharger ${current.nameFr}")
                }
            }
        }
    }
}

@Composable
fun DualAiSettingsSection(
    viewModel: RafiqViewModel,
    settings: UserSettings,
) {
    val connections = remember(settings) { UserPreferencesRepository.resolveAiConnections(settings) }
    val testResult by viewModel.aiTestResult.collectAsStateWithLifecycle()
    val discoveryState by viewModel.aiDiscoveryState.collectAsStateWithLifecycle()

    var editingConnection by remember { mutableStateOf<AiProviderProfile?>(null) }
    var isAddDialogOpen by remember { mutableStateOf(false) }
    var confirmDeleteConnection by remember { mutableStateOf<AiProviderProfile?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Security & Privacy Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Security, contentDescription = "Sécurité des clés API", tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Configuration universelle & chiffrée : connectez n'importe quelle API compatible (OpenAI, Ollama local, OpenRouter, LM Studio, vLLM ou serveur privé). Vos clés sont chiffrées via Android Keystore (AES-256/GCM), jamais journalisées et exclues des sauvegardes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (!settings.aiExternalConsentAccepted) {
                    OutlinedButton(
                        onClick = { viewModel.acceptAiExternalConsent() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("ai_accept_privacy_btn")
                    ) {
                        Text("Compris : les questions IA sont envoyées uniquement vers l'API que je configure")
                    }
                }
            }
        }

        // Main Header Card + "Ajouter une API" button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Connexions IA configurées (${connections.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Ajoutez une API : URL + clé + détection automatique des modèles.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = {
                        viewModel.resetDiscoveryState()
                        editingConnection = null
                        isAddDialogOpen = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_add_api_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ajouter une API")
                }

                if (connections.size >= 2) {
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Basculement automatique de secours", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Bascule vers la connexion de secours uniquement sur erreur temporaire (429, 5xx, réseau, délai).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.aiAutoFailover,
                            onCheckedChange = { viewModel.setAiAutoFailover(it) },
                            modifier = Modifier.testTag("ai_auto_failover_switch")
                        )
                    }
                }

                if (connections.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Aucune API externe enregistrée", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Appuyez sur « Ajouter une API » pour connecter votre serveur IA avec détection automatique des modèles.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    connections.forEachIndexed { index, conn ->
                        val isActive = settings.activeAiConnectionId == conn.slot ||
                            (settings.activeAiConnectionId.isBlank() && index == 0)
                        val isBackup = settings.backupAiConnectionId == conn.slot && !isActive
                        val maskedKey = remember(conn.slot, connections) {
                            viewModel.apiKeyStore.getMaskedPreview(conn.slot)
                        }
                        val keyUnreadable = remember(conn.slot, connections) {
                            viewModel.apiKeyStore.isKeyUnreadable(conn.slot)
                        }
                        val statusMsg = testResult?.takeIf { it.first == conn.slot }?.second

                        SavedAiConnectionCard(
                            connection = conn,
                            isActive = isActive,
                            isBackup = isBackup,
                            maskedKey = maskedKey,
                            keyUnreadable = keyUnreadable,
                            testStatus = statusMsg,
                            onSetActive = { viewModel.setActiveAiConnection(conn.slot) },
                            onSetBackup = {
                                if (isBackup) viewModel.setBackupAiConnection(null)
                                else viewModel.setBackupAiConnection(conn.slot)
                            },
                            onTest = { viewModel.testAiProvider(conn) },
                            onEdit = {
                                viewModel.resetDiscoveryState()
                                editingConnection = conn
                                isAddDialogOpen = true
                            },
                            onDelete = { confirmDeleteConnection = conn }
                        )
                    }
                }
            }
        }
    }

    if (isAddDialogOpen) {
        AddOrEditAiConnectionDialog(
            initial = editingConnection,
            existingMaskedKey = editingConnection?.let { viewModel.apiKeyStore.getMaskedPreview(it.slot) }.orEmpty(),
            isKeyUnreadable = editingConnection?.let { viewModel.apiKeyStore.isKeyUnreadable(it.slot) } == true,
            discoveryState = discoveryState,
            testStatus = editingConnection?.let { ed -> testResult?.takeIf { it.first == ed.slot }?.second }
                ?: testResult?.takeIf { it.first == "DRAFT_PROBE" }?.second,
            onDetectModels = { baseUrl, rawKey, pType ->
                viewModel.detectModelsForForm(baseUrl, rawKey, editingConnection?.slot, pType)
            },
            onTest = { draft, rawKey ->
                val probeSlot = editingConnection?.slot ?: "DRAFT_PROBE"
                viewModel.testAiProvider(draft.copy(slot = probeSlot), rawKeyOverride = rawKey)
            },
            onSave = { draft, rawKey, makeActive, makeBackup ->
                viewModel.saveAiConnection(
                    profile = draft,
                    rawApiKey = rawKey,
                    setAsActive = makeActive,
                    setAsBackup = makeBackup
                )
                isAddDialogOpen = false
                editingConnection = null
            },
            onDismiss = {
                isAddDialogOpen = false
                editingConnection = null
                viewModel.resetDiscoveryState()
            }
        )
    }

    confirmDeleteConnection?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteConnection = null },
            title = { Text("Supprimer cette connexion IA ?") },
            text = {
                Text(
                    "La connexion « ${target.name.ifBlank { target.modelId.ifBlank { target.baseUrl } }} » et sa clé API chiffrée seront définitivement supprimées de cet appareil."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAiConnection(target.slot)
                        confirmDeleteConnection = null
                    },
                    modifier = Modifier.testTag("ai_confirm_delete_btn")
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteConnection = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedAiConnectionCard(
    connection: AiProviderProfile,
    isActive: Boolean,
    isBackup: Boolean,
    maskedKey: String,
    keyUnreadable: Boolean,
    testStatus: String?,
    onSetActive: () -> Unit,
    onSetBackup: () -> Unit,
    onTest: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 1.2.dp else 0.6.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = connection.name.ifBlank { connection.modelId.ifBlank { "Connexion IA" } },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (connection.type == AiProviderType.FIREBASE_GEMINI) "Firebase AI Logic" else connection.baseUrl,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("ai_edit_${connection.slot}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Modifier la connexion", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("ai_delete_${connection.slot}")) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Supprimer la connexion",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isActive) ProvenancePill(text = "Principale active")
                if (isBackup) ProvenancePill(text = "Secours")
                if (connection.modelId.isNotBlank()) {
                    ProvenancePill(text = "Modèle : ${connection.modelId}")
                }
                if (maskedKey.isNotBlank()) {
                    ProvenancePill(text = "Clé : $maskedKey")
                } else if (keyUnreadable) {
                    ProvenancePill(text = "Clé illisible (ressaisir)")
                }
            }

            if (!testStatus.isNullOrBlank()) {
                Text(
                    text = testStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (testStatus.startsWith("✓")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!isActive) {
                    FilterChip(
                        selected = false,
                        onClick = onSetActive,
                        label = { Text("Activer") }
                    )
                    FilterChip(
                        selected = isBackup,
                        onClick = onSetBackup,
                        label = { Text(if (isBackup) "Secours ✓" else "Secours") }
                    )
                }
                OutlinedButton(
                    onClick = onTest,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tester")
                }
            }
        }
    }
}

@Composable
private fun AddOrEditAiConnectionDialog(
    initial: AiProviderProfile?,
    existingMaskedKey: String,
    isKeyUnreadable: Boolean,
    discoveryState: AiDiscoveryUiState,
    testStatus: String?,
    onDetectModels: (baseUrl: String, rawKey: String, type: AiProviderType) -> Unit,
    onTest: (draft: AiProviderProfile, rawKey: String) -> Unit,
    onSave: (draft: AiProviderProfile, rawKey: String?, makeActive: Boolean, makeBackup: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val connectionId = remember(initial) { initial?.slot ?: "conn_${UUID.randomUUID().toString().take(8)}" }
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var apiKey by remember(initial) { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var providerType by remember(initial) { mutableStateOf(initial?.type ?: AiProviderType.OPENAI_COMPATIBLE) }
    var baseUrl by remember(initial) { mutableStateOf(initial?.baseUrl.orEmpty()) }
    var modelId by remember(initial) { mutableStateOf(initial?.modelId.orEmpty()) }
    var manualModelMode by remember(initial) { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    var showAdvanced by remember { mutableStateOf(false) }
    var endpointPath by remember(initial) { mutableStateOf(initial?.endpointPath ?: "/chat/completions") }
    var timeoutText by remember(initial) { mutableStateOf((initial?.timeoutSeconds ?: 30).toString()) }
    var tempText by remember(initial) { mutableStateOf((initial?.temperature ?: 0.2f).toString()) }
    var maxTokensText by remember(initial) { mutableStateOf((initial?.maxTokens ?: 1024).toString()) }

    var setAsActive by remember(initial) { mutableStateOf(initial == null) }
    var setAsBackup by remember { mutableStateOf(false) }

    val discoveredModels: List<DiscoveredModel> = (discoveryState as? AiDiscoveryUiState.Done)?.result?.models.orEmpty()
    val discoveryResult = (discoveryState as? AiDiscoveryUiState.Done)?.result

    // Auto-select first returned model safely inside LaunchedEffect when models arrive
    LaunchedEffect(discoveredModels) {
        if (discoveredModels.isNotEmpty() && modelId.isBlank()) {
            modelId = discoveredModels.first().id
        }
    }

    fun buildDraft() = AiProviderProfile(
        slot = connectionId,
        enabled = true,
        type = providerType,
        name = name.trim().ifBlank { modelId.trim().ifBlank { if (providerType == AiProviderType.GEMINI_NATIVE) "Gemini API" else "API IA" } },
        baseUrl = baseUrl.trim().ifBlank {
            if (providerType == AiProviderType.GEMINI_NATIVE) com.example.ai.GeminiNativeClient.DEFAULT_GEMINI_BASE_URL else ""
        },
        endpointPath = endpointPath.trim().ifBlank { "/chat/completions" },
        modelId = modelId.trim(),
        timeoutSeconds = timeoutText.toIntOrNull()?.coerceIn(5, 120) ?: 30,
        temperature = tempText.toFloatOrNull()?.coerceIn(0f, 2f) ?: 0.2f,
        maxTokens = maxTokensText.toIntOrNull()?.coerceIn(64, 8192) ?: 1024,
    )

    val canSave = (baseUrl.isNotBlank() || providerType == AiProviderType.GEMINI_NATIVE) &&
        modelId.isNotBlank() &&
        (apiKey.isNotBlank() || existingMaskedKey.isNotBlank() || baseUrl.contains("localhost", true) || baseUrl.contains("127.0.0.1"))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(if (initial == null) "Ajouter une API IA" else "Modifier la connexion IA")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = providerType == AiProviderType.GEMINI_NATIVE,
                        onClick = {
                            providerType = AiProviderType.GEMINI_NATIVE
                            if (baseUrl.isBlank()) baseUrl = com.example.ai.GeminiNativeClient.DEFAULT_GEMINI_BASE_URL
                        },
                        label = { Text("Gemini API") },
                        modifier = Modifier.testTag("ai_type_gemini_native")
                    )
                    FilterChip(
                        selected = providerType == AiProviderType.OPENAI_COMPATIBLE,
                        onClick = { providerType = AiProviderType.OPENAI_COMPATIBLE },
                        label = { Text("OpenAI / Local") },
                        modifier = Modifier.testTag("ai_type_openai")
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de la connexion (facultatif)") },
                    placeholder = { Text("Ex : Gemini Principal, Gemini Secours...") },
                    modifier = Modifier.fillMaxWidth().testTag("ai_form_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = {
                        Text(
                            when {
                                existingMaskedKey.isNotBlank() -> "Clé API (actuelle : $existingMaskedKey)"
                                isKeyUnreadable -> "Clé Keystore invalide — saisissez à nouveau"
                                else -> "Clé API (chiffrée Keystore)"
                            }
                        )
                    },
                    isError = isKeyUnreadable && apiKey.isBlank(),
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showKey) "Masquer la clé" else "Afficher la clé"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("ai_form_key"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base URL / Endpoint") },
                    placeholder = { Text("https://api.example.com/v1") },
                    modifier = Modifier.fillMaxWidth().testTag("ai_form_base_url"),
                    singleLine = true
                )

                OutlinedButton(
                    onClick = {
                        manualModelMode = false
                        onDetectModels(baseUrl, apiKey, providerType)
                    },
                    enabled = baseUrl.isNotBlank() && discoveryState !is AiDiscoveryUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_detect_models_btn")
                ) {
                    if (discoveryState is AiDiscoveryUiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Détection des modèles en cours...")
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Détecter les modèles")
                    }
                }

                when (discoveryState) {
                    is AiDiscoveryUiState.Done -> {
                        Text(
                            text = discoveryState.result.note,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (discoveryState.result.discoverySupported) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondary
                        )
                    }
                    is AiDiscoveryUiState.Error -> {
                        Text(
                            text = discoveryState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    else -> Unit
                }

                // Model selector dropdown when models were actually discovered from server
                if (discoveredModels.isNotEmpty() && !manualModelMode) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = modelId,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Modèle détecté (${discoveredModels.size})") },
                            trailingIcon = {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choisir un modèle")
                            },
                            modifier = Modifier.fillMaxWidth().testTag("ai_model_dropdown_field"),
                            singleLine = true
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { dropdownExpanded = true }
                        )
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            discoveredModels.forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(m.id, fontWeight = FontWeight.SemiBold)
                                            if (m.ownedBy.isNotBlank()) {
                                                Text(m.ownedBy, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    },
                                    onClick = {
                                        modelId = m.id
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    TextButton(onClick = { manualModelMode = true }) {
                        Text("Saisir un identifiant de modèle manuellement")
                    }
                } else {
                    OutlinedTextField(
                        value = modelId,
                        onValueChange = { modelId = it },
                        label = { Text("Model ID (manuel)") },
                        placeholder = { Text("Identifiant exact renvoyé par votre serveur") },
                        modifier = Modifier.fillMaxWidth().testTag("ai_form_model_manual"),
                        singleLine = true
                    )
                    if (discoveryResult?.discoverySupported == true && manualModelMode) {
                        TextButton(onClick = { manualModelMode = false }) {
                            Text("Revenir à la liste détectée (${discoveredModels.size})")
                        }
                    }
                }

                // Active / Backup switches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Définir comme connexion principale", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = setAsActive, onCheckedChange = {
                        setAsActive = it
                        if (it) setAsBackup = false
                    })
                }
                if (!setAsActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Définir comme API de secours", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = setAsBackup, onCheckedChange = { setAsBackup = it })
                    }
                }

                // Collapsible advanced parameters
                TextButton(onClick = { showAdvanced = !showAdvanced }) {
                    Icon(if (showAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Options avancées (endpoint, timeout, tokens)")
                }
                AnimatedVisibility(visible = showAdvanced) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = endpointPath,
                            onValueChange = { endpointPath = it },
                            label = { Text("Chemin chat (ex : /chat/completions)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = timeoutText,
                                onValueChange = { timeoutText = it },
                                label = { Text("Timeout (s)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = tempText,
                                onValueChange = { tempText = it },
                                label = { Text("Temp.") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = maxTokensText,
                                onValueChange = { maxTokensText = it },
                                label = { Text("Max tok.") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { onTest(buildDraft(), apiKey) },
                    enabled = baseUrl.isNotBlank() && modelId.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_form_test_btn")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tester la connexion")
                }

                if (!testStatus.isNullOrBlank()) {
                    Text(
                        text = testStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (testStatus.startsWith("✓")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(buildDraft(), apiKey.takeIf { it.isNotBlank() }, setAsActive, setAsBackup) },
                enabled = canSave,
                modifier = Modifier.testTag("ai_form_save_btn")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun DualBackupSettingsSection(
    viewModel: RafiqViewModel,
) {
    val snapshots by viewModel.backupSnapshots.collectAsStateWithLifecycle()
    val pendingPreview by viewModel.pendingBackupPreview.collectAsStateWithLifecycle()
    val bySlot = remember(snapshots) { snapshots.associateBy { it.slot } }
    var includeMediaRefs by remember { mutableStateOf(true) }
    var pendingExportSlot by remember { mutableStateOf(BackupManager.SLOT_PRIMARY) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportBackupToUri(pendingExportSlot, uri, includeMediaRefs)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.inspectBackupUri(uri)
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    "Deux sauvegardes indépendantes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "Sauvegarde principale et sauvegarde de secours sont isolées (avec contrôle d'intégrité SHA-256). Les clés API ne sont jamais exportées.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Inclure références médias", style = MaterialTheme.typography.bodySmall)
                Switch(checked = includeMediaRefs, onCheckedChange = { includeMediaRefs = it })
            }

            BackupSlotBlock(
                label = "Sauvegarde Principale",
                snapshot = bySlot[BackupManager.SLOT_PRIMARY],
                onSaveInternal = { viewModel.createInternalBackup(BackupManager.SLOT_PRIMARY, includeMediaRefs) },
                onRestoreInternal = { viewModel.inspectInternalBackup(BackupManager.SLOT_PRIMARY) },
                onExportSaf = {
                    pendingExportSlot = BackupManager.SLOT_PRIMARY
                    exportLauncher.launch("rafiq_backup_principale.json")
                }
            )
            HorizontalDivider()
            BackupSlotBlock(
                label = "Sauvegarde Secondaire / Secours",
                snapshot = bySlot[BackupManager.SLOT_SECONDARY],
                onSaveInternal = { viewModel.createInternalBackup(BackupManager.SLOT_SECONDARY, includeMediaRefs) },
                onRestoreInternal = { viewModel.inspectInternalBackup(BackupManager.SLOT_SECONDARY) },
                onExportSaf = {
                    pendingExportSlot = BackupManager.SLOT_SECONDARY
                    exportLauncher.launch("rafiq_backup_secours.json")
                }
            )

            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.fillMaxWidth().testTag("backup_import_saf_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Importer un fichier de sauvegarde (vérif. SHA-256)")
            }
        }
    }

    pendingPreview?.let { preview ->
        val dateText = remember(preview.createdAt) {
            if (preview.createdAt > 0L) {
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(preview.createdAt))
            } else "Date inconnue"
        }
        AlertDialog(
            onDismissRequest = { viewModel.dismissBackupPreview() },
            title = { Text("Confirmer la restauration ?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${preview.sourceLabel} · $dateText", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("Contenu vérifié : ${preview.summary}", style = MaterialTheme.typography.bodySmall)
                    Text("SHA-256 : ${preview.sha256.take(24)}…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        "Les signets, notes, collections, historiques, Khatma et préférences (hors clés API) seront remplacés par cette sauvegarde.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmPendingBackupRestore() },
                    modifier = Modifier.testTag("backup_confirm_restore_btn")
                ) {
                    Text("Restaurer")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissBackupPreview() }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun BackupSlotBlock(
    label: String,
    snapshot: BackupSnapshotEntity?,
    onSaveInternal: () -> Unit,
    onRestoreInternal: () -> Unit,
    onExportSaf: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            ProvenancePill(text = snapshot?.status ?: "Aucune")
        }
        if (snapshot != null) {
            val formattedDate = remember(snapshot.createdAt) {
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(snapshot.createdAt))
            }
            Text(
                "$formattedDate · ${formatBytes(snapshot.sizeBytes)} · ${snapshot.itemSummary}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (snapshot.sha256.isNotBlank()) {
                Text(
                    "SHA-256 : ${snapshot.sha256.take(20)}…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            if (!snapshot.errorMessage.isNullOrBlank()) {
                Text(
                    snapshot.errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onSaveInternal, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                Text("Sauver", maxLines = 1)
            }
            OutlinedButton(
                onClick = onRestoreInternal,
                enabled = snapshot != null && snapshot.status == "OK",
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Restaurer", maxLines = 1)
            }
            OutlinedButton(onClick = onExportSaf, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                Text("Exporter", maxLines = 1)
            }
        }
    }
}
