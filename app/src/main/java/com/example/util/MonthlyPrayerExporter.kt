package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.catalog.CityPreset
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.HighLatitudeRule
import com.example.domain.HijriDate
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class MonthlyPrayerRow(
    val gregorianDay: Int,
    val gregorianShortDate: String,
    val weekdayShort: String,
    val hijri: HijriDate,
    val hijriShortDate: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val isToday: Boolean,
)

data class MonthlyCalendarMeta(
    val cityLabel: String,
    val countryLabel: String,
    val monthTitle: String,
    val secondaryMonthTitle: String,
    val methodLabel: String,
    val asrLabel: String,
    val highLatLabel: String,
    val prayerOffsetsLabel: String,
    val hijriOffsetLabel: String,
    val timeZoneId: String,
    val offlineNote: String,
)

/**
 * LOT 5 — Offline Monthly Prayer Timetable Builder, Text Formatter, and PDF Exporter.
 *
 * Uses Android's native [PdfDocument] (zero third-party dependencies, zero storage permissions)
 * and shares through [FileProvider] (`${applicationId}.fileprovider`).
 */
object MonthlyPrayerExporter {

    fun buildMonthlyMeta(
        settings: UserSettings,
        city: CityPreset,
        monthTitle: String,
        secondaryMonthTitle: String,
        useArabicDigits: Boolean,
    ): MonthlyCalendarMeta {
        val lang = settings.language
        val method = PrayerMethod.fromId(settings.calculationMethodId)
        val juristic = AsrJuristic.fromId(settings.asrJuristic)
        val highLat = HighLatitudeRule.fromId(settings.highLatitudeRule)
        val activeLoc = com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
        val cityLabel = if (activeLoc.isNearestMosqueSynced) {
            activeLoc.locationWithMosqueLabel(lang, useArabicDigits)
        } else {
            if (lang == AppLanguage.AR) city.nameAr else city.nameLatin
        }
        val countryLabel = city.country

        val rawOffsets = listOf(
            settings.fajrOffsetMin,
            settings.dhuhrOffsetMin,
            settings.asrOffsetMin,
            settings.maghribOffsetMin,
            settings.ishaOffsetMin,
        )
        val offsetsLabel = if (rawOffsets.all { it == 0 }) {
            pickLang(lang, "تعديل الدقائق: لا يوجد", "Ajustements : 0 min", "Offsets: none", "Ajustes: 0 min")
        } else {
            val f = formatSigned(settings.fajrOffsetMin)
            val d = formatSigned(settings.dhuhrOffsetMin)
            val a = formatSigned(settings.asrOffsetMin)
            val m = formatSigned(settings.maghribOffsetMin)
            val i = formatSigned(settings.ishaOffsetMin)
            val text = pickLang(
                lang,
                "فجر $f · ظهر $d · عصر $a · مغرب $m · عشاء $i د",
                "Fajr $f · Dhuhr $d · Asr $a · Maghrib $m · Isha $i min",
                "Fajr $f · Dhuhr $d · Asr $a · Maghrib $m · Isha $i min",
                "Fajr $f · Dhuhr $d · Asr $a · Maghrib $m · Isha $i min",
            )
            convertDigits(text, useArabicDigits)
        }

        val hijriOffsetLabel = convertDigits(
            pickLang(
                lang,
                "تعديل التاريخ الهجري: ${formatSigned(settings.hijriOffsetDays)} يوم",
                "Ajustement hégirien : ${formatSigned(settings.hijriOffsetDays)} j",
                "Hijri adjustment: ${formatSigned(settings.hijriOffsetDays)} d",
                "Ajuste hégira: ${formatSigned(settings.hijriOffsetDays)} d",
            ),
            useArabicDigits,
        )

        val offlineNote = if (activeLoc.isNearestMosqueSynced) {
            pickLang(
                lang,
                "مضبوط على إحداثيات المسجد الأقرب (${activeLoc.mosqueLabel(lang)} — خرائط الشوارع المفتوحة) — قد تختلف أوقات الإقامة داخل المسجد.",
                "Aligné sur les coordonnées de la mosquée la plus proche (${activeLoc.mosqueLabel(lang)} — OpenStreetMap) — l'iqamah local peut varier.",
                "Aligned to the nearest mosque coordinates (${activeLoc.mosqueLabel(lang)} — OpenStreetMap) — local iqamah may vary.",
                "Alineado con la mezquita más cercana (${activeLoc.mosqueLabel(lang)} — OpenStreetMap) — la iqamah local puede variar.",
            )
        } else {
            pickLang(
                lang,
                "محسوب فلكيًا دون إنترنت — يرجى مراعاة إعلانات المسجد المحلي ورؤية الهلال.",
                "Calcul astronomique hors ligne — à comparer avec les horaires officiels de votre mosquée locale.",
                "Computed offline astronomically — cross-check with your local mosque and lunar sighting.",
                "Calculado sin conexión — contraste con los horarios de su mezquita local.",
            )
        }

        return MonthlyCalendarMeta(
            cityLabel = cityLabel,
            countryLabel = countryLabel,
            monthTitle = monthTitle,
            secondaryMonthTitle = secondaryMonthTitle,
            methodLabel = method.label(lang.code),
            asrLabel = juristic.label(lang.code),
            highLatLabel = highLat.label(lang.code),
            prayerOffsetsLabel = offsetsLabel,
            hijriOffsetLabel = hijriOffsetLabel,
            timeZoneId = city.timeZoneId,
            offlineNote = offlineNote,
        )
    }

