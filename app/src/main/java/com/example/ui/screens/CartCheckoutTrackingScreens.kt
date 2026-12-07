package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Restaurant
import com.example.data.model.UiState
import com.example.data.model.UserAddress
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.FoodArtworkImage
import com.example.ui.components.OrderStatusTimeline8Steps
import com.example.ui.components.TehranRouteMapCanvas
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import com.example.util.PersianUtils

@Composable
fun CustomerCartScreen(
    viewModel: MainViewModel,
    cartItems: List<CartItem>,
    restaurants: List<Restaurant>,
    coupons: List<Coupon>,
    addresses: List<UserAddress>,
    profile: UserProfile?,
    appliedCoupon: Coupon?,
    orderNotes: String,
    isSubmitting: Boolean,
    onBrowseRestaurants: () -> Unit,
    onOrderCreated: (String) -> Unit
) {
    var couponInput by remember { mutableStateOf("") }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    if (cartItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyOrErrorCard(
                title = "سبد خرید شما خالی است",
                subtitle = "از منوی رستوران‌های ایرانی، کباب، پیتزا یا خورشت‌های اصیل انتخاب کنید.",
                actionLabel = "مشاهده رستوران‌ها",
                onAction = onBrowseRestaurants
            )
        }
        return
    }

    val restaurantId = cartItems.first().restaurantId
    val restaurant = restaurants.firstOrNull { it.id == restaurantId } ?: Restaurant(
        id = restaurantId,
        ownerId = cartItems.first().restaurantOwnerId,
        name = cartItems.first().restaurantName,
        deliveryFeeToman = 35000L,
        minOrderToman = 150000L,
        estimatedMinutes = 35L
    )

    val subtotal = cartItems.sumOf { it.totalPriceToman }
    val deliveryFee = restaurant.deliveryFeeToman.toInt()
    val discount = viewModel.calculateDiscountToman(subtotal)
    val total = (subtotal + deliveryFee - discount).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("سبد خرید از ${restaurant.name}", style = MaterialTheme.typography.titleLarge)
                    Text("حداقل سفارش: ${PersianUtils.formatToman(restaurant.minOrderToman.toInt())}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { viewModel.clearCart() }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "خالی کردن سبد", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        items(cartItems, key = { it.cartKey }) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FoodArtworkImage(
                        imageKey = item.menuItem.imageKey,
                        contentDescription = item.menuItem.name,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.menuItem.name, style = MaterialTheme.typography.titleSmall)
                        if (item.selectedOptionsText.isNotBlank()) {
                            Text(item.selectedOptionsText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(PersianUtils.formatToman(item.totalPriceToman), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { viewModel.updateCartQuantity(item.cartKey, -1) }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "کاهش", modifier = Modifier.padding(6.dp).size(16.dp))
                        }
                        Text(PersianUtils.toPersianDigits(item.quantity.toString()), style = MaterialTheme.typography.titleSmall)
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { viewModel.updateCartQuantity(item.cartKey, +1) }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "افزایش", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(6.dp).size(16.dp))
                        }
                    }
                }
            }
        }

        // Order Notes
        item {
            OutlinedTextField(
                value = orderNotes,
                onValueChange = viewModel::updateOrderNotes,
                label = { Text("توضیحات سفارش برای رستوران و پیک (اختیاری)") },
                placeholder = { Text("مثلاً: زنگ واحد ۳ را بزنید، سماق اضافه...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Coupon Input
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("کد تخفیف (پیشنهاد: SOFREH20 یا NAN15)", style = MaterialTheme.typography.titleSmall)
                    if (appliedCoupon != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = SuccessGreen)
                                Text("${appliedCoupon.code} (${appliedCoupon.title})", color = SuccessGreen, style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(onClick = { viewModel.removeCoupon() }) { Text("حذف") }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = couponInput,
                                onValueChange = { couponInput = it },
                                placeholder = { Text("کد تخفیف...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                viewModel.applyCouponCode(couponInput, coupons, subtotal)
                            }) { Text("اعمال") }
                        }
                    }
                }
            }
        }

        // Price Breakdown
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriceRow("جمع کل اقلام", subtotal)
                    PriceRow("هزینه ارسال پیک", deliveryFee)
                    if (discount > 0) {
                        PriceRow("تخفیف اعمال‌شده", -discount, highlightGreen = true)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    PriceRow("مبلغ قابل پرداخت", total, isBold = true)
                }
            }
        }

        item {
            Button(
                onClick = { showCheckoutDialog = true },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("proceed_checkout_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تکمیل خرید و انتخاب روش پرداخت", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showCheckoutDialog) {
        CheckoutDialog(
            viewModel = viewModel,
            profile = profile,
            restaurant = restaurant,
            addresses = addresses,
            totalToman = total,
            isSubmitting = isSubmitting,
            onDismiss = { showCheckoutDialog = false },
            onOrderPlaced = { orderId ->
                showCheckoutDialog = false
                onOrderCreated(orderId)
            }
        )
    }
}

@Composable
private fun CheckoutDialog(
    viewModel: MainViewModel,
    profile: UserProfile?,
    restaurant: Restaurant,
    addresses: List<UserAddress>,
    totalToman: Int,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onOrderPlaced: (String) -> Unit
) {
    var selectedAddress by remember(addresses) {
        mutableStateOf(addresses.firstOrNull { it.defaultAddress } ?: addresses.firstOrNull())
    }
    var selectedSlot by remember { mutableStateOf("ارسال فوری (~${PersianUtils.toPersianDigits(restaurant.estimatedMinutes.toString())} دقیقه)") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.ONLINE_GATEWAY) }
    var simulateSuccess by remember { mutableStateOf(true) }

    val timeSlots = listOf(
        "ارسال فوری (~${PersianUtils.toPersianDigits(restaurant.estimatedMinutes.toString())} دقیقه)",
        "بازه ۱۲:۳۰ تا ۱۳:۳۰",
        "بازه ۱۹:۳۰ تا ۲۰:۳۰"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تأیید نهایی و پرداخت") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("انتخاب نشانی تحویل", style = MaterialTheme.typography.titleSmall)
                if (addresses.isEmpty()) {
                    Text("ابتدا از بخش پروفایل یک نشانی ثبت کنید یا از نشانی پیش‌فرض تهران استفاده می‌شود.", style = MaterialTheme.typography.bodySmall)
                } else {
                    addresses.forEach { addr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAddress = addr }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedAddress?.id == addr.id, onClick = { selectedAddress = addr })
                            Column {
                                Text(addr.title, style = MaterialTheme.typography.labelLarge)
                                Text(addr.fullAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text("زمان تحویل", style = MaterialTheme.typography.titleSmall)
                timeSlots.forEach { slot ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedSlot = slot },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedSlot == slot, onClick = { selectedSlot = slot })
                        Text(slot, style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()
                Text("روش پرداخت", style = MaterialTheme.typography.titleSmall)
                PaymentMethod.entries.forEach { method ->
                    val icon = when (method) {
                        PaymentMethod.ONLINE_GATEWAY -> Icons.Rounded.CreditCard
                        PaymentMethod.WALLET -> Icons.Rounded.Wallet
                        PaymentMethod.CASH_ON_DELIVERY -> Icons.Rounded.Payments
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { paymentMethod = method },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = paymentMethod == method, onClick = { paymentMethod = method })
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(method.persianLabel, style = MaterialTheme.typography.bodySmall)
                            if (method == PaymentMethod.WALLET) {
                                Text(
                                    "موجودی: ${PersianUtils.formatToman((profile?.walletBalanceToman ?: 0L).toInt())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (paymentMethod == PaymentMethod.ONLINE_GATEWAY) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(viewModel.paymentAdapter.gatewayTitle, style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { simulateSuccess = !simulateSuccess },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("نتیجه شبیه‌ساز درگاه:", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = if (simulateSuccess) "تراکنش موفق (تأیید سرور)" else "تست خطای پرداخت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (simulateSuccess) SuccessGreen else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                Text(
                    "مبلغ نهایی: ${PersianUtils.formatToman(totalToman)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val addr = selectedAddress ?: UserAddress(
                        title = "آدرس تهران",
                        fullAddress = "تهران، خیابان ولیعصر، پلاک ۱۰",
                        district = "ولیعصر",
                        defaultAddress = true
                    )
                    viewModel.submitOrder(
                        profile = profile,
                        restaurant = restaurant,
                        address = addr,
                        deliveryTimeSlot = selectedSlot,
                        paymentMethod = paymentMethod,
                        simulateGatewaySuccess = simulateSuccess,
                        onOrderPlaced = onOrderPlaced
                    )
                },
                modifier = Modifier.testTag("confirm_place_order_button")
            ) {
                Text(if (isSubmitting) "در حال ثبت..." else "پرداخت و ثبت سفارش")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
fun CustomerOrdersScreen(
    viewModel: MainViewModel,
    ordersState: UiState<List<Order>>,
    selectedOrderId: String?,
    onSelectOrder: (String) -> Unit,
    onBackFromDetail: () -> Unit
) {
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val detailOrder = selectedOrderId?.let { id -> orders.firstOrNull { it.id == id } }

    if (detailOrder != null) {
        OrderTrackingDetailScreen(
            order = detailOrder,
            onBack = onBackFromDetail,
            onCancelOrder = { reason -> viewModel.cancelOrder(detailOrder, reason) },
            onSubmitReview = { rating, comment ->
                viewModel.submitReview(detailOrder.restaurantId, detailOrder.id, rating, comment, detailOrder.customerName)
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("سفارش‌های من و پیگیری لحظه‌ای", style = MaterialTheme.typography.headlineSmall)
        }
        when (ordersState) {
            is UiState.Loading -> {
                item { Text("در حال بارگذاری سفارش‌ها...", style = MaterialTheme.typography.bodyMedium) }
            }
            is UiState.Error -> {
                item { EmptyOrErrorCard("خطا در بارگذاری سفارش‌ها", ordersState.message, isError = true) }
            }
            is UiState.Success -> {
                if (orders.isEmpty()) {
                    item {
                        EmptyOrErrorCard(
                            title = "هنوز سفارشی ثبت نکرده‌اید",
                            subtitle = "پس از ثبت اولین سفارش، وضعیت آن به‌صورت زنده در ۸ مرحله اینجا نمایش داده می‌شود."
                        )
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        val status = OrderStatus.fromCode(order.status)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectOrder(order.id) }
                                .testTag("order_card_${order.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(order.restaurantName, style = MaterialTheme.typography.titleMedium)
                                    Surface(
                                        color = if (status == OrderStatus.CANCELLED) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = status.persianLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (status == OrderStatus.CANCELLED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(order.jalaliDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = order.parsedItems().joinToString("، ") { "${PersianUtils.toPersianDigits(it.quantity.toString())}× ${it.name}" },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(PersianUtils.formatToman(order.totalToman.toInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("مشاهده پیگیری زنده ←", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingDetailScreen(
    order: Order,
    onBack: () -> Unit,
    onCancelOrder: (String) -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    BackHandler { onBack() }

    val status = OrderStatus.fromCode(order.status)
    var showCancelDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                }
                Column {
                    Text("پیگیری سفارش ${order.restaurantName}", style = MaterialTheme.typography.titleLarge)
                    Text("کد سفارش: ${order.id.take(8).uppercase()} • ${order.jalaliDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            TehranRouteMapCanvas(
                restaurantName = order.restaurantName,
                destinationLabel = order.deliveryDistrict.ifBlank { "مقصد شما" },
                orderStatus = status
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("وضعیت لحظه‌ای سفارش (۸ مرحله)", style = MaterialTheme.typography.titleMedium)
                    OrderStatusTimeline8Steps(currentStatus = status)
                }
            }
        }

        if (order.courierName.isNotBlank()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.DeliveryDining, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("سفیر تحویل: ${order.courierName}", style = MaterialTheme.typography.titleSmall)
                                Text("در حال ارسال به ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("جزئیات فاکتور و پرداخت", style = MaterialTheme.typography.titleSmall)
                    order.parsedItems().forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${PersianUtils.toPersianDigits(item.quantity.toString())}× ${item.name}", style = MaterialTheme.typography.bodySmall)
                            Text(PersianUtils.formatToman((item.unitPriceToman * item.quantity).toInt()), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    PriceRow("جمع نهایی پرداختی", order.totalToman.toInt(), isBold = true)
                    Text(
                        "وضعیت پرداخت: ${if (order.paymentStatus == "PAID") "تأیید شده" else if (order.paymentStatus == "REFUNDED") "بازگشت وجه به کیف پول" else "در انتظار پرداخت در محل"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (status == OrderStatus.SUBMITTED || status == OrderStatus.PENDING_RESTAURANT) {
                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("لغو سفارش") }
                }
                if (status == OrderStatus.DELIVERED) {
                    Button(
                        onClick = { showReviewDialog = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("ثبت امتیاز و نظر") }
                }
            }
        }
    }

    if (showCancelDialog) {
        var reason by remember { mutableStateOf("تغییر زمان یا آدرس تحویل") }
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("لغو سفارش") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("دلیل لغو سفارش") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCancelOrder(reason)
                    showCancelDialog = false
                }) { Text("تأیید لغو") }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("بازگشت") }
            }
        )
    }

    if (showReviewDialog) {
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("امتیاز به ${order.restaurantName}") },
            text = {
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("نظر شما درباره کیفیت غذا و ارسال") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (comment.trim().length >= 2) {
                        onSubmitReview(5, comment)
                        showReviewDialog = false
                    }
                }) { Text("ثبت امتیاز ۵ ستاره") }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun PriceRow(label: String, amount: Int, isBold: Boolean = false, highlightGreen: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = PersianUtils.formatToman(amount),
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = when {
                highlightGreen -> SuccessGreen
                isBold -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}
