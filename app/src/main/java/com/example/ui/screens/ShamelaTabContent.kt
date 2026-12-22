package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.UserSettings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill

/**
 * Live read-only Al-Maktaba Al-Shamela MCP (https://mcp.shamela.ws) search & reader panel.
 * Performs REAL JSON-RPC 2025-03-26 queries (shamela_find / shamela_open).
 * Allows saving individual opened pages for personal offline study inside the local Library.
 */
@Composable
fun ShamelaTabContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
) {
    val context = LocalContext.current
    val hits by viewModel.shamelaHits.collectAsStateWithLifecycle()
    val loading by viewModel.shamelaLoading.collectAsStateWithLifecycle()
    val error by viewModel.shamelaError.collectAsStateWithLifecycle()
    val activePage by viewModel.activeShamelaPage.collectAsStateWithLifecycle()

    var queryText by remember { mutableStateOf("") }
    var authorFilter by remember { mutableStateOf("") }
    var bookFilter by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Al-Maktaba Al-Shamela — Serveur MCP officiel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(
                    "Connecteur direct en lecture seule vers mcp.shamela.ws (sans clé API). Recherchez en arabe pour obtenir des citations vérifiables et ouvrir les pages sources. Aucune redistribution massive.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            label = { Text("Recherche arabe (ex. إنما الأعمال بالنيات)") },
            modifier = Modifier.fillMaxWidth().testTag("shamela_query_input"),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = authorFilter,
                onValueChange = { authorFilter = it },
                label = { Text("Auteur (opt.)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = bookFilter,
                onValueChange = { bookFilter = it },
                label = { Text("Livre (opt.)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        Button(
            onClick = { viewModel.searchShamela(queryText, authorFilter, bookFilter) },
            enabled = queryText.isNotBlank() && !loading,
            modifier = Modifier.fillMaxWidth().testTag("shamela_search_btn"),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Recherche en cours...")
            } else {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Rechercher sur Shamela MCP")
            }
        }

        if (error != null) {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                Text(error!!, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }

        // Integrated RTL Page Viewer when user opens a Shamela page
        activePage?.let { page ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(page.citationLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Book #${page.bookId} · Page #${page.pageId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.closeShamelaPage() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Fermer")
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = page.text.ifBlank { "(Page vide ou inaccessible)" },
                            fontFamily = settings.arabicFont.toFontFamily(),
                            fontSize = (settings.arabicFontSizeSp * 0.78f).coerceIn(16f, 30f).sp,
                            lineHeight = (settings.arabicFontSizeSp * 1.45f).coerceIn(26f, 52f).sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { page.prevPageId?.let { viewModel.openShamelaPage(page.bookId, it) } },
                            enabled = page.prevPageId != null && !loading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                            Text("Préc.")
                        }
                        OutlinedButton(
                            onClick = { page.nextPageId?.let { viewModel.openShamelaPage(page.bookId, it) } },
                            enabled = page.nextPageId != null && !loading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Suiv.")
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.saveShamelaPageOffline(page) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sauver hors ligne")
                        }
                        OutlinedButton(
                            onClick = {
                                val parsed = Uri.parse(page.citationUrl)
                                if (parsed.scheme.equals("https", true) || parsed.scheme.equals("http", true)) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsed)) }
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Ouvrir sur shamela.ws", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Results list
        if (hits.isNotEmpty()) {
            Text("${hits.size} extraits trouvés", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            hits.forEach { hit ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openShamelaPage(hit.bookId, hit.pageId) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(hit.citationLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                            ProvenancePill(text = "#${hit.bookId}:${hit.pageId}")
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = hit.text,
                                fontFamily = settings.arabicFont.toFontFamily(),
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Appuyer pour lire la page complète", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        } else if (!loading && error == null) {
            Text(
                "Astuce : saisissez un extrait ou terme en arabe (sans voyelles ni guillemets), ex. : أركان الإسلام، صلاة الوتر، الصبر",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
