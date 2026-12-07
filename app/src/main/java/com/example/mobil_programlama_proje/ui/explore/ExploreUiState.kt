package com.example.mobil_programlama_proje.ui.explore

import com.example.mobil_programlama_proje.data.local.entity.Category

data class ExploreUiState(
    val areaLabel: String? = null,
    val herePlace: PlaceUi? = null,
    val selectedCategory: Category? = null,
    val places: List<PlaceUi> = emptyList(),
    val isLoading: Boolean = false,
    val needsLocationPermission: Boolean = false,
    val isOffline: Boolean = false,
    val refreshFailed: Boolean = false,
    val errorMessage: String? = null,
)

data class PlaceUi(
    val id: Long,
    val name: String,
    val category: Category,
    val distanceMeters: Int?,
    val isVisited: Boolean
)