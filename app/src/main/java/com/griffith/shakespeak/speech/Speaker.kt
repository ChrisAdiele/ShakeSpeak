package com.griffith.shakespeak.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class Speaker(context: Context) {

    // tts is the speech engine, and it starts out empty because it is created later.
    private var tts: TextToSpeech? = null
    // ttsReady is true when the engine is ready, because speaking too early does nothing
    private var ttsReady = false

    init {
        // Start the speech engine, and Android runs this code when it has finished starting.
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Set the voice to UK English, and only mark the engine ready if the voice is available.
                val result = tts?.setLanguage(Locale.UK)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // If the voice is missing, write a note in the log instead of crashing.
                    Log.d("ShakeSpeak", "UK voice not available")
                } else {
                    ttsReady = true
                }
            }
        }
    }

    fun speak(text: String) {
        // Speak the active phrase, but only if the engine is ready, otherwise nothing is said.
        if (ttsReady) {
            // QUEUE_FLUSH drops anything waiting and says the new phrase now.
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shakespeak")
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}