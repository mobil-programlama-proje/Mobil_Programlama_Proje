package com.example.mobil_programlama_proje.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.repository.PlaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Keşfet ekranının durumunu üretir: yerleri ve ziyaret bilgisini Repository'den alır,
 * seçili kategoriye göre süzer ve ExploreUiState olarak ekrana verir.
 * */

class ExploreViewModel(
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Category?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        placeRepository.observePlaces(),
        placeRepository.observeVisitedPlaceIds(),
        selectedCategory
    ) { places, visitedIds, category ->
        val filtered = if (category == null) places else places.filter { it.category == category }
        ExploreUiState(
            selectedCategory = category,
            places = filtered.map { place ->
                PlaceUi(
                    id = place.id,
                    name = place.name,
                    category = place.category,
                    distanceMeters = null,           // konum adımında hesaplanacak
                    isVisited = place.id in visitedIds
                )
            },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(isLoading = true)
    )

    init {
        viewModelScope.launch { placeRepository.insertSampleDataIfEmpty() }
    }

    fun onCategorySelected(category: Category?) {
        selectedCategory.value = category
    }

    fun onRefresh() {
        // Overpass adımında doldurulacak
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                ExploreViewModel(app.container.placeRepository)
            }
        }
    }
}
