package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserSettings
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale

private data class IslamicCalendarEvent(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val hijriLabelAr: String,
    val hijriLabelFr: String,
    val hijriLabelEn: String,
    val hijriLabelEs: String,
    val categoryKey: String, // "landmark", "fast", "obligation", "virtue", "eid"
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val descEs: String,
    val refAr: String,
    val refLatin: String,
) {
    fun title(lang: AppLanguage): String = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun hijriLabel(lang: AppLanguage, arabicIndic: Boolean): String =
        formatLocalizedDigits(pickLang(lang, hijriLabelAr, hijriLabelFr, hijriLabelEn, hijriLabelEs), arabicIndic)

    fun categoryLabel(lang: AppLanguage): String = when (categoryKey) {
        "fast" -> pickLang(lang, "صيام", "Jeûne", "Fasting", "Ayuno")
        "obligation" -> pickLang(lang, "فريضة", "Obligation", "Obligation", "Obligación")
        "virtue" -> pickLang(lang, "فضل وأجر", "Mérite", "Virtue", "Mérito")
        "eid" -> pickLang(lang, "عيد", "Fête", "Eid", "Festividad")
        else -> pickLang(lang, "معلم زمني", "Repère", "Milestone", "Hito")
    }

    fun desc(lang: AppLanguage): String = pickLang(lang, descAr, descFr, descEn, descEs)
    fun reference(lang: AppLanguage, arabicIndic: Boolean): String =
        formatLocalizedDigits(if (lang == AppLanguage.AR) refAr else refLatin, arabicIndic)
}

