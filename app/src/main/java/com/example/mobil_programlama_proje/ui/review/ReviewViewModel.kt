package com.example.mobil_programlama_proje.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.algorithm.LeitnerScheduler
import com.example.mobil_programlama_proje.data.local.dao.VocabWithPlace
import com.example.mobil_programlama_proje.data.repository.VocabRepository
import com.example.mobil_programlama_proje.platform.TtsPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Tekrar ekranı: tekrar zamanı gelmiş kelimeleri sırayla sorar.
 * Bildim → kutu +1, Bilemedim → kutu 1; yeni tekrar tarihi Leitner aralıklarıyla hesaplanır.
 */
class ReviewViewModel(
    private val vocabRepository: VocabRepository,
    private val ttsPlayer: TtsPlayer
) : ViewModel() {

    /** Oturum başında alınan kartlar. Oturum boyunca değişmez, böylece sıra kaymaz. */
    private var cards: List<ReviewCardUi> = emptyList()

    /** Butona art arda iki kez basılırsa aynı kart iki kez kaydedilmesin. */
    private var isSaving = false

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            cards = vocabRepository
                .getDueCards(now = System.currentTimeMillis(), limit = MAX_CARDS)
                .map { it.toCard() }
            _uiState.update { it.copy(total = cards.size, isLoading = false) }
            showCard(0)
        }
        // Ses motoru açılırken kısa süre hazır olmaz; hazır olunca durumu bir kez kontrol et
        viewModelScope.launch {
            delay(SPEECH_CHECK_DELAY_MS)
            _uiState.update { it.copy(isSpeechAvailable = ttsPlayer.isAvailable) }
        }
    }

    private fun showCard(index: Int) {
        val card = cards.getOrNull(index)
        _uiState.update {
            if (card == null) {
                // Kart kalmadı: en az bir kart çalışıldıysa özet ekranı
                it.copy(
                    position = index,
                    card = null,
                    isAnswerShown = false,
                    knownOutcome = null,
                    unknownOutcome = null,
                    isFinished = cards.isNotEmpty()
                )
            } else {
                it.copy(
                    position = index,
                    card = card,
                    isAnswerShown = false,
                    knownOutcome = outcomeFor(card.box, known = true),
                    unknownOutcome = outcomeFor(card.box, known = false)
                )
            }
        }
    }

    /** Butona basılırsa kelimenin gideceği kutu ve kaç gün sonra tekrar edileceği. */
    private fun outcomeFor(box: Int, known: Boolean): ReviewOutcomeUi {
        val newBox = LeitnerScheduler.nextBox(box, known)
        return ReviewOutcomeUi(box = newBox, days = LeitnerScheduler.intervalDays(newBox))
    }

    fun onSpeak() {
        val card = _uiState.value.card ?: return
        if (ttsPlayer.isAvailable) ttsPlayer.speak(card.english)
    }

    fun onShowAnswer() {
        _uiState.update { it.copy(isAnswerShown = true) }
    }

    fun onKnown() = answer(known = true)

    fun onUnknown() = answer(known = false)

    private fun answer(known: Boolean) {
        val state = _uiState.value
        val card = state.card ?: return
        if (!state.isAnswerShown || isSaving) return
        isSaving = true
        viewModelScope.launch {
            vocabRepository.applyReview(card.id, known)
            if (known) _uiState.update { it.copy(knownCount = it.knownCount + 1) }
            showCard(state.position + 1)
            isSaving = false
        }
    }

    override fun onCleared() {
        ttsPlayer.shutdown()
        super.onCleared()
    }

    companion object {
        /** Bir oturumda en fazla kaç kart sorulur (tasarım notu: en fazla 20). */
        const val MAX_CARDS = 20
        private const val SPEECH_CHECK_DELAY_MS = 1_500L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                ReviewViewModel(
                    vocabRepository = app.container.vocabRepository,
                    ttsPlayer = TtsPlayer(app)
                )
            }
        }
    }
}

/** Veritabanı kaydını tekrar kartına çevirir. */
private fun VocabWithPlace.toCard() = ReviewCardUi(
    id = entry.id,
    english = entry.english,
    turkish = entry.turkish,
    note = entry.note,
    placeName = placeName,
    box = entry.box
)