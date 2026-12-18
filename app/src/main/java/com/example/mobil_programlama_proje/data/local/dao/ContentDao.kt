package com.example.mobil_programlama_proje.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentItemEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.Transaction
@Dao
interface ContentDao {

    @Query("SELECT * FROM content_items WHERE category = :category ORDER BY type, id")
    fun observeByCategory(category: Category): Flow<List<ContentItemEntity>>

    @Insert
    suspend fun insertAll(items: List<ContentItemEntity>)

    @Query("SELECT COUNT(*) FROM content_items")
    suspend fun count(): Int

    @Query("DELETE FROM content_items")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<ContentItemEntity>) {
        deleteAll()
        insertAll(items)
    }
}