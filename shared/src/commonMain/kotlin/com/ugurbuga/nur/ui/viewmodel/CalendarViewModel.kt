package com.ugurbuga.nur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.data.repository.PrayerRepository
import com.ugurbuga.nur.util.LocalSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class CalendarUiState(
    val yearlyPrayerTimes: List<PrayerTimeItem> = emptyList(),
    val monthlyPrayerTimes: List<PrayerTimeItem> = emptyList(),
    val selectedItem: PrayerTimeItem? = null,
    val locationName: String = "",
    val currentMonth: Int = 12, // 1..12
    val currentYear: Int = 2026,
    val todayDateStr: String = "",
    val canGoPreviousMonth: Boolean = true,
    val canGoNextMonth: Boolean = true,
    val isLoading: Boolean = false
)

class CalendarViewModel(
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val settings = LocalSettings()
    private val _uiState = MutableStateFlow(
        CalendarUiState(
            locationName = settings.getString("selected_location_name") ?: ""
        )
    )
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        initDate()
        loadData()
    }

    private fun initDate() {
        try {
            val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
            val localDate = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(TimeZone.currentSystemDefault()).date
            val d = if (localDate.day < 10) "0${localDate.day}" else "${localDate.day}"
            val m = if (localDate.month.ordinal + 1 < 10) "0${localDate.month.ordinal + 1}" else "${localDate.month.ordinal + 1}"
            val y = localDate.year
            val todayStr = "$d.$m.$y"

            _uiState.value = _uiState.value.copy(
                currentMonth = localDate.month.ordinal + 1,
                currentYear = y,
                todayDateStr = todayStr
            )
        } catch (e: Exception) {
            // Default stays 12/2026
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val districtId = settings.getString("selected_district_id")
            val locName = settings.getString("selected_location_name") ?: ""
            if (districtId.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(
                    yearlyPrayerTimes = emptyList(),
                    monthlyPrayerTimes = emptyList(),
                    selectedItem = null,
                    locationName = locName,
                    isLoading = false
                )
                return@launch
            }
            val times = repository.getYearlyPrayerTimes(districtId)

            val updatedState = _uiState.value.copy(
                yearlyPrayerTimes = times,
                locationName = locName,
                isLoading = false
            )
            _uiState.value = filterCurrentMonth(updatedState)
        }
    }

    fun selectLocation(districtId: String, name: String) {
        settings.putString("selected_district_id", districtId)
        settings.putString("selected_location_name", name)
        loadData()
    }

    private fun filterCurrentMonth(state: CalendarUiState): CalendarUiState {
        val targetMonth = if (state.currentMonth < 10) "0${state.currentMonth}" else "${state.currentMonth}"
        val targetYear = state.currentYear.toString()

        val monthlyTimes = state.yearlyPrayerTimes.filter { item ->
            val parts = item.MiladiTarihKisa.split(".")
            val m = parts.getOrNull(1) ?: ""
            val y = parts.getOrNull(2) ?: ""
            m == targetMonth && y == targetYear
        }

        val todayItem = monthlyTimes.firstOrNull { it.MiladiTarihKisa == state.todayDateStr }
            ?: monthlyTimes.firstOrNull()

        val earliestItem = state.yearlyPrayerTimes.firstOrNull()
        val latestItem = state.yearlyPrayerTimes.lastOrNull()

        val earliestParts = earliestItem?.MiladiTarihKisa?.split(".") ?: emptyList()
        val earliestM = earliestParts.getOrNull(1)?.toIntOrNull() ?: 1
        val earliestY = earliestParts.getOrNull(2)?.toIntOrNull() ?: 2026

        val latestParts = latestItem?.MiladiTarihKisa?.split(".") ?: emptyList()
        val latestM = latestParts.getOrNull(1)?.toIntOrNull() ?: 12
        val latestY = latestParts.getOrNull(2)?.toIntOrNull() ?: 2026

        val canPrev = if (state.yearlyPrayerTimes.isEmpty()) false else {
            (state.currentYear > earliestY) || (state.currentYear == earliestY && state.currentMonth > earliestM)
        }

        val canNext = if (state.yearlyPrayerTimes.isEmpty()) false else {
            (state.currentYear < latestY) || (state.currentYear == latestY && state.currentMonth < latestM)
        }

        return state.copy(
            monthlyPrayerTimes = if (monthlyTimes.isNotEmpty()) monthlyTimes else state.yearlyPrayerTimes,
            selectedItem = todayItem,
            canGoPreviousMonth = canPrev,
            canGoNextMonth = canNext
        )
    }

    fun selectMonth(monthNumber: Int) {
        val state = _uiState.value
        val newState = state.copy(currentMonth = monthNumber)
        _uiState.value = filterCurrentMonth(newState)
    }

    fun previousMonth() {
        val state = _uiState.value
        if (!state.canGoPreviousMonth) return

        var newMonth = state.currentMonth - 1
        var newYear = state.currentYear
        if (newMonth < 1) {
            newMonth = 12
            newYear--
        }
        val newState = state.copy(currentMonth = newMonth, currentYear = newYear)
        _uiState.value = filterCurrentMonth(newState)
    }

    fun nextMonth() {
        val state = _uiState.value
        if (!state.canGoNextMonth) return

        var newMonth = state.currentMonth + 1
        var newYear = state.currentYear
        if (newMonth > 12) {
            newMonth = 1
            newYear++
        }
        val newState = state.copy(currentMonth = newMonth, currentYear = newYear)
        _uiState.value = filterCurrentMonth(newState)
    }

    fun selectItem(item: PrayerTimeItem) {
        _uiState.value = _uiState.value.copy(selectedItem = item)
    }
}
