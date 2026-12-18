package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.remote.ContentEntry
import com.example.mobil_programlama_proje.data.remote.SuggestionsJson
import com.example.mobil_programlama_proje.data.remote.SuggestionsRemoteClient
import com.example.mobil_programlama_proje.data.remote.awaitResult
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.io.IOException

/**
 * Botun önerdiği kelimelerin yönetimi.
 * Kabul edilen kelime ana listeye (Firestore content/current) eklenir.
 * Reddedilen kelime Firestore'da content/rejected belgesine yazılır ve bir daha gösterilmez.
 */
class SuggestionsRepository(
    private val adminRepository: AdminRepository,
    private val remoteClient: SuggestionsRemoteClient = SuggestionsRemoteClient(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val rejectedDoc get() = firestore.collection("content").document("rejected")

    /** Henüz karar verilmemiş öneriler: listede olmayan ve reddedilmemiş olanlar. */
    suspend fun loadPending(): List<ContentEntry> {
        val json = remoteClient.fetchSuggestionsJson() ?: throw IOException("suggestions.json bulunamadı")
        val all = SuggestionsJson.parse(json)
        val current = adminRepository.loadContent()?.items.orEmpty()
        val known = current
            .filter { it.type == ContentType.WORD }
            .map { it.english.lowercase() }
            .toSet()
        val rejected = loadRejected()
        return all.filter { it.english.lowercase() !in known && keyOf(it) !in rejected }
    }

    /** Öneriyi ana listeye ekler. Zaten varsa bir şey yapmaz. */
    suspend fun accept(entry: ContentEntry) {
        val snapshot = adminRepository.loadContent()
            ?: throw IllegalStateException("Ana liste Firestore'da yok, önce ilk yükleme yapılmalı")
        val exists = snapshot.items.any {
            it.category == entry.category && it.type == entry.type && it.english.equals(entry.english, ignoreCase = true)
        }
        if (!exists) adminRepository.saveContent(snapshot.items + entry)
    }

    /** Düzenlenmiş hâliyle ekler; İngilizcesi değiştiyse eski öneriyi de bir daha gösterme. */
    suspend fun acceptEdited(original: ContentEntry, edited: ContentEntry) {
        accept(edited)
        if (keyOf(original) != keyOf(edited)) reject(original)
    }

    /** Öneriyi reddeder: bir daha önerilmez. */
    suspend fun reject(entry: ContentEntry) {
        rejectedDoc.set(
            mapOf("words" to FieldValue.arrayUnion(keyOf(entry))),
            SetOptions.merge()
        ).awaitResult()
    }

    private suspend fun loadRejected(): Set<String> {
        val doc = rejectedDoc.get().awaitResult()
        val words = doc.get("words") as? List<*> ?: return emptySet()
        return words.filterIsInstance<String>().toSet()
    }

    private fun keyOf(entry: ContentEntry) = "${entry.category.name}|${entry.english.lowercase()}"
}