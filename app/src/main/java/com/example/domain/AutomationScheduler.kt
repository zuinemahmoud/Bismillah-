package com.example.domain

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import java.util.Calendar

/**
 * Configurable daily spiritual automations (morning Quran, morning/evening Adhkar,
 * Hifz review reminder, Friday Al-Kahf reminder, and evening sleep reminder).
 * Uses safe inexact repeating alarms compatible with Play policies (no exact alarm abuse).
 */
object AutomationScheduler {
    const val CHANNEL_ID = "bismillah_daily_automations"
    const val ACTION_AUTOMATION_REMINDER = "com.example.bismillah.ACTION_AUTOMATION_REMINDER"
    const val EXTRA_TYPE = "automation_type"
    const val EXTRA_LANG = "automation_lang"

    const val TYPE_MORNING_ADHKAR = "morning_adhkar"
    const val TYPE_EVENING_ADHKAR = "evening_adhkar"
    const val TYPE_QURAN_DAILY = "quran_daily"
    const val TYPE_HIFZ_REVIEW = "hifz_review"
    const val TYPE_FRIDAY_KAHF = "friday_kahf"
    const val TYPE_SLEEP = "sleep_reminder"
    const val TYPE_ISTIGHFAR_DAILY = "istighfar_daily"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.app_name) + " · Automations",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Daily reminders for Quran, Adhkar, Hifz review, and Friday Al-Kahf."
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun syncAll(context: Context, settings: UserSettings) {
        ensureChannel(context)
        val lang = settings.language.code
        scheduleOrCancel(context, TYPE_MORNING_ADHKAR, 7010, settings.autoAdhkarMorning, 7, 15, lang)
        scheduleOrCancel(context, TYPE_EVENING_ADHKAR, 7011, settings.autoAdhkarEvening, 18, 0, lang)
        scheduleOrCancel(context, TYPE_QURAN_DAILY, 7012, settings.autoQuranDaily, 8, 0, lang)
        scheduleOrCancel(context, TYPE_HIFZ_REVIEW, 7013, settings.autoHifzReminder, 20, 0, lang)
        scheduleOrCancel(context, TYPE_SLEEP, 7014, settings.autoSleepReminder, 22, 30, lang)
        scheduleOrCancel(context, TYPE_ISTIGHFAR_DAILY, 7016, settings.autoIstighfarReminder, 21, 0, lang)
        scheduleFridayOrCancel(context, 7015, settings.autoFridayKahf, 10, 0, lang)
    }

    private fun scheduleOrCancel(
        context: Context,
        type: String,
        reqCode: Int,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        langCode: String,
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AutomationReminderReceiver::class.java).apply {
            action = ACTION_AUTOMATION_REMINDER
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_LANG, langCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (!enabled) {
            am.cancel(pi)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
    }

    private fun scheduleFridayOrCancel(
        context: Context,
        reqCode: Int,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        langCode: String,
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AutomationReminderReceiver::class.java).apply {
            action = ACTION_AUTOMATION_REMINDER
            putExtra(EXTRA_TYPE, TYPE_FRIDAY_KAHF)
            putExtra(EXTRA_LANG, langCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (!enabled) {
            am.cancel(pi)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY * 7, pi)
    }

    fun reminderCopy(type: String, lang: AppLanguage): Pair<String, String> = when (type) {
        TYPE_MORNING_ADHKAR -> when (lang) {
            AppLanguage.AR -> "أذكار الصباح" to "ابدأ يومك بذكر الله وطمأنينة القلب."
            AppLanguage.EN -> "Morning Adhkar" to "Begin your day with remembrance and calm."
            AppLanguage.FR -> "Adhkar du matin" to "Commencez la journée par le rappel et la sérénité."
            AppLanguage.ES -> "Adhkar de la mañana" to "Comienza tu día con el recuerdo de Allah y serenidad."
        }
        TYPE_EVENING_ADHKAR -> when (lang) {
            AppLanguage.AR -> "أذكار المساء" to "وقت أذكار المساء والسكينة."
            AppLanguage.EN -> "Evening Adhkar" to "Time for evening remembrance and peace."
            AppLanguage.FR -> "Adhkar du soir" to "Prenez un instant pour vos invocations du soir."
            AppLanguage.ES -> "Adhkar de la tarde" to "Momento para las súplicas de la tarde y paz."
        }
        TYPE_QURAN_DAILY -> when (lang) {
            AppLanguage.AR -> "وردك اليومي من القرآن" to "واصل تلاوتك اليومية من حيث توقفت."
            AppLanguage.EN -> "Daily Quran Reading" to "Continue your daily recitation right where you left off."
            AppLanguage.FR -> "Lecture quotidienne du Coran" to "Reprenez votre lecture là où vous vous êtes arrêté."
            AppLanguage.ES -> "Lectura diaria del Corán" to "Continúa tu lectura diaria donde la dejaste."
        }
        TYPE_HIFZ_REVIEW -> when (lang) {
            AppLanguage.AR -> "مراجعة الحفظ" to "بضع دقائق لمراجعة محفوظك اليوم وتثبيته."
            AppLanguage.EN -> "Hifz Review" to "Take a few calm minutes to review your memorized verses."
            AppLanguage.FR -> "Révision du Hifz" to "Quelques minutes sereines pour consolider vos versets."
            AppLanguage.ES -> "Repaso de Hifz" to "Dedica unos minutos tranquilos a repasar tus aleyas."
        }
        TYPE_FRIDAY_KAHF -> when (lang) {
            AppLanguage.AR -> "سورة الكهف · يوم الجمعة" to "لا تنسَ قراءة سورة الكهف والإكثار من الصلاة على النبي ﷺ."
            AppLanguage.EN -> "Surah Al-Kahf · Friday" to "Reminder to read Surah Al-Kahf and send blessings upon the Prophet ﷺ."
            AppLanguage.FR -> "Sourate Al-Kahf · Vendredi" to "Pensez à lire Sourate Al-Kahf et prier sur le Prophète ﷺ."
            AppLanguage.ES -> "Sura Al-Kahf · Viernes" to "Recuerda leer la Sura Al-Kahf y enviar bendiciones al Profeta ﷺ."
        }
        TYPE_ISTIGHFAR_DAILY -> when (lang) {
            AppLanguage.AR -> "تذكير الاستغفار والتوبة" to "لحظات هادئة للاستغفار والتوبة وذكر الله."
            AppLanguage.EN -> "Daily Istighfar Reminder" to "Take a calm moment for repentance and seeking forgiveness."
            AppLanguage.FR -> "Rappel Istighfar quotidien" to "Un instant paisible pour le repentir et la demande de pardon."
            AppLanguage.ES -> "Recordatorio diario de Istighfar" to "Un momento sereno para el arrepentimiento y pedir perdón."
        }
        else -> when (lang) {
            AppLanguage.AR -> "أذكار النوم" to "اختم يومك بأذكار النوم وراحة البال."
            AppLanguage.EN -> "Sleep Remembrance" to "Close your day with Prophetic sleep invocations."
            AppLanguage.FR -> "Invocations du sommeil" to "Terminez la journée avec les rappels avant le coucher."
            AppLanguage.ES -> "Súplicas para dormir" to "Cierra tu día con las súplicas proféticas antes de dormir."
        }
    }
}

class AutomationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AutomationScheduler.ACTION_AUTOMATION_REMINDER) return
        val type = intent.getStringExtra(AutomationScheduler.EXTRA_TYPE) ?: return
        val lang = AppLanguage.fromCode(intent.getStringExtra(AutomationScheduler.EXTRA_LANG) ?: "fr")
        AutomationScheduler.ensureChannel(context)
        val (title, body) = AutomationScheduler.reminderCopy(type, lang)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            type.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, AutomationScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.notify(type.hashCode(), notification) }
    }
}
