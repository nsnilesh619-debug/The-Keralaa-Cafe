package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val itemId: Int
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val rating: Float,
    val content: String,
    val timeAgo: String = "Just now",
    val isCustom: Boolean = true
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val itemId: Int,
    val name: String,
    val price: Double,
    val quantity: Int,
    val isVeg: Boolean
)

@Entity(tableName = "orders")
data class OrderHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val itemsSummary: String,
    val totalAmount: Double,
    val status: String = "Ordered Successfully"
)
