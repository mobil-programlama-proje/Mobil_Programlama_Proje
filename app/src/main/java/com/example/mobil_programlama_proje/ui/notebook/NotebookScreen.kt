package com.example.mobil_programlama_proje.ui.notebook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.VocabSource
import com.example.mobil_programlama_proje.ui.explore.MessageBox

// Ders ekranıyla aynı ölçü ve renkler
private val Accent = Color(0xFF6B3FA0)
private val AccentSoft = Color(0xFFEBDDF7)
private val CardBorder = Color(0xFFE3DFEA)
private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)

/** Başlık ve "N kelime" satırı. */
@Composable
fun NotebookHeader(totalCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp, bottom = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.notebook_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.notebook_count, totalCount),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

/** Arama kutusu. Yazdıkça onQueryChange çağrılır. */
@Composable
fun NotebookSearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(text = stringResource(R.string.notebook_search_hint)) },
        singleLine = true,
        shape = CardShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding)
    )
}

/** Tekrarı gelen kelime sayısı kartı. dueCount 0 ise hiç çizilmez. Butona basınca onStartReview çağrılır. */
@Composable
fun NotebookDueCard(dueCount: Int, onStartReview: () -> Unit) { // DEĞİŞTİ: onStartReview eklendi
    if (dueCount <= 0) return
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Accent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.notebook_due_title, dueCount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onStartReview, // DEĞİŞTİ: artık Tekrar ekranını açar, "enabled = false" satırı silindi
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Accent
                )
            ) {
                Text(text = stringResource(R.string.notebook_due_button))
            }
        }
    }
}

/** Kaynağın Türkçe etiketi: Ders, Nesne avı, Elle eklendi. */
@Composable
fun sourceLabel(source: VocabSource): String = stringResource(
    when (source) {
        VocabSource.LESSON -> R.string.notebook_source_lesson
        VocabSource.HUNT -> R.string.notebook_source_hunt
        VocabSource.MANUAL -> R.string.notebook_source_manual
    }
)

/** Tek bir kelime kartı. Dokununca onClick, açıksa Düzenle ve Sil butonları görünür. */
@Composable
fun VocabEntryCard(
    entry: VocabEntryUi,
    expanded: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.english,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = entry.turkish,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                Text(
                    text = stringResource(R.string.notebook_box, entry.box),
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent,
                    modifier = Modifier
                        .background(color = AccentSoft, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            val place = entry.placeName ?: stringResource(R.string.notebook_no_place)
            Text(
                text = place + " · " + sourceLabel(entry.source),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            if (!entry.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = entry.note, style = MaterialTheme.typography.bodySmall)
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        border = BorderStroke(1.dp, Accent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent)
                    ) {
                        Text(text = stringResource(R.string.notebook_edit))
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB3261E))
                    ) {
                        Text(text = stringResource(R.string.notebook_delete))
                    }
                }
            }
        }
    }
}

/** Yer filtresi: "Tüm yerler" ya da bir yer seçilir. null = Tümü. */
@Composable
fun PlaceFilterMenu(
    selected: PlaceFilterUi?,
    options: List<PlaceFilterUi>,
    onSelected: (PlaceFilterUi?) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val allLabel = stringResource(R.string.notebook_filter_all)

    Column(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)) {
        OutlinedButton(
            onClick = { open = true },
            shape = CardShape,
            border = BorderStroke(1.dp, Accent),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent)
        ) {
            Text(text = (selected?.name ?: allLabel) + "  ▾")
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(text = allLabel) },
                onClick = { open = false; onSelected(null) }
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option.name) },
                    onClick = { open = false; onSelected(option) }
                )
            }
        }
    }
}

