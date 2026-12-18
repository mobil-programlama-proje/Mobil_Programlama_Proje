package com.example.mobil_programlama_proje.ui.passport

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Pasaport ekranını ViewModel'e bağlar.
 * Damgaya dokununca o yerin dersi, "Yeni bir yer keşfet" ile Keşfet açılır; "Çıkış yap" hesaptan çıkarır.
 */
@Composable
fun PassportRoute(
    onOpenLesson: (Long) -> Unit,
    onExploreClick: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: PassportViewModel = viewModel(factory = PassportViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        PassportScreenContent(
            state = state,
            onStampClick = onOpenLesson,
            onExploreClick = onExploreClick,
            onSignOut = onSignOut
        )
    }
}