    fun buildMonthlyRows(
        settings: UserSettings,
        city: CityPreset,
        days: List<Calendar>,
        todayKey: String,
        useArabicDigits: Boolean,
    ): List<MonthlyPrayerRow> {
        val lang = settings.language
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val method = PrayerMethod.fromId(settings.calculationMethodId)
        val juristic = AsrJuristic.fromId(settings.asrJuristic)
        val highLat = HighLatitudeRule.fromId(settings.highLatitudeRule)
        val locale = Locale.forLanguageTag(lang.code)
        val gregFmt = SimpleDateFormat("dd/MM", locale).apply { timeZone = tz }
        val dayNameFmt = SimpleDateFormat("EEE", locale).apply { timeZone = tz }

        return days.map { dayCal ->
            val cloned = (dayCal.clone() as Calendar).apply { timeZone = tz }
            val adjCal = (cloned.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
            }
            val hijri = PrayerTimeCalculator.gregorianToHijri(adjCal)
            val times = PrayerTimeCalculator.calculate(
                latitude = city.latitude,
                longitude = city.longitude,
                timeZoneId = city.timeZoneId,
                method = method,
                fajrOffsetMin = settings.fajrOffsetMin,
                dhuhrOffsetMin = settings.dhuhrOffsetMin,
                asrOffsetMin = settings.asrOffsetMin,
                maghribOffsetMin = settings.maghribOffsetMin,
                ishaOffsetMin = settings.ishaOffsetMin,
                dateCalendar = cloned,
                computeTomorrow = false,
                asrJuristic = juristic,
                highLatitudeRule = highLat,
            )
            val key = "${cloned.get(Calendar.YEAR)}-${cloned.get(Calendar.MONTH) + 1}-${cloned.get(Calendar.DAY_OF_MONTH)}"
            val hijriShort = convertDigits("${hijri.day}/${hijri.month}", useArabicDigits)
            val gregShort = convertDigits(gregFmt.format(cloned.time), useArabicDigits)
            val use24h = settings.use24HourFormat
            MonthlyPrayerRow(
                gregorianDay = cloned.get(Calendar.DAY_OF_MONTH),
                gregorianShortDate = gregShort,
                weekdayShort = dayNameFmt.format(cloned.time),
                hijri = hijri,
                hijriShortDate = hijriShort,
                fajr = convertDigits(times.formatTimeLocalized(times.fajrMillis, use24h, lang.code), useArabicDigits),
                sunrise = convertDigits(times.formatTimeLocalized(times.sunriseMillis, use24h, lang.code), useArabicDigits),
                dhuhr = convertDigits(times.formatTimeLocalized(times.dhuhrMillis, use24h, lang.code), useArabicDigits),
                asr = convertDigits(times.formatTimeLocalized(times.asrMillis, use24h, lang.code), useArabicDigits),
                maghrib = convertDigits(times.formatTimeLocalized(times.maghribMillis, use24h, lang.code), useArabicDigits),
                isha = convertDigits(times.formatTimeLocalized(times.ishaMillis, use24h, lang.code), useArabicDigits),
                fajrMillis = times.fajrMillis,
                sunriseMillis = times.sunriseMillis,
                dhuhrMillis = times.dhuhrMillis,
                asrMillis = times.asrMillis,
                maghribMillis = times.maghribMillis,
                ishaMillis = times.ishaMillis,
                isToday = key == todayKey,
            )
        }
    }

