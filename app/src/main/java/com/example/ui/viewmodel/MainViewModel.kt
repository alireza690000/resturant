package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.CustomerTab
import com.example.data.model.FavoriteRestaurant
import com.example.data.model.MenuItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Restaurant
import com.example.data.model.Review
import com.example.data.model.SupportTicket
import com.example.data.model.UiState
import com.example.data.model.UserAddress
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WorkspaceRole
import com.example.data.repository.NanOSofrehRepository
import com.example.util.ModularShetabGatewayAdapter
import com.example.util.NeshanBaladMapAdapter
import com.example.util.PersianUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RestaurantSortOption(val label: String) {
    POPULAR("محبوب‌ترین"),
    FASTEST("سریع‌ترین ارسال"),
    HIGHEST_RATED("بالاترین امتیاز"),
    LOWEST_FEE("کمترین هزینه ارسال")
}

class MainViewModel(
    private val repository: NanOSofrehRepository,
    val currentUserId: String
) : ViewModel() {

    val mapAdapter = NeshanBaladMapAdapter()
    val paymentAdapter = ModularShetabGatewayAdapter()

    private fun <T> Flow<T>.toUiState(tagName: String, fallbackMsg: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(tagName, fallbackMsg, root)
                emit(UiState.Error(root.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("ProfileVM", "خطا در بارگذاری پروفایل")

    val addressesState: StateFlow<UiState<List<UserAddress>>> =
        repository.observeAddresses(currentUserId).toUiState("AddressVM", "خطا در بارگذاری آدرس‌ها")

    val walletTxState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeWalletTransactions(currentUserId).toUiState("WalletVM", "خطا در بارگذاری تراکنش‌ها")

    val favoritesState: StateFlow<UiState<List<FavoriteRestaurant>>> =
        repository.observeFavorites(currentUserId).toUiState("FavVM", "خطا در بارگذاری علاقه‌مندی‌ها")

    val notificationsState: StateFlow<UiState<List<UserNotification>>> =
        repository.observeNotifications(currentUserId).toUiState("NotifVM", "خطا در بارگذاری اعلان‌ها")

    val restaurantsState: StateFlow<UiState<List<Restaurant>>> =
        repository.observeApprovedRestaurants(currentUserId).toUiState("RestVM", "خطا در بارگذاری رستوران‌ها")

    val ownerRestaurantsState: StateFlow<UiState<List<Restaurant>>> =
        repository.observeOwnerRestaurants(currentUserId).toUiState("OwnerRestVM", "خطا در بارگذاری رستوران‌های من")

    val menuItemsState: StateFlow<UiState<List<MenuItem>>> =
        repository.observeAvailableMenuItems(currentUserId).toUiState("MenuVM", "خطا در بارگذاری منو")

    val ownerMenuItemsState: StateFlow<UiState<List<MenuItem>>> =
        repository.observeOwnerMenuItems(currentUserId).toUiState("OwnerMenuVM", "خطا در بارگذاری منوی رستوران")

    val customerOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeCustomerOrders(currentUserId).toUiState("CustOrderVM", "خطا در بارگذاری سفارش‌ها")

    val restaurantOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeRestaurantOrders(currentUserId).toUiState("RestOrderVM", "خطا در بارگذاری سفارش‌های رستوران")

    val availableCourierOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeAvailableCourierOrders(currentUserId).toUiState("AvailCourierVM", "خطا در دریافت درخواست‌های پیک")

    val courierOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeCourierOrders(currentUserId).toUiState("CourierOrderVM", "خطا در بارگذاری سفرهای پیک")

    val reviewsState: StateFlow<UiState<List<Review>>> =
        repository.observePublishedReviews(currentUserId).toUiState("ReviewVM", "خطا در بارگذاری نظرات")

    val couponsState: StateFlow<UiState<List<Coupon>>> =
        repository.observeActiveCoupons(currentUserId).toUiState("CouponVM", "خطا در بارگذاری کدهای تخفیف")

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeUserTickets(currentUserId).toUiState("TicketVM", "خطا در بارگذاری تیکت‌ها")

    // UI Navigation & Session State
    private val _workspaceRole = MutableStateFlow(WorkspaceRole.CUSTOMER)
    val workspaceRole: StateFlow<WorkspaceRole> = _workspaceRole.asStateFlow()

    private val _customerTab = MutableStateFlow(CustomerTab.HOME)
    val customerTab: StateFlow<CustomerTab> = _customerTab.asStateFlow()

    private val _selectedCity = MutableStateFlow("تهران")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("همه")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _onlyOpenRestaurants = MutableStateFlow(false)
    val onlyOpenRestaurants: StateFlow<Boolean> = _onlyOpenRestaurants.asStateFlow()

    private val _minRatingFilter = MutableStateFlow(0.0)
    val minRatingFilter: StateFlow<Double> = _minRatingFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(RestaurantSortOption.POPULAR)
    val sortOption: StateFlow<RestaurantSortOption> = _sortOption.asStateFlow()

    private val _selectedRestaurantId = MutableStateFlow<String?>(null)
    val selectedRestaurantId: StateFlow<String?> = _selectedRestaurantId.asStateFlow()

    private val _recentRestaurantIds = MutableStateFlow<List<String>>(emptyList())
    val recentRestaurantIds: StateFlow<List<String>> = _recentRestaurantIds.asStateFlow()

    private val _selectedOrderIdForTracking = MutableStateFlow<String?>(null)
    val selectedOrderIdForTracking: StateFlow<String?> = _selectedOrderIdForTracking.asStateFlow()

    // Cart State (single-restaurant enforcement)
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _pendingSwitchCartItem = MutableStateFlow<CartItem?>(null)
    val pendingSwitchCartItem: StateFlow<CartItem?> = _pendingSwitchCartItem.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    private val _orderNotes = MutableStateFlow("")
    val orderNotes: StateFlow<String> = _orderNotes.asStateFlow()

    private val _courierOnline = MutableStateFlow(true)
    val courierOnline: StateFlow<Boolean> = _courierOnline.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val res = repository.ensureInitialUserAndSeedData()
            if (res.isFailure) {
                _snackbarMessage.value = "خطا در آماده‌سازی اولیه: ${res.exceptionOrNull()?.localizedMessage ?: ""}"
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setDarkTheme(dark: Boolean) {
        _isDarkTheme.value = dark
    }

    fun switchWorkspace(role: WorkspaceRole) {
        _workspaceRole.value = role
    }

    fun selectCustomerTab(tab: CustomerTab) {
        _customerTab.value = tab
    }

    fun selectCity(city: String) {
        _selectedCity.value = city
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleOpenOnly() {
        _onlyOpenRestaurants.value = !_onlyOpenRestaurants.value
    }

    fun setMinRatingFilter(minRating: Double) {
        _minRatingFilter.value = minRating
    }

    fun setSortOption(option: RestaurantSortOption) {
        _sortOption.value = option
    }

    fun openRestaurantDetails(restaurantId: String) {
        _selectedRestaurantId.value = restaurantId
        val updated = (listOf(restaurantId) + _recentRestaurantIds.value.filterNot { it == restaurantId }).take(6)
        _recentRestaurantIds.value = updated
    }

    fun closeRestaurantDetails() {
        _selectedRestaurantId.value = null
    }

    fun openOrderTracking(orderId: String) {
        _selectedOrderIdForTracking.value = orderId
    }

    fun closeOrderTracking() {
        _selectedOrderIdForTracking.value = null
    }

    fun updateOrderNotes(notes: String) {
        _orderNotes.value = notes
    }

    fun toggleCourierOnline() {
        _courierOnline.value = !_courierOnline.value
    }

    fun addToCart(
        menuItem: MenuItem,
        restaurant: Restaurant,
        quantity: Int,
        selectedOptionsText: String,
        unitPriceToman: Int
    ) {
        val cartKey = "${menuItem.id}__${selectedOptionsText}"
        val newItem = CartItem(
            cartKey = cartKey,
            menuItem = menuItem,
            restaurantId = restaurant.id,
            restaurantName = restaurant.name,
            restaurantOwnerId = restaurant.ownerId,
            quantity = quantity,
            selectedOptionsText = selectedOptionsText,
            unitPriceToman = unitPriceToman
        )
        val current = _cartItems.value
        if (current.isNotEmpty() && current.first().restaurantId != restaurant.id) {
            _pendingSwitchCartItem.value = newItem
            return
        }
        val existingIdx = current.indexOfFirst { it.cartKey == cartKey }
        _cartItems.value = if (existingIdx >= 0) {
            current.toMutableList().apply {
                val prev = this[existingIdx]
                this[existingIdx] = prev.copy(quantity = prev.quantity + quantity)
            }
        } else {
            current + newItem
        }
        _snackbarMessage.value = "${menuItem.name} به سبد خرید اضافه شد."
    }

    fun confirmReplaceCartRestaurant() {
        val pending = _pendingSwitchCartItem.value ?: return
        _cartItems.value = listOf(pending)
        _appliedCoupon.value = null
        _pendingSwitchCartItem.value = null
        _snackbarMessage.value = "سبد خرید با سفارش جدید جایگزین شد."
    }

    fun dismissReplaceCartRestaurant() {
        _pendingSwitchCartItem.value = null
    }

    fun updateCartQuantity(cartKey: String, delta: Int) {
        val current = _cartItems.value
        val updated = current.mapNotNull { item ->
            if (item.cartKey != cartKey) item
            else {
                val nextQty = item.quantity + delta
                if (nextQty <= 0) null else item.copy(quantity = nextQty)
            }
        }
        _cartItems.value = updated
        if (updated.isEmpty()) _appliedCoupon.value = null
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _appliedCoupon.value = null
        _orderNotes.value = ""
    }

    fun applyCouponCode(rawCode: String, coupons: List<Coupon>, subtotalToman: Int) {
        val clean = PersianUtils.toEnglishDigits(rawCode).trim().uppercase()
        val match = coupons.firstOrNull { it.code.uppercase() == clean && it.active }
        if (match == null) {
            _snackbarMessage.value = "کد تخفیف نامعتبر یا منقضی است."
            return
        }
        if (subtotalToman < match.minOrderToman) {
            _snackbarMessage.value = "حداقل مبلغ سفارش برای این کد ${PersianUtils.formatToman(match.minOrderToman.toInt())} است."
            return
        }
        _appliedCoupon.value = match
        _snackbarMessage.value = "کد تخفیف ${match.code} اعمال شد."
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun calculateDiscountToman(subtotalToman: Int): Int {
        val coupon = _appliedCoupon.value ?: return 0
        if (subtotalToman < coupon.minOrderToman) return 0
        val raw = (subtotalToman * coupon.discountPercent.toInt()) / 100
        return raw.coerceAtMost(coupon.maxDiscountToman.toInt())
    }

    fun submitOrder(
        profile: UserProfile?,
        restaurant: Restaurant,
        address: UserAddress,
        deliveryTimeSlot: String,
        paymentMethod: PaymentMethod,
        simulateGatewaySuccess: Boolean = true,
        onOrderPlaced: (String) -> Unit
    ) {
        val items = _cartItems.value
        if (items.isEmpty()) return
        val subtotal = items.sumOf { it.totalPriceToman }
        if (subtotal < restaurant.minOrderToman) {
            _snackbarMessage.value = "حداقل سفارش این رستوران ${PersianUtils.formatToman(restaurant.minOrderToman.toInt())} است."
            return
        }
        val discount = calculateDiscountToman(subtotal)
        val total = (subtotal + restaurant.deliveryFeeToman.toInt() - discount).coerceAtLeast(0)

        var gatewayRef = ""
        if (paymentMethod == PaymentMethod.ONLINE_GATEWAY) {
            val gwResult = paymentAdapter.initiateAndVerify(total, simulateGatewaySuccess)
            if (!gwResult.verified) {
                _snackbarMessage.value = gwResult.message
                return
            }
            gatewayRef = gwResult.gatewayRef
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.placeOrder(
                profile = profile,
                restaurant = restaurant,
                cartItems = items,
                address = address,
                orderNotes = _orderNotes.value,
                deliveryTimeSlot = deliveryTimeSlot,
                paymentMethod = paymentMethod,
                gatewayRef = gatewayRef,
                couponCode = _appliedCoupon.value?.code.orEmpty(),
                discountToman = discount
            )
            _isSubmitting.value = false
            res.onSuccess { orderId ->
                clearCart()
                _snackbarMessage.value = "سفارش شما با موفقیت ثبت شد!"
                onOrderPlaced(orderId)
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "خطا در ثبت سفارش"
            }
        }
    }

    fun cancelOrder(order: Order, reason: String) {
        viewModelScope.launch {
            val res = repository.cancelOrderByCustomer(order, reason)
            _snackbarMessage.value = if (res.isSuccess) "سفارش لغو شد." else "امکان لغو سفارش وجود ندارد."
        }
    }

    fun updateProfile(fullName: String, phone: String, city: String) {
        viewModelScope.launch {
            val res = repository.updateUserProfile(fullName, phone, city)
            _snackbarMessage.value = if (res.isSuccess) "اطلاعات کاربری ذخیره شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در ذخیره اطلاعات")
        }
    }

    fun saveAddress(address: UserAddress) {
        viewModelScope.launch {
            val res = repository.saveAddress(address)
            _snackbarMessage.value = if (res.isSuccess) "نشانی ذخیره شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در ذخیره نشانی")
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            val res = repository.deleteAddress(addressId)
            if (res.isFailure) _snackbarMessage.value = "خطا در حذف آدرس"
        }
    }

    fun topUpWallet(amountToman: Long) {
        viewModelScope.launch {
            val res = repository.topUpWallet(amountToman)
            _snackbarMessage.value = if (res.isSuccess) "کیف پول با موفقیت شارژ شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در شارژ کیف پول")
        }
    }

    fun toggleFavorite(restaurant: Restaurant, favorites: List<FavoriteRestaurant>) {
        val isFav = favorites.any { it.restaurantId == restaurant.id }
        viewModelScope.launch {
            repository.toggleFavorite(restaurant, isFav)
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }

    fun submitReview(restaurantId: String, orderId: String?, rating: Int, comment: String, userName: String) {
        viewModelScope.launch {
            val res = repository.submitReview(restaurantId, orderId, rating, comment, userName)
            _snackbarMessage.value = if (res.isSuccess) "نظر و امتیاز شما ثبت شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در ثبت نظر")
        }
    }

    fun submitTicket(subject: String, message: String, userName: String) {
        viewModelScope.launch {
            val res = repository.submitSupportTicket(subject, message, userName)
            _snackbarMessage.value = if (res.isSuccess) "پیام پشتیبانی ثبت شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در ثبت تیکت")
        }
    }

    // Restaurant Dashboard Actions
    fun restaurantAdvanceOrder(order: Order, nextStatus: OrderStatus, prepMinutes: Int = order.prepMinutes.toInt(), reason: String = "") {
        viewModelScope.launch {
            val res = repository.updateOrderByRestaurant(order, nextStatus, prepMinutes, reason)
            _snackbarMessage.value = if (res.isSuccess) "وضعیت سفارش به «${nextStatus.persianLabel}» تغییر یافت." else "خطا در تغییر وضعیت سفارش"
        }
    }

    fun saveMenuItem(
        restaurantId: String,
        existingItemId: String?,
        name: String,
        description: String,
        category: String,
        priceToman: Long,
        promoPriceToman: Long,
        stockCount: Long,
        available: Boolean,
        imageKey: String
    ) {
        viewModelScope.launch {
            val res = repository.saveMenuItem(restaurantId, existingItemId, name, description, category, priceToman, promoPriceToman, stockCount, available, imageKey)
            _snackbarMessage.value = if (res.isSuccess) "محصول منو ذخیره شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در ذخیره محصول")
        }
    }

    fun toggleMenuItemAvailability(item: MenuItem) {
        viewModelScope.launch { repository.toggleMenuItemAvailability(item) }
    }

    fun adjustMenuItemStock(item: MenuItem, delta: Long) {
        viewModelScope.launch { repository.adjustMenuItemStock(item, delta) }
    }

    fun updateRestaurantSettings(
        restaurant: Restaurant,
        acceptingOrders: Boolean,
        workingHours: String,
        deliveryFeeToman: Long,
        minOrderToman: Long,
        estimatedMinutes: Long
    ) {
        viewModelScope.launch {
            val res = repository.updateRestaurantSettings(restaurant, acceptingOrders, workingHours, deliveryFeeToman, minOrderToman, estimatedMinutes)
            _snackbarMessage.value = if (res.isSuccess) "تنظیمات رستوران به‌روزرسانی شد." else "خطا در ذخیره تنظیمات"
        }
    }

    // Courier Actions
    fun courierClaimOrder(order: Order, courierName: String) {
        viewModelScope.launch {
            val res = repository.claimOrderByCourier(order, courierName)
            _snackbarMessage.value = if (res.isSuccess) "سفارش برای ارسال توسط شما پذیرفته شد." else "سفارش قبلاً توسط پیک دیگری پذیرفته شده است."
        }
    }

    fun courierAdvanceOrder(order: Order, nextStatus: OrderStatus) {
        viewModelScope.launch {
            val res = repository.updateOrderByCourier(order, nextStatus)
            _snackbarMessage.value = if (res.isSuccess) "وضعیت تحویل: ${nextStatus.persianLabel}" else "خطا در به‌روزرسانی تحویل"
        }
    }

    // Admin Actions
    fun adminUpdateRestaurant(restaurant: Restaurant, status: String, commission: Long) {
        viewModelScope.launch {
            val res = repository.adminUpdateRestaurantStatus(restaurant, status, commission)
            _snackbarMessage.value = if (res.isSuccess) "وضعیت رستوران به‌روزرسانی شد." else "این عملیات نیازمند دسترسی مدیر کل است."
        }
    }

    fun adminCreateCoupon(code: String, title: String, discountPercent: Long, maxDiscount: Long, minOrder: Long) {
        viewModelScope.launch {
            val res = repository.createCoupon(code, title, discountPercent, maxDiscount, minOrder)
            _snackbarMessage.value = if (res.isSuccess) "کد تخفیف جدید ایجاد شد." else (res.exceptionOrNull()?.localizedMessage ?: "خطا در ایجاد کد تخفیف")
        }
    }
}
