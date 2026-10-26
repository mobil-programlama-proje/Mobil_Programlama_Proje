package com.example.mobil_programlama_proje.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shadow_attempts",
    foreignKeys = [
        ForeignKey(
            entity = PlaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["placeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["placeId"])]
)
data class ShadowAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sentence: String,
    val placeId: Long?,
    val score: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)