package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.catalog.QuranCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar

private fun openAppIntent(context: Context, reqCode: Int, targetTab: String? = null): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        if (targetTab != null) putExtra("extra_open_route", targetTab)
    }
    return PendingIntent.getActivity(
        context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

/**
 * Widget 2: Quran Last Read & Resume Widget.
 * Respects Riwaya transparency (only displays Hafs page number when active Riwaya is Hafs).
 */
class QuranResumeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val meta = QuranCatalog.surahByNumber(s.lastSurah)
                    val title = when (s.language) {
                        AppLanguage.AR -> "القرآن الكريم · متابعة القراءة"
                        AppLanguage.EN -> "Quran · Resume Reading"
                        AppLanguage.FR -> "Coran · Reprendre"
                    }
                    val pageNote = if (s.activeRiwayaId == "hafs") " · p.${s.lastPage}" else ""
                    val pos = if (s.language == AppLanguage.AR) {
                        "${meta?.nameArabic ?: ""} · آية ${s.lastAyah}$pageNote"
                    } else {
                        "${meta?.nameLatin ?: "Surah ${s.lastSurah}"} · v.${s.lastAyah}$pageNote"
                    }
                    val cta = when (s.language) {
                        AppLanguage.AR -> "اضغط للفتح · ${s.pagesReadToday} ص اليوم"
                        AppLanguage.EN -> "Tap to open · ${s.pagesReadToday} p. today"
                        AppLanguage.FR -> "Appuyez pour ouvrir · ${s.pagesReadToday} p. aujourd'hui"
                    }
                    val pi = openAppIntent(appCtx, 8101, "quran")
                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_quran_resume).apply {
                            setTextViewText(R.id.widget_quran_title, title)
                            setTextViewText(R.id.widget_quran_position, pos)
                            setTextViewText(R.id.widget_quran_ayah, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
                            setTextViewText(R.id.widget_quran_cta, cta)
                            setOnClickPendingIntent(R.id.widget_quran_root, pi)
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

/**
 * Widget 3: Interactive Tasbih Widget (+1 / Reset persisted immediately to DataStore).
 */
class TasbihWidgetProvider : AppWidgetProvider() {
    companion object {
        const val ACTION_INC = "com.example.bismillah.WIDGET_TASBIH_INC"
        const val ACTION_RESET = "com.example.bismillah.WIDGET_TASBIH_RESET"
        private val PHRASES = listOf("سُبْحَانَ اللَّهِ", "الْحَمْدُ لِلَّهِ", "اللَّهُ أَكْبَرُ", "لَا إِلَهَ إِلَّا اللَّهُ")
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_INC || intent.action == ACTION_RESET) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            Thread {
                try {
                    runCatching {
                        val repo = UserPreferencesRepository(appCtx)
                        runBlocking {
                            val current = repo.settingsFlow.first()
                            val nextCount = if (intent.action == ACTION_RESET) 0 else current.tasbihCount + 1
                            repo.saveTasbih(nextCount, current.tasbihTarget, current.tasbihPhraseIndex)
                        }
                        val mgr = AppWidgetManager.getInstance(appCtx)
                        val ids = mgr.getAppWidgetIds(ComponentName(appCtx, TasbihWidgetProvider::class.java))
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
        val phrase = PHRASES.getOrElse(s.tasbihPhraseIndex % PHRASES.size) { PHRASES.first() }
        val incPi = PendingIntent.getBroadcast(
            ctx, 8201,
            Intent(ctx, TasbihWidgetProvider::class.java).apply { action = ACTION_INC },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val resetPi = PendingIntent.getBroadcast(
            ctx, 8202,
            Intent(ctx, TasbihWidgetProvider::class.java).apply { action = ACTION_RESET },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openPi = openAppIntent(ctx, 8203, "tasbih")
        ids.forEach { id ->
            val views = RemoteViews(ctx.packageName, R.layout.widget_tasbih).apply {
                setTextViewText(R.id.widget_tasbih_phrase, phrase)
                setTextViewText(R.id.widget_tasbih_count, "${s.tasbihCount} / ${s.tasbihTarget}")
                setOnClickPendingIntent(R.id.widget_tasbih_inc, incPi)
                setOnClickPendingIntent(R.id.widget_tasbih_reset, resetPi)
                setOnClickPendingIntent(R.id.widget_tasbih_root, openPi)
            }
            mgr.updateAppWidget(id, views)
        }
    }
}

/**
 * Widget 4: Verified Adhkar of the moment (Morning / Evening / Sleep based on local hour).
 */
class AdhkarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    val category = when {
                        hour in 4..11 -> "morning"
                        hour in 12..20 -> "evening"
                        else -> "sleep"
                    }
                    val list = IslamicCatalogExtras.allAdhkar.filter { it.category == category }
                        .ifEmpty { IslamicCatalogExtras.allAdhkar }
                    val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % list.size
                    val entry = list[dayIndex]
                    val label = when (category) {
                        "morning" -> when (s.language) {
                            AppLanguage.AR -> "أذكار الصباح"
                            AppLanguage.EN -> "Morning Adhkar"
                            AppLanguage.FR -> "Adhkar du matin"
                        }
                        "evening" -> when (s.language) {
                            AppLanguage.AR -> "أذكار المساء"
                            AppLanguage.EN -> "Evening Adhkar"
                            AppLanguage.FR -> "Adhkar du soir"
                        }
                        else -> when (s.language) {
                            AppLanguage.AR -> "أذكار النوم"
                            AppLanguage.EN -> "Sleep Adhkar"
                            AppLanguage.FR -> "Adhkar du sommeil"
                        }
                    }
                    val pi = openAppIntent(appCtx, 8301, "adhkar")
                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_adhkar).apply {
                            setTextViewText(R.id.widget_adhkar_label, label)
                            setTextViewText(R.id.widget_adhkar_text, entry.arabic)
                            setTextViewText(R.id.widget_adhkar_source, entry.source)
                            setOnClickPendingIntent(R.id.widget_adhkar_root, pi)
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

/**
 * Widget 5: Al-Faqih Quick Access (opens screen directly; NEVER activates microphone automatically).
 */
class AlFaqihWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val title = if (s.language == AppLanguage.AR) "الفقيه · مساعد توثيقي" else "الفقيه · Al-Faqih"
                    val sub = when (s.language) {
                        AppLanguage.AR -> "اضغط لطرح سؤال موثق (دون تشغيل الميكروفون تلقائيًا)"
                        AppLanguage.EN -> "Tap to ask a documented question"
                        AppLanguage.FR -> "Appuyez pour ouvrir Al-Faqih"
                    }
                    val pi = openAppIntent(appCtx, 8401, "assistant")
                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_al_faqih).apply {
                            setTextViewText(R.id.widget_faqih_title, title)
                            setTextViewText(R.id.widget_faqih_sub, sub)
                            setOnClickPendingIntent(R.id.widget_faqih_root, pi)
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
