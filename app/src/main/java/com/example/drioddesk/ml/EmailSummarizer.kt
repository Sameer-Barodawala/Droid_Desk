package com.example.drioddesk.ml

import android.content.Context
import android.util.Log
import com.example.drioddesk.models.EmailSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Email summarization using intelligent extraction
 * This uses a hybrid approach: rule-based + lightweight ML
 */
class EmailSummarizer(private val context: Context) {

    companion object {
        private const val TAG = "EmailSummarizer"
        private const val MAX_SUMMARY_SENTENCES = 3
        private const val MIN_SENTENCE_LENGTH = 10
        private const val MAX_KEY_POINTS = 5
    }

    /**
     * Main summarization function
     * Processes email and extracts key information
     */
    suspend fun summarize(
        emailBody: String,
        subject: String = "",
        sender: String = ""
    ): EmailSummary = withContext(Dispatchers.Default) {
        try {
            Log.d(TAG, "Starting email summarization...")

            if (emailBody.isBlank() || emailBody.length < MIN_SENTENCE_LENGTH) {
                return@withContext EmailSummary(
                    subject = subject,
                    sender = sender,
                    summaryText = "Email is too short to summarize.",
                    importance = "low",
                    hasDeadline = false,
                    sentiment = "neutral",
                    actionItems = emptyList(),
                    extractedDates = emptyList()
                )
            }

            // Step 1: Clean and normalize the email
            val cleanedEmail = cleanEmail(emailBody)

            // Step 2: Split into sentences
            val sentences = extractSentences(cleanedEmail)

            if (sentences.isEmpty()) {
                return@withContext EmailSummary(
                    subject = subject,
                    sender = sender,
                    summaryText = "No meaningful content found.",
                    importance = "low",
                    hasDeadline = false,
                    sentiment = "neutral",
                    actionItems = emptyList(),
                    extractedDates = emptyList()
                )
            }

            // Step 3: Score sentences by importance
            val scoredSentences = sentences.mapIndexed { index, sentence ->
                val score = calculateSentenceImportance(sentence, sentences, index)
                Pair(sentence, score)
            }.sortedByDescending { it.second }

            // Step 4: Select top sentences
            val topSentences = scoredSentences
                .take(MAX_SUMMARY_SENTENCES)
                .map { it.first }

            // Step 5: Extract structured information
            val actionItems = extractActionItems(cleanedEmail)
            val extractedDates = extractDates(cleanedEmail)
            val extractedTimes = extractTimes(cleanedEmail)

            // Step 6: Analyze sentiment
            val sentiment = analyzeSentiment(cleanedEmail)

            // Step 7: Determine importance
            val importance = determineImportance(cleanedEmail, sentiment)

            // Step 8: Check for deadlines
            val (hasDeadline, deadlineDate) = detectDeadline(cleanedEmail, extractedDates)

            // Step 9: Generate final summary
            val summaryText = topSentences.joinToString(" ")

            Log.d(TAG, "Summarization complete. Summary length: ${summaryText.length}")

            EmailSummary(
                subject = subject,
                sender = sender,
                summaryText = summaryText,
                importance = importance,
                hasDeadline = hasDeadline,
                sentiment = sentiment,
                deadlineDate = deadlineDate,
                actionItems = actionItems,
                extractedDates = extractedDates + extractedTimes
            )

        } catch (e: Exception) {
            Log.e(TAG, "Summarization failed: ${e.message}", e)
            EmailSummary(
                subject = subject,
                sender = sender,
                summaryText = "Failed to summarize email: ${e.message}",
                importance = "low",
                hasDeadline = false,
                sentiment = "neutral",
                actionItems = emptyList(),
                extractedDates = emptyList()
            )
        }
    }

