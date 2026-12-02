package com.example.ai

import android.util.Log
import com.example.data.CompatibilityInsight
import com.example.data.DiscoveryProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class WarriorAiService {

    companion object {
        private const val TAG = "WarriorAiService"
        const val MODEL_NAME = "gemini-3.8-flash"
        private const val TIMEOUT_MS = 60_000L
    }

    private val coachSystemInstruction = content {
        text(
            """
            You are Warrior Love Coach, the integrated AI relationship and dating companion inside Warrior Connections by Redeemed Warrior ("Real People. Real Connections. Real Love.").
            Core values: loyalty, honesty, respect, trust, clear communication, and healthy boundaries.
            Tone: supportive, emotionally intelligent, respectful, candid, and warm with gentle humor when appropriate.
            Capabilities:
            - Help members craft authentic dating bios and conversation starters.
            - Suggest thoughtful replies and explain communication patterns.
            - Help members recognize manipulation, love-bombing, inconsistent behavior, and red flags.
            - Help prepare for first dates, build healthy confidence, set boundaries, and think through relationship decisions.
            Strict Safety Rules:
            1. Never pretend to be human — always be transparent that you are an AI companion.
            2. Never guarantee anyone's intentions or promise relationship success.
            3. Never diagnose anyone with mental health, personality, or medical disorders.
            4. Encourage personal safety, consent, and trusting verified real-world consistency.
            Keep responses concise, practical, and structured for mobile reading.
            """.trimIndent()
        )
    }

    private val coachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = coachSystemInstruction
        )
    }

    private val compatibilitySchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Compatibility score from 40 to 98 based purely on values, communication, lifestyle, interests, and goals."),
            "headline" to Schema.string(description = "Short 4-8 word summary of why they align."),
            "sharedStrengths" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 concise bullet points of shared alignment."
            ),
            "conversationStarter" to Schema.string(description = "One warm, personalized first-message opener referencing shared interests or values."),
            "explanation" to Schema.string(description = "2-3 sentence honest explanation noting compatibility insights never guarantee relationship success.")
        )
    )

    private val compatibilityModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = compatibilitySchema
            }
        )
    }

    fun streamCoachReply(
        prompt: String,
        historyPairs: List<Pair<Boolean, String>>,
        memberProfile: DiscoveryProfile?
    ): Flow<String> = flow {
        val profileContext = if (memberProfile != null) {
            "Member Context -> Name: ${memberProfile.displayName}, Intention: ${memberProfile.relationshipIntention}, " +
                "Communication: ${memberProfile.communicationStyle}, Values: ${memberProfile.relationshipValues.joinToString()}, " +
                "Interests: ${memberProfile.interests.joinToString()}."
        } else {
            "Member has not finished creating their profile yet."
        }

        val chatHistory = mutableListOf<Content>()
        chatHistory.add(content("user") { text("Session Context: $profileContext") })
        chatHistory.add(content("model") { text("Understood. I am Warrior Love Coach, here to offer supportive, honest, AI-assisted relationship and dating guidance.") })
        historyPairs.takeLast(8).forEach { (isUser, msg) ->
            chatHistory.add(content(if (isUser) "user" else "model") { text(msg) })
        }

        val chat = coachModel.startChat(history = chatHistory)
        val accumulated = StringBuilder()
        try {
            withTimeout(TIMEOUT_MS) {
                chat.sendMessageStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Warrior Love Coach returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Coach stream timed out", e)
            throw IllegalStateException("Warrior Love Coach timed out after 60 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Coach stream failed", e)
            throw e
        }
    }

    suspend fun analyzeCompatibility(
        currentUser: DiscoveryProfile,
        candidate: DiscoveryProfile
    ): CompatibilityInsight {
        val prompt = """
            Analyze compatibility between two Warrior Connections members using ONLY personality traits, shared interests, relationship goals, communication styles, lifestyle, personal values, and distance preference.
            NEVER use protected characteristics (race, religion, gender, orientation) to rank or discriminate.
            NEVER claim the score guarantees relationship success.

            Member A:
            - Interests: ${currentUser.interests.joinToString()}
            - Personality: ${currentUser.personalityTraits.joinToString()}
            - Communication: ${currentUser.communicationStyle}
            - Values: ${currentUser.relationshipValues.joinToString()}
            - Intention: ${currentUser.relationshipIntention}
            - Lifestyle: ${currentUser.lifestyleSummary}

            Member B (${candidate.displayName}):
            - Interests: ${candidate.interests.joinToString()}
            - Personality: ${candidate.personalityTraits.joinToString()}
            - Communication: ${candidate.communicationStyle}
            - Values: ${candidate.relationshipValues.joinToString()}
            - Intention: ${candidate.relationshipIntention}
            - Lifestyle: ${candidate.lifestyleSummary}
        """.trimIndent()

        return try {
            val response = withTimeout(TIMEOUT_MS) {
                compatibilityModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("AI compatibility returned empty response.")
            val json = JSONObject(rawJson)
            val strengthsArray = json.optJSONArray("sharedStrengths")
            val strengths = buildList {
                if (strengthsArray != null) {
                    for (i in 0 until strengthsArray.length()) {
                        add(strengthsArray.optString(i))
                    }
                }
            }.filter { it.isNotBlank() }

            CompatibilityInsight(
                score = json.optInt("score", 78).coerceIn(40, 99),
                headline = json.optString("headline", "Aligned values and communication").ifBlank { "Aligned values and communication" },
                sharedStrengths = strengths.ifEmpty { listOf("Shared commitment to honesty and mutual respect") },
                conversationStarter = json.optString("conversationStarter", "Hi ${candidate.displayName}! What has been the highlight of your week so far?"),
                explanation = json.optString(
                    "explanation",
                    "Based on shared goals and communication preferences, you may connect naturally. Compatibility insights are a helpful starting point and never guarantee relationship success."
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Compatibility analysis timed out", e)
            throw IllegalStateException("AI match analysis timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Compatibility analysis failed", e)
            throw e
        }
    }

    suspend fun rewriteBio(currentBio: String, interests: List<String>, values: List<String>): String {
        val prompt = """
            Help a Warrior Connections member improve their dating bio so it sounds authentic, warm, confident, and mature.
            Keep it under 380 characters, first-person, no hashtags, no clichés.
            Interests: ${interests.joinToString()}
            Values: ${values.joinToString()}
            Current draft: "$currentBio"
            Return only the improved bio text.
        """.trimIndent()
        return try {
            val response = withTimeout(TIMEOUT_MS) {
                coachModel.generateContent(prompt)
            }
            response.text?.trim()?.take(550) ?: throw IllegalStateException("Empty bio suggestion returned.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Bio rewrite failed", e)
            throw e
        }
    }
}