    fun formatMonthlyShareText(
        meta: MonthlyCalendarMeta,
        rows: List<MonthlyPrayerRow>,
        lang: AppLanguage,
    ): String {
        val sb = StringBuilder()
        val appTitle = pickLang(lang, "بسم الله — الحصة الشهرية لمواقيت الصلاة", "Bismillah — Calendrier mensuel des prières", "Bismillah — Monthly Prayer Timetable", "Bismillah — Calendario mensual de oración")
        sb.appendLine(appTitle)
        sb.appendLine("${meta.monthTitle} (${meta.secondaryMonthTitle})")
        sb.appendLine("${meta.cityLabel} · ${meta.countryLabel} · ${meta.timeZoneId}")
        sb.appendLine("${meta.methodLabel} · ${meta.asrLabel}")
        sb.appendLine("${meta.highLatLabel} · ${meta.prayerOffsetsLabel}")
        sb.appendLine(meta.hijriOffsetLabel)
        sb.appendLine()
        val hdr = pickLang(
            lang,
            "اليوم | هجري | فجر | شروق | ظهر | عصر | مغرب | عشاء",
            "Date | Hég. | Fajr | Lever | Dhuhr | Asr | Maghrib | Isha",
            "Date | Hijri | Fajr | Sunrise | Dhuhr | Asr | Maghrib | Isha",
            "Fecha | Hég. | Fajr | Salida | Dhuhr | Asr | Maghrib | Isha",
        )
        sb.appendLine(hdr)
        sb.appendLine("--------------------------------------------------")
        rows.forEach { r ->
            sb.appendLine(
                "${r.gregorianShortDate} | ${r.hijriShortDate} | ${r.fajr} | ${r.sunrise} | ${r.dhuhr} | ${r.asr} | ${r.maghrib} | ${r.isha}"
            )
        }
        sb.appendLine()
        sb.append(meta.offlineNote)
        return sb.toString()
    }

