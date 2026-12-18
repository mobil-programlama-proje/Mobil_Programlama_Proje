package com.example.mobil_programlama_proje.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Güncel kelime listesini herkese açık GitHub deposundan indirir.
 * Ücretsizdir, anahtar gerektirmez. İnternet yoksa ya da hata olursa IOException fırlatır;
 * hatayı yakalamak Repository'nin işidir (uygulamadaki hazır liste kullanılır).
 */
class ContentRemoteClient {

    suspend fun fetchContentJson(): String = withContext(Dispatchers.IO) {
        val connection = URL(CONTENT_URL).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("User-Agent", "GolgeRehber/1.0 (university student project)")

            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IOException("Content HTTP $code")

            val text = connection.inputStream.bufferedReader().use { it.readText() }
            if (!text.trimStart().startsWith("{")) throw IOException("Unexpected content response")
            text
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val CONTENT_URL =
            "https://raw.githubusercontent.com/emelselvi53-commits/golge-rehber-content/refs/heads/main/content.json"
    }
}