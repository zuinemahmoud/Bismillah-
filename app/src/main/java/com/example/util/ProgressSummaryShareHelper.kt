package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.domain.ProgressDashboardSnapshot
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

/**
 * Renders a crisp, sober obsidian-gold visual progress summary card (1080x1350 PNG)
 * backed strictly by real user-logged dashboard metrics, saved under cacheDir/exports/
 * for sharing through the existing FileProvider.
 */
object ProgressSummaryShareHelper {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350

    fun renderSummaryBitmap(
        snapshot: ProgressDashboardSnapshot,
        lang: AppLanguage,
        useArabicDigits: Boolean,
        dateLabel: String,
    ): Bitmap {
        val fmt: (String) -> String = { convertDigits(it, useArabicDigits) }
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Obsidian vertical background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, HEIGHT.toFloat(),
                intArrayOf(Color.parseColor("#0D1218"), Color.parseColor("#080B0F"), Color.parseColor("#111720")),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        val gold = Color.parseColor("#D4AF37")
        val emerald = Color.parseColor("#34A87F")
        val sky = Color.parseColor("#5FA8D3")
        val cardBg = Color.parseColor("#141B24")
        val borderGold = Color.parseColor("#55D4AF37")
        val textWhite = Color.parseColor("#F4F1EA")
        val textMuted = Color.parseColor("#A8B0BA")

        // Subtle outer border
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderGold
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        c.drawRoundRect(RectF(42f, 42f, WIDTH - 42f, HEIGHT - 42f), 38f, 38f, framePaint)

        // Subtle geometric corner arcs
        val motifPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#24D4AF37")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        c.drawCircle(WIDTH - 110f, 110f, 140f, motifPaint)
        c.drawCircle(WIDTH - 110f, 110f, 200f, motifPaint)
        c.drawCircle(110f, HEIGHT - 110f, 140f, motifPaint)

        // Header
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 56f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(
            pickLang(lang, "بِسْمِ اللَّهِ", "Bismillah", "Bismillah", "Bismillah"),
            WIDTH / 2f,
            150f,
            titlePaint,
        )

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(
            pickLang(lang, "ملخص التقدّم الروحي", "Bilan de progression", "Progress Summary", "Resumen de progreso"),
            WIDTH / 2f,
            222f,
            subPaint,
        )

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        val periodStr = fmt(
            pickLang(
                lang,
                "آخر ${snapshot.windowDays} يوم · $dateLabel",
                "${snapshot.windowDays} derniers jours · $dateLabel",
                "Last ${snapshot.windowDays} days · $dateLabel",
                "Últimos ${snapshot.windowDays} días · $dateLabel",
            )
        )
        c.drawText(periodStr, WIDTH / 2f, 274f, datePaint)

        // Divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderGold
            strokeWidth = 2f
        }
        c.drawLine(160f, 316f, WIDTH - 160f, 316f, divPaint)

