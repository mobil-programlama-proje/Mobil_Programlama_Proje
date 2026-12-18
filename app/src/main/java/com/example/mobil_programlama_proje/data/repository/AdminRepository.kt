package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.data.remote.ContentEntry
import com.example.mobil_programlama_proje.data.remote.ContentJson
import com.example.mobil_programlama_proje.data.remote.ContentRemoteClient
import com.example.mobil_programlama_proje.data.remote.ContentSnapshot
import com.example.mobil_programlama_proje.data.remote.awaitResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
/**
 * Yönetici işleri: giriş yapan kişi admin mi, kelime listesini Firestore'dan oku ve kaydet.
 * Liste tek bir belgede durur: content/current { version, json }.
 * Yazma izni yalnızca admins/{uid} belgesi olan kullanıcıdadır (Firestore kuralları).
 */
class AdminRepository(
    private val remoteClient: ContentRemoteClient,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val contentDoc get() = firestore.collection("content").document("current")

    /** Giriş yapan kişinin admins/{uid} belgesi var mı? Hata olursa admin sayılmaz. */
    /** Giriş yapan kişinin admins/{uid} belgesi var mı? Hata olursa admin sayılmaz. */
    /** Giriş yapan kişinin admins/{uid} belgesi var mı? Hata olursa admin sayılmaz. */
    suspend fun isAdmin(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            firestore.collection("admins").document(uid).get().awaitResult().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    /** Firestore'daki listeyi okur. Belge henüz yoksa null döner. */
    suspend fun loadContent(): ContentSnapshot? {
        val doc = contentDoc.get().awaitResult()
        if (!doc.exists()) return null
        val json = doc.getString("json") ?: return null
        return ContentJson.parse(json)
    }

    /**
     * Listeyi kaydeder ve sürümü bir artırır; yeni sürüm numarasını döndürür.
     * atLeastVersion: yeni sürüm bundan büyük olsun (telefondaki sürümü geçmesi için).
     */
    suspend fun saveContent(items: List<ContentEntry>, atLeastVersion: Int = 0): Int {
        val ref = contentDoc
        return firestore.runTransaction { transaction ->
            val current = transaction.get(ref).getLong("version") ?: 0L
            val next = maxOf(current.toInt(), atLeastVersion) + 1
            transaction.set(ref, mapOf("version" to next, "json" to ContentJson.toJson(next, items)))
            next
        }.awaitResult()
    }

    /** İlk yükleme: GitHub'daki listeyi Firestore'a kopyalar. */
    suspend fun seedFromGithub(): ContentSnapshot {
        val github = ContentJson.parse(remoteClient.fetchContentJson())
        val version = saveContent(github.items, atLeastVersion = github.version)
        return ContentSnapshot(version = version, items = github.items)
    }
}