package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.UserSettings
import com.example.data.remote.OnlineBookResult
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits

@Composable
fun OnlineBooksTabContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenBook: (String) -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val results by viewModel.onlineBooks.collectAsStateWithLifecycle()
    val loading by viewModel.onlineBookLoading.collectAsStateWithLifecycle()
    val errorMsg by viewModel.onlineBookError.collectAsStateWithLifecycle()
    val downloadingId by viewModel.downloadingBookId.collectAsStateWithLifecycle()
    val downloadingProgress by viewModel.downloadingBookProgress.collectAsStateWithLifecycle()
    val lastImportedId by viewModel.lastImportedOnlineBookId.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var langFilter by rememberSaveable { mutableStateOf(lang.code) }

    val quickTopics = listOf(
        Triple("تفسير القرآن", "tafsir", "tafsir") to pickLang(lang, "تفسير", "Tafsir", "Tafsir", "Tafsir"),
        Triple("صحيح البخاري", "hadith", "sahih bukhari") to pickLang(lang, "حديث", "Hadith", "Hadith", "Hadiz"),
        Triple("السيرة النبوية", "sira prophete", "seerah prophet") to pickLang(lang, "السيرة", "Sîra", "Seerah", "Sira"),
        Triple("الفقه الميسر", "fiqh islam", "islamic fiqh") to pickLang(lang, "الفقه", "Fiqh", "Fiqh", "Fiqh"),
        Triple("الأذكار", "adhkar", "fortress of the muslim") to pickLang(lang, "الأذكار", "Adhkar", "Adhkar", "Adhkar"),
        Triple("النحو العربي", "grammaire arabe", "arabic grammar") to pickLang(lang, "اللغة العربية", "Arabe", "Arabic", "Árabe"),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "intro") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Filled.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = pickLang(
                                lang,
                                "ابحث وحمّل الكتب مباشرة إلى هاتفك",
                                "Rechercher et télécharger des livres hors ligne",
                                "Search and download books for offline reading",
                                "Buscar y descargar libros sin conexión"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "بحث مباشر في الكتب المفتوحة مع القراءة داخل التطبيق دون إنترنت.",
                                "Recherche directe Internet Archive (TXT / EPUB / PDF) importée dans votre lecteur.",
                                "Direct search on Internet Archive (TXT / EPUB / PDF) imported into your reader.",
                                "Búsqueda directa en Internet Archive (TXT / EPUB / PDF) importada en tu lector."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        if (lastImportedId != null) {
            item(key = "last_imported") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pickLang(lang, "الكتاب جاهز للقراءة دون إنترنت", "Livre prêt hors ligne", "Book ready offline", "Libro listo sin conexión"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { lastImportedId?.let(onOpenBook) }) {
                            Text(pickLang(lang, "افتح الآن", "Lire", "Read now", "Leer ahora"))
                        }
                    }
                }
            }
        }

        item(key = "search_box") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_books_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = {
                        Text(pickLang(lang, "اسم الكتاب أو المؤلف…", "Titre du livre ou auteur…", "Book title or author…", "Título o autor…"))
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "مسح", "Effacer", "Clear", "Borrar"))
                            }
                        }
                    }
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filters = listOf(
                        "all" to pickLang(lang, "كل اللغات", "Toutes", "All", "Todos"),
                        "ar" to pickLang(lang, "العربية", "Arabe", "Arabic", "Árabe"),
                        "fr" to pickLang(lang, "الفرنسية", "Français", "French", "Francés"),
                        "en" to pickLang(lang, "الإنجليزية", "Anglais", "English", "Inglés"),
                        "es" to pickLang(lang, "الإسبانية", "Espagnol", "Spanish", "Español"),
                    )
                    items(filters) { (code, label) ->
                        FilterChip(
                            selected = langFilter == code,
                            onClick = { langFilter = code },
                            label = { Text(label) }
                        )
                    }
                }

                Button(
                    onClick = { viewModel.searchOnlineBooks(query, langFilter) },
                    enabled = !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_books_search_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Icon(Icons.Filled.Search, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(pickLang(lang, "ابحث في الكتب", "Rechercher des livres", "Search books", "Buscar libros"))
                }
            }
        }

        item(key = "quick_topics") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickTopics) { (queries, label) ->
                    SuggestionChip(
                        onClick = {
                            val chosen = when (langFilter) {
                                "ar" -> queries.first
                                "fr" -> queries.second
                                else -> queries.third
                            }
                            query = chosen
                            viewModel.searchOnlineBooks(chosen, langFilter)
                        },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (errorMsg != null) {
            item(key = "error") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatLocalizedDigits(errorMsg.orEmpty(), arabicDigits),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.searchOnlineBooks(query, langFilter) }) {
                            Text(pickLang(lang, "إعادة المحاولة", "Réessayer", "Retry", "Reintentar"))
                        }
                    }
                }
            }
        }

        if (results.isEmpty() && !loading) {
            item(key = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = pickLang(
                            lang,
                            "اختر موضوعاً أو اكتب اسم الكتاب للبحث والتحميل المباشر.",
                            "Choisissez un thème ou tapez un titre pour télécharger un livre.",
                            "Pick a topic or enter a book title to search and download.",
                            "Elige un tema o escribe un título para buscar y descargar."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(results, key = { it.identifier }) { item ->
                val isDownloading = downloadingId == item.identifier
                val localBookId = "archive_${item.identifier}"
                OnlineBookResultCard(
                    item = item,
                    settings = settings,
                    isDownloading = isDownloading,
                    progressPercent = if (isDownloading) downloadingProgress else 0,
                    onDownload = { viewModel.downloadAndImportOnlineBook(item) },
                    onOpenIfReady = { onOpenBook(localBookId) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun OnlineBookResultCard(
    item: OnlineBookResult,
    settings: UserSettings,
    isDownloading: Boolean,
    progressPercent: Int,
    onDownload: () -> Unit,
    onOpenIfReady: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val pctTxt = formatLocalizedDigits(progressPercent.toString(), arabicDigits)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = formatLocalizedDigits(item.title, arabicDigits),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (item.creator.isNotBlank()) {
                Text(
                    text = formatLocalizedDigits(item.creator, arabicDigits),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (item.description.isNotBlank()) {
                Text(
                    text = formatLocalizedDigits(item.description, arabicDigits),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isDownloading) {
                LinearProgressIndicator(
                    progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = pickLang(
                        lang,
                        "جارٍ التحميل والاستيراد… $pctTxt٪",
                        "Téléchargement et import… $pctTxt%",
                        "Downloading & importing… $pctTxt%",
                        "Descargando e importando… $pctTxt%"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDownload,
                    enabled = !isDownloading,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_book_download_${item.identifier}")
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(pickLang(lang, "تحميل وقراءة", "Télécharger & Lire", "Download & Read", "Descargar y leer"))
                }
                OutlinedButton(onClick = onOpenIfReady) {
                    Text(pickLang(lang, "فتح", "Ouvrir", "Open", "Abrir"))
                }
            }
        }
    }
}