private val islamicKeyEvents = listOf(
    IslamicCalendarEvent(
        id = "muharram_1",
        titleAr = "رأس السنة الهجرية",
        titleFr = "Nouvel An Hégirien",
        titleEn = "Islamic New Year",
        titleEs = "Año Nuevo Islámico",
        hijriLabelAr = "١ محرم",
        hijriLabelFr = "1 Mouharram",
        hijriLabelEn = "1 Muharram",
        hijriLabelEs = "1 Muharram",
        categoryKey = "landmark",
        descAr = "بداية السنة القمرية الهجرية في التقويم الإسلامي.",
        descFr = "Début de l'année lunaire islamique (réf. Hégire).",
        descEn = "Beginning of the Islamic lunar year (Hijri reference).",
        descEs = "Inicio del año lunar islámico (referencia de la Hégira).",
        refAr = "التقويم الهجري",
        refLatin = "Hijri Calendar"
    ),
    IslamicCalendarEvent(
        id = "ashura",
        titleAr = "يوم عاشوراء (صيام مستحب)",
        titleFr = "Jour d'Achoura (jeûne recommandé)",
        titleEn = "Day of Ashura (recommended fast)",
        titleEs = "Día de Ashura (ayuno recomendado)",
        hijriLabelAr = "١٠ محرم",
        hijriLabelFr = "10 Mouharram",
        hijriLabelEn = "10 Muharram",
        hijriLabelEs = "10 Muharram",
        categoryKey = "fast",
        descAr = "صيام مستحب، ويُستحب صيام التاسع معه مخالفةً.",
        descFr = "Jeûne recommandé (avec le 9 Mouharram pour se distinguer).",
        descEn = "Recommended fast (along with 9 Muharram).",
        descEs = "Ayuno recomendado (junto con el 9 de Muharram).",
        refAr = "صحيح مسلم ١١٣٤ / ١١٦٢",
        refLatin = "Sahih Muslim 1134 / 1162"
    ),
    IslamicCalendarEvent(
        id = "ramadan",
        titleAr = "بداية شهر رمضان المبارك",
        titleFr = "Début du mois de Ramadan",
        titleEn = "Start of Ramadan",
        titleEs = "Inicio del mes de Ramadán",
        hijriLabelAr = "١ رمضان",
        hijriLabelFr = "1 Ramadan",
        hijriLabelEn = "1 Ramadan",
        hijriLabelEs = "1 Ramadán",
        categoryKey = "obligation",
        descAr = "صيام الشهر الفضيل فريضة، ويُثبت برؤية الهلال المعتمدة محليًا.",
        descFr = "Jeûne obligatoire du mois béni (dépend de l'observation lunaire locale).",
        descEn = "Obligatory fast of the blessed month (confirmed by local moon sighting).",
        descEs = "Ayuno obligatorio del mes bendito (según el avistamiento lunar local).",
        refAr = "القرآن الكريم ٢:١٨٣-١٨٥",
        refLatin = "Quran 2:183-185"
    ),
    IslamicCalendarEvent(
        id = "laylat_qadr",
        titleAr = "العشر الأواخر وليلة القدر",
        titleFr = "Dix dernières nuits (Laylat al-Qadr)",
        titleEn = "Last Ten Nights (Laylat al-Qadr)",
        titleEs = "Últimas diez noches (Laylat al-Qadr)",
        hijriLabelAr = "٢١-٢٩ رمضان",
        hijriLabelFr = "21-29 Ramadan",
        hijriLabelEn = "21-29 Ramadan",
        hijriLabelEs = "21-29 Ramadán",
        categoryKey = "virtue",
        descAr = "تُتحرّى ليلة القدر في الليالي الوترية من العشر الأواخر.",
        descFr = "À rechercher dans les nuits impaires des dix dernières nuits.",
        descEn = "To be sought in the odd nights of the last ten nights.",
        descEs = "A buscar en las noches impares de las últimas diez noches.",
        refAr = "صحيح البخاري ٢٠١٧",
        refLatin = "Sahih Al-Bukhari 2017"
    ),
    IslamicCalendarEvent(
        id = "eid_fitr",
        titleAr = "عيد الفطر المبارك",
        titleFr = "Aïd al-Fitr",
        titleEn = "Eid al-Fitr",
        titleEs = "Eid al-Fitr",
        hijriLabelAr = "١ شوال",
        hijriLabelFr = "1 Chawwal",
        hijriLabelEn = "1 Shawwal",
        hijriLabelEs = "1 Shawwal",
        categoryKey = "eid",
        descAr = "عيد الفطر السعيد؛ ويحرم صيام يوم العيد.",
        descFr = "Fête de la rupture du jeûne ; jeûne interdit ce jour.",
        descEn = "Festival of breaking the fast; fasting is prohibited on Eid day.",
        descEs = "Fiesta de fin de ayuno; está prohibido ayunar ese día.",
        refAr = "صحيح البخاري ١٩٩١",
        refLatin = "Sahih Al-Bukhari 1991"
    ),
    IslamicCalendarEvent(
        id = "shawwal_6",
        titleAr = "ست من شوال",
        titleFr = "Six jours de Chawwal",
        titleEn = "Six Days of Shawwal",
        titleEs = "Seis días de Shawwal",
        hijriLabelAr = "٢-٣٠ شوال",
        hijriLabelFr = "2-30 Chawwal",
        hijriLabelEn = "2-30 Shawwal",
        hijriLabelEs = "2-30 Shawwal",
        categoryKey = "fast",
        descAr = "صيام ستة أيام مستحبة من شهر شوال بعد عيد الفطر.",
        descFr = "Jeûne surérogatoire recommandé après l'Aïd al-Fitr.",
        descEn = "Recommended voluntary fast of six days after Eid al-Fitr.",
        descEs = "Ayuno voluntario recomendado de seis días tras Eid al-Fitr.",
        refAr = "صحيح مسلم ١١٦٤",
        refLatin = "Sahih Muslim 1164"
    ),
    IslamicCalendarEvent(
        id = "arafat",
        titleAr = "يوم عرفة",
        titleFr = "Jour d'Arafat",
        titleEn = "Day of Arafah",
        titleEs = "Día de Arafah",
        hijriLabelAr = "٩ ذو الحجة",
        hijriLabelFr = "9 Dhou al-Hijja",
        hijriLabelEn = "9 Dhul-Hijjah",
        hijriLabelEs = "9 Dhul-Hiyyah",
        categoryKey = "fast",
        descAr = "صيامه مستحب ومؤكد لغير الحاج.",
        descFr = "Jeûne fortement recommandé pour les non-pèlerins.",
        descEn = "Strongly recommended fast for non-pilgrims.",
        descEs = "Ayuno muy recomendado para quienes no peregrinan.",
        refAr = "صحيح مسلم ١١٦٢",
        refLatin = "Sahih Muslim 1162"
    ),
    IslamicCalendarEvent(
        id = "eid_adha",
        titleAr = "عيد الأضحى المبارك",
        titleFr = "Aïd al-Adha",
        titleEn = "Eid al-Adha",
        titleEs = "Eid al-Adha",
        hijriLabelAr = "١٠ ذو الحجة",
        hijriLabelFr = "10 Dhou al-Hijja",
        hijriLabelEn = "10 Dhul-Hijjah",
        hijriLabelEs = "10 Dhul-Hiyyah",
        categoryKey = "eid",
        descAr = "عيد الأضحى وأيام التشريق (١١-١٣ ذو الحجة).",
        descFr = "Fête du sacrifice (et jours de Tachriq 11-13 Dhou al-Hijja).",
        descEn = "Festival of sacrifice (followed by Tashriq days 11-13 Dhul-Hijjah).",
        descEs = "Fiesta del sacrificio (y días de Tashriq 11-13 Dhul-Hiyyah).",
        refAr = "صحيح مسلم ١١٤١",
        refLatin = "Sahih Muslim 1141"
    ),
    IslamicCalendarEvent(
        id = "white_days",
        titleAr = "الأيام البيض",
        titleFr = "Jours blancs (Ayyam al-Bid)",
        titleEn = "White Days (Ayyam al-Bid)",
        titleEs = "Días Blancos (Ayyam al-Bid)",
        hijriLabelAr = "١٣ و١٤ و١٥ كل شهر",
        hijriLabelFr = "13, 14 et 15 / mois",
        hijriLabelEn = "13th, 14th & 15th / month",
        hijriLabelEs = "13, 14 y 15 / mes",
        categoryKey = "fast",
        descAr = "ثلاثة أيام مستحب صيامها من كل شهر هجري.",
        descFr = "Trois jours de jeûne recommandés chaque mois lunaire.",
        descEn = "Three recommended days of fasting every lunar month.",
        descEs = "Tres días recomendados de ayuno en cada mes lunar.",
        refAr = "صحيح البخاري ١٩٨١",
        refLatin = "Sahih Al-Bukhari 1981"
    ),
    IslamicCalendarEvent(
        id = "mon_thu",
        titleAr = "الاثنين والخميس",
        titleFr = "Lundis et Jeudis",
        titleEn = "Mondays & Thursdays",
        titleEs = "Lunes y Jueves",
        hijriLabelAr = "كل أسبوع",
        hijriLabelFr = "Chaque semaine",
        hijriLabelEn = "Weekly",
        hijriLabelEs = "Cada semana",
        categoryKey = "fast",
        descAr = "صيام تطوع اقتداءً بسنة النبي ﷺ.",
        descFr = "Jeûne surérogatoire pratiqué par le Prophète ﷺ.",
        descEn = "Voluntary Sunnah fast observed by the Prophet ﷺ.",
        descEs = "Ayuno voluntario practicado por el Profeta ﷺ.",
        refAr = "سنن الترمذي ٧٤٧",
        refLatin = "Jami' at-Tirmidhi 747"
    ),
)