        // 3 Circular Progress Rings Row
        val dhikrFrac = (snapshot.dhikrGoalDays.toFloat() / snapshot.windowDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val storyFrac = (snapshot.storiesReadTotal.toFloat() / snapshot.storiesCatalogTotal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val ringY = 480f
        drawRing(
            c, WIDTH * 0.22f, ringY, 96f,
            snapshot.prayerRegularityFraction,
            fmt("${(snapshot.prayerRegularityFraction * 100f).roundToInt()}%"),
            pickLang(lang, "الصلوات", "Prières", "Prayers", "Oraciones"),
            gold, textWhite, textMuted,
        )
        drawRing(
            c, WIDTH * 0.50f, ringY, 96f,
            dhikrFrac,
            fmt("${snapshot.dhikrGoalDays}/${snapshot.windowDays}"),
            pickLang(lang, "الأذكار", "Dhikrs", "Dhikr", "Dhikr"),
            emerald, textWhite, textMuted,
        )
        drawRing(
            c, WIDTH * 0.78f, ringY, 96f,
            storyFrac,
            fmt("${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}"),
            pickLang(lang, "القصص", "Récits", "Stories", "Relatos"),
            sky, textWhite, textMuted,
        )

        // 3 Detail Stat Cards
        drawStatCard(
            c, RectF(88f, 675f, WIDTH - 88f, 835f), cardBg, gold, textWhite, textMuted,
            pickLang(lang, "المواظبة على الصلاة", "Régularité des prières", "Prayer Consistency", "Regularidad de oración"),
            fmt("${snapshot.totalPrayersCompleted}/${snapshot.windowDays * 5}"),
            fmt(
                pickLang(
                    lang,
                    "أيام مكتملة: ${snapshot.prayerPerfectDays} · السلسلة: ${snapshot.prayerStreakDays} يوم",
                    "Jours complets (5/5) : ${snapshot.prayerPerfectDays} · Série : ${snapshot.prayerStreakDays} j",
                    "Perfect days (5/5): ${snapshot.prayerPerfectDays} · Streak: ${snapshot.prayerStreakDays}d",
                    "Días completos: ${snapshot.prayerPerfectDays} · Racha: ${snapshot.prayerStreakDays}d",
                )
            ),
        )
        drawStatCard(
            c, RectF(88f, 865f, WIDTH - 88f, 1025f), cardBg, emerald, textWhite, textMuted,
            pickLang(lang, "الأذكار والاستغفار", "Dhikrs quotidiens", "Daily Dhikr", "Dhikr diario"),
            fmt("${snapshot.totalDhikrInWindow}"),
            fmt(
                pickLang(
                    lang,
                    "المتوسّط: ${snapshot.averageDhikrPerActiveDay}/يوم · الأعلى: ${snapshot.dhikrPeakDayCount} · السلسلة: ${snapshot.dhikrStreakDays} يوم",
                    "Moy. ${snapshot.averageDhikrPerActiveDay}/j · Record ${snapshot.dhikrPeakDayCount} · Série ${snapshot.dhikrStreakDays} j",
                    "Avg ${snapshot.averageDhikrPerActiveDay}/day · Peak ${snapshot.dhikrPeakDayCount} · Streak ${snapshot.dhikrStreakDays}d",
                    "Prom. ${snapshot.averageDhikrPerActiveDay}/d · Máx ${snapshot.dhikrPeakDayCount} · Racha ${snapshot.dhikrStreakDays}d",
                )
            ),
        )
        drawStatCard(
            c, RectF(88f, 1055f, WIDTH - 88f, 1215f), cardBg, sky, textWhite, textMuted,
            pickLang(lang, "القرآن والقصص", "Récits & lecture du Coran", "Quran & Stories", "Corán y relatos"),
            fmt("${snapshot.khatmaPagesTotal}/604"),
            fmt(
                pickLang(
                    lang,
                    "صفحات الفترة: ${snapshot.totalQuranPagesInWindow} · ختمات: ${snapshot.khatmaCount} · قصص: ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}",
                    "Pages période : ${snapshot.totalQuranPagesInWindow} · Khatma : ${snapshot.khatmaCount} · Récits : ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}",
                    "Pages in period: ${snapshot.totalQuranPagesInWindow} · Khatma: ${snapshot.khatmaCount} · Stories: ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}",
                    "Páginas: ${snapshot.totalQuranPagesInWindow} · Khatma: ${snapshot.khatmaCount} · Relatos: ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal}",
                )
            ),
        )

        // Footer
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        c.drawText(
            pickLang(
                lang,
                "بيانات حقيقية محفوظة محليًا · أهل السنة والجماعة",
                "Données réelles locales · Ahl us-Sunnah",
                "Real local progress data · Ahl us-Sunnah",
                "Datos reales locales · Ahl us-Sunnah",
            ),
            WIDTH / 2f,
            1278f,
            footPaint,
        )

        return bmp
    }

    private fun drawRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        fraction: Float,
        valueText: String,
        label: String,
        accent: Int,
        textColor: Int,
        mutedColor: Int,
    ) {
        val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A333F")
            style = Paint.Style.STROKE
            strokeWidth = 20f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(oval, 0f, 360f, false, trackPaint)

        val sweep = (fraction.coerceIn(0f, 1f) * 360f)
        if (sweep > 1f) {
            val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                style = Paint.Style.STROKE
                strokeWidth = 20f
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(oval, -90f, sweep, false, fgPaint)
        }

        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(valueText, cx, cy + 14f, valPaint)

        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(label, cx, cy + radius + 48f, lblPaint)
    }

