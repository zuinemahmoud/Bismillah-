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
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.AsbabAlNuzulCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TafsirCacheEntity
import com.example.data.preferences.UserSettings
import com.example.data.remote.TafsirStudyClient
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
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
    onAddNote: () -> Unit,
    onExplainWithAi: (questionPrompt: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val lang = settings.language.code

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedEditionId by remember { mutableStateOf("ar_muyassar") }
    var compareTafsirEnabled by remember { mutableStateOf(false) }
    var secondaryEditionId by remember { mutableStateOf("ar_jalalayn") }
    var isLoadingTafsir by remember { mutableStateOf(false) }
    var isLoadingSecondaryTafsir by remember { mutableStateOf(false) }
    var tafsirError by remember { mutableStateOf<String?>(null) }
    var activeOnlineTafsir by remember { mutableStateOf<TafsirCacheEntity?>(null) }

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
                    tafsirName = "${ed.nameAr} — ${ed.nameFr}",
                    author = ed.author,
                    language = ed.language,
                    text = localEmbeddedText,
                    source = "Cache local embarqué (${ayah.source})",
                    license = ed.licenseNote,
                    referenceLabel = "${ed.nameFr} · Coran ${ayah.surahNumber}:${ayah.ayahNumber}",
                )
            } else {
                activeOnlineTafsir = null
            }
        }
    }

    val tabs = listOf(
        if (lang == "ar") "الآية" else "الآية · Verset",
        if (lang == "ar") "التفسير" else "التفسير · Tafsir",
        if (lang == "ar") "أسباب النزول" else "Révélation",
        if (lang == "ar") "السياق" else "Contexte",
        if (lang == "ar") "الفوائد" else "Enseignements",
        if (lang == "ar") "المفردات" else "Vocabulaire",
    )

    fun triggerFetchTafsir(force: Boolean) {
        scope.launch {
            isLoadingTafsir = true
            tafsirError = null
            viewModel.fetchOrLoadTafsir(ayah.surahNumber, ayah.ayahNumber, selectedEditionId, forceRefresh = force)
                .onSuccess { entry ->
                    activeOnlineTafsir = entry
                    viewModel.showMessage("Tafsir mis en cache hors ligne (${entry.author}).")
                }
                .onFailure { err ->
                    tafsirError = err.localizedMessage ?: "Réseau indisponible. Vérifiez votre connexion."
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
                        text = "${surah.nameArabic} · ${surah.nameLatin} (${ayah.surahNumber}:${ayah.ayahNumber})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Page ${ayah.page} · Juz ${ayah.juz} · Hizb ${ayah.hizb} · ${if (surah.revelationType == "meccan") "Mecquoise" else "Médinoise"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ProvenancePill(text = if (cachedMap.isNotEmpty() || localEmbeddedText != null) "Hors ligne OK" else "À la demande")
            }

            Spacer(Modifier.height(8.dp))

            // Quick Action Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    QuickSheetChip(Icons.Filled.PlayArrow, "Écouter") {
                        viewModel.audio.playAyahQueue(ayah.surahNumber, ayah.ayahNumber, surah.ayahCount, settings.activeReciterId)
                    }
                }
                item {
                    QuickSheetChip(Icons.Filled.ContentCopy, "Copier") {
                        val copyStr = "${ayah.textUthmani}\n\n${ayah.translationFr}\n— ${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber} (${ayah.source})"
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Quran Ayah", copyStr))
                        viewModel.showMessage("Verset et référence copiés.")
                    }
                }
                item {
                    QuickSheetChip(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        if (isBookmarked) "Favori ✓" else "Favori"
                    ) {
                        viewModel.toggleBookmark(ayah.surahNumber, ayah.ayahNumber, "${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}", isBookmarked)
                    }
                }
                item {
                    QuickSheetChip(Icons.Filled.EditNote, "Note") {
                        onAddNote()
                    }
                }
                item {
                    QuickSheetChip(Icons.Filled.Share, "Partager") {
                        val shareStr = "${ayah.textUthmani}\n\n${ayah.translationFr}\n— Coran ${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareStr)
                        }
                        context.startActivity(Intent.createChooser(intent, "Partager ce verset"))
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
                                    if (ayah.translationFr.isNotBlank()) {
                                        Text("FR · ${ayah.translationFr}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (ayah.translationEn.isNotBlank()) {
                                        Text("EN · ${ayah.translationEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "Texte protégé · Source : ${ayah.source} (${ayah.edition})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // 1. التفسير — Tafsir (On-demand & cached offline)
                    1 -> {
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TafsirStudyClient.editions.forEach { ed ->
                                    val isCached = cachedMap.containsKey(ed.id) || (ed.id == "ar_muyassar" && ayah.tafsirMuyassar.isNotBlank()) || (ed.id == "ar_jalalayn" && ayah.tafsirJalalayn.isNotBlank())
                                    FilterChip(
                                        selected = selectedEditionId == ed.id,
                                        onClick = { selectedEditionId = ed.id },
                                        label = {
                                            Text(
                                                if (isCached) "${ed.nameFr.substringAfter("Tafsir ").substringAfter("al-")} ✓" else ed.nameFr.substringAfter("Tafsir ").substringAfter("al-"),
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("tafsir_chip_${ed.id}")
                                    )
                                }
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
                                    Text("${ed.nameFr} · ${ed.author}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Text(ed.licenseNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    HorizontalDivider()

                                    if (isLoadingTafsir) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            Text("Chargement depuis la source officielle...", style = MaterialTheme.typography.bodySmall)
                                        }
                                    } else if (activeOnlineTafsir != null) {
                                        val t = activeOnlineTafsir!!
                                        if (t.language == "ar") {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                ArabicQuranText(text = t.text, fontSizeOverrideSp = 19f)
                                            }
                                        } else {
                                            Text(t.text, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "Référence : ${t.referenceLabel} · Source : ${t.source}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        OutlinedButton(
                                            onClick = { triggerFetchTafsir(force = true) },
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Actualiser / enregistrer hors ligne")
                                        }
                                    } else {
                                        if (tafsirError != null) {
                                            Text(tafsirError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                        } else {
                                            Text(
                                                "Ce tafsir n'est pas encore en cache local pour ${ayah.surahNumber}:${ayah.ayahNumber}. Chargez-le à la demande (il sera sauvegardé hors ligne).",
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
                                            Text("Charger & mettre en cache hors ligne")
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            FilterChip(
                                selected = compareTafsirEnabled,
                                onClick = { compareTafsirEnabled = !compareTafsirEnabled },
                                label = { Text(if (compareTafsirEnabled) "Masquer la comparaison" else "Comparer avec un 2ᵉ tafsir") },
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
                                                    val short = ed.nameFr.substringAfter("Tafsir ").substringAfter("al-")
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
                                            Text("2ᵉ tafsir · ${secEd.nameAr}", fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                            Text("${secEd.nameFr} · ${secEd.author}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                            HorizontalDivider()
                                            val displayText = secCached?.text ?: secEmbedded
                                            if (isLoadingSecondaryTafsir) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                    Text("Chargement du 2ᵉ tafsir...", style = MaterialTheme.typography.bodySmall)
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
                                                    "Source : ${secCached?.source ?: "Cache local embarqué"} · ${secEd.author}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            } else {
                                                OutlinedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            isLoadingSecondaryTafsir = true
                                                            viewModel.fetchOrLoadTafsir(ayah.surahNumber, ayah.ayahNumber, effectiveSecId, forceRefresh = false)
                                                                .onSuccess { viewModel.showMessage("2ᵉ tafsir mis en cache hors ligne.") }
                                                                .onFailure { viewModel.showMessage(it.localizedMessage ?: "Échec du chargement.") }
                                                            isLoadingSecondaryTafsir = false
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Charger ce 2ᵉ tafsir")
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
                                        ProvenancePill(text = "Règle anti-invention")
                                        Text(
                                            AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_AR,
                                            fontFamily = AmiriFontFamily,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_FR,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_EN,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Toutes les آيات n'ont pas nécessairement une cause de révélation particulière rapportée. Vous pouvez consulter le Tafsir (onglet 2) ou le Contexte (onglet 4).",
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
                                        Text(sabab.titleFr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            ArabicQuranText(text = sabab.arabicNarrative, fontSizeOverrideSp = 18f)
                                        }
                                        HorizontalDivider()
                                        Text(sabab.summaryFr, style = MaterialTheme.typography.bodyMedium)
                                        Text(sabab.summaryEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Personnes impliquées : ${sabab.figuresInvolved}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                        Text("Authenticité : ${sabab.authenticityNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text("Référence : ${sabab.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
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
                                    Text("Place dans la sourate ${surah.nameLatin}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Verset ${ayah.ayahNumber} sur ${surah.ayahCount} · Révélation ${if (surah.revelationType == "meccan") "mecquoise" else "médinoise"} · Page ${ayah.page} · Juz ${ayah.juz}", style = MaterialTheme.typography.bodySmall)
                                    Text("Sens du titre de la sourate : ${surah.meaningFr} (${surah.meaningEn})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        prevAyah?.let { prev ->
                            item {
                                ContextAyahCard("Verset précédent (${prev.surahNumber}:${prev.ayahNumber})", prev)
                            }
                        }
                        item {
                            ContextAyahCard("Verset actuel (${ayah.surahNumber}:${ayah.ayahNumber})", ayah, highlighted = true)
                        }
                        nextAyah?.let { next ->
                            item {
                                ContextAyahCard("Verset suivant (${next.surahNumber}:${next.ayahNumber})", next)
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
                                    ProvenancePill(text = "Distinction stricte : Savants vs IA")
                                    Text(
                                        "Les enseignements spirituels, moraux et juridiques ci-dessous doivent être lus à la lumière des tafsirs classiques (onglet 2). L'application n'attribue jamais de synthèse pédagogique ou générée par IA à un savant.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (ayah.tafsirMuyassar.isNotBlank()) {
                                        Text("Extrait vérifié (At-Tafsir al-Muyassar) :", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            ArabicQuranText(text = ayah.tafsirMuyassar, fontSizeOverrideSp = 17f)
                                        }
                                    }
                                    HorizontalDivider()
                                    Text("Approfondir avec l'assistant documentaire :", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Posez une question complémentaire à l'IA configurée dans Paramètres. L'assistant distinguera les sources classiques citées de sa propre synthèse et n'inventera aucune cause de révélation.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            val tafsirCtx = activeOnlineTafsir?.let { "Tafsir disponible (${it.author}) : ${it.text.take(600)}" }
                                                ?: ayah.tafsirMuyassar.takeIf { it.isNotBlank() }?.let { "Al-Muyassar : ${it.take(600)}" }
                                                ?: "Aucun tafsir détaillé encore mis en cache."
                                            val prompt = "Explique-moi le verset ${surah.nameLatin} (${ayah.surahNumber}:${ayah.ayahNumber}) : « ${ayah.textUthmani} » (FR : ${ayah.translationFr}). $tafsirCtx. Cite uniquement les sources classiques sûres, distingue clairement le tafsir des savants de ta synthèse, et n'invente aucune circonstance de révélation."
                                            onExplainWithAi(prompt)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("ayah_explain_ai_btn")
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Explique-moi ce verset (IA documentaire)")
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
                                            "Aucun terme de ce verset ne figure encore dans le lexique local vérifié.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "Pour éviter toute racine ou définition erronée, seuls les termes vérifiés du lexique embarqué sont affichés ici.",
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
                                            ProvenancePill(text = "Racine : ${w.root}")
                                        }
                                        Text("${w.transliteration} — ${w.meaningFr}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(w.meaningEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(w.contextNoteFr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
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
private fun ContextAyahCard(label: String, ayah: AyahEntity, highlighted: Boolean = false) {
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
            if (ayah.translationFr.isNotBlank()) {
                Text(ayah.translationFr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
