package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.data.local.dao.ShadowAttemptDao
import com.example.mobil_programlama_proje.data.local.entity.ShadowAttemptEntity

/** Gölge çalışması denemelerinin kaydı. */
class ShadowRepository(private val shadowAttemptDao: ShadowAttemptDao) {

    suspend fun saveAttempt(sentence: String, placeId: Long?, score: Int) {
        shadowAttemptDao.insert(
            ShadowAttemptEntity(sentence = sentence, placeId = placeId, score = score)
        )
    }
}