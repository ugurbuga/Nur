package com.ugurbuga.nur.ui.screens.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.nur.ui.screens.CalendarScreen
import com.ugurbuga.nur.ui.viewmodel.CalendarViewModel

@Composable
fun CalendarRoute(
    viewModel: CalendarViewModel = viewModel { CalendarViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    CalendarScreen(
        uiState = uiState,
        onPreviousMonth = { viewModel.previousMonth() },
        onNextMonth = { viewModel.nextMonth() },
        onMonthSelect = { monthNumber -> viewModel.selectMonth(monthNumber) },
        onItemSelect = { item -> viewModel.selectItem(item) },
        onLocationSelected = { districtId, name -> viewModel.selectLocation(districtId, name) }
    )
}
