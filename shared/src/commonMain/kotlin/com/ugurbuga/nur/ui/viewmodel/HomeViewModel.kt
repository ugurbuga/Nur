package com.ugurbuga.nur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.nur.data.model.City
import com.ugurbuga.nur.data.model.Country
import com.ugurbuga.nur.data.model.DailyContent
import com.ugurbuga.nur.data.model.District
import com.ugurbuga.nur.data.model.PrayerTimeItem
import com.ugurbuga.nur.data.repository.PrayerRepository
import com.ugurbuga.nur.data.repository.QuranRepository
import com.ugurbuga.nur.util.LocalSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class HomeUiState(
    val locationName: String = "",
    val selectedDistrictId: String? = null,
    val todayPrayerTimes: PrayerTimeItem? = null,
    val tomorrowPrayerTimes: PrayerTimeItem? = null,
    val monthlyPrayerTimes: List<PrayerTimeItem> = emptyList(),
    val dailyVerse: DailyContent? = null,
    val dailyDua: DailyContent? = null,
    val isLoading: Boolean = false
)

class HomeViewModel(
    private val repository: PrayerRepository = PrayerRepository(),
    private val quranRepository: QuranRepository = QuranRepository()
) : ViewModel() {

    private val settings = LocalSettings()

    private val _uiState = MutableStateFlow(
        HomeUiState(
            selectedDistrictId = settings.getString("selected_district_id"),
            locationName = settings.getString("selected_location_name") ?: ""
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun getTodayFormatted(): String {
        val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
        val localDate = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(TimeZone.currentSystemDefault()).date
        val dayInt = localDate.day
        val monthInt = localDate.month.ordinal + 1
        val d = if (dayInt < 10) "0$dayInt" else "$dayInt"
        val m = if (monthInt < 10) "0$monthInt" else "$monthInt"
        val y = localDate.year
        return "$d.$m.$y"
    }

    private fun getTomorrowFormatted(): String {
        val tomorrowMs = kotlin.time.Clock.System.now().toEpochMilliseconds() + 86400000L
        val localDate = Instant.fromEpochMilliseconds(tomorrowMs).toLocalDateTime(TimeZone.currentSystemDefault()).date
        val dayInt = localDate.day
        val monthInt = localDate.month.ordinal + 1
        val d = if (dayInt < 10) "0$dayInt" else "$dayInt"
        val m = if (monthInt < 10) "0$monthInt" else "$monthInt"
        val y = localDate.year
        return "$d.$m.$y"
    }

    private fun findTodayAndTomorrow(times: List<PrayerTimeItem>): Pair<PrayerTimeItem?, PrayerTimeItem?> {
        if (times.isEmpty()) return Pair(null, null)
        val todayStr = try { getTodayFormatted() } catch (e: Exception) { "" }
        val tomorrowStr = try { getTomorrowFormatted() } catch (e: Exception) { "" }

        val todayItem = times.firstOrNull { it.MiladiTarihKisa == todayStr } ?: times.firstOrNull()
        val tomorrowItem = times.firstOrNull { it.MiladiTarihKisa == tomorrowStr } ?: times.getOrNull(1)

        return Pair(todayItem, tomorrowItem)
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val districtId = settings.getString("selected_district_id")
            val locName = settings.getString("selected_location_name") ?: ""
            _uiState.value = _uiState.value.copy(selectedDistrictId = districtId, locationName = locName)

            val times = if (!districtId.isNullOrEmpty()) repository.getPrayerTimes(districtId) else emptyList()
            val (todayItem, tomorrowItem) = findTodayAndTomorrow(times)

            val dynamicVerse = quranRepository.fetchDailyVerse()
            val dynamicDua = quranRepository.fetchDailyDua()

            _uiState.value = _uiState.value.copy(
                locationName = locName,
                selectedDistrictId = districtId,
                monthlyPrayerTimes = times,
                todayPrayerTimes = todayItem,
                tomorrowPrayerTimes = tomorrowItem,
                dailyVerse = dynamicVerse,
                dailyDua = dynamicDua,
                isLoading = false
            )
        }
    }

    fun selectLocation(districtId: String, name: String) {
        viewModelScope.launch {
            settings.putString("selected_district_id", districtId)
            settings.putString("selected_location_name", name)

            _uiState.value = _uiState.value.copy(isLoading = true, selectedDistrictId = districtId, locationName = name)
            val times = repository.getPrayerTimes(districtId)
            val (todayItem, tomorrowItem) = findTodayAndTomorrow(times)

            _uiState.value = _uiState.value.copy(
                locationName = name,
                selectedDistrictId = districtId,
                monthlyPrayerTimes = times,
                todayPrayerTimes = todayItem,
                tomorrowPrayerTimes = tomorrowItem,
                isLoading = false
            )
        }
    }

    suspend fun fetchCountries(): List<Country> = repository.fetchCountries()
    suspend fun fetchCities(countryId: String): List<City> = repository.fetchCities(countryId)
    suspend fun fetchDistricts(cityId: String): List<District> = repository.fetchDistricts(cityId)
}
