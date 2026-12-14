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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

data class HomeUiState(
    val locationName: String = "",
    val selectedDistrictId: String? = null,
    val todayPrayerTimes: PrayerTimeItem? = null,
    val tomorrowPrayerTimes: PrayerTimeItem? = null,
    val monthlyPrayerTimes: List<PrayerTimeItem> = emptyList(),
    val dailyVerse: DailyContent? = null,
    val isLoading: Boolean = false
)

class HomeViewModel(
    private val repository: PrayerRepository = PrayerRepository(),
    private val quranRepository: QuranRepository = QuranRepository()
) : ViewModel() {

    private val settings = LocalSettings()
    private val jsonFormatter = Json { ignoreUnknownKeys = true; isLenient = true }

    private val _uiState = MutableStateFlow(
        HomeUiState(
            selectedDistrictId = settings.getString("selected_district_id"),
            locationName = settings.getString("selected_location_name") ?: ""
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
        loadDailyVerse()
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

        val todayItem = times.firstOrNull { it.gregorianDateShort == todayStr }
        val tomorrowItem = times.firstOrNull { it.gregorianDateShort == tomorrowStr }

        return Pair(todayItem, tomorrowItem)
    }

    private fun loadCachedTimes(districtId: String): List<PrayerTimeItem> {
        val cachedStr = settings.getString("cached_prayer_times_$districtId")
        if (cachedStr.isNullOrEmpty()) return emptyList()
        return try {
            jsonFormatter.decodeFromString(ListSerializer(PrayerTimeItem.serializer()), cachedStr)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveCachedTimes(districtId: String, times: List<PrayerTimeItem>) {
        if (times.isEmpty()) return
        try {
            val jsonStr = jsonFormatter.encodeToString(ListSerializer(PrayerTimeItem.serializer()), times)
            settings.putString("cached_prayer_times_$districtId", jsonStr)
        } catch (_: Exception) {}
    }

    fun loadData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            val districtId = settings.getString("selected_district_id")
            val locName = settings.getString("selected_location_name") ?: ""

            // 1. Check if location is selected
            if (districtId.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(
                    selectedDistrictId = null,
                    locationName = "",
                    todayPrayerTimes = null,
                    tomorrowPrayerTimes = null,
                    monthlyPrayerTimes = emptyList(),
                    isLoading = false
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                selectedDistrictId = districtId,
                locationName = locName,
                isLoading = true
            )

            // 2. Check cached prayer times
            var times = loadCachedTimes(districtId)
            var (todayItem, tomorrowItem) = findTodayAndTomorrow(times)

            // 3. Check if cached data has both today AND tomorrow items. If either is missing, fetch from API!
            val needsNetworkFetch = forceRefresh || times.isEmpty() || todayItem == null || tomorrowItem == null

            if (needsNetworkFetch) {
                val apiTimes = repository.getPrayerTimes(districtId)
                if (apiTimes.isNotEmpty()) {
                    times = apiTimes
                    saveCachedTimes(districtId, times)
                    val updatedPairs = findTodayAndTomorrow(times)
                    todayItem = updatedPairs.first
                    tomorrowItem = updatedPairs.second
                }
            }

            _uiState.value = _uiState.value.copy(
                locationName = locName,
                selectedDistrictId = districtId,
                monthlyPrayerTimes = times,
                todayPrayerTimes = todayItem,
                tomorrowPrayerTimes = tomorrowItem,
                isLoading = false
            )
        }
    }

    fun loadDailyVerse() {
        viewModelScope.launch {
            val dynamicVerse = quranRepository.fetchDailyVerse()
            _uiState.value = _uiState.value.copy(dailyVerse = dynamicVerse)
        }
    }

    fun selectLocation(districtId: String, name: String) {
        viewModelScope.launch {
            val oldDistrictId = settings.getString("selected_district_id")
            if (!oldDistrictId.isNullOrEmpty()) {
                settings.putString("cached_prayer_times_$oldDistrictId", "")
            }

            settings.putString("selected_district_id", districtId)
            settings.putString("selected_location_name", name)

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                selectedDistrictId = districtId,
                locationName = name,
                todayPrayerTimes = null,
                tomorrowPrayerTimes = null,
                monthlyPrayerTimes = emptyList()
            )

            val times = repository.getPrayerTimes(districtId)
            saveCachedTimes(districtId, times)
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
