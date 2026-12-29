package com.example

import com.example.ai.AiChatMessage
import com.example.ai.AiDepth
import com.example.ai.AiPersonality
import com.example.ai.AiTone
import com.example.ai.AlFaqihCatalog
import com.example.ai.AlFaqihProfile
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot8AlFaqihAssistantTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun allEightProfiles_areUniqueLocalizedAndArabicClean() {
        val profiles = AlFaqihProfile.entries
        assertEquals(8, profiles.size)
        assertEquals(8, profiles.map { it.id }.toSet().size)
        profiles.forEach { profile ->
            assertFalse("Latin in AR profile title: ${profile.titleAr}", latinRegex.containsMatchIn(profile.titleAr))
            AppLanguage.entries.forEach { lang ->
                assertTrue("Blank title for ${profile.id} in $lang", profile.title(lang).isNotBlank())
            }
            assertEquals(profile, AlFaqihProfile.fromId(profile.id))
        }
        assertEquals(AlFaqihProfile.AL_FAQIH, AlFaqihProfile.fromId("unknown_profile"))
    }

    @Test
    fun personalityToneDepth_entriesFallbacksAndArabicClean() {
        assertEquals(4, AiPersonality.entries.size)
        assertEquals(3, AiTone.entries.size)
        assertEquals(3, AiDepth.entries.size)

        AiPersonality.entries.forEach { p ->
            assertFalse("Latin in AR personality: ${p.labelAr}", latinRegex.containsMatchIn(p.labelAr))
            AppLanguage.entries.forEach { lang -> assertTrue(p.label(lang).isNotBlank()) }
            assertEquals(p, AiPersonality.fromId(p.id))
        }
        assertEquals(AiPersonality.CALM, AiPersonality.fromId("unknown"))

        AiTone.entries.forEach { t ->
            assertFalse("Latin in AR tone: ${t.labelAr}", latinRegex.containsMatchIn(t.labelAr))
            AppLanguage.entries.forEach { lang -> assertTrue(t.label(lang).isNotBlank()) }
            assertEquals(t, AiTone.fromId(t.id))
        }
        assertEquals(AiTone.NEUTRAL, AiTone.fromId("unknown"))

        AiDepth.entries.forEach { d ->
            assertFalse("Latin in AR depth: ${d.labelAr}", latinRegex.containsMatchIn(d.labelAr))
            AppLanguage.entries.forEach { lang -> assertTrue(d.label(lang).isNotBlank()) }
            assertEquals(d, AiDepth.fromId(d.id))
        }
        assertEquals(AiDepth.STANDARD, AiDepth.fromId("unknown"))
    }

    @Test
    fun verifiedGeminiSpeechModelsAndVoices_matchOfficialCatalog() {
        assertEquals("ai.google.dev/gemini-api/docs", AlFaqihCatalog.DOC_VERIFIED_SOURCE)
        val ttsIds = AlFaqihCatalog.ttsModels().map { it.id }
        val sttIds = AlFaqihCatalog.sttModels().map { it.id }

        assertTrue(ttsIds.contains("gemini-3.8-flash-tts"))
        assertTrue(ttsIds.contains("gemini-3.8-flash-lite-tts"))
        assertTrue(ttsIds.contains("gemini-2.5-flash-preview-tts"))
        assertTrue(sttIds.contains("gemini-transcribe-1"))
        assertTrue(sttIds.contains("gemini-transcribe-live-1"))

        AlFaqihCatalog.verifiedGeminiSpeechModels.forEach { model ->
            assertTrue(model.kind == "TTS" || model.kind == "STT")
            assertFalse("Latin in AR model note: ${model.noteAr}", latinRegex.containsMatchIn(model.noteAr))
            assertTrue(model.note(AppLanguage.FR).isNotBlank())
        }

        val voiceIds = AlFaqihCatalog.calmMaleVoicePresets.map { it.first }
        assertTrue(voiceIds.containsAll(listOf("Charon", "Orus", "Algenib", "Puck")))
        voiceIds.forEach { voiceId ->
            val arLabel = AlFaqihCatalog.voiceDisplayName(voiceId, AppLanguage.AR)
            assertTrue(arLabel.isNotBlank())
            assertFalse("Latin in AR voice label: $arLabel", latinRegex.containsMatchIn(arLabel))
            assertTrue(AlFaqihCatalog.voiceDisplayName(voiceId, AppLanguage.FR).isNotBlank())
        }
    }

    @Test
    fun buildSystemPrompt_enforcesDocumentaryStructureAndSunniScope() {
        val neutralPrompt = AlFaqihCatalog.buildSystemPrompt(
            profile = AlFaqihProfile.HADITH,
            personality = AiPersonality.SCHOLARLY,
            tone = AiTone.FORMAL,
            depth = AiDepth.DETAILED,
            madhhabId = "unspecified",
        )
        assertTrue(neutralPrompt.contains(AlFaqihProfile.HADITH.titleEn))
        assertTrue(neutralPrompt.contains(AiPersonality.SCHOLARLY.promptHint))
        assertTrue(neutralPrompt.contains(AiTone.FORMAL.promptHint))
        assertTrue(neutralPrompt.contains(AiDepth.DETAILED.promptHint))
        assertTrue(neutralPrompt.contains("Ahl us-Sunnah wal-Jama'ah"))
        assertTrue(neutralPrompt.contains("Hanafi, Maliki, Shafi'i, Hanbali"))
        assertFalse(neutralPrompt.contains("Jaafari", ignoreCase = true))
        assertFalse(neutralPrompt.contains("Ibadi", ignoreCase = true))
        assertFalse(neutralPrompt.contains("Zaydi", ignoreCase = true))
        assertTrue(neutralPrompt.contains("NEVER a religious authority"))
        assertTrue(neutralPrompt.contains("Source & Reference"))
        assertTrue(neutralPrompt.contains("Differences among schools"))
        assertTrue(neutralPrompt.contains("AI Synthesis"))
        assertTrue(neutralPrompt.contains("Confidence & Unverified Points"))

        val schoolPrompt = AlFaqihCatalog.buildSystemPrompt(
            profile = AlFaqihProfile.AL_FAQIH,
            personality = AiPersonality.CALM,
            tone = AiTone.GENTLE,
            depth = AiDepth.STANDARD,
            madhhabId = "maliki",
        )
        assertTrue(schoolPrompt.contains("Maliki", ignoreCase = true))
        assertTrue(schoolPrompt.contains("other principal Sunni schools"))
    }

    @Test
    fun buildGeminiTtsPayload_producesValidAudioJsonAndCapsLength() {
        val json = JSONObject(AlFaqihCatalog.buildGeminiTtsPayload("السلام عليكم", "Charon"))
        val genCfg = json.getJSONObject("generationConfig")
        val modalities = genCfg.getJSONArray("responseModalities")
        assertEquals(1, modalities.length())
        assertEquals("AUDIO", modalities.getString(0))
        val voiceName = genCfg
            .getJSONObject("speechConfig")
            .getJSONObject("voiceConfig")
            .getJSONObject("prebuiltVoiceConfig")
            .getString("voiceName")
        assertEquals("Charon", voiceName)
        val text = json
            .getJSONArray("contents")
            .getJSONObject(0)
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
        assertEquals("السلام عليكم", text)

        val fallback = JSONObject(AlFaqihCatalog.buildGeminiTtsPayload("ا".repeat(2500), ""))
        assertEquals(
            AlFaqihCatalog.DEFAULT_GEMINI_VOICE,
            fallback.getJSONObject("generationConfig")
                .getJSONObject("speechConfig")
                .getJSONObject("voiceConfig")
                .getJSONObject("prebuiltVoiceConfig")
                .getString("voiceName")
        )
        assertEquals(
            2000,
            fallback.getJSONArray("contents")
                .getJSONObject(0)
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text").length
        )
    }

    @Test
    fun userSettingsAndMessage_lot8DefaultsAndMetadataWork() {
        val settings = UserSettings()
        assertEquals("faqih", settings.aiProfileId)
        assertEquals("calm", settings.aiPersonality)
        assertEquals("neutral", settings.aiTone)
        assertEquals("standard", settings.aiDepth)
        assertEquals("gemini-3.8-flash-tts", settings.geminiTtsModel)
        assertEquals("gemini-transcribe-live-1", settings.geminiSttModel)
        assertEquals("Charon", settings.geminiVoiceName)

        val message = AiChatMessage(
            id = "m1",
            isUser = false,
            text = "خلاصة تجريبية",
            profileId = "faqih",
            generatedDate = "2026-12-27",
        )
        assertEquals("faqih", message.profileId)
        assertEquals("2026-12-27", message.generatedDate)
    }
}
