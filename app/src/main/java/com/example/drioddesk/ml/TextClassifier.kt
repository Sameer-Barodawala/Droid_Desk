package com.example.drioddesk.ml

import android.content.Context
import android.util.Log

/**
 * Generic text classifier
 * Can be used for sentiment analysis, category classification, etc.
 * Currently a placeholder for future ML expansion
 */
class TextClassifier(private val context: Context) {

    companion object {
        private const val TAG = "TextClassifier"
    }

    /**
     * Classify text sentiment
     * @return "positive", "negative", or "neutral"
     */
    fun classifySentiment(text: String): String {
        val lowerText = text.toLowerCase()

        val positiveWords = listOf(
            "good", "great", "excellent", "amazing", "wonderful",
            "fantastic", "perfect", "love", "best", "awesome"
        )

        val negativeWords = listOf(
            "bad", "terrible", "awful", "horrible", "worst",
            "hate", "poor", "disappointing", "useless", "fail"
        )

        var positiveCount = 0
        var negativeCount = 0

        positiveWords.forEach { if (lowerText.contains(it)) positiveCount++ }
        negativeWords.forEach { if (lowerText.contains(it)) negativeCount++ }

        return when {
            positiveCount > negativeCount -> "positive"
            negativeCount > positiveCount -> "negative"
            else -> "neutral"
        }
    }

    /**
     * Classify text category
     * @return category name
     */
    fun classifyCategory(text: String): String {
        val lowerText = text.toLowerCase()

        return when {
            lowerText.contains("work") || lowerText.contains("meeting") -> "work"
            lowerText.contains("personal") || lowerText.contains("family") -> "personal"
            lowerText.contains("urgent") || lowerText.contains("important") -> "urgent"
            lowerText.contains("bill") || lowerText.contains("payment") -> "finance"
            else -> "general"
        }
    }

    /**
     * Calculate text similarity (simple word overlap)
     */
    fun calculateSimilarity(text1: String, text2: String): Float {
        val words1 = text1.toLowerCase().split(Regex("\\s+")).toSet()
        val words2 = text2.toLowerCase().split(Regex("\\s+")).toSet()

        val intersection = words1.intersect(words2).size
        val union = words1.union(words2).size

        return if (union > 0) intersection.toFloat() / union else 0f
    }
}