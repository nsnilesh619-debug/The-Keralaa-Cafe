package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.ui.CafeViewModel
import com.example.ui.theme.*
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CafeViewModel) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Overview") }

    // Collect States Reactively
    val favoriteKeys by viewModel.favoriteKeys.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val vegFilter by viewModel.vegFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val filteredMenu by viewModel.filteredMenuItems.collectAsStateWithLifecycle()

    // Dialog state
    var showReviewDialog by remember { mutableStateOf(false) }

    val primaryColor = BentoGreen
    val secondaryColor = BentoOrange

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BentoBg,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BentoBg,
                        titleContentColor = BentoText
                    ),
                    title = {
                        Column {
                            Text(
                                text = "The Keralaa Cafe",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = BentoText
                            )
                            Text(
                                text = "थे केरला कैफे · Korba, Chhattisgarh",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoText.copy(alpha = 0.6f)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            modifier = Modifier.testTag("action_call_button"),
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:07000159796")
                                }
                                context.startActivity(dialIntent)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call Restaurant",
                                tint = BentoGreen
                            )
                        }
                    }
                )
                // Premium, clean Bento line divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.Black.copy(alpha = 0.05f))
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = cartItems.isNotEmpty() && activeTab != "Cart",
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    shadowElevation = 12.dp,
                    color = BentoText, // Sleek premium charcoal bottom bar
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    val itemCount = cartItems.sumOf { it.quantity }
                    val totalSum = viewModel.getFinalTotal(cartItems)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart Info",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "$itemCount Items Selected",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Total: ₹${String.format(Locale.US, "%.2f", totalSum)}",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Button(
                            modifier = Modifier.testTag("floating_view_cart_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BentoGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            onClick = { activeTab = "Cart" }
                        ) {
                            Text("View Cart", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            StickyTabsRow(
                activeTab = activeTab,
                cartCount = cartItems.sumOf { it.quantity },
                onTabSelected = { activeTab = it }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                    },
                    label = "TabTransition"
                ) { currentTab ->
                    when (currentTab) {
                        "Overview" -> {
                            OverviewTab(
                                context = context,
                                ratingString = "3.7",
                                reviewCountString = "101 reviews",
                                phoneDisplay = "070001 59796",
                                addressDisplay = "Rudra complex, PT, Ram Nagar, Ravi Shankar Nagar, Korba, Chhattisgarh 495677",
                                onMenuRequested = { activeTab = "Menu" }
                            )
                        }
                        "Menu" -> {
                            MenuTab(
                                filteredList = filteredMenu,
                                search = searchQuery,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                activeCategory = selectedCategory,
                                onCategorySelected = { viewModel.setSelectedCategory(it) },
                                vegSelection = vegFilter,
                                onVegSelected = { viewModel.setVegFilter(it) },
                                sortSelection = sortOption,
                                onSortSelected = { viewModel.setSortOption(it) },
                                favoriteSet = favoriteKeys,
                                onToggleFav = { viewModel.toggleFavorite(it) },
                                onAddToCart = { viewModel.addToCart(it) }
                            )
                        }
                        "Reviews" -> {
                            ReviewsTab(
                                reviewsList = reviews,
                                onWriteReviewClicked = { showReviewDialog = true },
                                onDeleteReview = { viewModel.deleteReview(it) }
                            )
                        }
                        "Cart" -> {
                            CartTab(
                                cartList = cartItems,
                                ordersHistory = orders,
                                serviceType = viewModel.serviceType.collectAsStateWithLifecycle().value,
                                onServiceTypeChanged = { viewModel.setServiceType(it) },
                                tableNumber = viewModel.tableNumber.collectAsStateWithLifecycle().value,
                                onTableNumberChanged = { viewModel.setTableNumber(it) },
                                deliveryAddress = viewModel.deliveryAddress.collectAsStateWithLifecycle().value,
                                onDeliveryAddressChanged = { viewModel.setDeliveryAddress(it) },
                                vehicleDetails = viewModel.vehicleDetails.collectAsStateWithLifecycle().value,
                                onVehicleDetailsChanged = { viewModel.setVehicleDetails(it) },
                                onDecrease = { viewModel.decreaseQuantity(it) },
                                onIncrease = { viewModel.addToCart(MenuItem(it.itemId, it.name, it.price, "", "", it.isVeg, "", 0f)) },
                                onRemoveItem = { viewModel.removeFromCart(it) },
                                finalTotal = viewModel.getFinalTotal(cartItems),
                                onCheckout = {
                                    viewModel.checkout()
                                    Toast.makeText(context, "Order Placed Successfully (Simulated)!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showReviewDialog) {
        WriteReviewDialog(
            onDismiss = { showReviewDialog = false },
            onSubmit = { author, score, text ->
                viewModel.submitReview(author, score, text)
                showReviewDialog = false
                activeTab = "Reviews"
            }
        )
    }
}

@Composable
fun StickyTabsRow(
    activeTab: String,
    cartCount: Int,
    onTabSelected: (String) -> Unit
) {
    val tabTitles = listOf("Overview", "Menu", "Reviews", "Cart")
    
    TabRow(
        selectedTabIndex = tabTitles.indexOf(activeTab),
        containerColor = BentoBg,
        contentColor = BentoGreen,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[tabTitles.indexOf(activeTab)]),
                color = BentoOrange
            )
        }
    ) {
        tabTitles.forEach { title ->
            val selected = activeTab == title
            Tab(
                selected = selected,
                modifier = Modifier.testTag("tab_${title.lowercase()}"),
                onClick = { onTabSelected(title) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = title,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (selected) BentoGreen else BentoText.copy(alpha = 0.6f)
                        )
                        if (title == "Cart" && cartCount > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(BentoOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cartCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun OverviewTab(
    context: android.content.Context,
    ratingString: String,
    reviewCountString: String,
    phoneDisplay: String,
    addressDisplay: String,
    onMenuRequested: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BentoBg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // 1. Hero Bento Card (Asymmetric 32dp nested container)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(180.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = BentoGreen),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background image safely cropped internally
                Image(
                    painter = painterResource(id = R.drawable.banner_kerala_cafe),
                    contentDescription = "The Keralaa Cafe feast banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Backdrop scrim gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                            )
                        )
                )

                // Rating overlay in top right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = ratingString,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Header & Service chips at bottom of hero card
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "SOUTH INDIAN · KORBA",
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Taste of Kerala",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 30.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Dine-in", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Delivery", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 2. Bento Grid Items (Address + Status + Price + Best Seller)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Address block (Full Width bento card)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val mapUri = Uri.parse("geo:22.3551,82.7231?q=" + Uri.encode(addressDisplay))
                        val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                        context.startActivity(mapIntent)
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoCardSoftSand),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(BentoGreen, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ADDRESS",
                            color = BentoGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = addressDisplay,
                            color = BentoText.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Grid Row of two medium rectangles
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Status Bento
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardLightGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "STATUS",
                            color = BentoGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Column {
                            Text(
                                text = "Open Now",
                                color = BentoText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Closes 11:00 PM",
                                color = BentoText.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Price Bento
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardLightOrange),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "AVERAGE COST",
                            color = BentoOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        )
                        Column {
                            Text(
                                text = "₹200–400",
                                color = BentoText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Per person",
                                color = BentoText.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Best Seller popular dish bento block
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMenuRequested() },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoCardSoftSand),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(BentoGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            Text("🥘", fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "BEST SELLER",
                                color = BentoGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Ghee Podi Masala Dosa",
                                color = BentoText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .background(BentoGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "MUST TRY",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Contact & Reservation Bento bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable {
                    val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneDisplay.replace(" ", "")))
                    context.startActivity(dial)
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardSoftSand),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(BentoGreen, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Phone call",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "PHONE RESERVATION",
                            color = BentoGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = phoneDisplay,
                            color = BentoText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                IconButton(
                    onClick = {
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Dine at The Keralaa Cafe, Korba. Contact: $phoneDisplay")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share"))
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share address",
                        tint = BentoOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Live popularity chart stats bento block
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardSoftSand),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "POPULAR TIMES",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = BentoGreen,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Saturdays Traffic Peak",
                            fontSize = 11.sp,
                            color = BentoText.copy(alpha = 0.5f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(BentoGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Live: Peaceful 🌿",
                            fontSize = 11.sp,
                            color = BentoGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                PopularTimesChart()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Chef Ghee Podi Special Promo (CTA)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onMenuRequested() },
            colors = CardDefaults.cardColors(containerColor = BentoText),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chef's Ghee Podi Special",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Crispy dosas layered with spicy podi and pure cow ghee.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    Button(
                        modifier = Modifier.testTag("promo_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoGreen),
                        shape = RoundedCornerShape(12.dp),
                        onClick = onMenuRequested
                    ) {
                        Text("ORDER ONLINE NOW", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("🍛", fontSize = 48.sp)
            }
        }
    }
}

@Composable
fun ServiceChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        ),
        modifier = Modifier.padding(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun PopularTimesChart() {
    val times = listOf("6a", "9a", "12p", "3p", "6p", "9p", "11p")
    val heights = listOf(10, 35, 65, 50, 80, 95, 20)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        heights.zip(times).forEach { (percentage, label) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight(percentage / 100f)
                        .width(22.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.secondary,
                                    MaterialTheme.colorScheme.primary
                                )
                            )
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun MenuTab(
    filteredList: List<MenuItem>,
    search: String,
    onSearchChange: (String) -> Unit,
    activeCategory: String,
    onCategorySelected: (String) -> Unit,
    vegSelection: String,
    onVegSelected: (String) -> Unit,
    sortSelection: String,
    onSortSelected: (String) -> Unit,
    favoriteSet: Set<Int>,
    onToggleFav: (Int) -> Unit,
    onAddToCart: (MenuItem) -> Unit
) {
    val categories = listOf("All", "Dosa Showcase", "Biryani Specials", "Vedic Breakfast", "Traditional Mains", "Warm Brews", "Snacks & Sweets")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_search_input"),
                placeholder = { Text("Search dosa, biryani, filter coffee...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BentoGreen,
                    unfocusedBorderColor = BentoText.copy(alpha = 0.12f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    val vegOptions = listOf("All", "Veg Only", "Non-Veg Only")
                    vegOptions.forEach { opt ->
                        val isSel = opt == vegSelection
                        Box(
                            modifier = Modifier
                                .clickable { onVegSelected(opt) }
                                .background(
                                    if (isSel) {
                                        if (opt == "Veg Only") BentoGreen.copy(alpha = 0.15f)
                                        else BentoOrange.copy(alpha = 0.15f)
                                    } else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSel) {
                                        if (opt == "Veg Only") BentoGreen else BentoOrange
                                    } else BentoText.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("veg_toggle_${opt.replace(" ", "_").lowercase()}")
                        ) {
                            Text(
                                text = opt,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) BentoText else BentoText.copy(alpha = 0.6f)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }

                var sortExpanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(
                        onClick = { sortExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoGreen),
                        border = BorderStroke(1.dp, BentoText.copy(alpha = 0.12f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp).testTag("menu_sort_button")
                    ) {
                        Text(sortSelection, fontSize = 11.sp, color = BentoGreen)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(14.dp), tint = BentoGreen)
                    }

                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false }
                    ) {
                        val sortingRules = listOf("Recommended", "Price: Low to High", "Price: High to Low", "Rating")
                        sortingRules.forEach { rule ->
                            DropdownMenuItem(
                                modifier = Modifier.testTag("sort_rule_${rule.replace(" ", "_").lowercase()}"),
                                text = { Text(rule, fontSize = 12.sp) },
                                onClick = {
                                    onSortSelected(rule)
                                    sortExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            categories.forEach { category ->
                val selected = (category == activeCategory)
                Box(
                    modifier = Modifier
                        .clickable { onCategorySelected(category) }
                        .padding(end = 8.dp)
                        .background(
                            if (selected) BentoGreen else Color.White,
                            RoundedCornerShape(20.dp)
                        )
                        .border(
                            1.dp,
                            if (selected) BentoGreen else BentoText.copy(alpha = 0.12f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("cat_chip_${category.replace(" ", "_").lowercase()}")
                ) {
                    Text(
                        text = category,
                        color = if (selected) Color.White else BentoText.copy(alpha = 0.72f),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No Items Found 🍛",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Try adjusting your search filters.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList, key = { it.id }) { item ->
                    MenuItemCard(
                        item = item,
                        isFav = favoriteSet.contains(item.id),
                        onFavToggle = { onToggleFav(item.id) },
                        onAdd = { onAddToCart(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun MenuItemCard(
    item: MenuItem,
    isFav: Boolean,
    onFavToggle: () -> Unit,
    onAdd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("menu_item_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .size(24.dp)
                    .border(
                        BorderStroke(
                            2.dp,
                            if (item.isVeg) BentoGreen.copy(alpha = 0.6f) else Color.Red.copy(alpha = 0.6f)
                        ),
                        RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (item.isVeg) BentoGreen else Color.Red)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = BentoText
                    )
                    
                    Text(
                        text = "★ " + item.rating,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BentoOrange
                    )
                }

                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = BentoText.copy(alpha = 0.62f),
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "₹" + String.format(Locale.US, "%.0f", item.price),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = BentoGreen
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onFavToggle,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("fav_star_btn_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Add favorite",
                                tint = if (isFav) Color.Red else BentoText.copy(alpha = 0.38f),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Button(
                            shape = RoundedCornerShape(12.dp),
                            onClick = onAdd,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BentoGreen,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("add_to_cart_btn_${item.id}")
                        ) {
                            Text("ADD", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewsTab(
    reviewsList: List<ReviewEntity>,
    onWriteReviewClicked: () -> Unit,
    onDeleteReview: (ReviewEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = BentoCardSoftSand),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "3.7",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp,
                        color = BentoGreen
                    )
                    Row {
                        repeat(4) { Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(14.dp)) }
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.LightGray.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "101 Reviews",
                        fontSize = 11.sp,
                        color = BentoText.copy(alpha = 0.5f)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(80.dp)
                        .width(1.dp)
                        .background(BentoText.copy(alpha = 0.08f))
                )

                Column(
                    modifier = Modifier
                        .weight(1.5f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RatingBarItem(stars = 5, progress = 0.65f)
                    RatingBarItem(stars = 4, progress = 0.12f)
                    RatingBarItem(stars = 3, progress = 0.05f)
                    RatingBarItem(stars = 2, progress = 0.04f)
                    RatingBarItem(stars = 1, progress = 0.14f)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "User Reviews",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = BentoText
            )

            Button(
                modifier = Modifier.testTag("trigger_review_dialog_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = BentoGreen),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                onClick = onWriteReviewClicked
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Write Review", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (reviewsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 64.dp)
            ) {
                items(reviewsList, key = { it.id }) { review ->
                    ReviewCard(
                        review = review,
                        onDelete = { onDeleteReview(review) }
                    )
                }
            }
        }
    }
}

@Composable
fun RatingBarItem(stars: Int, progress: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stars.toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(8.dp))
        Spacer(modifier = Modifier.width(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = BentoOrange,
            trackColor = BentoText.copy(alpha = 0.08f),
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
fun ReviewCard(
    review: ReviewEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_card_${review.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (review.isCustom) BentoOrange.copy(alpha = 0.15f)
                                else BentoGreen.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = review.authorName.take(1).uppercase(),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (review.isCustom) BentoOrange else BentoGreen,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = review.authorName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BentoText
                        )
                        Text(
                            text = review.timeAgo,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (review.rating >= 4.0f) KeralaGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", review.rating),
                                fontWeight = FontWeight.Bold,
                                color = if (review.rating >= 4.0f) KeralaGreen else MaterialTheme.colorScheme.secondary,
                                fontSize = 11.sp
                            )
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (review.rating >= 4.0f) KeralaGreen else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    
                    if (review.isCustom) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("delete_review_btn_${review.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete review",
                                tint = Color.Red.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = review.content,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun CartTab(
    cartList: List<CartItemEntity>,
    ordersHistory: List<OrderHistoryEntity>,
    serviceType: String,
    onServiceTypeChanged: (String) -> Unit,
    tableNumber: String,
    onTableNumberChanged: (String) -> Unit,
    deliveryAddress: String,
    onDeliveryAddressChanged: (String) -> Unit,
    vehicleDetails: String,
    onVehicleDetailsChanged: (String) -> Unit,
    onDecrease: (CartItemEntity) -> Unit,
    onIncrease: (CartItemEntity) -> Unit,
    onRemoveItem: (CartItemEntity) -> Unit,
    finalTotal: Double,
    onCheckout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (cartList.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(BentoGreen.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = BentoGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Cart is Empty",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoText
                    )
                    Text(
                        text = "Add delicious items from the Menu tab!",
                        textAlign = TextAlign.Center,
                        color = BentoText.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 24.dp).padding(top = 4.dp)
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "Delicacies Selected",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BentoGreen
                )
            }

            items(cartList, key = { it.itemId }) { item ->
                CartListItemCard(
                    item = item,
                    onDecrease = { onDecrease(item) },
                    onIncrease = { onIncrease(item) },
                    onRemove = { onRemoveItem(item) }
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Fulfillment Options",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BentoGreen
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val services = listOf("No-contact delivery", "Dine-in", "Drive-through")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            services.forEach { service ->
                                val selected = service == serviceType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onServiceTypeChanged(service) }
                                        .background(
                                            if (selected) BentoGreen.copy(alpha = 0.12f) else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) BentoGreen else BentoText.copy(alpha = 0.12f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(vertical = 10.dp)
                                        .testTag("service_option_${service.replace("-", "_").replace(" ", "_").lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = service.split(" ").last(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) BentoGreen else BentoText.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        when (serviceType) {
                            "Dine-in" -> {
                                OutlinedTextField(
                                    value = tableNumber,
                                    onValueChange = onTableNumberChanged,
                                    label = { Text("Dine-in Table Number") },
                                    modifier = Modifier.fillMaxWidth().testTag("table_input_field"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BentoGreen,
                                        unfocusedBorderColor = BentoText.copy(alpha = 0.12f)
                                    )
                                )
                            }
                            "Drive-through" -> {
                                OutlinedTextField(
                                    value = vehicleDetails,
                                    onValueChange = onVehicleDetailsChanged,
                                    label = { Text("Vehicle Plate & Model") },
                                    modifier = Modifier.fillMaxWidth().testTag("vehicle_input_field"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BentoGreen,
                                        unfocusedBorderColor = BentoText.copy(alpha = 0.12f)
                                    )
                                )
                            }
                            else -> {
                                OutlinedTextField(
                                    value = deliveryAddress,
                                    onValueChange = onDeliveryAddressChanged,
                                    label = { Text("Fulfillment Address") },
                                    modifier = Modifier.fillMaxWidth().testTag("address_input_field"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BentoGreen,
                                        unfocusedBorderColor = BentoText.copy(alpha = 0.12f)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BentoCardSoftSand),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Order Bill Summary",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BentoGreen
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val subtotal = cartList.sumOf { it.price * it.quantity }
                        val gst = subtotal * 0.05
                        val deliveryFee = if (serviceType == "No-contact delivery") 30.0 else 0.0

                        BillLine(label = "Items Subtotal", value = "₹" + String.format(Locale.US, "%.2f", subtotal))
                        BillLine(label = "GST & SGST (5%)", value = "₹" + String.format(Locale.US, "%.2f", gst))
                        BillLine(label = "Delivery Charges", value = "₹" + String.format(Locale.US, "%.2f", deliveryFee))

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = BentoText.copy(alpha = 0.08f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Amount due", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = BentoText)
                            Text(
                                "₹" + String.format(Locale.US, "%.2f", finalTotal),
                                fontWeight = FontWeight.ExtraBold,
                                color = BentoGreen,
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("place_order_btn"),
                            shape = RoundedCornerShape(12.dp),
                            onClick = onCheckout,
                            colors = ButtonDefaults.buttonColors(containerColor = BentoGreen)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Place Simulated Order", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Sim-Order History
        if (ordersHistory.isNotEmpty()) {
            item {
                Text(
                    text = "Simulated Order Log 📜",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BentoGreen,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            items(ordersHistory) { ord ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("order_history_card_${ord.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val format = java.text.SimpleDateFormat("hh:mm a", Locale.US)
                            val dateString = format.format(Date(ord.timestamp))
                            Text(
                                text = "Order #${ord.id} at $dateString",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = BentoGreen
                            )
                            Surface(
                                color = BentoGreen.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = ord.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ord.itemsSummary,
                            fontSize = 11.sp,
                            color = BentoText.copy(alpha = 0.72f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = BentoText.copy(alpha = 0.04f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Total Paid: ₹${String.format(Locale.US, "%.2f", ord.totalAmount)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = BentoText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartListItemCard(
    item: CartItemEntity,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_card_${item.itemId}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .border(
                        BorderStroke(1.dp, if (item.isVeg) BentoGreen else Color.Red),
                        RoundedCornerShape(3.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (item.isVeg) BentoGreen else Color.Red)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BentoText
                )
                Text(
                    text = "₹${String.format(Locale.US, "%.0f", item.price)} / unit",
                    fontSize = 11.sp,
                    color = BentoText.copy(alpha = 0.5f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(BentoText.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("decrease_qty_btn_${item.itemId}")
                ) {
                    Text("-", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BentoGreen)
                }

                Text(
                    text = item.quantity.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .testTag("item_qty_label_${item.itemId}")
                )

                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("increase_qty_btn_${item.itemId}")
                ) {
                    Text("+", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BentoGreen)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("remove_cart_item_btn_${item.itemId}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove items",
                    tint = Color.Red.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun BillLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun WriteReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, Float, String) -> Unit
) {
    var reviewerName by remember { mutableStateOf("") }
    var scoreValue by remember { mutableStateOf(5f) }
    var feedbackContent by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("review_dialog_box"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Submit Local Review",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = reviewerName,
                    onValueChange = { reviewerName = it },
                    placeholder = { Text("Your Name (e.g. Aanchal Singh)", fontSize = 13.sp) },
                    label = { Text("Name", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reviewer_name_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Your Rating: " + scoreValue.toInt() + " Stars ⭐",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Slider(
                        value = scoreValue,
                        onValueChange = { scoreValue = it },
                        valueRange = 1f..5f,
                        steps = 3,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.secondary,
                            activeTrackColor = MaterialTheme.colorScheme.secondary,
                            inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.testTag("rating_slider")
                    )
                }

                OutlinedTextField(
                    value = feedbackContent,
                    onValueChange = { feedbackContent = it },
                    placeholder = { Text("Describe your authentic taste experience, wait time etc...", fontSize = 13.sp) },
                    label = { Text("Comment", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .testTag("review_content_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_review_dialog_btn")) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }

                    Button(
                        onClick = {
                            if (reviewerName.isNotBlank() && feedbackContent.isNotBlank()) {
                                onSubmit(reviewerName, scoreValue, feedbackContent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("submit_review_form_btn")
                    ) {
                        Text("Submit", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