    private fun drawStatCard(
        canvas: Canvas,
        rect: RectF,
        bgColor: Int,
        accent: Int,
        textWhite: Int,
        textMuted: Int,
        title: String,
        bigValue: String,
        subtitle: String,
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.drawRoundRect(rect, 28f, 28f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent))
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(rect, 28f, 28f, borderPaint)

        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(
            RectF(rect.left + 20f, rect.top + 28f, rect.left + 30f, rect.bottom - 28f),
            6f, 6f, accentBar,
        )

        val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(title, rect.left + 54f, rect.top + 66f, tPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 24f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(subtitle, rect.left + 54f, rect.top + 118f, subPaint)

        val vPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(bigValue, rect.right - 34f, rect.top + 92f, vPaint)
    }

    fun buildPlainTextSummary(
        snapshot: ProgressDashboardSnapshot,
        lang: AppLanguage,
        useArabicDigits: Boolean,
        dateLabel: String,
    ): String {
        val fmt: (String) -> String = { convertDigits(it, useArabicDigits) }
        val pct = (snapshot.prayerRegularityFraction * 100f).roundToInt()
        return fmt(
            pickLang(
                lang,
                "بسم الله — ملخص التقدّم (${snapshot.windowDays} أيام · $dateLabel)\n" +
                    "• الصلوات: ${snapshot.totalPrayersCompleted}/${snapshot.windowDays * 5} ($pct%) · سلسلة ${snapshot.prayerStreakDays} يوم\n" +
                    "• الأذكار: ${snapshot.totalDhikrInWindow} · المتوسّط ${snapshot.averageDhikrPerActiveDay}/يوم · سلسلة ${snapshot.dhikrStreakDays} يوم\n" +
                    "• قصص القرآن: ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} · الختمة: ${snapshot.khatmaPagesTotal}/604",
                "BISMILLAH — Bilan de progression (${snapshot.windowDays} j · $dateLabel)\n" +
                    "• Prières : ${snapshot.totalPrayersCompleted}/${snapshot.windowDays * 5} ($pct %) · Série ${snapshot.prayerStreakDays} j\n" +
                    "• Dhikrs : ${snapshot.totalDhikrInWindow} · Moy. ${snapshot.averageDhikrPerActiveDay}/j · Série ${snapshot.dhikrStreakDays} j\n" +
                    "• Récits du Coran : ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} · Khatma : ${snapshot.khatmaPagesTotal}/604",
                "BISMILLAH — Progress Summary (${snapshot.windowDays}d · $dateLabel)\n" +
                    "• Prayers: ${snapshot.totalPrayersCompleted}/${snapshot.windowDays * 5} ($pct%) · Streak ${snapshot.prayerStreakDays}d\n" +
                    "• Dhikr: ${snapshot.totalDhikrInWindow} · Avg ${snapshot.averageDhikrPerActiveDay}/day · Streak ${snapshot.dhikrStreakDays}d\n" +
                    "• Quran stories: ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} · Khatma: ${snapshot.khatmaPagesTotal}/604",
                "BISMILLAH — Resumen (${snapshot.windowDays}d · $dateLabel)\n" +
                    "• Oraciones: ${snapshot.totalPrayersCompleted}/${snapshot.windowDays * 5} ($pct%) · Racha ${snapshot.prayerStreakDays}d\n" +
                    "• Dhikr: ${snapshot.totalDhikrInWindow} · Prom. ${snapshot.averageDhikrPerActiveDay}/d · Racha ${snapshot.dhikrStreakDays}d\n" +
                    "• Relatos del Corán: ${snapshot.storiesReadTotal}/${snapshot.storiesCatalogTotal} · Khatma: ${snapshot.khatmaPagesTotal}/604",
            )
        )
    }

    /** Generates PNG in cacheDir/exports/, grants FileProvider read URI, and launches share sheet. */
    fun shareVisualSummary(
        context: Context,
        snapshot: ProgressDashboardSnapshot,
        lang: AppLanguage,
        useArabicDigits: Boolean,
        dateLabel: String,
    ) {
        val textSummary = buildPlainTextSummary(snapshot, lang, useArabicDigits, dateLabel)
        val shareIntent = runCatching {
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportsDir, "bilan_progression.png")
            val bmp = renderSummaryBitmap(snapshot, lang, useArabicDigits, dateLabel)
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bmp.recycle()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile,
            )
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, textSummary)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }.getOrElse {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textSummary)
            }
        }
        val chooser = Intent.createChooser(
            shareIntent,
            pickLang(lang, "مشاركة الملخص", "Partager le bilan", "Share summary", "Compartir resumen"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
