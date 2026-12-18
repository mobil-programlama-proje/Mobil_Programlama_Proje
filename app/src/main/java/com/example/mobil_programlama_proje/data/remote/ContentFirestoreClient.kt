package com.example.mobil_programlama_proje.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Admin panelinin yazdığı güncel listeyi Firestore'dan okur (content/current belgesi).
 * Giriş gerekmez, bu belge herkese açık okunur.
 */
class ContentFirestoreClient(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /** Listenin json metnini döndürür. Belge yoksa ya da 10 saniyede cevap gelmezse null. */
    suspend fun fetchContentJson(): String? = withTimeoutOrNull(TIMEOUT_MS) {
        val doc = firestore.collection("content").document("current").get().awaitResult()
        if (doc.exists()) doc.getString("json") else null
    }

    companion object {
        private const val TIMEOUT_MS = 10_000L
    }
}