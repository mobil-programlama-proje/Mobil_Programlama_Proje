package com.example.mobil_programlama_proje.ui.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.algorithm.DistanceCalculator
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.repository.ContentRepository
import com.example.mobil_programlama_proje.data.repository.PlaceRepository
import com.example.mobil_programlama_proje.data.repository.VocabRepository
import com.example.mobil_programlama_proje.platform.LocationClient
import com.example.mobil_programlama_proje.platform.TtsPlayer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Ders ekranının durumunu üretir: yerin kategorisine göre kelime ve cümleleri getirir,
 * defterdeki kelimeleri işaretler, sesli okuma ve deftere ekleme olaylarını yönetir,
 * kullanıcı yerin 100 m içindeyse ziyaret kaydı atar.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModel(
    savedStateHandle: SavedStateHandle,
    private val placeRepository: PlaceRepository,
    private val contentRepository: ContentRepository,
    private val vocabRepository: VocabRepository,
    private val locationClient: LocationClient,
    private val ttsPlayer: TtsPlayer
) : ViewModel() {

    private val placeId: Long = checkNotNull(savedStateHandle["placeId"])

    private val distanceMeters = MutableStateFlow<Int?>(null)
    private val speechAvailable = MutableStateFlow(true)

    private val _addedEvents = MutableSharedFlow<String>()
    /** Deftere eklenen kelime (ekran "Deftere eklendi" mesajı göstermek için dinler). */
    val addedEvents: SharedFlow<String> = _addedEvents

    val uiState: StateFlow<LessonUiState> = flow {
        contentRepository.seedIfEmpty()
        emit(placeRepository.getPlace(placeId))
    }.flatMapLatest { place ->
        if (place == null) {
            flowOf(LessonUiState(isLoading = false))
        } else {
            combine(
                contentRepository.observeDailyByCategory(place.category),
                vocabRepository.observeEnglishForPlace(placeId),
                distanceMeters,
                speechAvailable
            ) { items, notebookWords, distance, speechOk ->
                fun toUi(item: com.example.mobil_programlama_proje.data.local.entity.ContentItemEntity) =
                    LessonItemUi(
                        id = item.id,
                        english = item.english,
                        turkish = item.turkish,
                        isInNotebook = item.english.lowercase() in notebookWords
                    )
                LessonUiState(
                    placeName = place.name,
                    category = place.category,
                    distanceMeters = distance,
                    lat = place.lat,
                    lon = place.lon,
                    words = items.filter { it.type == ContentType.WORD }.map(::toUi),
                    phrases = items.filter { it.type == ContentType.PHRASE }.map(::toUi),
                    isLoading = false,
                    isSpeechAvailable = speechOk
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LessonUiState(isLoading = true)
    )

    init {
        // Ses motoru hazır olunca ulaşılabilirliği kontrol et
        viewModelScope.launch {
            delay(SPEECH_CHECK_DELAY_MS)
            speechAvailable.value = ttsPlayer.isAvailable
        }
        // Mesafeyi hesapla, yerin 100 m içindeyse ziyaret kaydı at
        viewModelScope.launch {
            val place = placeRepository.getPlace(placeId) ?: return@launch
            if (!locationClient.hasPermission()) return@launch
            val location = locationClient.getCurrentLocation() ?: return@launch
            val distance = DistanceCalculator.distanceMeters(
                location.lat, location.lon, place.lat, place.lon
            )
            distanceMeters.value = distance
            if (distance <= VISIT_RADIUS_METERS) {
                placeRepository.recordVisitIfNeeded(placeId)
            }
        }
    }

    fun onSpeak(text: String) {
        if (!ttsPlayer.isAvailable) {
            speechAvailable.value = false
            return
        }
        ttsPlayer.speak(text)
    }

    fun onAddToNotebook(item: LessonItemUi) {
        viewModelScope.launch {
            val added = vocabRepository.addFromLesson(item.english, item.turkish, placeId)
            if (added) _addedEvents.emit(item.english)
        }
    }

    override fun onCleared() {
        ttsPlayer.shutdown()
        super.onCleared()
    }

    companion object {
        private const val VISIT_RADIUS_METERS = 100
        private const val SPEECH_CHECK_DELAY_MS = 1_500L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                LessonViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    placeRepository = app.container.placeRepository,
                    contentRepository = app.container.contentRepository,
                    vocabRepository = app.container.vocabRepository,
                    locationClient = app.container.locationClient,
                    ttsPlayer = TtsPlayer(app)
                )
            }
        }
    }
}