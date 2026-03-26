// utils/analyzers/EmailAnalyzer.kt
package com.example.drioddesk.utils.analyzers

import android.content.Context
import com.example.drioddesk.ml.EmailSummarizer
import com.example.drioddesk.models.EmailSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EmailAnalyzer(private val context: Context) {

    private val summarizer by lazy { EmailSummarizer(context) }

    suspend fun analyzeEmail(
        subject: String,
        body: String,
        sender: String
    ): EmailSummary = withContext(Dispatchers.IO) {

        // Use MobileBERT to summarize
        val aiSummary = summarizer.summarize(body)

        // Add subject and sender info
        aiSummary.copy(
            subject = subject,
            sender = sender
        )
    }
}