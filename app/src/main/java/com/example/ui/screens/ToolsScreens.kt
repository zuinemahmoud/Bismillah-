package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.domain.NisabBasis
import com.example.domain.ZakatCalculator
import com.example.domain.ZakatHistoryEntry
import com.example.domain.ZakatInput
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReadingVisuals
import java.util.Calendar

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
    var customPhrase by remember { mutableStateOf("") }
    val progress = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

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
            Text(
                text = customPhrase.ifBlank { phrases[phraseIdx].first },
                fontFamily = AmiriFontFamily,
                fontSize = 34.sp,
                color = MaterialTheme.colorScheme.primary
            )
            if (customPhrase.isBlank()) {
                Text(phrases[phraseIdx].second, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(6.dp).clip(RoundedCornerShape(6.dp))
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(33, 99, 100, 500).forEach { t ->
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
                .size(210.dp)
                .clip(CircleShape)
                .clickable {
                    count++
                    if (settings.tasbihVibrate) {
                        haptic.performHapticFeedback(
                            if (count % target.coerceAtLeast(1) == 0) HapticFeedbackType.LongPress
                            else HapticFeedbackType.TextHandleMove
                        )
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
                    Text("$count", style = MaterialTheme.typography.displayLarge, fontSize = 58.sp, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    Text("/ $target", style = MaterialTheme.typography.titleMedium, color = LocalReadingVisuals.current.mushafBorder)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            OutlinedTextField(
                value = customPhrase,
                onValueChange = { customPhrase = it },
                label = { Text("Dhikr personnalisé (optionnel)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            phrases.forEachIndexed { idx, (_, latin) ->
                FilterChip(
                    selected = customPhrase.isBlank() && phraseIdx == idx,
                    onClick = {
                        customPhrase = ""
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
fun ZakatCalculatorScreen(
    viewModel: RafiqViewModel? = null,
    settings: UserSettings = UserSettings(),
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val context = LocalContext.current
    var cashStr by remember { mutableStateOf("") }
    var goldGramsStr by remember { mutableStateOf("0") }
    var goldPriceStr by remember { mutableStateOf("800") }
    var silverGramsStr by remember { mutableStateOf("0") }
    var silverPriceStr by remember { mutableStateOf("10") }
    var goodsStr by remember { mutableStateOf("0") }
    var debtsStr by remember { mutableStateOf("0") }
    var currency by remember { mutableStateOf("MAD") }
    var nisabBasis by remember { mutableStateOf(NisabBasis.GOLD) }

    val breakdown = remember(cashStr, goldGramsStr, goldPriceStr, silverGramsStr, silverPriceStr, goodsStr, debtsStr, currency, nisabBasis) {
        ZakatCalculator.calculate(
            ZakatInput(
                currency = currency,
                nisabBasis = nisabBasis,
                cashAndSavings = cashStr.toDoubleOrNull() ?: 0.0,
                goldGrams = goldGramsStr.toDoubleOrNull() ?: 0.0,
                goldPricePerGram = goldPriceStr.toDoubleOrNull() ?: 0.0,
                silverGrams = silverGramsStr.toDoubleOrNull() ?: 0.0,
                silverPricePerGram = silverPriceStr.toDoubleOrNull() ?: 0.0,
                tradeGoodsValue = goodsStr.toDoubleOrNull() ?: 0.0,
                immediateDebts = debtsStr.toDoubleOrNull() ?: 0.0,
            )
        )
    }
    val history = remember(settings.zakatHistoryJson) { ZakatCalculator.decodeHistory(settings.zakatHistoryJson) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Text(s.zakat, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MAD", "EUR", "USD").forEach { cur ->
                    FilterChip(selected = currency == cur, onClick = { currency = cur }, label = { Text(cur) })
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NisabBasis.entries.forEach { basis ->
                    FilterChip(
                        selected = nisabBasis == basis,
                        onClick = { nisabBasis = basis },
                        label = { Text("Nisab ${basis.labelFr}") },
                        modifier = Modifier.testTag("zakat_nisab_${basis.key}")
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = cashStr, onValueChange = { cashStr = it },
                label = { Text("Épargne & liquidités ($currency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("zakat_cash_input"), singleLine = true
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = goldGramsStr, onValueChange = { goldGramsStr = it },
                    label = { Text("Or (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = goldPriceStr, onValueChange = { goldPriceStr = it },
                    label = { Text("Prix or/g ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = silverGramsStr, onValueChange = { silverGramsStr = it },
                    label = { Text("Argent (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = silverPriceStr, onValueChange = { silverPriceStr = it },
                    label = { Text("Prix arg./g ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = goodsStr, onValueChange = { goodsStr = it },
                    label = { Text("Marchandises ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = debtsStr, onValueChange = { debtsStr = it },
                    label = { Text("Dettes exigibles ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f), singleLine = true
                )
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Nisab (${nisabBasis.labelFr}) : %.0f $currency".format(breakdown.nisabThreshold),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalReadingVisuals.current.mushafBorder
                    )
                    Text("Actifs bruts : %.2f $currency · Dettes : -%.2f $currency".format(breakdown.grossAssets, breakdown.deductibleDebts), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
                    Text("Patrimoine net : %.2f $currency".format(breakdown.netZakatableWealth), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                    Text(
                        text = if (breakdown.isAboveNisab) "Zakat due (2,5 %) : %.2f $currency".format(breakdown.zakatDue)
                        else "En dessous du seuil du Nisab (0 $currency)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (viewModel != null) {
                    Button(
                        onClick = {
                            val cal = Calendar.getInstance()
                            val iso = "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                            viewModel.saveZakatHistoryEntry(
                                ZakatHistoryEntry(iso, currency, nisabBasis.key, breakdown.netZakatableWealth, breakdown.zakatDue, breakdown.nisabThreshold),
                                settings.zakatHistoryJson
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Enregistrer")
                    }
                }
                OutlinedButton(
                    onClick = {
                        val text = "Simulation Zakat (BISMILLAH)\nBase Nisab : ${nisabBasis.labelFr} (%.0f $currency)\nPatrimoine net : %.2f $currency\nZakat estimée (2,5 %%) : %.2f $currency\n(Outil éducatif — ne remplace pas un avis juridique personnalisé)".format(breakdown.nisabThreshold, breakdown.netZakatableWealth, breakdown.zakatDue)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(share, "Partager le calcul"))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Partager")
                }
            }
        }
        item {
            Text(
                "Outil indicatif : suppose la détention pendant une année lunaire (Hawl). Les cours de l'or/argent sont saisis manuellement. Consultez un savant pour les cas complexes (actions, immobilier, dettes à long terme).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (history.isNotEmpty() && viewModel != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Historique local (${history.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { viewModel.clearZakatHistory() }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Effacer")
                    }
                }
            }
            items(history.size, key = { it }) { idx ->
                val e = history[idx]
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("${e.dateIso} · ${NisabBasis.fromKey(e.nisabBasisKey).labelFr}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("Net : %.0f ${e.currency}".format(e.netWealth), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        ProvenancePill(text = "%.2f ${e.currency}".format(e.zakatDue))
                    }
                }
            }
        }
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
        item {
            Spacer(Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            TajwidMiniQuizCard()
        }
    }
}

@Composable
private fun TajwidMiniQuizCard() {
    val questions = remember {
        listOf(
            Triple("Quel phénomène applique un nasillement de 2 temps sur نّ et مّ ?", listOf("Qalqala", "Ghunna", "Idgham bilaghunna"), 1),
            Triple("Quelles lettres constituent la règle de Qalqala (rebond) ?", listOf("ق ط ب ج د", "ل ر", "ي ن م و"), 0),
            Triple("Un signe de Madd indique principalement :", listOf("Une pause obligatoire", "Un allongement vocalique", "Une suppression de voyelle"), 1),
        )
    }
    var qIdx by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    val done = qIdx >= questions.size
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Exercice rapide — Reconnaissance Tajwid", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (done) {
                Text("Résultat : $score / ${questions.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { qIdx = 0; picked = null; score = 0 }, shape = RoundedCornerShape(10.dp)) { Text("Recommencer") }
            } else {
                val (prompt, opts, correct) = questions[qIdx]
                Text("${qIdx + 1}/${questions.size} · $prompt", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                opts.forEachIndexed { idx, opt ->
                    val bg = when {
                        picked == null -> MaterialTheme.colorScheme.surface
                        idx == correct -> MaterialTheme.colorScheme.primaryContainer
                        picked == idx -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = picked == null) {
                            picked = idx
                            if (idx == correct) score++
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                            if (picked != null && idx == correct) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (picked != null) {
                    Button(onClick = { qIdx++; picked = null }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(if (qIdx + 1 < questions.size) "Question suivante" else "Voir le score")
                    }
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
