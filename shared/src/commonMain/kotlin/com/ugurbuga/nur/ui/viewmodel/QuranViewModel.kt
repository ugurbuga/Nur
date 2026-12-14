package com.ugurbuga.nur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.nur.data.model.LastReadPosition
import com.ugurbuga.nur.data.model.Surah
import com.ugurbuga.nur.data.model.SurahDetail
import com.ugurbuga.nur.data.repository.QuranRepository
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
    val lastRead: LastReadPosition? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "Süre",
    val selectedSurahDetail: SurahDetail? = null,
    val isLoading: Boolean = false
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
}

class QuranViewModel(
    val repository: QuranRepository = QuranRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    init {
        loadData()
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

    fun openSurahDetail(surahNumber: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val detail = repository.getSurahDetail(surahNumber)
            val lastRead = LastReadPosition(
                surahNumber = detail.surah.number,
                surahName = detail.surah.englishName,
                ayahNumber = 1,
                progressPercentage = 5
            )
            _uiState.value = _uiState.value.copy(
                selectedSurahDetail = detail,
                lastRead = lastRead,
                isLoading = false
            )
        }
    }

    fun closeSurahDetail() {
        _uiState.value = _uiState.value.copy(selectedSurahDetail = null)
    }
}
