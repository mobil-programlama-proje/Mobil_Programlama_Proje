package com.example.mobil_programlama_proje.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.algorithm.DistanceCalculator
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.repository.PlaceRepository
import com.example.mobil_programlama_proje.platform.LocationClient
import com.example.mobil_programlama_proje.platform.UserLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Keşfet ekranının durumunu üretir: yerleri, ziyaret bilgisini ve kullanıcının konumunu
 * birleştirir; mesafeyi hesaplar, listeyi yakından uzağa sıralar, seçili kategoriye göre süzer.
 */
class ExploreViewModel(
    private val placeRepository: PlaceRepository,
    private val locationClient: LocationClient
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Category?>(null)
    private val userLocation = MutableStateFlow<UserLocation?>(null)
    private val needsLocationPermission = MutableStateFlow(false)

    val uiState: StateFlow<ExploreUiState> = combine(
        placeRepository.observePlaces(),
        placeRepository.observeVisitedPlaceIds(),
        selectedCategory,
        userLocation,
        needsLocationPermission
    ) { places, visitedIds, category, location, needsPermission ->
        val sortedPlaces = places
            .map { place -> place.toUi(location, visitedIds) }
            .sortedWith(compareBy(nullsLast<Int>()) { it.distanceMeters })
        ExploreUiState(
            herePlace = sortedPlaces.firstOrNull { place ->
                place.distanceMeters != null && place.distanceMeters <= HERE_RADIUS_METERS
            },
            selectedCategory = category,
            places = if (category == null) sortedPlaces else sortedPlaces.filter { it.category == category },
            isLoading = false,
            needsLocationPermission = needsPermission
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(isLoading = true)
    )

    init {
        viewModelScope.launch { placeRepository.insertSampleDataIfEmpty() }
        loadLocation()
    }

    fun onCategorySelected(category: Category?) {
        selectedCategory.value = category
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) loadLocation() else needsLocationPermission.value = true
    }

    fun onRefresh() {
        loadLocation()
        // Overpass adımında yerler de yeniden çekilecek
    }

    private fun loadLocation() {
        if (!locationClient.hasPermission()) {
            needsLocationPermission.value = true
            return
        }
        needsLocationPermission.value = false
        viewModelScope.launch { userLocation.value = locationClient.getCurrentLocation() }
    }

    companion object {
        private const val HERE_RADIUS_METERS = 100

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                ExploreViewModel(app.container.placeRepository, app.container.locationClient)
            }
        }
    }
}

/** Veritabanı satırını ekranın istediği biçime çevirir; konum varsa mesafeyi hesaplar. */
private fun PlaceEntity.toUi(location: UserLocation?, visitedIds: Set<Long>) = PlaceUi(
    id = id,
    name = name,
    category = category,
    distanceMeters = location?.let { DistanceCalculator.distanceMeters(it.lat, it.lon, lat, lon) },
    isVisited = id in visitedIds
)