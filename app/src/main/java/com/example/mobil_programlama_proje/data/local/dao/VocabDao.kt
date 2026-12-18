package com.example.mobil_programlama_proje.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity
import kotlinx.coroutines.flow.Flow

data class VocabWithPlace(
    @Embedded val entry: VocabEntryEntity,
    val placeName: String?
)

/** Bir yerde deftere eklenmiş kelime sayısı. Pasaport damgaları için. */
data class PlaceWordCount(
    val placeId: Long,
    val wordCount: Int
)

@Dao
interface VocabDao {

    @Query(
        """
        SELECT vocab_entries.*, places.name AS placeName
        FROM vocab_entries
        LEFT JOIN places ON places.id = vocab_entries.placeId
        ORDER BY vocab_entries.createdAt DESC
        """
    )
    fun observeAllWithPlace(): Flow<List<VocabWithPlace>>

    @Query(
        """
        SELECT vocab_entries.*, places.name AS placeName
        FROM vocab_entries
        LEFT JOIN places ON places.id = vocab_entries.placeId
        WHERE english LIKE '%' || :query || '%' OR turkish LIKE '%' || :query || '%'
        ORDER BY vocab_entries.createdAt DESC
        """
    )
    fun search(query: String): Flow<List<VocabWithPlace>>

    @Query(
        """
        SELECT vocab_entries.*, places.name AS placeName
        FROM vocab_entries
        LEFT JOIN places ON places.id = vocab_entries.placeId
        WHERE vocab_entries.placeId = :placeId
        ORDER BY vocab_entries.createdAt DESC
        """
    )
    fun observeByPlace(placeId: Long): Flow<List<VocabWithPlace>>

    @Query(
        """
        SELECT vocab_entries.*, places.name AS placeName
        FROM vocab_entries
        LEFT JOIN places ON places.id = vocab_entries.placeId
        WHERE nextReviewAt <= :now
        ORDER BY nextReviewAt
        LIMIT :limit
        """
    )
    suspend fun getDue(now: Long, limit: Int): List<VocabWithPlace>

    @Query("SELECT COUNT(*) FROM vocab_entries WHERE nextReviewAt <= :now")
    fun observeDueCount(now: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocab_entries WHERE nextReviewAt <= :now")
    suspend fun countDue(now: Long): Int

    @Query("SELECT COUNT(*) FROM vocab_entries")
    fun observeCount(): Flow<Int>

    @Query("SELECT english FROM vocab_entries WHERE placeId = :placeId")
    fun observeEnglishForPlace(placeId: Long): Flow<List<String>>

    @Insert
    suspend fun insert(entry: VocabEntryEntity): Long

    @Update
    suspend fun update(entry: VocabEntryEntity)

    @Delete
    suspend fun delete(entry: VocabEntryEntity)


    // ---------- Defterim (E5) ----------

    /** Defterde kelimesi olan yerler, ada göre sıralı. Yer filtresi menüsü için. */
    @Query(
        """
        SELECT DISTINCT places.* FROM places
        INNER JOIN vocab_entries ON vocab_entries.placeId = places.id
        ORDER BY places.name
        """
    )
    fun observePlacesWithVocab(): Flow<List<PlaceEntity>>

    /** Defterde aynı İngilizce kelime var mı? Elle eklemede tekrarı önlemek için. */
    @Query("SELECT COUNT(*) FROM vocab_entries WHERE LOWER(english) = LOWER(:english)")
    suspend fun countByEnglish(english: String): Int

    /** Tek bir kaydı getirir. Düzenleme ve silme için. */
    @Query("SELECT * FROM vocab_entries WHERE id = :id")
    suspend fun getById(id: Long): VocabEntryEntity?
    // ---------- Pasaport (E8) ----------

    /** Her yer için defterdeki kelime sayısı. Yeri olmayan (elle eklenen) kelimeler sayılmaz. */
    @Query(
        """
        SELECT placeId, COUNT(*) AS wordCount
        FROM vocab_entries
        WHERE placeId IS NOT NULL
        GROUP BY placeId
        """
    )
    fun observeWordCountsByPlace(): Flow<List<PlaceWordCount>>

    @Query("DELETE FROM vocab_entries")
    suspend fun deleteAll()
}