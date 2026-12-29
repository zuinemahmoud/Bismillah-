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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.Translate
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
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReadingVisuals
import java.util.Calendar

@Composable
fun TasbihScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenIstighfar: () -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val phrases = listOf(
        "سُبْحَانَ اللَّهِ" to "SubhanAllah",
        "الْحَمْدُ لِلَّهِ" to "Alhamdulillah",
        "اللَّهُ أَكْبَرُ" to "Allahu Akbar",
        "لَا إِلَهَ إِلَّا اللَّهُ" to "La ilaha illAllah",
        "أَسْتَغْفِرُ اللَّهَ" to "Astaghfirullah",
        "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ" to "La hawla wa la quwwata illa billah",
    )
    var count by remember(settings.tasbihCount) { mutableIntStateOf(settings.tasbihCount) }
    var target by remember(settings.tasbihTarget) { mutableIntStateOf(settings.tasbihTarget) }
    var phraseIdx by remember(settings.tasbihPhraseIndex) { mutableIntStateOf(settings.tasbihPhraseIndex.coerceIn(0, phrases.lastIndex)) }
    var customPhrase by remember { mutableStateOf("") }
    val progress = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val activeDhikrAr = customPhrase.ifBlank { phrases[phraseIdx].first }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_card_desert_stars,
        darkAlpha = 0.28f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás"))
            }
            Text(s.tasbih, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row {
                IconButton(
                    onClick = {
                        val cStr = count.formatLocalized(arabicIndic)
                        val tStr = target.formatLocalized(arabicIndic)
                        val text = pickLang(
                            lang,
                            "$activeDhikrAr\n$cStr / $tStr — تطبيق بسم الله",
                            "$activeDhikrAr\n$cStr / $tStr — BISMILLAH",
                            "$activeDhikrAr\n$cStr / $tStr — BISMILLAH",
                            "$activeDhikrAr\n$cStr / $tStr — BISMILLAH"
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(share, s.share))
                    },
                    modifier = Modifier.testTag("tasbih_share_btn")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = s.share)
                }
                IconButton(onClick = {
                    count = 0
                    viewModel.saveTasbih(0, target, phraseIdx)
                }) {
                    Icon(Icons.Filled.Refresh, contentDescription = s.reset)
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = activeDhikrAr,
                fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.primary
            )
            if (customPhrase.isBlank() && lang != AppLanguage.AR) {
                Text(
                    phrases[phraseIdx].second,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(6.dp).clip(RoundedCornerShape(6.dp))
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(listOf(33, 99, 100, 500)) { t ->
                    FilterChip(
                        selected = target == t,
                        onClick = {
                            target = t
                            viewModel.saveTasbih(count, target, phraseIdx)
                        },
                        label = { Text(t.formatLocalized(arabicIndic)) }
                    )
                }
                item {
                    FilterChip(
                        selected = settings.tasbihVibrate,
                        onClick = { viewModel.setTasbihVibrate(!settings.tasbihVibrate) },
                        label = {
                            Text(
                                if (settings.tasbihVibrate) pickLang(lang, "اهتزاز", "Vib.", "Vib.", "Vib.")
                                else pickLang(lang, "صامت", "Sil.", "Mute", "Sil.")
                            )
                        },
                        modifier = Modifier.testTag("tasbih_vibrate_toggle")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenIstighfar,
                        label = { Text(pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar")) },
                        modifier = Modifier.testTag("tasbih_open_istighfar_btn")
                    )
                }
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
                    Text(
                        count.formatLocalized(arabicIndic),
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 58.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "/ ${target.formatLocalized(arabicIndic)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalReadingVisuals.current.mushafBorder
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            OutlinedTextField(
                value = customPhrase,
                onValueChange = { customPhrase = it },
                label = {
                    Text(
                        pickLang(
                            lang,
                            "ذكر مخصص (اختياري)",
                            "Dhikr personnalisé (optionnel)",
                            "Custom dhikr (optional)",
                            "Dhikr personalizado (opcional)"
                        )
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(phrases.size) { idx ->
                    val (arText, latinText) = phrases[idx]
                    FilterChip(
                        selected = customPhrase.isBlank() && phraseIdx == idx,
                        onClick = {
                            customPhrase = ""
                            phraseIdx = idx
                            viewModel.saveTasbih(count, target, idx)
                        },
                        label = { Text(if (lang == AppLanguage.AR) arText else latinText) }
                    )
                }
            }
        }
    }
    }
}

@Composable
fun AsmaUlHusnaScreen(settings: UserSettings, onBack: () -> Unit) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
    val context = LocalContext.current
    var q by remember { mutableStateOf("") }
    var showTranslations by remember(lang) { mutableStateOf(lang != AppLanguage.AR) }
    val filtered = AsmaUlHusnaCatalog.names.filter {
        q.isBlank() || it.arabic.contains(q) || it.transliteration.contains(q, ignoreCase = true) ||
            it.fr.contains(q, ignoreCase = true) || it.en.contains(q, ignoreCase = true)
    }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás")) }
                Text("${s.asmaUlHusna} (${99.formatLocalized(arabicIndic)})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            FilterChip(
                selected = showTranslations,
                onClick = { showTranslations = !showTranslations },
                leadingIcon = { Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(pickLang(lang, "الترجمات", "Trad.", "Trans.", "Trad.")) },
                modifier = Modifier.padding(end = 8.dp).testTag("asma_toggle_translations")
            )
        }
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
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
                val numDisplay = name.number.formatLocalized(arabicIndic)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(numDisplay, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                name.arabic,
                                fontFamily = com.example.ui.theme.LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                                fontSize = 26.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (showTranslations) {
                                Text(name.transliteration, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    if (lang == AppLanguage.FR) name.fr else name.en,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                val payload = if (showTranslations) {
                                    "$numDisplay. ${name.arabic} — ${name.transliteration}\n${if (lang == AppLanguage.FR) name.fr else name.en}"
                                } else {
                                    "$numDisplay. ${name.arabic} — من أسماء الله الحسنى"
                                }
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, payload)
                                }
                                context.startActivity(Intent.createChooser(send, s.share))
                            }
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = s.share, tint = MaterialTheme.colorScheme.primary)
                        }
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
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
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

    fun currencyLabel(code: String): String = if (lang == AppLanguage.AR) {
        when (code) {
            "MAD" -> "د.م."
            "EUR" -> "يورو"
            "USD" -> "دولار"
            else -> code
        }
    } else code

    fun nisabLabel(b: NisabBasis): String = formatLocalizedDigits(
        when (lang) {
            AppLanguage.AR -> b.labelAr
            AppLanguage.FR -> b.labelFr
            AppLanguage.EN -> if (b == NisabBasis.GOLD) "Gold (85 g)" else "Silver (595 g)"
            AppLanguage.ES -> if (b == NisabBasis.GOLD) "Oro (85 g)" else "Plata (595 g)"
        },
        arabicIndic
    )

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
    val curDisplay = currencyLabel(currency)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás")) }
                Text(s.zakat, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MAD", "EUR", "USD").forEach { cur ->
                    FilterChip(selected = currency == cur, onClick = { currency = cur }, label = { Text(currencyLabel(cur)) })
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NisabBasis.entries.forEach { basis ->
                    FilterChip(
                        selected = nisabBasis == basis,
                        onClick = { nisabBasis = basis },
                        label = {
                            Text(
                                pickLang(
                                    lang,
                                    "النصاب: ${nisabLabel(basis)}",
                                    "Nisab ${nisabLabel(basis)}",
                                    "Nisab ${nisabLabel(basis)}",
                                    "Nisab ${nisabLabel(basis)}"
                                )
                            )
                        },
                        modifier = Modifier.testTag("zakat_nisab_${basis.key}")
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = cashStr,
                onValueChange = { cashStr = it },
                label = {
                    Text(
                        pickLang(
                            lang,
                            "المدخرات والسيولة ($curDisplay)",
                            "Épargne & liquidités ($curDisplay)",
                            "Savings & cash ($curDisplay)",
                            "Ahorros y efectivo ($curDisplay)"
                        )
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("zakat_cash_input"),
                singleLine = true
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = goldGramsStr,
                    onValueChange = { goldGramsStr = it },
                    label = { Text(pickLang(lang, "الذهب (غ)", "Or (g)", "Gold (g)", "Oro (g)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = goldPriceStr,
                    onValueChange = { goldPriceStr = it },
                    label = { Text(pickLang(lang, "سعر غرام الذهب ($curDisplay)", "Prix or/g ($curDisplay)", "Gold price/g ($curDisplay)", "Precio oro/g ($curDisplay)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = silverGramsStr,
                    onValueChange = { silverGramsStr = it },
                    label = { Text(pickLang(lang, "الفضة (غ)", "Argent (g)", "Silver (g)", "Plata (g)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = silverPriceStr,
                    onValueChange = { silverPriceStr = it },
                    label = { Text(pickLang(lang, "سعر غرام الفضة ($curDisplay)", "Prix arg./g ($curDisplay)", "Silver price/g ($curDisplay)", "Precio plata/g ($curDisplay)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = goodsStr,
                    onValueChange = { goodsStr = it },
                    label = { Text(pickLang(lang, "عروض التجارة ($curDisplay)", "Marchandises ($curDisplay)", "Trade goods ($curDisplay)", "Bienes comerciales ($curDisplay)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = debtsStr,
                    onValueChange = { debtsStr = it },
                    label = { Text(pickLang(lang, "الديون الحالة ($curDisplay)", "Dettes exigibles ($curDisplay)", "Immediate debts ($curDisplay)", "Deudas exigibles ($curDisplay)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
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
                        formatLocalizedDigits(
                            pickLang(
                                lang,
                                "النصاب (${nisabLabel(nisabBasis)}) : %.0f $curDisplay".format(breakdown.nisabThreshold),
                                "Nisab (${nisabLabel(nisabBasis)}) : %.0f $curDisplay".format(breakdown.nisabThreshold),
                                "Nisab (${nisabLabel(nisabBasis)}): %.0f $curDisplay".format(breakdown.nisabThreshold),
                                "Nisab (${nisabLabel(nisabBasis)}): %.0f $curDisplay".format(breakdown.nisabThreshold)
                            ),
                            arabicIndic
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalReadingVisuals.current.mushafBorder
                    )
                    Text(
                        formatLocalizedDigits(
                            pickLang(
                                lang,
                                "إجمالي الأصول: %.2f $curDisplay · الديون: -%.2f $curDisplay".format(breakdown.grossAssets, breakdown.deductibleDebts),
                                "Actifs bruts : %.2f $curDisplay · Dettes : -%.2f $curDisplay".format(breakdown.grossAssets, breakdown.deductibleDebts),
                                "Gross assets: %.2f $curDisplay · Debts: -%.2f $curDisplay".format(breakdown.grossAssets, breakdown.deductibleDebts),
                                "Activos brutos: %.2f $curDisplay · Deudas: -%.2f $curDisplay".format(breakdown.grossAssets, breakdown.deductibleDebts)
                            ),
                            arabicIndic
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                    Text(
                        formatLocalizedDigits(
                            pickLang(
                                lang,
                                "صافي الوعاء الزكوي: %.2f $curDisplay".format(breakdown.netZakatableWealth),
                                "Patrimoine net : %.2f $curDisplay".format(breakdown.netZakatableWealth),
                                "Net zakatable wealth: %.2f $curDisplay".format(breakdown.netZakatableWealth),
                                "Patrimonio neto: %.2f $curDisplay".format(breakdown.netZakatableWealth)
                            ),
                            arabicIndic
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = formatLocalizedDigits(
                            if (breakdown.isAboveNisab) {
                                pickLang(
                                    lang,
                                    "الزكاة الواجبة (2.5٪): %.2f $curDisplay".format(breakdown.zakatDue),
                                    "Zakat due (2,5 %) : %.2f $curDisplay".format(breakdown.zakatDue),
                                    "Zakat due (2.5%): %.2f $curDisplay".format(breakdown.zakatDue),
                                    "Zakat a pagar (2,5%): %.2f $curDisplay".format(breakdown.zakatDue)
                                )
                            } else {
                                pickLang(
                                    lang,
                                    "دون حد النصاب (0 $curDisplay)",
                                    "En dessous du seuil du Nisab (0 $curDisplay)",
                                    "Below Nisab threshold (0 $curDisplay)",
                                    "Por debajo del umbral Nisab (0 $curDisplay)"
                                )
                            },
                            arabicIndic
                        ),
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
                        Text(s.save)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val text = formatLocalizedDigits(
                            pickLang(
                                lang,
                                "حساب الزكاة (تطبيق بسم الله)\nقاعدة النصاب: ${nisabLabel(nisabBasis)} (%.0f $curDisplay)\nصافي الوعاء: %.2f $curDisplay\nالزكاة المقدرة (2.5٪): %.2f $curDisplay\n(أداة تعليمية إرشادية لا تغني عن استشارة عالم)".format(breakdown.nisabThreshold, breakdown.netZakatableWealth, breakdown.zakatDue),
                                "Simulation Zakat (BISMILLAH)\nBase Nisab : ${nisabLabel(nisabBasis)} (%.0f $curDisplay)\nPatrimoine net : %.2f $curDisplay\nZakat estimée (2,5 %%) : %.2f $curDisplay\n(Outil éducatif — ne remplace pas un avis juridique personnalisé)".format(breakdown.nisabThreshold, breakdown.netZakatableWealth, breakdown.zakatDue),
                                "Zakat Estimate (BISMILLAH)\nNisab basis: ${nisabLabel(nisabBasis)} (%.0f $curDisplay)\nNet wealth: %.2f $curDisplay\nEstimated Zakat (2.5%%): %.2f $curDisplay\n(Educational tool — not a personal fatwa)".format(breakdown.nisabThreshold, breakdown.netZakatableWealth, breakdown.zakatDue),
                                "Cálculo de Zakat (BISMILLAH)\nBase Nisab: ${nisabLabel(nisabBasis)} (%.0f $curDisplay)\nPatrimonio neto: %.2f $curDisplay\nZakat estimado (2,5%%): %.2f $curDisplay\n(Herramienta educativa — consulte a un erudito)".format(breakdown.nisabThreshold, breakdown.netZakatableWealth, breakdown.zakatDue)
                            ),
                            arabicIndic
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(share, s.share))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.share)
                }
            }
        }
        item {
            Text(
                pickLang(
                    lang,
                    "أداة إرشادية تفترض تمام الحول القمري. تُدخل أسعار الذهب والفضة يدويًا. استشر عالمًا موثوقًا في المسائل المركّبة (الأسهم، العقارات، الديون طويلة الأجل).",
                    "Outil indicatif : suppose la détention pendant une année lunaire (Hawl). Les cours de l'or/argent sont saisis manuellement. Consultez un savant pour les cas complexes (actions, immobilier, dettes à long terme).",
                    "Educational estimate assuming one lunar year (Hawl). Gold/silver prices are entered manually. Consult a qualified scholar for complex assets.",
                    "Estimación educativa suponiendo un año lunar (Hawl). Los precios de oro y plata se ingresan manualmente. Consulte a un erudito para casos complejos."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (history.isNotEmpty() && viewModel != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hCount = history.size.formatLocalized(arabicIndic)
                    Text(
                        pickLang(lang, "السجل المحلي ($hCount)", "Historique local ($hCount)", "Local history ($hCount)", "Historial local ($hCount)"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { viewModel.clearZakatHistory() }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(pickLang(lang, "مسح", "Effacer", "Clear", "Borrar"))
                    }
                }
            }
            items(history.size, key = { it }) { idx ->
                val e = history[idx]
                val histCur = currencyLabel(e.currency)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "${formatLocalizedDigits(e.dateIso, arabicIndic)} · ${nisabLabel(NisabBasis.fromKey(e.nisabBasisKey))}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                formatLocalizedDigits(
                                    pickLang(
                                        lang,
                                        "الصافي: %.0f $histCur".format(e.netWealth),
                                        "Net : %.0f $histCur".format(e.netWealth),
                                        "Net: %.0f $histCur".format(e.netWealth),
                                        "Neto: %.0f $histCur".format(e.netWealth)
                                    ),
                                    arabicIndic
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ProvenancePill(text = formatLocalizedDigits("%.2f $histCur".format(e.zakatDue), arabicIndic))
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
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás")) }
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
                    text = pickLang(
                        lang,
                        "شفافية تعليمية: يطبّق التلوين التلقائي في القارئ قواعد بصرية استرشادية (الغنة نّ/مّ، القلقلة مع السكون، علامات المد). ولا يغني عن محرك تجويد معتمد أو التلقي عن معلم متقن.",
                        "Transparence pédagogique : la coloration automatique du lecteur applique des heuristiques visuelles indicatives (Ghunna نّ/مّ, Qalqala avec sukûn, signes de Madd). Elle ne remplace pas un moteur Tajwid complet ni l'apprentissage auprès d'un enseignant qualifié.",
                        "Educational note: automatic coloring uses visual heuristics (Ghunna نّ/مّ, Qalqala with sukun, Madd marks). It does not replace a full Tajwid engine or a qualified teacher.",
                        "Nota educativa: la coloración automática usa reglas visuales orientativas (Ghunna نّ/مّ, Qalqala con sukún, signos de Madd). No sustituye a un maestro cualificado."
                    ),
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
                            if (lang == AppLanguage.AR) rule.nameAr
                            else "${rule.nameAr} · ${if (lang == AppLanguage.FR) rule.nameFr else rule.nameEn}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(rule.colorHex)
                        )
                    }
                    Text(
                        when (lang) {
                            AppLanguage.AR -> rule.descAr
                            AppLanguage.FR -> rule.descFr
                            AppLanguage.EN, AppLanguage.ES -> rule.descEn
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
            TajwidMiniQuizCard(lang = lang, arabicIndic = arabicIndic)
        }
    }
}

@Composable
private fun TajwidMiniQuizCard(lang: AppLanguage, arabicIndic: Boolean) {
    val questions = remember(lang) {
        when (lang) {
            AppLanguage.AR -> listOf(
                Triple("أي حكم يُطبّق غنة بمقدار حركتين على نّ و مّ؟", listOf("القلقلة", "الغنة", "الإدغام بغير غنة"), 1),
                Triple("ما هي حروف القلقلة (الاهتزاز)؟", listOf("ق ط ب ج د", "ل ر", "ي ن م و"), 0),
                Triple("علامة المد تشير أساسًا إلى:", listOf("وقف واجب", "إطالة صوتية للحرف", "حذف الحركة"), 1),
            )
            AppLanguage.EN -> listOf(
                Triple("Which rule applies a 2-count nasalization on نّ and مّ?", listOf("Qalqala", "Ghunna", "Idgham without ghunna"), 1),
                Triple("Which letters belong to Qalqala (echo)?", listOf("ق ط ب ج د", "ل ر", "ي ن م و"), 0),
                Triple("A Madd mark primarily indicates:", listOf("Mandatory stop", "Vocalic elongation", "Vowel removal"), 1),
            )
            AppLanguage.ES -> listOf(
                Triple("¿Qué regla aplica una nasalización de 2 tiempos en نّ y مّ?", listOf("Qalqala", "Ghunna", "Idgham sin ghunna"), 1),
                Triple("¿Qué letras pertenecen al rebote (Qalqala)?", listOf("ق ط ب ج د", "ل ر", "ي ن م و"), 0),
                Triple("Un signo de Madd indica principalmente:", listOf("Pausa obligatoria", "Alargamiento vocálico", "Supresión de vocal"), 1),
            )
            AppLanguage.FR -> listOf(
                Triple("Quel phénomène applique un nasillement de 2 temps sur نّ et مّ ?", listOf("Qalqala", "Ghunna", "Idgham bilaghunna"), 1),
                Triple("Quelles lettres constituent la règle de Qalqala (rebond) ?", listOf("ق ط ب ج د", "ل ر", "ي ن م و"), 0),
                Triple("Un signe de Madd indique principalement :", listOf("Une pause obligatoire", "Un allongement vocalique", "Une suppression de voyelle"), 1),
            )
        }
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
            Text(
                pickLang(
                    lang,
                    "تدريب سريع — التعرّف على أحكام التجويد",
                    "Exercice rapide — Reconnaissance Tajwid",
                    "Quick Quiz — Tajwid Recognition",
                    "Ejercicio rápido — Reconocimiento de Tajwid"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (done) {
                val sFmt = score.formatLocalized(arabicIndic)
                val tFmt = questions.size.formatLocalized(arabicIndic)
                Text(
                    pickLang(
                        lang,
                        "النتيجة: $sFmt / $tFmt",
                        "Résultat : $sFmt / $tFmt",
                        "Score: $sFmt / $tFmt",
                        "Resultado: $sFmt / $tFmt"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { qIdx = 0; picked = null; score = 0 },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(pickLang(lang, "إعادة المحاولة", "Recommencer", "Restart", "Reintentar"))
                }
            } else {
                val (prompt, opts, correct) = questions[qIdx]
                Text(
                    "${(qIdx + 1).formatLocalized(arabicIndic)}/${questions.size.formatLocalized(arabicIndic)} · $prompt",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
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
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                            if (picked != null && idx == correct) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                if (picked != null) {
                    Button(
                        onClick = { qIdx++; picked = null },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (qIdx + 1 < questions.size) pickLang(lang, "السؤال التالي", "Question suivante", "Next question", "Siguiente pregunta")
                            else pickLang(lang, "عرض النتيجة", "Voir le score", "See score", "Ver resultado")
                        )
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
    language: AppLanguage = AppLanguage.AR,
    useArabicIndic: Boolean = (language == AppLanguage.AR),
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
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(language, "رجوع", "Retour", "Back", "Atrás")) }
                Text(s.memorization, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                pickLang(
                    language,
                    "متابعة تدريجية للحفظ (جزء عمّ والفاتحة). مراجعة متباعدة محلية بدون حساب.",
                    "Suivi progressif du Hifz (Juz Amma & Al-Fatiha). Révision espacée locale sans compte requis.",
                    "Progressive Hifz tracking (Juz Amma & Al-Fatiha). Local spaced review, no account required.",
                    "Seguimiento progresivo de Hifz (Juz Amma y Al-Fatiha). Repaso espaciado local sin cuenta."
                ),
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val numStr = surah.number.formatLocalized(useArabicIndic)
                            Text(
                                if (language == AppLanguage.AR) "$numStr. سورة ${surah.nameArabic}"
                                else "$numStr. ${surah.nameLatin} · ${surah.nameArabic}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${memorized.formatLocalized(useArabicIndic)} / ${surah.ayahCount.formatLocalized(useArabicIndic)} ${s.versesCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            IconButton(onClick = { viewModel.updateMemorization(surah.number, memorized - 1, surah.ayahCount, (prog?.masteryLevel ?: 1)) }) {
                                Icon(Icons.Filled.Remove, contentDescription = pickLang(language, "إنقاص", "Diminuer", "Decrease", "Disminuir"))
                            }
                            IconButton(onClick = { viewModel.updateMemorization(surah.number, memorized + 1, surah.ayahCount, (prog?.masteryLevel ?: 1) + 1) }) {
                                Icon(Icons.Filled.Add, contentDescription = pickLang(language, "زيادة", "Augmenter", "Increase", "Aumentar"))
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
    val lang = settings.language
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás")) }
                Text(s.radio, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        items(IslamicCatalog.radioStations, key = { it.id }) { st ->
            val sourceDisplay = if (lang == AppLanguage.AR) "إذاعات القرآن الموثقة" else st.source
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    viewModel.audio.playRadio(
                        if (lang == AppLanguage.AR) st.nameAr else st.nameLatin,
                        sourceDisplay,
                        st.streamUrl
                    )
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (lang == AppLanguage.AR) st.nameAr else "${st.nameLatin} · ${st.nameAr}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (lang != AppLanguage.AR) {
                            Text(
                                if (lang == AppLanguage.FR) st.descFr else st.descEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(sourceDisplay, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = s.play, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
