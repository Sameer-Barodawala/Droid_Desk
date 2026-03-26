package com.example.drioddesk.ai

import android.content.Context
import android.util.Log
import org.tensorflow.lite.task.text.qa.BertQuestionAnswerer
import java.io.IOException

class MobileBertManager(private val context: Context) {

    companion object {
        private const val TAG = "MobileBertManager"
        private const val MODEL_PATH = "models/mobilebert.tflite"

        // This context provides the facts for the model to answer questions
        private const val ASSISTANT_CONTEXT = """
            My name is Droid Desk Assistant. I am an AI pet. 
            I can check your emails, scan for security threats, clean up your phone storage, and report system status. 
            I live in your Android phone. I am happy to help you manage your digital life.
        """
    }

    private var answerer: BertQuestionAnswerer? = null
    var isInitialized = false
        private set

    init {
        try {
            answerer = BertQuestionAnswerer.createFromFile(context, MODEL_PATH)
            isInitialized = true
            Log.d(TAG, "MobileBERT QA Model loaded successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load MobileBERT model", e)
        }
    }

    fun answerQuestion(question: String): String {
        if (!isInitialized || answerer == null) {
            return "My AI reasoning engine is currently initializing. Please try again later."
        }

        try {
            val answers = answerer?.answer(ASSISTANT_CONTEXT, question)
            return if (answers != null && answers.isNotEmpty()) {
                val bestAnswer = answers[0]
                Log.d(TAG, "Answer extracted: ${bestAnswer.text} (logit: ${bestAnswer.pos.logit})")
                bestAnswer.text
            } else {
                "I'm not quite sure how to answer that yet."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating answer: \${e.message}", e)
            return "Oops, I encountered an error while trying to think of an answer."
        }
    }
    
    fun close() {
        answerer?.close()
        answerer = null
        isInitialized = false
    }
}
