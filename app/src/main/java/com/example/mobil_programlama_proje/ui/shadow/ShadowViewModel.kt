package com.example.mobil_programlama_proje.ui.shadow

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.algorithm.PronunciationScorer
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.repository.ContentRepository
import com.example.mobil_programlama_proje.data.repository.PlaceRepository
import com.example.mobil_programlama_proje.data.repository.ShadowRepository
import com.example.mobil_programlama_proje.platform.SpeechListener
import com.example.mobil_programlama_proje.platform.TtsPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Gölge çalışması: yerin 5 kalıp cümlesini sırayla dinletir, söyleneni puanlar, denemeyi kaydeder. */
class ShadowViewModel(
    savedStateHandle: SavedStateHandle,
    private val placeRepository: PlaceRepository,
    private val contentRepository: ContentRepository,
    private val shadowRepository: ShadowRepository,
    private val speechListener: SpeechListener,
    private val ttsPlayer: TtsPlayer
) : ViewModel() {

    private val placeId: Long = checkNotNull(savedStateHandle["placeId"])

    private data class Sentence(val english: String, val turkish: String)
    private var sentences: List<Sentence> = emptyList()

    private val _uiState = MutableStateFlow(ShadowUiState())
    val uiState: StateFlow<ShadowUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            contentRepository.seedIfEmpty()
            val place = placeRepository.getPlace(placeId)
            if (place == null) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }
            sentences = contentRepository.observeDailyByCategory(place.category).first()
                .filter { it.type == ContentType.PHRASE }
                .map { Sentence(it.english, it.turkish) }
            _uiState.update {
                it.copy(
                    placeName = place.name,
                    sentenceCount = sentences.size,
                    isRecognitionAvailable = speechListener.isAvailable,
                    isLoading = false
                )
            }
            showSentence(0)
        }
        // Ses motoru açılırken kısa süre hazır olmaz; hazır olunca durumu bir kez kontrol et
        viewModelScope.launch {
            delay(SPEECH_CHECK_DELAY_MS)
            _uiState.update { it.copy(isSpeechAvailable = ttsPlayer.isAvailable) }
        }
    }

    private fun showSentence(index: Int) {
        val sentence = sentences.getOrNull(index) ?: return
        _uiState.update {
            it.copy(
                sentenceIndex = index,
                targetEnglish = sentence.english,
                targetTurkish = sentence.turkish,
                listenState = ListenState.IDLE,
                result = null,
                error = null
            )
        }
    }

    /** Dinle butonu: hedef cümleyi sesli okur. */
    fun onListenClick() {
        // Motor henüz hazır değilse hiçbir şey yapma; butonu kapatma kararını yukarıdaki kontrol verir
        if (!ttsPlayer.isAvailable) return
        ttsPlayer.speak(_uiState.value.targetEnglish)
    }

    /** Mikrofon butonu: dinliyorsa durdurur, değilse başlatır. */
    fun onMicClick() {
        if (_uiState.value.listenState == ListenState.LISTENING) {
            speechListener.stop()
            _uiState.update { it.copy(listenState = ListenState.IDLE) }
            return
        }
        _uiState.update { it.copy(error = null, result = null, needsMicPermission = false) }
        speechListener.start(
            onListening = { _uiState.update { it.copy(listenState = ListenState.LISTENING) } },
            onSpeechEnd = { _uiState.update { it.copy(listenState = ListenState.PROCESSING) } },
            onResults = { candidates -> handleResults(candidates) },
            onError = { error ->
                _uiState.update { it.copy(listenState = ListenState.IDLE, error = error) }
            }
        )
    }

    private fun handleResults(candidates: List<String>) {
        val target = _uiState.value.targetEnglish
        val best = PronunciationScorer.bestScore(target, candidates)
        _uiState.update {
            it.copy(
                listenState = ListenState.IDLE,
                result = ShadowResultUi(
                    score = best.score,
                    heardText = best.spoken,
                    words = best.words.map { word -> WordMatchUi(word.word, word.matched) }
                )
            )
        }
        viewModelScope.launch {
            shadowRepository.saveAttempt(sentence = target, placeId = placeId, score = best.score)
        }
    }

    fun onRetry() {
        _uiState.update { it.copy(result = null, error = null, listenState = ListenState.IDLE) }
    }

    fun onNextSentence() {
        speechListener.stop()
        showSentence(_uiState.value.sentenceIndex + 1)
    }

    /** Mikrofon izni sonucu (ekran izin penceresinden döner). */
    fun onMicPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(needsMicPermission = !granted) }
    }

    fun onMicPermissionNeeded() {
        _uiState.update { it.copy(needsMicPermission = true) }
    }

    override fun onCleared() {
        speechListener.stop()
        ttsPlayer.shutdown()
        super.onCleared()
    }

    companion object {
        private const val SPEECH_CHECK_DELAY_MS = 1_500L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                ShadowViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    placeRepository = app.container.placeRepository,
                    contentRepository = app.container.contentRepository,
                    shadowRepository = app.container.shadowRepository,
                    speechListener = SpeechListener(app),
                    ttsPlayer = TtsPlayer(app)
                )
            }
        }
    }
}