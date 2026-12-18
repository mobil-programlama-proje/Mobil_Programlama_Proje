package com.example.mobil_programlama_proje.data.remote

import android.util.Log
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabSource
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Buluttaki yer: telefonlar arasında yerel id ile değil, OSM numarası (yoksa adı) ile eşleşir. */
data class CloudPlace(
    val osmId: Long?,
    val name: String,
    val category: Category,
    val lat: Double,
    val lon: Double
)

data class CloudVocab(
    val english: String,
    val turkish: String,
    val note: String?,
    val source: VocabSource,
    val box: Int,
    val nextReviewAt: Long,
    val createdAt: Long,
    val place: CloudPlace?
)

data class CloudVisit(val place: CloudPlace, val firstVisitAt: Long)

/**
 * Kullanıcının bulut verileri: users/{uid}/vocab ve users/{uid}/visits.
 * Yazmalar beklenmez; internet yoksa Firestore sıraya alır, bağlantı gelince gönderir.
 */
class UserCloudStore(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun userDoc(): DocumentReference? =
        auth.currentUser?.uid?.let { firestore.collection(USERS).document(it) }

    fun saveVocab(entry: VocabEntryEntity, place: PlaceEntity?) {
        val data = hashMapOf<String, Any?>(
            "english" to entry.english,
            "turkish" to entry.turkish,
            "note" to entry.note,
            "source" to entry.source.name,
            "box" to entry.box,
            "nextReviewAt" to entry.nextReviewAt,
            "createdAt" to entry.createdAt,
            "place" to place?.let { placeToMap(it) }
        )
        userDoc()?.collection(VOCAB)?.document(vocabDocId(entry.english, place))
            ?.set(data)?.logFailure("saveVocab")
    }

    fun deleteVocab(english: String, place: PlaceEntity?) {
        userDoc()?.collection(VOCAB)?.document(vocabDocId(english, place))
            ?.delete()?.logFailure("deleteVocab")
    }

    fun saveVisit(place: PlaceEntity, firstVisitAt: Long) {
        val data = hashMapOf<String, Any?>(
            "place" to placeToMap(place),
            "firstVisitAt" to firstVisitAt
        )
        userDoc()?.collection(VISITS)?.document(placeKey(place))
            ?.set(data)?.logFailure("saveVisit")
    }

    /** Sunucudan okur. İnternet yoksa hata atar, önbellekteki eksik veriyle yetinmez. */
    suspend fun loadVocab(): List<CloudVocab> {
        val user = userDoc() ?: return emptyList()
        return user.collection(VOCAB).get(Source.SERVER).await()
            .documents.mapNotNull { it.toCloudVocab() }
    }

    suspend fun loadVisits(): List<CloudVisit> {
        val user = userDoc() ?: return emptyList()
        return user.collection(VISITS).get(Source.SERVER).await()
            .documents.mapNotNull { it.toCloudVisit() }
    }

    private fun placeToMap(place: PlaceEntity): Map<String, Any?> = mapOf(
        "osmId" to place.osmId,
        "name" to place.name,
        "category" to place.category.name,
        "lat" to place.lat,
        "lon" to place.lon
    )

    private fun DocumentSnapshot.toCloudVocab(): CloudVocab? {
        val english = getString("english") ?: return null
        val turkish = getString("turkish") ?: return null
        val source = getString("source")
            ?.let { runCatching { VocabSource.valueOf(it) }.getOrNull() }
            ?: VocabSource.MANUAL
        return CloudVocab(
            english = english,
            turkish = turkish,
            note = getString("note"),
            source = source,
            box = getLong("box")?.toInt() ?: 1,
            nextReviewAt = getLong("nextReviewAt") ?: System.currentTimeMillis(),
            createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
            place = (get("place") as? Map<*, *>)?.toCloudPlace()
        )
    }

    private fun DocumentSnapshot.toCloudVisit(): CloudVisit? {
        val place = (get("place") as? Map<*, *>)?.toCloudPlace() ?: return null
        val firstVisitAt = getLong("firstVisitAt") ?: return null
        return CloudVisit(place, firstVisitAt)
    }

    private fun Map<*, *>.toCloudPlace(): CloudPlace? {
        val name = this["name"] as? String ?: return null
        val category = (this["category"] as? String)
            ?.let { runCatching { Category.valueOf(it) }.getOrNull() } ?: return null
        val lat = (this["lat"] as? Number)?.toDouble() ?: return null
        val lon = (this["lon"] as? Number)?.toDouble() ?: return null
        return CloudPlace(
            osmId = (this["osmId"] as? Number)?.toLong(),
            name = name,
            category = category,
            lat = lat,
            lon = lon
        )
    }

    private fun Task<*>.logFailure(action: String) {
        addOnFailureListener { e -> Log.w(TAG, "$action failed", e) }
    }

    companion object {
        private const val TAG = "UserCloudStore"
        private const val USERS = "users"
        private const val VOCAB = "vocab"
        private const val VISITS = "visits"

        /** Yerin bulut anahtarı: OSM numarası, yoksa adı. */
        fun placeKey(place: PlaceEntity): String =
            clean(place.osmId?.toString() ?: "name_${place.name}")

        /** Kelimenin bulut anahtarı: kelime + yer. Telefon değişse de aynı kalır. */
        fun vocabDocId(english: String, place: PlaceEntity?): String =
            clean(english.trim().lowercase() + "_" + (place?.let { placeKey(it) } ?: "manual"))

        private fun clean(id: String): String = id.replace("/", "_")
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}