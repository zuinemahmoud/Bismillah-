package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiProviderProfile
import com.example.ai.AiProviderType
import com.example.ai.ApiKeyStore
import com.example.data.backup.BackupManager
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.BackupSnapshotEntity
import com.example.data.preferences.UserSettings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatBytes
import java.text.DateFormat
import java.util.Date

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
    val testResult by viewModel.aiTestResult.collectAsStateWithLifecycle()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    "Vos clés API sont chiffrées localement via Android Keystore (AES-256/GCM), jamais journalisées et exclues des sauvegardes. Le basculement vers l'API de secours se déclenche uniquement sur erreur temporaire (429, 5xx, réseau, délai).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        AiProviderEditorCard(
            title = "API IA Principale",
            profile = viewModel.buildAiProfile(ApiKeyStore.SLOT_PRIMARY, settings),
            viewModel = viewModel,
            testStatus = testResult?.takeIf { it.first == ApiKeyStore.SLOT_PRIMARY }?.second
        )

        AiProviderEditorCard(
            title = "API IA de Secours (indépendante)",
            profile = viewModel.buildAiProfile(ApiKeyStore.SLOT_FALLBACK, settings),
            viewModel = viewModel,
            testStatus = testResult?.takeIf { it.first == ApiKeyStore.SLOT_FALLBACK }?.second
        )
    }
}

@Composable
private fun AiProviderEditorCard(
    title: String,
    profile: AiProviderProfile,
    viewModel: RafiqViewModel,
    testStatus: String?,
) {
    var enabled by remember(profile.slot, profile.enabled) { mutableStateOf(profile.enabled) }
    var type by remember(profile.slot, profile.type) { mutableStateOf(profile.type) }
    var name by remember(profile.slot, profile.name) { mutableStateOf(profile.name) }
    var baseUrl by remember(profile.slot, profile.baseUrl) { mutableStateOf(profile.baseUrl) }
    var endpointPath by remember(profile.slot, profile.endpointPath) { mutableStateOf(profile.endpointPath) }
    var modelId by remember(profile.slot, profile.modelId) { mutableStateOf(profile.modelId) }
    var timeoutText by remember(profile.slot, profile.timeoutSeconds) { mutableStateOf(profile.timeoutSeconds.toString()) }
    var tempText by remember(profile.slot, profile.temperature) { mutableStateOf(profile.temperature.toString()) }
    var maxTokensText by remember(profile.slot, profile.maxTokens) { mutableStateOf(profile.maxTokens.toString()) }

    var newApiKey by remember(profile.slot) { mutableStateOf("") }
    var maskedKey by remember(profile.slot) { mutableStateOf(viewModel.apiKeyStore.getMaskedPreview(profile.slot)) }

    fun currentDraft() = AiProviderProfile(
        slot = profile.slot,
        enabled = enabled,
        type = type,
        name = name.trim(),
        baseUrl = baseUrl.trim(),
        endpointPath = endpointPath.trim().ifBlank { "/chat/completions" },
        modelId = modelId.trim(),
        timeoutSeconds = timeoutText.toIntOrNull()?.coerceIn(5, 120) ?: 30,
        temperature = tempText.toFloatOrNull()?.coerceIn(0f, 1.5f) ?: 0.2f,
        maxTokens = maxTokensText.toIntOrNull()?.coerceIn(64, 4096) ?: 1024,
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    modifier = Modifier.testTag("ai_switch_${profile.slot.lowercase()}")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = type == AiProviderType.OPENAI_COMPATIBLE,
                    onClick = { type = AiProviderType.OPENAI_COMPATIBLE },
                    label = { Text("OpenAI-compatible") }
                )
                FilterChip(
                    selected = type == AiProviderType.FIREBASE_GEMINI,
                    onClick = { type = AiProviderType.FIREBASE_GEMINI },
                    label = { Text("Firebase Gemini") }
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom du fournisseur (libre)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (type == AiProviderType.OPENAI_COMPATIBLE) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base URL (https://...)") },
                    placeholder = { Text("https://api.example.com/v1") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = endpointPath,
                        onValueChange = { endpointPath = it },
                        label = { Text("Endpoint") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = modelId,
                        onValueChange = { modelId = it },
                        label = { Text("Model ID") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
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

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        if (maskedKey.isNotBlank()) "Clé enregistrée : $maskedKey" else "Aucune clé API enregistrée",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (maskedKey.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = newApiKey,
                    onValueChange = { newApiKey = it },
                    label = { Text("Nouvelle clé API (chiffrée Keystore)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (newApiKey.isNotBlank()) {
                                viewModel.saveAiApiKey(profile.slot, newApiKey)
                                maskedKey = viewModel.apiKeyStore.getMaskedPreview(profile.slot)
                                newApiKey = ""
                            }
                        },
                        enabled = newApiKey.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Stocker la clé") }
                    if (maskedKey.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                viewModel.deleteAiApiKey(profile.slot)
                                maskedKey = ""
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Effacer")
                        }
                    }
                }
            } else {
                Text(
                    "Utilise Firebase AI Logic déjà intégré à l'application (optionnel — aucune clé requise).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.saveAiProviderProfile(currentDraft()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("ai_save_${profile.slot.lowercase()}")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enregistrer")
                }
                OutlinedButton(
                    onClick = { viewModel.testAiProvider(currentDraft()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("ai_test_${profile.slot.lowercase()}")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tester")
                }
            }
            if (!testStatus.isNullOrBlank()) {
                Text(
                    text = testStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (testStatus.startsWith("✓")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun DualBackupSettingsSection(
    viewModel: RafiqViewModel,
) {
    val snapshots by viewModel.backupSnapshots.collectAsStateWithLifecycle()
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
            viewModel.restoreBackupFromUri(uri)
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
                onRestoreInternal = { viewModel.restoreInternalBackup(BackupManager.SLOT_PRIMARY) },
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
                onRestoreInternal = { viewModel.restoreInternalBackup(BackupManager.SLOT_SECONDARY) },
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
