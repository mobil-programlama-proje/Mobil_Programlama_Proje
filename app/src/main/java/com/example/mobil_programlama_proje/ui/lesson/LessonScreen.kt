package com.example.mobil_programlama_proje.ui.lesson

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.ui.explore.MessageBox
import com.example.mobil_programlama_proje.ui.explore.categoryLabel
import com.example.mobil_programlama_proje.ui.explore.formatDistance
import com.example.mobil_programlama_proje.ui.theme.Mobil_Programlama_ProjeTheme

// Keşfet ekranıyla aynı ölçü ve renkler
private val Accent = Color(0xFF6B3FA0)
private val CardBorder = Color(0xFFE3DFEA)
private val DoneGreen = Color(0xFF1E6B3F)
private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)

/** Üst kısım: geri butonu, yer adı, "kategori · mesafe" satırı ve "Haritada aç" butonu. */
@Composable
fun LessonHeader(
    placeName: String,
    category: Category?,
    distanceMeters: Int?,
    showMapButton: Boolean,
    onBack: () -> Unit,
    onOpenMap: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = ScreenPadding, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) {
            Text(
                text = "←",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = placeName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            val subtitle = listOfNotNull(
                category?.let { categoryLabel(it) },
                formatDistance(distanceMeters).ifEmpty { null }
            ).joinToString(" · ")
            if (subtitle.isNotEmpty()) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
        if (showMapButton) {
            OutlinedButton(
                onClick = onOpenMap,
                border = BorderStroke(1.dp, Accent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Text(text = stringResource(R.string.lesson_open_map))
            }
        }
    }
}

/** "Bugünün dersi" kartı: Keşfet'teki "Buradasın" kartıyla aynı görünüm. */
@Composable
fun LessonSummaryCard(wordCount: Int, phraseCount: Int, inNotebookCount: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Accent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.lesson_today),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = stringResource(R.string.lesson_summary, wordCount, phraseCount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Surface(shape = RoundedCornerShape(50), color = Color.White) {
                Text(
                    text = stringResource(R.string.lesson_in_notebook, inNotebookCount, wordCount + phraseCount),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Accent,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/** Bölüm başlığı: "Kelimeler", "Kalıp cümleler". */
@Composable
fun LessonSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 20.dp, bottom = 8.dp)
    )
}

/** Tek bir kelime ya da kalıp cümle. Keşfet'teki yer kartlarıyla aynı görünüm. */
@Composable
fun LessonItemRow(
    item: LessonItemUi,
    speechEnabled: Boolean,
    onSpeak: () -> Unit,
    onAdd: () -> Unit
) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onSpeak, enabled = speechEnabled) {
                Text(text = "🔊")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.english,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(text = item.turkish, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            if (item.isInNotebook) {
                Text(
                    text = "✓",
                    color = DoneGreen,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                TextButton(onClick = onAdd) {
                    Text(text = "+", style = MaterialTheme.typography.titleLarge, color = Accent)
                }
            }
        }
    }
}

/** Alt butonlar. Gölge ve Nesne avı ekranları gelene kadar pasif. */
@Composable
fun LessonBottomBar(
    onShadowingClick: () -> Unit,
    onObjectHuntClick: () -> Unit,
    shadowingEnabled: Boolean,
    objectHuntEnabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onShadowingClick,
            enabled = shadowingEnabled,
            shape = CardShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Text(text = stringResource(R.string.lesson_shadowing))
        }
        OutlinedButton(
            onClick = onObjectHuntClick,
            enabled = objectHuntEnabled,
            shape = CardShape,
            border = BorderStroke(1.5.dp, if (objectHuntEnabled) Accent else CardBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Text(text = stringResource(R.string.lesson_object_hunt))
        }
    }
}

