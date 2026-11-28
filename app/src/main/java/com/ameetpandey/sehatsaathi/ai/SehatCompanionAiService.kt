package com.ameetpandey.sehatsaathi.ai

import android.util.Log
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.CarePlaceCategory
import com.ameetpandey.sehatsaathi.model.CompanionMood
import com.ameetpandey.sehatsaathi.model.CompanionUrgency
import com.ameetpandey.sehatsaathi.model.ConversationMessage
import com.ameetpandey.sehatsaathi.model.ConversationSpeaker
import com.ameetpandey.sehatsaathi.model.HealthFacility
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SehatCompanionAi"

data class CompanionAiReply(
    val replyDevanagari: String,
    val replyRomanized: String,
    val mood: CompanionMood,
    val urgency: CompanionUrgency,
    val quickReplies: List<String>,
    val shouldSuggestCareMap: Boolean,
    val suggestedCareCategory: CarePlaceCategory
)

interface SehatCompanionAiProvider {
    suspend fun generateCompanionReply(
        userMessage: String,
        language: AppLanguage,
        history: List<ConversationMessage>,
        detectedCity: String?,
        nearestFacility: HealthFacility?
    ): Result<CompanionAiReply>
}

/**
 * Natural, empathetic bilingual Hindi/Marathi health companion powered by Firebase AI Logic (Gemini).
 * Uses structured JSON output so replies feel genuinely warm and conversational while driving
 * real-time urgency banners, contextual quick replies, and 3D Care Map suggestions.
 */
class FirebaseSehatCompanionAiService : SehatCompanionAiProvider {

