package com.example.mobil_programlama_proje.ui.passport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.data.repository.PassportRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Pasaport ekranı: ziyaret edilen yerleri damga olarak, yanında o yerde öğrenilen kelime sayısıyla verir.
 * Ekranda olay fonksiyonu yok; damgaya dokunma ve "Yeni bir yer keşfet" gezinme katmanında yapılır.
 */
class PassportViewModel(
    repository: PassportRepository
) : ViewModel() {

    val uiState: StateFlow<PassportUiState> = combine(
        repository.observeVisitedPlaces(),
        repository.observeWordCountsByPlace(),
        repository.observeTotalWordCount()
    ) { visited, wordCounts, totalWords ->
        // Sözleşme: ilk ziyaret tarihine göre eskiden yeniye
        val stamps = visited
            .sortedBy { it.firstVisitAt }
            .map { item ->
                StampUi(
                    placeId = item.place.id,
                    placeName = item.place.name,
                    category = item.place.category,
                    firstVisitAt = item.firstVisitAt,
                    wordCount = wordCounts[item.place.id] ?: 0
                )
            }
        PassportUiState(
            visitedCount = stamps.size,
            wordCount = totalWords,
            stamps = stamps,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PassportUiState()
    )

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                PassportViewModel(repository = app.container.passportRepository)
            }
        }
    }
}