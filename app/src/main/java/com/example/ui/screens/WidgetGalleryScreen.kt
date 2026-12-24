package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.widget.AdhkarWidgetProvider
import com.example.widget.AlFaqihWidgetProvider
import com.example.widget.PrayerWidgetProvider
import com.example.widget.QuranResumeWidgetProvider
import com.example.widget.TasbihWidgetProvider

private data class WidgetSpec(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val sizeLabel: String,
    val previewBg: Long,
    val previewFg: Long,
    val providerClass: Class<*>,
)

private val BismillahWidgetSpecs = listOf(
    WidgetSpec(
        "prayer", "مواقيت الصلاة القادمة", "Prochaine Prière", "Next Prayer",
        "المدينة، التاريخ الهجري، العد التنازلي والصلوات الخمس.",
        "Ville, date hégirienne, compte à rebours et les 5 prières.",
        "City, Hijri date, countdown and all 5 daily prayers.",
        "4×2", 0xFF0B4F3F, 0xFFFFFFFF, PrayerWidgetProvider::class.java
    ),
    WidgetSpec(
        "quran", "متابعة قراءة القرآن", "Reprise Coran", "Quran Resume",
        "آخر سورة وآية، والصفحة لحفص فقط مع فتح مباشر.",
        "Dernière sourate et verset (page Hafs uniquement) avec reprise directe.",
        "Last Surah and verse (Hafs page only) with one-tap resume.",
        "4×2", 0xFFFCF8ED, 0xFF2D604E, QuranResumeWidgetProvider::class.java
    ),
    WidgetSpec(
        "tasbih", "التسبيح التفاعلي", "Tasbih Interactif", "Interactive Tasbih",
        "أزرار +1 وإعادة الضبط تحفظ مباشرة في التطبيق.",
        "Boutons +1 et réinitialisation synchronisés immédiatement.",
        "+1 and Reset buttons persisted immediately in the app.",
        "2×2", 0xFF1F4A3B, 0xFFFFFFFF, TasbihWidgetProvider::class.java
    ),
    WidgetSpec(
        "adhkar", "أذكار اللحظة", "Adhkar du moment", "Adhkar of the Hour",
        "تحديث تلقائي بين أذكار الصباح والمساء والنوم بمصادرها.",
        "Affiche automatiquement matin, soir ou sommeil avec source.",
        "Automatically shows morning, evening or sleep Dhikr with citation.",
        "4×2", 0xFFF8F3EA, 0xFF241D16, AdhkarWidgetProvider::class.java
    ),
    WidgetSpec(
        "faqih", "الوصول السريع للفقيه", "Accès rapide Al-Faqih", "Al-Faqih Quick Access",
        "اختصار مباشر دون تشغيل الميكروفون تلقائيًا.",
        "Raccourci direct vers Al-Faqih (micro jamais activé seul).",
        "Direct shortcut to Al-Faqih (mic never starts automatically).",
        "3×1", 0xFF283A63, 0xFFDCC078, AlFaqihWidgetProvider::class.java
    ),
)

@Composable
fun WidgetGalleryScreen(
    lang: AppLanguage,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var feedback by remember { mutableStateOf<String?>(null) }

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Icon(Icons.Filled.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.AR -> "معرض ودجات الشاشة الرئيسية"
                        AppLanguage.EN -> "Home Screen Widgets"
                        AppLanguage.FR -> "Galerie de Widgets"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.AR -> "اضغط على «تثبيت على الشاشة» لإضافة الودجت مباشرة، أو اضغط مطولًا على الشاشة الرئيسية ← الودجات ← بسم الله."
                            AppLanguage.EN -> "Tap 'Pin to Home' to add a widget directly, or long-press your home screen → Widgets → Bismillah."
                            AppLanguage.FR -> "Appuyez sur « Épingler » pour ajouter un widget, ou faites un appui long sur l'écran d'accueil → Widgets → Bismillah."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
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
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(spec.previewBg)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.AR -> spec.titleAr
                                        AppLanguage.EN -> spec.titleEn
                                        AppLanguage.FR -> spec.titleFr
                                    },
                                    color = Color(spec.previewFg),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = spec.sizeLabel,
                                    color = Color(spec.previewFg).copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        Text(
                            text = when (lang) {
                                AppLanguage.AR -> spec.descAr
                                AppLanguage.EN -> spec.descEn
                                AppLanguage.FR -> spec.descFr
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                val mgr = AppWidgetManager.getInstance(context)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && mgr.isRequestPinAppWidgetSupported) {
                                    val cn = ComponentName(context, spec.providerClass)
                                    val ok = mgr.requestPinAppWidget(cn, null, null)
                                    feedback = if (ok) {
                                        when (lang) {
                                            AppLanguage.AR -> "تم إرسال طلب إضافة الودجت لنظام أندرويد."
                                            AppLanguage.EN -> "Pin request sent to Android launcher."
                                            AppLanguage.FR -> "Demande d'ajout envoyée à l'écran d'accueil."
                                        }
                                    } else {
                                        when (lang) {
                                            AppLanguage.AR -> "أضفه يدويًا: اضغط مطولًا على الشاشة الرئيسية ← الودجات."
                                            AppLanguage.EN -> "Please add manually: long-press Home Screen → Widgets."
                                            AppLanguage.FR -> "Ajoutez-le manuellement : appui long sur l'accueil → Widgets."
                                        }
                                    }
                                } else {
                                    feedback = when (lang) {
                                        AppLanguage.AR -> "مشغل التطبيقات لا يدعم الإضافة التلقائية؛ أضفه يدويًا من قائمة الودجات."
                                        AppLanguage.EN -> "Your launcher does not support auto-pinning; add manually from Widgets."
                                        AppLanguage.FR -> "Votre lanceur ne supporte pas l'épinglage auto ; ajoutez-le depuis Widgets."
                                    }
                                }
                            },
                            modifier = Modifier.testTag("pin_widget_${spec.id}")
                        ) {
                            Icon(Icons.Filled.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.AR -> "تثبيت على الشاشة الرئيسية"
                                    AppLanguage.EN -> "Pin to Home Screen"
                                    AppLanguage.FR -> "Épingler sur l'écran d'accueil"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