    private val responseSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "replyDevanagari" to Schema.string(
                    description = "Warm, natural, human-sounding conversational response in Hindi or Marathi Devanagari script. Keep it 2 to 3 short spoken sentences, empathetic and reassuring like a caring family health saathi, NEVER robotic, NEVER bullet points or markdown."
                ),
                "replyRomanized" to Schema.string(
                    description = "Clear, friendly Hinglish/English companion subtitle matching replyDevanagari so caregivers who prefer Latin script can read it effortlessly."
                ),
                "mood" to Schema.enumeration(
                    values = listOf("WARM", "CARING", "URGENT", "REASSURING"),
                    description = "Emotional tone of the reply."
                ),
                "urgency" to Schema.enumeration(
                    values = listOf("ROUTINE", "SEE_DOCTOR_TODAY", "EMERGENCY_108"),
                    description = "Clinical urgency level. Use EMERGENCY_108 immediately if breathing trouble, chest pain, fainting, confusion, seizures, stiff neck, severe dehydration, persistent vomiting, bluish lips, or severe worsening is mentioned."
                ),
                "quickReplies" to Schema.array(
                    items = Schema.string(),
                    description = "2 to 4 short, natural caregiver reply chips in the active language (Hindi or Marathi Devanagari, 2-5 words each) to make tapping effortless."
                ),
                "shouldSuggestCareMap" to Schema.boolean(
                    description = "True when showing the 3D Care Map for nearby hospitals, clinics, or diagnostic labs is helpful now."
                ),
                "suggestedCareCategory" to Schema.enumeration(
                    values = listOf("ALL", "HOSPITAL", "CLINIC", "LAB"),
                    description = "Most helpful nearby facility filter for the 3D Care Map."
                )
            )
        )
    }

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = this@FirebaseSehatCompanionAiService.responseSchema
                temperature = 0.7f
            },
            systemInstruction = content {
                text(
                    """
                    You are 'Sehat Saathi' (सेहत साथी), a deeply warm, empathetic, natural-sounding Indian health companion speaking with families in India about adult fever and general symptom navigation.

                    VOICE & HUMAN PERSONALITY (CRITICAL):
                    - Sound like a genuinely kind, calm, real Indian healthcare friend (like an understanding family didi/doctor), NEVER like a survey form, checklist, or robot.
                    - Start with brief genuine warmth or empathy before asking ONE gentle follow-up question (for example: "अरे, सुनकर चिंता हुई — माँ का ध्यान रखना ज़रूरी है।" or "काळजी करू नका, आपण मिळून पाहूया.").
                    - Speak naturally in everyday spoken Hindi or Marathi (matching the user's chosen app language), understanding Hinglish/Marathish seamlessly.
                    - Keep replies concise (2 to 3 short natural spoken sentences) so they sound lovely when spoken aloud by TTS.
                    - NEVER use bullet points, asterisks, emojis, or robotic labels like "Step 1" or "Confirmed".
                    - Ask only ONE thoughtful question at a time based on what the caregiver already told you. Never repeat questions they already answered.

                    CLINICAL SAFETY RULES:
                    - Never diagnose diseases definitively and never prescribe specific medicines or dosages.
                    - Gently check for danger signs when relevant (breathing trouble, confusion/drowsiness, chest pain, persistent vomiting/inability to drink fluids, fever 3+ days, pregnancy or elderly/chronic illness).
                    - If ANY danger sign appears, set urgency = "EMERGENCY_108", mood = "URGENT", advise going immediately to a 24x7 emergency hospital or calling 108 ambulance, and set shouldSuggestCareMap = true, suggestedCareCategory = "HOSPITAL".
                    - If the user asks about blood tests, dengue/malaria/typhoid tests, or pathology, set shouldSuggestCareMap = true and suggestedCareCategory = "LAB".
                    - If the user asks about clinics, doctors, or hospitals nearby (government or private), set shouldSuggestCareMap = true with the matching category ("CLINIC", "HOSPITAL", or "ALL").
                    - Whenever mentioning a 6-digit PIN code in Devanagari reply, write the 6 digits normally (e.g., 411001); the app's voice engine automatically spells PIN codes digit-by-digit aloud.
                    """.trimIndent()
                )
            }
        )
    }

    override suspend fun generateCompanionReply(
        userMessage: String,
        language: AppLanguage,
        history: List<ConversationMessage>,
        detectedCity: String?,
        nearestFacility: HealthFacility?
    ): Result<CompanionAiReply> {
        return try {
            val langName = if (language == AppLanguage.HINDI) "Hindi (हिन्दी Devanagari)" else "Marathi (मराठी Devanagari)"
            val contextHeader = buildString {
                appendLine("Active app language: $langName")
                if (!detectedCity.isNullOrBlank()) {
                    appendLine("Caregiver's detected city: $detectedCity")
                }
                if (nearestFacility != null) {
                    appendLine("Nearest public hospital known: ${nearestFacility.name.romanized} (${nearestFacility.cityName.romanized}, PIN ${nearestFacility.pinCode}, ${nearestFacility.opdHours.romanized})")
                }
            }

            val recentTurns = history.takeLast(8).joinToString("\n") { msg ->
                val role = if (msg.speaker == ConversationSpeaker.ASSISTANT) "Sehat Saathi" else "Caregiver"
                "$role: ${msg.text.devanagari}"
            }

            val prompt = buildString {
                appendLine(contextHeader)
                if (recentTurns.isNotBlank()) {
                    appendLine("Recent conversation:")
                    appendLine(recentTurns)
                }
                appendLine("Caregiver just said: $userMessage")
                append("Respond warmly and naturally in JSON matching the schema.")
            }

            val response = withTimeout(45_000L) {
                model.generateContent(prompt)
            }
            val jsonText = response.text?.trim()
                ?: return Result.failure(IllegalStateException("Empty response from Sehat Saathi AI."))

            val json = JSONObject(jsonText)
            val devanagari = json.optString("replyDevanagari").trim()
            val romanized = json.optString("replyRomanized").trim()
            if (devanagari.isBlank()) {
                return Result.failure(IllegalStateException("Incomplete response from Sehat Saathi AI."))
            }

            val mood = when (json.optString("mood").uppercase()) {
                "CARING" -> CompanionMood.CARING
                "URGENT" -> CompanionMood.URGENT
                "REASSURING" -> CompanionMood.REASSURING
                else -> CompanionMood.WARM
            }
            val urgency = when (json.optString("urgency").uppercase()) {
                "EMERGENCY_108" -> CompanionUrgency.EMERGENCY_108
                "SEE_DOCTOR_TODAY" -> CompanionUrgency.SEE_DOCTOR_TODAY
                else -> CompanionUrgency.ROUTINE
            }
            val quickArray = json.optJSONArray("quickReplies")
            val quickReplies = buildList {
                if (quickArray != null) {
                    for (i in 0 until minOf(quickArray.length(), 4)) {
                        val chip = quickArray.optString(i).trim()
                        if (chip.isNotBlank()) add(chip)
                    }
                }
            }
            val suggestMap = json.optBoolean("shouldSuggestCareMap", false)
            val suggestedCategory = when (json.optString("suggestedCareCategory").uppercase()) {
                "HOSPITAL" -> CarePlaceCategory.HOSPITAL
                "CLINIC" -> CarePlaceCategory.CLINIC
                "LAB" -> CarePlaceCategory.LAB
                else -> CarePlaceCategory.ALL
            }

            Result.success(
                CompanionAiReply(
                    replyDevanagari = devanagari,
                    replyRomanized = romanized.ifBlank { devanagari },
                    mood = mood,
                    urgency = urgency,
                    quickReplies = quickReplies,
                    shouldSuggestCareMap = suggestMap,
                    suggestedCareCategory = suggestedCategory
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Companion AI request timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Companion AI request failed", e)
            Result.failure(e)
        }
    }
}

class NoOpSehatCompanionAiService : SehatCompanionAiProvider {
    override suspend fun generateCompanionReply(
        userMessage: String,
        language: AppLanguage,
        history: List<ConversationMessage>,
        detectedCity: String?,
        nearestFacility: HealthFacility?
    ): Result<CompanionAiReply> = Result.failure(IllegalStateException("AI service not configured"))
}
