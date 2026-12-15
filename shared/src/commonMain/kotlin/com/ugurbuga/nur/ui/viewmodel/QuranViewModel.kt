package com.ugurbuga.nur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.nur.data.model.LastReadPosition
import com.ugurbuga.nur.data.model.Surah
import com.ugurbuga.nur.data.model.SurahDetail
import com.ugurbuga.nur.data.repository.QuranRepository
import com.ugurbuga.nur.util.LocalSettings
import com.ugurbuga.nur.util.SettingsKeys
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

fun normalizeForSearch(text: String): String {
    if (text.isEmpty()) return ""
    val sb = StringBuilder()
    for (char in text) {
        val mapped = when (char) {
            'â', 'Â', 'a', 'A' -> 'a'
            'î', 'Î', 'i', 'İ', 'ı', 'I' -> 'i'
            'û', 'Û', 'u', 'Ü', 'ü', 'U' -> 'u'
            'ş', 'Ş', 's', 'S' -> 's'
            'ç', 'Ç', 'c', 'C' -> 'c'
            'ğ', 'Ğ', 'g', 'G' -> 'g'
            'ö', 'Ö', 'o', 'O' -> 'o'
            '-', '\'', '’', ' ', '`' -> ' '
            else -> char.lowercaseChar()
        }
        sb.append(mapped)
    }
    return sb.toString().replace("\\s+".toRegex(), " ").trim()
}

data class QuranUiState(
    val surahs: List<Surah> = emptyList(),
    val favoriteSurahNumbers: Set<Int> = emptySet(),
    val lastRead: LastReadPosition? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "Süre",
    val selectedSurahDetail: SurahDetail? = null,
    val targetAyahNumber: Int = 1,
    val isLoading: Boolean = false,
    val isDetailLoading: Boolean = false
) {
    val filteredSurahs: List<Surah>
        get() = if (searchQuery.isBlank()) surahs else {
            val normalizedQuery = normalizeForSearch(searchQuery)
            surahs.filter { surah ->
                surah.number.toString() == searchQuery.trim() ||
                        normalizeForSearch(surah.translationName).contains(normalizedQuery) ||
                        normalizeForSearch(surah.englishName).contains(normalizedQuery) ||
                        normalizeForSearch(surah.arabicName).contains(normalizedQuery)
            }
        }

    val favoriteSurahs: List<Surah>
        get() = surahs.filter { it.number in favoriteSurahNumbers }
}

class QuranViewModel(
    val repository: QuranRepository = QuranRepository()
) : ViewModel() {

    private val settings = LocalSettings()
    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    init {
        loadData()
        loadFavorites()
    }

    private fun loadFavorites() {
        val savedStr = settings.getString(SettingsKeys.KEY_FAVORITE_SURAH_NUMBERS) ?: ""
        val favs = savedStr.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        _uiState.value = _uiState.value.copy(favoriteSurahNumbers = favs)
    }

    fun toggleFavoriteSurah(surahNumber: Int) {
        val currentFavs = _uiState.value.favoriteSurahNumbers.toMutableSet()
        if (currentFavs.contains(surahNumber)) {
            currentFavs.remove(surahNumber)
        } else {
            currentFavs.add(surahNumber)
        }
        _uiState.value = _uiState.value.copy(favoriteSurahNumbers = currentFavs)
        settings.putString(SettingsKeys.KEY_FAVORITE_SURAH_NUMBERS, currentFavs.joinToString(","))
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val surahs = repository.getSurahs()
            _uiState.value = _uiState.value.copy(
                surahs = surahs,
                isLoading = false
            )
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setSelectedFilter(filter: String) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    fun openSurahDetail(surahNumber: Int, targetAyahNumber: Int = 1) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDetailLoading = true,
                targetAyahNumber = targetAyahNumber
            )
            val detail = repository.getSurahDetail(surahNumber)
            val lastRead = LastReadPosition(
                surahNumber = detail.surah.number,
                surahName = detail.surah.englishName,
                ayahNumber = targetAyahNumber,
                progressPercentage = 5
            )
            _uiState.value = _uiState.value.copy(
                selectedSurahDetail = detail,
                lastRead = lastRead,
                isDetailLoading = false
            )
        }
    }

    fun closeSurahDetail() {
        _uiState.value = _uiState.value.copy(selectedSurahDetail = null)
    }
}
