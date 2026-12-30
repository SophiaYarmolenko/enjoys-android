package com.enjoys.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enjoys.app.data.api.RetrofitClient
import com.enjoys.app.data.model.RestaurantSearchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    private val _results = MutableStateFlow<List<RestaurantSearchResult>>(emptyList())
    val results = _results.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private var searchJob: Job? = null

    init { search("", "All") }

    fun search(query: String, filter: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _results.value = RetrofitClient.api.searchRestaurants(
                    query = query.ifBlank { null },
                    type = if (filter == "All") null else filter.lowercase()
                )
            } catch (e: Exception) {
                _error.value = "Search failed"
            }
            _loading.value = false
        }
    }
}
