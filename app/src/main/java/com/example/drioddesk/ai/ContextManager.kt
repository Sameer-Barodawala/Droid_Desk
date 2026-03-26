package com.example.drioddesk.ai

import com.example.drioddesk.ai.models.Conversation
import com.example.drioddesk.ai.models.UserIntent
import com.example.drioddesk.ai.models.PetResponse

/**
 * Manages conversation context and history
 * Keeps track of what user and pet have said
 */
class ContextManager {

    private val conversationHistory = mutableListOf<Conversation>()
    private val maxHistorySize = 10

    companion object {
        private const val TAG = "ContextManager"
    }

    /**
     * Add user message to history
     */
    fun addUserMessage(message: String, intent: UserIntent) {
        val conversation = Conversation(
            userMessage = message,
            petResponse = "",  // Will be filled when pet responds
            intentType = intent.type.name
        )
        conversationHistory.add(conversation)
        trimHistory()
    }

    /**
     * Update the last conversation with pet's response
     */
    fun addPetResponse(response: PetResponse) {
        if (conversationHistory.isNotEmpty()) {
            val lastConversation = conversationHistory.last()
            conversationHistory[conversationHistory.lastIndex] = lastConversation.copy(
                petResponse = response.message
            )
        }
    }

    /**
     * Get recent conversation context
     */
    fun getRecentContext(count: Int = 5): List<String> {
        return conversationHistory
            .takeLast(count)
            .flatMap { listOf(it.userMessage, it.petResponse) }
            .filter { it.isNotBlank() }
    }

    /**
     * Get full conversation history
     */
    fun getFullHistory(): List<Conversation> {
        return conversationHistory.toList()
    }

    /**
     * Clear all conversation history
     */
    fun clear() {
        conversationHistory.clear()
    }

    /**
     * Remove oldest conversations if history is too long
     */
    private fun trimHistory() {
        while (conversationHistory.size > maxHistorySize) {
            conversationHistory.removeAt(0)
        }
    }

    /**
     * Check if there's any conversation history
     */
    fun hasHistory(): Boolean = conversationHistory.isNotEmpty()

    /**
     * Get the last user message
     */
    fun getLastUserMessage(): String? {
        return conversationHistory.lastOrNull()?.userMessage
    }

    /**
     * Get the last pet response
     */
    fun getLastPetResponse(): String? {
        return conversationHistory.lastOrNull()?.petResponse
    }
}