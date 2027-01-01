package com.example.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.IslamicCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Calendar

data class ScheduledIslamicEvent(
    val id: String,
    val title: String,
    val body: String,
    val lunarDependent: Boolean,
    val triggerAtMs: Long,
)

data class AdhanDiagnosticStatus(
    val postNotificationsGranted: Boolean,
    val exactAlarmGranted: Boolean,
    val ignoringBatteryOptimizations: Boolean,
    val globalMuted: Boolean,
    val adhanChannelEnabled: Boolean,
    val fajrChannelEnabled: Boolean,
    val reminderChannelEnabled: Boolean,
    val customAudioAvailable: Boolean,
    val customAudioName: String,
    val muezzinId: String,
)

object PrayerAlarmScheduler {
    const val CHANNEL_ADHAN = "rafiq_adhan_channel" // preserved ID for upgrade continuity
    const val CHANNEL_FAJR = "rafiq_fajr_adhan_channel"
    const val CHANNEL_ADHAN_VIBRATE = "bismillah_adhan_vibrate_channel"
    const val CHANNEL_ADHAN_SILENT = "bismillah_adhan_silent_channel"
    const val CHANNEL_PRE_REMINDER = "bismillah_pre_reminder_channel"
    const val CHANNEL_ISLAMIC_EVENTS = "bismillah_islamic_events_channel"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_IS_FAJR = "extra_is_fajr"
    const val EXTRA_IS_REMINDER = "extra_is_reminder"
    const val EXTRA_CUSTOM_TITLE = "extra_custom_title"
    const val EXTRA_CUSTOM_BODY = "extra_custom_body"
    const val EXTRA_ALERT_KIND = "extra_alert_kind" // "adhan", "pre_reminder", "event"
    const val EXTRA_SOUND_MODE = "extra_sound_mode"
    const val EXTRA_ALERT_MODE = "extra_alert_mode" // "silent", "vibrate", "full"
    const val EXTRA_CUSTOM_AUDIO_PATH = "extra_custom_audio_path"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_REMINDER_MIN = "extra_reminder_min"
    const val EXTRA_LANG_CODE = "extra_lang_code"

    private fun resolveLanguage(context: Context, explicit: AppLanguage? = null): AppLanguage {
        if (explicit != null) return explicit
        return runCatching {
            val prefs = UserPreferencesRepository(context)
            runBlocking { prefs.settingsFlow.first() }.language
        }.getOrDefault(AppLanguage.AR)
    }

    private fun brandPrefix(lang: AppLanguage): String =
        pickLang(lang, "بِسْمِ اللَّهِ", "Bismillah", "Bismillah", "Bismillah")

