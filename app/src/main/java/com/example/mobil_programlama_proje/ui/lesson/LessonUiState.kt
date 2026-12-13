package com.example.mobil_programlama_proje.ui.lesson

import com.example.mobil_programlama_proje.data.local.entity.Category

/** Ders ekranının o an göstereceği her şey. Ön yüz ve arka taraf arasındaki ortak sözleşme. */
data class LessonUiState(
    val placeName: String = "",
    val category: Category? = null,
    val distanceMeters: Int? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val words: List<LessonItemUi> = emptyList(),
    val phrases: List<LessonItemUi> = emptyList(),
    val isLoading: Boolean = true,
    val isSpeechAvailable: Boolean = true
)

/** Ders listesindeki tek bir kelime ya da kalıp cümle. */
data class LessonItemUi(
    val id: Long,
    val english: String,
    val turkish: String,
    val isInNotebook: Boolean
)