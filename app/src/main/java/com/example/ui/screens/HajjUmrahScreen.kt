package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.HajjDuaItem
import com.example.domain.HajjForm
import com.example.domain.HajjUmrahCatalog
import com.example.domain.HajjUmrahStateCodec
import com.example.domain.HajjUmrahTrackerState
import com.example.domain.PrayerTimeCalculator
import com.example.domain.RitualStep
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.components.SoberGeometricMotifOverlay
import com.example.ui.components.SoberScreenBackdrop
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReadingVisuals
import com.example.util.AndroidCompatHelper
import kotlin.math.roundToInt

@Composable
fun HajjUmrahScreen(
    settings: UserSettings,
    onSaveState: (HajjUmrahTrackerState) -> Unit,
    onOpenQibla: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val arabicUiFont = LocalReadingVisuals.current.arabicFontChoice.toFontFamily()
    val goldAccent = Color(0xFFD4AF37)
    val emeraldAccent = Color(0xFF4F9A7B)

    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters,
    ) { WorldRegionsCatalog.resolveActiveLocation(settings) }

    val distanceKm = remember(activeLoc.latitude, activeLoc.longitude) {
        PrayerTimeCalculator.distanceToKaabaKm(activeLoc.latitude, activeLoc.longitude).roundToInt()
    }
    val qiblaDeg = remember(activeLoc.latitude, activeLoc.longitude) {
        PrayerTimeCalculator.qiblaBearingDegrees(activeLoc.latitude, activeLoc.longitude).roundToInt()
    }
    val daysToHajj = remember(activeLoc.timeZoneId, settings.hijriOffsetDays) {
        HajjUmrahCatalog.daysUntilHajj(activeLoc.timeZoneId, settings.hijriOffsetDays)
    }

    val state = remember(settings.hajjUmrahStateJson) {
        HajjUmrahStateCodec.decode(settings.hajjUmrahStateJson)
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Omra, 1=Hajj, 2=Compteurs, 3=Miqats & Duas

    val copyText: (String) -> Unit = { txt ->
        context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText("hajj_dua", txt))
        Toast.makeText(
            context,
            pickLang(lang, "تم النسخ", "Copié", "Copied", "Copiado"),
            Toast.LENGTH_SHORT
        ).show()
    }

    SoberScreenBackdrop(darkImageRes = R.drawable.img_kaaba_night, darkAlpha = 0.22f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("hajj_back_btn"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"),
                            )
                        }
                        Column {
                            Text(
                                text = pickLang(lang, "الحج والعمرة", "Hajj & Omra", "Hajj & Umrah", "Hajj y Umrah"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = pickLang(lang, "دليل تفاعلي وفق السنة", "Guide interactif authentique", "Authentic step-by-step guide", "Guía auténtica paso a paso"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenQibla,
                        modifier = Modifier.testTag("hajj_qibla_btn"),
                    ) {
                        Icon(
                            Icons.Filled.Explore,
                            contentDescription = pickLang(lang, "القبلة", "Qibla", "Qibla", "Qibla"),
                            tint = goldAccent,
                        )
                    }
                }
            }

            // Hero Kaaba Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF0A0D10),
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kaaba_night),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.68f),
                        )
                        SoberGeometricMotifOverlay(
                            color = goldAccent,
                            alpha = 0.14f,
                            showBottomCorner = false,
                            modifier = Modifier.matchParentSize(),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF070A0D).copy(alpha = 0.90f),
                                            Color(0xFF070A0D).copy(alpha = 0.45f),
                                        )
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Mosque, contentDescription = null, tint = goldAccent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (daysToHajj == 0) {
                                        pickLang(lang, "أيام الحج المباركة", "Jours du Hajj en cours", "Hajj days in progress", "Días del Hajj en curso")
                                    } else {
                                        fmt(pickLang(lang, "يوم التروية بعد $daysToHajj يومًا", "Hajj (8 Dhul-Hijjah) dans $daysToHajj j", "Hajj (8 Dhul-Hijjah) in $daysToHajj d", "Hajj (8 Dhul-Hijjah) en $daysToHajj d"))
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = goldAccent,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.10f),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(pickLang(lang, "المسافة إلى الكعبة", "Distance Kaaba", "Distance to Kaaba", "Distancia Kaaba"), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.70f))
                                        Text(fmt("$distanceKm km"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.10f),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(pickLang(lang, "اتجاه القبلة", "Cap Qibla", "Qibla bearing", "Rumbo Qibla"), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.70f))
                                        Text(fmt("$qiblaDeg°"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = goldAccent)
                                    }
                                }
                            }
                            Text(
                                text = activeLoc.locationWithMosqueLabel(lang, arabicDigits),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Tabs
            item {
                val tabs = listOf(
                    pickLang(lang, "العمرة", "Omra", "Umrah", "Umrah"),
                    pickLang(lang, "الحج", "Hajj", "Hajj", "Hajj"),
                    pickLang(lang, "العدّاد", "Tawaf & Sa'y", "Counters", "Contadores"),
                    pickLang(lang, "المواقيت والأدعية", "Miqats & Duas", "Miqats & Duas", "Miqats y Duas"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.indices.toList()) { idx ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(tabs[idx], maxLines = 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hajj_tab_$idx"),
                        )
                    }
                }
            }

            when (selectedTab) {
                // TAB 0: UMRAH
                0 -> {
                    item {
                        val done = state.completedUmrahSteps.size
                        val total = HajjUmrahCatalog.UMRAH_STEPS.size
                        RitualProgressHeader(
                            title = pickLang(lang, "مراحل العمرة خطوة بخطوة", "Étapes de l'Omra pas à pas", "Umrah steps", "Pasos de la Umrah"),
                            done = done,
                            total = total,
                            fmt = fmt,
                            accent = goldAccent,
                        )
                    }
                    items(HajjUmrahCatalog.UMRAH_STEPS, key = { it.id }) { step ->
                        RitualStepCard(
                            step = step,
                            checked = step.id in state.completedUmrahSteps,
                            lang = lang,
                            arabicFont = arabicUiFont,
                            goldAccent = goldAccent,
                            emeraldAccent = emeraldAccent,
                            fmt = fmt,
                            onToggle = {
                                val next = if (step.id in state.completedUmrahSteps) {
                                    state.completedUmrahSteps - step.id
                                } else {
                                    state.completedUmrahSteps + step.id
                                }
                                onSaveState(state.copy(completedUmrahSteps = next))
                            },
                        )
                    }
                }

                // TAB 1: HAJJ
                1 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    pickLang(lang, "أنواع الحج", "Forme de Hajj", "Type of Hajj", "Modalidad de Hajj"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HajjForm.entries.forEach { form ->
                                        FilterChip(
                                            selected = state.currentForm == form,
                                            onClick = { onSaveState(state.copy(selectedHajjForm = form.id)) },
                                            label = { Text(pickLang(lang, form.labelAr, form.labelFr.substringBefore(" "), form.labelEn.substringBefore(" "), form.labelEs.substringBefore(" ")), maxLines = 1) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("hajj_form_${form.id}"),
                                        )
                                    }
                                }
                                val formDesc = when (state.currentForm) {
                                    HajjForm.TAMATTU -> pickLang(lang, "عمرة ثم تحلل، ثم حج في نفس السفر. عليه الهدي.", "Omra suivie d'une désacralisation, puis Hajj. Sacrifice (Hady) requis.", "Umrah, exit Ihram, then Hajj. Hady sacrifice required.", "Umrah, salir del Ihram y luego Hajj. Requiere sacrificio Hady.")
                                    HajjForm.QIRAN -> pickLang(lang, "جمع العمرة والحج بإحرام واحد دون تحلل بينهما. عليه الهدي.", "Omra et Hajj réunis en un seul Ihram. Sacrifice (Hady) requis.", "Umrah and Hajj combined in one Ihram. Hady sacrifice required.", "Umrah y Hajj juntos en un solo Ihram. Requiere sacrificio Hady.")
                                    HajjForm.IFRAD -> pickLang(lang, "الإحرام بالحج وحده دون عمرة ولا هدي واجب.", "Hajj seul sans Omra préalable et sans Hady obligatoire.", "Hajj alone without prior Umrah or obligatory Hady.", "Hajj solo sin Umrah previa ni Hady obligatorio.")
                                }
                                Text(formDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    item {
                        RitualProgressHeader(
                            title = pickLang(lang, "مناسك الحج (٨–١٣ ذو الحجة)", "Étapes du Hajj (8–13 Dhul-Hijjah)", "Hajj milestones (8–13 Dhul-Hijjah)", "Etapas del Hajj (8–13 Dhul-Hijjah)"),
                            done = state.completedHajjSteps.size,
                            total = HajjUmrahCatalog.HAJJ_STEPS.size,
                            fmt = fmt,
                            accent = goldAccent,
                        )
                    }

                    items(HajjUmrahCatalog.HAJJ_STEPS, key = { it.id }) { step ->
                        RitualStepCard(
                            step = step,
                            checked = step.id in state.completedHajjSteps,
                            lang = lang,
                            arabicFont = arabicUiFont,
                            goldAccent = goldAccent,
                            emeraldAccent = emeraldAccent,
                            fmt = fmt,
                            onToggle = {
                                val next = if (step.id in state.completedHajjSteps) {
                                    state.completedHajjSteps - step.id
                                } else {
                                    state.completedHajjSteps + step.id
                                }
                                onSaveState(state.copy(completedHajjSteps = next))
                            },
                        )
                    }
                }

                // TAB 2: LIVE TAWAF & SA'Y COUNTERS + PACKING CHECKLIST
                2 -> {
                    item {
                        LiveLapCounterCard(
                            title = pickLang(lang, "عدّاد الطواف (٧ أشواط)", "Compteur Tawaf (7 tours)", "Tawaf Counter (7 circuits)", "Contador Tawaf (7 vueltas)"),
                            subtitle = if (state.tawafCount >= 7) {
                                pickLang(lang, "اكتمل الطواف، صلّ ركعتين خلف المقام", "Tawaf terminé · Priez 2 rak'at", "Tawaf complete · Pray 2 rak'at", "Tawaf completo · Reza 2 rak'at")
                            } else {
                                pickLang(lang, "البدء والانتهاء عند الحجر الأسود", "Commence et finit à la Pierre Noire", "Starts & ends at the Black Stone", "Inicia y termina en la Piedra Negra")
                            },
                            count = state.tawafCount,
                            goldAccent = goldAccent,
                            emeraldAccent = emeraldAccent,
                            fmt = fmt,
                            addTag = "hajj_tawaf_add_btn",
                            resetTag = "hajj_tawaf_reset_btn",
                            onIncrement = {
                                if (state.tawafCount < 7) {
                                    val next = state.tawafCount + 1
                                    onSaveState(state.copy(tawafCount = next))
                                    if (settings.tasbihVibrate) {
                                        AndroidCompatHelper.triggerSoberHaptic(context, isStrong = next == 7)
                                    }
                                }
                            },
                            onReset = { onSaveState(state.copy(tawafCount = 0)) },
                        )
                    }
                    item {
                        LiveLapCounterCard(
                            title = pickLang(lang, "عدّاد السعي (الصفا والمروة)", "Compteur Sa'y (Safa–Marwa)", "Sa'y Counter (Safa–Marwa)", "Contador Sa'y (Safa–Marwa)"),
                            subtitle = if (state.saiCount >= 7) {
                                pickLang(lang, "اكتمل السعي عند المروة، انتقل للحلق أو التقصير", "Sa'y terminé à Marwa · Halq ou Taqsir", "Sa'y complete at Marwa · Trim/shave", "Sa'y completo en Marwa")
                            } else {
                                HajjUmrahCatalog.saiDirectionLabel(state.saiCount, lang.code)
                            },
                            count = state.saiCount,
                            goldAccent = goldAccent,
                            emeraldAccent = emeraldAccent,
                            fmt = fmt,
                            addTag = "hajj_sai_add_btn",
                            resetTag = "hajj_sai_reset_btn",
                            onIncrement = {
                                if (state.saiCount < 7) {
                                    val next = state.saiCount + 1
                                    onSaveState(state.copy(saiCount = next))
                                    if (settings.tasbihVibrate) {
                                        AndroidCompatHelper.triggerSoberHaptic(context, isStrong = next == 7)
                                    }
                                }
                            },
                            onReset = { onSaveState(state.copy(saiCount = 0)) },
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        pickLang(lang, "حقيبة الاستعداد للسفر", "Liste de préparation", "Packing checklist", "Lista de preparación"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        fmt("${state.checkedPackItems.size}/${HajjUmrahCatalog.PACKING_CHECKLIST.size}"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = goldAccent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                HajjUmrahCatalog.PACKING_CHECKLIST.forEach { entry ->
                                    val checked = entry.id in state.checkedPackItems
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                val next = if (checked) state.checkedPackItems - entry.id else state.checkedPackItems + entry.id
                                                onSaveState(state.copy(checkedPackItems = next))
                                            }
                                            .padding(horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(checked = checked, onCheckedChange = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            pickLang(lang, entry.labelAr, entry.labelFr, entry.labelEn, entry.labelEs),
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 3: MIQATS & DUAS
                3 -> {
                    item {
                        Text(
                            pickLang(lang, "المواقيت المكانية الخمسة", "Les 5 Miqats géographiques", "The 5 Miqats", "Los 5 Miqats"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    items(HajjUmrahCatalog.MIQATS, key = { it.id }) { m ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, goldAccent.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = goldAccent)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLanguage.AR) m.nameAr else m.nameLatin,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = if (lang == AppLanguage.AR) arabicUiFont else null,
                                    )
                                    Text(
                                        text = pickLang(lang, m.regionAr, m.regionFr, m.regionEn, m.regionEs),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = fmt("≈ ${m.distanceKmApprox} km"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = goldAccent,
                                )
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            pickLang(lang, "الأدعية والأذكار المأثورة", "Invocations authentiques", "Authentic invocations", "Súplicas auténticas"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    items(HajjUmrahCatalog.DUAS, key = { it.id }) { dua ->
                        HajjDuaCard(
                            dua = dua,
                            lang = lang,
                            arabicUiFont = arabicUiFont,
                            goldAccent = goldAccent,
                            onCopy = { copyText("${dua.arabic}\n${dua.transliteration}") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RitualProgressHeader(
    title: String,
    done: Int,
    total: Int,
    fmt: (String) -> String,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, accent.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(fmt("$done/$total"), style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { if (total > 0) done.toFloat() / total else 0f },
                color = accent,
                trackColor = accent.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )
        }
    }
}

@Composable
private fun RitualStepCard(
    step: RitualStep,
    checked: Boolean,
    lang: AppLanguage,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    goldAccent: Color,
    emeraldAccent: Color,
    fmt: (String) -> String,
    onToggle: () -> Unit,
) {
    val badgeColor = when (step.category) {
        "rukn" -> goldAccent
        "wajib" -> emeraldAccent
        else -> MaterialTheme.colorScheme.secondary
    }
    val badgeLabel = when (step.category) {
        "rukn" -> pickLang(lang, "ركن", "Pilier", "Pillar", "Pilar")
        "wajib" -> pickLang(lang, "واجب", "Obligatoire", "Obligatory", "Obligatorio")
        else -> pickLang(lang, "سنة", "Sunnah", "Sunnah", "Sunnah")
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (checked) badgeColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, if (checked) badgeColor.copy(alpha = 0.50f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("hajj_step_${step.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (checked) badgeColor else badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF0A0D10), modifier = Modifier.size(20.dp))
                } else {
                    Text(fmt("${step.order}"), fontWeight = FontWeight.Bold, color = badgeColor)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        pickLang(lang, step.dayLabelAr, step.dayLabelFr, step.dayLabelEn, step.dayLabelEs),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    pickLang(lang, step.titleAr, step.titleFr, step.titleEn, step.titleEs),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (lang == AppLanguage.AR) arabicFont else null,
                )
                Text(
                    pickLang(lang, step.summaryAr, step.summaryFr, step.summaryEn, step.summaryEs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    if (lang == AppLanguage.AR) step.sourceAr else step.sourceLatin,
                    style = MaterialTheme.typography.labelSmall,
                    color = goldAccent.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun LiveLapCounterCard(
    title: String,
    subtitle: String,
    count: Int,
    goldAccent: Color,
    emeraldAccent: Color,
    fmt: (String) -> String,
    addTag: String,
    resetTag: String,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
) {
    val complete = count >= 7
    val accent = if (complete) emeraldAccent else goldAccent
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = if (complete) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onReset, modifier = Modifier.testTag(resetTag)) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset")
                }
            }
            Text(
                text = fmt("$count / 7"),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..7) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (i <= count) accent else accent.copy(alpha = 0.16f)),
                    )
                }
            }
            Button(
                onClick = onIncrement,
                enabled = !complete,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A0D10)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag(addTag),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (complete) "7 / 7" else "+1", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HajjDuaCard(
    dua: HajjDuaItem,
    lang: AppLanguage,
    arabicUiFont: androidx.compose.ui.text.font.FontFamily,
    goldAccent: Color,
    onCopy: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    pickLang(lang, dua.titleAr, dua.titleFr, dua.titleEn, dua.titleEs),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = goldAccent,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = dua.arabic,
                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 32.sp),
                // Strictly reserve AmiriFontFamily for Quran verses (Qur'an 2:201)
                fontFamily = if (dua.isQuranVerse) AmiriFontFamily else arabicUiFont,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
            if (lang != AppLanguage.AR) {
                Text(dua.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(pickLang(lang, "", dua.fr, dua.en, dua.es), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                if (lang == AppLanguage.AR) dua.sourceAr else dua.sourceLatin,
                style = MaterialTheme.typography.labelSmall,
                color = goldAccent.copy(alpha = 0.85f),
            )
        }
    }
}
