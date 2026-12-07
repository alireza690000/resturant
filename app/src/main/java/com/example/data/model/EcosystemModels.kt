package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class WorkspaceRole(val persianTitle: String, val subtitle: String) {
    CUSTOMER("مشتری", "سفارش آنلاین غذا"),
    RESTAURANT("مدیریت رستوران", "داشبورد فروش و منو"),
    COURIER("پیک موتوری", "دریافت و ارسال سفارش"),
    ADMIN("مدیریت کل", "پنل نظارت پلتفرم")
}

enum class CustomerTab(val label: String) {
    HOME("خانه"),
    DISCOVER("رستوران‌ها"),
    CART("سبد خرید"),
    ORDERS("سفارش‌ها"),
    PROFILE("پروفایل")
}

enum class OrderStatus(val code: String, val persianLabel: String, val stepIndex: Int) {
    SUBMITTED("SUBMITTED", "سفارش ثبت شد", 1),
    PENDING_RESTAURANT("PENDING_RESTAURANT", "در انتظار تأیید رستوران", 2),
    CONFIRMED("CONFIRMED", "سفارش تأیید شد", 3),
    PREPARING("PREPARING", "غذا در حال آماده‌سازی", 4),
    READY_FOR_COURIER("READY_FOR_COURIER", "آماده تحویل به پیک", 5),
    COURIER_PICKED_UP("COURIER_PICKED_UP", "پیک سفارش را دریافت کرد", 6),
    ON_THE_WAY("ON_THE_WAY", "سفارش در مسیر ارسال است", 7),
    DELIVERED("DELIVERED", "سفارش تحویل داده شد", 8),
    CANCELLED("CANCELLED", "سفارش لغو شد", 0);

    companion object {
        fun fromCode(raw: String): OrderStatus =
            entries.firstOrNull { it.code == raw } ?: PENDING_RESTAURANT

        val activeTimeline: List<OrderStatus> = listOf(
            SUBMITTED,
            PENDING_RESTAURANT,
            CONFIRMED,
            PREPARING,
            READY_FOR_COURIER,
            COURIER_PICKED_UP,
            ON_THE_WAY,
            DELIVERED
        )
    }
}

