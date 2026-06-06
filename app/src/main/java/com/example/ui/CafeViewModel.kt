package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CafeViewModel(private val repository: CafeRepository) : ViewModel() {

    // --- FAVORITES STATE ---
    val favoriteKeys: StateFlow<Set<Int>> = repository.favorites
        .map { list -> list.map { it.itemId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // --- REVIEWS STATE ---
    val reviews: StateFlow<List<ReviewEntity>> = repository.reviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- CART STATE ---
    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ORDERS STATE ---
    val orders: StateFlow<List<OrderHistoryEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- MENU FILTERING & SORTING STATE ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _vegFilter = MutableStateFlow("All") // "All", "Veg Only", "Non-Veg Only"
    val vegFilter = _vegFilter.asStateFlow()

    private val _sortOption = MutableStateFlow("Recommended") // "Recommended", "Price: Low to High", "Price: High to Low", "Rating"
    val sortOption = _sortOption.asStateFlow()

    // --- ORDERING OPTIONS STATE ---
    private val _serviceType = MutableStateFlow("No-contact delivery") // "Dine-in", "Drive-through", "No-contact delivery"
    val serviceType = _serviceType.asStateFlow()

    private val _tableNumber = MutableStateFlow("Table 5")
    val tableNumber = _tableNumber.asStateFlow()

    private val _deliveryAddress = MutableStateFlow("Rudra complex, PT, Ram Nagar, Korba, Chhattisgarh 495677")
    val deliveryAddress = _deliveryAddress.asStateFlow()

    private val _vehicleDetails = MutableStateFlow("White Scooter - CG-12-AB-1234")
    val vehicleDetails = _vehicleDetails.asStateFlow()

    init {
        // Prefill default reviews if empty
        viewModelScope.launch {
            repository.reviews.first().let { currentReviews ->
                if (currentReviews.isEmpty()) {
                    repository.addDefaultReview(
                        name = "Aanchal Singh",
                        rating = 5.0f,
                        content = "Food is excellent 😍\nBahoot tasty h really😘 you must go and try guys😍😍 The Ghee Podi Dosa holds authentic South Indian flavor and is perfectly crispy!\nWait time was also very minimal.",
                        timeAgo = "8 months ago"
                    )
                    repository.addDefaultReview(
                        name = "sunil mishra",
                        rating = 1.0f,
                        content = "My friend recommended this. Ordered mutton biryani for a parcel. I got chicken biryani instead. 😡😡😡 But the staff was polite when I called, they apologized and refunded.",
                        timeAgo = "a year ago"
                    )
                    repository.addDefaultReview(
                        name = "Mayank singh",
                        rating = 2.0f,
                        content = "Visited Kerala Cafe with high expectations, hoping to enjoy some authentic Kerala flavours — but unfortunately, the taste of standard items was slightly missing. However, the Sambar and Coconuts chutneys were delicious.",
                        timeAgo = "7 months ago"
                    )
                    repository.addDefaultReview(
                        name = "Ravi Shankar",
                        rating = 5.0f,
                        content = "The Ghee Podi Masala Dosa is out of this world! Pure ghee bliss. Very affordable pricing at around ₹200 per person.",
                        timeAgo = "2 weeks ago"
                    )
                }
            }
        }
    }

    // --- FILTER METHODS ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setVegFilter(filter: String) {
        _vegFilter.value = filter
    }

    fun setSortOption(option: String) {
         _sortOption.value = option
    }

    fun setServiceType(type: String) {
        _serviceType.value = type
    }

    fun setTableNumber(table: String) {
        _tableNumber.value = table
    }

    fun setDeliveryAddress(address: String) {
        _deliveryAddress.value = address
    }

    fun setVehicleDetails(details: String) {
        _vehicleDetails.value = details
    }

    // --- DERIVED MENU FLOW ---
    val filteredMenuItems: StateFlow<List<MenuItem>> = combine(
        _searchQuery,
        _selectedCategory,
        _vegFilter,
        _sortOption
    ) { query, category, veg, sort ->
        var list = MenuData.items

        // Apply Search
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }

        // Apply Category
        if (category != "All") {
            list = list.filter { it.category == category }
        }

        // Apply Veg/Non-Veg
        list = when (veg) {
            "Veg Only" -> list.filter { it.isVeg }
            "Non-Veg Only" -> list.filter { !it.isVeg }
            else -> list
        }

        // Apply Sorting
        list = when (sort) {
            "Price: Low to High" -> list.sortedBy { it.price }
            "Price: High to Low" -> list.sortedByDescending { it.price }
            "Rating" -> list.sortedByDescending { it.rating }
            else -> list // Recommended defaults to default list orders
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MenuData.items)

    // --- BOOKMARKS ---
    fun toggleFavorite(itemId: Int) {
        viewModelScope.launch {
            val favs = favoriteKeys.value
            if (favs.contains(itemId)) {
                repository.removeFavorite(itemId)
            } else {
                repository.addFavorite(itemId)
            }
        }
    }

    // --- CART METHODS ---
    fun addToCart(item: MenuItem) {
        viewModelScope.launch {
            val currentCart = cartItems.value
            val existing = currentCart.find { it.itemId == item.id }
            if (existing != null) {
                repository.addToCart(item.id, item.name, item.price, item.isVeg, existing.quantity + 1)
            } else {
                repository.addToCart(item.id, item.name, item.price, item.isVeg, 1)
            }
        }
    }

    fun decreaseQuantity(item: CartItemEntity) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                repository.addToCart(item.itemId, item.name, item.price, item.isVeg, item.quantity - 1)
            } else {
                repository.removeFromCart(item)
            }
        }
    }

    fun removeFromCart(item: CartItemEntity) {
        viewModelScope.launch {
            repository.removeFromCart(item)
        }
    }

    // --- REVIEWS METHODS ---
    fun submitReview(name: String, rating: Float, content: String) {
        viewModelScope.launch {
            repository.addReview(name, rating, content)
        }
    }

    fun deleteReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.removeReview(review)
        }
    }

    // --- ACTIONS ---
    fun checkout() {
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            val summary = items.joinToString { "${it.name} x${it.quantity}" }
            val amount = getFinalTotal(items)

            repository.placeOrder(summary, amount)
        }
    }

    // --- CALCULATION HELPER ---
    fun getFinalTotal(items: List<CartItemEntity>): Double {
        val subtotal = items.sumOf { it.price * it.quantity }
        val gst = subtotal * 0.05
        val delivery = if (_serviceType.value == "No-contact delivery") 30.0 else 0.0
        return subtotal + gst + delivery
    }
}

class CafeViewModelFactory(private val repository: CafeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CafeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CafeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
