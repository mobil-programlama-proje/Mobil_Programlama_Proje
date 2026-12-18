package com.example.mobil_programlama_proje.ui.admin

import com.example.mobil_programlama_proje.data.repository.ContentRules
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.remote.ContentEntry
import com.example.mobil_programlama_proje.ui.explore.CategoryChip
import com.example.mobil_programlama_proje.ui.explore.MessageBox
import com.example.mobil_programlama_proje.ui.explore.OfflineBanner
import com.example.mobil_programlama_proje.ui.explore.categoryLabel

private val Accent = Color(0xFF6B3FA0)
private val CardBorder = Color(0xFFE3DFEA)
private val ScreenPadding = 20.dp

/** Eklenecek (original = null) ya da düzenlenecek kayıt. */
private data class EditTarget(val original: ContentEntry?)

@Composable
fun AdminScreenContent(
    state: AdminUiState,
    onRefresh: () -> Unit,
    onSeed: () -> Unit,
    onSelectCategory: (Category) -> Unit,
    onQueryChange: (String) -> Unit,
    onAdd: (ContentEntry) -> Unit,
    onEdit: (ContentEntry, ContentEntry) -> Unit,
    onDelete: (ContentEntry) -> Unit
) {
    var editTarget by remember { mutableStateOf<EditTarget?>(null) }
    var deleteTarget by remember { mutableStateOf<ContentEntry?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (state.isLoading || state.isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        AdminHeader(state = state, onRefresh = onRefresh)

        when {
            state.isLoading -> MessageBox(message = stringResource(R.string.admin_loading))

            state.loadFailed -> MessageBox(
                message = stringResource(R.string.admin_load_failed),
                buttonText = stringResource(R.string.admin_retry),
                onButtonClick = onRefresh
            )

            state.needsSeed -> MessageBox(
                message = stringResource(R.string.admin_seed_message),
                buttonText = stringResource(R.string.admin_seed_button),
                onButtonClick = onSeed
            )

            else -> {
                CategoryRow(selected = state.selectedCategory, onSelect = onSelectCategory)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        label = { Text(text = stringResource(R.string.admin_search)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { editTarget = EditTarget(null) }) {
                        Text(text = stringResource(R.string.admin_add))
                    }
                }

                val visible = state.visibleItems
                val words = state.items.count { it.category == state.selectedCategory && it.type == ContentType.WORD }
                val phrases = state.items.count { it.category == state.selectedCategory && it.type == ContentType.PHRASE }
                Text(
                    text = stringResource(R.string.admin_counts, words, phrases),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)
                )

                state.message?.let { OfflineBanner(message = messageText(it)) }

                if (visible.isEmpty()) {
                    MessageBox(message = stringResource(R.string.admin_empty))
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                        items(visible) { entry ->
                            EntryRow(
                                entry = entry,
                                onEdit = { editTarget = EditTarget(entry) },
                                onDelete = { deleteTarget = entry }
                            )
                        }
                    }
                }
            }
        }
    }

    editTarget?.let { target ->
        EntryDialog(
            original = target.original,
            defaultCategory = state.selectedCategory,
            onDismiss = { editTarget = null },
            onSave = { entry ->
                if (target.original == null) onAdd(entry) else onEdit(target.original, entry)
                editTarget = null
            }
        )
    }

    deleteTarget?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(text = stringResource(R.string.admin_delete_title)) },
            text = { Text(text = stringResource(R.string.admin_delete_message, entry.english)) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(entry)
                    deleteTarget = null
                }) { Text(text = stringResource(R.string.admin_delete), color = Color(0xFFB3261E)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(text = stringResource(R.string.admin_cancel))
                }
            }
        )
    }
}

@Composable
private fun AdminHeader(state: AdminUiState, onRefresh: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.admin_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            if (!state.isLoading && !state.needsSeed && !state.loadFailed) {
                Text(
                    text = stringResource(R.string.admin_subtitle, state.version, state.items.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
        IconButton(onClick = onRefresh) {
            Text(text = "⟳", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun CategoryRow(selected: Category, onSelect: (Category) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Category.entries) { category ->
            CategoryChip(
                label = categoryLabel(category),
                selected = category == selected,
                onClick = { onSelect(category) }
            )
        }
    }
}

@Composable
private fun EntryRow(entry: ContentEntry, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.english,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = entry.turkish,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Text(
                    text = stringResource(
                        if (entry.type == ContentType.WORD) R.string.admin_type_word else R.string.admin_type_phrase
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent
                )
            }
            TextButton(onClick = onEdit) { Text(text = stringResource(R.string.admin_edit), color = Accent) }
            TextButton(onClick = onDelete) {
                Text(text = stringResource(R.string.admin_delete), color = Color(0xFFB3261E))
            }
        }
    }
}

@Composable
private fun EntryDialog(
    original: ContentEntry?,
    defaultCategory: Category,
    onDismiss: () -> Unit,
    onSave: (ContentEntry) -> Unit
) {
    var category by remember { mutableStateOf(original?.category ?: defaultCategory) }
    var type by remember { mutableStateOf(original?.type ?: ContentType.WORD) }
    var english by remember { mutableStateOf(original?.english ?: "") }
    var turkish by remember { mutableStateOf(original?.turkish ?: "") }
    val canSave = english.isNotBlank() && turkish.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (original == null) R.string.admin_add_title else R.string.admin_edit_title
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Category.entries) { option ->
                        CategoryChip(
                            label = categoryLabel(option),
                            selected = option == category,
                            onClick = { category = option }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == ContentType.WORD,
                        onClick = { type = ContentType.WORD },
                        label = { Text(text = stringResource(R.string.admin_type_word)) }
                    )
                    FilterChip(
                        selected = type == ContentType.PHRASE,
                        onClick = { type = ContentType.PHRASE },
                        label = { Text(text = stringResource(R.string.admin_type_phrase)) }
                    )
                }
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text(text = stringResource(R.string.admin_english)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = turkish,
                    onValueChange = { turkish = it },
                    label = { Text(text = stringResource(R.string.admin_turkish)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(ContentEntry(category, type, english.trim(), turkish.trim()))
                }
            ) { Text(text = stringResource(R.string.admin_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.admin_cancel)) }
        }
    )
}

@Composable
private fun messageText(message: AdminMessage): String = when (message) {
    AdminMessage.SAVED -> stringResource(R.string.admin_msg_saved)
    AdminMessage.SAVE_FAILED -> stringResource(R.string.admin_msg_save_failed)
    AdminMessage.SEEDED -> stringResource(R.string.admin_msg_seeded)
    AdminMessage.SEED_FAILED -> stringResource(R.string.admin_msg_seed_failed)
    AdminMessage.DUPLICATE -> stringResource(R.string.admin_msg_duplicate)
    AdminMessage.TOO_FEW -> stringResource(
        R.string.admin_msg_too_few,
        ContentRules.WORDS_PER_DAY,
        ContentRules.PHRASES_PER_DAY
    )
}