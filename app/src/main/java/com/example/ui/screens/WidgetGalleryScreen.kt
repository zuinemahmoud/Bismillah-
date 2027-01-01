package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.components.formatLocalizedDigits
import com.example.widget.AdhkarWidgetProvider
import com.example.widget.AlFaqihWidgetProvider
import com.example.widget.HadithOfDayWidgetProvider
import com.example.widget.IstighfarWidgetProvider
import com.example.widget.PrayerCircleWidgetProvider
import com.example.widget.PrayerCompactWidgetProvider
import com.example.widget.PrayerWidgetProvider
import com.example.widget.QuranResumeWidgetProvider
import com.example.widget.ShortcutsWidgetProvider
import com.example.widget.TasbihWidgetProvider
import com.example.widget.WidgetStyleHelper
import kotlinx.coroutines.delay

private data class WidgetSpec(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val descEs: String,
    val sizeLabel: String,
    val providerClass: Class<*>,
)

private val BismillahWidgetSpecs = listOf(
    WidgetSpec(
        "prayer", "مواقيت الصلاة التفاعلي الزجاجي", "Widget Prière Glass Interactif", "Interactive Glass Prayer Widget", "Widget de Oración Cristal Interactivo",
        "شفاف بزخارف إسلامية متحركة، عدّ تنازلي مباشر بالثواني وأزرار سريعة (القرآن، القبلة، الرفيق، التسبيح، الشفافية والتحديث).",
        "Transparent avec motifs islamiques animés, compte à rebours en direct et raccourcis rapides.",
        "Transparent with animated Islamic motifs, live ticking countdown, and quick-action pills.",
        "Transparente con motivos islámicos animados, cuenta regresiva en vivo y accesos rápidos.",
        "4×2", PrayerWidgetProvider::class.java
    ),
    WidgetSpec(
        "quran", "متابعة قراءة القرآن", "Reprise Coran", "Quran Resume", "Continuar Corán",
        "شفاف بزخارف متحركة يظهر آخر سورة وآية والصفحة لحفص فقط مع فتح مباشر.",
        "Transparent avec motifs animés : dernière sourate et verset (page Hafs uniquement).",
        "Transparent with animated motifs: last Surah and verse (Hafs page only).",
        "Transparente con motivos animados: última sura y aleya (página Hafs únicamente).",
        "4×2", QuranResumeWidgetProvider::class.java
    ),
    WidgetSpec(
        "tasbih", "عداد الاستغفار والتسبيح", "Compteur d'Istighfar & Tasbih", "Istighfar & Tasbih Counter", "Contador de Istighfar y Tasbih",
        "أزرار +1 وتبديل الذكر (بما فيه الاستغفار ⇄) وإعادة الضبط (↺) تحفظ مباشرة في التطبيق.",
        "Boutons +1, changement de dhikr (dont Astaghfirullah ⇄) et remise à zéro (↺) synchronisés.",
        "+1, cycle dhikr (including Istighfar ⇄), and reset (↺) persisted immediately.",
        "Botones +1, cambiar dhikr (incluyendo Istighfar ⇄) y reiniciar (↺) guardados al instante.",
        "2×2", TasbihWidgetProvider::class.java
    ),
    WidgetSpec(
        "adhkar", "حصن المسلم · دعاء اليوم", "Hisn · Invocation du jour", "Hisn · Invocation of the Day", "Hisn · Súplica del día",
        "أذكار الصباح والمساء والنوم والدعاء مع مصدرها وزر التبديل (⇄) وترجمة اختيارية.",
        "Matin, soir, sommeil ou invocations avec source vérifiée, bouton ⇄ et traduction hors ligne.",
        "Morning, evening, sleep, or duas with verified citation, cycle button ⇄, and optional translation.",
        "Mañana, tarde, sueño o súplicas con fuente verificada, botón ⇄ y traducción sin conexión.",
        "4×2", AdhkarWidgetProvider::class.java
    ),
    WidgetSpec(
        "istighfar", "الاستغفار والهدف اليومي", "Istighfar & Objectif quotidien", "Istighfar & Daily Goal", "Istighfar y Meta diaria",
        "صيغ استغفار موثقة مع عدّاد يومي وهدف شخصي قابل للتعديل (33/100/500) وشريط تقدم.",
        "Formules d'istighfar vérifiées avec compteur quotidien, objectif personnel (33/100/500) et barre de progression.",
        "Verified Istighfar formulas with daily counter, personal goal (33/100/500), and progress bar.",
        "Fórmulas de Istighfar verificadas con contador diario, meta personal (33/100/500) y barra de progreso.",
        "3×2", IstighfarWidgetProvider::class.java
    ),
    WidgetSpec(
        "shortcuts", "اختصارات سريعة (6 وحدات)", "Raccourcis rapides (6 modules)", "Quick Shortcuts (6 modules)", "Accesos rápidos (6 módulos)",
        "وصول مباشر دون اتصال إلى القرآن، الصلاة، القبلة، الحصن، الاستغفار والتقويم.",
        "Accès direct hors ligne : Coran, Prières, Qibla, Hisn, Istighfar et Calendrier.",
        "Direct offline access: Quran, Prayers, Qibla, Hisn, Istighfar, and Calendar.",
        "Acceso directo sin conexión: Corán, Oración, Alquibla, Hisn, Istighfar y Calendario.",
        "4×2", ShortcutsWidgetProvider::class.java
    ),
    WidgetSpec(
        "faqih", "الوصول السريع للفقيه", "Accès rapide Al-Faqih", "Al-Faqih Quick Access", "Acceso rápido a Al-Faqih",
        "اختصار زجاجي مباشر دون تشغيل الميكروفون تلقائيًا.",
        "Raccourci vitré direct vers Al-Faqih (micro jamais activé seul).",
        "Direct glass shortcut to Al-Faqih (mic never starts automatically).",
        "Acceso directo de cristal a Al-Faqih (el micrófono nunca se activa solo).",
        "3×1", AlFaqihWidgetProvider::class.java
    ),
    WidgetSpec(
        "prayer_compact", "شريط الصلاة المدمج والعد التنازلي", "Bandeau Prière Compact", "Compact Prayer Progress Strip", "Barra Compacta de Oración",
        "شريط شفاف 4×1 يعرض الصلاة القادمة وشريط التقدم الذهبي وبطاقة التاريخ الهجري.",
        "Bandeau vitré 4×1 : prochaine prière, barre de progression dorée et date Hégirienne.",
        "4×1 split strip with next prayer, gold elapsed progress bar, and Hijri badge.",
        "Barra de cristal 4×1 con próxima oración, barra de progreso dorada y fecha hégira.",
        "4×1", PrayerCompactWidgetProvider::class.java
    ),
    WidgetSpec(
        "prayer_circle", "ساعة الصلاة الدائرية الزجاجية", "Horloge Circulaire Prière", "Circular Prayer Clock", "Reloj Circular de Oración",
        "ودجت دائري 3×3 مع حلقة تقدم ذهبية وساعة مباشرة وتاريخ هجري وزخارف متحركة.",
        "Widget circulaire 3×3 avec anneau doré de progression, heure en direct et date Hégirienne.",
        "3×3 circular glass clock with outer gold progress arc, live time, and Hijri date.",
        "Widget circular 3×3 con anillo dorado de progreso, hora en vivo y fecha hégira.",
        "3×3", PrayerCircleWidgetProvider::class.java
    ),
    WidgetSpec(
        "hadith_day", "حديث اليوم والتاريخ الهجري", "Hadith du jour & Date Hégirienne", "Hadith of the Day & Hijri Date", "Hadiz del día y Fecha Hégira",
        "يعرض حديثاً صحيحاً موثّقاً مع المصدر والدرجة والتاريخ الهجري وزر التبديل (⇄).",
        "Affiche un hadith vérifié avec recueil, numéro, degré d'authenticité et date hégirienne (bouton ⇄).",
        "Displays a verified hadith with collection, number, grading, and Hijri date (cycle button ⇄).",
        "Muestra un hadiz verificado con fuente, grado de autenticidad y fecha hégira (botón ⇄).",
        "4×2", HadithOfDayWidgetProvider::class.java
    ),
)

