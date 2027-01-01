package com.enjoys.app.data.api

import com.enjoys.app.BuildConfig
import com.enjoys.app.data.model.*
import retrofit2.http.*

interface ApiService {

    @GET("mobile/restaurants/search")
    suspend fun searchRestaurants(
        @Query("q") query: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radius") radius: Int = 5000,
        @Query("type") type: String? = null,
        @Query("cardType") cardType: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): List<RestaurantSearchResult>

    @GET("mobile/restaurants/{id}")
    suspend fun getRestaurant(@Path("id") id: String): RestaurantDetail

    @GET("mobile/restaurants/{id}/menu")
    suspend fun getMenu(@Path("id") id: String): MenuResponse

    @GET("mobile/restaurants/{id}/loyalty")
    suspend fun getLoyaltyProgress(
        @Path("id") id: String,
        @Header("X-User-Id") userId: String
    ): LoyaltyProgress

    @GET("mobile/qrcode")
    suspend fun getQrCode(
        @Header("X-User-Id") userId: String,
        @Query("cardType") cardType: String
    ): QrCodeData

    @GET("mobile/favorites")
    suspend fun getFavorites(
        @Header("X-User-Id") userId: String
    ): List<RestaurantSearchResult>

    @POST("mobile/favorites/{restaurantId}")
    suspend fun addFavorite(
        @Header("X-User-Id") userId: String,
        @Path("restaurantId") restaurantId: String
    )

    @DELETE("mobile/favorites/{restaurantId}")
    suspend fun removeFavorite(
        @Header("X-User-Id") userId: String,
        @Path("restaurantId") restaurantId: String
    )

    companion object {
        // Debug builds use emulator localhost proxy; release builds use production
        val BASE_URL: String = BuildConfig.API_BASE_URL
    }
}
