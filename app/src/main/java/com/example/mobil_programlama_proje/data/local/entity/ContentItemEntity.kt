package com.example.mobil_programlama_proje.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "content_items",
    indices = [Index(value = ["category"])]
)
data class ContentItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: Category,
    val type: ContentType,
    val english: String,
    val turkish: String
)