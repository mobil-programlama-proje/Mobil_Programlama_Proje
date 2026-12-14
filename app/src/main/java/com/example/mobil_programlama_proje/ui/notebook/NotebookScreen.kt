package com.example.mobil_programlama_proje.ui.notebook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.VocabSource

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

/** Tekrarı gelen kelime sayısı kartı. dueCount 0 ise hiç çizilmez. Buton şimdilik pasif. */
@Composable
fun NotebookDueCard(dueCount: Int) {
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
                onClick = { },
                enabled = false, // Tekrar ekranı (E6) gelince açılacak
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

@Preview(showBackground = true, name = "Başlık ve arama")
@Composable
fun NotebookTopPreview() {
    Column {
        NotebookHeader(totalCount = 24)
        NotebookSearchField(query = "", onQueryChange = { })
        NotebookDueCard(dueCount = 7)
    }
}

@Preview(showBackground = true, name = "Kelime kartları")
@Composable
fun VocabEntryCardPreview() {
    Column {
        VocabEntryCard(previewEntry, expanded = false, onClick = { }, onEdit = { }, onDelete = { })
        VocabEntryCard(
            previewEntry.copy(id = 2, english = "ticket", turkish = "bilet", note = null,
                placeName = null, source = VocabSource.MANUAL, box = 1),
            expanded = true, onClick = { }, onEdit = { }, onDelete = { }
        )
    }
}