package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.HadithStudyHelper
import com.example.data.catalog.IslamicCatalog
import com.example.data.local.HadithEntryEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits
import kotlinx.coroutines.delay

/**
 * Paginated SQL browser for Hadith collections (4 GB RAM safe: 25 entries/page).
 * LOT 9 additions:
 * - Tradition filter including canonical 6, classical Sunni, 40/Adab/Adhkar, and other schools (Ja'fari, Ibadi, Zaydi).
 * - Dynamic chapter (bookName) filter & Da'if/Notes grading filters.
 * - Indicative Sanad / Matn split toggle with narrator hint (clearly labeled heuristic).
 * - Persistent personal Hadith notes via HadithStudyHelper JSON codec.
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
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val notesMap = remember(settings.hadithNotesJson) {
        HadithStudyHelper.decodeNotes(settings.hadithNotesJson)
    }

    var traditionFilter by remember { mutableStateOf("all") }
    var selectedColId by remember { mutableStateOf("bukhari") }
    var displayLang by remember { mutableStateOf("ar") }
    var page by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var gradingFilter by remember { mutableStateOf("all") } // all, fav, notes, sahih, hasan, daif
    var chapterFilter by remember { mutableStateOf("all") }
    var splitSanadMatn by remember { mutableStateOf(false) }
    var editingNoteFor by remember { mutableStateOf<Pair<String, String>?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    val filteredCollections = remember(traditionFilter) {
        when (traditionFilter) {
            "canonical_six" -> HadithCatalog.allCollections.filter { it.traditionTag == "canonical_six" }
            "classical" -> HadithCatalog.allCollections.filter { it.traditionTag == "classical_sunni" }
            "forty_adab" -> HadithCatalog.allCollections.filter { it.traditionTag == "forty_and_adab" }
            "other_schools" -> HadithCatalog.otherSchoolsCollections
            else -> HadithCatalog.allCollections
        }
    }

    val selectedCol = filteredCollections.firstOrNull { it.id == selectedColId }
        ?: filteredCollections.firstOrNull()
        ?: HadithCatalog.allCollections.first()
    val colMeta = metaById[selectedCol.id]
    val isDownloaded = colMeta?.isComplete == true

    LaunchedEffect(selectedCol.id, displayLang, page, isDownloaded, searchQuery) {
        chapterFilter = "all"
        if (!isDownloaded) {
            entries = emptyList()
            return@LaunchedEffect
        }
        val activeLang = if (colMeta.downloadedLanguages.contains(displayLang)) displayLang else "ar"
        if (searchQuery.isBlank()) {
            isSearching = false
            entries = viewModel.loadHadithPage(selectedCol.id, activeLang, page, pageSize = 25)
        } else {
            isSearching = true
            delay(180L)
            entries = viewModel.searchHadithCollection(selectedCol.id, activeLang, searchQuery)
        }
    }

    val availableChapters = remember(entries) {
        entries.map { it.bookName.trim() }.filter { it.isNotEmpty() }.distinct().take(12)
    }

    editingNoteFor?.let { (hadithKey, title) ->
        AlertDialog(
            onDismissRequest = { editingNoteFor = null },
            title = {
                Text(
                    pickLang(lang, "ملاحظة على الحديث", "Note sur le hadith", "Hadith study note", "Nota de estudio"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it.take(HadithStudyHelper.MAX_NOTE_LENGTH) },
                        label = {
                            Text(pickLang(lang, "فائدة أو مرجع أو سؤال", "Enseignement, référence ou question", "Reflection, ref, or question", "Reflexión o referencia"))
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("hadith_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveHadithNote(hadithKey, noteDraft, settings.hadithNotesJson)
                        editingNoteFor = null
                    },
                    modifier = Modifier.testTag("hadith_note_save_btn")
                ) {
                    Text(pickLang(lang, "حفظ", "Enregistrer", "Save", "Guardar"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (notesMap.containsKey(hadithKey)) {
                        TextButton(onClick = {
                            viewModel.saveHadithNote(hadithKey, "", settings.hadithNotesJson)
                            editingNoteFor = null
                        }) {
                            Text(pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { editingNoteFor = null }) {
                        Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
                    }
                }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Tradition filter strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val traditions = listOf(
                "all" to pickLang(lang, "كل الدواوين", "Tous", "All", "Todos"),
                "canonical_six" to pickLang(lang, "الكتب الستة", "Les 6 canoniques", "Canonical 6", "6 canónicos"),
                "classical" to pickLang(lang, "الموطأ والمسند", "Muwatta / Musnad", "Muwatta / Ahmad", "Muwatta / Ahmad"),
                "forty_adab" to pickLang(lang, "الأربعون والأذكار", "40 / Adab / Adhkar", "40 / Adab / Adhkar", "40 / Adab / Adhkar"),
                "other_schools" to pickLang(lang, "مدارس أخرى", "Autres écoles", "Other schools", "Otras escuelas"),
            )
            items(traditions) { (key, label) ->
                FilterChip(
                    selected = traditionFilter == key,
                    onClick = {
                        traditionFilter = key
                        val nextFirst = when (key) {
                            "canonical_six" -> HadithCatalog.allCollections.firstOrNull { it.traditionTag == "canonical_six" }
                            "classical" -> HadithCatalog.allCollections.firstOrNull { it.traditionTag == "classical_sunni" }
                            "forty_adab" -> HadithCatalog.allCollections.firstOrNull { it.traditionTag == "forty_and_adab" }
                            "other_schools" -> HadithCatalog.otherSchoolsCollections.firstOrNull()
                            else -> HadithCatalog.allCollections.firstOrNull()
                        }
                        if (nextFirst != null) {
                            selectedColId = nextFirst.id
                            page = 0
                            searchQuery = ""
                        }
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag("hadith_tradition_$key")
                )
            }
        }

        // Collection selector strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredCollections, key = { it.id }) { col ->
                val done = metaById[col.id]?.isComplete == true
                FilterChip(
                    selected = selectedCol.id == col.id,
                    onClick = {
                        selectedColId = col.id
                        page = 0
                        searchQuery = ""
                    },
                    label = {
                        val badge = when {
                            done -> " ✓"
                            col.availability == "SAMPLE_ONLY" -> pickLang(lang, " (عينة)", " (échant.)", " (sample)", " (muestra)")
                            col.availability == "REFERENCE_ONLY" -> pickLang(lang, " (مرجع)", " (réf.)", " (ref.)", " (ref.)")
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
                        Text(
                            if (lang == AppLanguage.AR) {
                                "${selectedCol.authorAr} · ${HadithCatalog.traditionLabel(selectedCol.traditionTag, lang)}"
                            } else {
                                "${selectedCol.authorLatin} · ${HadithCatalog.traditionLabel(selectedCol.traditionTag, lang)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val totalArTxt = colMeta?.let { formatLocalizedDigits(it.totalArabicCount.toString(), arabicDigits) } ?: ""
                    ProvenancePill(
                        text = when {
                            isDownloaded -> pickLang(lang, "دون اتصال ($totalArTxt)", "Hors ligne ($totalArTxt)", "Offline ($totalArTxt)", "Sin conexión ($totalArTxt)")
                            selectedCol.availability == "FULL_DOWNLOADABLE" -> pickLang(lang, "متاح للتحميل", "À télécharger", "Downloadable", "Descargable")
                            selectedCol.availability == "REFERENCE_ONLY" -> pickLang(lang, "مرجع فقط", "Référence seule", "Reference only", "Solo referencia")
                            else -> pickLang(lang, "عينة فقط", "Échantillon seul", "Sample only", "Solo muestra")
                        }
                    )
                }
                if (lang != AppLanguage.AR) {
                    Text(selectedCol.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (selectedCol.availability == "REFERENCE_ONLY") {
                    Text(
                        "مرجع علمي موثّق للعرض فقط دون نص مدمج غير محقق؛ يُنصح باستيراده قانونيًا أو مراجعة مصدره المعتمد.",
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
                            Text(pickLang(lang, "تحميل ($approxTxt)", "Télécharger ($approxTxt)", "Download ($approxTxt)", "Descargar ($approxTxt)"))
                        }
                        OutlinedButton(onClick = onOpenDownloads, shape = RoundedCornerShape(12.dp)) {
                            Text(pickLang(lang, "مركز التحميل", "Centre global", "Downloads", "Descargas"))
                        }
                    }
                } else if (selectedCol.availability == "REFERENCE_ONLY" && selectedCol.traditionTag in setOf("classical_sunni", "forty_and_adab")) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sunnah.com/")))
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "تصفح المصدر الخارجي المعتمد", "Consulter la source autorisée", "Open authorized source", "Abrir fuente autorizada"))
                    }
                }
            }
        }

        if (isDownloaded) {
            val availLangs = colMeta.downloadedLanguages.split(',').filter { it.isNotBlank() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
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
                FilterChip(
                    selected = splitSanadMatn,
                    onClick = { splitSanadMatn = !splitSanadMatn },
                    label = { Text(pickLang(lang, "السند / المتن", "Sanad / Matn", "Sanad / Matn", "Sanad / Matn")) },
                    modifier = Modifier.testTag("hadith_sanad_matn_toggle")
                )
            }

            if (splitSanadMatn) {
                Text(
                    pickLang(
                        lang,
                        "تنبيه: فصل السند والمتن هنا إرشادي آلي لتسهيل القراءة ولا يُعدّ دراسة أسانيد معتمدة.",
                        "Note : la séparation Sanad / Matn est indicative et automatique pour faciliter la lecture.",
                        "Note: Sanad / Matn separation is an indicative reading aid, not certified isnad criticism.",
                        "Nota: la separación Sanad / Matn es orientativa para facilitar la lectura."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it; page = 0 },
                label = {
                    Text(
                        pickLang(
                            lang,
                            "ابحث (كلمة، راوٍ، كتاب، أو رقم)",
                            "Rechercher (mot, narrateur, chapitre ou n°)",
                            "Search (word, narrator, chapter, or #)",
                            "Buscar (palabra, narrador, capítulo o n.º)"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            // Grading, Favorites & Notes filters
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val favCountTxt = formatLocalizedDigits(settings.favoriteHadithIds.size.toString(), arabicDigits)
                val notesCountTxt = formatLocalizedDigits(notesMap.size.toString(), arabicDigits)
                val gOptions = listOf(
                    "all" to pickLang(lang, "الكل", "Tous", "All", "Todos"),
                    "fav" to pickLang(lang, "المفضلة ($favCountTxt)", "Favoris ($favCountTxt)", "Favorites ($favCountTxt)", "Favoritos ($favCountTxt)"),
                    "notes" to pickLang(lang, "بملاحظات ($notesCountTxt)", "Notes ($notesCountTxt)", "Notes ($notesCountTxt)", "Notas ($notesCountTxt)"),
                    "sahih" to pickLang(lang, "صحيح", "Sahih", "Sahih", "Sahih"),
                    "hasan" to pickLang(lang, "حسن", "Hasan", "Hasan", "Hasan"),
                    "daif" to pickLang(lang, "ضعيف", "Da'if", "Da'if", "Da'if"),
                )
                items(gOptions) { (key, label) ->
                    FilterChip(
                        selected = gradingFilter == key,
                        onClick = { gradingFilter = key },
                        label = { Text(label) }
                    )
                }
            }

            // Dynamic chapter filter
            if (availableChapters.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = chapterFilter == "all",
                            onClick = { chapterFilter = "all" },
                            label = { Text(pickLang(lang, "كل الأبواب", "Tous chapitres", "All chapters", "Todos capítulos")) }
                        )
                    }
                    items(availableChapters) { ch ->
                        FilterChip(
                            selected = chapterFilter == ch,
                            onClick = { chapterFilter = ch },
                            label = { Text(ch.take(28)) }
                        )
                    }
                }
            }

            val visibleEntries = entries.filter { h ->
                val favKey = "${selectedCol.id}_${h.hadithNumber}"
                val chapterOk = chapterFilter == "all" || h.bookName.trim() == chapterFilter
                val gradeOk = when (gradingFilter) {
                    "fav" -> favKey in settings.favoriteHadithIds
                    "notes" -> notesMap.containsKey(favKey)
                    "sahih" -> h.grading.contains("sahih", ignoreCase = true) || h.grading.contains("صحيح")
                    "hasan" -> h.grading.contains("hasan", ignoreCase = true) || h.grading.contains("حسن")
                    "daif" -> h.grading.contains("daif", ignoreCase = true) || h.grading.contains("ضعيف")
                    else -> true
                }
                chapterOk && gradeOk
            }

            visibleEntries.forEach { h ->
                val isRtl = h.language == "ar"
                val favKey = "${selectedCol.id}_${h.hadithNumber}"
                val isFav = favKey in settings.favoriteHadithIds
                val savedNote = notesMap[favKey]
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
                val parsed = remember(h.text, isRtl, splitSanadMatn) {
                    if (splitSanadMatn) HadithStudyHelper.splitSanadMatn(h.text, isRtl)
                    else null
                }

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
                            if (parsed != null && parsed.isHeuristicSplit) {
                                val narrator = HadithStudyHelper.extractNarratorHint(parsed.sanad, isRtl)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            pickLang(lang, "السند (فصل إرشادي)", "Sanad (indicatif)", "Sanad (indicative)", "Sanad (indicativo)") +
                                                if (narrator.isNotBlank()) " · $narrator" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = formatLocalizedDigits(parsed.sanad, arabicDigits),
                                            fontFamily = if (isRtl) settings.arabicFont.toFontFamily() else null,
                                            fontSize = if (isRtl) 16.sp else 13.sp,
                                            lineHeight = if (isRtl) 26.sp else 19.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    pickLang(lang, "المتن", "Matn", "Matn", "Matn"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = formatLocalizedDigits(parsed.matn, arabicDigits),
                                    fontFamily = if (isRtl) settings.arabicFont.toFontFamily() else null,
                                    fontSize = if (isRtl) 20.sp else 15.sp,
                                    lineHeight = if (isRtl) 34.sp else 22.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    text = formatLocalizedDigits(h.text, arabicDigits),
                                    fontFamily = if (isRtl) settings.arabicFont.toFontFamily() else null,
                                    fontSize = if (isRtl) 20.sp else 15.sp,
                                    lineHeight = if (isRtl) 34.sp else 22.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (!savedNote.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    pickLang(lang, "ملاحظتي: $savedNote", "Ma note : $savedNote", "My note: $savedNote", "Mi nota: $savedNote"),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                                )
                            }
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
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "شرح", "IA", "AI", "IA"))
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        noteDraft = savedNote.orEmpty()
                                        editingNoteFor = favKey to "$colLabel $hNumStr"
                                    },
                                    modifier = Modifier.testTag("hadith_note_btn_$hNumStr")
                                ) {
                                    Icon(
                                        Icons.Filled.EditNote,
                                        contentDescription = pickLang(lang, "ملاحظة", "Note", "Note", "Nota"),
                                        tint = if (!savedNote.isNullOrBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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
                    Text(pickLang(lang, "صفحة $pageTxt", "Page $pageTxt", "Page $pageTxt", "Página $pageTxt"), style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = { page++ }, enabled = entries.size == 25) {
                        Text(pickLang(lang, "التالي", "Suiv.", "Next", "Sig."))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        } else {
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
                    val favKey = h.id
                    val isFav = favKey in settings.favoriteHadithIds
                    val savedNote = notesMap[favKey]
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
                            if (!savedNote.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                ) {
                                    Text(
                                        pickLang(lang, "ملاحظتي: $savedNote", "Ma note : $savedNote", "My note: $savedNote", "Mi nota: $savedNote"),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                IconButton(onClick = {
                                    noteDraft = savedNote.orEmpty()
                                    editingNoteFor = favKey to h.referenceLabel(lang, arabicDigits)
                                }) {
                                    Icon(Icons.Filled.EditNote, contentDescription = pickLang(lang, "ملاحظة", "Note", "Note", "Nota"))
                                }
                                IconButton(onClick = { viewModel.toggleFavoriteHadith(favKey) }) {
                                    Icon(
                                        if (isFav) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito"),
                                        tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
