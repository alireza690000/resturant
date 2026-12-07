package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.model.CustomerTab
import com.example.data.model.UiState
import com.example.data.model.WorkspaceRole
import com.example.data.repository.NanOSofrehRepository
import com.example.ui.components.WorkspaceSwitcherStrip
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CourierScreen
import com.example.ui.screens.CustomerCartScreen
import com.example.ui.screens.CustomerDiscoveryScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.CustomerOrdersScreen
import com.example.ui.screens.CustomerProfileScreen
import com.example.ui.screens.RestaurantDashboardScreen
import com.example.ui.screens.RestaurantDetailScreen
import com.example.ui.theme.NanOSofrehTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.util.PersianUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NanOSofrehRootApp()
        }
    }
}

@Composable
fun NanOSofrehRootApp() {
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    LaunchedEffect(Unit) {
        delay(950L)
        showSplash = false
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (showSplash) {
        NanOSofrehTheme(darkTheme = true) {
            BrandedSplashScreen()
        }
        return
    }

    val user = currentUser
    if (user == null) {
        NanOSofrehTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: MainViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        MainViewModel(
                            repository = NanOSofrehRepository(db),
                            currentUserId = uid
                        )
                    }
                }
            )
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            NanOSofrehTheme(darkTheme = isDarkTheme) {
                AuthenticatedEcosystemShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun BrandedSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.nan_sofreh_icon_1796645148063),
                contentDescription = "نان و سفره",
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "نان و سفره",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "نان و سفره – همیشه کنار سفره شما",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.5.dp
            )
        }
    }
}

