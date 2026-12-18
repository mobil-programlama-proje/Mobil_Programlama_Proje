package com.example.mobil_programlama_proje.data.sync

import android.content.SharedPreferences
import android.util.Log
import com.example.mobil_programlama_proje.data.local.dao.PlaceDao
import com.example.mobil_programlama_proje.data.local.dao.ShadowAttemptDao
import com.example.mobil_programlama_proje.data.local.dao.VisitDao
import com.example.mobil_programlama_proje.data.local.dao.VocabDao
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.VisitEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity
import com.example.mobil_programlama_proje.data.remote.CloudPlace
import com.example.mobil_programlama_proje.data.remote.UserCloudStore
import kotlinx.coroutines.CancellationException

/**
 * Giriş/çıkışta yerel verileri kullanıcıya göre ayarlar.
 * Defter, Tekrar (kutu ve tarih) ve Pasaport ziyaretleri buluttan gelir;
 * gölge denemeleri sadece temizlenir. Yerler ve içerik herkes için ortaktır.
 */
class UserDataSync(
    private val cloud: UserCloudStore,
    private val placeDao: PlaceDao,
    private val vocabDao: VocabDao,
    private val visitDao: VisitDao,
    private val shadowAttemptDao: ShadowAttemptDao,
    private val prefs: SharedPreferences
) {

    /**
     * Bu telefonda en son bu kullanıcının verisi indirildiyse bir şey yapmaz.
     * Değilse buluttan indirir, yerel verileri silip yerine koyar.
     * İnternet yoksa yerel veriye dokunmaz; sonraki açılışta tekrar dener.
     */
    suspend fun syncIfNeeded(uid: String) {
        if (prefs.getString(KEY_SYNCED_UID, null) == uid) return
        try {
            val vocab = cloud.loadVocab()
            val visits = cloud.loadVisits()

            clearLocal()
            for (visit in visits) {
                visitDao.insert(
                    VisitEntity(
                        placeId = findOrInsertPlace(visit.place),
                        visitedAt = visit.firstVisitAt
                    )
                )
            }
            for (item in vocab) {
                vocabDao.insert(
                    VocabEntryEntity(
                        english = item.english,
                        turkish = item.turkish,
                        note = item.note,
                        placeId = item.place?.let { findOrInsertPlace(it) },
                        source = item.source,
                        box = item.box,
                        nextReviewAt = item.nextReviewAt,
                        createdAt = item.createdAt
                    )
                )
            }
            prefs.edit().putString(KEY_SYNCED_UID, uid).apply()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "sync failed", e)
        }
    }

    /** Çıkıştan önce çağrılır: bir sonraki kullanıcı öncekinin verisini görmez. */
    suspend fun clearForSignOut() {
        clearLocal()
        prefs.edit().remove(KEY_SYNCED_UID).apply()
    }

    private suspend fun clearLocal() {
        vocabDao.deleteAll()
        visitDao.deleteAll()
        shadowAttemptDao.deleteAll()
    }

    /** Yer bu telefonda varsa onun id'sini, yoksa ekleyip yeni id'yi döndürür. */
    private suspend fun findOrInsertPlace(p: CloudPlace): Long {
        val existing = if (p.osmId != null) placeDao.getByOsmId(p.osmId)
        else placeDao.getByNameWithoutOsm(p.name)
        return existing?.id ?: placeDao.insert(
            PlaceEntity(osmId = p.osmId, name = p.name, category = p.category, lat = p.lat, lon = p.lon)
        )
    }

    companion object {
        private const val TAG = "UserDataSync"
        private const val KEY_SYNCED_UID = "synced_uid"
    }
}