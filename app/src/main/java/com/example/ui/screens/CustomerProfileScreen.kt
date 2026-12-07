package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Coupon
import com.example.data.model.FavoriteRestaurant
import com.example.data.model.Review
import com.example.data.model.SeedData
import com.example.data.model.SupportTicket
import com.example.data.model.UserAddress
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel
import com.example.util.PersianUtils

private enum class ProfileModal {
    PERSONAL_INFO,
    ADDRESSES,
    FAVORITES,
    WALLET,
    COUPONS,
    TRANSACTIONS,
    REVIEWS,
    NOTIFICATIONS,
    SUPPORT,
    SETTINGS
}

@Composable
fun CustomerProfileScreen(
    viewModel: MainViewModel,
    profile: UserProfile?,
    addresses: List<UserAddress>,
    transactions: List<WalletTransaction>,
    favorites: List<FavoriteRestaurant>,
    coupons: List<Coupon>,
    reviews: List<Review>,
    notifications: List<UserNotification>,
    tickets: List<SupportTicket>,
    isDarkTheme: Boolean,
    onOpenOrdersTab: () -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var activeModal by remember { mutableStateOf<ProfileModal?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // User Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.fullName?.ifBlank { "کاربر نان و سفره" } ?: "کاربر نان و سفره", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${profile?.phone.orEmpty()} • شهر ${profile?.city ?: "تهران"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("موجودی کیف پول", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                PersianUtils.formatToman((profile?.walletBalanceToman ?: 0L).toInt()),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(onClick = { activeModal = ProfileModal.WALLET }, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("شارژ کیف پول")
                        }
                    }
                }
            }
        }

        // All 11 Official Profile Menu Items
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column {
                    ProfileMenuItem(Icons.Rounded.Person, "اطلاعات شخصی", "ویرایش نام، شماره موبایل و شهر") {
                        activeModal = ProfileModal.PERSONAL_INFO
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.LocationOn, "آدرس‌های من", "${PersianUtils.toPersianDigits(addresses.size.toString())} نشانی ثبت‌شده") {
                        activeModal = ProfileModal.ADDRESSES
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.ReceiptLong, "سفارش‌های من", "مشاهده سفارش‌های فعال و گذشته") {
                        onOpenOrdersTab()
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.Favorite, "علاقه‌مندی‌ها", "${PersianUtils.toPersianDigits(favorites.size.toString())} رستوران محبوب") {
                        activeModal = ProfileModal.FAVORITES
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.AccountBalanceWallet, "کیف پول", PersianUtils.formatToman((profile?.walletBalanceToman ?: 0L).toInt())) {
                        activeModal = ProfileModal.WALLET
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.LocalOffer, "کدهای تخفیف", "${PersianUtils.toPersianDigits(coupons.size.toString())} کد فعال") {
                        activeModal = ProfileModal.COUPONS
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.History, "تراکنش‌ها", "${PersianUtils.toPersianDigits(transactions.size.toString())} تراکنش ثبت‌شده") {
                        activeModal = ProfileModal.TRANSACTIONS
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.Star, "نظرات و امتیازها", "امتیازهای ثبت‌شده در رستوران‌ها") {
                        activeModal = ProfileModal.REVIEWS
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.Notifications, "اعلان‌ها", "${PersianUtils.toPersianDigits(notifications.count { !it.readStatus }.toString())} اعلان خوانده‌نشده") {
                        activeModal = ProfileModal.NOTIFICATIONS
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.SupportAgent, "پشتیبانی", "ارسال تیکت و پیگیری پاسخ") {
                        activeModal = ProfileModal.SUPPORT
                    }
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Rounded.Settings, "تنظیمات حساب", "تم تاریک/روشن و خروج امن") {
                        activeModal = ProfileModal.SETTINGS
                    }
                }
            }
        }
    }

    when (activeModal) {
        ProfileModal.PERSONAL_INFO -> {
            var name by remember(profile) { mutableStateOf(profile?.fullName.orEmpty()) }
            var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
            var city by remember(profile) { mutableStateOf(profile?.city ?: "تهران") }
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("ویرایش اطلاعات شخصی") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام و نام خانوادگی") }, singleLine = true)
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("شماره موبایل ایران (09...)") }, singleLine = true)
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("شهر") }, singleLine = true)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.updateProfile(name, phone, city)
                        activeModal = null
                    }) { Text("ذخیره تغییرات") }
                },
                dismissButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.ADDRESSES -> {
            var title by remember { mutableStateOf("") }
            var fullAddr by remember { mutableStateOf("") }
            var district by remember { mutableStateOf("ولیعصر - پارک ساعی") }
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("مدیریت آدرس‌های من") },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        addresses.forEach { addr ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${addr.title} (${addr.district})", style = MaterialTheme.typography.titleSmall)
                                        Text(addr.fullAddress, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { viewModel.deleteAddress(addr.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف آدرس", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        Text("افزودن نشانی جدید", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان (خانه / محل کار)") }, singleLine = true)
                        OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("محله") }, singleLine = true)
                        OutlinedTextField(value = fullAddr, onValueChange = { fullAddr = it }, label = { Text("نشانی کامل، پلاک و واحد") }, minLines = 2)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (title.isNotBlank() && fullAddr.trim().length >= 3) {
                            val point = viewModel.mapAdapter.availableDistricts(profile?.city ?: "تهران").firstOrNull()
                            viewModel.saveAddress(
                                UserAddress(
                                    title = title,
                                    fullAddress = fullAddr,
                                    district = district,
                                    latitude = point?.latitude ?: 35.7367,
                                    longitude = point?.longitude ?: 51.4094,
                                    defaultAddress = addresses.isEmpty()
                                )
                            )
                            title = ""
                            fullAddr = ""
                        }
                    }) { Text("ثبت آدرس جدید") }
                },
                dismissButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.FAVORITES -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("رستوران‌های مورد علاقه") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (favorites.isEmpty()) Text("هنوز رستورانی را به علاقه‌مندی‌ها اضافه نکرده‌اید.")
                        favorites.forEach { fav ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    activeModal = null
                                    onOpenRestaurant(fav.restaurantId)
                                }
                            ) {
                                Text(fav.restaurantName, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.WALLET -> {
            var amountText by remember { mutableStateOf("200000") }
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("کیف پول نان و سفره") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "موجودی فعلی: ${PersianUtils.formatToman((profile?.walletBalanceToman ?: 0L).toInt())}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(100000, 300000, 500000).forEach { amt ->
                                OutlinedButton(onClick = { amountText = amt.toString() }, modifier = Modifier.weight(1f)) {
                                    Text("${PersianUtils.toPersianDigits((amt / 1000).toString())}هزار", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("مبلغ افزایش اعتبار (تومان)") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val amt = PersianUtils.toEnglishDigits(amountText).toLongOrNull() ?: 0L
                        if (amt >= 10000L) {
                            viewModel.topUpWallet(amt)
                            activeModal = null
                        }
                    }) { Text("شارژ آنلاین کیف پول") }
                },
                dismissButton = { TextButton(onClick = { activeModal = null }) { Text("انصراف") } }
            )
        }

        ProfileModal.COUPONS -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("کدهای تخفیف فعال") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        coupons.forEach { coupon ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text("${coupon.code} • ${PersianUtils.toPersianDigits(coupon.discountPercent.toString())}٪ تخفیف", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(coupon.title, style = MaterialTheme.typography.bodySmall)
                                    Text("حداقل سفارش: ${PersianUtils.formatToman(coupon.minOrderToman.toInt())} • اعتبار تا ${coupon.expiryJalali}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.TRANSACTIONS -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("تاریخچه تراکنش‌های مالی") },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (transactions.isEmpty()) Text("تراکنشی ثبت نشده است.")
                        transactions.take(15).forEach { tx ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.title, style = MaterialTheme.typography.bodySmall)
                                    Text(tx.jalaliDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = PersianUtils.formatToman(tx.amountToman.toInt()),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tx.amountToman >= 0) SuccessGreen else MaterialTheme.colorScheme.error
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.REVIEWS -> {
            val myReviews = reviews.filter { it.userId == viewModel.currentUserId }
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("نظرات و امتیازهای من") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (myReviews.isEmpty()) Text("هنوز نظری ثبت نکرده‌اید.")
                        myReviews.forEach { rev ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text("امتیاز: ★ ${PersianUtils.toPersianDigits(rev.rating.toString())}", color = MaterialTheme.colorScheme.primary)
                                    Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                                    Text(rev.jalaliDate, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.NOTIFICATIONS -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("اعلان‌های سیستم") },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (notifications.isEmpty()) Text("اعلانی وجود ندارد.")
                        notifications.take(12).forEach { notif ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.clickable { viewModel.markNotificationRead(notif.id) }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                    Text(notif.body, style = MaterialTheme.typography.bodySmall)
                                    Text(notif.jalaliTime, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.SUPPORT -> {
            var subject by remember { mutableStateOf("") }
            var message by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("پشتیبانی آنلاین نان و سفره") },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tickets.forEach { t ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text("${t.subject} (${if (t.status == "OPEN") "در حال بررسی" else "پاسخ‌داده‌شده"})", style = MaterialTheme.typography.titleSmall)
                                    Text(t.message, style = MaterialTheme.typography.bodySmall)
                                    if (t.adminReply.isNotBlank()) {
                                        Text("پاسخ پشتیبانی: ${t.adminReply}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("موضوع تیکت") }, singleLine = true)
                        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("توضیحات") }, minLines = 2)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (subject.trim().length >= 2 && message.trim().length >= 3) {
                            viewModel.submitTicket(subject, message, profile?.fullName.orEmpty())
                            subject = ""
                            message = ""
                        }
                    }) { Text("ارسال تیکت") }
                },
                dismissButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        ProfileModal.SETTINGS -> {
            AlertDialog(
                onDismissRequest = { activeModal = null },
                title = { Text("تنظیمات حساب") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("تم تاریک پیش‌فرض (#151515)")
                            }
                            Switch(checked = isDarkTheme, onCheckedChange = viewModel::setDarkTheme)
                        }
                        HorizontalDivider()
                        OutlinedButton(
                            onClick = {
                                activeModal = null
                                onSignOut()
                            },
                            modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "خروج", tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("خروج از حساب کاربری", color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = null }) { Text("بستن") } }
            )
        }

        null -> Unit
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
