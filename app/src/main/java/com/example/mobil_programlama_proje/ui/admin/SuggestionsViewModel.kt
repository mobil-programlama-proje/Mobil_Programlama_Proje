package com.example.mobil_programlama_proje.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.remote.ContentEntry
import com.example.mobil_programlama_proje.data.repository.SuggestionsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SuggestionMessage { ACCEPTED, REJECTED, FAILED }

data class SuggestionsUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val items: List<ContentEntry> = emptyList(),
    val selectedCategory: Category = Category.CAFE,
    val isBusy: Boolean = false,
    val message: SuggestionMessage? = null
) {
    val visibleItems: List<ContentEntry>
        get() = items.filter { it.category == selectedCategory }

    fun countOf(category: Category): Int = items.count { it.category == category }
}

class SuggestionsViewModel(private val repository: SuggestionsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SuggestionsUiState())
    val uiState: StateFlow<SuggestionsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, loadFailed = false, message = null) }
        viewModelScope.launch {
            try {
                val pending = repository.loadPending()
                _uiState.update { it.copy(isLoading = false, items = pending) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
            }
        }
    }

    fun onSelectCategory(category: Category) = _uiState.update { it.copy(selectedCategory = category) }

    fun accept(entry: ContentEntry) =
        perform(entry, SuggestionMessage.ACCEPTED) { repository.accept(entry) }

    fun reject(entry: ContentEntry) =
        perform(entry, SuggestionMessage.REJECTED) { repository.reject(entry) }

    fun acceptEdited(original: ContentEntry, edited: ContentEntry) =
        perform(original, SuggestionMessage.ACCEPTED) { repository.acceptEdited(original, edited) }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    /** Bir işlemi yapar; başarılı olursa öneriyi listeden çıkarır. */
    private fun perform(entry: ContentEntry, success: SuggestionMessage, action: suspend () -> Unit) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            try {
                action()
                _uiState.update { it.copy(isBusy = false, items = it.items - entry, message = success) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, message = SuggestionMessage.FAILED) }
            }
        }
    }

    class Factory(private val application: GolgeRehberApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SuggestionsViewModel(SuggestionsRepository(application.container.adminRepository)) as T
    }
}