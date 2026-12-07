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
import com.example.mobil_programlama_proje.data.repository.RefreshResult
import com.example.mobil_programlama_proje.platform.LocationClient
import com.example.mobil_programlama_proje.platform.UserLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ekranın durum bayrakları; combine en fazla 5 kaynak aldığı için tek kutuda tutuluyor. */
private data class ScreenFlags(
    val needsLocationPermission: Boolean = false,
    val isOffline: Boolean = false,
    val refreshFailed: Boolean = false
)

/**
 * Keşfet ekranının durumunu üretir: yerleri, ziyaret bilgisini ve kullanıcının konumunu
 * birleştirir; mesafeyi hesaplar, listeyi yakından uzağa sıralar, seçili kategoriye göre süzer.
 * Konum gelince Repository'den çevredeki yerlerin güncellenmesini ister.
 */
class ExploreViewModel(
    private val placeRepository: PlaceRepository,
    private val locationClient: LocationClient
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Category?>(null)
    private val userLocation = MutableStateFlow<UserLocation?>(null)
    private val flags = MutableStateFlow(ScreenFlags())

    val uiState: StateFlow<ExploreUiState> = combine(
        placeRepository.observePlaces(),
        placeRepository.observeVisitedPlaceIds(),
        selectedCategory,
        userLocation,
        flags
    ) { places, visitedIds, category, location, screenFlags ->
        val sortedPlaces = places
            .map { place -> place.toUi(location, visitedIds) }
            .filter { place ->
                place.distanceMeters == null || place.distanceMeters <= NEARBY_RADIUS_METERS
            }
            .sortedWith(compareBy(nullsLast<Int>()) { it.distanceMeters })
        ExploreUiState(
            herePlace = sortedPlaces.firstOrNull { place ->
                place.distanceMeters != null && place.distanceMeters <= HERE_RADIUS_METERS
            },
            selectedCategory = category,
            places = if (category == null) sortedPlaces else sortedPlaces.filter { it.category == category },
            isLoading = false,
            needsLocationPermission = screenFlags.needsLocationPermission,
            isOffline = screenFlags.isOffline,
            refreshFailed = screenFlags.refreshFailed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            placeRepository.insertSampleDataIfEmpty() // önce yedek liste, sonra konum ve yenileme
            loadLocation(forceRefresh = false)
        }
    }

    fun onCategorySelected(category: Category?) {
        selectedCategory.value = category
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            loadLocation(forceRefresh = false)
        } else {
            flags.update { it.copy(needsLocationPermission = true) }
        }
    }

    fun onRefresh() {
        loadLocation(forceRefresh = true)
    }

    private fun loadLocation(forceRefresh: Boolean) {
        if (!locationClient.hasPermission()) {
            flags.update { it.copy(needsLocationPermission = true) }
            return
        }
        flags.update {
            it.copy(
                needsLocationPermission = false,
                isOffline = false,
                refreshFailed = false
            )
        }
        viewModelScope.launch {
            val location = locationClient.getCurrentLocation() ?: return@launch
            userLocation.value = location
            val result = placeRepository.refreshNearby(location.lat, location.lon, forceRefresh)
            flags.update {
                it.copy(
                    isOffline = result == RefreshResult.OFFLINE,
                    refreshFailed = result == RefreshResult.FAILED
                )
            }
        }
    }

    companion object {
        private const val HERE_RADIUS_METERS = 100
        private const val NEARBY_RADIUS_METERS = 1500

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