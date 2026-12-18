package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.data.local.dao.VisitDao
import com.example.mobil_programlama_proje.data.local.dao.VisitedPlace
import com.example.mobil_programlama_proje.data.local.dao.VocabDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Pasaport ekranının veri kaynağı: ziyaret edilen yerler, yer başına kelime sayısı
 * ve defterdeki toplam kelime sayısı.
 */
class PassportRepository(
    private val visitDao: VisitDao,
    private val vocabDao: VocabDao
) {

    /** Ziyaret edilmiş yerler, ilk ziyaret tarihiyle. Sıralamayı ViewModel yapar. */
    fun observeVisitedPlaces(): Flow<List<VisitedPlace>> = visitDao.observeVisitedPlaces()

    /** Yer numarası → o yerde deftere eklenen kelime sayısı. Hiç kelimesi olmayan yer listede olmaz. */
    fun observeWordCountsByPlace(): Flow<Map<Long, Int>> =
        vocabDao.observeWordCountsByPlace()
            .map { list -> list.associate { it.placeId to it.wordCount } }

    /** Defterdeki toplam kelime sayısı ("24 öğrenilen kelime"). */
    fun observeTotalWordCount(): Flow<Int> = vocabDao.observeCount()
}