@Composable
fun WidgetGalleryScreen(
    lang: AppLanguage,
    settings: UserSettings = UserSettings(language = lang),
    prayerTimes: DailyPrayerTimes? = null,
    onSetOpacity: (Int) -> Unit = {},
    onSetThemeKey: (String) -> Unit = {},
    onSetAnimatedMotifs: (Boolean) -> Unit = {},
    onSetShowCountdownSeconds: (Boolean) -> Unit = {},
    onSetHighContrast: (Boolean) -> Unit = {},
    onSetTextScale: (Float) -> Unit = {},
    onRefreshWidgets: () -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var feedback by remember { mutableStateOf<String?>(null) }
    var selectedPreviewId by remember { mutableStateOf("prayer") }

    // Live countdown ticker inside the interactive studio preview (pauses when backgrounded)
    val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(1_000L)

    val infiniteTransition = rememberInfiniteTransition(label = "widget_motif_preview")
    val motifAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "motif_rotation"
    )
    val effectiveAngle = if (settings.widgetAnimatedMotifs) motifAngle else 0f

    val glassColor = when (settings.widgetThemeKey) {
        WidgetStyleHelper.THEME_MIDNIGHT -> Color(0xFF101B2E)
        WidgetStyleHelper.THEME_GOLD -> Color(0xFF3B2B14)
        WidgetStyleHelper.THEME_PEARL -> Color(0xFFF4EFE6)
        WidgetStyleHelper.THEME_OBSIDIAN_GOLD -> Color(0xFF171A24)
        else -> Color(0xFF0B4F3F)
    }
    val fgPrimary = if (settings.widgetThemeKey == WidgetStyleHelper.THEME_PEARL) Color(0xFF183229) else Color.White
    val fgAccent = if (settings.widgetThemeKey == WidgetStyleHelper.THEME_PEARL) Color(0xFF8C6214) else Color(0xFFDFB753)

    val arabicDigits = settings.useArabicIndicNumerals
    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters,
    ) { com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings) }
    val activeCity = remember(activeLoc) {
        com.example.data.catalog.CityPreset(
            id = settings.selectedCityId,
            nameAr = activeLoc.cityNameAr,
            nameLatin = activeLoc.cityNameLatin,
            country = activeLoc.countryNameLatin,
            latitude = activeLoc.latitude,
            longitude = activeLoc.longitude,
            timeZoneId = activeLoc.timeZoneId,
            defaultMethodId = settings.calculationMethodId,
        )
    }
    val nextPair = prayerTimes?.nextPrayer(nowMs)
    val remSec = if (nextPair != null) ((nextPair.second - nowMs).coerceAtLeast(0L) / 1000L) else 4952L
    val countdownText = formatLocalizedDigits("%02d:%02d:%02d".format(remSec / 3600, (remSec % 3600) / 60, remSec % 60), arabicDigits)
    val shortCountdownText = formatLocalizedDigits(
        if (lang == AppLanguage.AR) "${remSec / 3600} س ${(remSec % 3600) / 60} د"
        else "${remSec / 3600}h ${(remSec % 3600) / 60}m",
        arabicDigits
    )
    val nextLabel = when (nextPair?.first) {
        PrayerName.FAJR -> pickLang(lang, "الفجر", "Fajr", "Fajr", "Fajr")
        PrayerName.DHUHR -> pickLang(lang, "الظهر", "Dhuhr", "Dhuhr", "Dhuhr")
        PrayerName.ASR -> pickLang(lang, "العصر", "Asr", "Asr", "Asr")
        PrayerName.MAGHRIB -> pickLang(lang, "المغرب", "Maghrib", "Maghrib", "Maghrib")
        PrayerName.ISHA -> pickLang(lang, "العشاء", "Isha", "Isha", "Isha")
        else -> pickLang(lang, "الظهر", "Dhuhr", "Dhuhr", "Dhuhr")
    }
    val nextTimeText = formatLocalizedDigits(
        if (nextPair != null) prayerTimes.formatTimeLocalized(nextPair.second, settings.use24HourFormat, lang.code) else "12:30",
        arabicDigits
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 1.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"))
                }
                Icon(Icons.Filled.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = pickLang(lang, "استوديو ودجات الشاشة الرئيسية", "Studio de Widgets", "Widget Studio", "Estudio de Widgets"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    onRefreshWidgets()
                    feedback = pickLang(lang, "تم تحديث جميع الودجات فورًا.", "Tous les widgets ont été actualisés.", "All widgets refreshed.", "Todos los widgets actualizados.")
                }) {
                    Icon(Icons.Filled.Refresh, contentDescription = pickLang(lang, "تحديث", "Actualiser", "Refresh", "Actualizar"))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live interactive preview switcher (all LOT 4 sizes & modules)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val previewTabs = listOf(
                        "prayer" to pickLang(lang, "الصلاة ٤×٢", "Prière 4×2", "Prayer 4×2", "Oración 4×2"),
                        "prayer_compact" to pickLang(lang, "مدمج ٤×١", "Compact 4×1", "Compact 4×1", "Compacto 4×1"),
                        "prayer_circle" to pickLang(lang, "دائري ٣×٣", "Circulaire 3×3", "Circle 3×3", "Circular 3×3"),
                        "istighfar" to pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar"),
                        "adhkar" to pickLang(lang, "الحصن", "Hisn", "Hisn", "Hisn"),
                        "shortcuts" to pickLang(lang, "اختصارات", "Raccourcis", "Shortcuts", "Accesos"),
                    )
                    previewTabs.forEach { (id, label) ->
                        FilterChip(
                            selected = selectedPreviewId == id,
                            onClick = { selectedPreviewId = id },
                            label = { Text(label) },
                            modifier = Modifier.testTag("preview_tab_$id")
                        )
                    }
                }
            }

            // Live interactive glass preview over wallpaper image
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (selectedPreviewId == "prayer_circle") 216.dp else 176.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .testTag("widget_live_preview")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_dawn),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Simulated translucent widget sitting over home wallpaper
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassColor.copy(alpha = settings.widgetOpacityPercent / 100f))
                    ) {
                        // Rotating Islamic 8-point star geometric motif
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width * 0.16f, size.height * 0.30f)
                            val radius = size.minDimension * 0.42f
                            rotate(degrees = effectiveAngle, pivot = center) {
                                drawCircle(
                                    color = fgAccent.copy(alpha = 0.25f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 2f)
                                )
                                drawRect(
                                    color = fgAccent.copy(alpha = 0.30f),
                                    topLeft = Offset(center.x - radius * 0.7f, center.y - radius * 0.7f),
                                    size = androidx.compose.ui.geometry.Size(radius * 1.4f, radius * 1.4f),
                                    style = Stroke(width = 2f)
                                )
                                rotate(degrees = 45f, pivot = center) {
                                    drawRect(
                                        color = fgPrimary.copy(alpha = 0.24f),
                                        topLeft = Offset(center.x - radius * 0.7f, center.y - radius * 0.7f),
                                        size = androidx.compose.ui.geometry.Size(radius * 1.4f, radius * 1.4f),
                                        style = Stroke(width = 2f)
                                    )
                                }
                            }
                        }

                        // Specular hairline frame
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                1.2.dp,
                                Brush.linearGradient(listOf(fgAccent.copy(alpha = 0.65f), fgPrimary.copy(alpha = 0.25f)))
                            )
                        ) {
                            when (selectedPreviewId) {
                                "istighfar" -> {
                                    val formula = IstighfarWidgetProvider.formulaAt(settings.istighfarPhraseIndex)
                                    val pct = IstighfarWidgetProvider.progressPercent(settings.istighfarCount, settings.istighfarTarget) / 100f
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar"), color = fgAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(formatLocalizedDigits(pickLang(lang, "الهدف ${settings.istighfarTarget}", "But ${settings.istighfarTarget}", "Goal ${settings.istighfarTarget}", "Meta ${settings.istighfarTarget}"), arabicDigits), color = fgAccent, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text(formula.arabic, color = fgPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(formatLocalizedDigits("${settings.istighfarCount} / ${settings.istighfarTarget}", arabicDigits), color = fgPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                        androidx.compose.material3.LinearProgressIndicator(
                                            progress = { pct },
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                                            color = fgAccent,
                                            trackColor = fgPrimary.copy(alpha = 0.22f)
                                        )
                                        Text(
                                            if (lang == AppLanguage.AR) "${formula.sourceAr} · ${formula.noteAr}" else "${formula.sourceLatin} · ${pickLang(lang, formula.noteAr, formula.noteFr, formula.noteEn, formula.noteEs)}",
                                            color = fgPrimary.copy(alpha = 0.85f),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                "adhkar" -> {
                                    val sample = remember { IslamicCatalogExtras.allAdhkar.firstOrNull() }
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(pickLang(lang, "حصن المسلم · أذكار الصباح", "Hisn · Invocation du jour", "Hisn · Invocation of the day", "Hisn · Súplica del día"), color = fgAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text("⇄", color = fgAccent, style = MaterialTheme.typography.labelLarge)
                                        }
                                        Text(sample?.arabic ?: "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", color = fgPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                        if (lang != AppLanguage.AR && sample != null) {
                                            Text(if (lang == AppLanguage.FR) sample.fr else sample.en, color = fgPrimary.copy(alpha = 0.82f), style = MaterialTheme.typography.labelSmall, maxLines = 2)
                                        }
                                        Text(sample?.sourceLabel(lang, arabicDigits) ?: "", color = fgAccent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                                "shortcuts" -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(pickLang(lang, "بِسْمِ اللَّهِ · اختصارات سريعة", "BISMILLAH · Raccourcis", "BISMILLAH · Shortcuts", "BISMILLAH · Accesos"), color = fgAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        val row1 = listOf(
                                            pickLang(lang, "القرآن", "Coran", "Quran", "Corán"),
                                            pickLang(lang, "الصلاة", "Prières", "Prayers", "Oración"),
                                            pickLang(lang, "القبلة", "Qibla", "Qibla", "Alquibla"),
                                        )
                                        val row2 = listOf(
                                            pickLang(lang, "الحصن", "Hisn", "Hisn", "Hisn"),
                                            pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar"),
                                            pickLang(lang, "التقويم", "Calendrier", "Calendar", "Calendario"),
                                        )
                                        listOf(row1, row2).forEach { itemsRow ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                itemsRow.forEach { label ->
                                                    Surface(
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = fgPrimary.copy(alpha = 0.16f)
                                                    ) {
                                                        Text(label, color = fgPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                "prayer_compact" -> {
                                    val previewProg = prayerTimes?.let { WidgetStyleHelper.computeElapsedProgressPercent(it, nowMs) / 100f } ?: 0.58f
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("$nextLabel · $nextTimeText", color = fgPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(if (settings.widgetShowCountdownSeconds) countdownText else shortCountdownText, color = fgAccent, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            }
                                            androidx.compose.material3.LinearProgressIndicator(
                                                progress = { previewProg },
                                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                                                color = fgAccent,
                                                trackColor = fgPrimary.copy(alpha = 0.22f)
                                            )
                                            Text(activeLoc.locationWithMosqueLabel(lang, arabicDigits), color = fgPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = fgAccent.copy(alpha = 0.25f),
                                            border = BorderStroke(0.8.dp, fgAccent.copy(alpha = 0.7f))
                                        ) {
                                            Text(pickLang(lang, "هجري", "Hégire", "Hijri", "Hégira"), color = fgAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp))
                                        }
                                    }
                                }
                                "prayer_circle" -> {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        val previewProg = prayerTimes?.let { WidgetStyleHelper.computeElapsedProgressPercent(it, nowMs) / 100f } ?: 0.62f
                                        Canvas(Modifier.size(164.dp)) {
                                            drawArc(color = fgPrimary.copy(alpha = 0.22f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 8.dp.toPx()))
                                            drawArc(color = fgAccent, startAngle = -90f, sweepAngle = 360f * previewProg, useCenter = false, style = Stroke(width = 8.dp.toPx()))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("$nextLabel · $nextTimeText", color = fgAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(if (settings.widgetShowCountdownSeconds) countdownText else shortCountdownText, color = fgPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                            Text(activeLoc.locationWithMosqueLabel(lang, arabicDigits), color = fgPrimary.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                else -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = pickLang(
                                                    lang,
                                                    "بِسْمِ اللَّهِ · ${activeCity.nameAr}",
                                                    "BISMILLAH · ${activeCity.nameLatin}",
                                                    "BISMILLAH · ${activeCity.nameLatin}",
                                                    "BISMILLAH · ${activeCity.nameLatin}"
                                                ),
                                                color = fgAccent,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text("◐  ⟳", color = fgPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "$nextLabel · $nextTimeText",
                                                color = fgPrimary,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = fgAccent.copy(alpha = 0.26f),
                                                border = BorderStroke(0.8.dp, fgAccent.copy(alpha = 0.75f))
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        pickLang(lang, "المتبقي", "Reste", "Left", "Restante"),
                                                        color = fgAccent,
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                    Text(
                                                        text = if (settings.widgetShowCountdownSeconds) countdownText else shortCountdownText,
                                                        color = fgPrimary,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        val previewProg = prayerTimes?.let {
                                            WidgetStyleHelper.computeElapsedProgressPercent(it, nowMs) / 100f
                                        } ?: 0.58f
                                        androidx.compose.material3.LinearProgressIndicator(
                                            progress = { previewProg },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = fgAccent,
                                            trackColor = fgPrimary.copy(alpha = 0.22f),
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(
                                                pickLang(lang, "القرآن", "Coran", "Quran", "Corán"),
                                                pickLang(lang, "القبلة", "Qibla", "Qibla", "Alquibla"),
                                                pickLang(lang, "الحصن", "Hisn", "Hisn", "Hisn"),
                                                pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar")
                                            ).forEach { label ->
                                                Surface(
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = fgPrimary.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        color = fgPrimary,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(vertical = 5.dp),
                                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                        maxLines = 1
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
            }

            // Glass Customization Controls
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            pickLang(lang, "تخصيص الشفافية والمظهر والزخارف", "Transparence, style & motifs", "Transparency, style & motifs", "Transparencia, estilo y motivos"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pickLang(lang, "كثافة الزجاج (الشفافية)", "Opacité du verre", "Glass opacity", "Opacidad del cristal"), style = MaterialTheme.typography.bodySmall)
                            Text(formatLocalizedDigits("${settings.widgetOpacityPercent}%", arabicDigits), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.widgetOpacityPercent.toFloat(),
                            onValueChange = { onSetOpacity(it.toInt()) },
                            valueRange = 10f..95f,
                            modifier = Modifier.testTag("widget_opacity_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WidgetStyleHelper.OPACITY_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = settings.widgetOpacityPercent in (preset - 5)..(preset + 5),
                                    onClick = { onSetOpacity(preset) },
                                    label = { Text(formatLocalizedDigits("$preset%", arabicDigits)) }
                                )
                            }
                        }

                        Text(pickLang(lang, "لون الزجاج", "Teinte du verre", "Glass tint", "Tono del cristal"), style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val themes = listOf(
                                WidgetStyleHelper.THEME_EMERALD to pickLang(lang, "زمردي", "Émeraude", "Emerald", "Esmeralda"),
                                WidgetStyleHelper.THEME_OBSIDIAN_GOLD to pickLang(lang, "أوبسيديان ذهبي", "Obsidienne Or", "Obsidian Gold", "Obsidiana Dorado"),
                                WidgetStyleHelper.THEME_MIDNIGHT to pickLang(lang, "ليلي", "Nuit", "Midnight", "Medianoche"),
                                WidgetStyleHelper.THEME_GOLD to pickLang(lang, "ذهبي", "Doré", "Gold", "Dorado"),
                                WidgetStyleHelper.THEME_PEARL to pickLang(lang, "لؤلؤي", "Perle", "Pearl", "Perla"),
                            )
                            themes.forEach { (key, label) ->
                                FilterChip(
                                    selected = settings.widgetThemeKey == key,
                                    onClick = { onSetThemeKey(key) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("widget_theme_$key")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pickLang(lang, "زخارف إسلامية متحركة", "Motifs islamiques animés", "Animated Islamic motifs", "Motivos islámicos animados"), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    pickLang(lang, "دوران لطيف للنجمة الثمانية داخل الودجت", "Rotation douce de l'étoile géométrique", "Gentle geometric star rotation", "Rotación suave de la estrella geométrica"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.widgetAnimatedMotifs,
                                onCheckedChange = onSetAnimatedMotifs,
                                modifier = Modifier.testTag("widget_anim_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pickLang(lang, "عدّ تنازلي مباشر بالثواني", "Compte à rebours en direct (sec)", "Live ticking countdown (sec)", "Cuenta regresiva en vivo (seg)"), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    pickLang(lang, "يعرض الوقت المتبقي بدقة دون استهلاك البطارية", "Temps restant exact sans drainer la batterie", "Exact remaining time without battery drain", "Tiempo restante exacto sin consumir batería"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.widgetShowCountdownSeconds,
                                onCheckedChange = onSetShowCountdownSeconds,
                                modifier = Modifier.testTag("widget_countdown_switch")
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pickLang(lang, "وضع التباين العالي للودجات", "Mode contraste élevé widgets", "High contrast widgets mode", "Modo alto contraste widgets"), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    pickLang(lang, "زيادة التباين ووضوح النصوص والألوان", "Augmenter le contraste et la lisibilité", "Boost text contrast and legibility", "Aumentar contraste y legibilidad"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.widgetHighContrast,
                                onCheckedChange = onSetHighContrast,
                                modifier = Modifier.testTag("widget_high_contrast_switch")
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pickLang(lang, "حجم خط الودجت", "Taille du texte widgets", "Widget text scale", "Escala de texto widgets"), style = MaterialTheme.typography.bodySmall)
                            Text(formatLocalizedDigits("${(settings.widgetTextScale * 100).toInt()}%", arabicDigits), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.widgetTextScale,
                            onValueChange = onSetTextScale,
                            valueRange = 0.85f..1.35f,
                            modifier = Modifier.testTag("widget_text_scale_slider")
                        )
                    }
                }
            }

            feedback?.let { msg ->
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            items(BismillahWidgetSpecs, key = { it.id }) { spec ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pickLang(lang, spec.titleAr, spec.titleFr, spec.titleEn, spec.titleEs),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    text = formatLocalizedDigits(spec.sizeLabel, arabicDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = formatLocalizedDigits(pickLang(lang, spec.descAr, spec.descFr, spec.descEn, spec.descEs), arabicDigits),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (com.example.util.AndroidCompatHelper.canPinWidgets(context)) {
                                        val cn = ComponentName(context, spec.providerClass)
                                        val ok = com.example.util.AndroidCompatHelper.requestPinAppWidget(context, cn)
                                        feedback = if (ok) {
                                            pickLang(lang, "تم إرسال طلب إضافة الودجت للنظام.", "Demande d'ajout envoyée.", "Pin request sent.", "Solicitud de fijación enviada.")
                                        } else {
                                            pickLang(lang, "أضفه يدويًا: اضغط مطولًا على الشاشة الرئيسية ← الودجات.", "Ajoutez-le depuis Widgets.", "Add manually from Widgets.", "Añádelo manualmente desde Widgets.")
                                        }
                                    } else {
                                        feedback = pickLang(lang, "أضفه يدويًا من قائمة الودجات على الشاشة الرئيسية.", "Ajoutez-le depuis Widgets.", "Add manually from Widgets.", "Añádelo manualmente desde Widgets.")
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("pin_widget_${spec.id}")
                            ) {
                                Icon(Icons.Filled.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pickLang(lang, "تثبيت على الشاشة", "Épingler", "Pin Widget", "Fijar widget"))
                            }

                            OutlinedButton(
                                onClick = {
                                    onRefreshWidgets()
                                    feedback = pickLang(lang, "تم التحديث.", "Actualisé.", "Updated.", "Actualizado.")
                                }
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = pickLang(lang, "تحديث", "Actualiser", "Refresh", "Actualizar"), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
