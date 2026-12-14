package com.example.mobil_programlama_proje.ui.notebook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.algorithm.NotebookFilter
import com.example.mobil_programlama_proje.data.local.dao.VocabWithPlace
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity
import com.example.mobil_programlama_proje.data.repository.VocabRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Defterim ekranının durumunu üretir: defterdeki kelimeleri arama ve yer filtresine göre süzer,
 * elle ekleme, düzenleme, silme ve silmeyi geri alma olaylarını yönetir.
 */
class NotebookViewModel(
    private val vocabRepository: VocabRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    /** Arama kutusunun metni. Yazarken gecikme olmasın diye ayrıca da açılıyor. */
    val query: StateFlow<String> = _query

    private val placeFilter = MutableStateFlow<PlaceFilterUi?>(null)
    private val expandedEntryId = MutableStateFlow<Long?>(null)

    private val _deletedEvents = MutableSharedFlow<String>()
    /** Silinen kelime. Ekran "Geri al" şeridini göstermek için dinler. */
    val deletedEvents: SharedFlow<String> = _deletedEvents

    private val _alreadyExistsEvents = MutableSharedFlow<String>()
    /** Elle eklenmek istenen kelime defterde zaten varsa yayınlanır. */
    val alreadyExistsEvents: SharedFlow<String> = _alreadyExistsEvents

    /** Son silinen kayıt. "Geri al"a basılırsa aynen geri konur. */
    private var lastDeleted: VocabEntryEntity? = null

    /** Kullanıcının seçimleri tek pakette (combine en fazla 5 akış alabildiği için). */
    private data class Selections(
        val query: String,
        val place: PlaceFilterUi?,
        val expandedId: Long?
    )

    private val selections = combine(_query, placeFilter, expandedEntryId) { q, p, e ->
        Selections(q, p, e)
    }

    val uiState: StateFlow<NotebookUiState> = combine(
        vocabRepository.observeNotebook(),
        vocabRepository.observeCount(),
        vocabRepository.observeDueCount(),
        vocabRepository.observePlacesWithVocab(),
        selections
    ) { notebook, total, due, places, s ->
        val options = places.map { PlaceFilterUi(placeId = it.id, name = it.name) }
        // Seçili yerin bütün kelimeleri silindiyse filtre kendiliğinden "Tümü"ye döner
        val activePlace = s.place?.takeIf { selected -> options.any { it.placeId == selected.placeId } }

        NotebookUiState(
            totalCount = total,
            dueCount = due,
            query = s.query,
            placeFilter = activePlace,
            placeOptions = options,
            entries = notebook
                .filter { NotebookFilter.matchesPlace(it.entry.placeId, activePlace?.placeId) }
                .filter { NotebookFilter.matchesQuery(it.entry.english, it.entry.turkish, s.query) }
                .map { it.toUi() },
            expandedEntryId = s.expandedId,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotebookUiState(isLoading = true)
    )

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun onPlaceFilterSelected(filter: PlaceFilterUi?) {
        placeFilter.value = filter
    }

    /** Aynı karta tekrar dokununca Düzenle/Sil kapanır. */
    fun onEntryClick(id: Long) {
        expandedEntryId.update { current -> if (current == id) null else id }
    }

    fun onAddWord(english: String, turkish: String, note: String?) {
        viewModelScope.launch {
            val added = vocabRepository.addManual(english, turkish, note)
            if (!added && english.isNotBlank()) _alreadyExistsEvents.emit(english.trim())
        }
    }

    fun onEditWord(id: Long, english: String, turkish: String, note: String?) {
        viewModelScope.launch {
            vocabRepository.editEntry(id, english, turkish, note)
            expandedEntryId.value = null
        }
    }

    fun onDeleteWord(id: Long) {
        viewModelScope.launch {
            val removed = vocabRepository.deleteEntry(id) ?: return@launch
            lastDeleted = removed
            expandedEntryId.value = null
            _deletedEvents.emit(removed.english)
        }
    }

    fun onUndoDelete() {
        val entry = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch {
            vocabRepository.restoreEntry(entry)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GolgeRehberApplication
                NotebookViewModel(vocabRepository = app.container.vocabRepository)
            }
        }
    }
}

/** Veritabanı kaydını ekrandaki kart bilgisine çevirir. */
private fun VocabWithPlace.toUi() = VocabEntryUi(
    id = entry.id,
    english = entry.english,
    turkish = entry.turkish,
    note = entry.note,
    placeName = placeName,
    source = entry.source,
    box = entry.box
)