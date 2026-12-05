package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.data.local.dao.PlaceDao
import com.example.mobil_programlama_proje.data.local.dao.VisitDao
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Yer verilerinin tek erişim noktası. Keşfet ekranının ViewModel'i yerlere ve
 * ziyaret bilgisine yalnızca bu sınıf üzerinden ulaşılır.
 *
 * Şu an veriler Room'daki places ve visits tablolarından gelir. İleride Overpass'tan
 * gelen yerler de bu sınıf üzerinden kaydedilecek.
 * */

class PlaceRepository(
    private val placeDao: PlaceDao,
    private val visitDao: VisitDao
) {
    fun observePlaces(): Flow<List<PlaceEntity>> = placeDao.observeAll()

    fun observeVisitedPlaceIds(): Flow<Set<Long>> =
        visitDao.observeVisitedPlaces().map { list -> list.map { it.place.id }.toSet() }

    // Geçici test verisi: Overpass gelince kaldırılacak.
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
}

