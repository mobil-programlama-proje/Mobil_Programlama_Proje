package com.example.mobil_programlama_proje.ui.admin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobil_programlama_proje.GolgeRehberApplication

/** Yönetici paneli: ViewModel'i alır, durumu ekrana, dokunmaları ViewModel'e bağlar. */
@Composable
fun AdminRoute() {
    val application = LocalContext.current.applicationContext as GolgeRehberApplication
    val viewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory(application))
    val state by viewModel.uiState.collectAsState()

    AdminScreenContent(
        state = state,
        onRefresh = viewModel::load,
        onSeed = viewModel::seedFromGithub,
        onSelectCategory = viewModel::onSelectCategory,
        onQueryChange = viewModel::onQueryChange,
        onAdd = viewModel::addEntry,
        onEdit = viewModel::editEntry,
        onDelete = viewModel::deleteEntry
    )
}