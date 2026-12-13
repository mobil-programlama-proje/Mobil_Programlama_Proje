package com.example.mobil_programlama_proje.data.repository


import com.example.mobil_programlama_proje.data.local.dao.VocabDao
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Kelime defterinin erişim noktası. Ders ekranı kelimeyi buradan deftere ekler
 * ve hangi kelimelerin zaten defterde olduğunu buradan öğrenir.
 */
class VocabRepository(
    private val vocabDao: VocabDao
) {

    /** Bir yerde deftere eklenmiş İngilizce kelimeler (küçük harfe çevrilmiş). Ders ekranındaki ✓ için. */
    fun observeEnglishForPlace(placeId: Long): Flow<Set<String>> =
        vocabDao.observeEnglishForPlace(placeId)
            .map { list -> list.map { it.lowercase() }.toSet() }

    /**
     * Dersten bir kelimeyi deftere ekler. Leitner kuralı: yeni kelime 1. kutuya girer,
     * tekrar tarihi ertesi gündür. Aynı yerde aynı kelime zaten varsa tekrar eklemez.
     * Eklendiyse true döner.
     */
    suspend fun addFromLesson(
        english: String,
        turkish: String,
        placeId: Long?
    ): Boolean {
        if (placeId != null) {
            val alreadyAdded = vocabDao.observeEnglishForPlace(placeId).first()
                .any { it.equals(english, ignoreCase = true) }
            if (alreadyAdded) return false
        }
        vocabDao.insert(
            VocabEntryEntity(
                english = english,
                turkish = turkish,
                placeId = placeId,
                source = VocabSource.LESSON,
                box = 1,
                nextReviewAt = System.currentTimeMillis() + ONE_DAY_MS
            )
        )
        return true
    }

    companion object {
        private const val ONE_DAY_MS = 24 * 60 * 60 * 1000L
    }
}