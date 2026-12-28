package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.R
import com.example.data.preferences.UserPreferencesRepository
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.components.formatLocalizedDigits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

data class IstighfarFormula(
    val id: String,
    val arabic: String,
    val sourceAr: String,
    val sourceLatin: String,
    val noteAr: String,
    val noteFr: String,
    val noteEn: String,
    val noteEs: String,
)

/**
 * Widget 9 (LOT 4): Dedicated offline Istighfar widget with verified formulas
 * already present in the repository, daily counter, personal goal presets,
 * progress bar, formula switcher, and reset.
 */
class IstighfarWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_INC = "com.example.bismillah.WIDGET_ISTIGHFAR_INC"
        const val ACTION_RESET = "com.example.bismillah.WIDGET_ISTIGHFAR_RESET"
        const val ACTION_NEXT_FORMULA = "com.example.bismillah.WIDGET_ISTIGHFAR_NEXT_FORMULA"
        const val ACTION_CYCLE_GOAL = "com.example.bismillah.WIDGET_ISTIGHFAR_CYCLE_GOAL"

        val GOAL_PRESETS: List<Int> = listOf(33, 100, 500)

        val FORMULAS: List<IstighfarFormula> = listOf(
            IstighfarFormula(
                id = "astaghfirullah",
                arabic = "أَسْتَغْفِرُ اللَّهَ",
                sourceAr = "صحيح مسلم 591",
                sourceLatin = "Sahih Muslim 591",
                noteAr = "هدف شخصي",
                noteFr = "Objectif personnel",
                noteEn = "Personal goal",
                noteEs = "Meta personal",
            ),
            IstighfarFormula(
                id = "astaghfirullah_wa_atubu",
                arabic = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
                sourceAr = "صحيح مسلم 2075",
                sourceLatin = "Sahih Muslim 2075",
                noteAr = "هدف شخصي",
                noteFr = "Objectif personnel",
                noteEn = "Personal goal",
                noteEs = "Meta personal",
            ),
            IstighfarFormula(
                id = "astaghfirullah_al_azim",
                arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
                sourceAr = "صيغة ذكر مأثورة",
                sourceLatin = "Formule d'istighfar",
                noteAr = "هدف شخصي",
                noteFr = "Objectif personnel",
                noteEn = "Personal goal",
                noteEs = "Meta personal",
            ),
        )

        fun nextGoalPreset(current: Int): Int {
            return GOAL_PRESETS.firstOrNull { it > current } ?: GOAL_PRESETS.first()
        }

        fun progressPercent(count: Int, target: Int): Int {
            val safeTarget = target.coerceAtLeast(1)
            return ((count.coerceAtLeast(0) * 100L) / safeTarget).toInt().coerceIn(0, 100)
        }

        fun formulaAt(index: Int): IstighfarFormula {
            val safeIdx = ((index % FORMULAS.size) + FORMULAS.size) % FORMULAS.size
            return FORMULAS[safeIdx]
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_INC || action == ACTION_RESET || action == ACTION_NEXT_FORMULA || action == ACTION_CYCLE_GOAL) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            Thread {
                try {
                    runCatching {
                        val repo = UserPreferencesRepository(appCtx)
                        runBlocking {
                            val current = repo.settingsFlow.first()
                            when (action) {
                                ACTION_RESET -> repo.saveIstighfar(0, current.istighfarTarget, current.istighfarPhraseIndex)
                                ACTION_NEXT_FORMULA -> repo.saveIstighfar(
                                    current.istighfarCount,
                                    current.istighfarTarget,
                                    (current.istighfarPhraseIndex + 1) % FORMULAS.size
                                )
                                ACTION_CYCLE_GOAL -> repo.saveIstighfar(
                                    current.istighfarCount,
                                    nextGoalPreset(current.istighfarTarget),
                                    current.istighfarPhraseIndex
                                )
                                else -> repo.saveIstighfar(
                                    current.istighfarCount + 1,
                                    current.istighfarTarget,
                                    current.istighfarPhraseIndex
                                )
                            }
                        }
                        val mgr = AppWidgetManager.getInstance(appCtx)
                        val ids = mgr.getAppWidgetIds(ComponentName(appCtx, IstighfarWidgetProvider::class.java))
                        renderAll(appCtx, mgr, ids)
                    }
                } finally {
                    pending.finish()
                }
            }.start()
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching { renderAll(appCtx, appWidgetManager, appWidgetIds) }
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun renderAll(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val s = runBlocking { UserPreferencesRepository(ctx).settingsFlow.first() }
        val lang = s.language
        val formula = formulaAt(s.istighfarPhraseIndex)
        val useAr = s.useArabicIndicNumerals
        val pct = progressPercent(s.istighfarCount, s.istighfarTarget)

        val badgeText = pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar")
        val sourceText = formatLocalizedDigits(
            if (lang == AppLanguage.AR) "${formula.sourceAr} · ${formula.noteAr}"
            else "${formula.sourceLatin} · ${pickLang(lang, formula.noteAr, formula.noteFr, formula.noteEn, formula.noteEs)}",
            useAr
        )
        val countText = formatLocalizedDigits("${s.istighfarCount} / ${s.istighfarTarget}", useAr)
        val goalText = formatLocalizedDigits(
            pickLang(lang, "الهدف ${s.istighfarTarget}", "But ${s.istighfarTarget}", "Goal ${s.istighfarTarget}", "Meta ${s.istighfarTarget}"),
            useAr
        )

        val incPi = PendingIntent.getBroadcast(
            ctx, 8701,
            Intent(ctx, IstighfarWidgetProvider::class.java).apply { action = ACTION_INC },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val resetPi = PendingIntent.getBroadcast(
            ctx, 8702,
            Intent(ctx, IstighfarWidgetProvider::class.java).apply { action = ACTION_RESET },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextPi = PendingIntent.getBroadcast(
            ctx, 8703,
            Intent(ctx, IstighfarWidgetProvider::class.java).apply { action = ACTION_NEXT_FORMULA },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val goalPi = PendingIntent.getBroadcast(
            ctx, 8704,
            Intent(ctx, IstighfarWidgetProvider::class.java).apply { action = ACTION_CYCLE_GOAL },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openPi = WidgetStyleHelper.openRouteIntent(ctx, 8705, "istighfar")

        ids.forEach { id ->
            val views = RemoteViews(ctx.packageName, R.layout.widget_istighfar).apply {
                val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                WidgetStyleHelper.applyDirection(this, R.id.widget_istighfar_root, lang)
                setTextViewText(R.id.widget_istighfar_badge, badgeText)
                setTextColor(R.id.widget_istighfar_badge, palette.accentTextColor)
                setTextViewText(R.id.widget_istighfar_goal_btn, goalText)
                setTextColor(R.id.widget_istighfar_goal_btn, palette.accentTextColor)
                setTextViewText(R.id.widget_istighfar_text, formula.arabic)
                setTextColor(R.id.widget_istighfar_text, palette.primaryTextColor)
                setTextViewText(R.id.widget_istighfar_count, countText)
                setTextColor(R.id.widget_istighfar_count, palette.primaryTextColor)
                setProgressBar(R.id.widget_istighfar_progress, 100, pct, false)
                setTextViewText(R.id.widget_istighfar_source, sourceText)
                setTextColor(R.id.widget_istighfar_source, palette.secondaryTextColor)
                setTextColor(R.id.widget_istighfar_inc, palette.primaryTextColor)
                setTextColor(R.id.widget_istighfar_next, palette.accentTextColor)
                setTextColor(R.id.widget_istighfar_reset, palette.pillTextColor)
                setOnClickPendingIntent(R.id.widget_istighfar_inc, incPi)
                setOnClickPendingIntent(R.id.widget_istighfar_next, nextPi)
                setOnClickPendingIntent(R.id.widget_istighfar_reset, resetPi)
                setOnClickPendingIntent(R.id.widget_istighfar_goal_btn, goalPi)
                setOnClickPendingIntent(R.id.widget_istighfar_root, openPi)
            }
            mgr.updateAppWidget(id, views)
        }
    }
}

/**
 * Widget 10 (LOT 4): Offline Quick Shortcuts Bar Widget (6 essential modules).
 */
class ShortcutsWidgetProvider : AppWidgetProvider() {

    companion object {
        data class ShortcutSpec(val viewId: Int, val route: String, val reqCode: Int, val ar: String, val fr: String, val en: String, val es: String)

        val ITEMS: List<ShortcutSpec> = listOf(
            ShortcutSpec(R.id.widget_sc_quran, "quran", 8801, "القرآن", "Coran", "Quran", "Corán"),
            ShortcutSpec(R.id.widget_sc_prayer, "prayer", 8802, "الصلاة", "Prières", "Prayers", "Oración"),
            ShortcutSpec(R.id.widget_sc_qibla, "qibla", 8803, "القبلة", "Qibla", "Qibla", "Alquibla"),
            ShortcutSpec(R.id.widget_sc_hisn, "hisn", 8804, "الحصن", "Hisn", "Hisn", "Hisn"),
            ShortcutSpec(R.id.widget_sc_istighfar, "istighfar", 8805, "الاستغفار", "Istighfar", "Istighfar", "Istighfar"),
            ShortcutSpec(R.id.widget_sc_calendar, "calendar", 8806, "التقويم", "Calendrier", "Calendar", "Calendario"),
        )
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val lang = s.language
                    val title = pickLang(lang, "بِسْمِ اللَّهِ · اختصارات سريعة", "BISMILLAH · Raccourcis", "BISMILLAH · Shortcuts", "BISMILLAH · Accesos")
                    val rootPi = WidgetStyleHelper.openRouteIntent(appCtx, 8800, "home")

                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_shortcuts).apply {
                            val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                            WidgetStyleHelper.applyDirection(this, R.id.widget_shortcuts_root, lang)
                            setTextViewText(R.id.widget_shortcuts_title, title)
                            setTextColor(R.id.widget_shortcuts_title, palette.accentTextColor)
                            setOnClickPendingIntent(R.id.widget_shortcuts_root, rootPi)
                            ITEMS.forEach { item ->
                                setTextViewText(item.viewId, pickLang(lang, item.ar, item.fr, item.en, item.es))
                                setTextColor(item.viewId, palette.pillTextColor)
                                setOnClickPendingIntent(item.viewId, WidgetStyleHelper.openRouteIntent(appCtx, item.reqCode, item.route))
                            }
                        }
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}