@Composable
fun IslamicCalendarScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onNavigateRoute: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
    val context = LocalContext.current
    var viewMode by remember { mutableIntStateOf(0) } // 0=Events, 1=30 days, 2=Fasts

    val calAdjusted = remember(settings.hijriOffsetDays) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
    }
    val hijriRaw = remember { PrayerTimeCalculator.gregorianToHijri() }
    val hijriAdjusted = remember(settings.hijriOffsetDays) { PrayerTimeCalculator.gregorianToHijri(calAdjusted) }
    val gregFormatted = remember(lang, arabicIndic) {
        formatLocalizedDigits(
            DateFormat.getDateInstance(DateFormat.FULL, Locale.forLanguageTag(lang.code)).format(Calendar.getInstance().time),
            arabicIndic
        )
    }

    val isWhiteDay = hijriAdjusted.day in 13..15
    val dayOfWeek = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) }
    val isMonOrThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
    val next30Days = remember(settings.hijriOffsetDays, lang, arabicIndic) {
        val df = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag(lang.code))
        (0..29).map { offset ->
            val g = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset) }
            val hCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset + settings.hijriOffsetDays) }
            val h = PrayerTimeCalculator.gregorianToHijri(hCal)
            val dow = g.get(Calendar.DAY_OF_WEEK)
            Triple(formatLocalizedDigits(df.format(g.time), arabicIndic), h, dow)
        }
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_card_sira_lantern,
        darkAlpha = 0.24f,
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calendar_back_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás")
                        )
                    }
                    Text(s.hijriCalendar, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = {
                    val todayFmt = hijriAdjusted.format(lang.code, arabicIndic)
                    val offsetFmt = settings.hijriOffsetDays.formatLocalized(arabicIndic)
                    val exportText = buildString {
                        appendLine(pickLang(lang, "التقويم الهجري — بسم الله", "Calendrier Hégirien — BISMILLAH", "Hijri Calendar — BISMILLAH", "Calendario Hégira — BISMILLAH"))
                        appendLine(
                            pickLang(
                                lang,
                                "اليوم (التعديل $offsetFmt يوم): $todayFmt",
                                "Aujourd'hui (ajusté $offsetFmt j) : $todayFmt",
                                "Today (offset $offsetFmt d): $todayFmt",
                                "Hoy (ajuste $offsetFmt d): $todayFmt"
                            )
                        )
                        appendLine(
                            pickLang(
                                lang,
                                "ملاحظة: التواريخ تقديرية حسابيًا وتُثبت بالرؤية الشرعية المحلية للهلال.",
                                "Note : dates estimées par calcul tabulaire ; confirmez selon l'observation lunaire locale.",
                                "Note: tabular calculation; confirm with local moon sighting.",
                                "Nota: cálculo tabular; confirmar según avistamiento lunar local."
                            )
                        )
                        appendLine()
                        islamicKeyEvents.forEach { ev ->
                            appendLine("• ${ev.title(lang)} (${ev.hijriLabel(lang, arabicIndic)}) — ${ev.reference(lang, arabicIndic)}")
                        }
                    }
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, exportText)
                    }
                    context.startActivity(
                        Intent.createChooser(
                            share,
                            pickLang(lang, "مشاركة المناسبات", "Exporter les événements", "Export events", "Exportar eventos")
                        )
                    )
                }) {
                    Icon(Icons.Filled.Share, contentDescription = s.share)
                }
            }
        }

        // Hero Date Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        Text(
                            text = hijriAdjusted.format(lang.code, arabicIndic),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = gregFormatted.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                    if (isWhiteDay || isMonOrThu) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = when {
                                    isWhiteDay && isMonOrThu -> pickLang(
                                        lang,
                                        "اليوم: يوم أبيض + الاثنين/الخميس (صيام مستحب)",
                                        "Aujourd'hui : Jour blanc + Lundi/Jeudi (jeûne recommandé)",
                                        "Today: White Day + Mon/Thu (recommended fast)",
                                        "Hoy: Día blanco + Lunes/Jueves (ayuno recomendado)"
                                    )
                                    isWhiteDay -> pickLang(
                                        lang,
                                        "اليوم: من الأيام البيض (اليوم ${hijriAdjusted.day.formatLocalized(arabicIndic)})",
                                        "Aujourd'hui : Jour blanc (${hijriAdjusted.day.formatLocalized(arabicIndic)}e jour lunaire)",
                                        "Today: White Day (lunar day ${hijriAdjusted.day.formatLocalized(arabicIndic)})",
                                        "Hoy: Día blanco (día lunar ${hijriAdjusted.day.formatLocalized(arabicIndic)})"
                                    )
                                    else -> pickLang(
                                        lang,
                                        "اليوم: الاثنين/الخميس (صيام مستحب)",
                                        "Aujourd'hui : Lundi/Jeudi (jeûne recommandé)",
                                        "Today: Monday/Thursday (recommended fast)",
                                        "Hoy: Lunes/Jueves (ayuno recomendado)"
                                    )
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick links to Ramadan & Hajj/Omra modules (+ Special Ramadan banner when near/active)
        item {
            val activeLoc = remember(settings.selectedCityId, settings.useCustomLocation, settings.customTimeZoneId) {
                com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
            }
            val nowMs = remember { System.currentTimeMillis() }
            val fallbackTimes = remember(nowMs, activeLoc.timeZoneId) {
                com.example.domain.DailyPrayerTimes(
                    imsakMillis = nowMs,
                    fajrMillis = nowMs,
                    sunriseMillis = nowMs,
                    dhuhrMillis = nowMs,
                    asrMillis = nowMs,
                    maghribMillis = nowMs,
                    ishaMillis = nowMs,
                    iftarMillis = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                    method = com.example.domain.PrayerMethod.MWL,
                )
            }
            val ramadanMoment = remember(settings.hijriOffsetDays, activeLoc.timeZoneId) {
                com.example.domain.RamadanCalculator.computeMoment(
                    prayerTimes = fallbackTimes,
                    nowMs = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                    hijriOffsetDays = settings.hijriOffsetDays,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (com.example.domain.RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)) {
                    com.example.ui.components.SpecialRamadanBanner(
                        ramadanMoment = ramadanMoment,
                        lang = lang,
                        useArabicIndic = arabicIndic,
                        onOpenRamadan = { onNavigateRoute("ramadan") },
                        onOpenRamadanGuide = { onNavigateRoute("ramadan_guide") },
                        onOpenLearning = { onNavigateRoute("learning") },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onNavigateRoute("ramadan") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("calendar_open_ramadan_btn"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(pickLang(lang, "رمضان", "Ramadan", "Ramadan", "Ramadán"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onNavigateRoute("hajj_umrah") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("calendar_open_hajj_btn"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(pickLang(lang, "الحج والعمرة", "Hajj & Omra", "Hajj & Umrah", "Hajj y Umrah"), maxLines = 1)
                    }
                }
            }
        }

        // Manual lunar observation correction card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        pickLang(
                            lang,
                            "تعديل يدوي (الرؤية الهلالية)",
                            "Correction manuelle (observation lunaire)",
                            "Manual Adjustment (Moon Sighting)",
                            "Ajuste manual (avistamiento lunar)"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                        val rawHijriStr = hijriRaw.format(lang.code, arabicIndic)
                        Text(
                            pickLang(
                                lang,
                                "التاريخ المحسوب: $rawHijriStr. يمكنك تعديله أدناه لمطابقة الإعلان الرسمي المحلي للهلال.",
                                "Date calculée (tabulaire) : $rawHijriStr. Ajustez ci-dessous si l'annonce officielle locale (ex. Ministère des Habous) diffère.",
                                "Tabular date: $rawHijriStr. Adjust below if your local official moon sighting differs.",
                                "Fecha tabular: $rawHijriStr. Ajusta abajo si el anuncio lunar oficial local difiere."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.setHijriOffsetDays(settings.hijriOffsetDays - 1) },
                            enabled = settings.hijriOffsetDays > -2,
                            modifier = Modifier.testTag("hijri_offset_minus")
                        ) {
                            Icon(
                                Icons.Filled.Remove,
                                contentDescription = pickLang(lang, "إنقاص يوم", "Retirer 1 jour", "Subtract 1 day", "Restar 1 día"),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(pickLang(lang, "-١ ي".let { formatLocalizedDigits("-1", arabicIndic) + " ي" }, "-1 j", "-1 d", "-1 d"))
                        }
                        Text(
                            text = if (settings.hijriOffsetDays == 0) {
                                pickLang(lang, "${0.formatLocalized(arabicIndic)} يوم", "0 jour", "0 days", "0 días")
                            } else {
                                val sign = if (settings.hijriOffsetDays > 0) "+" else ""
                                val num = formatLocalizedDigits("$sign${settings.hijriOffsetDays}", arabicIndic)
                                pickLang(lang, "$num يوم", "$num j", "$num d", "$num d")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = { viewModel.setHijriOffsetDays(settings.hijriOffsetDays + 1) },
                            enabled = settings.hijriOffsetDays < 2,
                            modifier = Modifier.testTag("hijri_offset_plus")
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = pickLang(lang, "إضافة يوم", "Ajouter 1 jour", "Add 1 day", "Sumar 1 día"),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(pickLang(lang, "${formatLocalizedDigits("+1", arabicIndic)} ي", "+1 j", "+1 d", "+1 d"))
                        }
                    }
                }
            }
        }

        // Configurable Islamic calendar & fasting reminders
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        pickLang(
                            lang,
                            "تذكيرات المناسبات الهجرية",
                            "Rappels des dates islamiques",
                            "Islamic Calendar Reminders",
                            "Recordatorios del calendario islámico"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        pickLang(
                            lang,
                            "التواريخ المرتبطة برؤية الهلال (رمضان، الأعياد، عرفة) تقديرية حتى الإعلان الرسمي المحلي.",
                            "Les dates liées à la nouvelle lune (Ramadan, Aïd, Arafat) sont marquées comme estimées jusqu'à confirmation officielle locale.",
                            "Moon-dependent dates (Ramadan, Eid, Arafah) remain estimates until confirmed locally.",
                            "Las fechas ligadas a la luna nueva (Ramadán, Eid, Arafah) son estimadas hasta su confirmación local."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CalendarToggleRow(
                        pickLang(lang, "بداية رمضان (رؤية الهلال)", "Début du Ramadan (obs. lunaire)", "Start of Ramadan (moon sighting)", "Inicio de Ramadán (avistamiento)"),
                        settings.eventRemindRamadan
                    ) { viewModel.setEventReminders(ramadan = it) }
                    CalendarToggleRow(
                        pickLang(lang, "السحور والإفطار (خلال رمضان)", "Suhur & Iftar (pendant Ramadan)", "Suhoor & Iftar (during Ramadan)", "Suhoor e Iftar (durante Ramadán)"),
                        settings.eventRemindSuhurIftar
                    ) { viewModel.setEventReminders(suhurIftar = it) }
                    CalendarToggleRow(
                        pickLang(lang, "عيد الفطر وعيد الأضحى", "Aïd al-Fitr & Aïd al-Adha (obs. lunaire)", "Eid al-Fitr & Eid al-Adha", "Eid al-Fitr y Eid al-Adha"),
                        settings.eventRemindEid
                    ) { viewModel.setEventReminders(eid = it) }
                    CalendarToggleRow(
                        pickLang(lang, "عرفة وعاشوراء", "Arafat & Achoura", "Arafah & Ashura", "Arafah y Ashura"),
                        settings.eventRemindArafatAshura
                    ) { viewModel.setEventReminders(arafatAshura = it) }
                    CalendarToggleRow(
                        pickLang(lang, "الأيام البيض والاثنين والخميس", "Jours blancs & Lundis/Jeudis", "White Days & Mon/Thu", "Días Blancos y Lunes/Jueves"),
                        settings.eventRemindFastingDays
                    ) { viewModel.setEventReminders(fastingDays = it) }
                }
            }
        }

        // View Mode Selector
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    pickLang(lang, "المناسبات", "Événements", "Events", "Eventos"),
                    pickLang(lang, "${30.formatLocalized(arabicIndic)} يومًا", "30 jours", "30 days", "30 días"),
                    pickLang(lang, "أيام الصيام", "Jeûnes", "Fasts", "Ayunos"),
                ).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = viewMode == idx,
                        onClick = { viewMode = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("calendar_mode_$idx")
                    )
                }
            }
        }

        when (viewMode) {
            1 -> {
                item {
                    Text(
                        pickLang(
                            lang,
                            "الأيام الثلاثون القادمة (تقدير حسابي يُثبت بالرؤية المحلية)",
                            "Prochains 30 jours (estimations tabulaires — à confirmer par observation lunaire locale)",
                            "Next 30 days (tabular estimates — confirm with local moon sighting)",
                            "Próximos 30 días (estimación tabular — confirmar según avistamiento local)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(next30Days.indices.toList(), key = { it }) { i ->
                    val (gregStr, hDate, dow) = next30Days[i]
                    val white = hDate.day in 13..15
                    val monThu = dow == Calendar.MONDAY || dow == Calendar.THURSDAY
                    val fri = dow == Calendar.FRIDAY
                    val badge = when {
                        fri -> pickLang(lang, "الجمعة", "Jumu'ah", "Jumu'ah", "Yumu'ah")
                        white && monThu -> pickLang(lang, "أيام بيض + ن/خ", "Jour blanc + L/J", "White Day + M/T", "Día blanco + L/J")
                        white -> pickLang(lang, "يوم أبيض", "Jour blanc", "White Day", "Día blanco")
                        monThu -> pickLang(lang, "صيام سنة", "Jeûne Sunna", "Sunnah Fast", "Ayuno Sunnah")
                        else -> ""
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (i == 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(if (i == 0) 1.dp else 0.5.dp, if (i == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hDate.format(lang.code, arabicIndic), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(gregStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (badge.isNotEmpty()) ProvenancePill(text = badge)
                        }
                    }
                }
            }
            2 -> {
                items(islamicKeyEvents.filter { it.categoryKey in setOf("fast", "obligation", "virtue") }, key = { it.id }) { ev ->
                    CalendarEventCard(ev = ev, lang = lang, arabicIndic = arabicIndic)
                }
            }
            else -> {
                items(islamicKeyEvents, key = { it.id }) { ev ->
                    CalendarEventCard(ev = ev, lang = lang, arabicIndic = arabicIndic)
                }
            }
        }
    }
    }
}

@Composable
private fun CalendarEventCard(ev: IslamicCalendarEvent, lang: AppLanguage, arabicIndic: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ev.title(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (lang != AppLanguage.AR) {
                        Text(ev.titleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                ProvenancePill(text = ev.hijriLabel(lang, arabicIndic))
            }
            Text(ev.desc(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${ev.categoryLabel(lang)} · ${ev.reference(lang, arabicIndic)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun CalendarToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
