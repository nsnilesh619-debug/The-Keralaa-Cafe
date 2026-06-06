package com.example.data

import kotlinx.coroutines.flow.Flow

class CafeRepository(private val cafeDao: CafeDao) {

    val favorites: Flow<List<FavoriteEntity>> = cafeDao.getAllFavorites()
    val reviews: Flow<List<ReviewEntity>> = cafeDao.getAllReviews()
    val cartItems: Flow<List<CartItemEntity>> = cafeDao.getCartItems()
    val orders: Flow<List<OrderHistoryEntity>> = cafeDao.getAllOrders()

    suspend fun addFavorite(itemId: Int) {
        cafeDao.insertFavorite(FavoriteEntity(itemId))
    }

    suspend fun removeFavorite(itemId: Int) {
        cafeDao.deleteFavoriteById(itemId)
    }

    suspend fun addReview(name: String, rating: Float, content: String) {
        cafeDao.insertReview(
            ReviewEntity(
                authorName = name,
                rating = rating,
                content = content,
                timeAgo = "Just now",
                isCustom = true
            )
        )
    }

    suspend fun addDefaultReview(name: String, rating: Float, content: String, timeAgo: String) {
        cafeDao.insertReview(
            ReviewEntity(
                authorName = name,
                rating = rating,
                content = content,
                timeAgo = timeAgo,
                isCustom = false
            )
        )
    }

    suspend fun removeReview(review: ReviewEntity) {
        cafeDao.deleteReview(review)
    }

    suspend fun addToCart(itemId: Int, name: String, price: Double, isVeg: Boolean, quantity: Int = 1) {
        cafeDao.insertCartItem(
            CartItemEntity(
                itemId = itemId,
                name = name,
                price = price,
                quantity = quantity,
                isVeg = isVeg
            )
        )
    }

    suspend fun removeFromCart(item: CartItemEntity) {
        cafeDao.deleteCartItem(item)
    }

    suspend fun clearCart() {
        cafeDao.clearCart()
    }

    suspend fun placeOrder(itemsSummary: String, totalAmount: Double) {
        cafeDao.insertOrder(
            OrderHistoryEntity(
                itemsSummary = itemsSummary,
                totalAmount = totalAmount,
                status = "Preparing your meal 🍳"
            )
        )
        cafeDao.clearCart()
    }
}
