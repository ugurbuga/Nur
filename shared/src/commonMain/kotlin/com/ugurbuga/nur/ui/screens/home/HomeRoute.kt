package com.ugurbuga.nur.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.nur.ui.screens.HomeScreen
import com.ugurbuga.nur.ui.viewmodel.HomeViewModel

@Composable
fun HomeRoute(
    viewModel: HomeViewModel = viewModel { HomeViewModel() },
    onOpenSettings: () -> Unit = {},
    onNavigateTab: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    HomeScreen(
        uiState = uiState,
        onOpenSettings = onOpenSettings,
        onLocationSelected = { districtId, name -> viewModel.selectLocation(districtId, name) },
        onQuickActionClick = { tabIndex -> onNavigateTab(tabIndex) }
    )
}
