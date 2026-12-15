package com.example.mobil_programlama_proje.ui.shadow

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.ui.explore.MessageBox
import com.example.mobil_programlama_proje.ui.theme.Mobil_Programlama_ProjeTheme

// Ders ve Defterim ekranlarıyla aynı ölçü ve renkler
private val Accent = Color(0xFF6B3FA0)
private val AccentSoft = Color(0xFFEBDDF7)
private val CardBorder = Color(0xFFE3DFEA)
private val MatchGreen = Color(0xFF1E6B3F)
private val MatchGreenSoft = Color(0xFFE2F2E8)
private val MissRed = Color(0xFFA1261A)
private val MissRedSoft = Color(0xFFFBE4E1)
private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)

/** Üst kısım: geri butonu, başlık, "Cümle 1 / 5" ve ilerleme çubuğu. */
@Composable
fun ShadowHeader(sentenceIndex: Int, sentenceCount: Int, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = ScreenPadding, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(
                    text = "←",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = stringResource(R.string.shadow_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (sentenceCount > 0) {
                Text(
                    text = stringResource(R.string.shadow_progress, sentenceIndex + 1, sentenceCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray
                )
            }
        }
        if (sentenceCount > 0) {
            LinearProgressIndicator(
                progress = { (sentenceIndex + 1f) / sentenceCount },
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

/** Hedef cümle kartı: İngilizce cümle, Türkçesi ve "Dinle" butonu. */
@Composable
fun TargetSentenceCard(
    english: String,
    turkish: String,
    speechEnabled: Boolean,
    onListenClick: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.shadow_target_label),
                style = MaterialTheme.typography.labelSmall,
                color = Accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = english,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(text = turkish, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            FilledTonalButton(
                onClick = onListenClick,
                enabled = speechEnabled,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = AccentSoft,
                    contentColor = Accent
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_volume_up),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.shadow_listen))
            }
        }
    }
}

/** Büyük mikrofon butonu. Dinlerken dış halka nabız gibi büyüyüp küçülür. */
@Composable
fun MicButton(listenState: ListenState, onClick: () -> Unit) {
    val listening = listenState == ListenState.LISTENING
    val processing = listenState == ListenState.PROCESSING

    val pulse = rememberInfiniteTransition(label = "micPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 700), RepeatMode.Reverse),
        label = "ringScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
            // Dış halka
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .graphicsLayer {
                        val scale = if (listening) ringScale else 1f
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(if (listening) MissRedSoft else AccentSoft, CircleShape)
            )
            Button(
                onClick = onClick,
                enabled = !processing,
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (listening) MissRed else Accent,
                    contentColor = Color.White
                ),
                modifier = Modifier.size(88.dp)
            ) {
                if (processing) {
                    CircularProgressIndicator(
                        color = Accent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_mic),
                        contentDescription = stringResource(
                            if (listening) R.string.shadow_mic_stop else R.string.shadow_mic_start
                        ),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                when (listenState) {
                    ListenState.IDLE -> R.string.shadow_mic_idle
                    ListenState.LISTENING -> R.string.shadow_mic_listening
                    ListenState.PROCESSING -> R.string.shadow_mic_processing
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

/** Puana göre kısa geri bildirim. */
@Composable
fun feedbackMessage(score: Int, missedWords: Int): String = when {
    score >= 100 -> stringResource(R.string.shadow_feedback_perfect)
    score >= 80 -> stringResource(R.string.shadow_feedback_great, missedWords)
    score >= 50 -> stringResource(R.string.shadow_feedback_good)
    else -> stringResource(R.string.shadow_feedback_try)
}

/** Daire içinde puan: "80 / 100". */
@Composable
fun ScoreCircle(score: Int) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
        CircularProgressIndicator(
            progress = { score / 100f },
            color = Accent,
            trackColor = AccentSoft,
            strokeWidth = 6.dp,
            modifier = Modifier.fillMaxSize()
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.shadow_score_out_of),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}

/** Hedef cümledeki tek kelime: yeşil "When ✓" ya da kırmızı "built ✗". */
@Composable
fun WordChip(word: WordMatchUi) {
    Text(
        text = word.text + if (word.matched) " ✓" else " ✗",
        color = if (word.matched) MatchGreen else MissRed,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(
                color = if (word.matched) MatchGreenSoft else MissRedSoft,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

/** Sonuç kartı: puan, mesaj, duyulan cümle ve kelime kelime eşleşme. */
@Composable
fun ShadowResultCard(result: ShadowResultUi) {
    val missed = result.words.count { !it.matched }
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ScoreCircle(score = result.score)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = feedbackMessage(result.score, missed),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.shadow_you_said, result.heardText),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                result.words.forEach { WordChip(it) }
            }
        }
    }
}

/** Dinleme hatası mesajı. */
@Composable
fun ShadowErrorText(error: ShadowError) {
    val textId = when (error) {
        ShadowError.NO_MATCH -> R.string.shadow_error_no_match
        ShadowError.BUSY -> R.string.shadow_error_busy
        ShadowError.NETWORK -> R.string.shadow_error_network
        ShadowError.OTHER -> R.string.shadow_error_other
    }
    Text(
        text = stringResource(textId),
        color = MissRed,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp)
    )
}

/** Alt butonlar: Tekrar dene ve Sonraki cümle (son cümlede "Bitir"). */
@Composable
fun ShadowBottomBar(
    canRetry: Boolean,
    isLast: Boolean,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onRetry,
            enabled = canRetry,
            shape = CardShape,
            border = BorderStroke(1.5.dp, if (canRetry) Accent else CardBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Text(text = stringResource(R.string.shadow_retry))
        }
        Button(
            onClick = if (isLast) onFinish else onNext,
            shape = CardShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Text(text = stringResource(if (isLast) R.string.shadow_finish else R.string.shadow_next))
        }
    }
}

