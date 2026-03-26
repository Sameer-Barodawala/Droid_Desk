package com.example.drioddesk.ai

import android.content.Context
import android.util.Log
import com.example.drioddesk.ai.models.IntentType
import com.example.drioddesk.ai.models.UserIntent

/**
 * Classifies user intent from their message
 *
 * This version uses intelligent rule-based matching that works great
 * without requiring MobileBERT model files (for now)
 *
 * You can add the actual MobileBERT model later for enhanced accuracy
 */
class IntentClassifier(private val context: Context) {

    companion object {
        private const val TAG = "IntentClassifier"

        /**
         * Predefined intents our pet can handle
         * Maps intent types to trigger phrases
         */
        private val INTENT_PATTERNS = mapOf(
            IntentType.CHECK_EMAILS to listOf(
                "check email", "show emails", "any emails", "new messages", "inbox",
                "what emails", "email summary", "read emails", "unread",
                "mail", "messages", "check mail", "my emails"
            ),
            IntentType.SCAN_SECURITY to listOf(
                "scan", "security", "threats", "malware", "virus", "safe",
                "dangerous apps", "risky", "check safety", "security check",
                "protect", "secure", "vulnerabilities", "risks"
            ),
            IntentType.CLEAN_STORAGE to listOf(
                "clean", "storage", "free space", "delete", "remove", "space",
                "clear cache", "make space", "full storage", "memory",
                "cleanup", "free up", "disk space", "storage full"
            ),
            IntentType.SYSTEM_STATUS to listOf(
                "how is", "status", "phone health", "system check", "report",
                "everything ok", "overview", "health", "doing",
                "phone status", "system status", "check system"
            ),
            IntentType.HELP to listOf(
                "help", "what can you do", "commands", "how to", "options",
                "assist", "features", "capabilities", "guide",
                "what do you do", "how does this work"
            ),
            IntentType.CHAT to listOf(
                "hello", "hi", "hey", "thanks", "thank you", "bye",
                "good", "bad", "joke", "story", "nice", "cool",
                "awesome", "great", "morning", "evening"
            )
        )
    }

    private var initialized = false

    init {
        initialized = true
        Log.d(TAG, "✅ Intent classifier initialized (rule-based mode)")
    }

    /**
     * Classify user's intent from their message
     * This is the main function called by PetAIBrain
     *
     * @param userMessage The text user typed
     * @return UserIntent with classified type and confidence
     */
    suspend fun classifyIntent(userMessage: String): UserIntent {
        val normalizedMessage = userMessage.toLowerCase().trim()

        // Try rule-based matching first (fast and accurate)
        val ruleBasedIntent = matchIntentByRules(normalizedMessage)
        if (ruleBasedIntent != null && ruleBasedIntent.confidence > 0.7f) {
            Log.d(TAG, "✅ High confidence match: ${ruleBasedIntent.type}")
            return ruleBasedIntent
        }

        // Try fuzzy matching for partial matches
        val fuzzyIntent = matchIntentFuzzy(normalizedMessage)
        if (fuzzyIntent != null) {
            Log.d(TAG, "⚡ Fuzzy match: ${fuzzyIntent.type}")
            return fuzzyIntent
        }

        // If no good match, return CHAT intent
        Log.d(TAG, "❓ No clear intent, defaulting to CHAT")
        return UserIntent(
            type = IntentType.CHAT,
            confidence = 0.5f,
            entities = emptyMap(),
            requiresAction = false
        )
    }

    /**
     * Fast exact pattern matching
     */
    private fun matchIntentByRules(message: String): UserIntent? {
        var bestMatch: IntentType? = null
        var bestScore = 0f
        var bestPatternLength = 0

        INTENT_PATTERNS.forEach { (intentType, patterns) ->
            patterns.forEach { pattern ->
                if (message.contains(pattern)) {
                    // Prefer longer, more specific matches
                    val score = 1.0f
                    if (score > bestScore || (score == bestScore && pattern.length > bestPatternLength)) {
                        bestScore = score
                        bestMatch = intentType
                        bestPatternLength = pattern.length
                    }
                }
            }
        }

        return if (bestMatch != null) {
            UserIntent(
                type = bestMatch!!,
                confidence = 0.95f,
                entities = extractEntities(message, bestMatch!!),
                requiresAction = bestMatch!!.needsExecution()
            )
        } else {
            null
        }
    }

