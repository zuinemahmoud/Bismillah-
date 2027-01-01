package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.BattleStatisticRange
import com.example.data.catalog.CompanionProfile
import com.example.data.catalog.EditorialTag
import com.example.data.catalog.EncyclopediaCompanionsData
import com.example.data.catalog.EncyclopediaHistoryData
import com.example.data.catalog.EncyclopediaProphetsData
import com.example.data.catalog.HistoricalBattleEvent
import com.example.data.catalog.HistoryTimelineEvent
import com.example.data.catalog.ProphetProfile
import com.example.data.catalog.ProviderStatus
import com.example.data.catalog.SourceCoverageStatus
import com.example.data.catalog.SourceLicenseRegistry
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.catalog.WorldHeritageCatalog
import com.example.data.catalog.WorldHeritageRegion
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import java.util.Calendar

private sealed interface SelectedEncyclopediaItem {
    data class Prophet(val p: ProphetProfile) : SelectedEncyclopediaItem
    data class Companion(val c: CompanionProfile) : SelectedEncyclopediaItem
    data class History(val h: HistoryTimelineEvent) : SelectedEncyclopediaItem
    data class Battle(val b: HistoricalBattleEvent) : SelectedEncyclopediaItem
    data class Heritage(val r: WorldHeritageRegion) : SelectedEncyclopediaItem
}

private fun localizeCountNote(note: String, lang: AppLanguage, arabicDigits: Boolean): String {
    val numMatch = Regex("(\\d+)").find(note)?.groupValues?.getOrNull(1)
    val base = when (lang) {
        AppLanguage.AR -> if (numMatch != null) "ذُكر $numMatch مرة" else "ذُكر في القرآن الكريم"
        AppLanguage.FR -> note
        AppLanguage.EN -> note
        AppLanguage.ES -> if (numMatch != null) "$numMatch menciones" else note
    }
    return formatLocalizedDigits(base, arabicDigits)
}

private fun localizeCoordinates(coord: String, lang: AppLanguage, arabicDigits: Boolean): String {
    if (lang != AppLanguage.AR) return formatLocalizedDigits(coord, arabicDigits)
    val localized = coord
        .replace(" N", " ش")
        .replace(" S", " ج")
        .replace(" E", " ق")
        .replace(" W", " غ")
        .replace(Regex("[A-Za-z]+"), "")
        .trim()
    return formatLocalizedDigits(localized, arabicDigits)
}

private fun localizeClassicalSources(raw: String, lang: AppLanguage, arabicDigits: Boolean): String {
    if (lang != AppLanguage.AR) return formatLocalizedDigits(raw, arabicDigits)
    val replaced = raw
        .replace("Sahih Al-Bukhari", "صحيح البخاري", ignoreCase = true)
        .replace("Sahih Muslim", "صحيح مسلم", ignoreCase = true)
        .replace("Muslim", "صحيح مسلم", ignoreCase = true)
        .replace("Tafsir Ibn Kathir", "تفسير ابن كثير", ignoreCase = true)
        .replace("Sîra Ibn Hisham", "سيرة ابن هشام", ignoreCase = true)
        .replace("Ibn Hisham", "ابن هشام", ignoreCase = true)
        .replace("Al-Baladhuri", "البلاذري", ignoreCase = true)
        .replace("Tarikh at-Tabari", "تاريخ الطبري", ignoreCase = true)
        .replace("At-Tabari", "الطبري", ignoreCase = true)
        .replace("Al-Isabah fi Tamyiz as-Sahabah", "الإصابة في تمييز الصحابة", ignoreCase = true)
        .replace("Usdu al-Ghabah", "أسد الغابة", ignoreCase = true)
        .replace("Al-Bidayah wa an-Nihayah", "البداية والنهاية", ignoreCase = true)
        .replace("Siyar A'lam an-Nubala", "سير أعلام النبلاء", ignoreCase = true)
        .replace("Sunan", "السنن", ignoreCase = true)
        .replace("Coran", "القرآن الكريم", ignoreCase = true)
        .replace("Quran", "القرآن الكريم", ignoreCase = true)
        .replace("Al-Anfal", "الأنفال", ignoreCase = true)
        .replace("Al-Ahzab", "الأحزاب", ignoreCase = true)
        .replace("Al-Fath", "الفتح", ignoreCase = true)
        .replace("chiffres traditionnels", "تقديرات تاريخية كلاسيكية", ignoreCase = true)
        .replace("Estimations historiens modernes", "تقديرات المؤرخين", ignoreCase = true)
        .replace("pas de recensement direct", "دون إحصاء مباشر", ignoreCase = true)
        .replace(Regex("\\([^)]*[A-Za-z][^)]*\\)"), "")
        .replace(Regex("[A-Za-z]+"), "")
        .replace(Regex("\\s{2,}"), " ")
        .trim(' ', ';', '؛', ',', '.', '/')
    val finalText = if (replaced.isBlank()) "المصادر التاريخية والتفسير المعتمد" else replaced
    return formatLocalizedDigits(finalText, arabicDigits)
}

private fun localizeSideName(name: String, lang: AppLanguage): String {
    if (lang != AppLanguage.AR) return name
    return when {
        name.contains("Médine", ignoreCase = true) || name.contains("Madinah", ignoreCase = true) -> "المدينة"
        name.contains("Quraych", ignoreCase = true) || name.contains("Quraysh", ignoreCase = true) -> "قريش"
        name.contains("Coalis", ignoreCase = true) -> "الأحزاب"
        name.contains("Califat", ignoreCase = true) -> "الخلافة الراشدة"
        name.contains("Byzance", ignoreCase = true) -> "الروم البيزنطيون"
        else -> "الطرف المشارك"
    }
}

