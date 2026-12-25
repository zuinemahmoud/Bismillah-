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
import com.example.i18n.AppLanguage
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import com.example.ui.AiDiscoveryUiState
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits
import java.text.DateFormat
import java.util.Date
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiwayaSettingsCard(
    viewModel: RafiqViewModel,
    settings: UserSettings,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val installed by viewModel.installedRiwayat.collectAsStateWithLifecycle()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                pickLang(
                    lang,
                    "الرواية القرآنية النشطة",
                    "Lecture coranique active (Riwāya)",
                    "Active Quran Reading (Riwaya)",
                    "Lectura coránica activa (Riwaya)"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                formatLocalizedDigits(
                    pickLang(
                        lang,
                        "روايتا حفص وورش مدمجتان بالكامل دون إنترنت (114 سورة / 6236 آية لكل منهما)، وتُحفظ كل رواية بشكل مستقل تمامًا.",
                        "Hafs et Warsh sont intégrés 100 % hors ligne (114 sourates / 6 236 versets chacun). Les lectures sont strictement séparées.",
                        "Hafs and Warsh are bundled 100% offline (114 surahs / 6,236 verses each). Riwayat stay strictly separated.",
                        "Hafs y Warsh están integradas 100 % sin conexión (114 suras / 6236 aleyas cada una) y permanecen estrictamente separadas."
                    ),
                    arabicDigits
                ),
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
                        label = { Text(info.name(lang) + if (!isInstalled) " ↓" else "") },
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
                    Text(
                        pickLang(
                            lang,
                            "تحميل ${current.nameAr}",
                            "Télécharger ${current.nameFr}",
                            "Download ${current.nameFr}",
                            "Descargar ${current.nameFr}"
                        )
                    )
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
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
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
                    Icon(
                        Icons.Filled.Security,
                        contentDescription = pickLang(lang, "أمان مفاتيح الاتصال", "Sécurité des clés API", "API Key Security", "Seguridad de claves API"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        pickLang(
                            lang,
                            "إعداد شامل ومشفّر: اربط أي مزوّد ذكاء اصطناعي متوافق أو خادم محلي أو خاص. تُشفّر مفاتيحك عبر مخزن مفاتيح النظام، ولا تُسجَّل في السجلات، وتُستثنى من النسخ الاحتياطي.",
                            "Configuration universelle & chiffrée : connectez n'importe quelle API compatible (OpenAI, Ollama local, OpenRouter, LM Studio, vLLM ou serveur privé). Vos clés sont chiffrées via Android Keystore (AES-256/GCM), jamais journalisées et exclues des sauvegardes.",
                            "Universal encrypted setup: connect any compatible API (Gemini, OpenAI, local Ollama, OpenRouter, LM Studio, vLLM, or private server). Keys are encrypted with Android Keystore (AES-256/GCM), never logged, and excluded from backups.",
                            "Configuración universal y cifrada: conecta cualquier API compatible (Gemini, OpenAI, Ollama local, OpenRouter o servidor privado). Tus claves se cifran con Android Keystore (AES-256/GCM) y se excluyen de las copias."
                        ),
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
                        Text(
                            pickLang(
                                lang,
                                "مفهوم: تُرسل الأسئلة فقط إلى المزوّد الذي أضبطه بنفسي",
                                "Compris : les questions IA sont envoyées uniquement vers l'API que je configure",
                                "Understood: AI questions are sent only to the provider I configure",
                                "Entendido: las preguntas se envían solo al proveedor que configure"
                            )
                        )
                    }
                }
            }
        }

        // Main Header Card + Add API button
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
                            formatLocalizedDigits(
                                pickLang(
                                    lang,
                                    "اتصالات الذكاء الاصطناعي المهيّأة (${connections.size})",
                                    "Connexions IA configurées (${connections.size})",
                                    "Configured AI Connections (${connections.size})",
                                    "Conexiones IA configuradas (${connections.size})"
                                ),
                                arabicDigits
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            pickLang(
                                lang,
                                "أضف مزوّدًا: الرابط + المفتاح + اكتشاف النماذج المتاحة تلقائيًا.",
                                "Ajoutez une API : URL + clé + détection automatique des modèles.",
                                "Add an API: endpoint URL + key + automatic model detection.",
                                "Añade una API: URL + clave + detección automática de modelos."
                            ),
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
                    Text(pickLang(lang, "إضافة اتصال ذكاء اصطناعي", "Ajouter une API", "Add AI Provider", "Añadir proveedor IA"))
                }

                if (connections.size >= 2) {
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                pickLang(
                                    lang,
                                    "التبديل التلقائي للاتصال الاحتياطي",
                                    "Basculement automatique de secours",
                                    "Automatic Fallback Switch",
                                    "Cambio automático de respaldo"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                formatLocalizedDigits(
                                    pickLang(
                                        lang,
                                        "ينتقل تلقائيًا إلى الاتصال الاحتياطي عند تعذّر الاتصال أو الضغط المؤقت (429 أو أعطال الخادم).",
                                        "Bascule vers la connexion de secours uniquement sur erreur temporaire (429, 5xx, réseau, délai).",
                                        "Automatically switches to backup on temporary errors (429, 5xx, network, timeout).",
                                        "Cambia al respaldo solo ante errores temporales (429, 5xx, red, tiempo de espera)."
                                    ),
                                    arabicDigits
                                ),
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
                            Text(
                                pickLang(
                                    lang,
                                    "لا يوجد اتصال خارجي مسجّل",
                                    "Aucune API externe enregistrée",
                                    "No external AI provider saved",
                                    "No hay ningún proveedor externo guardado"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                pickLang(
                                    lang,
                                    "اضغط «إضافة اتصال ذكاء اصطناعي» لربط خادمك مع اكتشاف النماذج تلقائيًا.",
                                    "Appuyez sur « Ajouter une API » pour connecter votre serveur IA avec détection automatique des modèles.",
                                    "Tap \"Add AI Provider\" to connect your server with automatic model detection.",
                                    "Toca «Añadir proveedor IA» para conectar tu servidor con detección automática de modelos."
                                ),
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
                            lang = lang,
                            arabicDigits = arabicDigits,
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
            lang = lang,
            arabicDigits = arabicDigits,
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
            title = {
                Text(
                    pickLang(
                        lang,
                        "حذف اتصال الذكاء الاصطناعي؟",
                        "Supprimer cette connexion IA ?",
                        "Delete this AI connection?",
                        "¿Eliminar esta conexión de IA?"
                    )
                )
            },
            text = {
                val targetName = target.name.ifBlank { target.modelId.ifBlank { target.baseUrl } }
                Text(
                    pickLang(
                        lang,
                        "سيتم حذف الاتصال «$targetName» ومفتاحه المشفّر نهائيًا من هذا الجهاز.",
                        "La connexion « $targetName » et sa clé API chiffrée seront définitivement supprimées de cet appareil.",
                        "The connection \"$targetName\" and its encrypted API key will be permanently removed from this device.",
                        "La conexión «$targetName» y su clave cifrada se eliminarán permanentemente de este dispositivo."
                    )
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
                    Text(pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteConnection = null }) {
                    Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedAiConnectionCard(
    lang: AppLanguage,
    arabicDigits: Boolean,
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
                    val displayName = if (lang == AppLanguage.AR) {
                        when {
                            connection.name.contains("Primary", ignoreCase = true) || connection.name.contains("Principal", ignoreCase = true) -> "الاتصال الرئيسي"
                            connection.name.contains("Fallback", ignoreCase = true) || connection.name.contains("Secours", ignoreCase = true) -> "الاتصال الاحتياطي"
                            connection.name.isNotBlank() -> connection.name
                            else -> "اتصال ذكاء اصطناعي"
                        }
                    } else {
                        connection.name.ifBlank { connection.modelId.ifBlank { pickLang(lang, "اتصال ذكاء اصطناعي", "Connexion IA", "AI Connection", "Conexión IA") } }
                    }
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (lang == AppLanguage.AR) {
                            if (connection.type == AiProviderType.FIREBASE_GEMINI) "خدمة الذكاء السحابية المدمجة"
                            else "خادم ذكاء اصطناعي مهيّأ محليًا"
                        } else {
                            if (connection.type == AiProviderType.FIREBASE_GEMINI) "Firebase AI Logic" else connection.baseUrl
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("ai_edit_${connection.slot}")) {
                        Icon(Icons.Filled.Edit, contentDescription = pickLang(lang, "تعديل الاتصال", "Modifier la connexion", "Edit connection", "Editar conexión"), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("ai_delete_${connection.slot}")) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = pickLang(lang, "حذف الاتصال", "Supprimer la connexion", "Delete connection", "Eliminar conexión"),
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
                if (isActive) ProvenancePill(text = pickLang(lang, "الاتصال الرئيسي النشط", "Principale active", "Active Primary", "Principal activa"))
                if (isBackup) ProvenancePill(text = pickLang(lang, "احتياطي", "Secours", "Fallback", "Respaldo"))
                if (connection.modelId.isNotBlank() && lang != AppLanguage.AR) {
                    ProvenancePill(text = pickLang(lang, "النموذج: ${connection.modelId}", "Modèle : ${connection.modelId}", "Model: ${connection.modelId}", "Modelo: ${connection.modelId}"))
                } else if (connection.modelId.isNotBlank()) {
                    ProvenancePill(text = "نموذج مهيّأ")
                }
                if (maskedKey.isNotBlank()) {
                    val maskedLabel = if (lang == AppLanguage.AR) "مفتاح محفوظ" else pickLang(lang, "", "Clé : $maskedKey", "Key: $maskedKey", "Clave: $maskedKey")
                    ProvenancePill(text = maskedLabel)
                } else if (keyUnreadable) {
                    ProvenancePill(text = pickLang(lang, "المفتاح يحتاج إعادة إدخال", "Clé illisible (ressaisir)", "Key unreadable (re-enter)", "Clave ilegible (reingresar)"))
                }
            }

            if (!testStatus.isNullOrBlank()) {
                Text(
                    text = formatLocalizedDigits(testStatus, arabicDigits),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (testStatus.startsWith("✓")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!isActive) {
                    FilterChip(
                        selected = false,
                        onClick = onSetActive,
                        label = { Text(pickLang(lang, "تفعيل كرئيسي", "Activer", "Set Active", "Activar")) }
                    )
                    FilterChip(
                        selected = isBackup,
                        onClick = onSetBackup,
                        label = {
                            Text(
                                if (isBackup) pickLang(lang, "احتياطي ✓", "Secours ✓", "Fallback ✓", "Respaldo ✓")
                                else pickLang(lang, "احتياطي", "Secours", "Fallback", "Respaldo")
                            )
                        }
                    )
                }
                OutlinedButton(
                    onClick = onTest,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(pickLang(lang, "اختبار", "Tester", "Test", "Probar"))
                }
            }
        }
    }
}

@Composable
private fun AddOrEditAiConnectionDialog(
    lang: AppLanguage,
    arabicDigits: Boolean,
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

    LaunchedEffect(discoveredModels) {
        if (discoveredModels.isNotEmpty() && modelId.isBlank()) {
            modelId = discoveredModels.first().id
        }
    }

    fun buildDraft() = AiProviderProfile(
        slot = connectionId,
        enabled = true,
        type = providerType,
        name = name.trim().ifBlank {
            modelId.trim().ifBlank {
                if (providerType == AiProviderType.GEMINI_NATIVE) {
                    pickLang(lang, "مزوّد جيميناي", "Gemini API", "Gemini API", "Gemini API")
                } else {
                    pickLang(lang, "اتصال ذكاء اصطناعي", "API IA", "AI API", "API IA")
                }
            }
        },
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
                Text(
                    if (initial == null) pickLang(lang, "إضافة مزوّد ذكاء اصطناعي", "Ajouter une API IA", "Add AI Connection", "Añadir conexión IA")
                    else pickLang(lang, "تعديل الاتصال", "Modifier la connexion IA", "Edit AI Connection", "Editar conexión IA")
                )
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
                        label = { Text(pickLang(lang, "واجهة جيميناي المباشرة", "Gemini API", "Gemini API", "Gemini API")) },
                        modifier = Modifier.testTag("ai_type_gemini_native")
                    )
                    FilterChip(
                        selected = providerType == AiProviderType.OPENAI_COMPATIBLE,
                        onClick = { providerType = AiProviderType.OPENAI_COMPATIBLE },
                        label = { Text(pickLang(lang, "متوافق / خادم محلي", "OpenAI / Local", "OpenAI / Local", "OpenAI / Local")) },
                        modifier = Modifier.testTag("ai_type_openai")
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(pickLang(lang, "اسم الاتصال (اختياري)", "Nom de la connexion (facultatif)", "Connection name (optional)", "Nombre de conexión (opcional)")) },
                    placeholder = { Text(pickLang(lang, "مثال: الاتصال الرئيسي، الاتصال الاحتياطي...", "Ex : Gemini Principal, Gemini Secours...", "Ex: Primary, Fallback...", "Ej: Principal, Respaldo...")) },
                    modifier = Modifier.fillMaxWidth().testTag("ai_form_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = {
                        Text(
                            when {
                                existingMaskedKey.isNotBlank() -> pickLang(lang, "مفتاح الاتصال (محفوظ)", "Clé API (actuelle : $existingMaskedKey)", "API Key (current: $existingMaskedKey)", "Clave API (actual: $existingMaskedKey)")
                                isKeyUnreadable -> pickLang(lang, "المفتاح غير صالح — أعد الإدخال", "Clé Keystore invalide — saisissez à nouveau", "Key unreadable — re-enter", "Clave inválida — reingresar")
                                else -> pickLang(lang, "مفتاح الاتصال (مشفّر)", "Clé API (chiffrée Keystore)", "API Key (encrypted)", "Clave API (cifrada)")
                            }
                        )
                    },
                    isError = isKeyUnreadable && apiKey.isBlank(),
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showKey) pickLang(lang, "إخفاء المفتاح", "Masquer la clé", "Hide key", "Ocultar clave")
                                else pickLang(lang, "إظهار المفتاح", "Afficher la clé", "Show key", "Mostrar clave")
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("ai_form_key"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text(pickLang(lang, "رابط الخادم الأساسي", "Base URL / Endpoint", "Base URL / Endpoint", "URL base / Endpoint")) },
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
                        Text(pickLang(lang, "جارٍ اكتشاف النماذج...", "Détection des modèles en cours...", "Detecting models...", "Detectando modelos..."))
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "اكتشاف النماذج المتاحة", "Détecter les modèles", "Detect Models", "Detectar modelos"))
                    }
                }

                when (discoveryState) {
                    is AiDiscoveryUiState.Done -> {
                        Text(
                            text = formatLocalizedDigits(discoveryState.result.note, arabicDigits),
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

                if (discoveredModels.isNotEmpty() && !manualModelMode) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = modelId,
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text(
                                    formatLocalizedDigits(
                                        pickLang(lang, "النموذج المكتشف (${discoveredModels.size})", "Modèle détecté (${discoveredModels.size})", "Detected model (${discoveredModels.size})", "Modelo detectado (${discoveredModels.size})"),
                                        arabicDigits
                                    )
                                )
                            },
                            trailingIcon = {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = pickLang(lang, "اختيار نموذج", "Choisir un modèle", "Select model", "Elegir modelo"))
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
                        Text(pickLang(lang, "إدخال معرف النموذج يدويًا", "Saisir un identifiant de modèle manuellement", "Enter model ID manually", "Introducir ID del modelo manualmente"))
                    }
                } else {
                    OutlinedTextField(
                        value = modelId,
                        onValueChange = { modelId = it },
                        label = { Text(pickLang(lang, "معرف النموذج (يدوي)", "Model ID (manuel)", "Model ID (manual)", "ID del modelo (manual)")) },
                        placeholder = { Text(pickLang(lang, "المعرف الدقيق للنموذج لدى الخادم", "Identifiant exact renvoyé par votre serveur", "Exact model identifier from server", "Identificador exacto del modelo")) },
                        modifier = Modifier.fillMaxWidth().testTag("ai_form_model_manual"),
                        singleLine = true
                    )
                    if (discoveryResult?.discoverySupported == true && manualModelMode) {
                        TextButton(onClick = { manualModelMode = false }) {
                            Text(
                                formatLocalizedDigits(
                                    pickLang(lang, "العودة للقائمة المكتشفة (${discoveredModels.size})", "Revenir à la liste détectée (${discoveredModels.size})", "Back to detected list (${discoveredModels.size})", "Volver a la lista (${discoveredModels.size})"),
                                    arabicDigits
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pickLang(lang, "تعيين كاتصال رئيسي", "Définir comme connexion principale", "Set as primary connection", "Definir como conexión principal"), style = MaterialTheme.typography.bodySmall)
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
                        Text(pickLang(lang, "تعيين كاتصال احتياطي", "Définir comme API de secours", "Set as fallback connection", "Definir como respaldo"), style = MaterialTheme.typography.bodySmall)
                        Switch(checked = setAsBackup, onCheckedChange = { setAsBackup = it })
                    }
                }

                TextButton(onClick = { showAdvanced = !showAdvanced }) {
                    Icon(if (showAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(pickLang(lang, "خيارات متقدمة (المسار، المهلة، الرموز)", "Options avancées (endpoint, timeout, tokens)", "Advanced options (endpoint, timeout, tokens)", "Opciones avanzadas (ruta, espera, tokens)"))
                }
                AnimatedVisibility(visible = showAdvanced) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = endpointPath,
                            onValueChange = { endpointPath = it },
                            label = { Text(pickLang(lang, "مسار المحادثة", "Chemin chat (ex : /chat/completions)", "Chat path (e.g. /chat/completions)", "Ruta de chat")) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = timeoutText,
                                onValueChange = { timeoutText = it },
                                label = { Text(pickLang(lang, "المهلة (ث)", "Timeout (s)", "Timeout (s)", "Espera (s)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = tempText,
                                onValueChange = { tempText = it },
                                label = { Text(pickLang(lang, "التنوع", "Temp.", "Temp.", "Temp.")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = maxTokensText,
                                onValueChange = { maxTokensText = it },
                                label = { Text(pickLang(lang, "أقصى طول", "Max tok.", "Max tok.", "Máx. tok.")) },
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
                    Text(pickLang(lang, "اختبار الاتصال", "Tester la connexion", "Test Connection", "Probar conexión"))
                }

                if (!testStatus.isNullOrBlank()) {
                    Text(
                        text = formatLocalizedDigits(testStatus, arabicDigits),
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
                Text(pickLang(lang, "حفظ", "Enregistrer", "Save", "Guardar"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
            }
        }
    )
}

@Composable
fun DualBackupSettingsSection(
    viewModel: RafiqViewModel,
    settings: UserSettings = UserSettings(),
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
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
                    pickLang(
                        lang,
                        "نسختان احتياطيتان مستقلتان",
                        "Deux sauvegardes indépendantes",
                        "Two Independent Backups",
                        "Dos copias de seguridad independientes"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                pickLang(
                    lang,
                    "النسخة الرئيسية والنسخة الاحتياطية معزولتان مع تحقق رقمي من السلامة، ولا يتم تصدير مفاتيح الذكاء الاصطناعي مطلقًا.",
                    "Sauvegarde principale et sauvegarde de secours sont isolées (avec contrôle d'intégrité SHA-256). Les clés API ne sont jamais exportées.",
                    "Primary and secondary backups are isolated with SHA-256 integrity checks. API keys are never exported.",
                    "La copia principal y secundaria están aisladas con control de integridad SHA-256. Las claves API nunca se exportan."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    pickLang(lang, "تضمين مراجع الوسائط", "Inclure références médias", "Include media references", "Incluir referencias multimedia"),
                    style = MaterialTheme.typography.bodySmall
                )
                Switch(checked = includeMediaRefs, onCheckedChange = { includeMediaRefs = it })
            }

            BackupSlotBlock(
                lang = lang,
                arabicDigits = arabicDigits,
                label = pickLang(lang, "النسخة الاحتياطية الرئيسية", "Sauvegarde Principale", "Primary Backup", "Copia principal"),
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
                lang = lang,
                arabicDigits = arabicDigits,
                label = pickLang(lang, "النسخة الاحتياطية الثانوية", "Sauvegarde Secondaire / Secours", "Secondary / Fallback Backup", "Copia secundaria"),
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
                Text(
                    pickLang(
                        lang,
                        "استيراد ملف نسخة احتياطية مع فحص السلامة",
                        "Importer un fichier de sauvegarde (vérif. SHA-256)",
                        "Import Backup File (SHA-256 check)",
                        "Importar archivo de copia (verif. SHA-256)"
                    )
                )
            }
        }
    }

    pendingPreview?.let { preview ->
        val dateText = remember(preview.createdAt, arabicDigits) {
            if (preview.createdAt > 0L) {
                formatLocalizedDigits(
                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(preview.createdAt)),
                    arabicDigits
                )
            } else {
                pickLang(lang, "تاريخ غير معروف", "Date inconnue", "Unknown date", "Fecha desconocida")
            }
        }
        AlertDialog(
            onDismissRequest = { viewModel.dismissBackupPreview() },
            title = { Text(pickLang(lang, "تأكيد الاستعادة؟", "Confirmer la restauration ?", "Confirm restore?", "¿Confirmar restauración?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${preview.sourceLabel} · $dateText", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        formatLocalizedDigits(
                            pickLang(
                                lang,
                                "المحتوى المفحوص: ${preview.summary}",
                                "Contenu vérifié : ${preview.summary}",
                                "Verified content: ${preview.summary}",
                                "Contenido verificado: ${preview.summary}"
                            ),
                            arabicDigits
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (lang != AppLanguage.AR) {
                        Text("SHA-256 : ${preview.sha256.take(24)}…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    } else {
                        Text("تم التحقق من السلامة الرقمية للملف ✓", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text(
                        pickLang(
                            lang,
                            "سيتم استبدال الإشارات المرجعية والملاحظات والمجموعات والسجلات والختمة والتفضيلات (دون المساس بمفاتيح الذكاء الاصطناعي).",
                            "Les signets, notes, collections, historiques, Khatma et préférences (hors clés API) seront remplacés par cette sauvegarde.",
                            "Bookmarks, notes, collections, history, Khatma, and preferences (excluding API keys) will be replaced by this backup.",
                            "Los marcadores, notas, colecciones, historial, Jatmah y preferencias (sin claves API) se reemplazarán por esta copia."
                        ),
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
                    Text(pickLang(lang, "استعادة", "Restaurer", "Restore", "Restaurar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissBackupPreview() }) {
                    Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
                }
            }
        )
    }
}

@Composable
private fun BackupSlotBlock(
    lang: AppLanguage,
    arabicDigits: Boolean,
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
            val statusText = when (snapshot?.status) {
                "OK" -> pickLang(lang, "جاهزة", "OK", "OK", "Correcta")
                null -> pickLang(lang, "غير متوفرة", "Aucune", "None", "Ninguna")
                else -> pickLang(lang, "تنبيه", snapshot.status, snapshot.status, snapshot.status)
            }
            ProvenancePill(text = statusText)
        }
        if (snapshot != null) {
            val formattedDate = remember(snapshot.createdAt, arabicDigits) {
                formatLocalizedDigits(
                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(snapshot.createdAt)),
                    arabicDigits
                )
            }
            Text(
                formatLocalizedDigits(
                    "$formattedDate · ${formatLocalizedSize(snapshot.sizeBytes, lang, arabicDigits)} · ${snapshot.itemSummary}",
                    arabicDigits
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (snapshot.sha256.isNotBlank() && lang != AppLanguage.AR) {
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
                Text(pickLang(lang, "حفظ", "Sauver", "Save", "Guardar"), maxLines = 1)
            }
            OutlinedButton(
                onClick = onRestoreInternal,
                enabled = snapshot != null && snapshot.status == "OK",
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(pickLang(lang, "استعادة", "Restaurer", "Restore", "Restaurar"), maxLines = 1)
            }
            OutlinedButton(onClick = onExportSaf, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                Text(pickLang(lang, "تصدير", "Exporter", "Export", "Exportar"), maxLines = 1)
            }
        }
    }
}
