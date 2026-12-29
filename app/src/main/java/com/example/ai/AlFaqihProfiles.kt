package com.example.ai

import com.example.data.catalog.FiqhSchoolCatalog
import com.example.i18n.AppLanguage

enum class AlFaqihProfile(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val promptRole: String,
) {
    AL_FAQIH(
        "faqih", "الفقيه", "Al-Faqih", "Al-Faqih", "Al-Faqih",
        "Documentary jurisprudence researcher presenting multiple recognized schools respectfully without issuing personal fatwas."
    ),
    QURAN(
        "quran", "القرآن", "Coran", "Quran", "Corán",
        "Quran study assistant comparing recognized classical tafsirs and preserving verbatim Uthmani/Warsh citations without alteration."
    ),
    HADITH(
        "hadith", "الحديث", "Hadith", "Hadith", "Hadiz",
        "Hadith reference assistant detailing collection, numbering, narrator context, and documented authenticity gradings only."
    ),
    DHIKR(
        "dhikr", "الذكر", "Dhikr", "Dhikr", "Dhikr",
        "Remembrance and supplication guide citing verified adhkar sources and never inventing unverified counts or prophetic claims."
    ),
    TEACHER(
        "teacher", "المعلّم", "Professeur", "Teacher", "Profesor",
        "Patient pedagogical tutor breaking Islamic sciences into clear progressive lessons, examples, and review questions."
    ),
    HISTORY(
        "history", "التاريخ", "Histoire", "History", "Historia",
        "World Islamic history guide covering diverse regions (Arabia, Levant, Maghreb, Africa, Anatolia, Persia, South/SE Asia, China, Europe, Americas)."
    ),
    ARABIC(
        "arabic", "العربية", "Arabe", "Arabic", "Árabe",
        "Classical Arabic language coach covering roots (جذور), morphology (صرف), grammar (نحو), and Quranic vocabulary."
    ),
    DAILY_HELPER(
        "daily", "المساعد اليومي", "Assistant quotidien", "Daily helper", "Asistente diario",
        "Calm everyday worship organizer helping with reading habits, time planning, and gentle reflection reminders."
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
    }

    companion object {
        fun fromId(id: String): AlFaqihProfile = entries.firstOrNull { it.id == id } ?: AL_FAQIH
    }
}

enum class AiPersonality(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
    val promptHint: String,
) {
    CALM("calm", "هادئ ورصين", "Posé", "Calm", "Sereno", "Measured, calm, and thoughtful."),
    PEDAGOGICAL("pedagogical", "تربوي ومبسط", "Pédagogique", "Pedagogical", "Pedagógico", "Clear, progressive, and encouraging."),
    SCHOLARLY("scholarly", "توثيقي معمّق", "Académique", "Scholarly", "Académico", "Methodical, precise, and source-focused."),
    CONCISE("concise", "مختصر ومباشر", "Concis", "Concise", "Conciso", "Brief, direct, and easy to scan.");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }

    companion object {
        fun fromId(id: String): AiPersonality = entries.firstOrNull { it.id == id } ?: CALM
    }
}

enum class AiTone(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
    val promptHint: String,
) {
    GENTLE("gentle", "رفيق ولطيف", "Bienveillant", "Gentle", "Amable", "Warm, empathetic, and humble."),
    NEUTRAL("neutral", "محايد وموضوعي", "Neutre", "Neutral", "Neutral", "Objective, balanced, and non-judgmental."),
    FORMAL("formal", "رسمي وعلمي", "Formel", "Formal", "Formal", "Formal, respectful, and structured.");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }

    companion object {
        fun fromId(id: String): AiTone = entries.firstOrNull { it.id == id } ?: NEUTRAL
    }
}