/** Ders ekranının tamamı: duruma göre yükleniyor, içerik yok ya da ders listesi. */
@Composable
fun LessonScreenContent(
    state: LessonUiState,
    onBack: () -> Unit,
    onOpenMap: () -> Unit,
    onSpeak: (String) -> Unit,
    onAddToNotebook: (LessonItemUi) -> Unit,
    onShadowingClick: () -> Unit,
    onObjectHuntClick: () -> Unit
) {
    Scaffold(
        topBar = {
            LessonHeader(
                placeName = state.placeName,
                category = state.category,
                distanceMeters = state.distanceMeters,
                showMapButton = state.lat != null && state.lon != null,
                onBack = onBack,
                onOpenMap = onOpenMap
            )
        },
        bottomBar = {
            LessonBottomBar(
                onShadowingClick = onShadowingClick,
                onObjectHuntClick = onObjectHuntClick,
                shadowingEnabled = state.phrases.isNotEmpty(),
                objectHuntEnabled = false // Nesne avı ekranı gelince açılacak
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                state.isLoading -> MessageBox(message = stringResource(R.string.lesson_loading))

                state.words.isEmpty() && state.phrases.isEmpty() ->
                    MessageBox(message = stringResource(R.string.lesson_empty))

                else -> LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                    item {
                        LessonSummaryCard(
                            wordCount = state.words.size,
                            phraseCount = state.phrases.size,
                            inNotebookCount = (state.words + state.phrases).count { it.isInNotebook }
                        )
                    }
                    if (!state.isSpeechAvailable) {
                        item {
                            Text(
                                text = stringResource(R.string.lesson_speech_unavailable),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)
                            )
                        }
                    }
                    item { LessonSectionTitle(text = stringResource(R.string.lesson_words)) }
                    items(state.words, key = { it.id }) { word ->
                        LessonItemRow(
                            item = word,
                            speechEnabled = state.isSpeechAvailable,
                            onSpeak = { onSpeak(word.english) },
                            onAdd = { onAddToNotebook(word) }
                        )
                    }
                    item { LessonSectionTitle(text = stringResource(R.string.lesson_phrases)) }
                    items(state.phrases, key = { it.id }) { phrase ->
                        LessonItemRow(
                            item = phrase,
                            speechEnabled = state.isSpeechAvailable,
                            onSpeak = { onSpeak(phrase.english) },
                            onAdd = { onAddToNotebook(phrase) }
                        )
                    }
                }
            }
        }
    }
}

// ---------- Önizlemeler ----------

private val previewState = LessonUiState(
    placeName = "Yakutiye Medresesi",
    category = Category.HISTORIC,
    distanceMeters = 350,
    lat = 39.9058,
    lon = 41.2726,
    words = listOf(
        LessonItemUi(1, "dome", "kubbe", isInNotebook = true),
        LessonItemUi(2, "courtyard", "avlu", isInNotebook = false),
        LessonItemUi(3, "tile", "çini", isInNotebook = false)
    ),
    phrases = listOf(
        LessonItemUi(11, "When was this building built?", "Bu bina ne zaman yapıldı?", isInNotebook = false),
        LessonItemUi(12, "Can I take photos inside?", "İçeride fotoğraf çekebilir miyim?", isInNotebook = false)
    ),
    isLoading = false
)

/** Önizlemeler uygulamanın temasıyla çizilsin diye tema içine alınıyor. */
@Composable
private fun PreviewScreen(state: LessonUiState) {
    Mobil_Programlama_ProjeTheme {
        LessonScreenContent(
            state = state,
            onBack = {}, onOpenMap = {}, onSpeak = {}, onAddToNotebook = {},
            onShadowingClick = {}, onObjectHuntClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Ders dolu")
@Composable
fun LessonContentPreview() = PreviewScreen(previewState)

@Preview(showBackground = true, name = "Yükleniyor")
@Composable
fun LessonLoadingPreview() = PreviewScreen(LessonUiState(placeName = "Yakutiye Medresesi"))

@Preview(showBackground = true, name = "İçerik yok")
@Composable
fun LessonEmptyPreview() = PreviewScreen(
    LessonUiState(placeName = "Kampüs Kafeteryası", category = Category.CAFE, isLoading = false)
)

@Preview(showBackground = true, name = "Ses yok")
@Composable
fun LessonNoSpeechPreview() = PreviewScreen(previewState.copy(isSpeechAvailable = false))