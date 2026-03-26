package com.example.drioddesk.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.drioddesk.voice.models.VoiceSettings
import java.util.Locale

class TextToSpeechManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    var isInitialized = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTSManager", "Language not supported")
            } else {
                isInitialized = true
                applyVoiceSettings(VoiceSettings())
            }
        } else {
            Log.e("TTSManager", "Initialization failed")
        }
    }

    fun applyVoiceSettings(settings: VoiceSettings) {
        if (!isInitialized) return
        tts?.setPitch(settings.pitch)
        tts?.setSpeechRate(settings.speed)
    }

    fun speak(text: String, utteranceId: String = "TTS_ID") {
        if (!isInitialized) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        if (isInitialized) {
            tts?.stop()
        }
    }

    fun shutdown() {
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
    }
}
