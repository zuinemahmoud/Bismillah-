package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.AsbabAlNuzulCatalog
import com.example.data.catalog.SurahSciencesCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TafsirCacheEntity
import com.example.data.preferences.UserSettings
import com.example.data.remote.TafsirStudyClient
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.MadinahAyahRosette
import com.example.ui.components.MadinahMushafColors
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.launch

/**
 * Fenêtre contextuelle complète (Bottom Sheet 6 onglets) déclenchée par APPUI LONG
 * sur n'importe quel verset (آية) dans le lecteur (mode Versets ou mode Mushaf)
 * OU par simple toucher sur l'icône d'information accessible.
 *
 * Onglets :
 *  0. الآية — Verset
 *  1. التفسير — Tafsir (multi-savants, chargement à la demande + cache hors ligne Room)
 *  2. أسباب النزول — Circonstances de révélation (zéro invention, repli honnête explicite)
 *  3. السياق — Contexte immédiat (versets précédent/suivant, sourate)
 *  4. الفوائد — Enseignements + bouton « Explique-moi ce verset » (assistant IA réel)
 *  5. المفردات — Vocabulaire coranique vérifié (racines documentées uniquement)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AyahStudySheet(
    ayah: AyahEntity,
    surah: SurahEntity,
    allSurahAyahs: List<AyahEntity>,
    isBookmarked: Boolean,
    settings: UserSettings,
    viewModel: RafiqViewModel,
    initialTab: Int = 0,
    onAddNote: () -> Unit,
    onExplainWithAi: (questionPrompt: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val appLang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val lang = appLang.code
    val refDigits = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", arabicDigits)

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 6)) }
    var selectedScienceSubTab by remember { mutableIntStateOf(0) }
    var selectedEditionId by remember { mutableStateOf("ar_muyassar") }
    var compareTafsirEnabled by remember { mutableStateOf(false) }
    var secondaryEditionId by remember { mutableStateOf("ar_jalalayn") }
    var isLoadingTafsir by remember { mutableStateOf(false) }
    var isLoadingSecondaryTafsir by remember { mutableStateOf(false) }
    var tafsirError by remember { mutableStateOf<String?>(null) }
    var activeOnlineTafsir by remember { mutableStateOf<TafsirCacheEntity?>(null) }
    var revealTranslationsInSheet by remember(settings.showTranslationFr, settings.showTranslationEn) {
        mutableStateOf(settings.showTranslationFr || settings.showTranslationEn)
    }

    val cachedForAyah by viewModel.observeCachedTafsirsForAyah(ayah.surahNumber, ayah.ayahNumber)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val cachedMap = remember(cachedForAyah) { cachedForAyah.associateBy { it.tafsirId } }

    // Pre-existing offline tafsir embedded inside AyahEntity (from AlQuranCloudClient)
    val localEmbeddedText: String? = remember(ayah, selectedEditionId) {
        when (selectedEditionId) {
            "ar_muyassar" -> ayah.tafsirMuyassar.takeIf { it.isNotBlank() }
            "ar_jalalayn" -> ayah.tafsirJalalayn.takeIf { it.isNotBlank() }
            "ar_ibn_kathir" -> ayah.tafsirIbnKathir.takeIf { it.isNotBlank() }
            "ar_sadi" -> ayah.tafsirSadi.takeIf { it.isNotBlank() }
            else -> null
        }
    }

    val sabab = remember(ayah.surahNumber, ayah.ayahNumber) {
        AsbabAlNuzulCatalog.findFor(ayah.surahNumber, ayah.ayahNumber)
    }
    val lexiconWords = remember(ayah.textUthmani) {
        AsbabAlNuzulCatalog.extractWordsFromAyah(ayah.textUthmani)
    }
    val prevAyah = remember(allSurahAyahs, ayah.ayahNumber) {
        allSurahAyahs.firstOrNull { it.ayahNumber == ayah.ayahNumber - 1 }
    }
    val nextAyah = remember(allSurahAyahs, ayah.ayahNumber) {
        allSurahAyahs.firstOrNull { it.ayahNumber == ayah.ayahNumber + 1 }
    }

    // Load cached tafsir immediately when user switches tab or edition
    LaunchedEffect(selectedTab, selectedEditionId, cachedMap) {
        if (selectedTab == 1) {
            tafsirError = null
            val cached = cachedMap[selectedEditionId]
            if (cached != null) {
                activeOnlineTafsir = cached
            } else if (localEmbeddedText != null) {
                val ed = TafsirStudyClient.byId(selectedEditionId)
                activeOnlineTafsir = TafsirCacheEntity(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    tafsirId = ed.id,
                    tafsirName = if (appLang == AppLanguage.AR) ed.nameAr else "${ed.nameAr} — ${ed.nameFr}",
                    author = ed.localizedAuthor(appLang),
                    language = ed.language,
                    text = localEmbeddedText,
                    source = pickLang(
                        appLang,
                        "مخبأ محليًا في التطبيق",
                        "Cache local embarqué (${ayah.source})",
                        "Bundled local cache (${ayah.source})",
                        "Caché local integrada (${ayah.source})"
                    ),
                    license = ed.localizedLicense(appLang),
                    referenceLabel = if (appLang == AppLanguage.AR) "${ed.nameAr} · $refDigits"
                    else "${ed.nameFr} · ${pickLang(appLang, "القرآن", "Coran", "Quran", "Corán")} $refDigits",
                )
            } else {
                activeOnlineTafsir = null
            }
        }
    }

    val tabs = listOf(
        pickLang(appLang, "الآية", "Verset", "Verse", "Aleya"),
        pickLang(appLang, "التفسير", "Tafsir", "Tafsir", "Tafsir"),
        pickLang(appLang, "أسباب النزول", "Révélation", "Revelation", "Revelación"),
        pickLang(appLang, "السياق", "Contexte", "Context", "Contexto"),
        pickLang(appLang, "الفوائد", "Enseignements", "Lessons", "Enseñanzas"),
        pickLang(appLang, "المفردات", "Vocabulaire", "Vocabulary", "Vocabulario"),
        pickLang(appLang, "علوم السورة", "Sciences de la sourate", "Surah Sciences", "Ciencias de la sura"),
    )

    fun triggerFetchTafsir(force: Boolean) {
        scope.launch {
            isLoadingTafsir = true
            tafsirError = null
            viewModel.fetchOrLoadTafsir(ayah.surahNumber, ayah.ayahNumber, selectedEditionId, forceRefresh = force)
                .onSuccess { entry ->
                    activeOnlineTafsir = entry
                    val authDisp = TafsirStudyClient.byId(entry.tafsirId).localizedAuthor(appLang)
                    viewModel.showMessage(
                        pickLang(
                            appLang,
                            "تم حفظ التفسير دون اتصال ($authDisp).",
                            "Tafsir mis en cache hors ligne (${entry.author}).",
                            "Tafsir cached offline (${entry.author}).",
                            "Tafsir guardado sin conexión (${entry.author})."
                        )
                    )
                }
                .onFailure { err ->
                    tafsirError = err.localizedMessage ?: pickLang(
                        appLang,
                        "الشبكة غير متاحة. تحقق من اتصالك.",
                        "Réseau indisponible. Vérifiez votre connexion.",
                        "Network unavailable. Check your connection.",
                        "Sin conexión de red. Verifica tu conexión."
                    )
                }
            isLoadingTafsir = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (appLang == AppLanguage.AR) "سورة ${surah.nameArabic} ($refDigits)"
                        else "${surah.nameArabic} · ${surah.nameLatin} ($refDigits)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val revLabel = if (surah.revelationType == "meccan") {
                        pickLang(appLang, "مكية", "Mecquoise", "Meccan", "Mequí")
                    } else {
                        pickLang(appLang, "مدنية", "Médinoise", "Medinan", "Mediní")
                    }
                    val pDisp = formatLocalizedDigits(ayah.page.toString(), arabicDigits)
                    val jDisp = formatLocalizedDigits(ayah.juz.toString(), arabicDigits)
                    val hDisp = formatLocalizedDigits(ayah.hizb.toString(), arabicDigits)
                    Text(
                        text = pickLang(
                            appLang,
                            "صفحة $pDisp · جزء $jDisp · حزب $hDisp · $revLabel",
                            "Page $pDisp · Juz $jDisp · Hizb $hDisp · $revLabel",
                            "Page $pDisp · Juz $jDisp · Hizb $hDisp · $revLabel",
                            "Página $pDisp · Yuz $jDisp · Hizb $hDisp · $revLabel"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ProvenancePill(
                    text = if (cachedMap.isNotEmpty() || localEmbeddedText != null) {
                        pickLang(appLang, "متاح دون اتصال", "Hors ligne OK", "Offline ready", "Sin conexión")
                    } else {
                        pickLang(appLang, "عند الطلب", "À la demande", "On demand", "Bajo demanda")
                    }
                )
            }

            Spacer(Modifier.height(8.dp))

            // Quick Action Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    QuickSheetChip(Icons.Filled.PlayArrow, pickLang(appLang, "استماع", "Écouter", "Listen", "Escuchar")) {
                        viewModel.audio.playAyahQueue(ayah.surahNumber, ayah.ayahNumber, surah.ayahCount, settings.activeReciterId)
                    }
                }
                item {
                    QuickSheetChip(Icons.Filled.ContentCopy, pickLang(appLang, "نسخ", "Copier", "Copy", "Copiar")) {
                        val trPart = buildString {
                            if (revealTranslationsInSheet && settings.showTranslationFr && ayah.translationFr.isNotBlank()) append("\n\n${ayah.translationFr}")
                            if (revealTranslationsInSheet && settings.showTranslationEn && ayah.translationEn.isNotBlank()) append("\n\n${ayah.translationEn}")
                        }
                        val refName = if (appLang == AppLanguage.AR) "سورة ${surah.nameArabic}" else surah.nameLatin
                        val copyStr = if (appLang == AppLanguage.AR) "${ayah.textUthmani}$trPart\n— $refName $refDigits" else "${ayah.textUthmani}$trPart\n— $refName $refDigits (${ayah.source})"
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(if (appLang == AppLanguage.AR) "آية كريمة" else "Quran Ayah", copyStr))
                        viewModel.showMessage(pickLang(appLang, "تم نسخ الآية والمرجع.", "Verset et référence copiés.", "Verse and reference copied.", "Aleya y referencia copiadas."))
                    }
                }
                item {
                    QuickSheetChip(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        if (isBookmarked) pickLang(appLang, "محفوظة ✓", "Favori ✓", "Saved ✓", "Guardada ✓")
                        else pickLang(appLang, "حفظ", "Favori", "Bookmark", "Guardar")
                    ) {
                        val bmLabel = if (appLang == AppLanguage.AR) "سورة ${surah.nameArabic} $refDigits" else "${surah.nameLatin} $refDigits"
                        viewModel.toggleBookmark(ayah.surahNumber, ayah.ayahNumber, bmLabel, isBookmarked)
                    }
                }
                item {
                    QuickSheetChip(Icons.Filled.EditNote, pickLang(appLang, "ملاحظة", "Note", "Note", "Nota")) {
                        onAddNote()
                    }
                }
                item {
                    QuickSheetChip(Icons.Filled.Share, pickLang(appLang, "مشاركة", "Partager", "Share", "Compartir")) {
                        val trPart = buildString {
                            if (revealTranslationsInSheet && settings.showTranslationFr && ayah.translationFr.isNotBlank()) append("\n\n${ayah.translationFr}")
                            if (revealTranslationsInSheet && settings.showTranslationEn && ayah.translationEn.isNotBlank()) append("\n\n${ayah.translationEn}")
                        }
                        val refName = when (appLang) {
                            AppLanguage.AR -> "سورة ${surah.nameArabic}"
                            AppLanguage.ES -> "Corán ${surah.nameLatin}"
                            AppLanguage.EN -> "Quran ${surah.nameLatin}"
                            AppLanguage.FR -> "Coran ${surah.nameLatin}"
                        }
                        val shareStr = "${ayah.textUthmani}$trPart\n— $refName $refDigits"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareStr)
                        }
                        context.startActivity(Intent.createChooser(intent, pickLang(appLang, "مشاركة الآية", "Partager ce verset", "Share verse", "Compartir aleya")))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // 6 Tabs
            PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("ayah_study_tab_$idx")
                    )
                }
            }

            // Tab Body
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp, max = 430.dp)
            ) {
                when (selectedTab) {
                    // 0. الآية — Verset
                    0 -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        ArabicQuranText(text = ayah.textUthmani, ayahNumber = ayah.ayahNumber, tajwidEnabled = settings.tajwidColorsEnabled)
                                    }
                                    HorizontalDivider()
                                    if (ayah.translationFr.isNotBlank() || ayah.translationEn.isNotBlank()) {
                                        FilterChip(
                                            selected = revealTranslationsInSheet,
                                            onClick = { revealTranslationsInSheet = !revealTranslationsInSheet },
                                            label = {
                                                Text(
                                                    if (revealTranslationsInSheet) pickLang(appLang, "إخفاء الترجمات", "Masquer les traductions", "Hide translations", "Ocultar traducciones")
                                                    else pickLang(appLang, "عرض الترجمات", "Afficher les traductions", "Show translations", "Mostrar traducciones")
                                                )
                                            },
                                            modifier = Modifier.testTag("ayah_sheet_toggle_translations")
                                        )
                                    }
                                    if (revealTranslationsInSheet) {
                                        if (ayah.translationFr.isNotBlank()) {
                                            val frPref = pickLang(appLang, "الفرنسية:", "FR ·", "FR ·", "FR ·")
                                            Text("$frPref ${ayah.translationFr}", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        if (ayah.translationEn.isNotBlank()) {
                                            val enPref = pickLang(appLang, "الإنجليزية:", "EN ·", "EN ·", "EN ·")
                                            Text("$enPref ${ayah.translationEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text(
                                        pickLang(
                                            appLang,
                                            "نص قرآني محمي · المصدر: مجمع الملك فهد لطباعة المصحف الشريف",
                                            "Texte protégé · Source : ${ayah.source} (${ayah.edition})",
                                            "Protected text · Source: ${ayah.source} (${ayah.edition})",
                                            "Texto protegido · Fuente: ${ayah.source} (${ayah.edition})"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // 1. التفسير — Tafsir (Screenshot 1 pill selector with status icons)
                    1 -> {
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(TafsirStudyClient.editions, key = { it.id }) { ed ->
                                    val isCached = cachedMap.containsKey(ed.id) || (ed.id == "ar_muyassar" && ayah.tafsirMuyassar.isNotBlank()) || (ed.id == "ar_jalalayn" && ayah.tafsirJalalayn.isNotBlank())
                                    val isSelected = selectedEditionId == ed.id
                                    val chipLabel = if (appLang == AppLanguage.AR) ed.nameAr else ed.nameFr.substringAfter("Tafsir ").substringAfter("al-")
                                    val activeBlue = MadinahMushafColors.TooltipBlue
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (isSelected) activeBlue else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) activeBlue else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable { selectedEditionId = ed.id }
                                            .testTag("tafsir_chip_${ed.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = chipLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                            Icon(
                                                imageVector = if (isCached) Icons.Filled.CheckCircle else Icons.Outlined.CloudDownload,
                                                contentDescription = null,
                                                tint = when {
                                                    isSelected && isCached -> Color.White
                                                    isSelected -> Color.White.copy(alpha = 0.85f)
                                                    isCached -> Color(0xFFD3A13B)
                                                    else -> activeBlue
                                                },
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            // Ayah marker header matching Screenshot 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MadinahAyahRosette(
                                    numberText = formatLocalizedDigits(ayah.ayahNumber.toString(), arabicDigits),
                                    highlighted = true,
                                    darkInk = false,
                                    sizeDp = 28.dp
                                )
                                Text(
                                    text = ayah.textUthmani.take(90) + if (ayah.textUthmani.length > 90) "…" else "",
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            val ed = TafsirStudyClient.byId(selectedEditionId)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(ed.nameAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    if (appLang != AppLanguage.AR) {
                                        Text("${ed.nameFr} · ${ed.author}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        Text(ed.localizedLicense(appLang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        Text(ed.localizedAuthor(appLang), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        Text(ed.localizedLicense(appLang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    HorizontalDivider()

                                    if (isLoadingTafsir) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            Text(pickLang(appLang, "جاري التحميل من المصدر المعتمد...", "Chargement depuis la source officielle...", "Loading from official source...", "Cargando desde fuente oficial..."), style = MaterialTheme.typography.bodySmall)
                                        }
                                    } else if (activeOnlineTafsir != null) {
                                        val t = activeOnlineTafsir ?: return@Column
                                        if (t.language == "ar") {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                ArabicQuranText(text = t.text, fontSizeOverrideSp = 19f)
                                            }
                                        } else {
                                            Text(t.text, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            pickLang(
                                                appLang,
                                                "المرجع: ${ed.nameAr} · سورة ${surah.nameArabic} $refDigits",
                                                "Référence : ${t.referenceLabel} · Source : ${t.source}",
                                                "Reference: ${t.referenceLabel} · Source: ${t.source}",
                                                "Referencia: ${t.referenceLabel} · Fuente: ${t.source}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        OutlinedButton(
                                            onClick = { triggerFetchTafsir(force = true) },
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(pickLang(appLang, "تحديث / حفظ دون اتصال", "Actualiser / enregistrer hors ligne", "Refresh / cache offline", "Actualizar / guardar sin conexión"))
                                        }
                                    } else {
                                        val errText = tafsirError
                                        if (errText != null) {
                                            Text(errText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                        } else {
                                            Text(
                                                pickLang(
                                                    appLang,
                                                    "هذا التفسير غير محفوظ محليًا للآية $refDigits بعد. حمّله الآن ليُحفظ دون اتصال.",
                                                    "Ce tafsir n'est pas encore en cache local pour $refDigits. Chargez-le à la demande (il sera sauvegardé hors ligne).",
                                                    "This tafsir is not yet cached for $refDigits. Fetch it to store offline.",
                                                    "Este tafsir aún no está guardado para $refDigits. Descárgalo para usarlo sin conexión."
                                                ),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Button(
                                            onClick = { triggerFetchTafsir(force = false) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("fetch_tafsir_btn")
                                        ) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(pickLang(appLang, "تحميل وحفظ دون اتصال", "Charger & mettre en cache hors ligne", "Fetch & cache offline", "Descargar y guardar"))
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            FilterChip(
                                selected = compareTafsirEnabled,
                                onClick = { compareTafsirEnabled = !compareTafsirEnabled },
                                label = {
                                    Text(
                                        if (compareTafsirEnabled) pickLang(appLang, "إخفاء المقارنة", "Masquer la comparaison", "Hide comparison", "Ocultar comparación")
                                        else pickLang(appLang, "مقارنة مع تفسير ثانٍ", "Comparer avec un 2ᵉ tafsir", "Compare with a 2nd tafsir", "Comparar con un 2.º tafsir")
                                    )
                                },
                                modifier = Modifier.testTag("tafsir_compare_toggle")
                            )
                        }
                        if (compareTafsirEnabled) {
                            item {
                                val secOptions = TafsirStudyClient.editions.filter { it.id != selectedEditionId }
                                val effectiveSecId = if (secondaryEditionId == selectedEditionId) secOptions.first().id else secondaryEditionId
                                val secEd = TafsirStudyClient.byId(effectiveSecId)
                                val secEmbedded = when (effectiveSecId) {
                                    "ar_muyassar" -> ayah.tafsirMuyassar.takeIf { it.isNotBlank() }
                                    "ar_jalalayn" -> ayah.tafsirJalalayn.takeIf { it.isNotBlank() }
                                    "ar_ibn_kathir" -> ayah.tafsirIbnKathir.takeIf { it.isNotBlank() }
                                    "ar_sadi" -> ayah.tafsirSadi.takeIf { it.isNotBlank() }
                                    else -> null
                                }
                                val secCached = cachedMap[effectiveSecId]
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        secOptions.forEach { ed ->
                                            val hasLocal = cachedMap.containsKey(ed.id) ||
                                                (ed.id == "ar_muyassar" && ayah.tafsirMuyassar.isNotBlank()) ||
                                                (ed.id == "ar_jalalayn" && ayah.tafsirJalalayn.isNotBlank())
                                            FilterChip(
                                                selected = effectiveSecId == ed.id,
                                                onClick = { secondaryEditionId = ed.id },
                                                label = {
                                                    val short = if (appLang == AppLanguage.AR) ed.nameAr else ed.nameFr.substringAfter("Tafsir ").substringAfter("al-")
                                                    Text(if (hasLocal) "$short ✓" else short, maxLines = 1)
                                                }
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            val ord2 = formatLocalizedDigits("2", arabicDigits)
                                            Text(
                                                pickLang(appLang, "التفسير الثاني · ${secEd.nameAr}", "2ᵉ tafsir · ${secEd.nameAr}", "2nd tafsir · ${secEd.nameAr}", "$ord2.º tafsir · ${secEd.nameAr}"),
                                                fontFamily = AmiriFontFamily,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            if (appLang != AppLanguage.AR) {
                                                Text("${secEd.nameFr} · ${secEd.author}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                            }
                                            HorizontalDivider()
                                            val displayText = secCached?.text ?: secEmbedded
                                            if (isLoadingSecondaryTafsir) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                    Text(pickLang(appLang, "جاري تحميل التفسير الثاني...", "Chargement du 2ᵉ tafsir...", "Loading 2nd tafsir...", "Cargando 2.º tafsir..."), style = MaterialTheme.typography.bodySmall)
                                                }
                                            } else if (displayText != null) {
                                                if (secEd.language == "ar") {
                                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                        ArabicQuranText(text = displayText, fontSizeOverrideSp = 18f)
                                                    }
                                                } else {
                                                    Text(displayText, style = MaterialTheme.typography.bodyMedium)
                                                }
                                                Text(
                                                    pickLang(
                                                        appLang,
                                                        "المصدر: ${secEd.localizedAuthor(appLang)}",
                                                        "Source : ${secCached?.source ?: "Cache local embarqué"} · ${secEd.author}",
                                                        "Source: ${secCached?.source ?: "Bundled cache"} · ${secEd.author}",
                                                        "Fuente: ${secCached?.source ?: "Caché local"} · ${secEd.author}"
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            } else {
                                                OutlinedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            isLoadingSecondaryTafsir = true
                                                            viewModel.fetchOrLoadTafsir(ayah.surahNumber, ayah.ayahNumber, effectiveSecId, forceRefresh = false)
                                                                .onSuccess {
                                                                    viewModel.showMessage(
                                                                        pickLang(appLang, "تم حفظ التفسير الثاني دون اتصال.", "2ᵉ tafsir mis en cache hors ligne.", "2nd tafsir cached offline.", "2.º tafsir guardado sin conexión.")
                                                                    )
                                                                }
                                                                .onFailure {
                                                                    viewModel.showMessage(
                                                                        it.localizedMessage ?: pickLang(appLang, "تعذر التحميل.", "Échec du chargement.", "Failed to load.", "Error al cargar.")
                                                                    )
                                                                }
                                                            isLoadingSecondaryTafsir = false
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(pickLang(appLang, "تحميل التفسير الثاني", "Charger ce 2ᵉ tafsir", "Load 2nd tafsir", "Cargar 2.º tafsir"))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. أسباب النزول — Circonstances de révélation (NO FABRICATION)
                    2 -> {
                        item {
                            if (sabab == null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProvenancePill(text = pickLang(appLang, "قاعدة عدم الاختلاق", "Règle anti-invention", "No-fabrication rule", "Regla de rigor"))
                                        Text(
                                            AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_AR,
                                            fontFamily = AmiriFontFamily,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        when (appLang) {
                                            AppLanguage.FR -> Text(AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_FR, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            AppLanguage.EN -> Text(AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_EN, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            AppLanguage.ES -> Text(AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_ES, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            AppLanguage.AR -> Unit
                                        }
                                        val tab2 = formatLocalizedDigits("2", arabicDigits)
                                        val tab4 = formatLocalizedDigits("4", arabicDigits)
                                        Text(
                                            pickLang(
                                                appLang,
                                                "ليست لكل آية سبب نزول خاص منقول. يمكنك مراجعة التفسير (التبويب $tab2) أو السياق (التبويب $tab4).",
                                                "Toutes les aleyas (versets) n'ont pas nécessairement une cause de révélation particulière rapportée. Vous pouvez consulter le Tafsir (onglet $tab2) ou le Contexte (onglet $tab4).",
                                                "Not every ayah has a specific reported occasion of revelation. Check Tafsir (tab $tab2) or Context (tab $tab4).",
                                                "No toda aleya tiene una causa de revelación específica. Revisa Tafsir (pestaña $tab2) o Contexto (pestaña $tab4)."
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ProvenancePill(text = sabab.tag.label(lang))
                                        Text(sabab.titleAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        if (appLang != AppLanguage.AR) {
                                            Text(sabab.titleFr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            ArabicQuranText(text = sabab.arabicNarrative, fontSizeOverrideSp = 18f)
                                        }
                                        when (appLang) {
                                            AppLanguage.FR -> {
                                                HorizontalDivider()
                                                Text(sabab.summaryFr, style = MaterialTheme.typography.bodyMedium)
                                            }
                                            AppLanguage.EN, AppLanguage.ES -> {
                                                HorizontalDivider()
                                                Text(sabab.summaryEn, style = MaterialTheme.typography.bodyMedium)
                                            }
                                            AppLanguage.AR -> Unit
                                        }
                                        Text(
                                            pickLang(
                                                appLang,
                                                "الأشخاص المذكورون: ${sabab.localizedFigures(appLang)}",
                                                "Personnes impliquées : ${sabab.figuresInvolved}",
                                                "Figures involved: ${sabab.figuresInvolved}",
                                                "Personas involucradas: ${sabab.figuresInvolved}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            pickLang(
                                                appLang,
                                                "درجة التوثيق: ${sabab.localizedAuthenticity(appLang)}",
                                                "Authenticité : ${sabab.authenticityNote}",
                                                "Authenticity: ${sabab.localizedAuthenticity(appLang)}",
                                                "Autenticidad: ${sabab.localizedAuthenticity(appLang)}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            pickLang(
                                                appLang,
                                                "المرجع: ${formatLocalizedDigits(sabab.localizedReference(appLang), arabicDigits)}",
                                                "Référence : ${sabab.reference}",
                                                "Reference: ${sabab.reference}",
                                                "Referencia: ${sabab.reference}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. السياق — Contexte immédiat
                    3 -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        pickLang(appLang, "موضع الآية في سورة ${surah.nameArabic}", "Place dans la sourate ${surah.nameLatin}", "Position in Surah ${surah.nameLatin}", "Posición en la sura ${surah.nameLatin}"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val revLabel = if (surah.revelationType == "meccan") {
                                        pickLang(appLang, "مكية", "mecquoise", "Meccan", "Mequí")
                                    } else {
                                        pickLang(appLang, "مدنية", "médinoise", "Medinan", "Mediní")
                                    }
                                    val ayN = formatLocalizedDigits(ayah.ayahNumber.toString(), arabicDigits)
                                    val ayTot = formatLocalizedDigits(surah.ayahCount.toString(), arabicDigits)
                                    val pD = formatLocalizedDigits(ayah.page.toString(), arabicDigits)
                                    val jD = formatLocalizedDigits(ayah.juz.toString(), arabicDigits)
                                    Text(
                                        pickLang(
                                            appLang,
                                            "الآية $ayN من $ayTot · $revLabel · صفحة $pD · جزء $jD",
                                            "Verset $ayN sur $ayTot · Révélation $revLabel · Page $pD · Juz $jD",
                                            "Verse $ayN of $ayTot · $revLabel · Page $pD · Juz $jD",
                                            "Aleya $ayN de $ayTot · $revLabel · Página $pD · Yuz $jD"
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (appLang != AppLanguage.AR) {
                                        Text(
                                            pickLang(appLang, "", "Sens du titre de la sourate : ${surah.meaningFr}", "Surah title meaning: ${surah.meaningEn}", "Significado del nombre: ${surah.meaningEn}"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        prevAyah?.let { prev ->
                            val prevRef = formatLocalizedDigits("${prev.surahNumber}:${prev.ayahNumber}", arabicDigits)
                            item {
                                ContextAyahCard(
                                    pickLang(appLang, "الآية السابقة ($prevRef)", "Verset précédent ($prevRef)", "Previous verse ($prevRef)", "Aleya anterior ($prevRef)"),
                                    prev,
                                    showTranslation = revealTranslationsInSheet,
                                    lang = appLang
                                )
                            }
                        }
                        item {
                            ContextAyahCard(
                                pickLang(appLang, "الآية الحالية ($refDigits)", "Verset actuel ($refDigits)", "Current verse ($refDigits)", "Aleya actual ($refDigits)"),
                                ayah,
                                highlighted = true,
                                showTranslation = revealTranslationsInSheet,
                                lang = appLang
                            )
                        }
                        nextAyah?.let { next ->
                            val nextRef = formatLocalizedDigits("${next.surahNumber}:${next.ayahNumber}", arabicDigits)
                            item {
                                ContextAyahCard(
                                    pickLang(appLang, "الآية التالية ($nextRef)", "Verset suivant ($nextRef)", "Next verse ($nextRef)", "Aleya siguiente ($nextRef)"),
                                    next,
                                    showTranslation = revealTranslationsInSheet,
                                    lang = appLang
                                )
                            }
                        }
                    }

                    // 4. الفوائد — Enseignements & Assistant IA documentaire
                    4 -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProvenancePill(text = pickLang(appLang, "فصل واضح: أقوال العلماء والمساعد الذكي", "Distinction stricte : Savants vs IA", "Strict split: Scholars vs AI", "Distinción: Eruditos vs IA"))
                                    val tab2 = formatLocalizedDigits("2", arabicDigits)
                                    Text(
                                        pickLang(
                                            appLang,
                                            "تُفهم الفوائد الإيمانية والتربوية في ضوء التفاسير المعتمدة (التبويب $tab2). لا ينسب التطبيق أبدًا صياغة المساعد الذكي إلى عالم بعينه.",
                                            "Les enseignements spirituels, moraux et juridiques ci-dessous doivent être lus à la lumière des tafsirs classiques (onglet $tab2). L'application n'attribue jamais de synthèse pédagogique ou générée par IA à un savant.",
                                            "Spiritual and moral lessons should be read in light of classical tafsirs (tab $tab2). AI summaries are never attributed to a scholar.",
                                            "Las enseñanzas espirituales deben leerse a la luz de los tafsires clásicos (pestaña $tab2). Nunca se atribuyen resúmenes de IA a un erudito."
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (ayah.tafsirMuyassar.isNotBlank()) {
                                        Text(
                                            pickLang(appLang, "مقتطف موثق (التفسير الميسر):", "Extrait vérifié (At-Tafsir al-Muyassar) :", "Verified excerpt (At-Tafsir al-Muyassar):", "Extracto verificado (At-Tafsir al-Muyassar):"),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            ArabicQuranText(text = ayah.tafsirMuyassar, fontSizeOverrideSp = 17f)
                                        }
                                    }
                                    HorizontalDivider()
                                    Text(
                                        pickLang(appLang, "تعمّق مع المساعد الموثق (الفقيه):", "Approfondir avec l'assistant documentaire :", "Explore further with the assistant:", "Profundizar con el asistente:"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        pickLang(
                                            appLang,
                                            "اطرح سؤالًا تكميليًا للفقيه المهيأ في الإعدادات. سيميز بين المصادر المعتمدة وتلخيصه دون اختلاق أسباب نزول.",
                                            "Posez une question complémentaire à l'IA configurée dans Paramètres. L'assistant distinguera les sources classiques citées de sa propre synthèse et n'inventera aucune cause de révélation.",
                                            "Ask a follow-up question to the configured assistant. It distinguishes classical sources from its own summary and never invents revelation causes.",
                                            "Haz una pregunta al asistente. Distingue las fuentes clásicas de su resumen y nunca inventa causas de revelación."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            val tafsirCtx = activeOnlineTafsir?.let {
                                                val edAuth = TafsirStudyClient.byId(it.tafsirId).localizedAuthor(appLang)
                                                if (appLang == AppLanguage.AR) "التفسير ($edAuth): ${it.text.take(600)}"
                                                else "Tafsir ($edAuth): ${it.text.take(600)}"
                                            }
                                                ?: ayah.tafsirMuyassar.takeIf { it.isNotBlank() }?.let { "الميسر: ${it.take(600)}" }
                                                ?: ""
                                            val prompt = pickLang(
                                                appLang,
                                                "اشرح لي الآية ${ayah.surahNumber}:${ayah.ayahNumber} من سورة ${surah.nameArabic}: « ${ayah.textUthmani} ». $tafsirCtx. اعتمد فقط على المصادر الموثوقة وميّز بين التفسير المأثور وتلخيصك دون اختلاق أسباب نزول.",
                                                "Explique-moi le verset ${surah.nameLatin} (${ayah.surahNumber}:${ayah.ayahNumber}) : « ${ayah.textUthmani} » (FR : ${ayah.translationFr}). $tafsirCtx. Cite uniquement les sources classiques sûres, distingue clairement le tafsir des savants de ta synthèse, et n'invente aucune circonstance de révélation.",
                                                "Explain Surah ${surah.nameLatin} (${ayah.surahNumber}:${ayah.ayahNumber}): \"${ayah.textUthmani}\" (${ayah.translationEn}). $tafsirCtx. Cite only reliable classical sources, separate scholar tafsir from your summary, and never invent revelation causes.",
                                                "Explica la sura ${surah.nameLatin} (${ayah.surahNumber}:${ayah.ayahNumber}): \"${ayah.textUthmani}\" (${ayah.translationEn}). $tafsirCtx. Cita solo fuentes clásicas fiables y nunca inventes causas de revelación."
                                            )
                                            onExplainWithAi(prompt)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("ayah_explain_ai_btn")
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(pickLang(appLang, "اشرح لي هذه الآية (الفقيه)", "Explique-moi ce verset (IA documentaire)", "Explain this verse (AI)", "Explícame esta aleya (IA)"))
                                    }
                                }
                            }
                        }
                    }

                    // 5. المفردات — Vocabulaire vérifié
                    5 -> {
                        if (lexiconWords.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            pickLang(
                                                appLang,
                                                "لا توجد مفردات من هذه الآية في المعجم المحلي الموثّق بعد.",
                                                "Aucun terme de ce verset ne figure encore dans le lexique local vérifié.",
                                                "No words from this verse are in the verified local lexicon yet.",
                                                "Aún no hay palabras de esta aleya en el léxico local verificado."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            pickLang(
                                                appLang,
                                                "تفاديًا لأي خطأ في الجذور أو المعاني، تُعرض هنا فقط المفردات الموثقة في المعجم المدمج.",
                                                "Pour éviter toute racine ou définition erronée, seuls les termes vérifiés du lexique embarqué sont affichés ici.",
                                                "To avoid inaccurate roots or definitions, only verified bundled entries are displayed here.",
                                                "Para evitar raíces o definiciones inexactas, solo se muestran términos verificados."
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(lexiconWords, key = { it.arabicWord }) { w ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(w.arabicWord, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            ProvenancePill(text = pickLang(appLang, "الجذر: ${w.root}", "Racine : ${w.root}", "Root: ${w.root}", "Raíz: ${w.root}"))
                                        }
                                        if (appLang != AppLanguage.AR) {
                                            Text(
                                                if (appLang == AppLanguage.EN || appLang == AppLanguage.ES) "${w.transliteration} — ${w.meaningEn}"
                                                else "${w.transliteration} — ${w.meaningFr}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (appLang == AppLanguage.FR) {
                                                Text(w.contextNoteFr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. علوم السورة — Surah Sciences (Screenshot 3: 4 sub-tabs)
                    6 -> {
                        val science = SurahSciencesCatalog.forSurah(surah.number)
                        val subTabs = listOf(
                            pickLang(appLang, "أسماء السورة", "Noms", "Names", "Nombres"),
                            pickLang(appLang, "نزول السورة", "Révélation", "Revelation", "Revelación"),
                            pickLang(appLang, "مقاصد السورة", "Objectifs", "Objectives", "Objetivos"),
                            pickLang(appLang, "فضائل السورة", "Vertus", "Virtues", "Virtudes"),
                        )
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(subTabs.size) { idx ->
                                    val active = selectedScienceSubTab == idx
                                    FilterChip(
                                        selected = active,
                                        onClick = { selectedScienceSubTab = idx },
                                        label = { Text(subTabs[idx], maxLines = 1) },
                                        modifier = Modifier.testTag("surah_science_subtab_$idx")
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.8.dp, MadinahMushafColors.OliveMid.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (appLang == AppLanguage.AR) "سورة ${surah.nameArabic}"
                                        else "${surah.nameLatin} · ${surah.nameArabic}",
                                        fontFamily = AmiriFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MadinahMushafColors.OliveDark
                                    )
                                    HorizontalDivider()
                                    when (selectedScienceSubTab) {
                                        0 -> {
                                            Text(
                                                pickLang(appLang, "أسماؤها التوقيفية:", "Noms authentifiés (Tawqîfî) :", "Authenticated names (Tawqifi):", "Nombres autenticados (Tawqifi):"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(science.namesTawqifi(appLang), style = MaterialTheme.typography.bodyLarge)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                pickLang(appLang, "أسماؤها الاجتهادية:", "Noms descriptifs (Ijtihâdî) :", "Scholarly descriptive names:", "Nombres descriptivos clásicos:"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(science.namesIjtihadi(appLang), style = MaterialTheme.typography.bodyMedium)
                                        }
                                        1 -> {
                                            Text(
                                                pickLang(appLang, "نزول السورة:", "Circonstances de révélation :", "Revelation context:", "Contexto de revelación:"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(science.revelation(appLang), style = MaterialTheme.typography.bodyLarge)
                                        }
                                        2 -> {
                                            Text(
                                                pickLang(appLang, "مقاصد السورة:", "Finalités et thèmes majeurs :", "Core objectives & themes:", "Objetivos y temas principales:"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(science.objectives(appLang), style = MaterialTheme.typography.bodyLarge)
                                        }
                                        else -> {
                                            Text(
                                                pickLang(appLang, "فضائل السورة:", "Vertus authentifiées :", "Authenticated virtues:", "Virtudes autenticadas:"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(science.virtues(appLang), style = MaterialTheme.typography.bodyLarge)
                                        }
                                    }
                                    HorizontalDivider()
                                    Text(
                                        text = pickLang(
                                            appLang,
                                            "المصادر: ${science.sources(appLang)}",
                                            "Sources : ${science.sources(appLang)}",
                                            "Sources: ${science.sources(appLang)}",
                                            "Fuentes: ${science.sources(appLang)}",
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Olive-emerald bottom footer bar inspired by Screenshot 3 (Listen | Close)
            Surface(
                color = MadinahMushafColors.OliveDark,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable {
                                viewModel.audio.playAyahQueue(ayah.surahNumber, ayah.ayahNumber, surah.ayahCount, settings.activeReciterId)
                            }
                            .testTag("ayah_sheet_footer_listen"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(appLang, "استماع", "Écouter", "Listen", "Escuchar"), color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { onDismiss() }
                            .testTag("ayah_sheet_footer_close"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(pickLang(appLang, "إغلاق", "Fermer", "Close", "Cerrar"), color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSheetChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ContextAyahCard(
    label: String,
    ayah: AyahEntity,
    highlighted: Boolean = false,
    showTranslation: Boolean = false,
    lang: AppLanguage = AppLanguage.AR,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (highlighted) 1.2.dp else 0.5.dp, if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ArabicQuranText(text = ayah.textUthmani, fontSizeOverrideSp = 18f)
            }
            if (showTranslation) {
                val tr = if (lang == AppLanguage.EN || lang == AppLanguage.ES) ayah.translationEn else ayah.translationFr
                if (tr.isNotBlank()) {
                    Text(tr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
