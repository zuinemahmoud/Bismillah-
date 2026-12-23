package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.AsmaUlHusnaCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.local.MemorizationProgressEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReadingVisuals

@Composable
fun TasbihScreen(viewModel: RafiqViewModel, settings: UserSettings, onBack: () -> Unit) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    val phrases = listOf(
        "سُبْحَانَ اللَّهِ" to "SubhanAllah",
        "الْحَمْدُ لِلَّهِ" to "Alhamdulillah",
        "اللَّهُ أَكْبَرُ" to "Allahu Akbar",
        "لَا إِلَهَ إِلَّا اللَّهُ" to "La ilaha illAllah",
        "أَسْتَغْفِرُ اللَّهَ" to "Astaghfirullah",
    )
    var count by remember(settings.tasbihCount) { mutableIntStateOf(settings.tasbihCount) }
    var target by remember(settings.tasbihTarget) { mutableIntStateOf(settings.tasbihTarget) }
    var phraseIdx by remember(settings.tasbihPhraseIndex) { mutableIntStateOf(settings.tasbihPhraseIndex.coerceIn(0, phrases.lastIndex)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text(s.tasbih, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            IconButton(onClick = {
                count = 0
                viewModel.saveTasbih(0, target, phraseIdx)
            }) { Icon(Icons.Filled.Refresh, contentDescription = s.reset) }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(phrases[phraseIdx].first, fontFamily = AmiriFontFamily, fontSize = 36.sp, color = MaterialTheme.colorScheme.primary)
            Text(phrases[phraseIdx].second, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(33, 99, 100).forEach { t ->
                    FilterChip(selected = target == t, onClick = {
                        target = t
                        viewModel.saveTasbih(count, target, phraseIdx)
                    }, label = { Text("$t") })
                }
                FilterChip(
                    selected = settings.tasbihVibrate,
                    onClick = { viewModel.setTasbihVibrate(!settings.tasbihVibrate) },
                    label = { Text(if (settings.tasbihVibrate) "Vib." else "Sil.") },
                    modifier = Modifier.testTag("tasbih_vibrate_toggle")
                )
            }
        }

        Surface(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .clickable {
                    count++
                    if (settings.tasbihVibrate) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    viewModel.saveTasbih(count, target, phraseIdx)
                }
                .testTag("tasbih_tap_circle"),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$count", style = MaterialTheme.typography.displayLarge, fontSize = 62.sp, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    Text("/ $target", style = MaterialTheme.typography.titleMedium, color = LocalReadingVisuals.current.mushafBorder)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            phrases.forEachIndexed { idx, (_, latin) ->
                FilterChip(
                    selected = phraseIdx == idx,
                    onClick = {
                        phraseIdx = idx
                        viewModel.saveTasbih(count, target, idx)
                    },
                    label = { Text(latin) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AsmaUlHusnaScreen(settings: UserSettings, onBack: () -> Unit) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    var q by remember { mutableStateOf("") }
    val filtered = AsmaUlHusnaCatalog.names.filter {
        q.isBlank() || it.arabic.contains(q) || it.transliteration.contains(q, ignoreCase = true) || it.fr.contains(q, ignoreCase = true) || it.en.contains(q, ignoreCase = true)
    }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("${s.asmaUlHusna} (99)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(
            value = q, onValueChange = { q = it },
            placeholder = { Text(s.searchHint) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.number }) { name ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) { Text("${name.number}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name.transliteration, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (settings.language == AppLanguage.EN) name.en else name.fr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(name.arabic, fontFamily = AmiriFontFamily, fontSize = 26.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun ZakatCalculatorScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    var cashStr by remember { mutableStateOf("") }
    var goldPricePerGram by remember { mutableStateOf("80") }
    var debtsStr by remember { mutableStateOf("0") }
    var currency by remember { mutableStateOf("MAD") }

    val cash = cashStr.toDoubleOrNull() ?: 0.0
    val debts = debtsStr.toDoubleOrNull() ?: 0.0
    val goldPrice = goldPricePerGram.toDoubleOrNull() ?: 80.0
    val nisabGold = 85.0 * goldPrice
    val netWealth = (cash - debts).coerceAtLeast(0.0)
    val zakatDue = if (netWealth >= nisabGold) netWealth * 0.025 else 0.0

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text(s.zakat, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("MAD", "EUR", "USD").forEach { cur ->
                FilterChip(selected = currency == cur, onClick = { currency = cur }, label = { Text(cur) })
            }
        }
        OutlinedTextField(
            value = cashStr, onValueChange = { cashStr = it },
            label = { Text("Épargne / liquidités / or ($currency)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().testTag("zakat_cash_input"), singleLine = true
        )
        OutlinedTextField(
            value = debtsStr, onValueChange = { debtsStr = it },
            label = { Text("Dettes exigibles ($currency)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        OutlinedTextField(
            value = goldPricePerGram, onValueChange = { goldPricePerGram = it },
            label = { Text("Prix du gramme d'or 24K ($currency)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Nisab (85 g d'or) : %.0f $currency".format(nisabGold), style = MaterialTheme.typography.labelLarge, color = LocalReadingVisuals.current.mushafBorder)
                Text("Patrimoine net : %.0f $currency".format(netWealth), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                Text(
                    text = if (zakatDue > 0) "Zakat due (2,5 %) : %.2f $currency".format(zakatDue) else "En dessous du seuil du Nisab (0 $currency)",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        Text("Rappel : Consultez un savant pour les cas complexes (actions, immobilier, dettes à long terme).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun TajwidGuideScreen(settings: UserSettings, onBack: () -> Unit) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text(s.tajwid, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "Transparence pédagogique : la coloration automatique du lecteur applique des heuristiques visuelles indicatives (Ghunna نّ/مّ, Qalqala avec sukûn, signes de Madd). Elle ne remplace pas un moteur Tajwid complet ni l'apprentissage auprès d'un enseignant qualifié.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        items(IslamicCatalog.tajwidRules, key = { it.id }) { rule ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, Color(rule.colorHex).copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(rule.colorHex)))
                        Text(
                            "${rule.nameAr} · ${if (settings.language == AppLanguage.EN) rule.nameEn else rule.nameFr}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(rule.colorHex)
                        )
                    }
                    Text(
                        when (settings.language) {
                            AppLanguage.AR -> rule.descAr
                            AppLanguage.EN -> rule.descEn
                            AppLanguage.FR -> rule.descFr
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    ArabicQuranText(text = rule.exampleAr, fontSizeOverrideSp = 24f)
                }
            }
        }
    }
}

@Composable
fun MemorizationScreen(
    viewModel: RafiqViewModel,
    memorization: List<MemorizationProgressEntity>,
    onOpenSurah: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val memMap = memorization.associateBy { it.surahNumber }
    val starterSurahs = QuranCatalog.allSurahs.filter { it.number == 1 || it.number >= 78 }.sortedByDescending { it.number }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text(s.memorization, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                "Suivi progressif du Hifz (Juz Amma & Al-Fatiha). Révision espacée locale sans compte requis.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        items(starterSurahs, key = { it.number }) { surah ->
            val prog = memMap[surah.number]
            val memorized = prog?.ayahsMemorized ?: 0
            val pct = (memorized.toFloat() / surah.ayahCount.coerceAtLeast(1)).coerceIn(0f, 1f)
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(surah.number) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${surah.number}. ${surah.nameLatin} · ${surah.nameArabic}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("$memorized / ${surah.ayahCount} ${s.versesCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Row {
                            IconButton(onClick = { viewModel.updateMemorization(surah.number, memorized - 1, surah.ayahCount, (prog?.masteryLevel ?: 1)) }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                            }
                            IconButton(onClick = { viewModel.updateMemorization(surah.number, memorized + 1, surah.ayahCount, (prog?.masteryLevel ?: 1) + 1) }) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase")
                            }
                        }
                    }
                    LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)))
                }
            }
        }
    }
}

@Composable
fun RadioScreen(viewModel: RafiqViewModel, settings: UserSettings, onBack: () -> Unit) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text(s.radio, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        items(IslamicCatalog.radioStations, key = { it.id }) { st ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    viewModel.audio.playRadio(st.nameLatin, st.source, st.streamUrl)
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${st.nameLatin} · ${st.nameAr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(if (settings.language == AppLanguage.EN) st.descEn else st.descFr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(st.source, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = s.play, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