/** Gölge çalışması ekranının tamamı. Durumu ViewModel verir, olayları yukarı bildirir. */
@Composable
fun ShadowScreenContent(
    state: ShadowUiState,
    onBack: () -> Unit,
    onListenClick: () -> Unit,
    onMicClick: () -> Unit,
    onRetry: () -> Unit,
    onNextSentence: () -> Unit,
    onFinish: () -> Unit,
    onGrantPermission: () -> Unit
) {
    val hasSentences = !state.isLoading && state.sentenceCount > 0

    Scaffold(
        topBar = {
            ShadowHeader(
                sentenceIndex = state.sentenceIndex,
                sentenceCount = state.sentenceCount,
                onBack = onBack
            )
        },
        bottomBar = {
            if (hasSentences) {
                ShadowBottomBar(
                    canRetry = state.result != null || state.error != null,
                    isLast = state.sentenceIndex >= state.sentenceCount - 1,
                    onRetry = onRetry,
                    onNext = onNextSentence,
                    onFinish = onFinish
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                state.isLoading -> MessageBox(message = stringResource(R.string.shadow_loading))

                state.sentenceCount == 0 -> MessageBox(message = stringResource(R.string.shadow_empty))

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 12.dp, bottom = 16.dp)
                ) {
                    TargetSentenceCard(
                        english = state.targetEnglish,
                        turkish = state.targetTurkish,
                        speechEnabled = state.isSpeechAvailable,
                        onListenClick = onListenClick
                    )
                    when {
                        state.needsMicPermission -> MessageBox(
                            message = stringResource(R.string.shadow_permission_message),
                            buttonText = stringResource(R.string.shadow_permission_button),
                            onButtonClick = onGrantPermission
                        )

                        !state.isRecognitionAvailable ->
                            MessageBox(message = stringResource(R.string.shadow_no_recognition))

                        else -> MicButton(listenState = state.listenState, onClick = onMicClick)
                    }
                    state.error?.let { ShadowErrorText(error = it) }
                    state.result?.let { ShadowResultCard(result = it) }
                }
            }
        }
    }
}

// ---------- Önizlemeler ----------

private val previewBase = ShadowUiState(
    placeName = "Yakutiye Medresesi",
    sentenceIndex = 0,
    sentenceCount = 5,
    targetEnglish = "When was this building built?",
    targetTurkish = "Bu bina ne zaman yapıldı?",
    isLoading = false
)

private val previewResult = ShadowResultUi(
    score = 80,
    heardText = "when was this building build",
    words = listOf(
        WordMatchUi("When", true),
        WordMatchUi("was", true),
        WordMatchUi("this", true),
        WordMatchUi("building", true),
        WordMatchUi("built", false)
    )
)

@Composable
private fun PreviewShadow(state: ShadowUiState) {
    Mobil_Programlama_ProjeTheme {
        ShadowScreenContent(
            state = state,
            onBack = { }, onListenClick = { }, onMicClick = { }, onRetry = { },
            onNextSentence = { }, onFinish = { }, onGrantPermission = { }
        )
    }
}

@Preview(showBackground = true, name = "Başlangıç")
@Composable
fun ShadowIdlePreview() = PreviewShadow(previewBase)

@Preview(showBackground = true, name = "Dinliyor")
@Composable
fun ShadowListeningPreview() = PreviewShadow(previewBase.copy(listenState = ListenState.LISTENING))

@Preview(showBackground = true, name = "Sonuç 80")
@Composable
fun ShadowResultPreview() = PreviewShadow(previewBase.copy(result = previewResult))

@Preview(showBackground = true, name = "Anlaşılamadı")
@Composable
fun ShadowErrorPreview() = PreviewShadow(previewBase.copy(error = ShadowError.NO_MATCH))

@Preview(showBackground = true, name = "İzin yok")
@Composable
fun ShadowPermissionPreview() = PreviewShadow(previewBase.copy(needsMicPermission = true))

@Preview(showBackground = true, name = "Son cümle")
@Composable
fun ShadowLastSentencePreview() = PreviewShadow(
    previewBase.copy(sentenceIndex = 4, result = previewResult.copy(score = 100, words = previewResult.words.map { it.copy(matched = true) }))
)