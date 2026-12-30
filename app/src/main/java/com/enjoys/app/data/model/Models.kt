package com.enjoys.app.data.model

data class Restaurant(
    val id: String,
    val name: String,
    val type: String,
    val description: String?,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val coverPhotoUrl: String?,
    val phone: String?,
    val loyaltyEnabled: Boolean,
    val active: Boolean,
    val createdAt: String
)

data class RestaurantSearchResult(
    val id: String,
    val name: String,
    val type: String,
    val address: String,
    val coverPhotoUrl: String?,
    val distanceMeters: Double?,
    val activeDiscounts: List<DiscountSummary>
)

data class RestaurantDetail(
    val id: String,
    val name: String,
    val type: String,
    val description: String?,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val coverPhotoUrl: String?,
    val phone: String?,
    val loyaltyEnabled: Boolean,
    val workingHours: List<WorkingHoursEntry>,
    val activeDiscounts: List<DiscountSummary>,
    val createdAt: String
)

data class WorkingHoursEntry(
    val id: String,
    val dayOfWeek: Int,
    val openTime: String,
    val closeTime: String
)

data class DiscountSummary(
    val id: String,
    val name: String,
    val discountType: String,
    val value: Double?,
    val cardTypes: List<String>
)

data class MenuResponse(
    val categories: List<CategoryWithDishes>
)

data class CategoryWithDishes(
    val id: String,
    val name: String,
    val sortOrder: Int,
    val dishes: List<Dish>
)

data class Dish(
    val id: String,
    val categoryId: String,
    val name: String,
    val description: String?,
    val price: Double,
    val photoUrl: String?,
    val tags: List<String>?,
    val allergens: List<String>?,
    val ingredients: String?,
    val calories: Int?,
    val weight: Int?,
    val weightUnit: String?,
    val active: Boolean,
    val sortOrder: Int,
    val createdAt: String
)

data class LoyaltyProgress(
    val totalVisits: Int,
    val milestones: List<MilestoneProgress>,
    val nextReward: MilestoneProgress?
)

data class MilestoneProgress(
    val id: String,
    val visitNumber: Int,
    val rewardDescription: String,
    val rewardType: String,
    val rewardValue: Double?,
    val reached: Boolean
)

data class QrCodeData(
    val userId: String,
    val cardType: String,
    val qrPayload: String
)
