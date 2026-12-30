package com.enjoys.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enjoys.app.data.api.RetrofitClient
import com.enjoys.app.data.model.RestaurantSearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val _nearby = MutableStateFlow<List<RestaurantSearchResult>>(emptyList())
    val nearby = _nearby.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _nearby.value = RetrofitClient.api.searchRestaurants(
                    lat = 50.06, lng = 19.94, size = 10
                )
            } catch (e: Exception) {
                _error.value = "Could not load restaurants"
            }
            _loading.value = false
        }
    }
}
