package com.example.mobil_programlama_proje.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "places",
    indices = [Index(value = ["osmId"], unique = true)]
)
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val osmId: Long? = null,
    val name: String,
    val category: Category,
    val lat: Double,
    val lon: Double,
    val isCustom: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis()
)