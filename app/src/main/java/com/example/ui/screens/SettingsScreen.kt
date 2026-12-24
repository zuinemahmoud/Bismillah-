package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CorrectionReportEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import com.example.ui.theme.resolveThemePalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    reports: List<CorrectionReportEntity>,
    onOpenWidgets: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    var showConfirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text(s.settings, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }

        // Language (independent from Quran text!)
        item {
            SettingsCard(title = s.languageLabel) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = settings.language == lang,
                            onClick = { viewModel.setLanguage(lang) },
                            label = { Text(lang.nativeName) },
                            modifier = Modifier.testTag("lang_${lang.code}")
                        )
                    }
                }
            }
        }

        // Theme Mode + 4 Soft Color Palettes with visual preview cards
        item {
            val systemDark = isSystemInDarkTheme()
            SettingsCard(title = s.appearance) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        ThemeMode.SYSTEM to s.themeSystem,
                        ThemeMode.LIGHT to s.themeLight,
                        ThemeMode.DARK to s.themeDark,
                        ThemeMode.OLED to s.themeOled,
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("theme_${mode.key}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                ToggleRow(s.highContrast, settings.highContrast) { viewModel.setHighContrast(it) }
                ToggleRow(s.nightComfort, settings.nightComfortWarmth) { viewModel.setNightComfort(it) }
            }
        }

        // 14-Theme Gallery + 10 Authentic Quranic/Maghrebi Fonts + Widgets + Replay Guide
        item {
            ThemeAndFontGalleryCard(
                settings = settings,
                onSelectPalette = { viewModel.setThemePalette(it) },
                onSelectFont = { viewModel.setArabicFont(it) },
                onOpenWidgets = onOpenWidgets,
                onReplayOnboarding = {
                    viewModel.setOnboardingCompleted(false)
                    onReplayOnboarding()
                }
            )
        }

        // Opt-in Prayer Quiet Mode (DND) + Daily Automations + Floating Quick Menu
        item {
            QuietModeAndAutomationsCard(
                settings = settings,
                onUpdateQuietMode = { enabled, duration, useDnd ->
                    viewModel.updateQuietMode(enabled, duration, useDnd)
                },
                onToggleAutomation = { key, enabled -> viewModel.setAutomationEnabled(key, enabled) },
                onToggleFloatingMenu = { viewModel.setFloatingMenuEnabled(it) }
            )
        }

        // Legacy appearance sliders kept cleanly inside Quran reading typography card
        item {
            SettingsCard(title = s.arabicSize) {
                Text("${s.arabicSize}: ${settings.arabicFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = settings.arabicFontSizeSp,
                    onValueChange = { viewModel.setArabicFontSize(it) },
                    valueRange = 20f..40f
                )
                Text("${s.textSize}: ${(settings.latinFontScale * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = settings.latinFontScale,
                    onValueChange = { viewModel.setLatinFontScale(it) },
                    valueRange = 0.85f..1.25f
                )
                Text("${s.lineSpacing}: %.2f×".format(settings.lineHeightMultiplier), style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = settings.lineHeightMultiplier,
                    onValueChange = { viewModel.setLineHeightMultiplier(it) },
                    valueRange = 1.55f..2.5f
                )
                Text("Espacement entre versets : ${settings.ayahSpacingDp.toInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = settings.ayahSpacingDp,
                    onValueChange = { viewModel.setAyahSpacingDp(it) },
                    valueRange = 6f..28f
                )
                Text("${s.dailyGoalPages}: ${settings.dailyGoalPages}", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = settings.dailyGoalPages.toFloat(),
                    onValueChange = { viewModel.setDailyGoal(it.toInt()) },
                    valueRange = 1f..20f
                )
            }
        }

        // Riwaya Selection (strictly separate Hafs / Warsh / downloadable readings)
        item {
            RiwayaSettingsCard(viewModel = viewModel, settings = settings)
        }

        // Dual Independent AI Providers (Custom OpenAI-compatible + optional Firebase Gemini)
        item {
            SettingsCard(title = "${s.aiSettings} & ${s.privacySection}") {
                ToggleRow(s.assistantTitle, settings.aiEnabled) { viewModel.setAiEnabled(it) }
                ToggleRow(s.wifiOnly, settings.wifiOnlyDownloads) { viewModel.setWifiOnlyDownloads(it) }
            }
        }

        item {
            DualAiSettingsSection(viewModel = viewModel, settings = settings)
        }

        // Dual Independent Backups with SHA-256 verification
        item {
            DualBackupSettingsSection(viewModel = viewModel)
        }

        // Danger zone: Clear personal local data
        item {
            SettingsCard(title = "Confidentialité & réinitialisation locale") {
                OutlinedButton(
                    onClick = { showConfirmDelete = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(s.deletePersonalData, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Provenance & Correction Log
        if (reports.isNotEmpty()) {
            item {
                SettingsCard(title = "Signalements documentaires (${reports.size})") {
                    reports.forEach { r ->
                        Text("• ${r.reference} (${r.status}): ${r.description}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text(s.deletePersonalData) },
            text = { Text("Delete all locally stored bookmarks, notes, and reading history? Downloaded Quran texts and audio remain intact.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearPersonalData()
                    showConfirmDelete = false
                }) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showConfirmDelete = false }) { Text(s.cancelBtn) } }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
