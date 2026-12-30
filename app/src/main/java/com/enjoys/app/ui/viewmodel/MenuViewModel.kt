package com.enjoys.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enjoys.app.data.api.RetrofitClient
import com.enjoys.app.data.model.MenuResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MenuViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val restaurantId: String = savedStateHandle["id"] ?: ""

    private val _menu = MutableStateFlow<MenuResponse?>(null)
    val menu = _menu.asStateFlow()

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
                _menu.value = RetrofitClient.api.getMenu(restaurantId)
            } catch (e: Exception) {
                _error.value = "Could not load menu"
            }
            _loading.value = false
        }
    }
}
