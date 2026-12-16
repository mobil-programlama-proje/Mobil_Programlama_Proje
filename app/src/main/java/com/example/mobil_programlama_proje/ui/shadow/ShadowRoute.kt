package com.example.mobil_programlama_proje.ui.shadow

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Gölge çalışması ekranını ViewModel'e bağlar ve mikrofon iznini yönetir.
 * İzin yoksa mikrofona ilk basışta izin penceresi açılır; izin verilirse dinleme hemen başlar.
 */
@Composable
fun ShadowRoute(
    onBack: () -> Unit,
    viewModel: ShadowViewModel = viewModel(factory = ShadowViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Kaç kez reddedildi? Android iki retten sonra izin penceresini bir daha göstermez.
    var deniedCount by rememberSaveable { mutableIntStateOf(0) }

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onMicPermissionResult(granted)
        if (granted) viewModel.onMicClick() else deniedCount++
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        ShadowScreenContent(
            state = state,
            onBack = onBack,
            onListenClick = viewModel::onListenClick,
            onMicClick = {
                if (hasMicPermission()) viewModel.onMicClick()
                else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onRetry = viewModel::onRetry,
            onNextSentence = viewModel::onNextSentence,
            onFinish = onBack,
            onGrantPermission = {
                when {
                    // Ayarlardan izin verip döndüyse
                    hasMicPermission() -> viewModel.onMicPermissionResult(true)
                    // İki kez reddedildiyse pencere açılmaz; uygulamanın ayar sayfasını aç
                    deniedCount >= 2 -> context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                    else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        )
    }
}