package com.ugurbuga.nur.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.ugurbuga.nur.data.model.DuaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DuasUiState(
    val duas: List<DuaItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "Tümü",
    val categories: List<String> = listOf("Tümü", "Bağışlanma ve İyilik", "Hidayet ve İstikamet", "Tövbe ve Bağışlanma", "İlim", "İnşirah ve Rahatlık", "Aile ve Nesil"),
    val isLoading: Boolean = false
) {
    val filteredDuas: List<DuaItem>
        get() = duas.filter { dua ->
            (selectedCategory == "Tümü" || dua.category == selectedCategory) &&
                    (searchQuery.isEmpty() || dua.title.contains(searchQuery, ignoreCase = true) || dua.turkishText.contains(searchQuery, ignoreCase = true))
        }
}

class DuasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DuasUiState())
    val uiState: StateFlow<DuasUiState> = _uiState.asStateFlow()

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }
}
