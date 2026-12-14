package com.ugurbuga.nur.ui.screens.quran

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.nur.ui.viewmodel.QuranViewModel

@Composable
fun QuranRoute(
    viewModel: QuranViewModel = viewModel { QuranViewModel() },
    onSurahClick: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    QuranScreen(
        uiState = uiState,
        onSearchQueryChange = { viewModel.setSearchQuery(it) },
        onFilterSelect = { viewModel.setSelectedFilter(it) },
        onToggleFavorite = { viewModel.toggleFavoriteSurah(it) },
        onSurahClick = onSurahClick
    )
}
