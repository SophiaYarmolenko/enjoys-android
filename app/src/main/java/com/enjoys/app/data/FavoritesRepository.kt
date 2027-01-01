package com.enjoys.app.data

import com.enjoys.app.data.api.RetrofitClient
import com.enjoys.app.data.auth.AuthManager
import com.enjoys.app.data.model.RestaurantSearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Singleton repository that holds the user's favorite restaurant IDs and full list.
 * Shared across ViewModels so heart-icon state stays consistent on all screens.
 */
object FavoritesRepository {

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds = _favoriteIds.asStateFlow()

    private val _favorites = MutableStateFlow<List<RestaurantSearchResult>>(emptyList())
    val favorites = _favorites.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private var loaded = false

    fun getUserId(): String? = AuthManager.getUserId()

    suspend fun loadIfNeeded() {
        if (loaded) return
        load()
    }

    suspend fun load() {
        val userId = getUserId() ?: return
        _loading.value = true
        _error.value = null
        try {
            val list = RetrofitClient.api.getFavorites(userId)
            _favorites.value = list
            _favoriteIds.value = list.map { it.id }.toSet()
            loaded = true
        } catch (e: Exception) {
            _error.value = "Could not load favorites"
        }
        _loading.value = false
    }

    suspend fun toggleFavorite(restaurantId: String) {
        val userId = getUserId() ?: return
        val currentIds = _favoriteIds.value
        if (restaurantId in currentIds) {
            // Optimistic removal
            _favoriteIds.value = currentIds - restaurantId
            _favorites.value = _favorites.value.filter { it.id != restaurantId }
            try {
                RetrofitClient.api.removeFavorite(userId, restaurantId)
            } catch (e: Exception) {
                // Rollback on failure
                _favoriteIds.value = currentIds
                load()
            }
        } else {
            // Optimistic addition
            _favoriteIds.value = currentIds + restaurantId
            try {
                RetrofitClient.api.addFavorite(userId, restaurantId)
                // Reload to get full restaurant data for the favorites list
                load()
            } catch (e: Exception) {
                // Rollback on failure
                _favoriteIds.value = currentIds
            }
        }
    }

    fun isFavorite(restaurantId: String): Boolean = restaurantId in _favoriteIds.value

    fun clear() {
        _favoriteIds.value = emptySet()
        _favorites.value = emptyList()
        _error.value = null
        _loading.value = false
        loaded = false
    }
}
