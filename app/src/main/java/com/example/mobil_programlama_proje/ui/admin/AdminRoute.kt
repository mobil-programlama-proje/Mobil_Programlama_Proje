package com.example.mobil_programlama_proje.ui.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.R

/** Yönetici paneli: üstte Liste ve Öneriler sekmeleri, altında seçili sekmenin ekranı. */
@Composable
fun AdminRoute() {
    val application = LocalContext.current.applicationContext as GolgeRehberApplication
    val viewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory(application))
    val state by viewModel.uiState.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        TabRow(selectedTabIndex = tab) {
            Tab(
                selected = tab == 0,
                onClick = {
                    if (tab != 0) {
                        tab = 0
                        // Öneriler sekmesinde liste değişmiş olabilir, güncel hâlini al
                        viewModel.load()
                    }
                },
                text = { Text(stringResource(R.string.admin_tab_list)) }
            )
            Tab(
                selected = tab == 1,
                onClick = { tab = 1 },
                text = { Text(stringResource(R.string.admin_tab_suggestions)) }
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            if (tab == 0) {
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
            } else {
                SuggestionsRoute()
            }
        }
    }
}