package com.example.drioddesk.ml

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.MappedByteBuffer

/**
 * Singleton class to manage TensorFlow Lite model loading
 * This ensures the model is loaded only once and reused across the app
 */
object ModelLoader {

    private const val TAG = "ModelLoader"
    private const val MODEL_PATH = "models/mobilebert_qa.tflite"
    private const val VOCAB_PATH = "models/mobilebert_vocab.txt"

    private var interpreter: Interpreter? = null
    private var vocabulary: List<String>? = null
    private var isInitialized = false

    /**
     * Load the TensorFlow Lite model
     * Thread-safe singleton pattern
     */
    @Synchronized
    fun loadModel(context: Context): Interpreter {
        if (interpreter == null) {
            try {
                Log.d(TAG, "Loading TensorFlow Lite model...")

                val modelBuffer: MappedByteBuffer = FileUtil.loadMappedFile(
                    context,
                    MODEL_PATH
                )

                val options = Interpreter.Options().apply {
                    setNumThreads(4) // Use 4 threads for better performance
                    // Uncomment for GPU acceleration (requires GPU delegate dependency)
                    // addDelegate(GpuDelegate())
                }

                interpreter = Interpreter(modelBuffer, options)
                isInitialized = true

                Log.d(TAG, "Model loaded successfully!")
                Log.d(TAG, "Input tensor count: ${interpreter!!.inputTensorCount}")
                Log.d(TAG, "Output tensor count: ${interpreter!!.outputTensorCount}")

            } catch (e: Exception) {
                Log.e(TAG, "Failed to load model: ${e.message}", e)
                throw RuntimeException("Failed to load TensorFlow Lite model", e)
            }
        }
        return interpreter!!
    }

    /**
     * Load vocabulary file for tokenization
     * The vocab file contains all tokens the model understands
     */
    fun loadVocabulary(context: Context): List<String> {
        if (vocabulary == null) {
            try {
                Log.d(TAG, "Loading vocabulary...")

                vocabulary = context.assets.open(VOCAB_PATH)
                    .bufferedReader()
                    .readLines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                Log.d(TAG, "Vocabulary loaded: ${vocabulary!!.size} tokens")

            } catch (e: Exception) {
                Log.e(TAG, "Failed to load vocabulary: ${e.message}", e)
                // Create a minimal vocabulary as fallback
                vocabulary = listOf("[PAD]", "[UNK]", "[CLS]", "[SEP]", "[MASK]")
            }
        }
        return vocabulary!!
    }

    /**
     * Check if model is initialized
     */
    fun isModelReady(): Boolean = isInitialized

    /**
     * Get model info for debugging
     */
    fun getModelInfo(): String {
        return if (interpreter != null) {
            """
            Model Status: Loaded
            Input Tensors: ${interpreter!!.inputTensorCount}
            Output Tensors: ${interpreter!!.outputTensorCount}
            Vocabulary Size: ${vocabulary?.size ?: 0}
            """.trimIndent()
        } else {
            "Model not loaded"
        }
    }

    /**
     * Release model resources
     * Call this when the app is being destroyed to free memory
     */
    @Synchronized
    fun release() {
        try {
            interpreter?.close()
            interpreter = null
            vocabulary = null
            isInitialized = false
            Log.d(TAG, "Model resources released")
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing model: ${e.message}", e)
        }
    }
}