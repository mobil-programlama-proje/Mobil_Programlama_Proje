package com.example.mobil_programlama_proje.ui.review

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Tekrar ekranını ViewModel'e bağlar: durumu ekrana verir, buton olaylarını ViewModel'e iletir.
 * ✕ ve bitiş butonu onClose ile Defterim'e döner.
 */
@Composable
fun ReviewRoute(
    onClose: () -> Unit,
    viewModel: ReviewViewModel = viewModel(factory = ReviewViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()

    ReviewScreenContent(
        state = state,
        onClose = onClose,
        onSpeak = viewModel::onSpeak,
        onShowAnswer = viewModel::onShowAnswer,
        onKnown = viewModel::onKnown,
        onUnknown = viewModel::onUnknown
    )
}