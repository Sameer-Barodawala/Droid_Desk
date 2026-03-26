    package com.example.drioddesk.ai

    import android.content.Context
    import com.example.drioddesk.ai.models.PetResponse
    import com.example.drioddesk.ai.models.UserIntent
    import com.example.drioddesk.ai.models.IntentType
    import com.example.drioddesk.ai.models.TaskResult


    /**
     * Generates natural, personality-filled responses for the pet
     * Gives the pet its character and charm!
     */
    class ResponseGenerator(private val context: Context) {

        companion object {
            private const val TAG = "ResponseGenerator"
        }

        private val personalities = mapOf(
            "cheerful" to listOf("Yay!", "Awesome!", "Got it!", "On it!", "Sure thing!"),
            "worried" to listOf("Oh no!", "Hmm...", "Uh oh...", "This looks concerning..."),
            "proud" to listOf("All done!", "Easy peasy!", "Mission accomplished!", "Nailed it!"),
            "thinking" to listOf("Let me think...", "Hmm...", "Analyzing...", "Checking...")
        )

        /**
         * Generate response based on intent and task result
         */
        fun generateResponse(
            intent: UserIntent,
            taskResult: TaskResult?,
            conversationContext: List<String>
        ): PetResponse {

            return when (intent.type) {
                IntentType.CHECK_EMAILS -> generateEmailResponse(taskResult)
                IntentType.SCAN_SECURITY -> generateSecurityResponse(taskResult)
                IntentType.CLEAN_STORAGE -> generateStorageResponse(taskResult)
                IntentType.SYSTEM_STATUS -> generateStatusResponse(taskResult)
                IntentType.HELP -> generateHelpResponse()
                IntentType.CHAT -> generateChatResponse(conversationContext)
                else -> PetResponse(
                    message = "I'm not sure what you mean. Try asking me to check emails or scan for threats!",
                    mood = PetResponse.MOOD_CONFUSED
                )
            }
        }

        /**
         * Generate response for email check
         */
        private fun generateEmailResponse(result: TaskResult?): PetResponse {
            if (result == null || !result.success) {
                return PetResponse(
                    message = "Oops! I couldn't check your emails right now. Try again?",
                    mood = PetResponse.MOOD_SAD
                )
            }

            val total = (result.data["total"] as? Int) ?: 0
            val urgent = (result.data["urgent"] as? Int) ?: 0

            val message = when {
                urgent > 0 -> "${getPersonality("worried")} You have $urgent urgent email${if (urgent > 1) "s" else ""} that need attention!"
                total > 5 -> "${getPersonality("cheerful")} You have $total emails. Want me to summarize the important ones?"
                total > 0 -> "${getPersonality("cheerful")} Found $total email${if (total > 1) "s" else ""}. Nothing urgent though!"
                else -> "${getPersonality("proud")} Inbox zero! You're all caught up! 🎉"
            }

            return PetResponse(
                message = message,
                mood = if (urgent > 0) PetResponse.MOOD_ALERT else PetResponse.MOOD_HAPPY,
                action = PetResponse.ACTION_SHOW_EMAILS,
                data = result.data
            )
        }

        /**
         * Generate response for security scan
         */
        private fun generateSecurityResponse(result: TaskResult?): PetResponse {
            if (result == null || !result.success) {
                return PetResponse(
                    message = "Couldn't complete security scan. Please try again!",
                    mood = PetResponse.MOOD_SAD
                )
            }

            val riskyCount = (result.data["riskyCount"] as? Int) ?: 0

            val message = when {
                riskyCount > 3 -> "${getPersonality("worried")} Found $riskyCount risky apps! You should review these immediately."
                riskyCount > 0 -> "${getPersonality("thinking")} Detected $riskyCount app${if (riskyCount > 1) "s" else ""} with elevated permissions. Want to review?"
                else -> "${getPersonality("proud")} All clear! No security threats detected. Your phone is safe!"
            }

            return PetResponse(
                message = message,
                mood = if (riskyCount > 2) PetResponse.MOOD_ALERT else if (riskyCount > 0) PetResponse.MOOD_WORKING else PetResponse.MOOD_HAPPY,
                action = if (riskyCount > 0) PetResponse.ACTION_SHOW_SECURITY else null,
                data = result.data
            )
        }

        /**
         * Generate response for storage cleanup
         */
        private fun generateStorageResponse(result: TaskResult?): PetResponse {
            if (result == null || !result.success) {
                return PetResponse(
                    message = "Hmm, couldn't analyze storage right now.",
                    mood = PetResponse.MOOD_CONFUSED
                )
            }

            val freeable = (result.data["freeableSpace"] as? Long) ?: 0L
            val freeableMB = freeable / (1024 * 1024)

            val message = when {
                freeableMB > 1000 -> "${getPersonality("cheerful")} Wow! I can free up ${freeableMB}MB of space! Want me to clean it up?"
                freeableMB > 100 -> "${getPersonality("thinking")} Found ${freeableMB}MB that can be freed. Shall I clean it?"
                freeableMB > 0 -> "${getPersonality("proud")} Your storage looks pretty good! Only ${freeableMB}MB can be freed."
                else -> "${getPersonality("proud")} Your storage is optimized! Nothing to clean right now."
            }

            return PetResponse(
                message = message,
                mood = PetResponse.MOOD_HAPPY,
                action = if (freeableMB > 50) PetResponse.ACTION_SHOW_STORAGE else null,
                data = result.data
            )
        }

        /**
         * Generate response for system status
         */
        private fun generateStatusResponse(result: TaskResult?): PetResponse {
            return PetResponse(
                message = "${getPersonality("proud")} Everything looks great! Your phone is healthy and secure. 🎉",
                mood = PetResponse.MOOD_HAPPY,
                action = PetResponse.ACTION_SHOW_STATUS,
                data = result?.data
            )
        }

        /**
         * Generate help response
         */
        private fun generateHelpResponse(): PetResponse {
            val commands = """
                I can help you with:
                
                📧 "Check my emails" - I'll summarize your inbox
                🔒 "Scan for threats" - Security check
                💾 "Clean storage" - Free up space
                📊 "System status" - Overall health check
                
                Just talk to me naturally!
            """.trimIndent()

            return PetResponse(
                message = commands,
                mood = PetResponse.MOOD_HAPPY
            )
        }

        /**
         * Generate casual chat response
         */
        private fun generateChatResponse(context: List<String>): PetResponse {
            val responses = listOf(
                "I'm here to help! What would you like me to do?",
                "Hey there! Ready to make your phone run better?",
                "Thanks! I love helping you keep your phone healthy!",
                "You're welcome! Anything else I can do for you?",
                "Hi! I'm your digital assistant. Ask me anything!",
                "Hello! Need help with your phone?"
            )

            return PetResponse(
                message = responses.random(),
                mood = PetResponse.MOOD_HAPPY
            )
        }

        /**
         * Get random personality phrase
         */
        private fun getPersonality(type: String): String {
            return personalities[type]?.random() ?: ""
        }
    }