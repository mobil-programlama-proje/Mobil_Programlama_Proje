package com.example.mobil_programlama_proje.platform

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.mobil_programlama_proje.ui.shadow.ShadowError

/**
 * Android SpeechRecognizer'ı sarar (en-US, en fazla 5 tahmin).
 * Hata kodlarını ShadowError'a çevirir. SpeechRecognizer ana iş parçacığında çağrılmalıdır.
 */
class SpeechListener(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    /** Cihazda konuşma tanıma servisi var mı? */
    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    /**
     * Dinlemeyi başlatır. Bitince onResults (tahminler, en iyiden kötüye) ya da onError çağrılır.
     * onListening: mikrofon konuşmayı beklemeye başladığında.
     */
    fun start(
        onListening: () -> Unit,
        onSpeechEnd: () -> Unit,
        onResults: (List<String>) -> Unit,
        onError: (ShadowError) -> Unit
    ) {
        stop()
        val speech = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = speech
        speech.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = onListening()
            override fun onEndOfSpeech() = onSpeechEnd()
            override fun onResults(results: Bundle?) {
                val list = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    .orEmpty()
                if (list.isEmpty()) onError(ShadowError.NO_MATCH) else onResults(list)
            }
            override fun onError(error: Int) = onError(mapError(error))
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_RESULTS)
        }
        speech.startListening(intent)
    }

    /** Dinlemeyi durdurur ve kaynakları serbest bırakır. */
    fun stop() {
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
    }

    private fun mapError(code: Int): ShadowError = when (code) {
        SpeechRecognizer.ERROR_NO_MATCH,
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> ShadowError.NO_MATCH
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> ShadowError.BUSY
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> ShadowError.NETWORK
        else -> ShadowError.OTHER
    }

    companion object {
        private const val MAX_RESULTS = 5
    }
}