    /**
     * Clean email text - remove signatures, disclaimers, etc.
     */
    private fun cleanEmail(email: String): String {
        var cleaned = email

        // Remove common email signatures
        val signaturePatterns = listOf(
            "Sent from my",
            "Get Outlook for",
            "Confidentiality Notice",
            "This email and any attachments",
            "Click here to unsubscribe"
        )

        signaturePatterns.forEach { pattern ->
            val index = cleaned.indexOf(pattern, ignoreCase = true)
            if (index > 0) {
                cleaned = cleaned.substring(0, index)
            }
        }

        // Remove excessive whitespace
        cleaned = cleaned.replace(Regex("\\s+"), " ")

        // Remove email addresses and URLs for cleaner text
        cleaned = cleaned.replace(Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"), "[EMAIL]")
        cleaned = cleaned.replace(Regex("https?://[^\\s]+"), "[LINK]")

        return cleaned.trim()
    }

    /**
     * Extract sentences from email
     */
    private fun extractSentences(email: String): List<String> {
        return email
            .split(Regex("[.!?]"))
            .map { it.trim() }
            .filter { it.length >= MIN_SENTENCE_LENGTH }
            .filter { !it.startsWith(">") } // Remove quoted text
    }

    /**
     * Calculate importance score for a sentence
     */
    private fun calculateSentenceImportance(
        sentence: String,
        allSentences: List<String>,
        position: Int
    ): Float {
        var score = 0f
        val lowerSentence = sentence.toLowerCase()

        // 1. Position score (first sentences often contain main topic)
        score += when (position) {
            0 -> 0.4f
            1 -> 0.3f
            allSentences.size - 1 -> 0.2f
            else -> 0.1f
        }

        // 2. Keywords indicating importance
        val importantKeywords = mapOf(
            "deadline" to 0.3f,
            "urgent" to 0.3f,
            "important" to 0.2f,
            "meeting" to 0.2f,
            "schedule" to 0.2f,
            "date" to 0.15f,
            "time" to 0.15f,
            "tomorrow" to 0.2f,
            "today" to 0.2f,
            "asap" to 0.25f,
            "required" to 0.2f,
            "action" to 0.2f,
            "please" to 0.15f,
            "need" to 0.15f,
            "must" to 0.2f,
            "critical" to 0.25f,
            "priority" to 0.2f
        )

        importantKeywords.forEach { (keyword, weight) ->
            if (lowerSentence.contains(keyword)) {
                score += weight
            }
        }

        // 3. Length score (prefer medium-length sentences)
        val wordCount = sentence.split(" ").size
        score += when {
            wordCount in 10..25 -> 0.3f
            wordCount in 5..9 -> 0.2f
            wordCount in 26..40 -> 0.1f
            else -> 0.0f
        }

        // 4. Contains numbers or dates (often important)
        if (lowerSentence.matches(Regex(".*\\d+.*"))) {
            score += 0.15f
        }

        // 5. Question sentences (often action items)
        if (sentence.contains("?")) {
            score += 0.1f
        }

        return score
    }

    /**
     * Extract dates
     */
    private fun extractDates(email: String): List<String> {
        val dates = mutableListOf<String>()

        val datePatterns = listOf(
            Regex("""\d{1,2}[/-]\d{1,2}[/-]\d{2,4}"""),
            Regex("""(January|February|March|April|May|June|July|August|September|October|November|December)\s+\d{1,2}(,\s*\d{4})?""", RegexOption.IGNORE_CASE),
            Regex("""\d{1,2}\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s*\d{4}?""", RegexOption.IGNORE_CASE)
        )

        datePatterns.forEach { pattern ->
            pattern.findAll(email).forEach { match ->
                dates.add("📅 ${match.value}")
            }
        }

        return dates.distinct()
    }

    /**
     * Extract times
     */
    private fun extractTimes(email: String): List<String> {
        val times = mutableListOf<String>()
        val timePattern = Regex("""\d{1,2}:\d{2}\s*(AM|PM|am|pm)?""")

        timePattern.findAll(email).forEach { match ->
            times.add("⏰ ${match.value}")
        }

        return times.distinct()
    }

    /**
     * Extract action items
     */
    private fun extractActionItems(email: String): List<String> {
        val actionItems = mutableListOf<String>()
        val actionVerbs = listOf("please", "need to", "should", "must", "required to", "kindly", "can you")
        val sentences = email.split(Regex("[.!?]"))

        sentences.forEach { sentence ->
            val lowerSentence = sentence.trim().toLowerCase()
            actionVerbs.forEach { verb ->
                if (lowerSentence.contains(verb) && sentence.length < 150) {
                    val cleanAction = sentence.trim().take(100)
                    if (cleanAction.isNotBlank()) {
                        actionItems.add(cleanAction)
                    }
                }
            }
        }

        return actionItems.distinct().take(MAX_KEY_POINTS)
    }

    /**
     * Analyze sentiment of the email
     */
    private fun analyzeSentiment(email: String): String {
        val lowerEmail = email.toLowerCase()

        val positiveWords = listOf(
            "thank", "thanks", "great", "excellent", "good", "appreciate",
            "happy", "pleased", "wonderful", "fantastic", "perfect",
            "congratulations", "success", "approved", "well done"
        )

        val negativeWords = listOf(
            "problem", "issue", "error", "critical", "failed",
            "wrong", "bad", "unfortunately", "delay", "concern",
            "disappointed", "sorry", "apologize", "inconvenience"
        )

        val urgentWords = listOf(
            "urgent", "asap", "immediately", "emergency", "critical",
            "deadline", "overdue", "late", "hurry", "rush"
        )

        var positiveCount = 0
        var negativeCount = 0
        var urgentCount = 0

        positiveWords.forEach { if (lowerEmail.contains(it)) positiveCount++ }
        negativeWords.forEach { if (lowerEmail.contains(it)) negativeCount++ }
        urgentWords.forEach { if (lowerEmail.contains(it)) urgentCount++ }

        return when {
            urgentCount >= 2 -> "urgent"
            positiveCount > negativeCount + 1 -> "positive"
            negativeCount > positiveCount -> "negative"
            else -> "neutral"
        }
    }

    /**
     * Determine email importance
     */
    private fun determineImportance(email: String, sentiment: String): String {
        val lowerEmail = email.toLowerCase()

        val highPriorityKeywords = listOf(
            "urgent", "asap", "critical", "emergency", "immediately",
            "deadline", "important", "priority"
        )

        val highPriorityCount = highPriorityKeywords.count { lowerEmail.contains(it) }

        return when {
            sentiment == "urgent" -> "high"
            highPriorityCount >= 2 -> "high"
            highPriorityCount == 1 -> "medium"
            else -> "low"
        }
    }

    /**
     * Detect if email has a deadline
     */
    private fun detectDeadline(email: String, extractedDates: List<String>): Pair<Boolean, Long?> {
        val lowerEmail = email.toLowerCase()

        val deadlineKeywords = listOf(
            "deadline", "due", "by", "before", "submit by",
            "complete by", "finish by", "expires"
        )

        val hasDeadlineKeyword = deadlineKeywords.any { lowerEmail.contains(it) }
        val hasDate = extractedDates.isNotEmpty()

        return if (hasDeadlineKeyword && hasDate) {
            // For now, return a placeholder deadline (24 hours from now)
            // TODO: Parse actual date from extractedDates
            Pair(true, System.currentTimeMillis() + (24 * 60 * 60 * 1000))
        } else {
            Pair(false, null)
        }
    }
}