    /**
     * Fuzzy matching using word similarity
     * Catches cases like "checking email" or "scan threats"
     */
    private fun matchIntentFuzzy(message: String): UserIntent? {
        val messageWords = message.split(Regex("\\s+")).toSet()

        var bestMatch: IntentType? = null
        var bestScore = 0f

        INTENT_PATTERNS.forEach { (intentType, patterns) ->
            val score = calculateSimilarityScore(messageWords, patterns)
            if (score > bestScore && score > 0.3f) { // 30% similarity threshold
                bestScore = score
                bestMatch = intentType
            }
        }

        return if (bestMatch != null && bestScore > 0.3f) {
            UserIntent(
                type = bestMatch!!,
                confidence = bestScore,
                entities = extractEntities(message, bestMatch!!),
                requiresAction = bestMatch!!.needsExecution()
            )
        } else {
            null
        }
    }

    /**
     * Calculate similarity between message and pattern list
     */
    private fun calculateSimilarityScore(messageWords: Set<String>, patterns: List<String>): Float {
        var maxScore = 0f

        patterns.forEach { pattern ->
            val patternWords = pattern.split(Regex("\\s+")).toSet()

            // Jaccard similarity: intersection / union
            val intersection = messageWords.intersect(patternWords).size
            val union = messageWords.union(patternWords).size

            val score = if (union > 0) {
                intersection.toFloat() / union.toFloat()
            } else {
                0f
            }

            maxScore = maxOf(maxScore, score)
        }

        return maxScore
    }

    /**
     * Extract entities (parameters) from user message
     * These are specific details like "urgent", "today", etc.
     */
    private fun extractEntities(message: String, intentType: IntentType): Map<String, String> {
        val entities = mutableMapOf<String, String>()

        when (intentType) {
            IntentType.CHECK_EMAILS -> {
                when {
                    message.contains("urgent") -> entities["filter"] = "urgent"
                    message.contains("important") -> entities["filter"] = "important"
                    message.contains("unread") -> entities["status"] = "unread"
                }

                when {
                    message.contains("today") -> entities["timeframe"] = "today"
                    message.contains("week") -> entities["timeframe"] = "week"
                    message.contains("yesterday") -> entities["timeframe"] = "yesterday"
                }
            }

            IntentType.CLEAN_STORAGE -> {
                when {
                    message.contains("cache") -> entities["type"] = "cache"
                    message.contains("photo") || message.contains("image") -> entities["type"] = "media"
                    message.contains("app") -> entities["type"] = "apps"
                    message.contains("download") -> entities["type"] = "downloads"
                }
            }

            IntentType.SCAN_SECURITY -> {
                when {
                    message.contains("app") -> entities["target"] = "apps"
                    message.contains("download") -> entities["target"] = "downloads"
                    message.contains("all") || message.contains("everything") -> entities["target"] = "all"
                }
            }

            else -> {}
        }

        return entities
    }

    /**
     * Check if classifier is ready
     */
    fun isInitialized(): Boolean = initialized

    /**
     * Get all supported intents (for debugging/UI)
     */
    fun getSupportedIntents(): List<IntentType> {
        return INTENT_PATTERNS.keys.toList()
    }

    /**
     * Get example phrases for an intent (helpful for user onboarding)
     */
    fun getExamplesForIntent(intentType: IntentType): List<String> {
        return INTENT_PATTERNS[intentType]?.take(3) ?: emptyList()
    }

    /**
     * Release resources
     */
    fun release() {
        initialized = false
        Log.d(TAG, "🧹 Intent classifier released")
    }
}

/**
 * Types of intents the pet can understand
 */
enum class IntentType {
    CHECK_EMAILS,      // User wants to see/check emails
    SCAN_SECURITY,     // User wants security scan
    CLEAN_STORAGE,     // User wants to free up space
    SYSTEM_STATUS,     // User wants overall system health
    HELP,              // User needs help/guidance
    CHAT,              // Casual conversation
    UNKNOWN;           // Couldn't determine intent

    /**
     * Does this intent require executing a task?
     */
    fun needsExecution(): Boolean {
        return when (this) {
            CHECK_EMAILS, SCAN_SECURITY, CLEAN_STORAGE, SYSTEM_STATUS -> true
            HELP, CHAT, UNKNOWN -> false
        }
    }

    /**
     * Get friendly name for UI display
     */
    fun getDisplayName(): String {
        return when (this) {
            CHECK_EMAILS -> "Email Check"
            SCAN_SECURITY -> "Security Scan"
            CLEAN_STORAGE -> "Storage Cleanup"
            SYSTEM_STATUS -> "System Status"
            HELP -> "Help & Guide"
            CHAT -> "Chat"
            UNKNOWN -> "Unknown"
        }
    }
}