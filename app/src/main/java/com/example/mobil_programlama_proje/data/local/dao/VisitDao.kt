package com.example.mobil_programlama_proje.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.VisitEntity
import kotlinx.coroutines.flow.Flow

data class VisitedPlace(
    @Embedded val place: PlaceEntity,
    val firstVisitAt: Long
)

@Dao
interface VisitDao {

    @Insert
    suspend fun insert(visit: VisitEntity): Long

    @Query("SELECT MAX(visitedAt) FROM visits WHERE placeId = :placeId")
    suspend fun lastVisitAt(placeId: Long): Long?

    @Query("SELECT COUNT(DISTINCT placeId) FROM visits")
    fun observeVisitedPlaceCount(): Flow<Int>

    @Query(
        """
        SELECT places.*, MIN(visits.visitedAt) AS firstVisitAt
        FROM visits
        INNER JOIN places ON places.id = visits.placeId
        GROUP BY places.id
        ORDER BY firstVisitAt DESC
        """
    )
    fun observeVisitedPlaces(): Flow<List<VisitedPlace>>

    @Query("DELETE FROM visits")
    suspend fun deleteAll()
}