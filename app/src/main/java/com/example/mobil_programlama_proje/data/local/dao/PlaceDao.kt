package com.example.mobil_programlama_proje.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    @Query("SELECT * FROM places ORDER BY name")
    fun observeAll(): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE id = :id")
    fun observeById(id: Long): Flow<PlaceEntity?>

    @Query("SELECT * FROM places WHERE id = :id")
    suspend fun getById(id: Long): PlaceEntity?

    @Query("SELECT * FROM places WHERE isCustom = 1")
    suspend fun getCustomPlaces(): List<PlaceEntity>

    // Geçici test yerleri: OSM numarası olmayan ve kullanıcının eklemediği yerler
    @Query("DELETE FROM places WHERE osmId IS NULL AND isCustom = 0")
    suspend fun deleteSamplePlaces()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(places: List<PlaceEntity>)

    @Insert
    suspend fun insert(place: PlaceEntity): Long

    @Update
    suspend fun update(place: PlaceEntity)

    @Delete
    suspend fun delete(place: PlaceEntity)

    @Query("SELECT * FROM places WHERE osmId = :osmId LIMIT 1")
    suspend fun getByOsmId(osmId: Long): PlaceEntity?

    @Query("SELECT * FROM places WHERE osmId IS NULL AND name = :name LIMIT 1")
    suspend fun getByNameWithoutOsm(name: String): PlaceEntity?
}