    /**
     * Generates an A4 portrait PDF timetable inside `cacheDir/exports/` and returns its
     * [FileProvider] content URI ready for sharing via `Intent.ACTION_SEND`.
     */
    fun exportMonthlyPdf(
        context: Context,
        meta: MonthlyCalendarMeta,
        rows: List<MonthlyPrayerRow>,
        lang: AppLanguage,
    ): Result<Uri> = runCatching {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 28f

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val bgHeader = Paint().apply {
            color = Color.parseColor("#0F2A22")
            style = Paint.Style.FILL
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5BA47")
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10f
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#263238")
            textSize = 8.5f
        }
        val headerRowBg = Paint().apply {
            color = Color.parseColor("#1B4332")
            style = Paint.Style.FILL
        }
        val headerRowText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val rowEvenBg = Paint().apply {
            color = Color.parseColor("#F4F7F5")
            style = Paint.Style.FILL
        }
        val rowTodayBg = Paint().apply {
            color = Color.parseColor("#FFF4D4")
            style = Paint.Style.FILL
        }
        val rowText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 8.3f
            textAlign = Paint.Align.CENTER
        }
        val rowTextBold = Paint(rowText).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.6f
            style = Paint.Style.STROKE
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }

        // Top banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 74f, bgHeader)
        val bannerTitle = pickLang(
            lang,
            "بِسْمِ اللَّهِ — الجدول الشهري لمواقيت الصلاة",
            "BISMILLAH — Calendrier mensuel des prières",
            "BISMILLAH — Monthly Prayer Timetable",
            "BISMILLAH — Calendario mensual de oración",
        )
        canvas.drawText(bannerTitle, margin, 32f, titlePaint)
        canvas.drawText(
            "${meta.monthTitle} · ${meta.secondaryMonthTitle}",
            margin,
            50f,
            subtitlePaint,
        )
        canvas.drawText(
            "${meta.cityLabel} · ${meta.countryLabel} · ${meta.timeZoneId}",
            margin,
            64f,
            subtitlePaint,
        )

        // Metadata strip
        var y = 92f
        canvas.drawText("${meta.methodLabel}  |  ${meta.asrLabel}", margin, y, metaPaint)
        y += 13f
        canvas.drawText("${meta.highLatLabel}  |  ${meta.prayerOffsetsLabel}  |  ${meta.hijriOffsetLabel}", margin, y, metaPaint)
        y += 14f

        // Table columns (8 columns across printable width)
        val tableWidth = pageWidth - margin * 2
        val colWeights = floatArrayOf(1.1f, 0.9f, 1f, 1f, 1f, 1f, 1f, 1f)
        val totalWeight = colWeights.sum()
        val colX = FloatArray(colWeights.size + 1)
        colX[0] = margin
        for (i in colWeights.indices) {
            colX[i + 1] = colX[i] + (colWeights[i] / totalWeight) * tableWidth
        }

        val headers = when (lang) {
            AppLanguage.AR -> arrayOf("ميلادي", "هجري", "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
            AppLanguage.EN -> arrayOf("Greg.", "Hijri", "Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
            AppLanguage.ES -> arrayOf("Greg.", "Hég.", "Fajr", "Salida", "Dhuhr", "Asr", "Maghrib", "Isha")
            else -> arrayOf("Grég.", "Hég.", "Fajr", "Lever", "Dhuhr", "Asr", "Maghrib", "Isha")
        }

        val headerHeight = 22f
        canvas.drawRect(margin, y, margin + tableWidth, y + headerHeight, headerRowBg)
        headers.forEachIndexed { idx, lbl ->
            val cx = (colX[idx] + colX[idx + 1]) / 2f
            canvas.drawText(lbl, cx, y + 14.5f, headerRowText)
        }
        y += headerHeight

        val maxTableBottom = pageHeight - 44f
        val rowCount = rows.size.coerceAtLeast(1)
        val rowHeight = ((maxTableBottom - y) / rowCount).coerceIn(14f, 21f)

        rows.forEachIndexed { idx, r ->
            if (r.isToday) {
                canvas.drawRect(margin, y, margin + tableWidth, y + rowHeight, rowTodayBg)
            } else if (idx % 2 == 1) {
                canvas.drawRect(margin, y, margin + tableWidth, y + rowHeight, rowEvenBg)
            }
            canvas.drawRect(margin, y, margin + tableWidth, y + rowHeight, borderPaint)

            val cells = arrayOf(
                r.gregorianShortDate,
                r.hijriShortDate,
                r.fajr,
                r.sunrise,
                r.dhuhr,
                r.asr,
                r.maghrib,
                r.isha,
            )
            val paint = if (r.isToday) rowTextBold else rowText
            val textY = y + rowHeight * 0.68f
            cells.forEachIndexed { cIdx, text ->
                val cx = (colX[cIdx] + colX[cIdx + 1]) / 2f
                canvas.drawText(text, cx, textY, paint)
            }
            y += rowHeight
        }

        // Footer
        canvas.drawText(meta.offlineNote, pageWidth / 2f, pageHeight - 20f, footerPaint)
        doc.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeSlug = meta.cityLabel.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "calendar" }
        val outFile = File(exportDir, "bismillah_prayer_${safeSlug}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun shareMonthlyText(context: Context, text: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    fun shareMonthlyPdf(context: Context, pdfUri: Uri, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    private fun formatSigned(value: Int): String = if (value > 0) "+$value" else "$value"
}
