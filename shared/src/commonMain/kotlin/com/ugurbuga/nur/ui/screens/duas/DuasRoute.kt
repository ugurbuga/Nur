package com.ugurbuga.nur.ui.screens.duas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.nur.ui.screens.DuasScreen
import com.ugurbuga.nur.ui.viewmodel.DuasViewModel

@Composable
fun DuasRoute(
    viewModel: DuasViewModel = viewModel { DuasViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    DuasScreen(
        uiState = uiState,
        onSearchQueryChange = { viewModel.setSearchQuery(it) },
        onCategorySelect = { viewModel.selectCategory(it) }
    )
}