/** Defterim ekranının tamamı. Durumu ViewModel verir, olayları yukarı bildirir. */
@Composable
fun NotebookScreenContent(
    state: NotebookUiState,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onPlaceFilterSelected: (PlaceFilterUi?) -> Unit,
    onEntryClick: (Long) -> Unit,
    onEditClick: (VocabEntryUi) -> Unit,
    onDeleteClick: (VocabEntryUi) -> Unit,
    onAddClick: () -> Unit,
    onStartReview: () -> Unit // DEĞİŞTİ: yeni parametre
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = Accent,
                contentColor = Color.White
            ) {
                Text(text = stringResource(R.string.notebook_add_word))
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            NotebookHeader(totalCount = state.totalCount)
            NotebookSearchField(query = state.query, onQueryChange = onQueryChange)
            PlaceFilterMenu(
                selected = state.placeFilter,
                options = state.placeOptions,
                onSelected = onPlaceFilterSelected
            )
            NotebookDueCard(dueCount = state.dueCount, onStartReview = onStartReview) // DEĞİŞTİ

            val noFilter = state.query.isBlank() && state.placeFilter == null
            when {
                state.isLoading ->
                    MessageBox(message = stringResource(R.string.notebook_loading))

                state.entries.isEmpty() && noFilter && state.totalCount == 0 ->
                    MessageBox(message = stringResource(R.string.notebook_empty))

                state.entries.isEmpty() ->
                    MessageBox(message = stringResource(R.string.notebook_no_results))

                else -> LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(state.entries, key = { it.id }) { entry ->
                        VocabEntryCard(
                            entry = entry,
                            expanded = state.expandedEntryId == entry.id,
                            onClick = { onEntryClick(entry.id) },
                            onEdit = { onEditClick(entry) },
                            onDelete = { onDeleteClick(entry) }
                        )
                    }
                }
            }
        }
    }
}

// ---------- Önizlemeler ----------

private val previewEntry = VocabEntryUi(
    id = 1,
    english = "dome",
    turkish = "kubbe",
    note = "Medresenin üstündeki yuvarlak çatı",
    placeName = "Yakutiye Medresesi",
    source = VocabSource.LESSON,
    box = 2
)

private val notebookPreviewState = NotebookUiState(
    totalCount = 3,
    dueCount = 2,
    placeOptions = listOf(PlaceFilterUi(1, "Yakutiye Medresesi")),
    entries = listOf(
        previewEntry,
        previewEntry.copy(
            id = 2, english = "ticket", turkish = "bilet", note = null,
            placeName = null, source = VocabSource.MANUAL, box = 1
        ),
        previewEntry.copy(
            id = 3, english = "castle", turkish = "kale", note = null,
            source = VocabSource.HUNT, box = 3
        )
    ),
    expandedEntryId = 2,
    isLoading = false
)

@Composable
private fun PreviewNotebook(state: NotebookUiState) {
    NotebookScreenContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onQueryChange = { },
        onPlaceFilterSelected = { },
        onEntryClick = { },
        onEditClick = { },
        onDeleteClick = { },
        onAddClick = { },
        onStartReview = { } // DEĞİŞTİ
    )
}

@Preview(showBackground = true, name = "Başlık ve arama")
@Composable
fun NotebookTopPreview() {
    Column {
        NotebookHeader(totalCount = 24)
        NotebookSearchField(query = "", onQueryChange = { })
        NotebookDueCard(dueCount = 7, onStartReview = { }) // DEĞİŞTİ
    }
}

@Preview(showBackground = true, name = "Kelime kartları")
@Composable
fun VocabEntryCardPreview() {
    Column {
        VocabEntryCard(previewEntry, expanded = false, onClick = { }, onEdit = { }, onDelete = { })
        VocabEntryCard(
            previewEntry.copy(
                id = 2, english = "ticket", turkish = "bilet", note = null,
                placeName = null, source = VocabSource.MANUAL, box = 1
            ),
            expanded = true, onClick = { }, onEdit = { }, onDelete = { }
        )
    }
}

@Preview(showBackground = true, name = "Defter dolu")
@Composable
fun NotebookFullPreview() = PreviewNotebook(notebookPreviewState)

@Preview(showBackground = true, name = "Defter boş")
@Composable
fun NotebookEmptyPreview() = PreviewNotebook(NotebookUiState(isLoading = false))

@Preview(showBackground = true, name = "Sonuç yok")
@Composable
fun NotebookNoResultsPreview() = PreviewNotebook(
    NotebookUiState(totalCount = 5, query = "xyz", isLoading = false)
)

@Preview(showBackground = true, name = "Yükleniyor")
@Composable
fun NotebookLoadingPreview() = PreviewNotebook(NotebookUiState())