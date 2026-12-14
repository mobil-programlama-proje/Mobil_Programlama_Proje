package com.example.mobil_programlama_proje.ui.notebook


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R

private val Accent = Color(0xFF6B3FA0)

/**
 * Kelime ekleme ve düzenleme penceresi. entry null ise "ekle", doluysa "düzenle" olur.
 * İngilizce ya da Türkçe alanı boşken Kaydet pasiftir.
 */
@Composable
fun VocabEditDialog(
    entry: VocabEntryUi?,
    onSave: (english: String, turkish: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var english by remember { mutableStateOf(entry?.english ?: "") }
    var turkish by remember { mutableStateOf(entry?.turkish ?: "") }
    var note by remember { mutableStateOf(entry?.note ?: "") }
    val canSave = english.isNotBlank() && turkish.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (entry == null) R.string.notebook_dialog_add_title
                    else R.string.notebook_dialog_edit_title
                )
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text(text = stringResource(R.string.notebook_field_english)) },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = turkish,
                    onValueChange = { turkish = it },
                    label = { Text(text = stringResource(R.string.notebook_field_turkish)) },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(text = stringResource(R.string.notebook_field_note)) }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(english.trim(), turkish.trim(), note.trim()) },
                enabled = canSave,
                colors = ButtonDefaults.textButtonColors(contentColor = Accent)
            ) {
                Text(text = stringResource(R.string.notebook_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.notebook_cancel))
            }
        }
    )
}

/** Silme onayı: "“dome” defterden silinsin mi?" */
@Composable
fun DeleteConfirmDialog(
    english: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.notebook_delete_confirm_title)) },
        text = { Text(text = stringResource(R.string.notebook_delete_confirm_message, english)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFB3261E))
            ) {
                Text(text = stringResource(R.string.notebook_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.notebook_cancel))
            }
        }
    )
}

// ---------- Önizlemeler ----------

@Preview(showBackground = true, name = "Ekle")
@Composable
fun VocabAddDialogPreview() {
    VocabEditDialog(entry = null, onSave = { _, _, _ -> }, onDismiss = { })
}

@Preview(showBackground = true, name = "Düzenle")
@Composable
fun VocabEditDialogPreview() {
    VocabEditDialog(
        entry = VocabEntryUi(1, "dome", "kubbe", "yuvarlak çatı", "Yakutiye Medresesi",
            com.example.mobil_programlama_proje.data.local.entity.VocabSource.LESSON, 2),
        onSave = { _, _, _ -> },
        onDismiss = { }
    )
}

@Preview(showBackground = true, name = "Silme onayı")
@Composable
fun DeleteConfirmDialogPreview() {
    DeleteConfirmDialog(english = "dome", onConfirm = { }, onDismiss = { })
}