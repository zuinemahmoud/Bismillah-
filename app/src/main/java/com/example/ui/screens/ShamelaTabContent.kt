package com.example.ui.screens

import android.content.Intent
import androidx.core.net.toUri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits

/**
 * Live read-only Al-Maktaba Al-Shamela MCP (https://mcp.shamela.ws) search & reader panel.
 * Supports searching, reading page-by-page, and saving 1, 5, or 10 consecutive pages
 * offline as a multi-chapter book inside the local Room Library.
 */
@Composable
fun ShamelaTabContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenSavedBook: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val hits by viewModel.shamelaHits.collectAsStateWithLifecycle()
    val loading by viewModel.shamelaLoading.collectAsStateWithLifecycle()
    val error by viewModel.shamelaError.collectAsStateWithLifecycle()
    val activePage by viewModel.activeShamelaPage.collectAsStateWithLifecycle()
    val saveProgress by viewModel.shamelaSaveProgress.collectAsStateWithLifecycle()
    val lastSavedBookId by viewModel.lastSavedShamelaBookId.collectAsStateWithLifecycle()

    var queryText by remember { mutableStateOf("") }
    var authorFilter by remember { mutableStateOf("") }
    var bookFilter by remember { mutableStateOf("") }

    val quickQueries = listOf(
        "إنما الأعمال بالنيات",
        "أركان الإسلام",
        "صلاة الوتر",
        "الصبر",
        "بر الوالدين",
        "تفسير الفاتحة",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = pickLang(
                        lang,
                        "المكتبة الشاملة — اتصال مباشر",
                        "Al-Maktaba Al-Shamela — Serveur officiel",
                        "Al-Maktaba Al-Shamela — Official Server",
                        "Al-Maktaba Al-Shamela — Servidor oficial"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                val p5 = formatLocalizedDigits("5", arabicDigits)
                val p10 = formatLocalizedDigits("10", arabicDigits)
                Text(
                    text = pickLang(
                        lang,
                        "ابحث مباشرة في المكتبة الشاملة وافتح الصفحات، مع إمكانية حفظ صفحة أو $p5 أو $p10 صفحات متتالية للقراءة دون إنترنت داخل مكتبتك.",
                        "Recherche directe sur mcp.shamela.ws (sans clé API). Ouvrez les pages et enregistrez 1, $p5 ou $p10 pages consécutives hors ligne dans votre Bibliothèque.",
                        "Live search on mcp.shamela.ws (no API key). Open pages and save 1, $p5, or $p10 consecutive pages offline into your Library.",
                        "Búsqueda directa en mcp.shamela.ws (sin clave API). Abre páginas y guarda 1, $p5 o $p10 páginas seguidas en tu Biblioteca sin conexión."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (lastSavedBookId != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pickLang(lang, "تم حفظ الصفحات في مكتبتك", "Extrait Shamela prêt hors ligne", "Shamela excerpt saved offline", "Extracto guardado sin conexión"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { lastSavedBookId?.let(onOpenSavedBook) }) {
                        Text(pickLang(lang, "افتح القارئ", "Lire", "Read", "Leer"))
                    }
                }
            }
        }

        OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            label = {
                Text(pickLang(lang, "عبارة البحث بالعربية", "Recherche arabe", "Arabic search query", "Consulta en árabe"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shamela_query_input"),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickQueries) { topic ->
                SuggestionChip(
                    onClick = {
                        queryText = topic
                        viewModel.searchShamela(topic, authorFilter, bookFilter)
                    },
                    label = { Text(topic) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = authorFilter,
                onValueChange = { authorFilter = it },
                label = { Text(pickLang(lang, "المؤلف (اختياري)", "Auteur (opt.)", "Author (opt.)", "Autor (opc.)")) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = bookFilter,
                onValueChange = { bookFilter = it },
                label = { Text(pickLang(lang, "الكتاب (اختياري)", "Livre (opt.)", "Book (opt.)", "Libro (opc.)")) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        Button(
            onClick = { viewModel.searchShamela(queryText, authorFilter, bookFilter) },
            enabled = queryText.isNotBlank() && !loading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shamela_search_btn"),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text(pickLang(lang, "جارٍ البحث…", "Recherche en cours…", "Searching…", "Buscando…"))
            } else {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(pickLang(lang, "بحث في المكتبة الشاملة", "Rechercher dans Al-Shamela", "Search Al-Shamela", "Buscar en Al-Shamela"))
            }
        }

        if (error != null) {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatLocalizedDigits(error.orEmpty(), arabicDigits),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.searchShamela(queryText, authorFilter, bookFilter) }) {
                        Text(pickLang(lang, "إعادة المحاولة", "Réessayer", "Retry", "Reintentar"))
                    }
                }
            }
        }

        // Integrated RTL Page Viewer with 1 / 5 / 10 page offline download
        activePage?.let { page ->
            val bIdTxt = formatLocalizedDigits(page.bookId.toString(), arabicDigits)
            val pIdTxt = formatLocalizedDigits(page.pageId.toString(), arabicDigits)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                formatLocalizedDigits(page.citationLabel, arabicDigits),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                pickLang(
                                    lang,
                                    "كتاب $bIdTxt · صفحة $pIdTxt",
                                    "Livre #$bIdTxt · Page #$pIdTxt",
                                    "Book #$bIdTxt · Page #$pIdTxt",
                                    "Libro #$bIdTxt · Página #$pIdTxt"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.closeShamelaPage() }) {
                            Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = formatLocalizedDigits(
                                page.text.ifBlank { pickLang(lang, "(صفحة فارغة)", "(Page vide)", "(Empty page)", "(Página vacía)") },
                                arabicDigits
                            ),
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
                            Text(pickLang(lang, "السابقة", "Préc.", "Prev", "Ant."))
                        }
                        OutlinedButton(
                            onClick = { page.nextPageId?.let { viewModel.openShamelaPage(page.bookId, it) } },
                            enabled = page.nextPageId != null && !loading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(pickLang(lang, "التالية", "Suiv.", "Next", "Sig."))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }

                    // Multi-page offline save controls
                    if (saveProgress != null) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatLocalizedDigits(saveProgress.orEmpty(), arabicDigits),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.cancelShamelaBatchSave() }) {
                                Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
                            }
                        }
                    } else {
                        val s1 = formatLocalizedDigits("1", arabicDigits)
                        val s5 = formatLocalizedDigits("5", arabicDigits)
                        val s10 = formatLocalizedDigits("10", arabicDigits)
                        Text(
                            text = pickLang(
                                lang,
                                "حفظ للقراءة دون إنترنت:",
                                "Enregistrer hors ligne :",
                                "Save for offline reading:",
                                "Guardar para leer sin conexión:"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { viewModel.saveShamelaPagesOffline(page, 1) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "$s1 ص", "$s1 p.", "$s1 p.", "$s1 p."))
                            }
                            OutlinedButton(
                                onClick = { viewModel.saveShamelaPagesOffline(page, 5) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(pickLang(lang, "$s5 ص", "$s5 p.", "$s5 p.", "$s5 p."))
                            }
                            OutlinedButton(
                                onClick = { viewModel.saveShamelaPagesOffline(page, 10) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(pickLang(lang, "$s10 ص", "$s10 p.", "$s10 p.", "$s10 p."))
                            }
                            OutlinedButton(
                                onClick = {
                                    val parsed = page.citationUrl.toUri()
                                    if (parsed.scheme.equals("https", true) || parsed.scheme.equals("http", true)) {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsed)) }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = pickLang(lang, "فتح في الموقع الرسمي", "Ouvrir sur shamela.ws", "Open on shamela.ws", "Abrir en shamela.ws"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Results list
        if (hits.isNotEmpty()) {
            val hitsTxt = formatLocalizedDigits(hits.size.toString(), arabicDigits)
            Text(
                text = pickLang(
                    lang,
                    "$hitsTxt نتيجة مطابقة",
                    "$hitsTxt extrait(s) trouvé(s)",
                    "$hitsTxt excerpt(s) found",
                    "$hitsTxt resultado(s) encontrado(s)"
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            hits.forEach { hit ->
                val hb = formatLocalizedDigits(hit.bookId.toString(), arabicDigits)
                val hp = formatLocalizedDigits(hit.pageId.toString(), arabicDigits)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openShamelaPage(hit.bookId, hit.pageId) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatLocalizedDigits(hit.citationLabel, arabicDigits),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            ProvenancePill(text = "$hb:$hp")
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = formatLocalizedDigits(hit.text, arabicDigits),
                                fontFamily = settings.arabicFont.toFontFamily(),
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = pickLang(
                                lang,
                                "اضغط لقراءة الصفحة كاملة وحفظها",
                                "Appuyer pour ouvrir la page complète",
                                "Tap to open the full page",
                                "Toca para abrir la página completa"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        } else if (!loading && error == null) {
            Text(
                text = pickLang(
                    lang,
                    "نصيحة: اختر موضوعاً أعلاه أو اكتب عبارة عربية بدون تشكيل للحصول على نتائج دقيقة.",
                    "Astuce : choisissez un thème ou saisissez une phrase arabe sans voyelles.",
                    "Tip: pick a topic above or type an Arabic phrase without diacritics.",
                    "Consejo: elige un tema o escribe una frase en árabe sin diacríticos."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