    fun ensureChannels(context: Context, lang: AppLanguage? = null) {
        val resolvedLang = resolveLanguage(context, lang)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val brand = brandPrefix(resolvedLang)
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "$brand · ${pickLang(resolvedLang, "الأذان ومواقيت الصلاة", "Adhan & Heure de prière", "Adhan & Prayer Time", "Adhan y hora de oración")}",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "تنبيه عند دخول وقت الظهر والعصر والمغرب والعشاء",
                    "Alerte à l'heure exacte de Dhuhr, Asr, Maghrib et Isha",
                    "Alert at exact time of Dhuhr, Asr, Maghrib and Isha",
                    "Alerta a la hora exacta de Dhuhr, Asr, Maghrib e Isha",
                )
                enableVibration(true)
            }
            val fajrChannel = NotificationChannel(
                CHANNEL_FAJR,
                "$brand · ${pickLang(resolvedLang, "أذان الفجر", "Adhan Fajr", "Fajr Adhan", "Adhan Fajr")}",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "تنبيه مخصّص لصلاة الفجر",
                    "Alerte dédiée pour la prière de l'aube (Fajr)",
                    "Dedicated alert for the dawn prayer (Fajr)",
                    "Alerta dedicada para la oración del alba (Fajr)",
                )
                enableVibration(true)
            }
            val vibrateChannel = NotificationChannel(
                CHANNEL_ADHAN_VIBRATE,
                "$brand · ${pickLang(resolvedLang, "الأذان (اهتزاز فقط)", "Adhan (vibration seule)", "Adhan (vibrate only)", "Adhan (solo vibración)")}",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "تنبيه صامت باهتزاز فقط",
                    "Alerte silencieuse avec vibration uniquement",
                    "Silent alert with vibration only",
                    "Alerta silenciosa solo con vibración",
                )
                setSound(null, null)
                enableVibration(true)
            }
            val silentChannel = NotificationChannel(
                CHANNEL_ADHAN_SILENT,
                "$brand · ${pickLang(resolvedLang, "الأذان (صامت)", "Adhan (silencieux)", "Adhan (silent)", "Adhan (silencioso)")}",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "إشعار هادئ دون صوت أو اهتزاز",
                    "Notification discrète sans son ni vibration",
                    "Discreet notification with no sound or vibration",
                    "Notificación discreta sin sonido ni vibración",
                )
                setSound(null, null)
                enableVibration(false)
            }
            val reminderChannel = NotificationChannel(
                CHANNEL_PRE_REMINDER,
                "$brand · ${pickLang(resolvedLang, "تذكير قبل الصلاة", "Rappels avant prière", "Pre-prayer reminders", "Recordatorios antes de orar")}",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "تذكير قابل للضبط قبل كل صلاة بعدة دقائق",
                    "Rappel configurable quelques minutes avant chaque prière",
                    "Configurable reminder a few minutes before each prayer",
                    "Recordatorio configurable unos minutos antes de cada oración",
                )
                enableVibration(true)
            }
            val eventChannel = NotificationChannel(
                CHANNEL_ISLAMIC_EVENTS,
                "$brand · ${pickLang(resolvedLang, "التقويم والصيام", "Calendrier & jeûnes", "Calendar & fasting", "Calendario y ayunos")}",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "تذكيرات رمضان والسحور والإفطار والعيد وعرفة وعاشوراء وصيام السنّة",
                    "Rappels Ramadan, Suhur/Iftar, Aïd, Arafat, Achoura et jeûnes recommandés",
                    "Ramadan, Suhur/Iftar, Eid, Arafat, Ashura and recommended fasting reminders",
                    "Recordatorios de Ramadán, Suhur/Iftar, Eid, Arafat, Ashura y ayunos recomendados",
                )
                enableVibration(true)
            }
            nm.createNotificationChannels(
                listOf(adhanChannel, fajrChannel, vibrateChannel, silentChannel, reminderChannel, eventChannel)
            )
        }
        PersistentPrayerNotificationManager.ensureChannel(context, resolvedLang)
    }

    fun inspectAdhanDiagnostic(context: Context, settings: UserSettings): AdhanDiagnosticStatus {
        ensureChannels(context, settings.language)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val notificationsEnabledBySystem = nm?.areNotificationsEnabled() ?: true
        val postGranted = notificationsEnabledBySystem &&
            com.example.util.AndroidCompatHelper.hasNotificationPermission(context)

        fun channelActive(channelId: String): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || nm == null) return postGranted
            val ch = nm.getNotificationChannel(channelId) ?: return postGranted
            return postGranted && ch.importance != NotificationManager.IMPORTANCE_NONE
        }

        val customOk = AdhanAudioPlayer.isCustomAudioValid(settings.customAdhanFilePath)
        return AdhanDiagnosticStatus(
            postNotificationsGranted = postGranted,
            exactAlarmGranted = canScheduleExactAlarms(context),
            ignoringBatteryOptimizations = com.example.util.AndroidCompatHelper.isIgnoringBatteryOptimizations(context),
            globalMuted = settings.silentMode || settings.muteAllNotifications,
            adhanChannelEnabled = channelActive(CHANNEL_ADHAN),
            fajrChannelEnabled = channelActive(CHANNEL_FAJR),
            reminderChannelEnabled = channelActive(CHANNEL_PRE_REMINDER),
            customAudioAvailable = customOk,
            customAudioName = if (customOk) settings.customAdhanDisplayName else "",
            muezzinId = settings.muezzinId,
        )
    }

    /**
     * Pure helper returning upcoming Islamic calendar & fasting reminders for the next day.
     * Clearly labels dates dependent on local lunar sighting vs calculated tabular dates.
     */
    fun computeEventReminders(
        settings: UserSettings,
        nowMs: Long = System.currentTimeMillis(),
        timeZoneId: String? = null,
    ): List<ScheduledIslamicEvent> {
        val result = mutableListOf<ScheduledIslamicEvent>()
        val tz = if (!timeZoneId.isNullOrBlank()) {
            java.util.TimeZone.getTimeZone(timeZoneId)
        } else {
            java.util.TimeZone.getDefault()
        }
        val todayAdjusted = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
        }
        val tomorrowAdjusted = (todayAdjusted.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val hijriTomorrow = PrayerTimeCalculator.gregorianToHijri(tomorrowAdjusted)
        val reminderMorning = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val lang = settings.language
        val brand = brandPrefix(lang)

        if (settings.eventRemindRamadan && hijriTomorrow.month == 9 && hijriTomorrow.day == 1) {
            result.add(
                ScheduledIslamicEvent(
                    id = "ramadan_start",
                    title = "$brand · ${pickLang(lang, "غرة رمضان (تاريخ تقديري)", "1er Ramadan (date estimée)", "1st Ramadan (estimated)", "1.º de Ramadán (estimado)")}",
                    body = pickLang(
                        lang,
                        "بداية تقديرية لشهر رمضان المبارك. يرجى التحقق من الإعلان الرسمي لرؤية الهلال في بلدك.",
                        "Début estimé du mois de Ramadan. Vérifiez l'annonce officielle de l'observation lunaire locale.",
                        "Estimated start of Ramadan. Please verify the official local moon-sighting announcement.",
                        "Inicio estimado de Ramadán. Verifique el anuncio oficial del avistamiento lunar local.",
                    ),
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindEid && hijriTomorrow.month == 10 && hijriTomorrow.day == 1) {
            result.add(
                ScheduledIslamicEvent(
                    id = "eid_fitr",
                    title = "$brand · ${pickLang(lang, "عيد الفطر (تاريخ تقديري)", "Aïd al-Fitr (date estimée)", "Eid al-Fitr (estimated)", "Eid al-Fitr (estimado)")}",
                    body = pickLang(
                        lang,
                        "غرة شوال تقديرياً. يُؤكَّد التاريخ وفق رؤية الهلال المحلية.",
                        "1er Chawwal estimé. À confirmer selon l'observation lunaire locale.",
                        "Estimated 1st Shawwal. Confirm according to local moon sighting.",
                        "1.º de Shawwal estimado. Confirmar según el avistamiento lunar local.",
                    ),
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindEid && hijriTomorrow.month == 12 && hijriTomorrow.day == 10) {
            result.add(
                ScheduledIslamicEvent(
                    id = "eid_adha",
                    title = "$brand · ${pickLang(lang, "عيد الأضحى (تاريخ تقديري)", "Aïd al-Adha (date estimée)", "Eid al-Adha (estimated)", "Eid al-Adha (estimado)")}",
                    body = pickLang(
                        lang,
                        "العاشر من ذي الحجة تقديرياً. يُؤكَّد التاريخ وفق رؤية الهلال المحلية.",
                        "10 Dhou al-Hijja estimé. À confirmer selon l'observation lunaire locale.",
                        "Estimated 10th Dhul-Hijjah. Confirm according to local moon sighting.",
                        "10 de Dhul-Hijjah estimado. Confirmar según el avistamiento lunar local.",
                    ),
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindArafatAshura && hijriTomorrow.month == 12 && hijriTomorrow.day == 9) {
            result.add(
                ScheduledIslamicEvent(
                    id = "arafat",
                    title = "$brand · ${pickLang(lang, "يوم عرفة (تاريخ تقديري)", "Jour d'Arafat (date estimée)", "Day of Arafat (estimated)", "Día de Arafat (estimado)")}",
                    body = pickLang(
                        lang,
                        "التاسع من ذي الحجة: يُستحب صيامه لغير الحاج (صحيح مسلم ١١٦٢).",
                        "9 Dhou al-Hijja : jeûne recommandé pour les non-pèlerins (Sahih Muslim 1162).",
                        "9th Dhul-Hijjah: fasting recommended for non-pilgrims (Sahih Muslim 1162).",
                        "9 de Dhul-Hijjah: ayuno recomendado para no peregrinos (Sahih Muslim 1162).",
                    ),
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindArafatAshura && hijriTomorrow.month == 1 && (hijriTomorrow.day == 9 || hijriTomorrow.day == 10)) {
            result.add(
                ScheduledIslamicEvent(
                    id = "ashura_${hijriTomorrow.day}",
                    title = "$brand · ${pickLang(lang, "${hijriTomorrow.day} محرّم (عاشوراء)", "${hijriTomorrow.day} Mouharram (Achoura)", "${hijriTomorrow.day} Muharram (Ashura)", "${hijriTomorrow.day} Muharram (Ashura)")}",
                    body = pickLang(
                        lang,
                        "صيام مستحبّ (صحيح مسلم ١١٣٤ / ١١٦٢).",
                        "Jeûne recommandé (Sahih Muslim 1134 / 1162).",
                        "Recommended fasting (Sahih Muslim 1134 / 1162).",
                        "Ayuno recomendado (Sahih Muslim 1134 / 1162).",
                    ),
                    lunarDependent = false,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindFastingDays) {
            val dow = tomorrowAdjusted.get(Calendar.DAY_OF_WEEK)
            val isWhiteDay = hijriTomorrow.day in 13..15
            val isMonThu = dow == Calendar.MONDAY || dow == Calendar.THURSDAY
            if (isWhiteDay || isMonThu) {
                val reason = when {
                    isWhiteDay && isMonThu -> pickLang(
                        lang,
                        "يوم أبيض (${hijriTomorrow.day}) والاثنين/الخميس",
                        "Jour blanc (${hijriTomorrow.day}e) et Lundi/Jeudi",
                        "White Day (${hijriTomorrow.day}) and Monday/Thursday",
                        "Día blanco (${hijriTomorrow.day}) y lunes/jueves",
                    )
                    isWhiteDay -> pickLang(
                        lang,
                        "يوم أبيض (اليوم ${hijriTomorrow.day} تقديرياً من الشهر الهجري)",
                        "Jour blanc (${hijriTomorrow.day}e jour lunaire estimé)",
                        "White Day (estimated lunar day ${hijriTomorrow.day})",
                        "Día blanco (día lunar estimado ${hijriTomorrow.day})",
                    )
                    else -> pickLang(
                        lang,
                        "صيام سنّة الاثنين والخميس (الترمذي ٧٤٧)",
                        "Jeûne surérogatoire du Lundi/Jeudi (Tirmidhi 747)",
                        "Voluntary Monday/Thursday fast (Tirmidhi 747)",
                        "Ayuno voluntario de lunes/jueves (Tirmidhi 747)",
                    )
                }
                result.add(
                    ScheduledIslamicEvent(
                        id = "fasting_day",
                        title = "$brand · ${pickLang(lang, "صيام مستحبّ غداً", "Jeûne recommandé demain", "Recommended fast tomorrow", "Ayuno recomendado mañana")}",
                        body = reason,
                        lunarDependent = isWhiteDay,
                        triggerAtMs = reminderMorning,
                    )
                )
            }
        }
        return result.filter { it.triggerAtMs > nowMs }
    }

    fun isPreReminderEnabledFor(settings: UserSettings, prayer: PrayerName): Boolean = when (prayer) {
        PrayerName.FAJR -> settings.preRemindFajr
        PrayerName.DHUHR -> settings.preRemindDhuhr
        PrayerName.ASR -> settings.preRemindAsr
        PrayerName.MAGHRIB -> settings.preRemindMaghrib
        PrayerName.ISHA -> settings.preRemindIsha
        else -> false
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return runCatching { am.canScheduleExactAlarms() }.getOrDefault(false)
    }

    private fun scheduleWithExactOrFallback(
        am: AlarmManager,
        triggerAtMs: Long,
        pi: PendingIntent,
        preferExact: Boolean,
    ) {
        val useExact = preferExact && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                runCatching { am.canScheduleExactAlarms() }.getOrDefault(false)
            )
        if (useExact) {
            val exactOk = runCatching {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }.isSuccess
            if (exactOk) return
        }
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }.onFailure {
            runCatching { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }

    fun scheduleDailyPrayers(context: Context) {
        val prefs = UserPreferencesRepository(context)
        val settings = runBlocking { prefs.settingsFlow.first() }
        val lang = settings.language
        val brand = brandPrefix(lang)
        ensureChannels(context, lang)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel existing alarms (prayer time, pre-reminder, events, suhur/iftar, smart, custom) to prevent duplicates
        PrayerName.entries.forEachIndexed { idx, _ ->
            cancelPending(context, am, 1000 + idx)
            cancelPending(context, am, 2000 + idx)
        }
        for (i in 0..7) cancelPending(context, am, 3000 + i)
        cancelPending(context, am, 3100)
        cancelPending(context, am, 3101)
        for (code in 4001..4004) cancelPending(context, am, code)
        for (i in 0 until 20) cancelPending(context, am, 5000 + i)

        if (settings.silentMode || settings.muteAllNotifications) {
            PersistentPrayerNotificationManager.cancelNotificationAndRefresh(context)
            return
        }

        val loc = com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
        val method = PrayerMethod.fromId(settings.calculationMethodId)
        val juristic = AsrJuristic.fromId(settings.asrJuristic)
        val highLatRule = HighLatitudeRule.fromId(settings.highLatitudeRule)
        val now = System.currentTimeMillis()
        val (times, tomorrowTimes) = PersistentPrayerNotificationManager.resolveTodayAndTomorrowTimes(settings, now)
        val tomorrowByName = tomorrowTimes.listOfFive().toMap()
        times.listOfFive().forEachIndexed { idx, (name, timeMs) ->
            val adhanForPrayer = settings.adhanEnabled && when (name) {
                PrayerName.FAJR -> settings.adhanFajr
                PrayerName.DHUHR -> settings.adhanDhuhr
                PrayerName.ASR -> settings.adhanAsr
                PrayerName.MAGHRIB -> settings.adhanMaghrib
                PrayerName.ISHA -> settings.adhanIsha
                else -> false
            }
            val targetMs = if (timeMs > now) timeMs else (tomorrowByName[name] ?: (timeMs + 86_400_000L))

            if (adhanForPrayer) {
                val perPrayerMode = settings.adhanModeFor(name)
                val effectiveSoundMode = when {
                    perPrayerMode == "silent" || perPrayerMode == "vibrate" -> "silent"
                    else -> settings.prayerSoundMode
                }
                val effectiveVibrate = when (perPrayerMode) {
                    "silent" -> false
                    "vibrate" -> true
                    else -> settings.prayerVibrate
                }
                scheduleSingle(
                    context, am, 1000 + idx, targetMs,
                    name, name == PrayerName.FAJR && settings.fajrAdhanSpecial,
                    alertKind = "adhan",
                    soundMode = effectiveSoundMode,
                    vibrate = effectiveVibrate,
                    preferExact = settings.useExactAlarms,
                    alertMode = perPrayerMode,
                    customAudioPath = if (perPrayerMode == "full") settings.customAdhanFilePath else "",
                    langCode = lang.code,
                )
            }

            // Independent pre-prayer reminder (distinct from Adhan & prayer-time alert)
            if (settings.preReminderMinutes > 0 && isPreReminderEnabledFor(settings, name)) {
                val reminderMs = targetMs - settings.preReminderMinutes * 60_000L
                if (reminderMs > now) {
                    scheduleSingle(
                        context, am, 2000 + idx, reminderMs,
                        name, false,
                        alertKind = "pre_reminder",
                        soundMode = settings.prayerSoundMode,
                        vibrate = settings.prayerVibrate,
                        reminderMin = settings.preReminderMinutes,
                        preferExact = settings.useExactAlarms,
                        langCode = lang.code,
                    )
                }
            }
        }

        // Optional Suhur & Iftar reminders during Ramadan
        val cityTz = java.util.TimeZone.getTimeZone(loc.timeZoneId)
        val todayAdj = Calendar.getInstance(cityTz).apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
        val hijriToday = PrayerTimeCalculator.gregorianToHijri(todayAdj)
        if (settings.eventRemindSuhurIftar && hijriToday.month == 9) {
            val suhurMs = times.imsakMillis - 20 * 60_000L
            if (suhurMs > now) {
                scheduleEventAlarm(
                    context, am, 3100, suhurMs,
                    "$brand · ${pickLang(lang, "تذكير السحور", "Rappel Suhur", "Suhur reminder", "Recordatorio de Suhur")}",
                    pickLang(
                        lang,
                        "يقترب وقت الإمساك خلال ٢٠ دقيقة (بحسب ضبطك لرؤية الهلال).",
                        "Imsak approche dans 20 min (date Ramadan selon votre réglage lunaire).",
                        "Imsak is in about 20 minutes (per your lunar adjustment).",
                        "Imsak en unos 20 minutos (según su ajuste lunar).",
                    ),
                    settings.prayerSoundMode, settings.prayerVibrate
                )
            }
            val iftarMs = times.iftarMillis - 10 * 60_000L
            if (iftarMs > now) {
                scheduleEventAlarm(
                    context, am, 3101, iftarMs,
                    "$brand · ${pickLang(lang, "تذكير الإفطار", "Rappel Iftar", "Iftar reminder", "Recordatorio de Iftar")}",
                    pickLang(
                        lang,
                        "يقترب أذان المغرب وموعد الإفطار خلال نحو ١٠ دقائق.",
                        "Maghrib / rupture du jeûne dans environ 10 minutes.",
                        "Maghrib / breaking the fast in about 10 minutes.",
                        "Maghrib / ruptura del ayuno en unos 10 minutos.",
                    ),
                    settings.prayerSoundMode, settings.prayerVibrate
                )
            }
        }

        // Islamic calendar & recommended fasting reminders
        computeEventReminders(settings, now, loc.timeZoneId).take(8).forEachIndexed { i, ev ->
            scheduleEventAlarm(
                context, am, 3000 + i, ev.triggerAtMs,
                ev.title, ev.body, settings.prayerSoundMode, settings.prayerVibrate,
                preferExact = settings.useExactAlarms,
            )
        }

        // Phase 5: Smart alarms (recalculated automatically when city/timezone changes)
        if (settings.smartFajrWakeEnabled) {
            val fajrWakeMs = com.example.domain.SmartAlarmCalculator.nextFajrWakeMillis(
                today = times,
                tomorrow = tomorrowTimes,
                minutesBefore = settings.smartFajrWakeMinutesBefore,
                nowMs = now,
            )
            if (fajrWakeMs != null) {
                scheduleEventAlarm(
                    context, am, 4001, fajrWakeMs,
                    "$brand · ${pickLang(lang, "الاستيقاظ للفجر", "Réveil Fajr", "Fajr wake-up", "Despertar para Fajr")}",
                    pickLang(
                        lang,
                        "يقترب وقت الفجر خلال ${settings.smartFajrWakeMinutesBefore} دقيقة.",
                        "Fajr approche dans ${settings.smartFajrWakeMinutesBefore} min.",
                        "Fajr is in ${settings.smartFajrWakeMinutesBefore} minutes.",
                        "Fajr en ${settings.smartFajrWakeMinutesBefore} minutos.",
                    ),
                    settings.smartAlarmSoundMode, settings.prayerVibrate,
                    preferExact = settings.useExactAlarms,
                )
            }
        }
        if (settings.smartLastThirdWakeEnabled) {
            val lastThirdMs = com.example.domain.SmartAlarmCalculator.nextLastThirdWakeMillis(
                today = times,
                tomorrow = tomorrowTimes,
                offsetMinutes = settings.smartLastThirdOffsetMin,
                nowMs = now,
            )
            if (lastThirdMs != null) {
                scheduleEventAlarm(
                    context, am, 4002, lastThirdMs,
                    "$brand · ${pickLang(lang, "الثلث الأخير من الليل", "Dernier tiers de la nuit", "Last third of the night", "Último tercio de la noche")}",
                    pickLang(
                        lang,
                        "وقت مبارك لقيام الليل والتهجّد والدعاء.",
                        "Temps béni pour Qiyam al-Layl / Tahajjud et les invocations.",
                        "Blessed time for Qiyam al-Layl / Tahajjud and supplication.",
                        "Tiempo bendecido para Qiyam al-Layl / Tahajjud y súplicas.",
                    ),
                    settings.smartAlarmSoundMode, settings.prayerVibrate,
                    preferExact = settings.useExactAlarms,
                )
            }
        }
        if (settings.smartFastingMonThuEnabled) {
            val fastMs = com.example.domain.SmartAlarmCalculator.nextWeeklyDaysMillis(
                targetDaysOfWeek = setOf(Calendar.SUNDAY, Calendar.WEDNESDAY),
                hour = 20,
                minute = 0,
                nowMs = now,
                timeZoneId = loc.timeZoneId,
            )
            if (fastMs != null) {
                scheduleEventAlarm(
                    context, am, 4003, fastMs,
                    "$brand · ${pickLang(lang, "صيام مستحبّ غداً", "Jeûne recommandé demain", "Recommended fast tomorrow", "Ayuno recomendado mañana")}",
                    pickLang(
                        lang,
                        "صيام سنّة الاثنين والخميس (جامع الترمذي ٧٤٧).",
                        "Jeûne surérogatoire du lundi / jeudi (Jami' at-Tirmidhi 747).",
                        "Voluntary Monday / Thursday fast (Jami' at-Tirmidhi 747).",
                        "Ayuno voluntario de lunes / jueves (Jami' at-Tirmidhi 747).",
                    ),
                    settings.smartAlarmSoundMode, settings.prayerVibrate,
                    preferExact = settings.useExactAlarms,
                )
            }
        }
        if (settings.smartFridayKahfEnabled) {
            val kahfMs = com.example.domain.SmartAlarmCalculator.nextWeeklyDaysMillis(
                targetDaysOfWeek = setOf(Calendar.FRIDAY),
                hour = 10,
                minute = 0,
                nowMs = now,
                timeZoneId = loc.timeZoneId,
            )
            if (kahfMs != null) {
                scheduleEventAlarm(
                    context, am, 4004, kahfMs,
                    "$brand · ${pickLang(lang, "الجمعة · سورة الكهف", "Vendredi · Sourate Al-Kahf", "Friday · Surah Al-Kahf", "Viernes · Sura Al-Kahf")}",
                    pickLang(
                        lang,
                        "تذكير يوم الجمعة: قراءة سورة الكهف (١٨).",
                        "Rappel du vendredi : lecture de la sourate Al-Kahf (18).",
                        "Friday reminder: recite Surah Al-Kahf (18).",
                        "Recordatorio del viernes: lectura de la sura Al-Kahf (18).",
                    ),
                    settings.smartAlarmSoundMode, settings.prayerVibrate,
                    preferExact = settings.useExactAlarms,
                )
            }
        }

        // Phase 5: User-authored personal alarms (up to 20)
        val customAlarms = com.example.domain.CustomAlarmsCodec.decode(settings.customAlarmsJson)
        customAlarms.take(20).forEachIndexed { idx, alarm ->
            val triggerMs = alarm.nextTriggerMillis(now, loc.timeZoneId) ?: return@forEachIndexed
            val title = if (alarm.label.isNotBlank()) {
                "$brand · ${alarm.label}"
            } else {
                "$brand · ${pickLang(lang, "منبّه شخصي", "Alarme personnelle", "Personal alarm", "Alarma personal")}"
            }
            scheduleEventAlarm(
                context, am, 5000 + idx, triggerMs,
                title,
                alarm.formattedTime(settings.use24HourFormat),
                alarm.soundMode,
                alarm.vibrate,
                preferExact = settings.useExactAlarms,
            )
        }

        // LOT 1: Sync persistent pre-prayer countdown notification & schedule boundary refresh
        PersistentPrayerNotificationManager.syncWithSettings(context, settings, now)
    }

    private fun scheduleSingle(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        triggerAtMs: Long,
        prayerName: PrayerName,
        isFajrSpecial: Boolean,
        alertKind: String,
        soundMode: String,
        vibrate: Boolean,
        reminderMin: Int = 0,
        preferExact: Boolean = true,
        alertMode: String = "full",
        customAudioPath: String = "",
        langCode: String = AppLanguage.AR.code,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerName.name)
            putExtra(EXTRA_IS_FAJR, isFajrSpecial)
            putExtra(EXTRA_IS_REMINDER, alertKind == "pre_reminder")
            putExtra(EXTRA_ALERT_KIND, alertKind)
            putExtra(EXTRA_SOUND_MODE, soundMode)
            putExtra(EXTRA_ALERT_MODE, alertMode)
            putExtra(EXTRA_CUSTOM_AUDIO_PATH, customAudioPath)
            putExtra(EXTRA_VIBRATE, vibrate)
            putExtra(EXTRA_REMINDER_MIN, reminderMin)
            putExtra(EXTRA_LANG_CODE, langCode)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleWithExactOrFallback(am, triggerAtMs, pi, preferExact = preferExact)
    }

    private fun scheduleEventAlarm(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        triggerAtMs: Long,
        title: String,
        body: String,
        soundMode: String,
        vibrate: Boolean,
        preferExact: Boolean = true,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_KIND, "event")
            putExtra(EXTRA_CUSTOM_TITLE, title)
            putExtra(EXTRA_CUSTOM_BODY, body)
            putExtra(EXTRA_SOUND_MODE, soundMode)
            putExtra(EXTRA_VIBRATE, vibrate)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleWithExactOrFallback(am, triggerAtMs, pi, preferExact = preferExact)
    }

    private fun cancelPending(context: Context, am: AlarmManager, reqCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        isFajrSpecial: Boolean = false,
        notificationId: Int = 7001,
        alertKind: String = "adhan",
        soundMode: String = "default",
        vibrate: Boolean = true,
        alertMode: String = "full",
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val channel = when {
            alertKind == "pre_reminder" -> CHANNEL_PRE_REMINDER
            alertKind == "event" -> CHANNEL_ISLAMIC_EVENTS
            alertMode == "silent" -> CHANNEL_ADHAN_SILENT
            alertMode == "vibrate" -> CHANNEL_ADHAN_VIBRATE
            isFajrSpecial -> CHANNEL_FAJR
            else -> CHANNEL_ADHAN
        }
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (alertKind == "adhan" && alertMode != "silent") NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPi)

        when {
            alertMode == "silent" || soundMode == "silent" -> builder.setSilent(true)
            alertMode == "vibrate" -> {
                builder.setSound(null)
                builder.setVibrate(longArrayOf(0L, 280L, 180L, 280L))
            }
            soundMode == "alarm" -> builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            else -> builder.setSound(
                RingtoneManager.getDefaultUri(
                    if (isFajrSpecial) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION
                )
            )
        }
        if (!vibrate || alertMode == "silent") {
            builder.setVibrate(longArrayOf(0L))
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.notify(notificationId, builder.build()) }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alertKind = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ALERT_KIND)
            ?: if (intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_REMINDER, false)) "pre_reminder" else "adhan"
        val soundMode = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_SOUND_MODE) ?: "default"
        val alertMode = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ALERT_MODE) ?: "full"
        val customAudioPath = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CUSTOM_AUDIO_PATH).orEmpty()
        val vibrate = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_VIBRATE, true)
        val langCode = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_LANG_CODE)
        val lang = if (!langCode.isNullOrBlank()) {
            AppLanguage.fromCode(langCode)
        } else {
            runCatching {
                runBlocking { UserPreferencesRepository(context).settingsFlow.first() }.language
            }.getOrDefault(AppLanguage.AR)
        }
        val brand = pickLang(lang, "بِسْمِ اللَّهِ", "Bismillah", "Bismillah", "Bismillah")

        if (alertKind == "event") {
            val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CUSTOM_TITLE)
                ?: "$brand · ${pickLang(lang, "تذكير", "Rappel", "Reminder", "Recordatorio")}"
            val body = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CUSTOM_BODY) ?: ""
            PrayerAlarmScheduler.showNotification(
                context = context,
                title = title,
                body = body,
                isFajrSpecial = false,
                notificationId = 7300 + (title.hashCode() and 0x0FFF),
                alertKind = "event",
                soundMode = soundMode,
                vibrate = vibrate,
                alertMode = alertMode,
            )
        } else {
            val prayerKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: PrayerName.FAJR.name
            val prayerEnum = PrayerName.entries.firstOrNull { it.name == prayerKey }
            val prayerLabel = if (prayerEnum != null) {
                PersistentPrayerNotificationManager.prayerLocalizedName(prayerEnum, lang)
            } else {
                pickLang(lang, "الصلاة", "Prière", "Prayer", "Oración")
            }
            val isFajr = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_FAJR, false)
            val reminderMin = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_REMINDER_MIN, 0)
            val title = if (alertKind == "pre_reminder") {
                pickLang(
                    lang,
                    "$brand · تذكير $prayerLabel${if (reminderMin > 0) " (قبل $reminderMin د)" else ""}",
                    "$brand · Rappel $prayerLabel${if (reminderMin > 0) " (-${reminderMin} min)" else ""}",
                    "$brand · $prayerLabel reminder${if (reminderMin > 0) " (-${reminderMin} min)" else ""}",
                    "$brand · Recordatorio $prayerLabel${if (reminderMin > 0) " (-${reminderMin} min)" else ""}",
                )
            } else {
                pickLang(
                    lang,
                    "$brand · أذان $prayerLabel",
                    "$brand · Adhan $prayerLabel",
                    "$brand · $prayerLabel Adhan",
                    "$brand · Adhan $prayerLabel",
                )
            }
            val body = if (alertKind == "pre_reminder") {
                pickLang(
                    lang,
                    "اقترب وقت صلاة $prayerLabel.",
                    "La prière de $prayerLabel approche.",
                    "$prayerLabel prayer is approaching.",
                    "Se acerca la oración de $prayerLabel.",
                )
            } else {
                pickLang(
                    lang,
                    "حيّ على الصلاة · حان الآن وقت صلاة $prayerLabel.",
                    "Hayya 'ala as-Salah · C'est l'heure de la prière de $prayerLabel.",
                    "Hayya 'ala as-Salah · It is time for $prayerLabel prayer.",
                    "Hayya 'ala as-Salah · Es la hora de la oración de $prayerLabel.",
                )
            }
            val prayerIdx = PrayerName.entries.indexOfFirst { it.name == prayerKey }.coerceAtLeast(0)
            val playCustomAudio = alertKind == "adhan" &&
                alertMode == "full" &&
                soundMode != "silent" &&
                AdhanAudioPlayer.isCustomAudioValid(customAudioPath)
            PrayerAlarmScheduler.showNotification(
                context = context,
                title = title,
                body = body,
                isFajrSpecial = isFajr,
                notificationId = (if (alertKind == "pre_reminder") 7200 else 7100) + prayerIdx,
                alertKind = alertKind,
                soundMode = if (playCustomAudio) "silent" else soundMode,
                vibrate = vibrate,
                alertMode = alertMode,
            )
            if (playCustomAudio) {
                AdhanAudioPlayer.playPreviewOrAlert(
                    context = context,
                    customFilePath = customAudioPath,
                    useAlarmUsage = (soundMode == "alarm" || isFajr),
                    respectRingerMode = true,
                )
            }
        }
        val pending = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerAlarmScheduler.scheduleDailyPrayers(appCtx)
            } finally {
                pending.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    PrayerAlarmScheduler.scheduleDailyPrayers(appCtx)
                    com.example.widget.WidgetStyleHelper.refreshAllWidgets(appCtx)
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
