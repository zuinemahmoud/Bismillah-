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
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemePalette

private fun oText(lang: AppLanguage, ar: String, fr: String, en: String, es: String) = when (lang) {
    AppLanguage.AR -> ar
    AppLanguage.EN -> en
    AppLanguage.FR -> fr
    AppLanguage.ES -> es
}

/**
 * Calm, honest 6-step first-launch interactive onboarding guide.
 * Step 0 immediately offers Language (AR / FR / EN / ES) and Numeral System (Latin vs Arabic-Indic).
 * Never requests sensitive permissions (location/mic/DND/notifications) during onboarding.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    settings: UserSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectUseArabicIndicNumerals: (Boolean) -> Unit = {},
    onSelectRiwaya: (String) -> Unit,
    onSelectFont: (ArabicFontChoice) -> Unit,
    onSelectCity: (String) -> Unit,
    onSelectPalette: (ThemePalette) -> Unit,
    onFinish: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 6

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
                    text = formatLocalizedDigits("${step + 1} / $totalSteps", arabicDigits),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onFinish, modifier = Modifier.testTag("onboarding_skip_btn")) {
                    Text(oText(lang, "تخطي", "Passer", "Skip", "Saltar"))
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
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val icon = when (step) {
                0 -> Icons.Filled.Language
                1 -> Icons.AutoMirrored.Filled.MenuBook
                2 -> Icons.Filled.AccessTime
                3 -> Icons.Filled.School
                4 -> Icons.AutoMirrored.Filled.LibraryBooks
                else -> Icons.Filled.AutoAwesome
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                }
            }

            when (step) {
                0 -> {
                    Text("بِسْمِ اللَّهِ", fontFamily = ArabicFontChoice.AMIRI_QURAN.toFontFamily(), fontSize = 36.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        oText(
                            lang,
                            "مرحبًا بك في بسم الله",
                            "Bienvenue dans Bismillah",
                            "Welcome to Bismillah",
                            "Bienvenido a Bismillah"
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        oText(
                            lang,
                            "اختر اللغة ونظام الأرقام من البداية. عند اختيار العربية تصبح الواجهة عربية خالصة، ومع اللغات الأخرى تبقى النصوص العربية الأصيلة مع الترجمات.",
                            "Choisissez votre langue et votre numérotation dès le départ. En arabe, toute l'interface est 100 % arabe ; dans les autres langues, l'arabe est conservé avec les traductions.",
                            "Choose your language and numeral style from the start. Arabic mode is 100% pure Arabic; other languages preserve Arabic sources alongside translations.",
                            "Elige tu idioma y sistema numérico desde el inicio. En árabe toda la interfaz es 100 % árabe; en otros idiomas se conserva el árabe junto con las traducciones."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        oText(lang, "اللغة", "Langue", "Language", "Idioma"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppLanguage.entries.forEach { l ->
                            FilterChip(
                                selected = settings.language == l,
                                onClick = { onSelectLanguage(l) },
                                label = { Text(l.nativeName) },
                                modifier = Modifier.testTag("onboard_lang_${l.code}")
                            )
                        }
                    }
                    Text(
                        oText(lang, "نظام الأرقام", "Système numérique", "Numeral System", "Sistema numérico"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = !settings.useArabicIndicNumerals,
                            onClick = { onSelectUseArabicIndicNumerals(false) },
                            label = {
                                Text(
                                    oText(
                                        lang,
                                        "أرقام عادية (1، 2، 3)",
                                        "Chiffres standards (1, 2, 3)",
                                        "Standard digits (1, 2, 3)",
                                        "Números estándar (1, 2, 3)"
                                    )
                                )
                            },
                            modifier = Modifier.testTag("onboard_numerals_latin")
                        )
                        FilterChip(
                            selected = settings.useArabicIndicNumerals,
                            onClick = { onSelectUseArabicIndicNumerals(true) },
                            label = {
                                Text(
                                    oText(
                                        lang,
                                        "أرقام عربية (١، ٢، ٣)",
                                        "Chiffres arabes (١, ٢, ٣)",
                                        "Arabic-Indic digits (١, ٢, ٣)",
                                        "Números árabes (١, ٢, ٣)"
                                    )
                                )
                            },
                            modifier = Modifier.testTag("onboard_numerals_arabic")
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = formatLocalizedDigits(
                                oText(
                                    lang,
                                    "معاينة الأرقام: الفجر 05:12 · سورة 2 آية 255",
                                    "Aperçu : Fajr 05:12 · Sourate 2:255",
                                    "Preview: Fajr 05:12 · Surah 2:255",
                                    "Vista previa: Fajr 05:12 · Sura 2:255"
                                ),
                                arabicDigits
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                1 -> {
                    Text(
                        oText(lang, "المصحف والرواية والخط", "Mushaf, Riwaya & Écriture", "Mushaf, Riwaya & Script", "Mushaf, Riwaya y Caligrafía"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.activeRiwayaId == "hafs",
                            onClick = { onSelectRiwaya("hafs") },
                            label = { Text(oText(lang, "حفص عن عاصم", "Hafs 'an 'Asim", "Hafs 'an 'Asim", "Hafs 'an 'Asim")) }
                        )
                        FilterChip(
                            selected = settings.activeRiwayaId == "warsh",
                            onClick = { onSelectRiwaya("warsh") },
                            label = { Text(oText(lang, "ورش عن نافع", "Warsh (Maroc)", "Warsh (Morocco)", "Warsh (Marruecos)")) }
                        )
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
                2 -> {
                    Text(
                        oText(lang, "المدينة ومواقيت الصلاة", "Ville & Horaires de prière", "City & Prayer Times", "Ciudad y Horarios de Oración"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        oText(
                            lang,
                            "يمكنك تغيير المدينة أو إدخال إحداثياتك لاحقًا من شاشة الصلاة دون الحاجة لتفعيل الموقع الجغرافي.",
                            "Vous pourrez modifier la ville ou activer la localisation plus tard dans Prières.",
                            "You can change city or enable optional GPS anytime in Prayers.",
                            "Puedes cambiar la ciudad o activar el GPS opcional más tarde en Oraciones."
                        ),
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
                3 -> {
                    Text(
                        oText(lang, "فضاءات القرآن الخمسة", "Les 5 espaces Coran", "5 Quran Learning Spaces", "5 Espacios del Corán"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        formatLocalizedDigits(
                            oText(
                                lang,
                                "القراءة، الاستماع، الحفظ الموجّه (مع إخفاء الكلمات والتسجيل الاختياري)، المراجعة المتباعدة (من اليوم 1 إلى 30)، والتدبر والتجويد.",
                                "Lecture, Écoute, Hifz guidé (masquage + audio optionnel), Révision espacée (J+1..J+30), et Tadabbur / Tajwid.",
                                "Reading, Listening, Guided Hifz (masking + optional mic check), Spaced Review (D+1..D+30), and Tafsir / Tajwid.",
                                "Lectura, Escucha, Hifz guiado (ocultamiento + audio opcional), Repaso espaciado (D+1..D+30) y Tadabbur / Tajwid."
                            ),
                            arabicDigits
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                4 -> {
                    Text(
                        oText(lang, "الصوتيات والإذاعة، الكتب والتنزيلات", "Audio & Radio, Livres & Téléchargements", "Audio & Radio, Books & Downloads", "Audio y Radio, Libros y Descargas"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        oText(
                            lang,
                            "وحدات منفصلة وواضحة: قراءة المصحف والكتب، ركن الصوتيات والإذاعات المباشرة، ومركز التنزيلات للعمل دون إنترنت.",
                            "Modules clairement séparés : Lecture & Livres écrits, Espace Audio & Radios en direct, et Centre de téléchargements hors ligne.",
                            "Cleanly separated modules: Quran & Written Books, dedicated Audio & Live Radio Hub, and Offline Downloads Center.",
                            "Módulos bien separados: Lectura y Libros escritos, Espacio de Audio y Radio en vivo, y Centro de Descargas sin conexión."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    Text(
                        oText(lang, "المظهر، الفقيه والودجات", "Thèmes, Al-Faqih & Widgets", "Themes, Al-Faqih & Widgets", "Temas, Al-Faqih y Widgets"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        formatLocalizedDigits(
                            oText(
                                lang,
                                "اختر من 14 مظهرًا هادئًا، وخصّص مساعد الفقيه التوثيقي بواجهة البرمجة الخاصة بك مع ودجات شفافة وزخارف متحركة.",
                                "Choisissez parmi 14 thèmes apaisants, configurez Al-Faqih (Principal & Secours) et profitez de widgets transparents animés.",
                                "Choose from 14 serene themes, configure Al-Faqih with Primary & Fallback providers, and use animated glass widgets.",
                                "Elige entre 14 temas serenos, configura Al-Faqih (Principal y Respaldo) y usa widgets transparentes con motivos animados."
                            ),
                            arabicDigits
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
                    Text(oText(lang, "السابق", "Précédent", "Previous", "Anterior"))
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
                    Text(oText(lang, "ابدأ الآن", "Commencer", "Get Started", "Empezar"))
                } else {
                    Text(oText(lang, "التالي", "Suivant", "Next", "Siguiente"))
                }
            }
        }
    }
}
