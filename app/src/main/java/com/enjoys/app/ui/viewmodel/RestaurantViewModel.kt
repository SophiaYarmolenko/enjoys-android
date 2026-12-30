package com.enjoys.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enjoys.app.data.api.RetrofitClient
import com.enjoys.app.data.model.RestaurantDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RestaurantViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val restaurantId: String = savedStateHandle["id"] ?: ""

    private val _restaurant = MutableStateFlow<RestaurantDetail?>(null)
    val restaurant = _restaurant.asStateFlow()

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
                _restaurant.value = RetrofitClient.api.getRestaurant(restaurantId)
            } catch (e: Exception) {
                _error.value = "Could not load restaurant"
            }
            _loading.value = false
        }
    }
}
