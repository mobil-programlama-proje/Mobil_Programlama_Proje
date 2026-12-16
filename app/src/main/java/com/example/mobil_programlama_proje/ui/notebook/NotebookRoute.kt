package com.example.mobil_programlama_proje.ui.notebook

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobil_programlama_proje.R

/** Ekranda o an hangi pencerenin açık olduğu. */
private sealed interface NotebookDialog {
    data object Add : NotebookDialog
    data class Edit(val entry: VocabEntryUi) : NotebookDialog
    data class Delete(val entry: VocabEntryUi) : NotebookDialog
}

/**
 * Defterim ekranını ViewModel'e bağlar: durumu ekrana verir, ekle/düzenle/sil pencerelerini açar,
 * silindikten sonra "Geri al" şeridini, aynı kelime eklenmek istenirse uyarıyı gösterir.
 * "Tekrara başla" butonuna basılınca onStartReview çağrılır (Tekrar ekranına geçiş yukarıda yapılır).
 */
@Composable
fun NotebookRoute(
    onStartReview: () -> Unit,
    viewModel: NotebookViewModel = viewModel(factory = NotebookViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    var dialog by remember { mutableStateOf<NotebookDialog?>(null) }

    // Silinen her kelime için "Geri al" şeridi
    LaunchedEffect(Unit) {
        viewModel.deletedEvents.collect { word ->
            val result = snackbarHostState.showSnackbar(
                message = resources.getString(R.string.notebook_deleted, word),
                actionLabel = resources.getString(R.string.notebook_undo),
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete()
        }
    }

    // Defterde zaten olan kelime elle eklenmek istenirse kısa uyarı
    LaunchedEffect(Unit) {
        viewModel.alreadyExistsEvents.collect { word ->
            Toast.makeText(
                context,
                resources.getString(R.string.notebook_already_exists, word),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        NotebookScreenContent(
            // Arama kutusu doğrudan query akışından beslenir, hızlı yazarken harf kaçmaz
            state = state.copy(query = query),
            snackbarHostState = snackbarHostState,
            onQueryChange = viewModel::onQueryChange,
            onPlaceFilterSelected = viewModel::onPlaceFilterSelected,
            onEntryClick = viewModel::onEntryClick,
            onEditClick = { entry -> dialog = NotebookDialog.Edit(entry) },
            onDeleteClick = { entry -> dialog = NotebookDialog.Delete(entry) },
            onAddClick = { dialog = NotebookDialog.Add },
            onStartReview = onStartReview
        )
    }

    when (val current = dialog) {
        NotebookDialog.Add -> VocabEditDialog(
            entry = null,
            onSave = { english, turkish, note ->
                viewModel.onAddWord(english, turkish, note.ifBlank { null })
                dialog = null
            },
            onDismiss = { dialog = null }
        )

        is NotebookDialog.Edit -> VocabEditDialog(
            entry = current.entry,
            onSave = { english, turkish, note ->
                viewModel.onEditWord(current.entry.id, english, turkish, note.ifBlank { null })
                dialog = null
            },
            onDismiss = { dialog = null }
        )

        is NotebookDialog.Delete -> DeleteConfirmDialog(
            english = current.entry.english,
            onConfirm = {
                viewModel.onDeleteWord(current.entry.id)
                dialog = null
            },
            onDismiss = { dialog = null }
        )

        null -> Unit
    }
}