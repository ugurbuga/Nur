package com.ugurbuga.nur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.nur.data.model.City
import com.ugurbuga.nur.data.model.Country
import com.ugurbuga.nur.data.model.District
import com.ugurbuga.nur.data.repository.PrayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LocationSelectionUiState(
    val step: Int = 1, // 1: Country, 2: City, 3: District
    val countries: List<Country> = emptyList(),
    val cities: List<City> = emptyList(),
    val districts: List<District> = emptyList(),
    val selectedCountry: Country? = null,
    val selectedCity: City? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false
) {
    val filteredCountries: List<Country>
        get() = countries.filter { searchQuery.isEmpty() || it.UlkeAdi.contains(searchQuery, ignoreCase = true) }

    val filteredCities: List<City>
        get() = cities.filter { searchQuery.isEmpty() || it.SehirAdi.contains(searchQuery, ignoreCase = true) }

    val filteredDistricts: List<District>
        get() = districts.filter { searchQuery.isEmpty() || it.IlceAdi.contains(searchQuery, ignoreCase = true) }
}

class LocationSelectionViewModel(
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationSelectionUiState())
    val uiState: StateFlow<LocationSelectionUiState> = _uiState.asStateFlow()

    init {
        loadCountries()
    }

    fun resetToInitialStep() {
        _uiState.value = _uiState.value.copy(
            step = 1,
            selectedCountry = null,
            selectedCity = null,
            searchQuery = ""
        )
        if (_uiState.value.countries.isEmpty()) {
            loadCountries()
        }
    }

    fun loadCountries() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, step = 1, searchQuery = "")
            val countries = repository.fetchCountries()
            _uiState.value = _uiState.value.copy(countries = countries, isLoading = false)
        }
    }

    fun selectCountry(country: Country) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, selectedCountry = country, step = 2, searchQuery = "")
            val cities = repository.fetchCities(country.UlkeID)
            _uiState.value = _uiState.value.copy(cities = cities, isLoading = false)
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, selectedCity = city, step = 3, searchQuery = "")
            val districts = repository.fetchDistricts(city.SehirID)
            _uiState.value = _uiState.value.copy(districts = districts, isLoading = false)
        }
    }

    fun goToStep(step: Int) {
        _uiState.value = _uiState.value.copy(step = step, searchQuery = "")
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }
}