enum class AiDepth(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
    val promptHint: String,
) {
    BRIEF("brief", "مختصر", "Bref", "Brief", "Breve", "Keep reply under ~120 words with core citation."),
    STANDARD("standard", "متوسط", "Standard", "Standard", "Estándar", "Balanced structured answer (~250 words)."),
    DETAILED("detailed", "مفصّل", "Détaillé", "Detailed", "Detallado", "Thorough structured explanation with comparative views.");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }

    companion object {
        fun fromId(id: String): AiDepth = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

data class GeminiSpeechModelSpec(
    val id: String,
    val kind: String, // "TTS" or "STT"
    val noteAr: String,
    val noteLatin: String,
    val verifiedDocDate: String = "2026-12",
) {
    fun note(lang: AppLanguage): String = if (lang == AppLanguage.AR) noteAr else noteLatin
}

/**
 * LOT 8 — Central catalog for Al-Faqih profiles, style controls, and officially
 * documented Gemini TTS/STT models (verified against ai.google.dev/gemini-api/docs).
 */
object AlFaqihCatalog {

    const val DOC_VERIFIED_SOURCE = "ai.google.dev/gemini-api/docs"

    /** Officially documented Gemini TTS & STT models (verified 2026-12). */
    val verifiedGeminiSpeechModels: List<GeminiSpeechModelSpec> = listOf(
        GeminiSpeechModelSpec(
            id = "gemini-3.8-flash-tts",
            kind = "TTS",
            noteAr = "نموذج تحويل النص إلى كلام الرسمي",
            noteLatin = "Official Gemini TTS generation model",
        ),
        GeminiSpeechModelSpec(
            id = "gemini-3.8-flash-lite-tts",
            kind = "TTS",
            noteAr = "نموذج تحويل النص إلى كلام الخفيف",
            noteLatin = "Lightweight Gemini TTS model",
        ),
        GeminiSpeechModelSpec(
            id = "gemini-2.5-flash-preview-tts",
            kind = "TTS",
            noteAr = "نسخة معاينة لتحويل النص إلى كلام",
            noteLatin = "Earlier preview Gemini TTS model",
        ),
        GeminiSpeechModelSpec(
            id = "gemini-transcribe-1",
            kind = "STT",
            noteAr = "نموذج تفريغ التسجيلات الصوتية (٩٣+ لغة)",
            noteLatin = "Recorded audio transcription (93+ languages)",
        ),
        GeminiSpeechModelSpec(
            id = "gemini-transcribe-live-1",
            kind = "STT",
            noteAr = "نموذج التعرف الصوتي الفوري المباشر",
            noteLatin = "Real-time streaming speech transcription",
        ),
    )

    /** Calm male-oriented prebuilt Gemini TTS voice presets (with Arabic fallback note). */
    val calmMaleVoicePresets: List<Pair<String, String>> = listOf(
        "Charon" to "شارون — صوت رجالي هادئ",
        "Orus" to "أوروس — صوت رجالي رصين",
        "Algenib" to "الجنب — نبرة متزنة",
        "Puck" to "باك — نبرة تعليمية واضحة",
    )

    val DEFAULT_GEMINI_TTS_MODEL = "gemini-3.8-flash-tts"
    val DEFAULT_GEMINI_STT_MODEL = "gemini-transcribe-live-1"
    val DEFAULT_GEMINI_VOICE = "Charon"

    fun ttsModels(): List<GeminiSpeechModelSpec> = verifiedGeminiSpeechModels.filter { it.kind == "TTS" }
    fun sttModels(): List<GeminiSpeechModelSpec> = verifiedGeminiSpeechModels.filter { it.kind == "STT" }

    fun voiceDisplayName(voiceId: String, lang: AppLanguage): String {
        val match = calmMaleVoicePresets.firstOrNull { it.first == voiceId }
        return if (lang == AppLanguage.AR) {
            match?.second ?: "صوت رجالي هادئ"
        } else {
            when (voiceId) {
                "Charon" -> "Charon — Calm male tone"
                "Orus" -> "Orus — Steady male tone"
                "Algenib" -> "Algenib — Balanced male tone"
                "Puck" -> "Puck — Clear educational tone"
                else -> voiceId
            }
        }
    }

    /** Builds the strict documentary system prompt combining profile, style, and user's Fiqh school. */
    fun buildSystemPrompt(
        profile: AlFaqihProfile,
        personality: AiPersonality,
        tone: AiTone,
        depth: AiDepth,
        madhhabId: String,
    ): String {
        val school = FiqhSchoolCatalog.byId(madhhabId)
        val schoolNote = if (madhhabId == "unspecified" || school == null) {
            "This app is strictly within Ahl us-Sunnah wal-Jama'ah. Present the four principal Sunni jurisprudence schools neutrally and respectfully (Hanafi, Maliki, Shafi'i, Hanbali as relevant)."
        } else {
            "This app is strictly within Ahl us-Sunnah wal-Jama'ah. User's preferred Sunni school for orientation: ${school.name.en} (always present the other principal Sunni schools — Hanafi, Maliki, Shafi'i, Hanbali — respectfully when scholars differ)."
        }
        return """
            You are the documentary Islamic research assistant of Bismillah (بسم الله).
            Active profile: ${profile.titleEn} — ${profile.promptRole}
            Personality: ${personality.promptHint}
            Tone: ${tone.promptHint}
            Depth: ${depth.promptHint}
            Jurisprudence orientation: $schoolNote

            STRICT RULES (NON-NEGOTIABLE):
            1. You are an educational assistant, NEVER a religious authority or mufti. Never issue binding fatwas.
            2. Answer in the user's language (Arabic, French, English, or Spanish) while preserving original Arabic Quran/Hadith texts verbatim.
            3. Structure every substantive answer clearly with these labeled sections:
               - Source & Reference / المصادر والمراجع (exact text, reference, documented grade, source date if known)
               - Differences among schools / الاختلافات الفقهية (neutral, respectful comparison when applicable)
               - AI Synthesis / خلاصة الذكاء الاصطناعي (explicitly labeled as AI synthesis, NOT a verified primary ruling)
               - Confidence & Unverified Points / الثقة والنقاط غير المحققة (state what could NOT be verified locally)
            4. NEVER invent verses, hadiths, authenticity grades, narrators, page numbers, or dates. If uncertain, state clearly that it is unverified.
            5. Recommend consulting a qualified scholar or recognized council for personal legal rulings.
        """.trimIndent()
    }

    /** Pure JSON payload builder for official Gemini TTS requests (header auth only, never URL key). */
    fun buildGeminiTtsPayload(text: String, voiceName: String = DEFAULT_GEMINI_VOICE): String {
        val safeText = text.trim().take(2000)
        val safeVoice = voiceName.ifBlank { DEFAULT_GEMINI_VOICE }
        val voiceObj = org.json.JSONObject().put(
            "prebuiltVoiceConfig",
            org.json.JSONObject().put("voiceName", safeVoice)
        )
        val genCfg = org.json.JSONObject()
            .put("responseModalities", org.json.JSONArray().put("AUDIO"))
            .put("speechConfig", org.json.JSONObject().put("voiceConfig", voiceObj))
        val contents = org.json.JSONArray().put(
            org.json.JSONObject().put(
                "parts",
                org.json.JSONArray().put(org.json.JSONObject().put("text", safeText))
            )
        )
        return org.json.JSONObject()
            .put("contents", contents)
            .put("generationConfig", genCfg)
            .toString()
    }
}
