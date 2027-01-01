package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.SearchResultType
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.local.RecentSearchEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.theme.AmiriFontFamily

/**
 * Feuille modale de Recherche Universelle Intelligente (AR / FR / EN / ES)
 * avec tolérance aux diacritiques arabes, saut direct Sourate:Verset (2:255 / ٢:٢٥٥),
 * filtres par catégorie et historique local persistant.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeUniversalSearchSheet(
    langCode: String,
    useArabicIndic: Boolean = (langCode == "ar"),
    recentSearches: List<RecentSearchEntity>,
    onRecordSearch: (query: String, resultCount: Int) -> Unit,
    onDeleteRecent: (normalized: String) -> Unit,
    onClearRecent: () -> Unit,
    onOpenQuranSurah: (surah: Int, ayah: Int) -> Unit,
    onNavigateRoute: (String) -> Unit,
    onAskAi: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf<SearchResultType?>(null) }
    val appLang = AppLanguage.fromCode(langCode)
    val rawResults = remember(query, appLang, useArabicIndic) {
        UniversalLibrarySearch.search(
            query = query,
            limit = 50,
            lang = appLang,
            useArabicIndic = useArabicIndic
        )
    }
    val filtered = remember(rawResults, activeFilter) {
        if (activeFilter == null) rawResults else rawResults.filter { it.type == activeFilter }
    }
    val trimmedLatin = remember(query) { convertDigits(query.trim(), false) }
    val hasActiveQuery = trimmedLatin.length >= 2 || trimmedLatin.toIntOrNull() != null

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = pickLang(appLang, "البحث الشامل", "Recherche universelle", "Universal Search", "Búsqueda universal"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = pickLang(
                        appLang,
                        "القرآن · الآيات (٢:٢٥٥) · الأنبياء · الصحابة · التاريخ · الكتب · الحديث · الأذكار · الإذاعات · المسارات",
                        "Coran (ex. 2:255) · Prophètes · Compagnons · Histoire · Livres · Hadiths · Adhkar · Radio · Parcours",
                        "Quran (e.g. 2:255) · Prophets · Companions · History · Books · Hadiths · Adhkar · Radio · Paths",
                        "Corán (ej. 2:255) · Profetas · Compañeros · Historia · Libros · Hadices · Adhkar · Radio · Rutas"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            pickLang(
                                appLang,
                                "ابحث في القرآن (أو ٢:٢٥٥) والكتب والتاريخ...",
                                "Rechercher (ex : 2:255, Al-Baqara, Badr)...",
                                "Search Quran (or 2:255), books, history...",
                                "Buscar Corán (o 2:255), libros, historia..."
                            )
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = pickLang(appLang, "مسح", "Effacer", "Clear", "Borrar"))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("home_universal_search_input")
                )
            }
            Spacer(Modifier.height(8.dp))
            if (rawResults.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val totalStr = rawResults.size.formatLocalized(useArabicIndic)
                    FilterChip(
                        selected = activeFilter == null,
                        onClick = { activeFilter = null },
                        label = {
                            Text(
                                pickLang(
                                    appLang,
                                    "الكل ($totalStr)",
                                    "Tout ($totalStr)",
                                    "All ($totalStr)",
                                    "Todo ($totalStr)"
                                )
                            )
                        }
                    )
                    SearchResultType.entries.forEach { t ->
                        val count = rawResults.count { it.type == t }
                        if (count > 0) {
                            FilterChip(
                                selected = activeFilter == t,
                                onClick = { activeFilter = if (activeFilter == t) null else t },
                                label = { Text("${t.label(appLang)} (${count.formatLocalized(useArabicIndic)})") }
                            )
                        }
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 420.dp)
            ) {
                if (!hasActiveQuery) {
                    if (recentSearches.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    pickLang(appLang, "عمليات البحث الأخيرة", "Recherches récentes", "Recent searches", "Búsquedas recientes"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = onClearRecent, modifier = Modifier.testTag("clear_recent_searches_btn")) {
                                    Text(pickLang(appLang, "مسح الكل", "Tout effacer", "Clear all", "Borrar todo"))
                                }
                            }
                        }
                        items(recentSearches, key = { it.normalizedQuery }) { item ->
                            val cntStr = item.resultCount.formatLocalized(useArabicIndic)
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable { query = item.displayQuery },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                        Text(item.displayQuery, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text(
                                            pickLang(
                                                appLang,
                                                "$cntStr نتيجة",
                                                "$cntStr résultat(s)",
                                                "$cntStr result(s)",
                                                "$cntStr resultado(s)"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteRecent(item.normalizedQuery) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = pickLang(appLang, "حذف", "Supprimer", "Delete", "Eliminar"),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                pickLang(
                                    appLang,
                                    "اكتب حرفين على الأقل أو رقم سورة وآية (مثال: «٢:٢٥٥»، «الصبر»، «إبراهيم»، «بلال»، «بدر»، «القرويين»، «الفاتحة»). يتجاهل البحث التشكيل تلقائيًا.",
                                    "Tapez au moins 2 caractères ou une référence (ex : « 2:255 », « patience », « Ibrahim », « Bilal », « Badr », « Qarawiyyin », « Al-Fatiha »).",
                                    "Type at least 2 characters or a verse reference (e.g. \"2:255\", \"patience\", \"Ibrahim\", \"Bilal\", \"Badr\", \"Qarawiyyin\").",
                                    "Escribe al menos 2 caracteres o una referencia (ej.: \"2:255\", \"paciencia\", \"Bilal\", \"Badr\", \"Al-Fatiha\")."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                pickLang(
                                    appLang,
                                    "لا توجد نتائج محلية لـ «$query».",
                                    "Aucun résultat local pour « $query ».",
                                    "No local results for \"$query\".",
                                    "Sin resultados locales para \"$query\"."
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = {
                                val trimmed = query.trim()
                                onRecordSearch(trimmed, rawResults.size)
                                onDismiss()
                                onAskAi(trimmed)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("universal_search_ask_ai_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                pickLang(
                                    appLang,
                                    "اسأل الفقيه عن «${query.trim()}»",
                                    "Interroger l'Assistant IA sur « ${query.trim()} »",
                                    "Ask AI Assistant about \"${query.trim()}\"",
                                    "Preguntar al Asistente sobre \"${query.trim()}\""
                                )
                            )
                        }
                    }
                    items(filtered, key = { it.id }) { res ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onRecordSearch(query, rawResults.size)
                                onDismiss()
                                when {
                                    res.quranSurahRef != null -> onOpenQuranSurah(res.quranSurahRef, res.quranAyahRef ?: 1)
                                    res.type == SearchResultType.PROPHET ||
                                        res.type == SearchResultType.COMPANION ||
                                        res.type == SearchResultType.HISTORY ||
                                        res.type == SearchResultType.BATTLE_EVENT -> onNavigateRoute("encyclopedia")
                                    res.type == SearchResultType.LIBRARY_BOOK -> onNavigateRoute("library")
                                    res.type == SearchResultType.DIVINE_NAME -> onNavigateRoute("asma")
                                    res.type == SearchResultType.ADHKAR -> onNavigateRoute("adhkar")
                                    res.type == SearchResultType.HADITH -> onNavigateRoute("library")
                                    res.type == SearchResultType.RADIO ||
                                        res.type == SearchResultType.PODCAST -> onNavigateRoute("audio_hub")
                                    res.type == SearchResultType.LEARNING_PATH -> onNavigateRoute("learning")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ProvenancePill(text = res.type.label(appLang))
                                Text(
                                    res.titleAr,
                                    fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (appLang != AppLanguage.AR && res.titleFr.isNotBlank()) {
                                    Text(res.titleFr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                if (res.subtitle.isNotBlank()) {
                                    Text(res.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (res.reference.isNotBlank()) {
                                    Text(res.reference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Feuille de personnalisation du tableau de bord « Ma journée ».
 * Permet de choisir une présentation (Minimaliste / Complète / Personnalisée),
 * d'afficher/masquer chaque carte, de les réorganiser (▲/▼) et de réinitialiser.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeHomeSheet(
    settings: UserSettings,
    onSelectPreset: (com.example.domain.HomeLayoutPreset) -> Unit = {},
    onMoveCard: (key: String, direction: Int) -> Unit = { _, _ -> },
    onToggleCard: (key: String, visible: Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language.code
    val order = remember(settings.homeCardOrderCsv) {
        com.example.domain.HomeDashboardModel.resolveOrder(settings.homeCardOrderCsv)
    }
    val visibleMap = mapOf(
        "prayers" to settings.homeShowPrayers,
        "continue" to settings.homeShowContinue,
        "hifz" to settings.homeShowHifz,
        "faqih" to settings.homeShowFaqih,
        "podcast" to settings.homeShowPodcast,
        "reciter" to settings.homeShowReciter,
        "tools" to settings.homeShowTools,
        "events" to settings.homeShowEvents,
        "discovery" to settings.homeShowDiscovery,
        "hadith" to settings.homeShowHadith,
        "dua" to settings.homeShowDua,
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                pickLang(settings.language, "تخصيص « يومي »", "Personnaliser « Ma journée »", "Customize \"My Day\"", "Personalizar \"Mi Día\""),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.example.domain.HomeLayoutPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = settings.homeLayoutPreset == preset.key,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.label(lang)) },
                        modifier = Modifier.testTag("home_preset_${preset.key}")
                    )
                }
            }
            Text(
                pickLang(
                    settings.language,
                    "أظهر أو أخفِ أو أعد ترتيب البطاقات (▲/▼). تُحفظ الإعدادات محليًا.",
                    "Affichez, masquez ou réorganisez les cartes (▲/▼). Préférences enregistrées localement.",
                    "Show, hide, or reorder cards (▲/▼). Preferences are saved locally.",
                    "Muestra, oculta o reordena las tarjetas (▲/▼). Preferencias guardadas localmente."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(order.size, key = { order[it] }) { idx ->
                    val key = order[idx]
                    val label = com.example.domain.HomeDashboardModel.labelForCard(key, lang)
                    val checked = visibleMap[key] ?: true
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = { onMoveCard(key, -1) },
                                enabled = idx > 0
                            ) {
                                Icon(
                                    Icons.Filled.ArrowUpward,
                                    contentDescription = pickLang(settings.language, "أعلى", "Monter", "Move up", "Subir"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveCard(key, 1) },
                                enabled = idx < order.lastIndex
                            ) {
                                Icon(
                                    Icons.Filled.ArrowDownward,
                                    contentDescription = pickLang(settings.language, "أسفل", "Descendre", "Move down", "Bajar"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                        Switch(
                            checked = checked,
                            onCheckedChange = { onToggleCard(key, it) },
                            modifier = Modifier.testTag("customize_home_switch_$key")
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier.fillMaxWidth().testTag("customize_home_reset_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(pickLang(settings.language, "إعادة العرض الافتراضي", "Réinitialiser la présentation par défaut", "Reset to default layout", "Restablecer diseño predeterminado"))
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
