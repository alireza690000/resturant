package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.model.MenuItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Restaurant
import com.example.data.model.SeedData
import com.example.ui.components.EmptyOrErrorCard
import com.example.ui.components.RevenueBarChartCanvas
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import com.example.util.PersianUtils

@Composable
fun RestaurantDashboardScreen(
    viewModel: MainViewModel,
    ownerRestaurants: List<Restaurant>,
    ownerMenuItems: List<MenuItem>,
    restaurantOrders: List<Order>
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("نمای کلی", "سفارش‌های زنده", "منو و انبار", "تنظیمات و مالی")
    var selectedRestaurantIdx by remember { mutableIntStateOf(0) }
    val activeRestaurant = ownerRestaurants.getOrNull(selectedRestaurantIdx)

    var showAddDishDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        if (ownerRestaurants.isEmpty()) {
            EmptyOrErrorCard(
                title = "رستورانی برای این حساب یافت نشد",
                subtitle = "رستوران‌های نمونه به‌صورت خودکار در حال همگام‌سازی هستند."
            )
            return
        }

        when (selectedTab) {
            0 -> {
                val pendingCount = restaurantOrders.count { it.status == OrderStatus.PENDING_RESTAURANT.code || it.status == OrderStatus.SUBMITTED.code }
                val activeCount = restaurantOrders.count { it.status in listOf(OrderStatus.CONFIRMED.code, OrderStatus.PREPARING.code, OrderStatus.READY_FOR_COURIER.code) }
                val completedOrders = restaurantOrders.filter { it.status == OrderStatus.DELIVERED.code }
                val totalRevenue = restaurantOrders.filter { it.status != OrderStatus.CANCELLED.code }.sumOf { it.subtotalToman }.toInt()
                val avgOrder = if (restaurantOrders.isNotEmpty()) totalRevenue / restaurantOrders.size else 0

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("داشبورد مدیریت رستوران", style = MaterialTheme.typography.headlineSmall)
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("سفارش‌های جدید", PersianUtils.toPersianDigits(pendingCount.toString()), Modifier.weight(1f))
                            KpiCard("در حال آماده‌سازی", PersianUtils.toPersianDigits(activeCount.toString()), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("تکمیل‌شده", PersianUtils.toPersianDigits(completedOrders.size.toString()), Modifier.weight(1f))
                            KpiCard("فروش کل", PersianUtils.formatToman(totalRevenue), Modifier.weight(1f))
                        }
                    }
                    item {
                        KpiCard("میانگین ارزش هر سفارش", PersianUtils.formatToman(avgOrder), Modifier.fillMaxWidth())
                    }
                    item {
                        RevenueBarChartCanvas(
                            values = listOf(
                                "شنبه" to 2400000,
                                "۱شنبه" to 3100000,
                                "۲شنبه" to 2850000,
                                "۳شنبه" to 4200000,
                                "۴شنبه" to 3900000,
                                "۵شنبه" to 5400000,
                                "امروز" to (totalRevenue.coerceAtLeast(1850000))
                            )
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("مدیریت سفارش‌های دریافتی (${PersianUtils.toPersianDigits(restaurantOrders.size.toString())})", style = MaterialTheme.typography.titleLarge)
                    }
                    if (restaurantOrders.isEmpty()) {
                        item {
                            EmptyOrErrorCard(
                                title = "سفارش جدیدی ثبت نشده است",
                                subtitle = "با ثبت سفارش در بخش مشتری، سفارش فوراً در این داشبورد ظاهر می‌شود."
                            )
                        }
                    } else {
                        items(restaurantOrders, key = { it.id }) { order ->
                            RestaurantOrderManagementCard(
                                order = order,
                                onAdvance = { nextStatus, reason ->
                                    viewModel.restaurantAdvanceOrder(order, nextStatus, order.prepMinutes.toInt(), reason)
                                }
                            )
                        }
                    }
                }
            }

            2 -> {
                val filteredMenu = if (activeRestaurant != null) {
                    ownerMenuItems.filter { it.restaurantId == activeRestaurant.id }
                } else ownerMenuItems

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("منو و موجودی انبار", style = MaterialTheme.typography.titleLarge)
                            Button(onClick = { showAddDishDialog = true }, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("غذای جدید")
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ownerRestaurants.forEachIndexed { idx, rest ->
                                FilterChip(
                                    selected = idx == selectedRestaurantIdx,
                                    onClick = { selectedRestaurantIdx = idx },
                                    label = { Text(rest.name) }
                                )
                            }
                        }
                    }
                    items(filteredMenu, key = { it.id }) { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${item.category} • ${PersianUtils.formatToman(item.effectivePriceToman())}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Switch(
                                        checked = item.available,
                                        onCheckedChange = { viewModel.toggleMenuItemAvailability(item) }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val lowStock = item.stockCount <= 5
                                    Text(
                                        text = if (lowStock) "هشدار کمبود موجودی: ${PersianUtils.toPersianDigits(item.stockCount.toString())} عدد"
                                        else "موجودی انبار: ${PersianUtils.toPersianDigits(item.stockCount.toString())} عدد",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (lowStock) MaterialTheme.colorScheme.error else SuccessGreen
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { viewModel.adjustMenuItemStock(item, -1L) }) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "کاهش موجودی")
                                        }
                                        IconButton(onClick = { viewModel.adjustMenuItemStock(item, +5L) }) {
                                            Icon(Icons.Rounded.Add, contentDescription = "افزایش موجودی")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                activeRestaurant?.let { rest ->
                    var accepting by remember(rest.id, rest.acceptingOrders) { mutableStateOf(rest.acceptingOrders) }
                    var hours by remember(rest.id) { mutableStateOf(rest.workingHours) }
                    var fee by remember(rest.id) { mutableStateOf(rest.deliveryFeeToman.toString()) }
                    var minOrd by remember(rest.id) { mutableStateOf(rest.minOrderToman.toString()) }

                    val grossSales = restaurantOrders.filter { it.restaurantId == rest.id && it.status != OrderStatus.CANCELLED.code }.sumOf { it.subtotalToman }
                    val commission = restaurantOrders.filter { it.restaurantId == rest.id && it.status != OrderStatus.CANCELLED.code }.sumOf { it.commissionToman }
                    val netRevenue = (grossSales - commission).coerceAtLeast(0L)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("تنظیمات و گزارش مالی ${rest.name}", style = MaterialTheme.typography.titleLarge)

                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("خلاصه تسویه مالی رستوران", style = MaterialTheme.typography.titleSmall)
                                Text("فروش ناخالص: ${PersianUtils.formatToman(grossSales.toInt())}")
                                Text("کمیسیون پلتفرم (${PersianUtils.toPersianDigits(rest.commissionPercent.toString())}٪): ${PersianUtils.formatToman(commission.toInt())}", color = MaterialTheme.colorScheme.error)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text("درآمد خالص قابل تسویه: ${PersianUtils.formatToman(netRevenue.toInt())}", style = MaterialTheme.typography.titleMedium, color = SuccessGreen)
                            }
                        }

                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("پذیرش سفارش آنلاین", style = MaterialTheme.typography.titleSmall)
                                    Switch(checked = accepting, onCheckedChange = { accepting = it })
                                }
                                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("ساعات کاری") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("هزینه ارسال (تومان)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = minOrd, onValueChange = { minOrd = it }, label = { Text("حداقل سفارش (تومان)") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        viewModel.updateRestaurantSettings(
                                            restaurant = rest,
                                            acceptingOrders = accepting,
                                            workingHours = hours,
                                            deliveryFeeToman = fee.toLongOrNull() ?: rest.deliveryFeeToman,
                                            minOrderToman = minOrd.toLongOrNull() ?: rest.minOrderToman,
                                            estimatedMinutes = rest.estimatedMinutes
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("ذخیره تنظیمات رستوران") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDishDialog && activeRestaurant != null) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("350000") }
        var stock by remember { mutableStateOf("25") }
        var category by remember { mutableStateOf(activeRestaurant.category) }

        AlertDialog(
            onDismissRequest = { showAddDishDialog = false },
            title = { Text("افزودن غذای جدید به ${activeRestaurant.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام غذا") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیحات") })
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته‌بندی (کباب، پیتزا...)") }, singleLine = true)
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("قیمت (تومان)") }, singleLine = true)
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("موجودی اولیه") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = PersianUtils.toEnglishDigits(price).toLongOrNull() ?: 0L
                    val s = PersianUtils.toEnglishDigits(stock).toLongOrNull() ?: 10L
                    if (name.trim().length >= 2 && p > 0) {
                        viewModel.saveMenuItem(
                            restaurantId = activeRestaurant.id,
                            existingItemId = null,
                            name = name,
                            description = desc,
                            category = category,
                            priceToman = p,
                            promoPriceToman = 0L,
                            stockCount = s,
                            available = true,
                            imageKey = activeRestaurant.imageKey
                        )
                        showAddDishDialog = false
                    }
                }) { Text("ثبت در منو") }
            },
            dismissButton = { TextButton(onClick = { showAddDishDialog = false }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun RestaurantOrderManagementCard(
    order: Order,
    onAdvance: (OrderStatus, String) -> Unit
) {
    val status = OrderStatus.fromCode(order.status)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().testTag("rest_order_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${order.customerName} • ${order.deliveryDistrict}", style = MaterialTheme.typography.titleSmall)
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(status.persianLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Text(
                order.parsedItems().joinToString("، ") { "${PersianUtils.toPersianDigits(it.quantity.toString())}× ${it.name}" },
                style = MaterialTheme.typography.bodySmall
            )
            if (order.orderNotes.isNotBlank()) {
                Text("یادداشت مشتری: ${order.orderNotes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Text("مبلغ کل: ${PersianUtils.formatToman(order.totalToman.toInt())}", style = MaterialTheme.typography.labelLarge)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (status) {
                    OrderStatus.SUBMITTED, OrderStatus.PENDING_RESTAURANT -> {
                        Button(
                            onClick = { onAdvance(OrderStatus.CONFIRMED, "") },
                            modifier = Modifier.weight(1f).testTag("accept_order_${order.id}")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تأیید سفارش")
                        }
                        OutlinedButton(
                            onClick = { onAdvance(OrderStatus.CANCELLED, "عدم موجودی اقلام سفارش") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("رد سفارش")
                        }
                    }
                    OrderStatus.CONFIRMED -> {
                        Button(onClick = { onAdvance(OrderStatus.PREPARING, "") }, modifier = Modifier.fillMaxWidth()) {
                            Text("شروع آماده‌سازی غذا")
                        }
                    }
                    OrderStatus.PREPARING -> {
                        Button(
                            onClick = { onAdvance(OrderStatus.READY_FOR_COURIER, "") },
                            modifier = Modifier.fillMaxWidth().testTag("ready_order_${order.id}")
                        ) {
                            Text("آماده تحویل به پیک (اعلام به ناوگان)")
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
