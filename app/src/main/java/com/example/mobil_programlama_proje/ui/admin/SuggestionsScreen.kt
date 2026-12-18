package com.example.mobil_programlama_proje.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.remote.ContentEntry
import kotlinx.coroutines.delay

/** Öneriler sekmesi: ViewModel'i alır, durumu ekrana, dokunmaları ViewModel'e bağlar. */
@Composable
fun SuggestionsRoute() {
    val application = LocalContext.current.applicationContext as GolgeRehberApplication
    val viewModel: SuggestionsViewModel = viewModel(factory = SuggestionsViewModel.Factory(application))
    val state by viewModel.uiState.collectAsState()

    SuggestionsScreen(
        state = state,
        onRefresh = viewModel::load,
        onSelectCategory = viewModel::onSelectCategory,
        onAccept = viewModel::accept,
        onReject = viewModel::reject,
        onAcceptEdited = viewModel::acceptEdited,
        onMessageShown = viewModel::onMessageShown
    )
}

@Composable
fun SuggestionsScreen(
    state: SuggestionsUiState,
    onRefresh: () -> Unit,
    onSelectCategory: (Category) -> Unit,
    onAccept: (ContentEntry) -> Unit,
    onReject: (ContentEntry) -> Unit,
    onAcceptEdited: (ContentEntry, ContentEntry) -> Unit,
    onMessageShown: () -> Unit
) {
    var editing by remember { mutableStateOf<ContentEntry?>(null) }
    val message = state.message
    val messageText = if (message != null) messageText(message) else null

    LaunchedEffect(message) {
        if (message != null) {
            delay(2500)
            onMessageShown()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.sug_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onRefresh) { Text(stringResource(R.string.sug_refresh)) }
        }

        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Category.entries) { category ->
                FilterChip(
                    selected = category == state.selectedCategory,
                    onClick = { onSelectCategory(category) },
                    label = { Text("${categoryName(category)} (${state.countOf(category)})") }
                )
            }
        }

        when {
            state.isLoading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.loadFailed -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.sug_load_failed))
                Button(onClick = onRefresh, modifier = Modifier.padding(top = 12.dp)) {
                    Text(stringResource(R.string.sug_refresh))
                }
            }

            state.visibleItems.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.sug_empty))
            }

            else -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.visibleItems, key = { "${it.category.name}|${it.english}" }) { entry ->
                    SuggestionCard(
                        entry = entry,
                        enabled = !state.isBusy,
                        onAccept = { onAccept(entry) },
                        onReject = { onReject(entry) },
                        onEdit = { editing = entry }
                    )
                }
            }
        }

        if (messageText != null) {
            Text(
                text = messageText,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }
    }

    editing?.let { entry ->
        EditDialog(
            entry = entry,
            onDismiss = { editing = null },
            onConfirm = { edited ->
                editing = null
                onAcceptEdited(entry, edited)
            }
        )
    }
}

@Composable
private fun SuggestionCard(
    entry: ContentEntry,
    enabled: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = entry.english,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = entry.turkish,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onReject,
                    enabled = enabled,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.sug_reject)) }
                TextButton(onClick = onEdit, enabled = enabled) { Text(stringResource(R.string.sug_edit)) }
                Button(onClick = onAccept, enabled = enabled) { Text(stringResource(R.string.sug_accept)) }
            }
        }
    }
}

@Composable
private fun EditDialog(
    entry: ContentEntry,
    onDismiss: () -> Unit,
    onConfirm: (ContentEntry) -> Unit
) {
    var english by remember { mutableStateOf(entry.english) }
    var turkish by remember { mutableStateOf(entry.turkish) }
    val valid = english.isNotBlank() && turkish.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sug_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text(stringResource(R.string.sug_english)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = turkish,
                    onValueChange = { turkish = it },
                    label = { Text(stringResource(R.string.sug_turkish)) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(entry.copy(english = english.trim(), turkish = turkish.trim())) },
                enabled = valid
            ) { Text(stringResource(R.string.sug_save_accept)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.sug_cancel)) }
        }
    )
}

@Composable
private fun categoryName(category: Category): String = when (category.name) {
    "CAFE" -> stringResource(R.string.sug_cat_cafe)
    "MUSEUM" -> stringResource(R.string.sug_cat_museum)
    "HISTORIC" -> stringResource(R.string.sug_cat_historic)
    "PARK" -> stringResource(R.string.sug_cat_park)
    "TRANSPORT" -> stringResource(R.string.sug_cat_transport)
    "SHOP" -> stringResource(R.string.sug_cat_shop)
    "CAMPUS" -> stringResource(R.string.sug_cat_campus)
    else -> category.name
}

@Composable
private fun messageText(message: SuggestionMessage): String = when (message) {
    SuggestionMessage.ACCEPTED -> stringResource(R.string.sug_msg_accepted)
    SuggestionMessage.REJECTED -> stringResource(R.string.sug_msg_rejected)
    SuggestionMessage.FAILED -> stringResource(R.string.sug_msg_failed)
}