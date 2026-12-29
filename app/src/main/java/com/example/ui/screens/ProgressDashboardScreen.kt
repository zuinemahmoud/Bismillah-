package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.domain.ProgressDashboardBuilder
import com.example.domain.ProgressHistoryCodec
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.BarDatum
import com.example.ui.components.HorizontalStatBar
import com.example.ui.components.PrayerHeatmapMatrix
import com.example.ui.components.RoundedBarChart
import com.example.ui.components.SoberGeometricMotifOverlay
import com.example.ui.theme.LocalReadingVisuals
import com.example.util.ProgressSummaryShareHelper
import kotlin.math.roundToInt

/**
 * Full spiritual progress dashboard featuring animated Jetpack Compose charts for:
 * 1) Régularité des prières (5×N heatmap, daily bar chart, per-prayer consistency bars)
 * 2) Dhikrs quotidiens (daily count vs goal threshold chart, streak, average)
 * 3) Récits & lecture du Coran (stories ring X/25, daily pages/stories chart, Khatma bar)
 * Strictly backed by real user-logged DataStore & Room data — zero mock/simulated numbers.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressDashboardScreen(
    settings: UserSettings,
    encyclopediaReadProphetIds: Set<String>,
    onTogglePrayerChecked: (String) -> Unit,
    onQuickIstighfarPlusOne: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onBack: () -> Unit,
    onSetPrayerForDate: (isoDate: String, prayerKey: String, checked: Boolean) -> Unit = { _, _, _ -> },
    onUpdateDhikrTarget: (Int) -> Unit = {},
    onUpdateQuranGoalPages: (Int) -> Unit = {},
    onSetMuteAllNotifications: (Boolean) -> Unit = {},
) {
    BackHandler { onBack() }
    val lang = settings.language
    val s = LocalStrings.current
    val context = LocalContext.current
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { convertDigits(it, arabicDigits) }
    val isDark = LocalReadingVisuals.current.isDark

    val goldAccent = Color(0xFFD4AF37)
    val emeraldAccent = Color(0xFF34A87F)
    val skyAccent = Color(0xFF5FA8D3)

    var windowDays by remember { mutableIntStateOf(7) }
    var quranChartMode by remember { mutableStateOf("stories") } // "stories" | "pages"
    var editingPrayerIsoDate by remember { mutableStateOf<String?>(null) }
    var showDhikrGoalDialog by remember { mutableStateOf(false) }
    var showQuranGoalDialog by remember { mutableStateOf(false) }

    val snapshot = remember(
        settings.progressHistoryJson,
        settings.istighfarHistoryJson,
        settings.dailyPrayersChecked,
        settings.istighfarCount,
        settings.istighfarTarget,
        settings.tasbihCount,
        settings.pagesReadToday,
        settings.totalPagesRead,
        settings.dailyGoalPages,
        settings.khatmaCount,
        settings.readQuranStoryIds,
        encyclopediaReadProphetIds,
        windowDays,
        lang,
    ) {
        ProgressDashboardBuilder.buildSnapshot(
            settings = settings,
            encyclopediaReadProphetIds = encyclopediaReadProphetIds,
            windowDays = windowDays,
            lang = lang,
        )
    }

    val prayerLabel: (String) -> String = { key ->
        when (key) {
            "FAJR" -> s.fajr
            "DHUHR" -> s.dhuhr
            "ASR" -> s.asr
            "MAGHRIB" -> s.maghrib
            "ISHA" -> s.isha
            else -> key
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Image(
            painter = painterResource(
                id = if (isDark) R.drawable.img_bg_dark_motif else R.drawable.img_bg_geometric_lattice
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isDark) 0.45f else 0.06f),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("progress_dashboard_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dashboard_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás"),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(lang, "لوحة التقدّم", "Tableau de bord", "Progress Dashboard", "Panel de progreso"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "الصلوات · الأذكار · قصص القرآن",
                                "Prières · Dhikrs · Récits du Coran",
                                "Prayers · Dhikr · Quran Stories",
                                "Oraciones · Dhikr · Relatos del Corán"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = {
                            ProgressSummaryShareHelper.shareVisualSummary(
                                context = context,
                                snapshot = snapshot,
                                lang = lang,
                                useArabicDigits = arabicDigits,
                                dateLabel = ProgressDashboardBuilder.currentIsoDate(),
                            )
                        },
                        modifier = Modifier.testTag("dashboard_share_summary_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = pickLang(lang, "مشاركة الملخص", "Partager le bilan", "Share summary", "Compartir resumen"),
                            tint = goldAccent,
                        )
                    }
                }
            }

            // Period Switcher (7 jours / 30 jours)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = windowDays == 7,
                        onClick = { windowDays = 7 },
                        label = { Text(fmt(pickLang(lang, "٧ أيام", "7 jours", "7 days", "7 días"))) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_period_7d"),
                    )
                    FilterChip(
                        selected = windowDays == 30,
                        onClick = { windowDays = 30 },
                        label = { Text(fmt(pickLang(lang, "٣٠ يومًا", "30 jours", "30 days", "30 días"))) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_period_30d"),
                    )
                }
            }

            // Hero Overview Card with 3 Animated Rings
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_overview_card"),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_mosque_dawn),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(if (isDark) 0.25f else 0.10f),
                        )
                        SoberGeometricMotifOverlay(
                            color = goldAccent,
                            alpha = 0.16f,
                            showBottomCorner = true,
                            modifier = Modifier.matchParentSize(),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.88f),
                                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.94f else 0.96f),
                                        )
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = pickLang(
                                    lang,
                                    "ملخص اليوم والمواظبة",
                                    "Vue d'ensemble du jour",
                                    "Today's Snapshot",
                                    "Resumen de hoy"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Top,
                            ) {
                                AnimatedProgressRing(
                                    progress = snapshot.todayPrayersCount / 5f,
                                    valueText = fmt("${snapshot.todayPrayersCount}/5"),
                                    sublabel = fmt("${(snapshot.prayerRegularityFraction * 100f).roundToInt()}%"),
                                    label = pickLang(lang, "الصلوات", "Prières", "Prayers", "Oraciones"),
                                    accentColor = goldAccent,
                                    ringSize = 86.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                AnimatedProgressRing(
                                    progress = (snapshot.todayDhikrCount.toFloat() / snapshot.dhikrDailyTarget.toFloat()).coerceIn(0f, 1f),
                                    valueText = fmt("${snapshot.todayDhikrCount}"),
                                    sublabel = fmt("/ ${snapshot.dhikrDailyTarget}"),
                                    label = pickLang(lang, "الأذكار", "Dhikrs", "Dhikr", "Dhikr"),
                                    accentColor = emeraldAccent,
                                    ringSize = 86.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                AnimatedProgressRing(
                                    progress = (snapshot.storiesReadTotal.toFloat() / snapshot.storiesCatalogTotal.toFloat()).coerceIn(0f, 1f),
                                    valueText = fmt("${snapshot.storiesReadTotal}"),
                                    sublabel = fmt("/ ${snapshot.storiesCatalogTotal}"),
                                    label = pickLang(lang, "قصص القرآن", "Récits Coran", "Stories", "Relatos"),
                                    accentColor = skyAccent,
                                    ringSize = 86.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Honest empty-history hint
            if (!snapshot.hasAnyHistory) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = goldAccent)
                            Text(
                                text = pickLang(
                                    lang,
                                    "تُملأ الرسوم البيانية تلقائيًا وبصدق كلما سجّلت صلواتك أو قرأت القصص والقرآن أو سبّحت.",
                                    "Les graphiques se remplissent automatiquement à mesure que vous cochez vos prières, lisez des récits et récitez vos dhikrs (aucune donnée fictive).",
                                    "Charts fill automatically as you check prayers, read Quran stories, and recite dhikr (no mock data).",
                                    "Los gráficos se llenan automáticamente al registrar oraciones, relatos y dhikr (sin datos ficticios)."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 1. RÉGULARITÉ DES PRIÈRES
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_prayers_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = goldAccent.copy(alpha = 0.14f),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(Icons.Filled.Mosque, contentDescription = null, tint = goldAccent, modifier = Modifier.padding(9.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pickLang(lang, "المواظبة على الصلاة", "Régularité des prières", "Prayer Consistency", "Regularidad de oración"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = fmt(
                                        pickLang(
                                            lang,
                                            "${snapshot.totalPrayersCompleted}/${windowDays * 5} صلاة · سلسلة ${snapshot.prayerStreakDays} يوم",
                                            "${snapshot.totalPrayersCompleted}/${windowDays * 5} prières · Série ${snapshot.prayerStreakDays} j",
                                            "${snapshot.totalPrayersCompleted}/${windowDays * 5} prayers · Streak ${snapshot.prayerStreakDays}d",
                                            "${snapshot.totalPrayersCompleted}/${windowDays * 5} oraciones · Racha ${snapshot.prayerStreakDays}d"
                                        )
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = fmt("${(snapshot.prayerRegularityFraction * 100f).roundToInt()}%"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = goldAccent,
                            )
                        }

                        // Interactive quick-check row for today's 5 prayers
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = pickLang(lang, "تسجيل صلوات اليوم", "Cocher les prières du jour", "Log today's prayers", "Registrar hoy"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ProgressHistoryCodec.FIVE_PRAYERS.forEach { pKey ->
                                    val checked = pKey in settings.dailyPrayersChecked
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (checked) goldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            if (checked) 1.2.dp else 0.7.dp,
                                            if (checked) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clickable { onTogglePrayerChecked(pKey) }
                                            .testTag("dashboard_check_prayer_${pKey.lowercase()}"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Filled.Check,
                                                contentDescription = prayerLabel(pKey),
                                                tint = if (checked) goldAccent else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = prayerLabel(pKey).take(4),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Heatmap Matrix (5 prayers × 7/30 days) — tap any day to adjust past prayers
                        PrayerHeatmapMatrix(
                            dayPoints = snapshot.dayPoints,
                            prayerLabel = prayerLabel,
                            accentColor = goldAccent,
                            useArabicDigits = arabicDigits,
                            onDayClick = { day -> editingPrayerIsoDate = day.isoDate },
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = pickLang(
                                    lang,
                                    "اضغط على أي يوم لتصحيح صلواته.",
                                    "Touchez un jour dans la grille pour corriger.",
                                    "Tap any day in the grid to adjust prayers.",
                                    "Toca un día para corregir oraciones."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    val yesterday = snapshot.dayPoints.getOrNull((snapshot.dayPoints.lastIndex - 1).coerceAtLeast(0))
                                    editingPrayerIsoDate = yesterday?.isoDate ?: ProgressDashboardBuilder.currentIsoDate()
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_edit_past_prayers_btn"),
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "تعديل يوم", "Corriger", "Edit day", "Corregir"))
                            }
                        }

                        // Per-prayer breakdown bars
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            snapshot.perPrayerStats.forEach { stat ->
                                HorizontalStatBar(
                                    label = prayerLabel(stat.prayerKey),
                                    valueText = fmt("${stat.completedDays}/${stat.totalDays} (${(stat.rateFraction * 100f).roundToInt()}%)"),
                                    fraction = stat.rateFraction,
                                    accentColor = goldAccent,
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onNavigateRoute("prayer") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Filled.Mosque, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(pickLang(lang, "فتح مواقيت الصلاة", "Voir les horaires de prière", "Open prayer times", "Ver horarios"))
                        }
                    }
                }
            }

            // 2. DHIKRS QUOTIDIENS
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.9.dp, emeraldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_dhikr_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = emeraldAccent.copy(alpha = 0.14f),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(Icons.Filled.TouchApp, contentDescription = null, tint = emeraldAccent, modifier = Modifier.padding(9.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pickLang(lang, "الأذكار والاستغفار اليومي", "Dhikrs quotidiens", "Daily Dhikr", "Dhikr diario"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = fmt(
                                        pickLang(
                                            lang,
                                            "الإجمالي: ${snapshot.totalDhikrInWindow} · المتوسّط: ${snapshot.averageDhikrPerActiveDay}/يوم",
                                            "Total : ${snapshot.totalDhikrInWindow} · Moy. ${snapshot.averageDhikrPerActiveDay}/j",
                                            "Total: ${snapshot.totalDhikrInWindow} · Avg ${snapshot.averageDhikrPerActiveDay}/day",
                                            "Total: ${snapshot.totalDhikrInWindow} · Prom. ${snapshot.averageDhikrPerActiveDay}/día"
                                        )
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = fmt("${snapshot.dhikrGoalDays}/${windowDays}"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = emeraldAccent,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MiniMetricChip(
                                title = pickLang(lang, "السلسلة", "Série", "Streak", "Racha"),
                                value = fmt("${snapshot.dhikrStreakDays} " + pickLang(lang, "يوم", "j", "d", "d")),
                                accent = emeraldAccent,
                                modifier = Modifier.weight(1f),
                            )
                            MiniMetricChip(
                                title = pickLang(lang, "أعلى يوم", "Record", "Peak day", "Máximo"),
                                value = fmt("${snapshot.dhikrPeakDayCount}"),
                                accent = emeraldAccent,
                                modifier = Modifier.weight(1f),
                            )
                            MiniMetricChip(
                                title = pickLang(lang, "الهدف ✎", "Objectif ✎", "Goal ✎", "Meta ✎"),
                                value = fmt("${snapshot.dhikrDailyTarget}"),
                                accent = goldAccent,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showDhikrGoalDialog = true }
                                    .testTag("dashboard_edit_dhikr_goal_btn"),
                            )
                        }

                        RoundedBarChart(
                            data = snapshot.dayPoints.map { day ->
                                BarDatum(
                                    label = if (windowDays > 10) day.dayNumberLabel else day.shortLabel,
                                    value = day.dhikrCount,
                                    highlight = day.dhikrCount >= day.dhikrTarget && day.dhikrTarget > 0,
                                    isToday = day.isToday,
                                )
                            },
                            accentColor = emeraldAccent,
                            highlightColor = goldAccent,
                            goalValue = snapshot.dhikrDailyTarget,
                            goalLabel = fmt(
                                pickLang(
                                    lang,
                                    "الهدف اليومي: ${snapshot.dhikrDailyTarget}",
                                    "Objectif quotidien : ${snapshot.dhikrDailyTarget}",
                                    "Daily goal: ${snapshot.dhikrDailyTarget}",
                                    "Meta diaria: ${snapshot.dhikrDailyTarget}"
                                )
                            ),
                            useArabicDigits = arabicDigits,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onQuickIstighfarPlusOne,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_istighfar_plus_btn"),
                            ) {
                                Text(pickLang(lang, "ذكر (+١)", "Dhikr (+1)", "Dhikr (+1)", "Dhikr (+1)"), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onNavigateRoute("istighfar") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar"))
                            }
                            OutlinedButton(
                                onClick = { onNavigateRoute("tasbih") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(s.tasbih)
                            }
                        }
                    }
                }
            }

            // 3. RÉCITS & LECTURE DU CORAN
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.9.dp, skyAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_stories_card"),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_card_desert_stars),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(if (isDark) 0.16f else 0.06f),
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = skyAccent.copy(alpha = 0.14f),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = skyAccent, modifier = Modifier.padding(9.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pickLang(lang, "قصص القرآن والقراءة", "Récits & lecture du Coran", "Quran Stories & Reading", "Relatos y lectura"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = fmt(
                                            pickLang(
                                                lang,
                                                "${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} قصة · ${snapshot.totalQuranPagesInWindow} صفحة",
                                                "${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} récits · ${snapshot.totalQuranPagesInWindow} pages",
                                                "${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} stories · ${snapshot.totalQuranPagesInWindow} pages",
                                                "${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} relatos · ${snapshot.totalQuranPagesInWindow} páginas"
                                            )
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AnimatedProgressRing(
                                    progress = snapshot.storiesReadTotal.toFloat() / snapshot.storiesCatalogTotal.toFloat(),
                                    valueText = fmt("${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}"),
                                    label = "",
                                    accentColor = skyAccent,
                                    ringSize = 58.dp,
                                    strokeWidth = 6.dp,
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                FilterChip(
                                    selected = quranChartMode == "stories",
                                    onClick = { quranChartMode = "stories" },
                                    label = { Text(pickLang(lang, "قصص الأنبياء", "Récits lus", "Stories read", "Relatos leídos")) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                FilterChip(
                                    selected = quranChartMode == "pages",
                                    onClick = { quranChartMode = "pages" },
                                    label = { Text(pickLang(lang, "صفحات القرآن", "Pages du Coran", "Quran pages", "Páginas")) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                OutlinedButton(
                                    onClick = { showQuranGoalDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("dashboard_edit_quran_goal_btn"),
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(fmt("${snapshot.quranDailyGoalPages} p/j"))
                                }
                            }

                            if (quranChartMode == "stories") {
                                RoundedBarChart(
                                    data = snapshot.dayPoints.map { day ->
                                        BarDatum(
                                            label = if (windowDays > 10) day.dayNumberLabel else day.shortLabel,
                                            value = day.storiesReadCount,
                                            highlight = day.storiesReadCount > 0,
                                            isToday = day.isToday,
                                        )
                                    },
                                    accentColor = skyAccent,
                                    highlightColor = goldAccent,
                                    useArabicDigits = arabicDigits,
                                )
                            } else {
                                RoundedBarChart(
                                    data = snapshot.dayPoints.map { day ->
                                        BarDatum(
                                            label = if (windowDays > 10) day.dayNumberLabel else day.shortLabel,
                                            value = day.quranPages,
                                            highlight = day.quranPages >= snapshot.quranDailyGoalPages,
                                            isToday = day.isToday,
                                        )
                                    },
                                    accentColor = skyAccent,
                                    highlightColor = goldAccent,
                                    goalValue = snapshot.quranDailyGoalPages,
                                    goalLabel = fmt(
                                        pickLang(
                                            lang,
                                            "هدف القراءة اليومي: ${snapshot.quranDailyGoalPages} صفحات",
                                            "Objectif quotidien : ${snapshot.quranDailyGoalPages} pages",
                                            "Daily goal: ${snapshot.quranDailyGoalPages} pages",
                                            "Meta diaria: ${snapshot.quranDailyGoalPages} páginas"
                                        )
                                    ),
                                    useArabicDigits = arabicDigits,
                                )
                            }

                            HorizontalStatBar(
                                label = pickLang(
                                    lang,
                                    "تقدّم الختمة (${snapshot.khatmaCount} مكتملة)",
                                    "Progression Khatma (${snapshot.khatmaCount} complétée(s))",
                                    "Khatma progress (${snapshot.khatmaCount} done)",
                                    "Progreso Khatma (${snapshot.khatmaCount})"
                                ),
                                valueText = fmt("${snapshot.khatmaPagesTotal}/604"),
                                fraction = snapshot.khatmaPagesTotal / 604f,
                                accentColor = skyAccent,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onNavigateRoute("encyclopedia_prophets") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("dashboard_open_stories_btn"),
                                ) {
                                    Text(pickLang(lang, "قصص الأنبياء", "Lire les récits", "Read stories", "Leer relatos"), fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onNavigateRoute("quran") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(s.navQuran)
                                }
                            }
                        }
                    }
                }
            }

            // 4. DISCREET REMINDERS & TOTAL MUTE CONTROL
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_reminders_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (settings.muteAllNotifications) Icons.Filled.NotificationsOff else Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = if (settings.muteAllNotifications) MaterialTheme.colorScheme.error else goldAccent,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = pickLang(
                                    lang,
                                    "التذكيرات الهادئة",
                                    "Rappels discrets",
                                    "Discreet reminders",
                                    "Recordatorios discretos"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (settings.muteAllNotifications) {
                                    pickLang(lang, "جميع التنبيهات مكتومة حاليًا", "Coupure totale active", "All reminders muted", "Todo silenciado")
                                } else {
                                    pickLang(lang, "مفتوحة · اضغط للكتمان الكامل", "Actifs · interrupteur pour couper tout", "Active · toggle to mute all", "Activos · pulsa para silenciar")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.muteAllNotifications,
                            onCheckedChange = onSetMuteAllNotifications,
                            modifier = Modifier.testTag("dashboard_mute_all_switch"),
                        )
                    }
                }
            }
        }
    }

    // Retroactive prayer editing dialog
    editingPrayerIsoDate?.let { targetDate ->
        val dayData = snapshot.dayPoints.firstOrNull { it.isoDate == targetDate }
        val checkedSet = dayData?.prayersDone ?: emptySet()
        AlertDialog(
            onDismissRequest = { editingPrayerIsoDate = null },
            title = {
                Text(
                    fmt(
                        pickLang(
                            lang,
                            "تصحيح صلوات $targetDate",
                            "Prières du $targetDate",
                            "Prayers on $targetDate",
                            "Oraciones del $targetDate"
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProgressHistoryCodec.FIVE_PRAYERS.forEach { pKey ->
                        val isDone = pKey in checkedSet
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDone) goldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                if (isDone) 1.2.dp else 0.7.dp,
                                if (isDone) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onSetPrayerForDate(targetDate, pKey, !isDone) }
                                .testTag("dashboard_past_prayer_toggle_${pKey.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = prayerLabel(pKey),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                                )
                                Icon(
                                    imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Check,
                                    contentDescription = prayerLabel(pKey),
                                    tint = if (isDone) goldAccent else MaterialTheme.colorScheme.outline,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingPrayerIsoDate = null }) {
                    Text(pickLang(lang, "تم", "Fermer", "Done", "Listo"))
                }
            },
        )
    }

    if (showDhikrGoalDialog) {
        GoalEditDialog(
            title = pickLang(lang, "هدف الأذكار اليومي", "Objectif quotidien de dhikr", "Daily dhikr goal", "Meta diaria de dhikr"),
            initialValue = snapshot.dhikrDailyTarget,
            presets = listOf(33, 100, 300, 500, 1000),
            minVal = 1,
            maxVal = 10_000,
            lang = lang,
            useArabicDigits = arabicDigits,
            onDismiss = { showDhikrGoalDialog = false },
            onSave = { newGoal ->
                onUpdateDhikrTarget(newGoal)
                showDhikrGoalDialog = false
            },
        )
    }

    if (showQuranGoalDialog) {
        GoalEditDialog(
            title = pickLang(lang, "هدف صفحات القرآن اليومي", "Objectif quotidien de pages", "Daily Quran pages goal", "Meta diaria de páginas"),
            initialValue = snapshot.quranDailyGoalPages,
            presets = listOf(2, 4, 10, 20),
            minVal = 1,
            maxVal = 50,
            lang = lang,
            useArabicDigits = arabicDigits,
            onDismiss = { showQuranGoalDialog = false },
            onSave = { newGoal ->
                onUpdateQuranGoalPages(newGoal)
                showQuranGoalDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalEditDialog(
    title: String,
    initialValue: Int,
    presets: List<Int>,
    minVal: Int,
    maxVal: Int,
    lang: AppLanguage,
    useArabicDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    val fmt: (String) -> String = { convertDigits(it, useArabicDigits) }
    var text by remember(initialValue) { mutableStateOf(initialValue.toString()) }
    val parsed = text.trim().toIntOrNull()
    val valid = parsed != null && parsed in minVal..maxVal

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = parsed == preset,
                            onClick = { text = preset.toString() },
                            label = { Text(fmt(preset.toString())) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { raw -> text = raw.filter { it.isDigit() }.take(5) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = {
                        Text(fmt(pickLang(lang, "قيمة مخصّصة ($minVal - $maxVal)", "Valeur ($minVal - $maxVal)", "Custom ($minVal - $maxVal)", "Valor ($minVal - $maxVal)")))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar"))
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null) onSave(parsed.coerceIn(minVal, maxVal)) },
                enabled = valid,
            ) {
                Text(pickLang(lang, "حفظ", "Enregistrer", "Save", "Guardar"))
            }
        },
    )
}

@Composable
private fun MiniMetricChip(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact live progress preview card for NormalHomeView that opens the full ProgressDashboardScreen.
 */
