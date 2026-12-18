package com.example.mobil_programlama_proje.data.repository

import android.content.SharedPreferences
import com.example.mobil_programlama_proje.algorithm.DistanceCalculator
import com.example.mobil_programlama_proje.data.local.dao.PlaceDao
import com.example.mobil_programlama_proje.data.local.dao.VisitDao
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.VisitEntity
import com.example.mobil_programlama_proje.data.remote.OverpassClient
import com.example.mobil_programlama_proje.data.remote.UserCloudStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONException
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException

/**
 * Yenilemenin sonucu:
 * FRESH: yeni veri çekildi, FROM_CACHE: önbellek yeterliydi,
 * OFFLINE: internet yok, FAILED: internet var ama Overpass'tan veri alınamadı.
 */
enum class RefreshResult { FRESH, FROM_CACHE, OFFLINE, FAILED }

/**
 * Yer verilerinin tek erişim noktası. Ekran yerleri her zaman veritabanından okur;
 * Overpass'tan gelen yerler önce veritabanına yazılır. Böylece internet yokken
 * son kaydedilen liste gösterilmeye devam eder.
 */
class PlaceRepository(
    private val placeDao: PlaceDao,
    private val visitDao: VisitDao,
    private val overpassClient: OverpassClient,
    private val prefs: SharedPreferences,
    private val cloud: UserCloudStore
) {

    fun observePlaces(): Flow<List<PlaceEntity>> = placeDao.observeAll()

    fun observeVisitedPlaceIds(): Flow<Set<Long>> =
        visitDao.observeVisitedPlaces().map { list -> list.map { it.place.id }.toSet() }

    /**
     * Konumun çevresindeki yerleri günceller. Son çekimden bu yana 24 saat geçmediyse
     * ve kullanıcı 300 m'den az hareket ettiyse internete çıkmaz.
     */
    suspend fun refreshNearby(lat: Double, lon: Double, force: Boolean = false): RefreshResult {
        if (!force && isCacheValid(lat, lon)) return RefreshResult.FROM_CACHE

        return try {
            val places = fetchWithRetry(lat, lon)
            placeDao.deleteSamplePlaces()
            placeDao.insertAll(places)
            prefs.edit()
                .putLong(KEY_TIME, System.currentTimeMillis())
                .putString(KEY_LAT, lat.toString())
                .putString(KEY_LON, lon.toString())
                .apply()
            RefreshResult.FRESH
        } catch (e: UnknownHostException) {
            RefreshResult.OFFLINE // alan adı çözülemiyor: internet yok
        } catch (e: ConnectException) {
            RefreshResult.OFFLINE // sunucuya hiç bağlanılamadı
        } catch (e: IOException) {
            RefreshResult.FAILED // zaman aşımı, sunucu hatası gibi
        } catch (e: JSONException) {
            RefreshResult.FAILED // cevap geldi ama okunamadı
        }
    }

    /**
     * Overpass'a istek atar. Sunucu kaynaklı bir hata olursa bir kez daha dener.
     * İnternet yoksa tekrar denemez, hatayı hemen yukarı atar.
     */
    private suspend fun fetchWithRetry(lat: Double, lon: Double): List<PlaceEntity> {
        var lastError: Exception? = null
        repeat(MAX_ATTEMPTS) { attempt ->
            try {
                return overpassClient.fetchNearbyPlaces(lat, lon)
            } catch (e: UnknownHostException) {
                throw e
            } catch (e: ConnectException) {
                throw e
            } catch (e: IOException) {
                lastError = e
            } catch (e: JSONException) {
                lastError = e
            }
            if (attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
        }
        throw lastError ?: IOException("Overpass request failed")
    }

    private fun isCacheValid(lat: Double, lon: Double): Boolean {
        val lastTime = prefs.getLong(KEY_TIME, 0L)
        val lastLat = prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: return false
        val lastLon = prefs.getString(KEY_LON, null)?.toDoubleOrNull() ?: return false

        val isRecent = System.currentTimeMillis() - lastTime < CACHE_DURATION_MS
        val isNear = DistanceCalculator.distanceMeters(lat, lon, lastLat, lastLon) < CACHE_DISTANCE_METERS
        return isRecent && isNear
    }

    // Yedek liste: veritabanı boşsa (ilk açılış, internet yok) gösterilir.
    // Overpass ilk kez başarılı olunca deleteSamplePlaces ile silinir.
    suspend fun insertSampleDataIfEmpty() {
        if (placeDao.observeAll().first().isNotEmpty()) return
        placeDao.insertAll(
            listOf(
                PlaceEntity(name = "Yakutiye Medresesi", category = Category.HISTORIC, lat = 39.9058, lon = 41.2726),
                PlaceEntity(name = "Lala Mustafa Paşa Camii", category = Category.HISTORIC, lat = 39.9069, lon = 41.2712),
                PlaceEntity(name = "Çifte Minareli Medrese", category = Category.HISTORIC, lat = 39.9017, lon = 41.2774),
                PlaceEntity(name = "Erzurum Arkeoloji Müzesi", category = Category.MUSEUM, lat = 39.9134, lon = 41.2632),
                PlaceEntity(name = "Merkez Kütüphane", category = Category.CAMPUS, lat = 39.9010, lon = 41.2420)
            )
        )
    }

    suspend fun getPlace(id: Long): PlaceEntity? = placeDao.getById(id)

    /**
     * Yer için ziyaret kaydı atar. Aynı yer için son 6 saatte kayıt varsa atmaz.
     * İlk ziyaretse pasaport damgası buluta da yazılır. Kayıt atıldıysa true döner.
     */
    suspend fun recordVisitIfNeeded(placeId: Long): Boolean {
        val now = System.currentTimeMillis()
        val last = visitDao.lastVisitAt(placeId)
        if (last != null && now - last < VISIT_COOLDOWN_MS) return false
        visitDao.insert(VisitEntity(placeId = placeId, visitedAt = now))
        if (last == null) {
            placeDao.getById(placeId)?.let { cloud.saveVisit(it, now) }
        }
        return true
    }

    companion object {
        private const val CACHE_DURATION_MS = 24 * 60 * 60 * 1000L
        private const val CACHE_DISTANCE_METERS = 300
        private const val KEY_TIME = "last_fetch_time"
        private const val KEY_LAT = "last_fetch_lat"
        private const val KEY_LON = "last_fetch_lon"
        private const val MAX_ATTEMPTS = 2
        private const val RETRY_DELAY_MS = 1_500L

        private const val VISIT_COOLDOWN_MS = 6 * 60 * 60 * 1000L
    }
}