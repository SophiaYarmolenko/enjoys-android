package com.enjoys.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enjoys.app.data.FavoritesRepository
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {

    val favorites = FavoritesRepository.favorites
    val favoriteIds = FavoritesRepository.favoriteIds
    val loading = FavoritesRepository.loading
    val error = FavoritesRepository.error

    init {
        viewModelScope.launch {
            FavoritesRepository.loadIfNeeded()
        }
    }

    fun load() {
        viewModelScope.launch {
            FavoritesRepository.load()
        }
    }

    fun toggleFavorite(restaurantId: String) {
        viewModelScope.launch {
            FavoritesRepository.toggleFavorite(restaurantId)
        }
    }

    fun removeFavorite(restaurantId: String) {
        viewModelScope.launch {
            FavoritesRepository.toggleFavorite(restaurantId)
        }
    }
}