@Composable
fun DashboardPreviewCard(
    settings: UserSettings,
    encyclopediaReadProphetIds: Set<String> = emptySet(),
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { convertDigits(it, arabicDigits) }
    val goldAccent = Color(0xFFD4AF37)
    val emeraldAccent = Color(0xFF34A87F)
    val skyAccent = Color(0xFF5FA8D3)

    val snapshot = remember(
        settings.progressHistoryJson,
        settings.istighfarHistoryJson,
        settings.dailyPrayersChecked,
        settings.istighfarCount,
        settings.istighfarTarget,
        settings.tasbihCount,
        settings.readQuranStoryIds,
        encyclopediaReadProphetIds,
        lang,
    ) {
        ProgressDashboardBuilder.buildSnapshot(
            settings = settings,
            encyclopediaReadProphetIds = encyclopediaReadProphetIds,
            windowDays = 7,
            lang = lang,
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_dashboard_preview_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.BarChart, contentDescription = null, tint = goldAccent, modifier = Modifier.size(20.dp))
                    Text(
                        text = pickLang(lang, "لوحة التقدّم والرسوم", "Tableau de bord & graphiques", "Progress Charts", "Gráficos de progreso"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = pickLang(lang, "فتح", "Voir", "Open", "Ver"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = goldAccent,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                AnimatedProgressRing(
                    progress = snapshot.todayPrayersCount / 5f,
                    valueText = fmt("${snapshot.todayPrayersCount}/5"),
                    label = pickLang(lang, "الصلوات", "Prières", "Prayers", "Oraciones"),
                    accentColor = goldAccent,
                    ringSize = 60.dp,
                    strokeWidth = 6.dp,
                    modifier = Modifier.weight(1f),
                )
                AnimatedProgressRing(
                    progress = (snapshot.todayDhikrCount.toFloat() / snapshot.dhikrDailyTarget.toFloat()).coerceIn(0f, 1f),
                    valueText = fmt("${snapshot.todayDhikrCount}"),
                    label = pickLang(lang, "الأذكار", "Dhikrs", "Dhikr", "Dhikr"),
                    accentColor = emeraldAccent,
                    ringSize = 60.dp,
                    strokeWidth = 6.dp,
                    modifier = Modifier.weight(1f),
                )
                AnimatedProgressRing(
                    progress = snapshot.storiesReadTotal.toFloat() / snapshot.storiesCatalogTotal.toFloat(),
                    valueText = fmt("${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}"),
                    label = pickLang(lang, "القصص", "Récits", "Stories", "Relatos"),
                    accentColor = skyAccent,
                    ringSize = 60.dp,
                    strokeWidth = 6.dp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
