package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.FavoriteRestaurant
import com.example.data.model.MenuItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Restaurant
import com.example.data.model.Review
import com.example.data.model.SeedData
import com.example.data.model.SupportTicket
import com.example.data.model.UserAddress
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.util.PersianUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NanOSofrehRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید با حساب گوگل وارد شده باشد.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    fun observeAddresses(userId: String): Flow<List<UserAddress>> = flow {
        val path = "users/$userId/addresses"
        emitAll(
            db.collection("users").document(userId).collection("addresses")
                .snapshots()
                .map { it.toObjects(UserAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeWalletTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
        val path = "users/$userId/wallet_transactions"
        emitAll(
            db.collection("users").document(userId).collection("wallet_transactions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteRestaurant>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { it.toObjects(FavoriteRestaurant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeApprovedRestaurants(userId: String): Flow<List<Restaurant>> = flow {
        val path = "restaurants"
        emitAll(
            db.collection("restaurants")
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { it.toObjects(Restaurant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeOwnerRestaurants(ownerId: String): Flow<List<Restaurant>> = flow {
        val path = "restaurants"
        emitAll(
            db.collection("restaurants")
                .whereEqualTo("ownerId", ownerId)
                .snapshots()
                .map { it.toObjects(Restaurant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, ownerId)
        )
    }

    fun observeAvailableMenuItems(userId: String): Flow<List<MenuItem>> = flow {
        val path = "menu_items"
        emitAll(
            db.collection("menu_items")
                .whereEqualTo("available", true)
                .snapshots()
                .map { it.toObjects(MenuItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeOwnerMenuItems(ownerId: String): Flow<List<MenuItem>> = flow {
        val path = "menu_items"
        emitAll(
            db.collection("menu_items")
                .whereEqualTo("ownerId", ownerId)
                .snapshots()
                .map { it.toObjects(MenuItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, ownerId)
        )
    }

    fun observeCustomerOrders(customerId: String): Flow<List<Order>> = flow {
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("customerId", customerId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, customerId)
        )
    }

    fun observeRestaurantOrders(ownerId: String): Flow<List<Order>> = flow {
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("restaurantOwnerId", ownerId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, ownerId)
        )
    }

    fun observeAvailableCourierOrders(userId: String): Flow<List<Order>> = flow {
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("status", OrderStatus.READY_FOR_COURIER.code)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeCourierOrders(courierId: String): Flow<List<Order>> = flow {
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("courierId", courierId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, courierId)
        )
    }

    fun observePublishedReviews(userId: String): Flow<List<Review>> = flow {
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeActiveCoupons(userId: String): Flow<List<Coupon>> = flow {
        val path = "coupons"
        emitAll(
            db.collection("coupons")
                .whereEqualTo("active", true)
                .snapshots()
                .map { it.toObjects(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeUserTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun ensureInitialUserAndSeedData(): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            val firebaseUser = auth.currentUser
            currentPath = "users/$uid"
            val userDoc = db.collection("users").document(uid).get().await()
            if (!userDoc.exists()) {
                val displayName = firebaseUser?.displayName?.takeIf { it.isNotBlank() } ?: "کاربر نان و سفره"
                val userPayload = mapOf(
                    "userId" to uid,
                    "fullName" to displayName,
                    "phone" to (firebaseUser?.phoneNumber ?: "09120000000"),
                    "email" to (firebaseUser?.email ?: ""),
                    "city" to "تهران",
                    "walletBalanceToman" to 750000L,
                    "loyaltyPoints" to 150L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                db.collection("users").document(uid).set(userPayload).await()

                val defaultAddr = mapOf(
                    "title" to "خانه",
                    "fullAddress" to "تهران، خیابان ولیعصر، بالاتر از پارک ساعی، کوچه ساعی یکم، پلاک ۱۴",
                    "district" to "ولیعصر - پارک ساعی",
                    "pelak" to "۱۴",
                    "unit" to "۳",
                    "latitude" to 35.7367,
                    "longitude" to 51.4094,
                    "defaultAddress" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(uid).collection("addresses").document("addr_home").set(defaultAddr).await()

                val welcomeTx = mapOf(
                    "amountToman" to 750000L,
                    "type" to "DEPOSIT",
                    "title" to "هدیه خوش‌آمدگویی کیف پول نان و سفره",
                    "jalaliDate" to PersianUtils.toJalaliDate(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(uid).collection("wallet_transactions").document("tx_welcome").set(welcomeTx).await()

                val welcomeNotif = mapOf(
                    "title" to "به نان و سفره خوش آمدید",
                    "body" to "کد تخفیف SOFREH20 برای ۲۰٪ تخفیف اولین سفارش شما فعال است.",
                    "category" to "PROMO",
                    "readStatus" to false,
                    "jalaliTime" to PersianUtils.toJalaliDateTime(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(uid).collection("notifications").document("notif_welcome").set(welcomeNotif).await()
            }

            // Seed owner's marketplace restaurants/menu/coupons if user has none yet
            val existingOwnerRest = db.collection("restaurants").whereEqualTo("ownerId", uid).limit(1).get().await()
            if (existingOwnerRest.isEmpty) {
                val batch = db.batch()
                SeedData.sampleRestaurants(uid).forEach { (docId, rest) ->
                    val ref = db.collection("restaurants").document(docId)
                    batch.set(ref, mapOf(
                        "ownerId" to rest.ownerId,
                        "name" to rest.name,
                        "category" to rest.category,
                        "city" to rest.city,
                        "district" to rest.district,
                        "address" to rest.address,
                        "description" to rest.description,
                        "workingHours" to rest.workingHours,
                        "rating" to rest.rating,
                        "reviewCount" to rest.reviewCount,
                        "deliveryFeeToman" to rest.deliveryFeeToman,
                        "minOrderToman" to rest.minOrderToman,
                        "estimatedMinutes" to rest.estimatedMinutes,
                        "discountPercent" to rest.discountPercent,
                        "commissionPercent" to rest.commissionPercent,
                        "acceptingOrders" to rest.acceptingOrders,
                        "approvalStatus" to rest.approvalStatus,
                        "imageKey" to rest.imageKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
                SeedData.sampleMenuItems(uid).forEach { (docId, item) ->
                    val ref = db.collection("menu_items").document(docId)
                    batch.set(ref, mapOf(
                        "restaurantId" to item.restaurantId,
                        "ownerId" to item.ownerId,
                        "name" to item.name,
                        "description" to item.description,
                        "ingredients" to item.ingredients,
                        "category" to item.category,
                        "priceToman" to item.priceToman,
                        "promoPriceToman" to item.promoPriceToman,
                        "stockCount" to item.stockCount,
                        "available" to item.available,
                        "bestSeller" to item.bestSeller,
                        "imageKey" to item.imageKey,
                        "optionSpecs" to item.optionSpecs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
                SeedData.sampleCoupons(uid).forEach { (docId, coupon) ->
                    val ref = db.collection("coupons").document(docId)
                    batch.set(ref, mapOf(
                        "code" to coupon.code,
                        "title" to coupon.title,
                        "discountPercent" to coupon.discountPercent,
                        "maxDiscountToman" to coupon.maxDiscountToman,
                        "minOrderToman" to coupon.minOrderToman,
                        "active" to coupon.active,
                        "ownerId" to coupon.ownerId,
                        "expiryJalali" to coupon.expiryJalali,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(fullName: String, phone: String, city: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unknown"}"
        return try {
            val activeUid = requireUserId()
            require(fullName.trim().isNotEmpty()) { "نام و نام خانوادگی نمی‌تواند خالی باشد." }
            db.collection("users").document(activeUid).update(
                mapOf(
                    "fullName" to fullName.trim().take(100),
                    "phone" to phone.trim().take(25),
                    "city" to city.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAddress(address: UserAddress): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unknown"}/addresses"
        return try {
            val uid = requireUserId()
            require(address.title.trim().isNotEmpty() && address.fullAddress.trim().length >= 3) {
                "عنوان و نشانی کامل الزامی است."
            }
            val col = db.collection("users").document(uid).collection("addresses")
            if (address.id.isBlank()) {
                val docRef = col.document()
                docRef.set(
                    mapOf(
                        "title" to address.title.trim().take(60),
                        "fullAddress" to address.fullAddress.trim().take(300),
                        "district" to address.district.trim().ifBlank { "مرکز شهر" }.take(80),
                        "pelak" to address.pelak.trim().take(20),
                        "unit" to address.unit.trim().take(20),
                        "latitude" to address.latitude,
                        "longitude" to address.longitude,
                        "defaultAddress" to address.defaultAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                col.document(address.id).update(
                    mapOf(
                        "title" to address.title.trim().take(60),
                        "fullAddress" to address.fullAddress.trim().take(300),
                        "district" to address.district.trim().ifBlank { "مرکز شهر" }.take(80),
                        "pelak" to address.pelak.trim().take(20),
                        "unit" to address.unit.trim().take(20),
                        "latitude" to address.latitude,
                        "longitude" to address.longitude,
                        "defaultAddress" to address.defaultAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unknown"}/addresses/$addressId"
        return try {
            val uid = requireUserId()
            require(addressId.isNotBlank())
            db.collection("users").document(uid).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun topUpWallet(amountToman: Long): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unknown"}/wallet_transactions"
        return try {
            val uid = requireUserId()
            require(amountToman in 10000L..50000000L) { "مبلغ شارژ معتبر نیست." }
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("wallet_transactions").document()
            val notifRef = userRef.collection("notifications").document()
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "walletBalanceToman" to FieldValue.increment(amountToman),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "amountToman" to amountToman,
                    "type" to "DEPOSIT",
                    "title" to "افزایش اعتبار آنلاین کیف پول",
                    "jalaliDate" to PersianUtils.toJalaliDateTime(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notifRef,
                mapOf(
                    "title" to "کیف پول شارژ شد",
                    "body" to "مبلغ ${PersianUtils.formatToman(amountToman.toInt())} به کیف پول شما اضافه شد.",
                    "category" to "SYSTEM",
                    "readStatus" to false,
                    "jalaliTime" to PersianUtils.toJalaliDateTime(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(restaurant: Restaurant, isCurrentlyFavorite: Boolean): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unknown"}/favorites/${restaurant.id}"
        return try {
            val uid = requireUserId()
            val favRef = db.collection("users").document(uid).collection("favorites").document(restaurant.id)
            if (isCurrentlyFavorite) {
                favRef.delete().await()
            } else {
                favRef.set(
                    mapOf(
                        "restaurantId" to restaurant.id,
                        "restaurantName" to restaurant.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unknown"}/notifications/$notifId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update(mapOf("readStatus" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        profile: UserProfile?,
        restaurant: Restaurant,
        cartItems: List<CartItem>,
        address: UserAddress,
        orderNotes: String,
        deliveryTimeSlot: String,
        paymentMethod: PaymentMethod,
        gatewayRef: String,
        couponCode: String,
        discountToman: Int
    ): Result<String> {
        val path = "orders"
        return try {
            val uid = requireUserId()
            require(cartItems.isNotEmpty()) { "سبد خرید خالی است." }
            val subtotal = cartItems.sumOf { it.totalPriceToman }
            val deliveryFee = restaurant.deliveryFeeToman.toInt()
            val total = (subtotal + deliveryFee - discountToman).coerceAtLeast(0)
            val commission = ((subtotal * restaurant.commissionPercent) / 100L).toInt()
            val courierFee = (deliveryFee * 0.85).toInt().coerceAtLeast(25000)

            if (paymentMethod == PaymentMethod.WALLET) {
                val balance = profile?.walletBalanceToman ?: 0L
                require(balance >= total) { "موجودی کیف پول برای پرداخت این سفارش کافی نیست." }
            }

            val orderRef = db.collection("orders").document()
            val paymentStatus = when (paymentMethod) {
                PaymentMethod.ONLINE_GATEWAY, PaymentMethod.WALLET -> "PAID"
                PaymentMethod.CASH_ON_DELIVERY -> "PENDING"
            }

            val orderItemsMap = cartItems.map { item ->
                mapOf(
                    "itemId" to item.menuItem.id,
                    "name" to item.menuItem.name,
                    "quantity" to item.quantity.toLong(),
                    "unitPriceToman" to item.unitPriceToman.toLong(),
                    "selectedOptions" to item.selectedOptionsText
                )
            }

            val orderPayload = mapOf(
                "customerId" to uid,
                "customerName" to (profile?.fullName?.ifBlank { "مشتری نان و سفره" } ?: "مشتری نان و سفره"),
                "customerPhone" to (profile?.phone ?: "09120000000"),
                "restaurantId" to restaurant.id,
                "restaurantName" to restaurant.name,
                "restaurantOwnerId" to restaurant.ownerId,
                "courierId" to "",
                "courierName" to "",
                "deliveryAddress" to "${address.title}: ${address.fullAddress}",
                "deliveryDistrict" to address.district,
                "orderNotes" to orderNotes.trim().take(300),
                "deliveryTimeSlot" to deliveryTimeSlot.take(80),
                "paymentMethod" to paymentMethod.code,
                "paymentStatus" to paymentStatus,
                "gatewayRef" to gatewayRef.take(120),
                "status" to OrderStatus.PENDING_RESTAURANT.code,
                "cancellationReason" to "",
                "prepMinutes" to restaurant.estimatedMinutes,
                "subtotalToman" to subtotal.toLong(),
                "deliveryFeeToman" to deliveryFee.toLong(),
                "discountToman" to discountToman.toLong(),
                "totalToman" to total.toLong(),
                "commissionToman" to commission.toLong(),
                "courierFeeToman" to courierFee.toLong(),
                "couponCode" to couponCode.trim().take(40),
                "items" to orderItemsMap,
                "jalaliDate" to PersianUtils.toJalaliDateTime(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(orderRef, orderPayload)

            if (paymentMethod == PaymentMethod.WALLET && total > 0) {
                val userRef = db.collection("users").document(uid)
                val txRef = userRef.collection("wallet_transactions").document()
                batch.update(
                    userRef,
                    mapOf(
                        "walletBalanceToman" to FieldValue.increment(-total.toLong()),
                        "loyaltyPoints" to FieldValue.increment((total / 10000).toLong().coerceAtLeast(1L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    txRef,
                    mapOf(
                        "amountToman" to -total.toLong(),
                        "type" to "ORDER_PAYMENT",
                        "title" to "پرداخت سفارش از ${restaurant.name}",
                        "jalaliDate" to PersianUtils.toJalaliDateTime(),
                        "orderId" to orderRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (paymentMethod == PaymentMethod.ONLINE_GATEWAY) {
                val userRef = db.collection("users").document(uid)
                val txRef = userRef.collection("wallet_transactions").document()
                batch.update(
                    userRef,
                    mapOf(
                        "loyaltyPoints" to FieldValue.increment((total / 10000).toLong().coerceAtLeast(1L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    txRef,
                    mapOf(
                        "amountToman" to total.toLong(),
                        "type" to "ORDER_PAYMENT",
                        "title" to "پرداخت اینترنتی (${gatewayRef}) - ${restaurant.name}",
                        "jalaliDate" to PersianUtils.toJalaliDateTime(),
                        "orderId" to orderRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val notifRef = db.collection("users").document(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "title" to "سفارش جدید ثبت شد",
                    "body" to "سفارش شما به ${restaurant.name} ارسال شد و در انتظار تأیید است.",
                    "category" to "ORDER",
                    "readStatus" to false,
                    "jalaliTime" to PersianUtils.toJalaliDateTime(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrderByCustomer(order: Order, reason: String): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            val uid = requireUserId()
            require(order.customerId == uid)
            val newPaymentStatus = if (order.paymentStatus == "PAID") "REFUNDED" else order.paymentStatus
            db.collection("orders").document(order.id).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.code,
                    "cancellationReason" to reason.ifBlank { "لغو توسط مشتری" }.take(250),
                    "paymentStatus" to newPaymentStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (order.paymentStatus == "PAID" && order.totalToman > 0) {
                val userRef = db.collection("users").document(uid)
                val txRef = userRef.collection("wallet_transactions").document()
                val batch = db.batch()
                batch.update(
                    userRef,
                    mapOf(
                        "walletBalanceToman" to FieldValue.increment(order.totalToman),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    txRef,
                    mapOf(
                        "amountToman" to order.totalToman,
                        "type" to "REFUND",
                        "title" to "بازگشت وجه سفارش لغوشده ${order.restaurantName}",
                        "jalaliDate" to PersianUtils.toJalaliDateTime(),
                        "orderId" to order.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderByRestaurant(
        order: Order,
        newStatus: OrderStatus,
        prepMinutes: Int = order.prepMinutes.toInt(),
        rejectionReason: String = ""
    ): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            requireUserId()
            val updateMap = mutableMapOf<String, Any>(
                "status" to newStatus.code,
                "prepMinutes" to prepMinutes.coerceIn(5, 180).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == OrderStatus.CANCELLED) {
                updateMap["cancellationReason"] = rejectionReason.ifBlank { "عدم امکان آماده‌سازی توسط رستوران" }.take(250)
                if (order.paymentStatus == "PAID") {
                    updateMap["paymentStatus"] = "REFUNDED"
                }
            }
            db.collection("orders").document(order.id).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimOrderByCourier(order: Order, courierName: String): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            val uid = requireUserId()
            db.collection("orders").document(order.id).update(
                mapOf(
                    "courierId" to uid,
                    "courierName" to courierName.ifBlank { "پیک نان و سفره" }.take(100),
                    "status" to OrderStatus.COURIER_PICKED_UP.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderByCourier(order: Order, newStatus: OrderStatus): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == OrderStatus.DELIVERED && order.paymentMethod == PaymentMethod.CASH_ON_DELIVERY.code) {
                updates["paymentStatus"] = "PAID"
            }
            db.collection("orders").document(order.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMenuItem(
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
    ): Result<Unit> {
        val path = "menu_items"
        return try {
            val uid = requireUserId()
            require(name.trim().length >= 2 && priceToman > 0) { "نام و قیمت معتبر وارد کنید." }
            if (existingItemId.isNullOrBlank()) {
                val docRef = db.collection("menu_items").document()
                docRef.set(
                    mapOf(
                        "restaurantId" to restaurantId,
                        "ownerId" to uid,
                        "name" to name.trim().take(120),
                        "description" to description.trim().take(500),
                        "ingredients" to "مواد اولیه تازه روز",
                        "category" to category.ifBlank { "غذای ایرانی" },
                        "priceToman" to priceToman,
                        "promoPriceToman" to promoPriceToman.coerceAtLeast(0L),
                        "stockCount" to stockCount.coerceAtLeast(0L),
                        "available" to available,
                        "bestSeller" to false,
                        "imageKey" to imageKey.ifBlank { "kebab" },
                        "optionSpecs" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("menu_items").document(existingItemId).update(
                    mapOf(
                        "name" to name.trim().take(120),
                        "description" to description.trim().take(500),
                        "category" to category.ifBlank { "غذای ایرانی" },
                        "priceToman" to priceToman,
                        "promoPriceToman" to promoPriceToman.coerceAtLeast(0L),
                        "stockCount" to stockCount.coerceAtLeast(0L),
                        "available" to available,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMenuItemAvailability(item: MenuItem): Result<Unit> {
        val path = "menu_items/${item.id}"
        return try {
            requireUserId()
            db.collection("menu_items").document(item.id).update(
                mapOf(
                    "available" to !item.available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adjustMenuItemStock(item: MenuItem, delta: Long): Result<Unit> {
        val path = "menu_items/${item.id}"
        return try {
            requireUserId()
            val nextStock = (item.stockCount + delta).coerceAtLeast(0L)
            db.collection("menu_items").document(item.id).update(
                mapOf(
                    "stockCount" to nextStock,
                    "available" to (nextStock > 0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRestaurantSettings(
        restaurant: Restaurant,
        acceptingOrders: Boolean,
        workingHours: String,
        deliveryFeeToman: Long,
        minOrderToman: Long,
        estimatedMinutes: Long
    ): Result<Unit> {
        val path = "restaurants/${restaurant.id}"
        return try {
            requireUserId()
            db.collection("restaurants").document(restaurant.id).update(
                mapOf(
                    "acceptingOrders" to acceptingOrders,
                    "workingHours" to workingHours.trim().take(80),
                    "deliveryFeeToman" to deliveryFeeToman.coerceAtLeast(0L),
                    "minOrderToman" to minOrderToman.coerceAtLeast(0L),
                    "estimatedMinutes" to estimatedMinutes.coerceIn(5L, 180L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReview(restaurantId: String, orderId: String?, rating: Int, comment: String, userName: String): Result<Unit> {
        val path = "reviews"
        return try {
            val uid = requireUserId()
            require(comment.trim().length >= 2) { "متن نظر باید حداقل ۲ کاراکتر باشد." }
            val docRef = db.collection("reviews").document()
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.ifBlank { "کاربر نان و سفره" }.take(100),
                "restaurantId" to restaurantId,
                "orderId" to orderId,
                "rating" to rating.coerceIn(1, 5).toLong(),
                "comment" to comment.trim().take(500),
                "published" to true,
                "jalaliDate" to PersianUtils.toJalaliDate(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitSupportTicket(subject: String, message: String, userName: String): Result<Unit> {
        val path = "support_tickets"
        return try {
            val uid = requireUserId()
            require(subject.trim().length >= 2 && message.trim().length >= 3) { "موضوع و شرح پیام الزامی است." }
            val docRef = db.collection("support_tickets").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.ifBlank { "کاربر نان و سفره" }.take(100),
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(800),
                    "status" to "OPEN",
                    "adminReply" to "تیکت شما ثبت شد و همکاران پشتیبانی در حال بررسی هستند.",
                    "jalaliDate" to PersianUtils.toJalaliDateTime(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCoupon(code: String, title: String, discountPercent: Long, maxDiscountToman: Long, minOrderToman: Long): Result<Unit> {
        val path = "coupons"
        return try {
            val uid = requireUserId()
            val cleanCode = code.trim().uppercase()
            require(cleanCode.length >= 2 && discountPercent in 1L..90L) { "کد تخفیف و درصد معتبر وارد کنید." }
            val docRef = db.collection("coupons").document()
            docRef.set(
                mapOf(
                    "code" to cleanCode.take(40),
                    "title" to title.trim().ifBlank { "کد تخفیف ویژه" }.take(120),
                    "discountPercent" to discountPercent,
                    "maxDiscountToman" to maxDiscountToman.coerceAtLeast(0L),
                    "minOrderToman" to minOrderToman.coerceAtLeast(0L),
                    "active" to true,
                    "ownerId" to uid,
                    "expiryJalali" to "۱۴۰۵/۱۲/۲۹",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateRestaurantStatus(restaurant: Restaurant, approvalStatus: String, commissionPercent: Long): Result<Unit> {
        val path = "restaurants/${restaurant.id}"
        return try {
            requireUserId()
            db.collection("restaurants").document(restaurant.id).update(
                mapOf(
                    "approvalStatus" to approvalStatus,
                    "commissionPercent" to commissionPercent.coerceIn(0L, 50L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
