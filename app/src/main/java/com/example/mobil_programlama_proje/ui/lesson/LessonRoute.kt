package com.example.mobil_programlama_proje.ui.lesson

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobil_programlama_proje.R

/** Ders ekranını ViewModel'e bağlar. */
@Composable
fun LessonRoute(
    onBack: () -> Unit,
    onOpenShadowing: () -> Unit,
    viewModel: LessonViewModel = viewModel(factory = LessonViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val addedMessage = stringResource(R.string.lesson_added_toast)
    val noMapMessage = stringResource(R.string.lesson_no_map_app)

    LaunchedEffect(Unit) {
        viewModel.addedEvents.collect { word ->
            Toast.makeText(context, "$addedMessage: $word", Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        LessonScreenContent(
            state = state,
            onBack = onBack,
            onOpenMap = {
                val uri = Uri.parse(
                    "geo:${state.lat},${state.lon}?q=${state.lat},${state.lon}(${Uri.encode(state.placeName)})"
                )
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, noMapMessage, Toast.LENGTH_SHORT).show()
                }
            },
            onSpeak = viewModel::onSpeak,
            onAddToNotebook = viewModel::onAddToNotebook,
            onShadowingClick = onOpenShadowing,
            onObjectHuntClick = { }
        )
    }
}