@Composable
private fun AuthenticatedEcosystemShell(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val workspaceRole by viewModel.workspaceRole.collectAsStateWithLifecycle()
    val customerTab by viewModel.customerTab.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val onlyOpen by viewModel.onlyOpenRestaurants.collectAsStateWithLifecycle()
    val minRating by viewModel.minRatingFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedRestaurantId by viewModel.selectedRestaurantId.collectAsStateWithLifecycle()
    val recentIds by viewModel.recentRestaurantIds.collectAsStateWithLifecycle()
    val selectedOrderId by viewModel.selectedOrderIdForTracking.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val pendingSwitchItem by viewModel.pendingSwitchCartItem.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val orderNotes by viewModel.orderNotes.collectAsStateWithLifecycle()
    val courierOnline by viewModel.courierOnline.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val addressesState by viewModel.addressesState.collectAsStateWithLifecycle()
    val walletTxState by viewModel.walletTxState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val restaurantsState by viewModel.restaurantsState.collectAsStateWithLifecycle()
    val ownerRestaurantsState by viewModel.ownerRestaurantsState.collectAsStateWithLifecycle()
    val menuItemsState by viewModel.menuItemsState.collectAsStateWithLifecycle()
    val ownerMenuItemsState by viewModel.ownerMenuItemsState.collectAsStateWithLifecycle()
    val customerOrdersState by viewModel.customerOrdersState.collectAsStateWithLifecycle()
    val restaurantOrdersState by viewModel.restaurantOrdersState.collectAsStateWithLifecycle()
    val availableCourierOrdersState by viewModel.availableCourierOrdersState.collectAsStateWithLifecycle()
    val courierOrdersState by viewModel.courierOrdersState.collectAsStateWithLifecycle()
    val reviewsState by viewModel.reviewsState.collectAsStateWithLifecycle()
    val couponsState by viewModel.couponsState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.ticketsState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val addresses = (addressesState as? UiState.Success)?.data.orEmpty()
    val transactions = (walletTxState as? UiState.Success)?.data.orEmpty()
    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val restaurants = (restaurantsState as? UiState.Success)?.data.orEmpty()
    val ownerRestaurants = (ownerRestaurantsState as? UiState.Success)?.data.orEmpty()
    val menuItems = (menuItemsState as? UiState.Success)?.data.orEmpty()
    val ownerMenuItems = (ownerMenuItemsState as? UiState.Success)?.data.orEmpty()
    val customerOrders = (customerOrdersState as? UiState.Success)?.data.orEmpty()
    val restaurantOrders = (restaurantOrdersState as? UiState.Success)?.data.orEmpty()
    val availableCourierOrders = (availableCourierOrdersState as? UiState.Success)?.data.orEmpty()
    val courierOrders = (courierOrdersState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val coupons = (couponsState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()

    val cartTotalCount = cartItems.sumOf { it.quantity }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 2.dp
                ) {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "نان و سفره",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = workspaceRole.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        WorkspaceSwitcherStrip(
                            currentRole = workspaceRole,
                            onRoleSelected = viewModel::switchWorkspace
                        )
                    }
                }
            },
            bottomBar = {
                if (!isWideScreen && workspaceRole == WorkspaceRole.CUSTOMER && selectedRestaurantId == null) {
                    CustomerBottomBar(
                        selectedTab = customerTab,
                        cartCount = cartTotalCount,
                        onSelectTab = viewModel::selectCustomerTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen && workspaceRole == WorkspaceRole.CUSTOMER && selectedRestaurantId == null) {
                    CustomerNavigationRail(
                        selectedTab = customerTab,
                        cartCount = cartTotalCount,
                        onSelectTab = viewModel::selectCustomerTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 920.dp)
                    ) {
                        when (workspaceRole) {
                            WorkspaceRole.CUSTOMER -> {
                                val detailRestaurant = selectedRestaurantId?.let { id ->
                                    restaurants.firstOrNull { it.id == id }
                                }
                                if (detailRestaurant != null) {
                                    RestaurantDetailScreen(
                                        restaurant = detailRestaurant,
                                        menuItems = menuItems,
                                        reviews = reviews,
                                        isFavorite = favorites.any { it.restaurantId == detailRestaurant.id },
                                        cartCount = cartTotalCount,
                                        onBack = { viewModel.closeRestaurantDetails() },
                                        onToggleFavorite = { viewModel.toggleFavorite(detailRestaurant, favorites) },
                                        onGoToCart = {
                                            viewModel.closeRestaurantDetails()
                                            viewModel.selectCustomerTab(CustomerTab.CART)
                                        },
                                        onAddToCart = { dish, qty, opts, unitPrice ->
                                            viewModel.addToCart(dish, detailRestaurant, qty, opts, unitPrice)
                                        },
                                        onSubmitReview = { rating, comment ->
                                            viewModel.submitReview(
                                                detailRestaurant.id,
                                                null,
                                                rating,
                                                comment,
                                                profile?.fullName ?: "کاربر"
                                            )
                                        }
                                    )
                                } else {
                                    when (customerTab) {
                                        CustomerTab.HOME -> CustomerHomeScreen(
                                            viewModel = viewModel,
                                            restaurantsState = restaurantsState,
                                            menuItemsState = menuItemsState,
                                            addresses = addresses,
                                            favorites = favorites,
                                            notifications = notifications,
                                            selectedCity = selectedCity,
                                            searchQuery = searchQuery,
                                            selectedCategory = selectedCategory,
                                            recentIds = recentIds,
                                            onNavigateToDiscover = { viewModel.selectCustomerTab(CustomerTab.DISCOVER) },
                                            onOpenRestaurant = viewModel::openRestaurantDetails
                                        )
                                        CustomerTab.DISCOVER -> CustomerDiscoveryScreen(
                                            viewModel = viewModel,
                                            restaurantsState = restaurantsState,
                                            menuItemsState = menuItemsState,
                                            favorites = favorites,
                                            searchQuery = searchQuery,
                                            selectedCategory = selectedCategory,
                                            onlyOpen = onlyOpen,
                                            minRating = minRating,
                                            sortOption = sortOption,
                                            onOpenRestaurant = viewModel::openRestaurantDetails
                                        )
                                        CustomerTab.CART -> CustomerCartScreen(
                                            viewModel = viewModel,
                                            cartItems = cartItems,
                                            restaurants = restaurants,
                                            coupons = coupons,
                                            addresses = addresses,
                                            profile = profile,
                                            appliedCoupon = appliedCoupon,
                                            orderNotes = orderNotes,
                                            isSubmitting = isSubmitting,
                                            onBrowseRestaurants = { viewModel.selectCustomerTab(CustomerTab.DISCOVER) },
                                            onOrderCreated = { newOrderId ->
                                                viewModel.selectCustomerTab(CustomerTab.ORDERS)
                                                viewModel.openOrderTracking(newOrderId)
                                            }
                                        )
                                        CustomerTab.ORDERS -> CustomerOrdersScreen(
                                            viewModel = viewModel,
                                            ordersState = customerOrdersState,
                                            selectedOrderId = selectedOrderId,
                                            onSelectOrder = viewModel::openOrderTracking,
                                            onBackFromDetail = viewModel::closeOrderTracking
                                        )
                                        CustomerTab.PROFILE -> CustomerProfileScreen(
                                            viewModel = viewModel,
                                            profile = profile,
                                            addresses = addresses,
                                            transactions = transactions,
                                            favorites = favorites,
                                            coupons = coupons,
                                            reviews = reviews,
                                            notifications = notifications,
                                            tickets = tickets,
                                            isDarkTheme = isDarkTheme,
                                            onOpenOrdersTab = { viewModel.selectCustomerTab(CustomerTab.ORDERS) },
                                            onOpenRestaurant = { restId ->
                                                viewModel.selectCustomerTab(CustomerTab.HOME)
                                                viewModel.openRestaurantDetails(restId)
                                            },
                                            onSignOut = {
                                                signOutUser(credentialManager, scope)
                                            }
                                        )
                                    }
                                }
                            }

                            WorkspaceRole.RESTAURANT -> RestaurantDashboardScreen(
                                viewModel = viewModel,
                                ownerRestaurants = ownerRestaurants,
                                ownerMenuItems = ownerMenuItems,
                                restaurantOrders = restaurantOrders
                            )

                            WorkspaceRole.COURIER -> CourierScreen(
                                viewModel = viewModel,
                                profile = profile,
                                courierOnline = courierOnline,
                                availableOrders = availableCourierOrders,
                                myCourierOrders = courierOrders
                            )

                            WorkspaceRole.ADMIN -> AdminDashboardScreen(
                                viewModel = viewModel,
                                restaurants = (ownerRestaurants + restaurants).distinctBy { it.id },
                                orders = (restaurantOrders + customerOrders).distinctBy { it.id },
                                coupons = coupons,
                                tickets = tickets
                            )
                        }
                    }
                }
            }
        }
    }

    if (pendingSwitchItem != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissReplaceCartRestaurant,
            title = { Text("تغییر رستوران در سبد خرید") },
            text = {
                Text("سبد خرید شما شامل غذا از رستوران دیگری است. آیا مایلید سبد فعلی پاک شده و غذای جدید اضافه شود؟")
            },
            confirmButton = {
                Button(onClick = viewModel::confirmReplaceCartRestaurant) {
                    Text("جایگزین شود")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissReplaceCartRestaurant) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun CustomerBottomBar(
    selectedTab: CustomerTab,
    cartCount: Int,
    onSelectTab: (CustomerTab) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        CustomerTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val (selectedIcon, unselectedIcon) = tabIcons(tab)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                icon = {
                    if (tab == CustomerTab.CART && cartCount > 0) {
                        BadgedBox(badge = { Badge { Text(PersianUtils.toPersianDigits(cartCount.toString())) } }) {
                            Icon(if (selected) selectedIcon else unselectedIcon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(if (selected) selectedIcon else unselectedIcon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}

@Composable
private fun CustomerNavigationRail(
    selectedTab: CustomerTab,
    cartCount: Int,
    onSelectTab: (CustomerTab) -> Unit
) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        CustomerTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val (selectedIcon, unselectedIcon) = tabIcons(tab)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == CustomerTab.CART && cartCount > 0) {
                        BadgedBox(badge = { Badge { Text(PersianUtils.toPersianDigits(cartCount.toString())) } }) {
                            Icon(if (selected) selectedIcon else unselectedIcon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(if (selected) selectedIcon else unselectedIcon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label) }
            )
        }
    }
}

private fun tabIcons(tab: CustomerTab) = when (tab) {
    CustomerTab.HOME -> Icons.Rounded.Home to Icons.Outlined.Home
    CustomerTab.DISCOVER -> Icons.Rounded.Search to Icons.Outlined.Search
    CustomerTab.CART -> Icons.Rounded.ShoppingBag to Icons.Outlined.ShoppingBag
    CustomerTab.ORDERS -> Icons.Rounded.ReceiptLong to Icons.Outlined.ReceiptLong
    CustomerTab.PROFILE -> Icons.Rounded.Person to Icons.Outlined.Person
}
