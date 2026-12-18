package com.example.mobil_programlama_proje.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** GitHub'daki suggestions.json dosyasını (botun bulduğu öneriler) indirir. */
class SuggestionsRemoteClient {

    /** Dosyanın metnini döndürür. Dosya yoksa null, internet yoksa hata fırlatır. */
    suspend fun fetchSuggestionsJson(): String? = withContext(Dispatchers.IO) {
        val connection = URL(SUGGESTIONS_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        try {
            if (connection.responseCode == 200) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val TIMEOUT_MS = 10_000
        private const val SUGGESTIONS_URL =
            "https://raw.githubusercontent.com/emelselvi53-commits/golge-rehber-content/refs/heads/main/suggestions.json"
    }
}