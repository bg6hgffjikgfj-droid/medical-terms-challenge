package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class MedicalTtsManager(
    context: Context,
    private val onReadyChanged: (Boolean) -> Unit = {}
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    @Volatile
    private var isInitialized = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (t: Throwable) {
            Log.w("MedicalTtsManager", "TTS initialization failed safely", t)
            isInitialized = false
            onReadyChanged(false)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            try {
                val engine = tts
                if (engine != null) {
                    val localeResult = engine.setLanguage(Locale.US)
                    if (localeResult == TextToSpeech.LANG_MISSING_DATA ||
                        localeResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        engine.setLanguage(Locale.ENGLISH)
                    }
                    // Slow, clear pronunciation for medical terms
                    engine.setSpeechRate(0.75f)
                    engine.setPitch(1.0f)
                    isInitialized = true
                    onReadyChanged(true)
                }
            } catch (t: Throwable) {
                Log.w("MedicalTtsManager", "TTS configuration failed safely", t)
                isInitialized = false
                onReadyChanged(false)
            }
        } else {
            isInitialized = false
            onReadyChanged(false)
        }
    }

    fun speak(englishTerm: String): Boolean {
        if (!isInitialized) return false
        return try {
            tts?.speak(
                englishTerm,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "med_term_${System.currentTimeMillis()}"
            ) == TextToSpeech.SUCCESS
        } catch (t: Throwable) {
            Log.w("MedicalTtsManager", "TTS speak failed safely", t)
            false
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (t: Throwable) {
            Log.w("MedicalTtsManager", "TTS shutdown ignored", t)
        } finally {
            tts = null
            isInitialized = false
        }
    }
}
