package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CustomerTab
import com.example.data.model.FavoriteRestaurant
import com.example.data.model.MenuItem
import com.example.data.model.Restaurant
import com.example.data.model.Review
import com.example.data.model.SeedData
import com.example.data.model.UiState
import com.example.data.model.UserAddress
import com.example.data.model.UserNotification
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.FoodArtworkImage
import com.example.ui.components.RatingBadge
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.RestaurantSortOption
import com.example.util.PersianUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    viewModel: MainViewModel,
    restaurantsState: UiState<List<Restaurant>>,
    menuItemsState: UiState<List<MenuItem>>,
    addresses: List<UserAddress>,
    favorites: List<FavoriteRestaurant>,
    notifications: List<UserNotification>,
    selectedCity: String,
    searchQuery: String,
    selectedCategory: String,
    recentIds: List<String>,
    onNavigateToDiscover: () -> Unit,
    onOpenRestaurant: (String) -> Unit
) {
    var showCityMenu by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var selectedDishForCustomization by remember { mutableStateOf<Pair<MenuItem, Restaurant>?>(null) }

    val restaurants = (restaurantsState as? UiState.Success)?.data.orEmpty()
    val menuItems = (menuItemsState as? UiState.Success)?.data.orEmpty()
    val defaultAddress = addresses.firstOrNull { it.defaultAddress } ?: addresses.firstOrNull()
    val unreadCount = notifications.count { !it.readStatus }

    val normalizedQuery = PersianUtils.normalizePersian(searchQuery)
    val filteredRestaurants = remember(restaurants, selectedCategory, normalizedQuery) {
        restaurants.filter { r ->
            val catMatch = selectedCategory == "همه" || r.category == selectedCategory ||
                menuItems.any { it.restaurantId == r.id && it.category == selectedCategory }
            val queryMatch = normalizedQuery.isBlank() ||
                PersianUtils.normalizePersian(r.name).contains(normalizedQuery) ||
                PersianUtils.normalizePersian(r.district).contains(normalizedQuery) ||
                menuItems.any { it.restaurantId == r.id && PersianUtils.normalizePersian(it.name).contains(normalizedQuery) }
            catMatch && queryMatch
        }
    }

    val bestSellers = remember(menuItems, restaurants) {
        menuItems.filter { it.bestSeller || it.promoPriceToman > 0 }.mapNotNull { item ->
            val rest = restaurants.firstOrNull { it.id == item.restaurantId } ?: return@mapNotNull null
            item to rest
        }
    }

    val recentRestaurants = remember(recentIds, restaurants) {
        recentIds.mapNotNull { id -> restaurants.firstOrNull { it.id == id } }
    }

    val favoriteRestaurants = remember(favorites, restaurants) {
        restaurants.filter { r -> favorites.any { it.restaurantId == r.id } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Location & Notifications Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showCityMenu = true }
                            .padding(vertical = 6.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "انتخاب شهر و آدرس",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "ارسال به ${defaultAddress?.title ?: selectedCity}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = defaultAddress?.district ?: "شهر $selectedCity • تغییر محدوده",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showCityMenu,
                        onDismissRequest = { showCityMenu = false }
                    ) {
                        SeedData.cities.forEach { city ->
                            DropdownMenuItem(
                                text = { Text("شهر $city") },
                                onClick = {
                                    viewModel.selectCity(city)
                                    showCityMenu = false
                                }
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showNotificationsSheet = true },
                    modifier = Modifier.testTag("notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge { Text(PersianUtils.toPersianDigits(unreadCount.toString())) }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "اعلان‌ها",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text("جستجوی غذا، کباب، پیتزا یا نام رستوران...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_input")
            )
        }

        // Hero Promotional Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(175.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigateToDiscover() }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1796645149540),
                    contentDescription = "جشنواره طعم اصیل ایرانی نان و سفره",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xE6151515),
                                    Color(0x99151515),
                                    Color(0x33151515)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "کد تخفیف ۲۰٪: SOFREH20",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "سفره اصیل ایرانی، داغ و سریع",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "نان و سفره – همیشه کنار سفره شما • ${PersianUtils.toJalaliDate(withMonthName = true)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE6E1D6)
                        )
                    }
                }
            }
        }

        // 10 Official Food Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "دسته‌بندی غذاها",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SeedData.officialCategories) { cat ->
                        val selected = cat == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // Loading / Error / Content
        when (restaurantsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyOrErrorCard(
                        title = "خطا در دریافت لیست رستوران‌ها",
                        subtitle = restaurantsState.message,
                        isError = true
                    )
                }
            }
            is UiState.Success -> {
                // Best-selling & Special Offer Dishes
                if (bestSellers.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("پرفروش‌ترین‌ها و پیشنهادهای ویژه", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "مشاهده همه",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable { onNavigateToDiscover() }
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(bestSellers, key = { it.first.id }) { (dish, rest) ->
                                    BestSellerDishCard(
                                        dish = dish,
                                        restaurant = rest,
                                        onClick = { selectedDishForCustomization = dish to rest }
                                    )
                                }
                            }
                        }
                    }
                }

                // Favorite Restaurants quick strip
                if (favoriteRestaurants.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "رستوران‌های مورد علاقه شما",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(favoriteRestaurants, key = { "fav_${it.id}" }) { rest ->
                                    CompactRestaurantTile(rest = rest, onClick = { onOpenRestaurant(rest.id) })
                                }
                            }
                        }
                    }
                }

                // Recently viewed
                if (recentRestaurants.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "بازدیدهای اخیر شما",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(recentRestaurants, key = { "recent_${it.id}" }) { rest ->
                                    CompactRestaurantTile(rest = rest, onClick = { onOpenRestaurant(rest.id) })
                                }
                            }
                        }
                    }
                }

                // Popular & Nearby Restaurants
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("رستوران‌های محبوب و نزدیک شما", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${PersianUtils.toPersianDigits(filteredRestaurants.size.toString())} رستوران",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (filteredRestaurants.isEmpty()) {
                    item {
                        EmptyOrErrorCard(
                            title = "رستورانی یافت نشد",
                            subtitle = "فیلتر دسته‌بندی یا عبارت جستجو را تغییر دهید.",
                            actionLabel = "نمایش همه رستوران‌ها",
                            onAction = {
                                viewModel.selectCategory("همه")
                                viewModel.updateSearchQuery("")
                            }
                        )
                    }
                } else {
                    items(filteredRestaurants, key = { it.id }) { rest ->
                        val isFav = favorites.any { it.restaurantId == rest.id }
                        RestaurantFeedCard(
                            restaurant = rest,
                            isFavorite = isFav,
                            onToggleFavorite = { viewModel.toggleFavorite(rest, favorites) },
                            onClick = { onOpenRestaurant(rest.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }

    selectedDishForCustomization?.let { (dish, rest) ->
        FoodCustomizationSheet(
            dish = dish,
            restaurant = rest,
            onDismiss = { selectedDishForCustomization = null },
            onAddToCart = { qty, optionsText, unitPrice ->
                viewModel.addToCart(dish, rest, qty, optionsText, unitPrice)
                selectedDishForCustomization = null
            }
        )
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(onDismissRequest = { showNotificationsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("اعلان‌های شما", style = MaterialTheme.typography.titleLarge)
                if (notifications.isEmpty()) {
                    Text(
                        "اعلان جدیدی وجود ندارد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    notifications.take(10).forEach { notif ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.readStatus) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.markNotificationRead(notif.id) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                    Text(notif.jalaliTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun CustomerDiscoveryScreen(
    viewModel: MainViewModel,
    restaurantsState: UiState<List<Restaurant>>,
    menuItemsState: UiState<List<MenuItem>>,
    favorites: List<FavoriteRestaurant>,
    searchQuery: String,
    selectedCategory: String,
    onlyOpen: Boolean,
    minRating: Double,
    sortOption: RestaurantSortOption,
    onOpenRestaurant: (String) -> Unit
) {
    var showSortMenu by remember { mutableStateOf(false) }
    val restaurants = (restaurantsState as? UiState.Success)?.data.orEmpty()
    val menuItems = (menuItemsState as? UiState.Success)?.data.orEmpty()
    val normQuery = PersianUtils.normalizePersian(searchQuery)

    val filtered = remember(restaurants, menuItems, normQuery, selectedCategory, onlyOpen, minRating, sortOption) {
        restaurants
            .filter { r ->
                val openOk = !onlyOpen || r.acceptingOrders
                val ratingOk = r.rating >= minRating
                val catOk = selectedCategory == "همه" || r.category == selectedCategory ||
                    menuItems.any { it.restaurantId == r.id && it.category == selectedCategory }
                val qOk = normQuery.isBlank() ||
                    PersianUtils.normalizePersian(r.name).contains(normQuery) ||
                    PersianUtils.normalizePersian(r.category).contains(normQuery) ||
                    menuItems.any { it.restaurantId == r.id && PersianUtils.normalizePersian(it.name).contains(normQuery) }
                openOk && ratingOk && catOk && qOk
            }
            .let { list ->
                when (sortOption) {
                    RestaurantSortOption.POPULAR -> list.sortedByDescending { it.reviewCount }
                    RestaurantSortOption.FASTEST -> list.sortedBy { it.estimatedMinutes }
                    RestaurantSortOption.HIGHEST_RATED -> list.sortedByDescending { it.rating }
                    RestaurantSortOption.LOWEST_FEE -> list.sortedBy { it.deliveryFeeToman }
                }
            }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("کشف رستوران‌ها و منوها", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text("نام رستوران، غذا یا محله...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Box {
                        FilterChip(
                            selected = true,
                            onClick = { showSortMenu = true },
                            label = { Text("مرتب‌سازی: ${sortOption.label}") },
                            leadingIcon = { Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            RestaurantSortOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.label) },
                                    onClick = {
                                        viewModel.setSortOption(opt)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                item {
                    FilterChip(
                        selected = onlyOpen,
                        onClick = { viewModel.toggleOpenOnly() },
                        label = { Text("فقط باز و آماده سفارش") }
                    )
                }
                item {
                    FilterChip(
                        selected = minRating >= 4.7,
                        onClick = { viewModel.setMinRatingFilter(if (minRating >= 4.7) 0.0 else 4.7) },
                        label = { Text("امتیاز ۴.۷ به بالا") }
                    )
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SeedData.officialCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { viewModel.selectCategory(cat) },
                        label = { Text(cat) }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyOrErrorCard(
                    title = "نتیجه‌ای با این فیلترها یافت نشد",
                    subtitle = "فیلترهای امتیاز یا دسته‌بندی را بازنشانی کنید.",
                    actionLabel = "پاک کردن فیلترها",
                    onAction = {
                        viewModel.selectCategory("همه")
                        viewModel.setMinRatingFilter(0.0)
                        viewModel.updateSearchQuery("")
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { rest ->
                RestaurantFeedCard(
                    restaurant = rest,
                    isFavorite = favorites.any { it.restaurantId == rest.id },
                    onToggleFavorite = { viewModel.toggleFavorite(rest, favorites) },
                    onClick = { onOpenRestaurant(rest.id) }
                )
            }
        }
    }
}

@Composable
fun RestaurantDetailScreen(
    restaurant: Restaurant,
    menuItems: List<MenuItem>,
    reviews: List<Review>,
    isFavorite: Boolean,
    cartCount: Int,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onGoToCart: () -> Unit,
    onAddToCart: (MenuItem, Int, String, Int) -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    BackHandler { onBack() }

    var selectedDish by remember { mutableStateOf<MenuItem?>(null) }
    var showReviewDialog by remember { mutableStateOf(false) }

    val restItems = remember(menuItems, restaurant.id) {
        menuItems.filter { it.restaurantId == restaurant.id }
    }
    val restReviews = remember(reviews, restaurant.id) {
        reviews.filter { it.restaurantId == restaurant.id }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    FoodArtworkImage(
                        imageKey = restaurant.imageKey,
                        contentDescription = restaurant.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x88151515), Color.Transparent, Color(0xEE151515))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xAA151515),
                            modifier = Modifier.clickable { onBack() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = Color.White,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0xAA151515),
                            modifier = Modifier.clickable { onToggleFavorite() }
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "علاقه‌مندی",
                                tint = if (isFavorite) Color(0xFFE54848) else Color.White,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = restaurant.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${restaurant.category} • ${restaurant.district}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoldenYellow
                        )
                    }
                }
            }

            // Info & Working Hours Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RatingBadge(restaurant.rating, restaurant.reviewCount)
                            Surface(
                                color = if (restaurant.acceptingOrders) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (restaurant.acceptingOrders) "در حال پذیرش سفارش" else "بسته موقت",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (restaurant.acceptingOrders) SuccessGreen else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (restaurant.description.isNotBlank()) {
                            Text(restaurant.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("نشانی: ${restaurant.address}", style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ساعت کاری: ${restaurant.workingHours}", style = MaterialTheme.typography.labelMedium)
                            Text("زمان ارسال: ~${PersianUtils.toPersianDigits(restaurant.estimatedMinutes.toString())} دقیقه", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("هزینه ارسال: ${PersianUtils.formatToman(restaurant.deliveryFeeToman.toInt())}", style = MaterialTheme.typography.labelMedium)
                            Text("حداقل سفارش: ${PersianUtils.formatToman(restaurant.minOrderToman.toInt())}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "منوی غذا (${PersianUtils.toPersianDigits(restItems.size.toString())} مورد)",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (restItems.isEmpty()) {
                item {
                    EmptyOrErrorCard(
                        title = "آیتمی در منو ثبت نشده است",
                        subtitle = "این رستوران در حال به‌روزرسانی منوی خود است."
                    )
                }
            } else {
                items(restItems, key = { it.id }) { dish ->
                    MenuItemCard(
                        dish = dish,
                        enabled = restaurant.acceptingOrders && dish.available && dish.stockCount > 0,
                        onSelect = { selectedDish = dish },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Reviews Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("نظرات مشتریان (${PersianUtils.toPersianDigits(restReviews.size.toString())})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { showReviewDialog = true }) {
                        Text("ثبت نظر جدید")
                    }
                }
            }

            items(restReviews, key = { it.id }) { rev ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rev.userName, style = MaterialTheme.typography.titleSmall)
                            Text("★ ${PersianUtils.toPersianDigits(rev.rating.toString())}", color = GoldenYellow, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(rev.jalaliDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (cartCount > 0) {
            Button(
                onClick = onGoToCart,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(54.dp)
                    .testTag("view_cart_fab"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("مشاهده سبد خرید (${PersianUtils.toPersianDigits(cartCount.toString())} کالا)")
            }
        }
    }

    selectedDish?.let { dish ->
        FoodCustomizationSheet(
            dish = dish,
            restaurant = restaurant,
            onDismiss = { selectedDish = null },
            onAddToCart = { qty, optionsText, unitPrice ->
                onAddToCart(dish, qty, optionsText, unitPrice)
                selectedDish = null
            }
        )
    }

    if (showReviewDialog) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("ثبت نظر برای ${restaurant.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "$star ستاره",
                                    tint = if (star <= rating) GoldenYellow else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("تجربه خود را بنویسید") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (comment.trim().length >= 2) {
                        onSubmitReview(rating, comment)
                        showReviewDialog = false
                    }
                }) { Text("ثبت نظر") }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodCustomizationSheet(
    dish: MenuItem,
    restaurant: Restaurant,
    onDismiss: () -> Unit,
    onAddToCart: (quantity: Int, selectedOptionsText: String, unitPriceToman: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val groups = remember(dish.id) { dish.parsedOptionGroups() }
    val singleSelections = remember(dish.id) {
        mutableStateMapOf<String, Int>().apply {
            groups.filter { !it.multiSelect }.forEach { put(it.title, 0) }
        }
    }
    val multiSelections = remember(dish.id) {
        mutableStateMapOf<String, Set<Int>>()
    }
    var quantity by remember { mutableIntStateOf(1) }

    val extraCost = groups.sumOf { group ->
        if (group.multiSelect) {
            val selectedSet = multiSelections[group.title].orEmpty()
            selectedSet.sumOf { idx -> group.choices.getOrNull(idx)?.extraPriceToman ?: 0 }
        } else {
            val idx = singleSelections[group.title] ?: 0
            group.choices.getOrNull(idx)?.extraPriceToman ?: 0
        }
    }
    val unitPrice = (dish.effectivePriceToman() + extraCost).coerceAtLeast(10000)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FoodArtworkImage(
                imageKey = dish.imageKey,
                contentDescription = dish.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Text(dish.name, style = MaterialTheme.typography.headlineSmall)
            if (dish.description.isNotBlank()) {
                Text(dish.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (dish.ingredients.isNotBlank()) {
                Text("مواد تشکیل‌دهنده: ${dish.ingredients}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            groups.forEach { group ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (group.multiSelect) "${group.title} (چندانتخابی)" else "${group.title} (انتخاب الزامی)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        group.choices.forEachIndexed { idx, choice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (group.multiSelect) {
                                            val current = multiSelections[group.title].orEmpty()
                                            multiSelections[group.title] = if (idx in current) current - idx else current + idx
                                        } else {
                                            singleSelections[group.title] = idx
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (group.multiSelect) {
                                        Checkbox(
                                            checked = idx in multiSelections[group.title].orEmpty(),
                                            onCheckedChange = null
                                        )
                                    } else {
                                        RadioButton(
                                            selected = (singleSelections[group.title] ?: 0) == idx,
                                            onClick = null
                                        )
                                    }
                                    Text(choice.label, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = when {
                                        choice.extraPriceToman > 0 -> "+${PersianUtils.formatToman(choice.extraPriceToman)}"
                                        choice.extraPriceToman < 0 -> PersianUtils.formatToman(choice.extraPriceToman)
                                        else -> "رایگان"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { if (quantity > 1) quantity-- }
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "کاهش", modifier = Modifier.padding(8.dp))
                    }
                    Text(
                        text = PersianUtils.toPersianDigits(quantity.toString()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { if (quantity < 20) quantity++ }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "افزایش", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(8.dp))
                    }
                }

                Button(
                    onClick = {
                        val chosenLabels = buildList {
                            groups.forEach { g ->
                                if (g.multiSelect) {
                                    multiSelections[g.title].orEmpty().forEach { idx ->
                                        g.choices.getOrNull(idx)?.let { add(it.label) }
                                    }
                                } else {
                                    val idx = singleSelections[g.title] ?: 0
                                    g.choices.getOrNull(idx)?.let { add(it.label) }
                                }
                            }
                        }
                        onAddToCart(quantity, chosenLabels.joinToString(" • "), unitPrice)
                    },
                    enabled = restaurant.acceptingOrders && dish.available,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("confirm_add_to_cart_button")
                ) {
                    Text("افزودن • ${PersianUtils.formatToman(unitPrice * quantity)}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BestSellerDishCard(
    dish: MenuItem,
    restaurant: Restaurant,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(210.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(120.dp).fillMaxWidth()) {
                FoodArtworkImage(imageKey = dish.imageKey, contentDescription = dish.name, modifier = Modifier.fillMaxSize())
                if (dish.promoPriceToman > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    ) {
                        Text(
                            text = "تخفیف ویژه",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(dish.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(restaurant.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = PersianUtils.formatToman(dish.effectivePriceToman()),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(Icons.Rounded.Add, contentDescription = "افزودن", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CompactRestaurantTile(rest: Restaurant, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FoodArtworkImage(
                imageKey = rest.imageKey,
                contentDescription = rest.name,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(rest.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${rest.category} • ★ ${PersianUtils.toPersianDigits(rest.rating.toString())}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun RestaurantFeedCard(
    restaurant: Restaurant,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("restaurant_card_${restaurant.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
                FoodArtworkImage(
                    imageKey = restaurant.imageKey,
                    contentDescription = restaurant.name,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (restaurant.discountPercent > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "تا ${PersianUtils.toPersianDigits(restaurant.discountPercent.toString())}٪ تخفیف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0x99151515),
                        modifier = Modifier.clickable { onToggleFavorite() }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "علاقه‌مندی",
                            tint = if (isFavorite) Color(0xFFE54848) else Color.White,
                            modifier = Modifier.padding(8.dp).size(18.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(restaurant.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    RatingBadge(restaurant.rating, restaurant.reviewCount)
                }
                Text(
                    text = "${restaurant.category} • ${restaurant.district} • ${if (restaurant.acceptingOrders) "باز" else "بسته"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (restaurant.acceptingOrders) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        Text("${PersianUtils.toPersianDigits(restaurant.estimatedMinutes.toString())} دقیقه", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.DeliveryDining, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        Text("ارسال ${PersianUtils.formatToman(restaurant.deliveryFeeToman.toInt())}", style = MaterialTheme.typography.labelSmall)
                    }
                    Text("حداقل ${PersianUtils.formatToman(restaurant.minOrderToman.toInt())}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MenuItemCard(
    dish: MenuItem,
    enabled: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onSelect() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodArtworkImage(
                imageKey = dish.imageKey,
                contentDescription = dish.name,
                modifier = Modifier.size(88.dp).clip(RoundedCornerShape(14.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(dish.name, style = MaterialTheme.typography.titleSmall)
                if (dish.description.isNotBlank()) {
                    Text(dish.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        if (dish.promoPriceToman in 1 until dish.priceToman) {
                            Text(
                                text = PersianUtils.formatToman(dish.priceToman.toInt()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = PersianUtils.formatToman(dish.effectivePriceToman()),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (enabled) "انتخاب" else "ناموجود",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
