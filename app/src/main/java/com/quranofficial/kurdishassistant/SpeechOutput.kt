package com.quranofficial.kurdishassistant

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SpeechOutput(context: Context) : TextToSpeech.OnInitListener {
    private var engine: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            val result = engine?.setLanguage(Locale("ckb", "IQ")) ?: TextToSpeech.LANG_NOT_SUPPORTED
            if (result == TextToSpeech.LANG_NOT_SUPPORTED || result == TextToSpeech.LANG_MISSING_DATA) {
                engine?.language = Locale("ar")
            }
        }
    }

    fun speak(text: String) {
        if (ready && text.isNotBlank()) engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ultra-response")
    }
    fun stop() { engine?.stop() }
    fun close() { engine?.stop(); engine?.shutdown(); engine = null }
}
