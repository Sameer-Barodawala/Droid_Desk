package com.example.drioddesk.ai

import android.content.Context
import android.util.Log
import com.example.drioddesk.ai.models.PetResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The main AI brain that powers the pet assistant
 * This is the central orchestrator for all AI operations
 *
 * Usage:
 * val petAI = PetAIBrain(context)
 * val response = petAI.processUserInput("Check my emails")
 * // response.message = Pet's reply
 * // response.mood = Pet's emotional state
 * // response.action = UI action to perform
 */
class PetAIBrain(private val context: Context) {

    private val intentClassifier: IntentClassifier by lazy { IntentClassifier(context) }
    private val contextManager: ContextManager by lazy { ContextManager() }
    private val responseGenerator: ResponseGenerator by lazy { ResponseGenerator(context) }
    private val taskExecutor: TaskExecutor by lazy { TaskExecutor(context) }
    private val mobileBertManager: MobileBertManager by lazy { MobileBertManager(context) }
    private val geminiManager: GeminiManager by lazy { GeminiManager(context) }

    companion object {
        private const val TAG = "PetAIBrain"

        @Volatile
        private var instance: PetAIBrain? = null

        /**
         * Get singleton instance (recommended for memory efficiency)
         */
        fun getInstance(context: Context): PetAIBrain {
            return instance ?: synchronized(this) {
                instance ?: PetAIBrain(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Main processing function - this is where the magic happens!
     *
     * @param userMessage What the user said to the pet
     * @return PetResponse containing the pet's reply and actions
     *
     * Example:
     * lifecycleScope.launch {
     *     val response = petAI.processUserInput("Check my emails")
     *     petMessageTextView.text = response.message
     *     setPetMood(response.mood)
     * }
     */
    suspend fun processUserInput(userMessage: String): PetResponse = withContext(Dispatchers.Default) {
        try {
            Log.d(TAG, "🧠 Processing user input: $userMessage")

            // Step 1: Understand what user wants (Intent Classification)
            val intent = intentClassifier.classifyIntent(userMessage)
            Log.d(TAG, "📝 Classified intent: ${intent.type} (confidence: ${intent.confidence})")

            // Step 2: Add to conversation context (for contextual responses)
            contextManager.addUserMessage(userMessage, intent)

            // Step 3: Execute the task if needed (e.g., scan emails, check security)
            val taskResult = if (intent.requiresAction) {
                Log.d(TAG, "⚙️ Executing task: ${intent.type}")
                taskExecutor.executeTask(intent)
            } else {
                null
            }

            // Step 4: Generate pet's response with personality
            val response = if (intent.type == com.example.drioddesk.ai.models.IntentType.CHAT || intent.type == com.example.drioddesk.ai.models.IntentType.UNKNOWN) {
                try {
                    // Try Gemini first for online open-ended conversations
                    geminiManager.generateChatResponse(userMessage, contextManager.getRecentContext())
                } catch (e: Exception) {
                    // Fallback to offline MobileBERT
                    Log.w(TAG, "Gemini failed, falling back to offline mode", e)
                    val bertAnswer = mobileBertManager.answerQuestion(userMessage)
                    val fallback = responseGenerator.generateResponse(intent, taskResult, contextManager.getRecentContext())
                    if (bertAnswer.contains("error") || bertAnswer.contains("not quite sure") || bertAnswer.contains("initializing")) {
                        fallback
                    } else {
                        PetResponse(
                            message = bertAnswer,
                            mood = "happy",
                            action = null
                        )
                    }
                }
            } else {
                responseGenerator.generateResponse(
                    intent = intent,
                    taskResult = taskResult,
                    conversationContext = contextManager.getRecentContext()
                )
            }

            // Step 5: Add pet response to context
            contextManager.addPetResponse(response)

            Log.d(TAG, "💬 Generated response: ${response.message}")
            Log.d(TAG, "😊 Pet mood: ${response.mood}")

            response

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error processing input: ${e.message}", e)
            PetResponse(
                message = "Oops! I got a bit confused there. 😅 Can you try asking me differently?",
                mood = "confused",
                action = null
            )
        }
    }

    /**
     * Quick responses for common greetings
     */
    suspend fun quickResponse(type: String): PetResponse = withContext(Dispatchers.Default) {
        when (type) {
            "greeting" -> PetResponse(
                message = "Hey there! 👋 What can I help you with today?",
                mood = "happy"
            )
            "thanks" -> PetResponse(
                message = "You're welcome! Happy to help! 😊",
                mood = "happy"
            )
            "bye" -> PetResponse(
                message = "See you later! I'll be here if you need me! 👋",
                mood = "happy"
            )
            else -> processUserInput(type)
        }
    }

    /**
     * Get suggested commands for user
     * Useful for showing quick action buttons
     */
    fun getSuggestedCommands(): List<String> {
        return listOf(
            "📧 Check my emails",
            "🔒 Scan for security threats",
            "💾 Clean up storage",
            "📊 How is my phone doing?",
            "⚡ Any urgent emails?",
            "🚨 What apps are risky?",
            "🧹 Free up some space",
            "❓ What can you do?"
        )
    }

    /**
     * Get quick action buttons (subset of suggestions)
     */
    fun getQuickActions(): List<Pair<String, String>> {
        return listOf(
            "📧 Emails" to "Check my emails",
            "🔒 Security" to "Scan for threats",
            "💾 Storage" to "Clean storage",
            "📊 Status" to "System status"
        )
    }

    /**
     * Clear conversation history
     * Call this when starting a new conversation session
     */
    fun resetContext() {
        contextManager.clear()
        Log.d(TAG, "🔄 Conversation context reset")
    }

    /**
     * Get conversation summary for debugging or analytics
     */
    fun getConversationSummary(): String {
        val context = contextManager.getRecentContext()
        return """
            Recent conversation:
            ${context.joinToString("\n")}
        """.trimIndent()
    }

    /**
     * Check if AI is ready to process requests
     */
    fun isReady(): Boolean {
        return try {
            intentClassifier.isInitialized()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Clean up resources when done
     * Call this in onDestroy() of your Activity/Service
     */
    fun release() {
        try {
            intentClassifier.release()
            mobileBertManager.close()
            instance = null
            Log.d(TAG, "🧹 AI Brain resources released")
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing resources: ${e.message}", e)
        }
    }
}