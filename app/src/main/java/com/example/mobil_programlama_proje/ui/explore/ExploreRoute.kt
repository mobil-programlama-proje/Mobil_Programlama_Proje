package com.example.mobil_programlama_proje.ui.explore

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Keşfet ekranını ViewModel'e bağlar: durumu ViewModel'den okuyup ekrana verir,
 * ekrandaki olayları ViewModel'e iletir ve konum izni penceresini açar.
 */
@Composable
fun ExploreRoute(
    viewModel: ExploreViewModel = viewModel(factory = ExploreViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onLocationPermissionResult(granted = results.values.any { it })
    }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        ExploreScreenContent(
            state = state,
            onSelectCategory = viewModel::onCategorySelected,
            onPlaceClick = { place ->
                // Ders ekranı gelene kadar yalnızca yerin adı gösterilir
                Toast.makeText(context, place.name, Toast.LENGTH_SHORT).show()
            },
            onAddPlaceClick = {
                // Yer ekle ekranı (E4) gelince bağlanacak
            },
            onGrantPermission = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onRefresh = viewModel::onRefresh
        )
    }
}


