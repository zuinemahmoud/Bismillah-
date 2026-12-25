package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage

data class QuickMenuItem(
    val key: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val icon: ImageVector,
    val labelEs: String = labelEn,
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.EN -> labelEn
        AppLanguage.FR -> labelFr
        AppLanguage.ES -> labelEs
    }
}

val AllQuickMenuItems: List<QuickMenuItem> = listOf(
    QuickMenuItem("faqih", "الفقيه", "Al-Faqih", "Al-Faqih", Icons.Filled.AutoAwesome, "Al-Faqih"),
    QuickMenuItem("quran", "القرآن", "Coran", "Quran", Icons.AutoMirrored.Filled.MenuBook, "Corán"),
    QuickMenuItem("audio_hub", "الصوت والإذاعة", "Audio & Radio", "Audio & Radio", Icons.Filled.AutoAwesome, "Audio y Radio"),
    QuickMenuItem("search", "بحث", "Recherche", "Search", Icons.Filled.Search, "Buscar"),
    QuickMenuItem("adhkar", "الأذكار", "Adhkar", "Adhkar", Icons.Filled.VolunteerActivism, "Adhkar"),
    QuickMenuItem("tasbih", "التسبيح", "Tasbih", "Tasbih", Icons.Filled.TouchApp, "Tasbih"),
    QuickMenuItem("qibla", "القبلة", "Qibla", "Qibla", Icons.Filled.Explore, "Qibla"),
    QuickMenuItem("prayers", "الصلاة", "Prières", "Prayers", Icons.Filled.AccessTime, "Oraciones"),
    QuickMenuItem("widgets", "الودجات", "Widgets", "Widgets", Icons.Filled.Widgets, "Widgets"),
    QuickMenuItem("settings", "الإعدادات", "Réglages", "Settings", Icons.Filled.Settings, "Ajustes"),
)

/**
 * Collapsible, customizable quick-access floating menu for one-handed navigation.
 * Respects RTL automatically via Compose LayoutDirection.
 */
@Composable
fun FloatingQuickMenu(
    lang: AppLanguage,
    enabledKeys: Set<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val items = remember(enabledKeys) {
        AllQuickMenuItems.filter { it.key in enabledKeys }.ifEmpty { AllQuickMenuItems.take(5) }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shadowElevation = 3.dp,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clickable {
                                expanded = false
                                onSelect(item.key)
                            }
                            .testTag("quick_menu_item_${item.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.label(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label(lang),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        SmallFloatingActionButton(
            onClick = { expanded = !expanded },
            shape = CircleShape,
            containerColor = if (expanded) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primary,
            contentColor = if (expanded) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(52.dp).testTag("floating_quick_menu_fab")
        ) {
            Icon(
                imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.AutoAwesome,
                contentDescription = when (lang) {
                    AppLanguage.AR -> "القائمة السريعة"
                    AppLanguage.EN -> "Quick menu"
                    AppLanguage.FR -> "Menu rapide"
                    AppLanguage.ES -> "Menú rápido"
                }
            )
        }
    }
}
