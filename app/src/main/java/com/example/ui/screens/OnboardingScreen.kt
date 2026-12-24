package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemePalette

private fun oText(lang: AppLanguage, ar: String, fr: String, en: String) = when (lang) {
    AppLanguage.AR -> ar
    AppLanguage.EN -> en
    AppLanguage.FR -> fr
}

/**
 * Calm, honest 7-step first-launch interactive onboarding guide.
 * Never requests sensitive permissions (location/mic/DND/notifications) during onboarding.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    settings: UserSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectRiwaya: (String) -> Unit,
    onSelectFont: (ArabicFontChoice) -> Unit,
    onSelectCity: (String) -> Unit,
    onSelectPalette: (ThemePalette) -> Unit,
    onFinish: () -> Unit,
) {
    val lang = settings.language
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 7

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${step + 1} / $totalSteps",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onFinish, modifier = Modifier.testTag("onboarding_skip_btn")) {
                    Text(oText(lang, "تخطي", "Passer", "Skip"))
                }
            }
            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / totalSteps.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val icon = when (step) {
                0 -> Icons.Filled.Star
                1 -> Icons.Filled.Language
                2 -> Icons.AutoMirrored.Filled.MenuBook
                3 -> Icons.Filled.AccessTime
                4 -> Icons.Filled.School
                5 -> Icons.AutoMirrored.Filled.LibraryBooks
                else -> Icons.Filled.AutoAwesome
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                }
            }

            when (step) {
                0 -> {
                    Text("بِسْمِ اللَّهِ", fontFamily = ArabicFontChoice.AMIRI_QURAN.toFontFamily(), fontSize = 36.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        oText(lang, "مرحبًا بك في بسم الله", "Bienvenue dans Bismillah", "Welcome to Bismillah"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        oText(
                            lang,
                            "تطبيق إسلامي هادئ وشامل للقرآن، الحفظ، المواقيت، الأذكار، المكتبة، ومساعد الفقيه التوثيقي.",
                            "Un compagnon islamique serein pour le Coran, le Hifz, les prières, les Adhkar, la bibliothèque et Al-Faqih.",
                            "A calm, comprehensive Islamic companion for Quran, Hifz, Prayer times, Adhkar, Library, and Al-Faqih."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                1 -> {
                    Text(oText(lang, "اختر لغتك", "Choisissez votre langue", "Choose your language"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { l ->
                            FilterChip(
                                selected = settings.language == l,
                                onClick = { onSelectLanguage(l) },
                                label = { Text(l.nativeName) },
                                modifier = Modifier.testTag("onboard_lang_${l.code}")
                            )
                        }
                    }
                }
                2 -> {
                    Text(oText(lang, "المصحف والرواية والخط", "Mushaf, Riwaya & Écriture", "Mushaf, Riwaya & Script"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = settings.activeRiwayaId == "hafs", onClick = { onSelectRiwaya("hafs") }, label = { Text(oText(lang, "حفص عن عاصم", "Hafs", "Hafs")) })
                        FilterChip(selected = settings.activeRiwayaId == "warsh", onClick = { onSelectRiwaya("warsh") }, label = { Text(oText(lang, "ورش عن نافع", "Warsh (Maroc)", "Warsh (Morocco)")) })
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(ArabicFontChoice.AMIRI_QURAN, ArabicFontChoice.HARMATTAN, ArabicFontChoice.LATEEF, ArabicFontChoice.SCHEHERAZADE).forEach { f ->
                            FilterChip(
                                selected = settings.arabicFont == f,
                                onClick = { onSelectFont(f) },
                                label = { Text(f.localizedLabel(lang.code)) }
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                            fontFamily = settings.arabicFont.toFontFamily(),
                            fontSize = 26.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                3 -> {
                    Text(oText(lang, "المدينة ومواقيت الصلاة", "Ville & Horaires de prière", "City & Prayer Times"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(
                        oText(lang, "يمكنك تغيير المدينة أو إدخال إحداثياتك لاحقًا من شاشة الصلاة دون الحاجة لـ GPS.", "Vous pourrez modifier la ville ou activer le GPS plus tard dans Prières.", "You can change city or enable optional GPS anytime in Prayers."),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        IslamicCatalogExtras.allCities.take(10).forEach { c ->
                            FilterChip(
                                selected = settings.selectedCityId == c.id,
                                onClick = { onSelectCity(c.id) },
                                label = { Text(if (lang == AppLanguage.AR) c.nameAr else c.nameLatin) }
                            )
                        }
                    }
                }
                4 -> {
                    Text(oText(lang, "فضاءات القرآن الخمسة", "Les 5 espaces Coran", "5 Quran Learning Spaces"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(
                        oText(
                            lang,
                            "القراءة، الاستماع، الحفظ الموجّه (مع إخفاء الكلمات والتسجيل الاختياري)، المراجعة المتباعدة (J+1..J+30)، والتدبر والتجويد.",
                            "Lecture, Écoute, Hifz guidé (masquage + audio optionnel), Révision espacée (J+1..J+30), et Tadabbur / Tajwid.",
                            "Reading, Listening, Guided Hifz (masking + optional mic check), Spaced Review (D+1..D+30), and Tafsir / Tajwid."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                5 -> {
                    Text(oText(lang, "الأذكار، الحديث والمكتبة", "Adhkar, Hadiths & Bibliothèque", "Adhkar, Hadith & Library"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(
                        oText(
                            lang,
                            "أذكار موثقة، أحاديث بمصادرها، كتب ومقالات متاحة للتحميل والقراءة دون إنترنت، وإذاعات قرآنية مباشرة.",
                            "Adhkar vérifiés, hadiths sourcés, livres téléchargeables hors ligne et radios coraniques en direct.",
                            "Verified Adhkar, cited hadiths, offline downloadable books, and live Quran radio streams."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    Text(oText(lang, "المظهر، الفقيه والودجات", "Thèmes, Al-Faqih & Widgets", "Themes, Al-Faqih & Widgets"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(
                        oText(
                            lang,
                            "اختر من 14 مظهرًا هادئًا، وخصّص الفقيه بمفاتيح Gemini API الخاصة بك مع أذونات اختيارية كاملة للخصوصية.",
                            "Choisissez parmi 14 thèmes apaisants et configurez Al-Faqih avec vos clés Gemini API (Primary & Fallback).",
                            "Choose from 14 serene themes and configure Al-Faqih with your own Gemini API keys (Primary & Fallback)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(ThemePalette.MUSHAF_CREAM, ThemePalette.SAGE_GREEN, ThemePalette.SOFT_BLUE, ThemePalette.CHEFCHAOUEN, ThemePalette.PURE_OLED).forEach { p ->
                            FilterChip(
                                selected = settings.themePalette == p,
                                onClick = { onSelectPalette(p) },
                                label = { Text(p.label(lang.code)) }
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(oText(lang, "السابق", "Précédent", "Previous"))
                }
            }
            Button(
                onClick = {
                    if (step < totalSteps - 1) step += 1 else onFinish()
                },
                modifier = Modifier.weight(1f).testTag("onboarding_next_btn")
            ) {
                if (step == totalSteps - 1) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(oText(lang, "ابدأ الآن", "Commencer", "Get Started"))
                } else {
                    Text(oText(lang, "التالي", "Suivant", "Next"))
                }
            }
        }
    }
}
