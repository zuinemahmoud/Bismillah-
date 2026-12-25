package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.local.HadithEntryEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Paginated SQL browser for FULL downloaded Hadith collections (4 GB RAM safe: 25 entries/page).
 * Clearly separates COMPLETE offline collections vs SAMPLE_ONLY collections.
 */
@Composable
fun HadithBrowserContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenDownloads: () -> Unit,
    onExplainWithAi: (label: String, excerpt: String, question: String) -> Unit = { _, _, _ -> },
) {
    val metaList by viewModel.hadithMeta.collectAsStateWithLifecycle()
    val metaById = remember(metaList) { metaList.associateBy { it.collectionId } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals

    var selectedColId by remember { mutableStateOf("bukhari") }
    var displayLang by remember { mutableStateOf("ar") }
    var page by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var gradingFilter by remember { mutableStateOf("all") } // all, fav, sahih, hasan
    var entries by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    val selectedCol = HadithCatalog.byId(selectedColId) ?: HadithCatalog.allCollections.first()
    val colMeta = metaById[selectedColId]
    val isDownloaded = colMeta?.isComplete == true

    LaunchedEffect(selectedColId, displayLang, page, isDownloaded, searchQuery) {
        if (!isDownloaded) {
            entries = emptyList()
            return@LaunchedEffect
        }
        val activeLang = when {
            colMeta.downloadedLanguages.contains(displayLang) -> displayLang
            else -> "ar"
        }
        if (searchQuery.isBlank()) {
            isSearching = false
            entries = viewModel.loadHadithPage(selectedColId, activeLang, page, pageSize = 25)
        } else {
            isSearching = true
            delay(180L)
            entries = viewModel.searchHadithCollection(selectedColId, activeLang, searchQuery)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(HadithCatalog.allCollections, key = { it.id }) { col ->
                val done = metaById[col.id]?.isComplete == true
                FilterChip(
                    selected = selectedColId == col.id,
                    onClick = {
                        selectedColId = col.id
                        page = 0
                        searchQuery = ""
                    },
                    label = {
                        val badge = when {
                            done -> " ✓"
                            col.availability == "SAMPLE_ONLY" -> pickLang(lang, " (عينة)", " (échant.)", " (sample)", " (muestra)")
                            else -> ""
                        }
                        val title = if (lang == AppLanguage.AR) col.titleAr else col.titleLatin
                        Text("$title$badge")
                    }
                )
            }
        }

        // Collection honest provenance card
        Surface(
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (lang == AppLanguage.AR) selectedCol.titleAr
                            else "${selectedCol.titleLatin} · ${selectedCol.titleAr}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (lang != AppLanguage.AR) {
                            Text(
                                selectedCol.authorLatin,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    val totalArTxt = colMeta?.let { formatLocalizedDigits(it.totalArabicCount.toString(), arabicDigits) } ?: ""
                    ProvenancePill(
                        text = when {
                            isDownloaded -> pickLang(
                                lang,
                                "دون اتصال ($totalArTxt)",
                                "Hors ligne ($totalArTxt)",
                                "Offline ($totalArTxt)",
                                "Sin conexión ($totalArTxt)"
                            )
                            selectedCol.availability == "FULL_DOWNLOADABLE" -> pickLang(
                                lang,
                                "متاح للتحميل",
                                "À télécharger",
                                "Downloadable",
                                "Descargable"
                            )
                            else -> pickLang(lang, "عينة فقط", "Échantillon seul", "Sample only", "Solo muestra")
                        }
                    )
                }
                if (lang != AppLanguage.AR) {
                    Text(
                        selectedCol.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isDownloaded && selectedCol.availability == "FULL_DOWNLOADABLE") {
                    val approxTxt = formatLocalizedDigits(selectedCol.approxTotalHadiths.toString(), arabicDigits)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.enqueueHadithCollectionDownload(selectedCol.id, settings.hadithIncludeTranslations) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                pickLang(
                                    lang,
                                    "تحميل ($approxTxt)",
                                    "Télécharger ($approxTxt)",
                                    "Download ($approxTxt)",
                                    "Descargar ($approxTxt)"
                                )
                            )
                        }
                        OutlinedButton(onClick = onOpenDownloads, shape = RoundedCornerShape(12.dp)) {
                            Text(pickLang(lang, "مركز التحميل", "Centre global", "Downloads", "Descargas"))
                        }
                    }
                }
            }
        }

        if (isDownloaded) {
            val availLangs = colMeta.downloadedLanguages.split(',').filter { it.isNotBlank() }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                availLangs.forEach { l ->
                    FilterChip(
                        selected = displayLang == l,
                        onClick = { displayLang = l; page = 0 },
                        label = {
                            Text(
                                when (l) {
                                    "ar" -> pickLang(lang, "العربية", "AR", "AR", "AR")
                                    "fr" -> pickLang(lang, "الفرنسية", "FR", "FR", "FR")
                                    "en" -> pickLang(lang, "الإنجليزية", "EN", "EN", "EN")
                                    "es" -> pickLang(lang, "الإسبانية", "ES", "ES", "ES")
                                    else -> pickLang(lang, "أخرى", l.uppercase(), l.uppercase(), l.uppercase())
                                }
                            )
                        }
                    )
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it; page = 0 },
                label = {
                    Text(
                        pickLang(
                            lang,
                            "ابحث (كلمة، كتاب، أو رقم)",
                            "Rechercher (mot, chapitre ou n°)",
                            "Search (word, chapter, or #)",
                            "Buscar (palabra, capítulo o n.º)"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val favCountTxt = formatLocalizedDigits(settings.favoriteHadithIds.size.toString(), arabicDigits)
                val gOptions = listOf(
                    "all" to pickLang(lang, "الكل", "Tous", "All", "Todos"),
                    "fav" to pickLang(
                        lang,
                        "المفضلة ($favCountTxt)",
                        "Favoris ($favCountTxt)",
                        "Favorites ($favCountTxt)",
                        "Favoritos ($favCountTxt)"
                    ),
                    "sahih" to pickLang(lang, "صحيح", "Sahih", "Sahih", "Sahih"),
                    "hasan" to pickLang(lang, "حسن", "Hasan", "Hasan", "Hasan")
                )
                items(gOptions) { (key, label) ->
                    FilterChip(
                        selected = gradingFilter == key,
                        onClick = { gradingFilter = key },
                        label = { Text(label) }
                    )
                }
            }

            val visibleEntries = entries.filter { h ->
                val favKey = "${selectedColId}_${h.hadithNumber}"
                when (gradingFilter) {
                    "fav" -> favKey in settings.favoriteHadithIds
                    "sahih" -> h.grading.contains("sahih", ignoreCase = true) || h.grading.contains("صحيح")
                    "hasan" -> h.grading.contains("hasan", ignoreCase = true) || h.grading.contains("حسن")
                    else -> true
                }
            }

            visibleEntries.forEach { h ->
                val isRtl = h.language == "ar"
                val favKey = "${selectedColId}_${h.hadithNumber}"
                val isFav = favKey in settings.favoriteHadithIds
                val colLabel = if (lang == AppLanguage.AR) selectedCol.titleAr else selectedCol.titleLatin
                val hNumStr = formatLocalizedDigits(h.hadithNumber.toString(), arabicDigits)
                val gradingDisplay = if (lang == AppLanguage.AR) {
                    when {
                        h.grading.contains("حسن صحيح") || h.grading.contains("Hasan Sahih", true) -> "حسن صحيح"
                        h.grading.contains("صحيح") || h.grading.contains("Sahih", true) -> "صحيح"
                        h.grading.contains("حسن") || h.grading.contains("Hasan", true) -> "حسن"
                        h.grading.contains("ضعيف") || h.grading.contains("Daif", true) -> "ضعيف"
                        else -> h.grading.filter { it !in 'A'..'Z' && it !in 'a'..'z' }.trim()
                    }
                } else h.grading
                val srcDisplay = if (lang == AppLanguage.AR) colLabel else h.source
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val headerTxt = if (lang == AppLanguage.AR) {
                                "حديث $hNumStr" + if (h.bookName.isNotBlank()) " · ${h.bookName}" else ""
                            } else {
                                "#$hNumStr" + if (h.bookName.isNotBlank()) " · ${h.bookName}" else ""
                            }
                            Text(
                                headerTxt,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (gradingDisplay.isNotBlank()) ProvenancePill(text = gradingDisplay)
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                            Text(
                                text = formatLocalizedDigits(h.text, arabicDigits),
                                fontFamily = if (isRtl) settings.arabicFont.toFontFamily() else null,
                                fontSize = if (isRtl) 20.sp else 15.sp,
                                lineHeight = if (isRtl) 34.sp else 22.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            if (lang == AppLanguage.AR) "$colLabel · حديث $hNumStr" else "$colLabel · $srcDisplay",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onExplainWithAi(
                                        "$colLabel #$hNumStr",
                                        h.text.take(650),
                                        pickLang(
                                            lang,
                                            "اشرح الدروس العامة لهذا الحديث وفق الشروح المعتمدة دون اختلاق أسانيد.",
                                            "Explique les enseignements généraux de ce hadith selon les commentaires reconnus sans inventer de chaîne de transmission.",
                                            "Explain the general lessons of this hadith based on recognized commentaries without inventing narrator chains.",
                                            "Explica las enseñanzas generales de este hadiz según los comentarios reconocidos sin inventar cadenas de transmisión."
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pickLang(lang, "شرح بالذكاء الاصطناعي", "Expliquer (IA)", "Explain (AI)", "Explicar (IA)"))
                            }
                            Row {
                                IconButton(onClick = { viewModel.toggleFavoriteHadith(favKey) }) {
                                    Icon(
                                        if (isFav) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito"),
                                        tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    val payload = "${h.text}\n— $colLabel $hNumStr (${gradingDisplay.ifBlank { srcDisplay }})"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(colLabel, payload))
                                    viewModel.showMessage(
                                        pickLang(lang, "تم نسخ الحديث والمرجع.", "Hadith et référence copiés.", "Hadith and reference copied.", "Hadiz y referencia copiados.")
                                    )
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = pickLang(lang, "نسخ", "Copier", "Copy", "Copiar"))
                                }
                                IconButton(onClick = {
                                    val payload = "${h.text}\n— $colLabel $hNumStr (${gradingDisplay.ifBlank { srcDisplay }})"
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, payload)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(send, pickLang(lang, "مشاركة الحديث", "Partager ce hadith", "Share hadith", "Compartir hadiz"))
                                    )
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"))
                                }
                            }
                        }
                    }
                }
            }

            if (!isSearching) {
                val pageTxt = formatLocalizedDigits((page + 1).toString(), arabicDigits)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { if (page > 0) page-- }, enabled = page > 0) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        Text(pickLang(lang, "السابق", "Préc.", "Prev", "Ant."))
                    }
                    Text(
                        pickLang(lang, "صفحة $pageTxt", "Page $pageTxt", "Page $pageTxt", "Página $pageTxt"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedButton(onClick = { page++ }, enabled = entries.size == 25) {
                        Text(pickLang(lang, "التالي", "Suiv.", "Next", "Sig."))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        } else {
            // Honest display of bundled illustrative samples for this collection (clearly labeled!)
            val samples = IslamicCatalog.hadiths.filter { it.collection.equals(selectedCol.titleLatin, ignoreCase = true) }
            if (samples.isNotEmpty()) {
                val sCountTxt = formatLocalizedDigits(samples.size.toString(), arabicDigits)
                Text(
                    pickLang(
                        lang,
                        "عينة توضيحية مدمجة ($sCountTxt حديث — غير شاملة)",
                        "Échantillon illustratif intégré ($sCountTxt hadith(s) — non exhaustif)",
                        "Bundled illustrative sample ($sCountTxt hadith(s) — non-exhaustive)",
                        "Muestra ilustrativa integrada ($sCountTxt hadiz(es) — no exhaustiva)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                samples.forEach { h ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(h.referenceLabel(lang, arabicDigits), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                ProvenancePill(text = h.gradingLabel(lang))
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    h.arabic,
                                    fontFamily = settings.arabicFont.toFontFamily(),
                                    fontSize = 20.sp,
                                    lineHeight = 32.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (lang != AppLanguage.AR) {
                                Text(if (lang == AppLanguage.EN || lang == AppLanguage.ES) h.en else h.fr, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            scope.let { }
        }
    }
}
