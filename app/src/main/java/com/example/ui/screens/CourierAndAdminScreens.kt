package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Restaurant
import com.example.data.model.SupportTicket
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.TehranRouteMapCanvas
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import com.example.util.PersianUtils

@Composable
fun CourierScreen(
    viewModel: MainViewModel,
    profile: UserProfile?,
    courierOnline: Boolean,
    availableOrders: List<Order>,
    myCourierOrders: List<Order>
) {
    val activeDeliveries = remember(myCourierOrders) {
        myCourierOrders.filter { it.status == OrderStatus.COURIER_PICKED_UP.code || it.status == OrderStatus.ON_THE_WAY.code }
    }
    val completedDeliveries = remember(myCourierOrders) {
        myCourierOrders.filter { it.status == OrderStatus.DELIVERED.code }
    }
    val todayEarnings = completedDeliveries.sumOf { it.courierFeeToman }.toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("اپلیکیشن سفیر تحویل (پیک)", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (courierOnline) "وضعیت: آنلاین و آماده دریافت درخواست" else "وضعیت: آفلاین",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (courierOnline) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = courierOnline, onCheckedChange = { viewModel.toggleCourierOnline() })
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("درآمد تحویل‌های امروز", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(PersianUtils.formatToman(todayEarnings), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("سفرهای تکمیل‌شده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${PersianUtils.toPersianDigits(completedDeliveries.size.toString())} سفر • امتیاز ۴.۹", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }

        if (activeDeliveries.isNotEmpty()) {
            item {
                Text("سفرهای فعال شما (${PersianUtils.toPersianDigits(activeDeliveries.size.toString())})", style = MaterialTheme.typography.titleMedium)
            }
            items(activeDeliveries, key = { "active_${it.id}" }) { order ->
                val status = OrderStatus.fromCode(order.status)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${order.restaurantName} ← ${order.deliveryDistrict}", style = MaterialTheme.typography.titleMedium)
                        Text("مقصد: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                        Text("کارمزد ارسال: ${PersianUtils.formatToman(order.courierFeeToman.toInt())}", style = MaterialTheme.typography.labelLarge, color = SuccessGreen)

                        TehranRouteMapCanvas(
                            restaurantName = order.restaurantName,
                            destinationLabel = order.deliveryDistrict.ifBlank { "مقصد مشتری" },
                            orderStatus = status
                        )

                        if (status == OrderStatus.COURIER_PICKED_UP) {
                            Button(
                                onClick = { viewModel.courierAdvanceOrder(order, OrderStatus.ON_THE_WAY) },
                                modifier = Modifier.fillMaxWidth().testTag("courier_start_${order.id}")
                            ) {
                                Icon(Icons.Rounded.DeliveryDining, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("شروع ارسال به مقصد مشتری")
                            }
                        } else if (status == OrderStatus.ON_THE_WAY) {
                            Button(
                                onClick = { viewModel.courierAdvanceOrder(order, OrderStatus.DELIVERED) },
                                modifier = Modifier.fillMaxWidth().testTag("courier_deliver_${order.id}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تأیید تحویل سفارش به مشتری")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("درخواست‌های ارسال آماده (${PersianUtils.toPersianDigits(availableOrders.size.toString())})", style = MaterialTheme.typography.titleMedium)
        }

        if (!courierOnline) {
            item {
                EmptyOrErrorCard(
                    title = "وضعیت شما آفلاین است",
                    subtitle = "برای مشاهده و پذیرش سفارش‌های جدید، کلید وضعیت آنلاین را فعال کنید."
                )
            }
        } else if (availableOrders.isEmpty()) {
            item {
                EmptyOrErrorCard(
                    title = "سفارش آماده تحویل وجود ندارد",
                    subtitle = "زمانی که رستوران سفارشی را «آماده تحویل به پیک» علامت بزند، فوراً اینجا نمایش داده می‌شود."
                )
            }
        } else {
            items(availableOrders, key = { "avail_${it.id}" }) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(order.restaurantName, style = MaterialTheme.typography.titleMedium)
                            Text(PersianUtils.formatToman(order.courierFeeToman.toInt()), style = MaterialTheme.typography.titleSmall, color = SuccessGreen)
                        }
                        Text("مقصد: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("مسافت تقریبی: ۳.۴ کیلومتر • پرداخت: ${if (order.paymentStatus == "PAID") "تسویه‌شده آنلاین" else "دریافت در محل"}", style = MaterialTheme.typography.labelSmall)
                        Button(
                            onClick = { viewModel.courierClaimOrder(order, profile?.fullName ?: "سفیر نان و سفره") },
                            modifier = Modifier.fillMaxWidth().testTag("claim_order_${order.id}")
                        ) {
                            Text("پذیرش درخواست و دریافت غذا از رستوران")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    restaurants: List<Restaurant>,
    orders: List<Order>,
    coupons: List<Coupon>,
    tickets: List<SupportTicket>
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("نمای کل پلتفرم", "مدیریت رستوران‌ها", "کدهای تخفیف و تنظیمات")
    var showCreateCouponDialog by remember { mutableStateOf(false) }

    val totalRevenue = orders.filter { it.status != OrderStatus.CANCELLED.code }.sumOf { it.totalToman }.toInt()
    val totalCommission = orders.filter { it.status != OrderStatus.CANCELLED.code }.sumOf { it.commissionToman }.toInt()

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("پنل مدیریت کل اکوسیستم نان و سفره", style = MaterialTheme.typography.headlineSmall)
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminMetricCard("رستوران‌های فعال", PersianUtils.toPersianDigits(restaurants.count { it.approvalStatus == "APPROVED" }.toString()), Modifier.weight(1f))
                            AdminMetricCard("سفارش‌های کل", PersianUtils.toPersianDigits(orders.size.toString()), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminMetricCard("گردش مالی کل", PersianUtils.formatToman(totalRevenue), Modifier.weight(1f))
                            AdminMetricCard("درآمد کمیسیون", PersianUtils.formatToman(totalCommission), Modifier.weight(1f))
                        }
                    }
                    item {
                        Text("دفتر کل سفارش‌ها و تراکنش‌ها", style = MaterialTheme.typography.titleMedium)
                    }
                    items(orders.take(15), key = { "adm_${it.id}" }) { order ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${order.restaurantName} • ${order.customerName}", style = MaterialTheme.typography.titleSmall)
                                    Text("${OrderStatus.fromCode(order.status).persianLabel} • ${order.jalaliDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(PersianUtils.formatToman(order.totalToman.toInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("کمیسیون: ${PersianUtils.formatToman(order.commissionToman.toInt())}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    if (tickets.isNotEmpty()) {
                        item {
                            Text("تیکت‌های پشتیبانی (${PersianUtils.toPersianDigits(tickets.size.toString())})", style = MaterialTheme.typography.titleMedium)
                        }
                        items(tickets, key = { "adm_t_${it.id}" }) { t ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text("${t.subject} — ${t.userName}", style = MaterialTheme.typography.titleSmall)
                                    Text(t.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Text("مدیریت رستوران‌ها و نرخ کمیسیون", style = MaterialTheme.typography.titleLarge) }
                    items(restaurants, key = { "adm_r_${it.id}" }) { rest ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text(rest.name, style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text("کمیسیون: ${PersianUtils.toPersianDigits(rest.commissionPercent.toString())}٪", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                                }
                                Text("${rest.city}، ${rest.district} • وضعیت: ${rest.approvalStatus}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.adminUpdateRestaurant(rest, "APPROVED", (rest.commissionPercent - 1).coerceAtLeast(5)) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("تأیید / کاهش کمیسیون") }
                                    OutlinedButton(
                                        onClick = { viewModel.adminUpdateRestaurant(rest, "SUSPENDED", rest.commissionPercent) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("تعلیق") }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("کدهای تخفیف پلتفرم", style = MaterialTheme.typography.titleLarge)
                            Button(onClick = { showCreateCouponDialog = true }) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("کد جدید")
                            }
                        }
                    }
                    items(coupons, key = { "adm_c_${it.id}" }) { coupon ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text(coupon.code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(coupon.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text("${PersianUtils.toPersianDigits(coupon.discountPercent.toString())}٪", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateCouponDialog) {
        var code by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var percent by remember { mutableStateOf("25") }
        AlertDialog(
            onDismissRequest = { showCreateCouponDialog = false },
            title = { Text("ایجاد کد تخفیف سراسری") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("کد (مثلاً YALDA25)") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان جشنواره") }, singleLine = true)
                    OutlinedTextField(value = percent, onValueChange = { percent = it }, label = { Text("درصد تخفیف (۱ تا ۹۰)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val pct = PersianUtils.toEnglishDigits(percent).toLongOrNull() ?: 15L
                    if (code.trim().length >= 2) {
                        viewModel.adminCreateCoupon(code, title, pct, 150000L, 200000L)
                        showCreateCouponDialog = false
                    }
                }) { Text("ایجاد کد") }
            },
            dismissButton = { TextButton(onClick = { showCreateCouponDialog = false }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun AdminMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
