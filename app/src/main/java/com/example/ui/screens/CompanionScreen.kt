package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MemorizationProgressEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.LocalStrings
import com.example.ui.components.SectionTitleRow
import java.util.Calendar

@Composable
fun CompanionScreen(
    settings: UserSettings,
    memorization: List<MemorizationProgressEntity>,
    onToggleDailyTask: (String) -> Unit = {},
    onOpenQuranSurah: (Int) -> Unit = {},
    onNavigateRoute: (String) -> Unit,
) {
    val s = LocalStrings.current
    val cal = remember { Calendar.getInstance() }
    val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val hour = cal.get(Calendar.HOUR_OF_DAY)

    val contextualTitle = when {
        isFriday -> "Jumu'ah Moubaraka · Vendredi"
        hour in 4..10 -> "Rappels du matin (Al-Sabah)"
        hour in 11..15 -> "Milieu de journée & Dhuhr"
        hour in 16..20 -> "Rappels du soir (Al-Masa)"
        else -> "Sérénité nocturne & Witr"
    }
    val contextualHint = when {
        isFriday -> "La Sunna authentique recommande la lecture de Sourate Al-Kahf (18) et de multiplier les prières sur le Prophète ﷺ (Muslim / Al-Bayhaqi)."
        hour in 4..10 -> "Adhkar du matin et lecture quotidienne du Coran pour débuter la journée dans la baraka."
        hour in 16..20 -> "Adhkar du soir et invocation de protection (Sahih Muslim 2709)."
        else -> "Prière du Witr et sourates protectrices (Al-Ikhlas, Al-Falaq, An-Nas — Sahih Al-Bukhari 5017)."
    }

    val tasks = listOf(
        "fajr" to "Prière de Fajr à l'heure",
        "adhkar_morning" to "Adhkar du matin (sources Sahih)",
        "quran_goal" to "Objectif Coran (${settings.dailyGoalPages} ${s.pageLabel})",
        "good_deed" to "Bonne action / Aumône discrète",
        "adhkar_evening" to "Adhkar du soir & Istighfar",
    )
    val totalAyahsMemorized = remember(memorization) { memorization.sumOf { it.ayahsMemorized } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(s.dailyProgram, style = MaterialTheme.typography.headlineMedium)
        }

        // Contextual card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isFriday) { onOpenQuranSurah(18) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(contextualTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    Text(contextualHint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f))
                    if (isFriday) {
                        Text(
                            "Toucher pour ouvrir Sourate Al-Kahf (18)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Daily Checklist (persisted in DataStore, auto-resets at midnight)
        item {
            val done = tasks.count { (k, _) -> k in settings.dailyTasksChecked }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Suivi quotidien (enregistré)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$done / ${tasks.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { done.toFloat() / tasks.size },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp))
            )
        }

        items(tasks, key = { it.first }) { (key, label) ->
            val checked = key in settings.dailyTasksChecked
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDailyTask(key) },
                shape = RoundedCornerShape(14.dp),
                color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (checked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }

        // Tools Hub
        item {
            SectionTitleRow(title = s.quickTools)
        }
        item {
            val rows = listOf(
                Triple("podcasts", "Podcasts & Histoires islamiques", Icons.Filled.Podcasts),
                Triple("encyclopedia", "موسوعة الإسلام · Encyclopédie", Icons.Filled.AutoStories),
                Triple("calendar", s.hijriCalendar, Icons.Filled.CalendarMonth),
                Triple("learning", "Apprentissage (Ablutions, Prière & Quiz)", Icons.Filled.School),
                Triple("tajwid", s.tajwid, Icons.Filled.Palette),
                Triple("memorization", s.memorization, Icons.Filled.RecordVoiceOver),
                Triple("tasbih", s.tasbih, Icons.Filled.TouchApp),
                Triple("asma", s.asmaUlHusna, Icons.Filled.Star),
                Triple("zakat", s.zakat, Icons.Filled.Calculate),
                Triple("radio", s.radio, Icons.Filled.Radio),
                Triple("mosques", s.mosques, Icons.Filled.Mosque),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { (route, label, icon) ->
                    ToolNavRow(icon = icon, label = label) { onNavigateRoute(route) }
                }
            }
        }

        if (memorization.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigateRoute("memorization") },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Mémorisation (${memorization.size} sourates suivies)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("$totalAyahsMemorized versets enregistrés en suivi Hifz · Toucher pour ouvrir", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolNavRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
