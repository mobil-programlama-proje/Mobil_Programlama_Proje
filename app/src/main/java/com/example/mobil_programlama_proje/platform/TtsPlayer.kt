package com.example.mobil_programlama_proje.platform

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Telefonun metin okuma motorunu (TextToSpeech) sarar.
 * İngilizce okur. Motor ya da İngilizce ses paketi yoksa isAvailable false olur.
 */
class TtsPlayer(context: Context) {

    private var tts: TextToSpeech? = null

    var isAvailable: Boolean = false
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.US)
                isAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
            } else {
                isAvailable = false
            }
        }
    }

    /** Verilen İngilizce metni okur. Önceki okuma sürüyorsa keser. */
    fun speak(text: String) {
        if (!isAvailable) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    /** Okumayı durdurur. */
    fun stop() {
        tts?.stop()
    }

    /** Ekran kapanırken çağrılır, motoru serbest bırakır. */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isAvailable = false
    }
}