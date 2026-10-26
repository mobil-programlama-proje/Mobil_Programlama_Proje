package com.example.mobil_programlama_proje.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vocab_entries",
    foreignKeys = [
        ForeignKey(
            entity = PlaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["placeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["placeId"]), Index(value = ["nextReviewAt"])]
)
data class VocabEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val english: String,
    val turkish: String,
    val note: String? = null,
    val placeId: Long?,
    val source: VocabSource,
    val box: Int = 1,
    val nextReviewAt: Long,
    val createdAt: Long = System.currentTimeMillis()
)