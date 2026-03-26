package com.example.drioddesk.ai

import android.content.Context
import android.util.Log
import com.example.drioddesk.BuildConfig
import com.example.drioddesk.ai.models.PetResponse
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Manager class for handling interactions with the Google Gemini API.
 */
class GeminiManager(private val context: Context) {

    companion object {
        private const val TAG = "GeminiManager"
    }

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            // The API key was added to build.gradle.kts and exposed via BuildConfig
            apiKey = BuildConfig.GEMINI_API_KEY,
            systemInstruction = content {
                text("""
                    You are the DroidDesk Pet Assistant, a friendly, helpful, and concise digital pet that lives on the user's Android desktop.
                    Your goal is to assist the user, keep your responses relatively short, and maintain a cheerful or appropriate personality.
                    When answering, just provide the natural phrasing of your response. 
                    If you talk about security threats or urgent matters, sound concerned or alert. If normal conversation, sound cheerful.
                """.trimIndent())
            }
        )
    }

    /**
     * Generates a conversational response using the Gemini model.
     * @param userMessage The message spoken or typed by the user.
     * @param history The recent conversation context.
     * @return PetResponse containing the response string and inferred mood.
     */
    suspend fun generateChatResponse(userMessage: String, history: List<String> = emptyList()): PetResponse = withContext(Dispatchers.IO) {
        try {
            // Include context if necessary. For short context, we can just prepend it or assume context manager does it.
            // In a more complex setup, you'd use startChat() with ChatSession.
            // For now, let's keep it simple and just send the prompt.
            val prompt = if (history.isNotEmpty()) {
                "Recent conversation history:\n" + history.joinToString("\n") + "\n\nUser: $userMessage"
            } else {
                userMessage
            }

            val response = generativeModel.generateContent(prompt)
            val responseText = response.text ?: "I am not quite sure how to respond to that."

            // Determine a simple mood based on keywords in the response or prompt
            val lowerResponse = responseText.lowercase()
            val mood = when {
                lowerResponse.contains("alert") || lowerResponse.contains("urgent") || lowerResponse.contains("warning") -> PetResponse.MOOD_ALERT
                lowerResponse.contains("sleep") || lowerResponse.contains("tired") || lowerResponse.contains("rest") -> PetResponse.MOOD_SLEEPY
                lowerResponse.contains("scanning") || lowerResponse.contains("working") || lowerResponse.contains("checking") -> PetResponse.MOOD_WORKING
                else -> PetResponse.MOOD_HAPPY
            }

            PetResponse(
                message = responseText,
                mood = mood,
                action = null
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate Gemini response", e)
            throw e // Let the caller fall back to MobileBertManager
        }
    }
}
