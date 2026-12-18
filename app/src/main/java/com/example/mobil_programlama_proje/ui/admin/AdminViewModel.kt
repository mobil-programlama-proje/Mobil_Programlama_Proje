package com.example.mobil_programlama_proje.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.remote.ContentEntry
import com.example.mobil_programlama_proje.data.repository.AdminRepository
import com.example.mobil_programlama_proje.data.repository.ContentRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ekranın altında kısa süre gösterilen sonuç mesajları. */
enum class AdminMessage { SAVED, SAVE_FAILED, SEEDED, SEED_FAILED, DUPLICATE, TOO_FEW }

data class AdminUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val needsSeed: Boolean = false,
    val version: Int = 0,
    val items: List<ContentEntry> = emptyList(),
    val selectedCategory: Category = Category.CAFE,
    val query: String = "",
    val isBusy: Boolean = false,
    val message: AdminMessage? = null
) {
    /** Seçili kategorinin kayıtları: önce kelimeler, sonra cümleler; arama kutusuna göre süzülmüş. */
    val visibleItems: List<ContentEntry>
        get() {
            val q = query.trim().lowercase()
            return items
                .filter { it.category == selectedCategory }
                .filter { q.isEmpty() || it.english.lowercase().contains(q) || it.turkish.lowercase().contains(q) }
                .sortedBy { if (it.type == ContentType.WORD) 0 else 1 }
        }
}

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, loadFailed = false, needsSeed = false, message = null) }
        viewModelScope.launch {
            try {
                val snapshot = repository.loadContent()
                _uiState.update {
                    if (snapshot == null) {
                        it.copy(isLoading = false, needsSeed = true)
                    } else {
                        it.copy(isLoading = false, version = snapshot.version, items = snapshot.items)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
            }
        }
    }

    fun onSelectCategory(category: Category) = _uiState.update { it.copy(selectedCategory = category) }

    fun onQueryChange(query: String) = _uiState.update { it.copy(query = query) }

    fun seedFromGithub() {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            try {
                val snapshot = repository.seedFromGithub()
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        needsSeed = false,
                        version = snapshot.version,
                        items = snapshot.items,
                        message = AdminMessage.SEEDED
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, message = AdminMessage.SEED_FAILED) }
            }
        }
    }

    fun addEntry(entry: ContentEntry) {
        val items = _uiState.value.items
        if (items.any { it.sameKey(entry) }) {
            _uiState.update { it.copy(message = AdminMessage.DUPLICATE) }
            return
        }
        save(items + entry, showCategory = entry.category)
    }

    fun editEntry(old: ContentEntry, new: ContentEntry) {
        val items = _uiState.value.items
        val index = items.indexOf(old)
        if (index < 0) return
        val clash = items.withIndex().any { (i, other) -> i != index && other.sameKey(new) }
        if (clash) {
            _uiState.update { it.copy(message = AdminMessage.DUPLICATE) }
            return
        }
        save(items.toMutableList().also { it[index] = new }, showCategory = new.category)
    }

    fun deleteEntry(entry: ContentEntry) {
        save(_uiState.value.items - entry)
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    private fun save(newItems: List<ContentEntry>, showCategory: Category? = null) {
        if (_uiState.value.isBusy) return
        // Liste eksik hâle gelecekse engelle (zaten eksikse işleme izin ver)
        val current = _uiState.value.items
        if (!ContentRules.isComplete(newItems) && ContentRules.isComplete(current)) {
            _uiState.update { it.copy(message = AdminMessage.TOO_FEW) }
            return
        }
        _uiState.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            try {
                val newVersion = repository.saveContent(newItems)
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        items = newItems,
                        version = newVersion,
                        selectedCategory = showCategory ?: it.selectedCategory,
                        message = AdminMessage.SAVED
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, message = AdminMessage.SAVE_FAILED) }
            }
        }
    }

    private fun ContentEntry.sameKey(other: ContentEntry) =
        category == other.category && type == other.type && english.equals(other.english, ignoreCase = true)

    class Factory(private val application: GolgeRehberApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AdminViewModel(application.container.adminRepository) as T
    }
}