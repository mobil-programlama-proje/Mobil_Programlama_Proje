package com.example.mobil_programlama_proje.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mobil_programlama_proje.data.local.entity.ShadowAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShadowAttemptDao {

    @Insert
    suspend fun insert(attempt: ShadowAttemptEntity): Long

    @Query("SELECT * FROM shadow_attempts ORDER BY attemptedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ShadowAttemptEntity>>

    @Query("DELETE FROM shadow_attempts")
    suspend fun deleteAll()
}