private fun localizeCollectionForAr(collection: String): String = when {
    collection.contains("Bukhari", ignoreCase = true) -> "صحيح البخاري"
    collection.contains("Muslim", ignoreCase = true) -> "صحيح مسلم"
    collection.contains("Tirmidhi", ignoreCase = true) -> "جامع الترمذي"
    collection.contains("Dawud", ignoreCase = true) -> "سنن أبي داود"
    collection.contains("Nasa", ignoreCase = true) -> "سنن النسائي"
    collection.contains("Majah", ignoreCase = true) -> "سنن ابن ماجه"
    collection.contains("Muwatta", ignoreCase = true) -> "موطأ مالك"
    else -> "مصادر السنة المعتمدة"
}

private fun localizeGradingForAr(grading: String): String = when {
    grading.contains("Sahih", ignoreCase = true) || grading.contains("Muttafaq", ignoreCase = true) -> "صحيح"
    grading.contains("Hasan", ignoreCase = true) -> "حسن"
    else -> "موثّق"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EncyclopediaScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenQuranRef: (surah: Int, ayah: Int) -> Unit,
    onExplainWithAi: (label: String, excerpt: String, question: String) -> Unit = { _, _, _ -> },
    initialTab: Int = 0,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val favorites by viewModel.encyclopediaFavorites.collectAsStateWithLifecycle()
    val favIds = remember(favorites) { favorites.map { it.itemId }.toSet() }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var search by remember { mutableStateOf("") }
    var parallelTrilingual by remember { mutableStateOf(false) }
    var kidsMode by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf("all") }
    var selectedContinent by remember { mutableStateOf("all") }
    var selectedItem by remember { mutableStateOf<SelectedEncyclopediaItem?>(null) }
    var showUniversalSheet by remember { mutableStateOf(false) }

    val appLang = settings.language
    val lang = appLang.code
    val arabicDigits = settings.useArabicIndicNumerals
    val prophetCount = 25.formatLocalized(arabicDigits)
    val regionCount = WorldHeritageCatalog.regions.size.formatLocalized(arabicDigits)
    val tabs = listOf(
        pickLang(appLang, "الصحابة والصحابيات", "Compagnons", "Companions", "Compañeros"),
        pickLang(appLang, "الأنبياء ($prophetCount)", "Prophètes ($prophetCount)", "Prophets ($prophetCount)", "Profetas ($prophetCount)"),
        pickLang(appLang, "تاريخ الإسلام", "Histoire", "History", "Historia"),
        pickLang(appLang, "المعارك والأحداث", "Batailles & Événements", "Battles & Events", "Batallas y Eventos"),
        pickLang(appLang, "التراث الإسلامي ($regionCount)", "Patrimoine mondial ($regionCount)", "World Heritage ($regionCount)", "Patrimonio mundial ($regionCount)"),
    )

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val storyOfTheDay = remember(dayOfYear) {
        EncyclopediaProphetsData.all25QuranicProphets[dayOfYear % EncyclopediaProphetsData.all25QuranicProphets.size]
    }

    val filteredCompanions = remember(search, kidsMode) {
        EncyclopediaCompanionsData.profiles.filter { c ->
            (!kidsMode || c.isKidsFriendly) && (
                search.isBlank() ||
                    c.nameAr.contains(search) ||
                    c.nameFr.contains(search, true) ||
                    c.nameEn.contains(search, true) ||
                    c.transliteration.contains(search, true) ||
                    c.majorEvents.any { it.contains(search, true) }
                )
        }
    }
    val filteredProphets = remember(search, kidsMode) {
        EncyclopediaProphetsData.all25QuranicProphets.filter { p ->
            (!kidsMode || p.isKidsFriendly) && (
                search.isBlank() ||
                    p.nameAr.contains(search) ||
                    p.nameFr.contains(search, true) ||
                    p.nameEn.contains(search, true) ||
                    p.transliteration.contains(search, true)
                )
        }
    }
    val filteredHistory = remember(search, selectedPeriod) {
        EncyclopediaHistoryData.timelineEvents.filter { ev ->
            (selectedPeriod == "all" || ev.periodId == selectedPeriod) && (
                search.isBlank() ||
                    ev.title.ar.contains(search) || ev.title.fr.contains(search, true) || ev.title.en.contains(search, true) ||
                    ev.keyFigures.contains(search, true)
                )
        }
    }
    val filteredBattles = remember(search) {
        EncyclopediaHistoryData.battlesAndEvents.filter { b ->
            search.isBlank() ||
                b.name.ar.contains(search) || b.name.fr.contains(search, true) || b.name.en.contains(search, true) ||
                b.location.ar.contains(search) || b.location.fr.contains(search, true) || b.location.en.contains(search, true)
        }
    }
    val filteredHeritage = remember(search, selectedContinent) {
        WorldHeritageCatalog.regions.filter { r ->
            (selectedContinent == "all" || r.continentGroup == selectedContinent) && (
                search.isBlank() ||
                    r.name.ar.contains(search) || r.name.fr.contains(search, true) ||
                    r.name.en.contains(search, true) || r.name.es.contains(search, true) ||
                    r.scholarlyCenters.ar.contains(search) || r.scholarlyCenters.fr.contains(search, true) ||
                    r.scholarlyCenters.en.contains(search, true) ||
                    r.notableScholarsAndWorks.ar.contains(search) || r.notableScholarsAndWorks.fr.contains(search, true) ||
                    r.notableScholarsAndWorks.en.contains(search, true)
                )
        }
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_bg_arch_courtyard,
        darkAlpha = 0.24f,
    ) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("encyclopedia_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(appLang, "رجوع", "Retour", "Back", "Volver"))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    pickLang(appLang, "موسوعة الإسلام", "Encyclopédie de l'Islam", "Encyclopedia of Islam", "Enciclopedia del Islam"),
                    fontFamily = if (appLang == AppLanguage.AR) com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily() else null,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (appLang != AppLanguage.AR) {
                    Text(
                        pickLang(appLang, "", "موسوعة الإسلام · Arabe en priorité", "Islamic Encyclopedia", "Enciclopedia islámica"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = { parallelTrilingual = !parallelTrilingual }, modifier = Modifier.testTag("encyclopedia_trilingual_toggle")) {
                Icon(
                    Icons.Filled.Translate,
                    contentDescription = pickLang(appLang, "عرض الترجمات", "Affichage parallèle des traductions", "Parallel translations", "Traducciones paralelas"),
                    tint = if (parallelTrilingual) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { kidsMode = !kidsMode }, modifier = Modifier.testTag("encyclopedia_kids_toggle")) {
                Icon(
                    Icons.Filled.ChildCare,
                    contentDescription = pickLang(appLang, "مسار الأطفال والمبتدئين", "Parcours enfants & débutants", "Kids & beginner mode", "Modo niños y principiantes"),
                    tint = if (kidsMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { showUniversalSheet = true }, modifier = Modifier.testTag("encyclopedia_universal_library_btn")) {
                Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = pickLang(appLang, "البحث والمكتبة الشاملة", "Grande Bibliothèque : Recherche, Parcours & Licences", "Universal Library & Licenses", "Biblioteca universal y licencias"),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = {
                Text(
                    pickLang(
                        appLang,
                        "ابحث في الصحابة والأنبياء والتاريخ...",
                        "Rechercher (arabe, français ou anglais)...",
                        "Search (Arabic, French, or English)...",
                        "Buscar (árabe, español, inglés)..."
                    )
                )
            },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("encyclopedia_search_input")
        )

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, lbl ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(lbl, maxLines = 1) },
                    modifier = Modifier.testTag("encyclopedia_tab_$idx")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedItem = SelectedEncyclopediaItem.Prophet(storyOfTheDay)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                pickLang(appLang, "قصة اليوم", "Histoire du jour", "Story of the day", "Historia del día"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            if (appLang == AppLanguage.AR) storyOfTheDay.nameAr
                            else "${storyOfTheDay.nameAr} — ${if (appLang == AppLanguage.FR) storyOfTheDay.nameFr else storyOfTheDay.nameEn}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            formatLocalizedDigits(storyOfTheDay.lessons.get(lang), arabicDigits),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Text(
                            formatLocalizedDigits(EncyclopediaCompanionsData.extensibleNote.get(lang), arabicDigits),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filteredCompanions, key = { it.id }) { comp ->
                        val isFav = favIds.contains("companion_${comp.id}")
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedItem = SelectedEncyclopediaItem.Companion(comp)
                                viewModel.recordEncyclopediaProgress("companion_${comp.id}", "companion", 0)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(comp.nameAr, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        if (appLang != AppLanguage.AR || parallelTrilingual) {
                                            Text(
                                                if (parallelTrilingual) "${comp.nameFr} · ${comp.nameEn}"
                                                else if (appLang == AppLanguage.FR) comp.nameFr else comp.nameEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            formatLocalizedDigits(comp.eraLabel.get(lang), arabicDigits),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        val favTitle = if (appLang == AppLanguage.AR) comp.nameAr else comp.nameFr
                                        viewModel.toggleEncyclopediaFavorite("companion_${comp.id}", "companion", favTitle)
                                    }) {
                                        Icon(
                                            if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = pickLang(appLang, "مفضلة", "Favori", "Favorite", "Favorito")
                                        )
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProvenancePill(text = comp.primaryTag.label(lang))
                                    if (comp.isFemale) {
                                        ProvenancePill(text = pickLang(appLang, "الصحابيات", "Compagne", "Female Companion", "Compañera"))
                                    }
                                    if (comp.transmittedHadiths.isNotEmpty()) {
                                        val cnt = comp.transmittedHadiths.size.formatLocalized(arabicDigits)
                                        ProvenancePill(
                                            text = pickLang(appLang, "$cnt حديثاً", "$cnt hadith(s)", "$cnt hadith(s)", "$cnt hadices")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Text(
                            formatLocalizedDigits(EncyclopediaProphetsData.traditionalNotInQuran25Note.get(lang), arabicDigits),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filteredProphets, key = { it.id }) { prophet ->
                        val isFav = favIds.contains("prophet_${prophet.id}")
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedItem = SelectedEncyclopediaItem.Prophet(prophet)
                                viewModel.recordEncyclopediaProgress("prophet_${prophet.id}", "prophet", 0)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${prophet.orderNumber.formatLocalized(arabicDigits)}.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.width(34.dp)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(prophet.nameAr, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    if (appLang != AppLanguage.AR || parallelTrilingual) {
                                        Text(
                                            if (parallelTrilingual) "${prophet.nameFr} · ${prophet.nameEn}"
                                            else if (appLang == AppLanguage.FR) prophet.nameFr else prophet.nameEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        "${localizeCountNote(prophet.mentionedCountNote, appLang, arabicDigits)} · ${EditorialTag.CORAN.label(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    val favTitle = if (appLang == AppLanguage.AR) prophet.nameAr else prophet.nameFr
                                    viewModel.toggleEncyclopediaFavorite("prophet_${prophet.id}", "prophet", favTitle)
                                }) {
                                    Icon(
                                        if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = pickLang(appLang, "مفضلة", "Favori", "Favorite", "Favorito")
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(EncyclopediaHistoryData.periodLabels, key = { it.first }) { (pid, title) ->
                                FilterChip(
                                    selected = selectedPeriod == pid,
                                    onClick = { selectedPeriod = pid },
                                    label = { Text(formatLocalizedDigits(title.get(lang), arabicDigits)) }
                                )
                            }
                        }
                    }
                    items(filteredHistory, key = { it.id }) { ev ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { selectedItem = SelectedEncyclopediaItem.History(ev) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                ProvenancePill(text = formatLocalizedDigits(ev.dateLabel.get(lang), arabicDigits))
                                Text(ev.title.ar, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                if (appLang != AppLanguage.AR || parallelTrilingual) {
                                    Text(
                                        if (parallelTrilingual) "${ev.title.fr} · ${ev.title.en}" else ev.title.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    formatLocalizedDigits(ev.summary.get(lang), arabicDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${ev.tag.label(lang)} · ${localizeClassicalSources(ev.sources, appLang, arabicDigits)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        Text(
                            pickLang(
                                appLang,
                                "منهج تاريخي علمي: الأرقام التقديرية تُذكر بنطاقات أو بصيغة غير محدد بدقة.",
                                "Approche historique et pédagogique : les chiffres incertains sont indiqués sous forme de fourchettes estimées ou « inconnu / non établi ».",
                                "Historical educational approach: uncertain figures are shown as estimated ranges or 'unknown / unestablished'.",
                                "Enfoque histórico educativo: las cifras inciertas se muestran como rangos estimados o 'desconocido / no establecido'."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filteredBattles, key = { it.id }) { b ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { selectedItem = SelectedEncyclopediaItem.Battle(b) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.name.ar, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        if (appLang != AppLanguage.AR || parallelTrilingual) {
                                            Text(
                                                if (parallelTrilingual) "${b.name.fr} · ${b.name.en}" else b.name.get(lang),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    ProvenancePill(
                                        text = if (b.eventType == "treaty") {
                                            pickLang(appLang, "صلح ومعاهدة", "Traité de paix", "Peace treaty", "Tratado de paz")
                                        } else {
                                            formatLocalizedDigits(b.dateLabel.get(lang), arabicDigits)
                                        }
                                    )
                                }
                                Text(
                                    "${b.location.get(lang)} (${localizeCoordinates(b.coordinatesNote, appLang, arabicDigits)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    formatLocalizedDigits(b.overview.get(lang), arabicDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                b.statistics?.let { stats -> BattleForcesChart(stats = stats, appLang = appLang, arabicDigits = arabicDigits) }
                            }
                        }
                    }
                }
                4 -> {
                    item {
                        Text(
                            pickLang(
                                appLang,
                                "التراث الإسلامي العالمي عبر ٢٠ إقليماً ببنية موحّدة ودون تفضيل بلد على آخر، مع التصريح بوضوح عندما تكون المصادر الأولية جزئية.",
                                "Patrimoine islamique mondial à travers 20 régions selon la même structure, sans pays privilégié, avec mention transparente lorsque les sources locales restent partielles.",
                                "World Islamic Heritage across 20 regions with identical structure and zero regional bias, transparently flagging where local primary archives remain partial.",
                                "Patrimonio islámico mundial en 20 regiones con estructura idéntica y sin sesgo nacional, indicando con transparencia cuando las fuentes locales son parciales."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WorldHeritageCatalog.continentFilters, key = { it.first }) { (cid, label) ->
                                FilterChip(
                                    selected = selectedContinent == cid,
                                    onClick = { selectedContinent = cid },
                                    label = { Text(formatLocalizedDigits(label.get(appLang), arabicDigits)) },
                                    modifier = Modifier.testTag("heritage_filter_$cid")
                                )
                            }
                        }
                    }
                    items(filteredHeritage, key = { it.id }) { region ->
                        val isFav = favIds.contains("heritage_${region.id}")
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedItem = SelectedEncyclopediaItem.Heritage(region)
                                    viewModel.recordEncyclopediaProgress("heritage_${region.id}", "heritage", 0)
                                }
                                .testTag("heritage_card_${region.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            region.name.ar,
                                            fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (appLang != AppLanguage.AR || parallelTrilingual) {
                                            Text(
                                                if (parallelTrilingual) "${region.name.fr} · ${region.name.en}"
                                                else region.name.get(appLang),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    IconButton(onClick = {
                                        viewModel.toggleEncyclopediaFavorite("heritage_${region.id}", "heritage", region.name.get(appLang))
                                    }) {
                                        Icon(
                                            if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = pickLang(appLang, "مفضلة", "Favori", "Favorite", "Favorito")
                                        )
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProvenancePill(text = region.sourceCoverageStatus.label(appLang))
                                }
                                Text(
                                    formatLocalizedDigits(region.historicalAnchor.get(appLang), arabicDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    pickLang(
                                        appLang,
                                        "المراكز العلمية: ${formatLocalizedDigits(region.scholarlyCenters.ar, arabicDigits)}",
                                        "Centres : ${formatLocalizedDigits(region.scholarlyCenters.fr, arabicDigits)}",
                                        "Centers: ${formatLocalizedDigits(region.scholarlyCenters.en, arabicDigits)}",
                                        "Centros: ${formatLocalizedDigits(region.scholarlyCenters.es, arabicDigits)}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        ModalBottomSheet(onDismissRequest = { selectedItem = null }) {
            EncyclopediaDetailSheet(
                item = item,
                appLang = appLang,
                arabicDigits = arabicDigits,
                parallelTrilingual = parallelTrilingual,
                onOpenQuranRef = { s, a ->
                    selectedItem = null
                    onOpenQuranRef(s, a)
                },
                onExplainWithAi = { label, excerpt, q ->
                    selectedItem = null
                    onExplainWithAi(label, excerpt, q)
                }
            )
        }
    }

    if (showUniversalSheet) {
        UniversalLibrarySheet(
            appLang = appLang,
            arabicDigits = arabicDigits,
            onOpenQuranRef = onOpenQuranRef,
            onDismiss = { showUniversalSheet = false }
        )
    }
    }
}

@Composable
private fun BattleForcesChart(stats: BattleStatisticRange, appLang: AppLanguage, arabicDigits: Boolean) {
    val maxVal = listOfNotNull(stats.sideAMax, stats.sideBMax).maxOrNull()?.coerceAtLeast(1) ?: 1
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stats.label.get(appLang.code), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "${localizeSideName(stats.sideAName, appLang)}: ${formatLocalizedDigits(stats.sideADisplay, arabicDigits)}",
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                "${localizeSideName(stats.sideBName, appLang)}: ${formatLocalizedDigits(stats.sideBDisplay, arabicDigits)}",
                style = MaterialTheme.typography.labelSmall
            )
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            val h = size.height / 2f - 2.dp.toPx()
            val wA = ((stats.sideAMax ?: 0).toFloat() / maxVal) * size.width
            val wB = ((stats.sideBMax ?: 0).toFloat() / maxVal) * size.width
            drawRect(color = trackColor, size = Size(size.width, h))
            drawRect(color = primaryColor, size = Size(wA, h))
            drawRect(color = trackColor, topLeft = Offset(0f, h + 4.dp.toPx()), size = Size(size.width, h))
            drawRect(color = secondaryColor, topLeft = Offset(0f, h + 4.dp.toPx()), size = Size(wB, h))
        }
        Text(
            localizeClassicalSources(stats.sourceNote, appLang, arabicDigits),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EncyclopediaDetailSheet(
    item: SelectedEncyclopediaItem,
    appLang: AppLanguage,
    arabicDigits: Boolean,
    parallelTrilingual: Boolean,
    onOpenQuranRef: (Int, Int) -> Unit,
    onExplainWithAi: (String, String, String) -> Unit,
) {
    val lang = appLang.code
    val showSecondary = appLang != AppLanguage.AR || parallelTrilingual
    val deepAiLabel = pickLang(appLang, "تعمّق مع الفقيه الذكي", "Approfondir avec Al-Faqih", "Explore deeper with Al-Faqih", "Profundizar con Al-Faqih")

    LazyColumn(
        contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (item) {
            is SelectedEncyclopediaItem.Prophet -> {
                val p = item.p
                item {
                    Text(p.nameAr, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    val mentionStr = localizeCountNote(p.mentionedCountNote, appLang, arabicDigits)
                    if (showSecondary) {
                        Text("${p.nameFr} · ${p.nameEn} ($mentionStr)", style = MaterialTheme.typography.titleSmall)
                    } else {
                        Text(mentionStr, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                items(p.sections) { sec ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sec.title.get(lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                ProvenancePill(text = sec.tag.label(lang))
                            }
                            Text(formatLocalizedDigits(sec.body.ar, arabicDigits), fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            if (showSecondary) {
                                if (appLang == AppLanguage.FR || parallelTrilingual) {
                                    Text(formatLocalizedDigits(sec.body.fr, arabicDigits), style = MaterialTheme.typography.bodySmall)
                                }
                                if (appLang == AppLanguage.EN || appLang == AppLanguage.ES || parallelTrilingual) {
                                    Text(formatLocalizedDigits(sec.body.en, arabicDigits), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        pickLang(appLang, "المراجع القرآنية:", "Références coraniques :", "Quranic references:", "Referencias coránicas:"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        p.quranRefs.forEach { r ->
                            OutlinedButton(onClick = { onOpenQuranRef(r.surah, r.ayah) }) {
                                val refNum = formatLocalizedDigits(r.label, arabicDigits)
                                Text(pickLang(appLang, "سورة · $refNum", "Coran $refNum", "Quran $refNum", "Corán $refNum"))
                            }
                        }
                    }
                    val src = localizeClassicalSources(p.sources, appLang, arabicDigits)
                    Text(
                        pickLang(appLang, "المصادر: $src", "Sources : $src", "Sources: $src", "Fuentes: $src"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                if (appLang == AppLanguage.AR) "نبي الله ${p.nameAr}" else "Prophète ${p.nameFr} (${p.nameAr})",
                                "${p.mission.get(lang)} | ${p.lessons.get(lang)} | $src",
                                pickLang(
                                    appLang,
                                    "اذكر أهم الدروس والآيات القرآنية المتعلقة بنبي الله ${p.nameAr} مع التمييز بين النص الثابت والتفسير.",
                                    "Présente les enseignements principaux et les références coraniques concernant ${p.nameFr} en distinguant les textes des commentaires.",
                                    "Present the main lessons and Quranic references about Prophet ${p.nameEn}, distinguishing scripture from commentary.",
                                    "Presenta las enseñanzas principales y referencias coránicas sobre el profeta ${p.nameEn}."
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(deepAiLabel)
                    }
                }
            }
            is SelectedEncyclopediaItem.Companion -> {
                val c = item.c
                item {
                    Text(c.nameAr, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (showSecondary) {
                        Text("${c.nameFr} · ${c.nameEn}", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(formatLocalizedDigits(c.birthDeathNote.get(lang), arabicDigits), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatLocalizedDigits(c.tribeAndOrigin.get(lang), arabicDigits), style = MaterialTheme.typography.bodySmall)
                    val convVal = formatLocalizedDigits(c.conversionSummary.get(lang), arabicDigits)
                    Text(pickLang(appLang, "الإسلام: $convVal", "Conversion : $convVal", "Conversion: $convVal", "Conversión: $convVal"), style = MaterialTheme.typography.bodySmall)
                    val relVal = formatLocalizedDigits(c.relationToProphet.get(lang), arabicDigits)
                    Text(pickLang(appLang, "الصلة بالنبي ﷺ: $relVal", "Lien avec le Prophète ﷺ : $relVal", "Relation to the Prophet ﷺ: $relVal", "Relación con el Profeta ﷺ: $relVal"), style = MaterialTheme.typography.bodySmall)
                }
                items(c.sections) { sec ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(sec.title.get(lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(formatLocalizedDigits(sec.body.ar, arabicDigits), fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            if (showSecondary) {
                                if (appLang == AppLanguage.FR || parallelTrilingual) {
                                    Text(formatLocalizedDigits(sec.body.fr, arabicDigits), style = MaterialTheme.typography.bodySmall)
                                }
                                if (appLang == AppLanguage.EN || appLang == AppLanguage.ES || parallelTrilingual) {
                                    Text(formatLocalizedDigits(sec.body.en, arabicDigits), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                if (c.transmittedHadiths.isNotEmpty()) {
                    item {
                        Text(
                            pickLang(appLang, "الأحاديث المروية (مراجع موثّقة):", "Hadiths rapportés (références vérifiées) :", "Narrated Hadiths (verified references):", "Hadices narrados (referencias verificadas):"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(c.transmittedHadiths) { h ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(h.arabicText, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                                if (showSecondary) {
                                    if (appLang == AppLanguage.FR || parallelTrilingual) {
                                        Text(h.translationFr, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (appLang == AppLanguage.EN || appLang == AppLanguage.ES || parallelTrilingual) {
                                        Text(h.translationEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                val col = if (appLang == AppLanguage.AR) localizeCollectionForAr(h.collection) else h.collection
                                val grd = if (appLang == AppLanguage.AR) localizeGradingForAr(h.grading) else h.grading
                                val num = formatLocalizedDigits(h.number, arabicDigits)
                                Text(
                                    pickLang(appLang, "$col · رقم $num · $grd", "$col n°$num · $grd", "$col #$num · $grd", "$col n.º $num · $grd"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
                item {
                    val src = localizeClassicalSources(c.sources, appLang, arabicDigits)
                    Text(
                        pickLang(appLang, "المصادر: $src", "Sources : $src", "Sources: $src", "Fuentes: $src"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                if (appLang == AppLanguage.AR) c.nameAr else "Compagnon ${c.nameFr} (${c.nameAr})",
                                "${c.conversionSummary.get(lang)} | ${c.relationToProphet.get(lang)} | $src",
                                pickLang(
                                    appLang,
                                    "بيّن سيرة ${c.nameAr} ودوره في خدمة الإسلام وفق المصادر المعتمدة.",
                                    "Explique le rôle et les repères historiques vérifiés de ${c.nameFr}.",
                                    "Explain the role and verified historical milestones of ${c.nameEn}.",
                                    "Explica el papel y los hitos históricos verificados de ${c.nameEn}."
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(deepAiLabel)
                    }
                }
            }
            is SelectedEncyclopediaItem.History -> {
                val h = item.h
                item {
                    ProvenancePill(text = formatLocalizedDigits(h.dateLabel.get(lang), arabicDigits))
                    Text(h.title.ar, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    if (showSecondary) {
                        Text(if (parallelTrilingual) "${h.title.fr} · ${h.title.en}" else h.title.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(formatLocalizedDigits(h.summary.ar, arabicDigits), fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.bodyMedium)
                    if (showSecondary) {
                        Text(formatLocalizedDigits(h.summary.get(lang), arabicDigits), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (appLang != AppLanguage.AR || parallelTrilingual) {
                        Text(
                            pickLang(appLang, "الأعلام: ${h.keyFigures}", "Acteurs : ${h.keyFigures}", "Key figures: ${h.keyFigures}", "Figuras clave: ${h.keyFigures}"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(formatLocalizedDigits(h.contextAndImpact.get(lang), arabicDigits), style = MaterialTheme.typography.bodySmall)
                    val src = localizeClassicalSources(h.sources, appLang, arabicDigits)
                    Text(
                        pickLang(appLang, "المصادر: $src", "Sources : $src", "Sources: $src", "Fuentes: $src"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                if (appLang == AppLanguage.AR) h.title.ar else "Histoire : ${h.title.get(lang)}",
                                "${h.summary.get(lang)} | ${h.contextAndImpact.get(lang)} | $src",
                                pickLang(
                                    appLang,
                                    "اشرح السياق التاريخي والأثر الحضاري لـ ${h.title.ar}.",
                                    "Explique le contexte historique et l'héritage de cet événement.",
                                    "Explain the historical context and legacy of this event.",
                                    "Explica el contexto histórico y el legado de este acontecimiento."
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(deepAiLabel)
                    }
                }
            }
            is SelectedEncyclopediaItem.Battle -> {
                val b = item.b
                item {
                    ProvenancePill(text = "${formatLocalizedDigits(b.dateLabel.get(lang), arabicDigits)} · ${b.tag.label(lang)}")
                    Text(b.name.ar, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    if (showSecondary) {
                        Text(if (parallelTrilingual) "${b.name.fr} · ${b.name.en}" else b.name.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    val loc = "${b.location.get(lang)} (${localizeCoordinates(b.coordinatesNote, appLang, arabicDigits)})"
                    Text(pickLang(appLang, "المكان: $loc", "Lieu : $loc", "Location: $loc", "Lugar: $loc"), style = MaterialTheme.typography.bodySmall)
                    val ctx = formatLocalizedDigits(b.historicalContext.get(lang), arabicDigits)
                    Text(pickLang(appLang, "السياق: $ctx", "Contexte : $ctx", "Context: $ctx", "Contexto: $ctx"), style = MaterialTheme.typography.bodySmall)
                    val causes = formatLocalizedDigits(b.causesAndStakes.get(lang), arabicDigits)
                    Text(pickLang(appLang, "الأسباب والدوافع: $causes", "Causes & enjeux : $causes", "Causes & stakes: $causes", "Causas y contexto: $causes"), style = MaterialTheme.typography.bodySmall)
                    val actors = formatLocalizedDigits(b.actors.get(lang), arabicDigits)
                    Text(pickLang(appLang, "الأطراف: $actors", "Acteurs : $actors", "Participants: $actors", "Participantes: $actors"), style = MaterialTheme.typography.bodySmall)
                    val ov = formatLocalizedDigits(b.overview.get(lang), arabicDigits)
                    Text(pickLang(appLang, "المجريات: $ov", "Déroulement : $ov", "Course of events: $ov", "Desarrollo: $ov"), style = MaterialTheme.typography.bodySmall)
                    val out = formatLocalizedDigits(b.outcomeAndConsequences.get(lang), arabicDigits)
                    Text(pickLang(appLang, "النتائج والأثر: $out", "Conséquences : $out", "Outcome: $out", "Consecuencias: $out"), style = MaterialTheme.typography.bodySmall)
                    val dur = formatLocalizedDigits(b.durationNote.get(lang), arabicDigits)
                    Text(pickLang(appLang, "المدة: $dur", "Durée : $dur", "Duration: $dur", "Duración: $dur"), style = MaterialTheme.typography.bodySmall)
                    val cas = formatLocalizedDigits(b.casualtiesNote.get(lang), arabicDigits)
                    Text(
                        pickLang(appLang, "الضحايا (وفق المصادر): $cas", "Pertes (selon sources) : $cas", "Casualties (per sources): $cas", "Bajas (según fuentes): $cas"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    b.statistics?.let { BattleForcesChart(it, appLang, arabicDigits) }
                    val src = localizeClassicalSources(b.sources, appLang, arabicDigits)
                    Text(
                        pickLang(appLang, "المصادر: $src", "Sources : $src", "Sources: $src", "Fuentes: $src"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                if (appLang == AppLanguage.AR) b.name.ar else "Événement : ${b.name.get(lang)}",
                                "$ctx | $out | $src",
                                pickLang(
                                    appLang,
                                    "لخّص سياق ${b.name.ar} ونتائجه الموثقة دون إضافة أرقام غير مسندة.",
                                    "Synthétise le contexte et les conséquences documentées sans ajouter de chiffres non sourcés.",
                                    "Summarize the documented context and outcomes without adding unsourced numbers.",
                                    "Resume el contexto y las consecuencias documentadas sin añadir cifras sin fuente."
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(deepAiLabel)
                    }
                }
            }
            is SelectedEncyclopediaItem.Heritage -> {
                val r = item.r
                item {
                    ProvenancePill(text = r.sourceCoverageStatus.label(appLang))
                    Text(r.name.ar, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (showSecondary) {
                        Text(
                            if (parallelTrilingual) "${r.name.fr} · ${r.name.en}" else r.name.get(appLang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                item {
                    val blocks = listOf(
                        Triple(
                            pickLang(appLang, "التجذر التاريخي", "Ancrage historique", "Historical anchor", "Raíces históricas"),
                            r.historicalAnchor,
                            MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        Triple(
                            pickLang(appLang, "الحواضر والمراكز العلمية", "Foyers scientifiques et cités", "Scholarly centers", "Centros de erudición"),
                            r.scholarlyCenters,
                            MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        Triple(
                            pickLang(appLang, "أبرز العلماء والمصنفات", "Savants et œuvres marquantes", "Notable scholars & works", "Eruditos y obras"),
                            r.notableScholarsAndWorks,
                            MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        Triple(
                            pickLang(appLang, "المخطوطات والعمارة والخط", "Manuscrits, calligraphie & architecture", "Manuscripts & architecture", "Manuscritos y arquitectura"),
                            r.manuscriptAndArchitecture,
                            MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        Triple(
                            pickLang(appLang, "تنبيه توثيقي للمصادر", "État des sources & lacunes éventuelles", "Source coverage & gaps", "Estado de las fuentes"),
                            r.sourceGapNote,
                            if (r.sourceCoverageStatus == SourceCoverageStatus.PARTIAL_SOURCES) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            }
                        )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        blocks.forEach { (heading, content, bg) ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = bg
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(heading, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        formatLocalizedDigits(content.ar, arabicDigits),
                                        fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (showSecondary) {
                                        Text(formatLocalizedDigits(content.get(appLang), arabicDigits), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    val src = formatLocalizedDigits(r.sources.get(appLang), arabicDigits)
                    Text(
                        pickLang(appLang, "المصادر: $src", "Sources : $src", "Sources: $src", "Fuentes: $src"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                if (appLang == AppLanguage.AR) r.name.ar else "Patrimoine : ${r.name.get(appLang)}",
                                "${r.historicalAnchor.get(appLang)} | ${r.notableScholarsAndWorks.get(appLang)} | $src",
                                pickLang(
                                    appLang,
                                    "اذكر أبرز المراكز العلمية والمخطوطات التاريخية في ${r.name.ar} استناداً إلى المصادر التاريخية الموثقة فقط.",
                                    "Présente les grands foyers scientifiques et manuscrits historiques de la région « ${r.name.fr} » en précisant les limites des sources.",
                                    "Present the major scholarly centers and historical manuscripts of ${r.name.en}, citing verified historiography and noting any archival gaps.",
                                    "Presenta los centros científicos y manuscritos históricos de ${r.name.es}, citando historiografía verificada."
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(deepAiLabel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UniversalLibrarySheet(
    appLang: AppLanguage,
    arabicDigits: Boolean,
    onOpenQuranRef: (surah: Int, ayah: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = appLang.code
    var sheetTab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    val results = remember(query, appLang, arabicDigits) {
        UniversalLibrarySearch.search(query, limit = 30, lang = appLang, useArabicIndic = arabicDigits)
    }
    val hasActiveQuery = remember(query) {
        val trimmed = query.trim()
        trimmed.length >= 2 || trimmed.any { it.isDigit() || it in '٠'..'٩' }
    }
    val audit = remember { UniversalLibrarySearch.runIntegrityAudit() }
    val pathCount = UniversalLibrarySearch.learningPaths.size.formatLocalized(arabicDigits)
    val provCount = audit.totalProviders.formatLocalized(arabicDigits)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    pickLang(appLang, "المكتبة الإسلامية الشاملة", "المكتبة الإسلامية الشاملة", "المكتبة الإسلامية الشاملة", "المكتبة الإسلامية الشاملة"),
                    fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    pickLang(
                        appLang,
                        "بحث شامل · $pathCount مسارات تعليمية · $provCount مصادر مدققة",
                        "Recherche universelle · $pathCount parcours · $provCount sources auditées",
                        "Universal search · $pathCount paths · $provCount audited sources",
                        "Búsqueda universal · $pathCount rutas · $provCount fuentes auditadas"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            PrimaryScrollableTabRow(selectedTabIndex = sheetTab, edgePadding = 16.dp) {
                Tab(selected = sheetTab == 0, onClick = { sheetTab = 0 }, text = { Text(pickLang(appLang, "البحث", "Recherche", "Search", "Buscar")) }, modifier = Modifier.testTag("universal_tab_search"))
                Tab(selected = sheetTab == 1, onClick = { sheetTab = 1 }, text = { Text(pickLang(appLang, "المسارات ($pathCount)", "Parcours ($pathCount)", "Paths ($pathCount)", "Rutas ($pathCount)")) }, modifier = Modifier.testTag("universal_tab_paths"))
                Tab(selected = sheetTab == 2, onClick = { sheetTab = 2 }, text = { Text(pickLang(appLang, "المصادر والتراخيص", "Sources & Licences", "Sources & Licenses", "Fuentes y Licencias")) }, modifier = Modifier.testTag("universal_tab_sources"))
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().height(420.dp)
            ) {
                when (sheetTab) {
                    0 -> {
                        item {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = {
                                    Text(
                                        pickLang(
                                            appLang,
                                            "مثال: ٢:٢٥٥، إبراهيم، بدر، البخاري، التفسير...",
                                            "Ex: 2:255, Ibrahim, Badr, Al-Fatiha, Bukhari...",
                                            "E.g. 2:255, Ibrahim, Badr, Al-Fatiha, Bukhari...",
                                            "Ej: 2:255, Ibrahim, Badr, Al-Fatiha, Bukhari..."
                                        )
                                    )
                                },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("universal_search_input")
                            )
                        }
                        if (!hasActiveQuery) {
                            item {
                                Text(
                                    pickLang(
                                        appLang,
                                        "أدخل حرفين على الأقل أو رقم سورة وآية مثل ٢:٢٥٥. البحث يتجاهل التشكيل ويوحّد الهمزات.",
                                        "Saisissez au moins 2 caractères ou une référence (ex. 2:255). La recherche arabe ignore les diacritiques et normalise les variantes orthographiques.",
                                        "Type at least 2 characters or a Quran reference (e.g. 2:255). Arabic search ignores diacritics.",
                                        "Escribe al menos 2 caracteres o una referencia (ej. 2:255). La búsqueda árabe ignora diacríticos."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (results.isEmpty()) {
                            item {
                                Text(
                                    pickLang(
                                        appLang,
                                        "لا توجد نتائج محلية مطابقة لـ «$query».",
                                        "Aucun résultat local pour « $query ».",
                                        "No local results for '$query'.",
                                        "Sin resultados locales para «$query»."
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            items(results, key = { it.id }) { res ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable(enabled = res.quranSurahRef != null) {
                                        res.quranSurahRef?.let {
                                            onDismiss()
                                            onOpenQuranRef(it, res.quranAyahRef ?: 1)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        ProvenancePill(text = res.type.label(appLang))
                                        Text(res.titleAr, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        if (appLang != AppLanguage.AR && res.titleFr != res.titleAr) {
                                            Text(res.titleFr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                        Text(res.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (res.reference.isNotBlank()) {
                                            Text(res.reference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        items(UniversalLibrarySearch.learningPaths, key = { it.id }) { path ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        ProvenancePill(text = path.levelLabel(appLang))
                                        Text(path.titleAr, fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (appLang != AppLanguage.AR) {
                                        Text(path.title(appLang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    path.stepsFor(appLang).forEachIndexed { idx, step ->
                                        Text(
                                            "${(idx + 1).formatLocalized(arabicDigits)}. ${formatLocalizedDigits(step, arabicDigits)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        item {
                            val valCnt = audit.validatedCount.formatLocalized(arabicDigits)
                            val verCnt = audit.needsVerificationCount.formatLocalized(arabicDigits)
                            val proCnt = audit.prophetsCount.formatLocalized(arabicDigits)
                            val libCnt = audit.libraryBooksCount.formatLocalized(arabicDigits)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        pickLang(
                                            appLang,
                                            "فحص الموثوقية: $valCnt مصدر موثّق · $verCnt قيد المراجعة · $proCnt نبياً · $libCnt كتاباً",
                                            "Audit intégrité : $valCnt validées · $verCnt à vérifier · $proCnt prophètes · $libCnt livres",
                                            "Integrity audit: $valCnt validated · $verCnt pending · $proCnt prophets · $libCnt books",
                                            "Auditoría: $valCnt validadas · $verCnt por verificar · $proCnt profetas · $libCnt libros"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        pickLang(
                                            appLang,
                                            "لا يُعاد توزيع أي محتوى محمي ولا يُستخرج إلا من واجهات مرخّصة ورسمية.",
                                            "Aucun contenu protégé n'est redistribué ni extrait par scraping non autorisé.",
                                            "No copyrighted content is redistributed or scraped without authorization.",
                                            "No se redistribuye ni extrae ningún contenido protegido sin autorización."
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        items(SourceLicenseRegistry.providers, key = { it.id }) { p ->
                            val statusColor = when (p.status) {
                                ProviderStatus.VALIDE -> MaterialTheme.colorScheme.primary
                                ProviderStatus.LIMITE -> MaterialTheme.colorScheme.tertiary
                                ProviderStatus.A_VERIFIER -> MaterialTheme.colorScheme.secondary
                                ProviderStatus.INDISPONIBLE -> MaterialTheme.colorScheme.error
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(p.localizedName(lang), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text(p.status.label(lang), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = statusColor)
                                    }
                                    val langsLabel = if (appLang == AppLanguage.AR) p.localizedDomain(lang) else p.languages
                                    Text("${p.accessCategory.label(lang)} · $langsLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    val licLabel = p.localizedLicense(lang)
                                    Text(
                                        pickLang(appLang, "الترخيص: $licLabel", "Licence : $licLabel", "License: $licLabel", "Licencia: $licLabel"),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(formatLocalizedDigits(p.localizedNotes(lang), arabicDigits), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (appLang != AppLanguage.AR) {
                                        Text(p.officialUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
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
