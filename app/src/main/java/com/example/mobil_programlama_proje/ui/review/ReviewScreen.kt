package com.example.mobil_programlama_proje.ui.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.ui.explore.MessageBox
import com.example.mobil_programlama_proje.ui.theme.Mobil_Programlama_ProjeTheme

// Diğer ekranlarla aynı ölçü ve renkler
private val Accent = Color(0xFF6B3FA0)
private val AccentSoft = Color(0xFFEBDDF7)
private val CardBorder = Color(0xFFE3DFEA)
private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)

/** Üst kısım: ✕, başlık, "3 / 7" ve ilerleme çubuğu. */
@Composable
fun ReviewHeader(position: Int, total: Int, onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = ScreenPadding, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onClose) {
                Text(
                    text = "✕",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = stringResource(R.string.review_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (total > 0) {
                Text(
                    text = stringResource(R.string.review_progress, position + 1, total),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray
                )
            }
        }
        if (total > 0) {
            LinearProgressIndicator(
                progress = { (position + 1f) / total },
                color = Accent,
                trackColor = AccentSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding)
                    .height(6.dp)
            )
        }
    }
}

/** Kart: yer satırı, kutu rozeti, büyük İngilizce kelime, 🔊 ve (açıksa) cevap alanı. */
@Composable
fun ReviewCard(
    card: ReviewCardUi,
    answerShown: Boolean,
    speechEnabled: Boolean,
    onSpeak: () -> Unit
) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = card.placeName?.let { stringResource(R.string.review_learned_at, it) }
                        ?: stringResource(R.string.review_no_place),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.review_box, card.box),
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent,
                    modifier = Modifier
                        .background(AccentSoft, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = card.english,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            FilledTonalButton(
                onClick = onSpeak,
                enabled = speechEnabled,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = AccentSoft,
                    contentColor = Accent
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_volume_up),
                    contentDescription = stringResource(R.string.review_speak),
                    modifier = Modifier.size(18.dp)
                )
            }
            if (answerShown) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = card.turkish,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Accent,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                if (!card.note.isNullOrBlank()) {
                    Text(
                        text = card.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** "Bir butona basılırsa" yazısı: "Kutu 4 · 8 gün sonra" ya da "Kutu 1 · yarın tekrar". */
@Composable
fun outcomeText(outcome: ReviewOutcomeUi): String =
    if (outcome.days <= 1) stringResource(R.string.review_outcome_tomorrow, outcome.box)
    else stringResource(R.string.review_outcome_days, outcome.box, outcome.days)

/** Altta: cevap kapalıyken "Cevabı göster", açıkken Bilemedim ve Bildim. */
@Composable
fun ReviewActions(
    answerShown: Boolean,
    knownOutcome: ReviewOutcomeUi?,
    unknownOutcome: ReviewOutcomeUi?,
    onShowAnswer: () -> Unit,
    onKnown: () -> Unit,
    onUnknown: () -> Unit
) {
    if (!answerShown) {
        Button(
            onClick = onShowAnswer,
            shape = CardShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 16.dp)
                .height(52.dp)
        ) {
            Text(text = stringResource(R.string.review_show_answer))
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedButton(
                    onClick = onUnknown,
                    shape = CardShape,
                    border = BorderStroke(1.5.dp, Accent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(text = stringResource(R.string.review_unknown))
                }
                unknownOutcome?.let {
                    Text(
                        text = outcomeText(it),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onKnown,
                    shape = CardShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(text = stringResource(R.string.review_known))
                }
                knownOutcome?.let {
                    Text(
                        text = outcomeText(it),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

/** Bitiş özeti: "7 kelimeden 5'ini bildin" ve Defterim'e dön butonu. */
@Composable
fun ReviewFinishedCard(total: Int, knownCount: Int, onClose: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(ScreenPadding)
    ) {
        Text(
            text = stringResource(R.string.review_finished_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.review_finished_summary, total, knownCount),
            style = MaterialTheme.typography.titleMedium,
            color = Accent,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onClose,
            shape = CardShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(text = stringResource(R.string.review_finish_button))
        }
    }
}

/** Tekrar ekranının tamamı. Durumu ViewModel verir, olayları yukarı bildirir. */
@Composable
fun ReviewScreenContent(
    state: ReviewUiState,
    onClose: () -> Unit,
    onSpeak: () -> Unit,
    onShowAnswer: () -> Unit,
    onKnown: () -> Unit,
    onUnknown: () -> Unit
) {
    Scaffold(
        topBar = {
            ReviewHeader(
                position = state.position,
                total = if (state.isFinished) 0 else state.total,
                onClose = onClose
            )
        },
        bottomBar = {
            if (!state.isLoading && !state.isFinished && state.card != null) {
                ReviewActions(
                    answerShown = state.isAnswerShown,
                    knownOutcome = state.knownOutcome,
                    unknownOutcome = state.unknownOutcome,
                    onShowAnswer = onShowAnswer,
                    onKnown = onKnown,
                    onUnknown = onUnknown
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            val card = state.card
            when {
                state.isLoading -> MessageBox(message = stringResource(R.string.review_loading))

                state.isFinished -> ReviewFinishedCard(
                    total = state.total,
                    knownCount = state.knownCount,
                    onClose = onClose
                )

                card == null -> MessageBox(message = stringResource(R.string.review_empty))

                else -> Column(modifier = Modifier.padding(top = 12.dp)) {
                    ReviewCard(
                        card = card,
                        answerShown = state.isAnswerShown,
                        speechEnabled = state.isSpeechAvailable,
                        onSpeak = onSpeak
                    )
                }
            }
        }
    }
}

// ---------- Önizlemeler ----------

private val previewCard = ReviewCardUi(
    id = 1,
    english = "ticket",
    turkish = "bilet",
    note = "How much is the entrance ticket?",
    placeName = "Erzurum Arkeoloji Müzesi",
    box = 3
)

private val reviewPreviewState = ReviewUiState(
    position = 2,
    total = 7,
    card = previewCard,
    isLoading = false,
    knownOutcome = ReviewOutcomeUi(box = 4, days = 8),
    unknownOutcome = ReviewOutcomeUi(box = 1, days = 1)
)

@Composable
private fun PreviewReview(state: ReviewUiState) {
    Mobil_Programlama_ProjeTheme {
        ReviewScreenContent(state, { }, { }, { }, { }, { })
    }
}

@Preview(showBackground = true, name = "Başlık")
@Composable
fun ReviewHeaderPreview() = ReviewHeader(position = 2, total = 7, onClose = { })

@Preview(showBackground = true, name = "Kart kapalı")
@Composable
fun ReviewCardClosedPreview() = Column {
    ReviewCard(previewCard, answerShown = false, speechEnabled = true, onSpeak = { })
    ReviewActions(false, null, null, { }, { }, { })
}

@Preview(showBackground = true, name = "Kart açık")
@Composable
fun ReviewCardOpenPreview() = Column {
    ReviewCard(previewCard, answerShown = true, speechEnabled = true, onSpeak = { })
    ReviewActions(
        answerShown = true,
        knownOutcome = ReviewOutcomeUi(box = 4, days = 8),
        unknownOutcome = ReviewOutcomeUi(box = 1, days = 1),
        onShowAnswer = { }, onKnown = { }, onUnknown = { }
    )
}

@Preview(showBackground = true, name = "Ekran kapalı")
@Composable
fun ReviewScreenClosedPreview() = PreviewReview(reviewPreviewState)

@Preview(showBackground = true, name = "Ekran cevap açık")
@Composable
fun ReviewScreenOpenPreview() = PreviewReview(reviewPreviewState.copy(isAnswerShown = true))

@Preview(showBackground = true, name = "Bitti")
@Composable
fun ReviewFinishedPreview() = PreviewReview(
    reviewPreviewState.copy(card = null, isFinished = true, knownCount = 5)
)

@Preview(showBackground = true, name = "Kart yok")
@Composable
fun ReviewEmptyPreview() = PreviewReview(ReviewUiState(isLoading = false))

@Preview(showBackground = true, name = "Yükleniyor")
@Composable
fun ReviewLoadingPreview() = PreviewReview(ReviewUiState())