enum class PaymentMethod(val code: String, val persianLabel: String) {
    ONLINE_GATEWAY("ONLINE_GATEWAY", "پرداخت اینترنتی (شاپرک)"),
    WALLET("WALLET", "کیف پول نان و سفره"),
    CASH_ON_DELIVERY("CASH_ON_DELIVERY", "پرداخت در محل")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val city: String = "تهران",
    val walletBalanceToman: Long = 0L,
    val loyaltyPoints: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAddress(
    @DocumentId val id: String = "",
    val title: String = "",
    val fullAddress: String = "",
    val district: String = "",
    val pelak: String = "",
    val unit: String = "",
    val latitude: Double = 35.7367,
    val longitude: Double = 51.4094,
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val amountToman: Long = 0L,
    val type: String = "DEPOSIT",
    val title: String = "",
    val jalaliDate: String = "",
    val orderId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteRestaurant(
    @DocumentId val id: String = "",
    val restaurantId: String = "",
    val restaurantName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "ORDER",
    val readStatus: Boolean = false,
    val jalaliTime: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Restaurant(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val category: String = "",
    val city: String = "تهران",
    val district: String = "",
    val address: String = "",
    val description: String = "",
    val workingHours: String = "۱۱:۰۰ تا ۲۳:۳۰",
    val rating: Double = 4.5,
    val reviewCount: Long = 0L,
    val deliveryFeeToman: Long = 35000L,
    val minOrderToman: Long = 200000L,
    val estimatedMinutes: Long = 35L,
    val discountPercent: Long = 0L,
    val commissionPercent: Long = 12L,
    val acceptingOrders: Boolean = true,
    val approvalStatus: String = "APPROVED",
    val imageKey: String = "kebab",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MenuItem(
    @DocumentId val id: String = "",
    val restaurantId: String = "",
    val ownerId: String = "",
    val name: String = "",
    val description: String = "",
    val ingredients: String = "",
    val category: String = "",
    val priceToman: Long = 0L,
    val promoPriceToman: Long = 0L,
    val stockCount: Long = 25L,
    val available: Boolean = true,
    val bestSeller: Boolean = false,
    val imageKey: String = "kebab",
    val optionSpecs: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectivePriceToman(): Int {
        val promo = promoPriceToman.toInt()
        val base = priceToman.toInt()
        return if (promo in 1 until base) promo else base
    }

    fun parsedOptionGroups(): List<DishOptionGroup> {
        return optionSpecs.mapNotNull { spec ->
            val parts = spec.split("|")
            if (parts.size < 2) return@mapNotNull null
            val groupName = parts[0].trim()
            val multiSelect = parts.getOrNull(2)?.trim() == "MULTI"
            val choices = parts[1].split(",").mapNotNull { entry ->
                val pair = entry.split(":")
                if (pair.isEmpty()) return@mapNotNull null
                val label = pair[0].trim()
                val extra = pair.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
                DishOptionChoice(label = label, extraPriceToman = extra)
            }
            if (choices.isEmpty()) null else DishOptionGroup(groupName, multiSelect, choices)
        }
    }
}

data class DishOptionGroup(
    val title: String,
    val multiSelect: Boolean,
    val choices: List<DishOptionChoice>
)

data class DishOptionChoice(
    val label: String,
    val extraPriceToman: Int
)

data class CartItem(
    val cartKey: String,
    val menuItem: MenuItem,
    val restaurantId: String,
    val restaurantName: String,
    val restaurantOwnerId: String,
    val quantity: Int,
    val selectedOptionsText: String,
    val unitPriceToman: Int
) {
    val totalPriceToman: Int get() = unitPriceToman * quantity
}

@Keep
@IgnoreExtraProperties
data class OrderItemEntry(
    val itemId: String = "",
    val name: String = "",
    val quantity: Long = 1L,
    val unitPriceToman: Long = 0L,
    val selectedOptions: String = ""
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val restaurantId: String = "",
    val restaurantName: String = "",
    val restaurantOwnerId: String = "",
    val courierId: String = "",
    val courierName: String = "",
    val deliveryAddress: String = "",
    val deliveryDistrict: String = "",
    val orderNotes: String = "",
    val deliveryTimeSlot: String = "ارسال فوری (۳۵ دقیقه)",
    val paymentMethod: String = "ONLINE_GATEWAY",
    val paymentStatus: String = "PAID",
    val gatewayRef: String = "",
    val status: String = "PENDING_RESTAURANT",
    val cancellationReason: String = "",
    val prepMinutes: Long = 25L,
    val subtotalToman: Long = 0L,
    val deliveryFeeToman: Long = 0L,
    val discountToman: Long = 0L,
    val totalToman: Long = 0L,
    val commissionToman: Long = 0L,
    val courierFeeToman: Long = 0L,
    val couponCode: String = "",
    val items: List<Map<String, Any>> = emptyList(),
    val jalaliDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedItems(): List<OrderItemEntry> {
        return items.map { map ->
            OrderItemEntry(
                itemId = (map["itemId"] as? String).orEmpty(),
                name = (map["name"] as? String).orEmpty(),
                quantity = (map["quantity"] as? Number)?.toLong() ?: 1L,
                unitPriceToman = (map["unitPriceToman"] as? Number)?.toLong() ?: 0L,
                selectedOptions = (map["selectedOptions"] as? String).orEmpty()
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val restaurantId: String = "",
    val orderId: String? = null,
    val rating: Long = 5L,
    val comment: String = "",
    val published: Boolean = true,
    val jalaliDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val title: String = "",
    val discountPercent: Long = 10L,
    val maxDiscountToman: Long = 100000L,
    val minOrderToman: Long = 200000L,
    val active: Boolean = true,
    val ownerId: String = "",
    val expiryJalali: String = "۱۴۰۵/۱۲/۲۹",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    val jalaliDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
