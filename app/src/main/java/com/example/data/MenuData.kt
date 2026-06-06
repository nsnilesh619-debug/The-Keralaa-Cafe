package com.example.data

data class MenuItem(
    val id: Int,
    val name: String,
    val price: Double,
    val category: String,
    val description: String,
    val isVeg: Boolean,
    val iconId: String,
    val rating: Float
)

object MenuData {
    val items = listOf(
        MenuItem(
            id = 1,
            name = "Ghee Podi Masala Dosa",
            price = 180.0,
            category = "Dosa Showcase",
            description = "Crispy golden crepe layered with fine podi spices and cow ghee, filled with seasoned potato masala. Served with sambar & coconut chutneys.",
            isVeg = true,
            iconId = "dosa",
            rating = 4.8f
        ),
        MenuItem(
            id = 2,
            name = "Malabar Mutton Biryani",
            price = 320.0,
            category = "Biryani Specials",
            description = "Premium short-grain Khaima rice slow-cooked with tender, spiced mutton and aromatic herbs. Authentically Malabar.",
            isVeg = false,
            iconId = "biryani",
            rating = 4.4f
        ),
        MenuItem(
            id = 3,
            name = "Classic Chicken Biryani",
            price = 240.0,
            category = "Biryani Specials",
            description = "Delectable basmati rice cooked with marinated chicken pieces, roasted onions, saffron and native spices.",
            isVeg = false,
            iconId = "chicken",
            rating = 4.5f
        ),
        MenuItem(
            id = 4,
            name = "Podi Onion Uttapam",
            price = 140.0,
            category = "Dosa Showcase",
            description = "Fluffy thick pancake topped with farm-fresh onions, green chilies, cilantro, and toasted gun powder podi.",
            isVeg = true,
            iconId = "uttapam",
            rating = 4.6f
        ),
        MenuItem(
            id = 5,
            name = "Steamed Idli Sambar",
            price = 80.0,
            category = "Vedic Breakfast",
            description = "Pillow-soft twin steamed fluffy rice cakes served with fresh coconut chutney and deep piping hot spiced sambar.",
            isVeg = true,
            iconId = "idli",
            rating = 4.7f
        ),
        MenuItem(
            id = 6,
            name = "Kerala Porotta & Veg Kurma",
            price = 150.0,
            category = "Traditional Mains",
            description = "Double layered, ultra-flaky flatbread paired with rich coconut-based garden fresh vegetable kurma.",
            isVeg = true,
            iconId = "porotta_veg",
            rating = 4.6f
        ),
        MenuItem(
            id = 7,
            name = "Kerala Porotta & Chicken Curry",
            price = 220.0,
            category = "Traditional Mains",
            description = "Two golden flaked porottas served with spicy, deep-simmered chicken pieces cooked in roasted coconut gravy.",
            isVeg = false,
            iconId = "porotta_chicken",
            rating = 4.8f
        ),
        MenuItem(
            id = 8,
            name = "South Indian Filter Coffee",
            price = 60.0,
            category = "Warm Brews",
            description = "Traditional chicory brew frothed beautifully with fresh creamy milk, served fuming in a classic brass dabarah.",
            isVeg = true,
            iconId = "coffee",
            rating = 4.9f
        ),
        MenuItem(
            id = 9,
            name = "Malabar Appam with Veg Stew",
            price = 160.0,
            category = "Traditional Mains",
            description = "Lacy-edged, bowl-shaped thin rice pancake with a puffy, cloud-like center. Served with creamy coconut milk potato stew.",
            isVeg = true,
            iconId = "appam",
            rating = 4.5f
        ),
        MenuItem(
            id = 10,
            name = "Pazham Pori (Banana Fritters)",
            price = 80.0,
            category = "Snacks & Sweets",
            description = "Traditional tea-time crispy snack of ripe plantains dipped in a light cardamom batter and golden fried.",
            isVeg = true,
            iconId = "fritter",
            rating = 4.7f
        )
    )
}
