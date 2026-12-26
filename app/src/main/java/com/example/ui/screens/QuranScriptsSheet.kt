package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.RiwayaCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.theme.ArabicFontChoice

/**
 * Regional Mushaf & Quranic Script Traditions so users worldwide (Morocco/Maghreb Warsh,
 * Madani Hafs, Tunisia/Libya Qalun, Indo-Pak, Egypt Shamrli, Obsidian & Gold) get the exact
 * script style, background visual harmony, and riwaya they love.
 */
data class MushafEditionPreset(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val subtitleAr: String,
    val subtitleFr: String,
    val subtitleEn: String,
    val subtitleEs: String,
    val riwayaId: String,
    val fontChoice: ArabicFontChoice,
    val darkInk: Boolean,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val inkHex: Long,
    val accentHex: Long,
    val sampleVerse: String,
    val isBundledOffline: Boolean = true,
) {
    fun title(lang: AppLanguage): String = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun subtitle(lang: AppLanguage): String = pickLang(lang, subtitleAr, subtitleFr, subtitleEn, subtitleEs)
}

val RegionalMushafEditions: List<MushafEditionPreset> = listOf(
    MushafEditionPreset(
        id = "moroccan_warsh",
        titleAr = "المصحف المغربي — ورش عن نافع",
        titleFr = "Mushaf Marocain — Warsh",
        titleEn = "Moroccan Mushaf — Warsh",
        titleEs = "Mushaf Marroquí — Warsh",
        subtitleAr = "خط مغربي تقليدي بعلامات الضبط والأحزاب المغربية · مدمج دون اتصال",
        subtitleFr = "Tradition du Maroc et du Maghreb, symboles Warsh & cadre émeraude · Hors ligne",
        subtitleEn = "Moroccan & Maghrebi tradition with Warsh symbols & emerald gold · Offline",
        subtitleEs = "Tradición marroquí y magrebí, símbolos Warsh y marco esmeralda · Sin conexión",
        riwayaId = "warsh",
        fontChoice = ArabicFontChoice.HARMATTAN,
        darkInk = false,
        bgTopHex = 0xFFFBF5E6,
        bgBottomHex = 0xFFEDE2C8,
        inkHex = 0xFF1A2A22,
        accentHex = 0xFF1B5E42,
        sampleVerse = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
        isBundledOffline = true,
    ),
    MushafEditionPreset(
        id = "el_mohafez_obsidian",
        titleAr = "مصحف الحبر الداكن والذهب",
        titleFr = "Mushaf Encre & Or (Nocturne)",
        titleEn = "Obsidian & Gold Mushaf",
        titleEs = "Mushaf Tinta y Oro",
        subtitleAr = "خط عثماني واضح على خلفية داكنة مع لمسات فيروزية وذهبية · مدمج دون اتصال",
        subtitleFr = "Calligraphie ivoire sur fond obsidienne avec touches dorées & sarcelle · Hors ligne",
        subtitleEn = "Ivory calligraphy on matte obsidian with gold & serene teal · Offline",
        subtitleEs = "Caligrafía marfil sobre obsidiana con oro y turquesa sereno · Sin conexión",
        riwayaId = "hafs",
        fontChoice = ArabicFontChoice.AMIRI_QURAN,
        darkInk = true,
        bgTopHex = 0xFF0D0E10,
        bgBottomHex = 0xFF14171A,
        inkHex = 0xFFF3EFE4,
        accentHex = 0xFFD4AF37,
        sampleVerse = "إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴿٦﴾ فَإِذَا فَرَغْتَ فَانصَبْ",
        isBundledOffline = true,
    ),
    MushafEditionPreset(
        id = "madani_hafs",
        titleAr = "مصحف المدينة — حفص عن عاصم",
        titleFr = "Mushaf Médine — Hafs",
        titleEn = "Madani Mushaf — Hafs",
        titleEs = "Mushaf de Medina — Hafs",
        subtitleAr = "الرسم العثماني الميسّر على ورق عاجي كلاسيكي · مدمج دون اتصال",
        subtitleFr = "Écriture Uthmani classique sur parchemin ivoire haute lisibilité · Hors ligne",
        subtitleEn = "Classic Uthmani script on high-contrast ivory parchment · Offline",
        subtitleEs = "Escritura Uthmani clásica sobre pergamino marfil nítido · Sin conexión",
        riwayaId = "hafs",
        fontChoice = ArabicFontChoice.AMIRI_QURAN,
        darkInk = false,
        bgTopHex = 0xFFFBF6EA,
        bgBottomHex = 0xFFF0E6CF,
        inkHex = 0xFF1C1710,
        accentHex = 0xFFB0842A,
        sampleVerse = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
        isBundledOffline = true,
    ),
    MushafEditionPreset(
        id = "maghrebi_warsh_dark",
        titleAr = "ورش الليلي — أخضر وذهب",
        titleFr = "Warsh Nocturne — Émeraude & Or",
        titleEn = "Warsh Night — Emerald & Gold",
        titleEs = "Warsh Nocturno — Esmeralda y Oro",
        subtitleAr = "رواية ورش المغربية بخط واضح مريح لليل · مدمج دون اتصال",
        subtitleFr = "Lecture Warsh sur fond vert nuit contrasté avec dorure · Hors ligne",
        subtitleEn = "Warsh reading on high-contrast night emerald & gold · Offline",
        subtitleEs = "Lectura Warsh sobre fondo verde noche y dorado · Sin conexión",
        riwayaId = "warsh",
        fontChoice = ArabicFontChoice.HARMATTAN,
        darkInk = true,
        bgTopHex = 0xFF0A1D16,
        bgBottomHex = 0xFF102A20,
        inkHex = 0xFFF5F0E3,
        accentHex = 0xFFD4AF37,
        sampleVerse = "وَقُل رَّبِّ زِدْنِي عِلْمًا",
        isBundledOffline = true,
    ),
    MushafEditionPreset(
        id = "qalun_north_africa",
        titleAr = "مصحف قالون — تونس وليبيا",
        titleFr = "Mushaf Qaloon — Tunisie & Libye",
        titleEn = "Qaloon Mushaf — Tunisia & Libya",
        titleEs = "Mushaf Qaloon — Túnez y Libia",
        subtitleAr = "رواية قالون عن نافع بخط نسخ عربي واضح · قابل للتحميل",
        subtitleFr = "Transmission Qaloon 'an Nafi' en calligraphie Naskh claire · Téléchargeable",
        subtitleEn = "Qaloon 'an Nafi' transmission in clear Naskh script · Downloadable",
        subtitleEs = "Transmisión Qaloon 'an Nafi' en escritura Naskh clara · Descargable",
        riwayaId = "qaloon",
        fontChoice = ArabicFontChoice.LATEEF,
        darkInk = false,
        bgTopHex = 0xFFF5F8FD,
        bgBottomHex = 0xFFE3ECF8,
        inkHex = 0xFF132238,
        accentHex = 0xFF1F5D99,
        sampleVerse = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
        isBundledOffline = false,
    ),
    MushafEditionPreset(
        id = "indopak_classic",
        titleAr = "المصحف الهندي والباكستاني",
        titleFr = "Style Indo-Pak (15 lignes)",
        titleEn = "Indo-Pak Classic Style",
        titleEs = "Estilo Indo-Pak Clásico",
        subtitleAr = "خط واسع وواضح مريح لكبار السن والقرّاء في آسيا · مدمج دون اتصال",
        subtitleFr = "Police large et généreuse appréciée en Inde et au Pakistan · Hors ligne",
        subtitleEn = "Generous, wide calligraphy favored across South Asia · Offline",
        subtitleEs = "Caligrafía amplia y clara popular en Asia del Sur · Sin conexión",
        riwayaId = "hafs",
        fontChoice = ArabicFontChoice.SCHEHERAZADE,
        darkInk = false,
        bgTopHex = 0xFFF9F4E8,
        bgBottomHex = 0xFFECE2C8,
        inkHex = 0xFF191919,
        accentHex = 0xFF0E6B50,
        sampleVerse = "وَاصْبِرْ فَإِنَّ اللَّهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ",
        isBundledOffline = true,
    ),
    MushafEditionPreset(
        id = "egyptian_shamrli",
        titleAr = "المصحف الشمرلي — الخط المصري",
        titleFr = "Style Shamrli (Égypte)",
        titleEn = "Egyptian Shamrli Style",
        titleEs = "Estilo Shamrli (Egipto)",
        subtitleAr = "خط مصري رصين متوازن بتباين عالٍ على خلفية ورقية دافئة · مدمج",
        subtitleFr = "Calligraphie égyptienne équilibrée à fort contraste · Hors ligne",
        subtitleEn = "Balanced Egyptian calligraphy with crisp high contrast · Offline",
        subtitleEs = "Caligrafía egipcia equilibrada de alto contraste · Sin conexión",
        riwayaId = "hafs",
        fontChoice = ArabicFontChoice.NOTO_NASKH,
        darkInk = false,
        bgTopHex = 0xFFFDFBF6,
        bgBottomHex = 0xFFF0ECE2,
        inkHex = 0xFF121212,
        accentHex = 0xFF8C6218,
        sampleVerse = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
        isBundledOffline = true,
    ),
    MushafEditionPreset(
        id = "ottoman_mirza",
        titleAr = "المصحف التركي والعثماني",
        titleFr = "Style Ottoman & Turc",
        titleEn = "Ottoman & Turkish Style",
        titleEs = "Estilo Otomano y Turco",
        subtitleAr = "خط مرزا الفني بروح المصاحف التاريخية وتذهيب واضح · مدمج",
        subtitleFr = "Écriture Mirza inspirée des manuscrits ottomans enluminés · Hors ligne",
        subtitleEn = "Mirza calligraphy inspired by classical Ottoman manuscripts · Offline",
        subtitleEs = "Caligrafía Mirza inspirada en manuscritos otomanos · Sin conexión",
        riwayaId = "hafs",
        fontChoice = ArabicFontChoice.MIRZA,
        darkInk = true,
        bgTopHex = 0xFF121521,
        bgBottomHex = 0xFF1B2032,
        inkHex = 0xFFF6EFE2,
        accentHex = 0xFFE2B43B,
        sampleVerse = "وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ ۚ عَلَيْهِ تَوَكَّلْتُ",
        isBundledOffline = true,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScriptsSheet(
    settings: UserSettings,
    onApplyEdition: (MushafEditionPreset) -> Unit,
    onDownloadRiwaya: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val goldAccent = Color(0xFFD4AF37)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = goldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = goldAccent, modifier = Modifier.size(22.dp))
                    }
                }
                Column {
                    Text(
                        text = pickLang(lang, "المصاحف والخطوط الإقليمية", "Éditions & Écritures du Coran", "Regional Mushaf & Scripts", "Ediciones y escrituras"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = pickLang(
                            lang,
                            "اختر الخط والزخرفة والرواية: مغربي، مدني، قالون، هندي، مصري، عثماني",
                            "Marocain Warsh, Médine Hafs, Qaloon, Indo-Pak, Égyptien, Ottoman",
                            "Moroccan Warsh, Madani Hafs, Qaloon, Indo-Pak, Egyptian & Ottoman",
                            "Marroquí Warsh, Medina Hafs, Qaloon, Indo-Pak, Egipcio y Otomano"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.heightIn(max = 500.dp),
            ) {
                items(RegionalMushafEditions, key = { it.id }) { edition ->
                    val isSelected = settings.activeRiwayaId == edition.riwayaId &&
                        settings.arabicFont == edition.fontChoice &&
                        settings.mushafDarkInkStyle == edition.darkInk
                    val accent = Color(edition.accentHex)
                    val ink = Color(edition.inkHex)
                    val riwayaInfo = RiwayaCatalog.byId(edition.riwayaId)

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (isSelected) 1.6.dp else 0.8.dp, if (isSelected) goldAccent else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onApplyEdition(edition) }
                            .testTag("mushaf_edition_${edition.id}"),
                    ) {
                        Column {
                            // Authentic regional visual preview banner behind the calligraphy
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(edition.bgTopHex), Color(edition.bgBottomHex))
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = edition.sampleVerse,
                                    fontFamily = edition.fontChoice.toFontFamily(),
                                    fontSize = 23.sp,
                                    color = ink,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 36.sp,
                                )
                            }

                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = edition.title(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = edition.subtitle(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = goldAccent,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { onApplyEdition(edition) },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) goldAccent else MaterialTheme.colorScheme.primary,
                                            contentColor = if (isSelected) Color.Black else MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    ) {
                                        Text(
                                            text = if (isSelected) {
                                                pickLang(lang, "مفعّل حاليًا", "Actif", "Active", "Activo")
                                            } else {
                                                pickLang(lang, "استخدام هذا المصحف", "Appliquer", "Use Style", "Usar estilo")
                                            },
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    if (!edition.isBundledOffline && riwayaInfo.downloadUrl != null) {
                                        OutlinedButton(
                                            onClick = { onDownloadRiwaya(edition.riwayaId) },
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, accent),
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp), tint = accent)
                                            Spacer(Modifier.width(4.dp))
                                            Text(pickLang(lang, "تحميل", "Télécharger", "Download", "Descargar"), color = accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
