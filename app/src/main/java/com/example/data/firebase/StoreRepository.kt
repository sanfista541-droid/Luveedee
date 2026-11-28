package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.StoreDataSource
import com.example.data.catalog.StoreCatalog
import com.example.data.model.CartItem
import com.example.data.model.DeliveryStage
import com.example.data.model.DeliveryTracking
import com.example.data.model.InventoryItem
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.ShippingMethod
import com.example.data.model.StoreProduct
import com.example.data.model.TradeInCondition
import com.example.data.model.TradeInQuote
import com.example.data.model.WelcomeReward
import com.example.data.model.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class StoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : StoreDataSource {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing VoltMobile store.")
    }

    // --- REALTIME SNAPSHOT STREAMS ---

    override fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/cart"
        emitAll(
            db.collection("users").document(userId).collection("cart")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeWishlist(userId: String): Flow<List<WishlistItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/wishlist"
        emitAll(
            db.collection("users").document(userId).collection("wishlist")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeOrders(userId: String): Flow<List<Order>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/orders"
        emitAll(
            db.collection("users").document(userId).collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeDeliveries(userId: String): Flow<List<DeliveryTracking>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/deliveries"
        emitAll(
            db.collection("users").document(userId).collection("deliveries")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DeliveryTracking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeTradeIns(userId: String): Flow<List<TradeInQuote>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/tradeIns"
        emitAll(
            db.collection("users").document(userId).collection("tradeIns")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TradeInQuote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeInventory(userId: String): Flow<List<InventoryItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/inventory"
        emitAll(
            db.collection("users").document(userId).collection("inventory")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(InventoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeWelcomeReward(userId: String): Flow<WelcomeReward?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/rewards/welcome_bonus"
        emitAll(
            db.collection("users").document(userId).collection("rewards").document("welcome_bonus")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(WelcomeReward::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun seedWelcomeRewardIfNew(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/rewards/welcome_bonus"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("rewards").document("welcome_bonus")
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) return Result.success(Unit)
            val payload = mapOf(
                "userId" to uid,
                "title" to "Welcome Sign-Up Bonus",
                "creditAmount" to 100.0,
                "minOrderSubtotal" to 300.0,
                "redeemed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- CART MUTATIONS ---

    override suspend fun addToCart(
        product: StoreProduct,
        selectedColor: String,
        selectedStorage: String,
        selectedCarrier: String,
        unitPrice: Double,
        existingCart: List<CartItem>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cart"
        return try {
            val uid = requireUserId()
            require(unitPrice > 0.0 && unitPrice <= 10000.0) { "Invalid unit price" }

            val matchingItem = existingCart.firstOrNull {
                it.productId == product.id &&
                    it.selectedColor == selectedColor &&
                    it.selectedStorage == selectedStorage &&
                    it.selectedCarrier == selectedCarrier
            }

            if (matchingItem != null && matchingItem.id.isNotBlank()) {
                val nextQty = (matchingItem.quantity + 1L).coerceAtMost(10L)
                return updateCartQuantity(matchingItem.id, nextQty)
            }

            val docRef = db.collection("users").document(uid).collection("cart").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "productId" to product.id,
                "productName" to product.name.take(120),
                "brand" to product.brand.take(40),
                "selectedColor" to selectedColor.take(40),
                "selectedStorage" to selectedStorage.take(20),
                "selectedCarrier" to selectedCarrier.take(30),
                "unitPrice" to unitPrice,
                "quantity" to 1L,
                "drawableKey" to product.drawableKey.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path

            if (newQuantity <= 0L) {
                docRef.delete().await()
            } else {
                val clamped = newQuantity.coerceIn(1L, 10L)
                docRef.update(
                    mapOf(
                        "quantity" to clamped,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- WISHLIST MUTATIONS ---

    override suspend fun toggleWishlist(product: StoreProduct, isCurrentlySaved: Boolean): Result<Boolean> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wishlist/${product.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("wishlist").document(product.id)
            docPath = docRef.path
            if (isCurrentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "productName" to product.name.take(120),
                    "brand" to product.brand.take(40),
                    "basePrice" to product.basePrice,
                    "drawableKey" to product.drawableKey.take(64),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- TRADE-IN QUOTES ---

    override suspend fun saveTradeInQuote(
        deviceModel: String,
        storage: String,
        condition: TradeInCondition,
        estimatedValue: Double,
        applied: Boolean,
        existingQuotes: List<TradeInQuote>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tradeIns"
        return try {
            val uid = requireUserId()
            require(deviceModel.trim().length in 2..80) { "Invalid device model" }
            require(estimatedValue in 10.0..2000.0) { "Estimated value out of bounds" }

            val batch = db.batch()
            if (applied) {
                existingQuotes.filter { it.applied && it.id.isNotBlank() }.forEach { other ->
                    val otherRef = db.collection("users").document(uid).collection("tradeIns").document(other.id)
                    batch.update(
                        otherRef,
                        mapOf(
                            "applied" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val docRef = db.collection("users").document(uid).collection("tradeIns").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "deviceModel" to deviceModel.trim().take(80),
                "storage" to storage.trim().take(20),
                "condition" to condition.name,
                "estimatedValue" to estimatedValue,
                "applied" to applied,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(docRef, payload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun toggleTradeInApplied(
        quoteId: String,
        apply: Boolean,
        allQuotes: List<TradeInQuote>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tradeIns/$quoteId"
        return try {
            val uid = requireUserId()
            require(quoteId.isNotBlank()) { "Trade-in quote ID must not be blank" }
            val batch = db.batch()
            if (apply) {
                allQuotes.filter { it.applied && it.id != quoteId && it.id.isNotBlank() }.forEach { other ->
                    val otherRef = db.collection("users").document(uid).collection("tradeIns").document(other.id)
                    batch.update(
                        otherRef,
                        mapOf("applied" to false, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }
            val targetRef = db.collection("users").document(uid).collection("tradeIns").document(quoteId)
            docPath = targetRef.path
            batch.update(
                targetRef,
                mapOf("applied" to apply, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteTradeInQuote(quoteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tradeIns/$quoteId"
        return try {
            val uid = requireUserId()
            require(quoteId.isNotBlank()) { "Trade-in quote ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("tradeIns").document(quoteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- CHECKOUT & ORDERS ---

    override suspend fun placeOrder(
        cartItems: List<CartItem>,
        appliedTradeIn: TradeInQuote?,
        shippingMethod: ShippingMethod,
        shippingName: String,
        shippingAddress: String,
        shippingCityZip: String,
        contactPhone: String,
        paymentMethod: String,
        subtotal: Double,
        tradeInDiscount: Double,
        welcomeDiscount: Double,
        freeGift: String,
        redeemWelcomeBonus: Boolean,
        shippingCost: Double,
        taxAmount: Double,
        totalAmount: Double,
        inventoryItems: List<InventoryItem>,
        destinationLatitude: Double?,
        destinationLongitude: Double?
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders"
        return try {
            val uid = requireUserId()
            require(cartItems.isNotEmpty() && cartItems.size <= 20) { "Cart must contain 1 to 20 items" }
            val cleanName = shippingName.trim()
            val cleanAddr = shippingAddress.trim()
            val cleanCityZip = shippingCityZip.trim()
            val cleanPhone = contactPhone.trim()
            require(cleanName.length in 2..80) { "Recipient name must be 2 to 80 characters" }
            require(cleanAddr.length in 5..200) { "Shipping address must be 5 to 200 characters" }
            require(cleanCityZip.length in 3..100) { "City & ZIP must be 3 to 100 characters" }
            require(cleanPhone.length in 6..25) { "Contact phone must be 6 to 25 characters" }

            val orderNumber = "VM-${Random.nextInt(100000, 999999)}"
            val itemCount = cartItems.sumOf { it.quantity }.coerceIn(1L, 50L)
            val summary = cartItems.joinToString(", ") {
                "${it.quantity}x ${it.productName} (${it.selectedStorage})"
            }.take(500)

            val lineMaps = cartItems.map { item ->
                mapOf(
                    "productId" to item.productId,
                    "productName" to item.productName,
                    "selectedColor" to item.selectedColor,
                    "selectedStorage" to item.selectedStorage,
                    "selectedCarrier" to item.selectedCarrier,
                    "unitPrice" to item.unitPrice,
                    "quantity" to item.quantity
                )
            }

            val safeWelcomeDiscount = welcomeDiscount.coerceIn(0.0, 100.0)
            val orderRef = db.collection("users").document(uid).collection("orders").document()
            docPath = orderRef.path
            val orderPayload = mapOf(
                "userId" to uid,
                "orderNumber" to orderNumber,
                "status" to OrderStatus.CONFIRMED.name,
                "itemsSummary" to summary,
                "itemCount" to itemCount,
                "items" to lineMaps,
                "subtotal" to subtotal,
                "tradeInDiscount" to tradeInDiscount,
                "welcomeDiscount" to safeWelcomeDiscount,
                "freeGift" to freeGift.trim().take(80),
                "shippingCost" to shippingCost.coerceAtLeast(0.0),
                "taxAmount" to taxAmount,
                "totalAmount" to totalAmount.coerceAtLeast(1.0),
                "shippingName" to cleanName,
                "shippingAddress" to cleanAddr,
                "shippingCityZip" to cleanCityZip,
                "contactPhone" to cleanPhone,
                "shippingMethod" to shippingMethod.name,
                "paymentMethod" to paymentMethod.take(50),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val deliveryRef = db.collection("users").document(uid).collection("deliveries").document(orderRef.id)
            val destAddrSummary = "$cleanAddr, $cleanCityZip".take(240)
            val trackingPayload = buildInitialDeliveryPayload(
                uid = uid,
                orderId = orderRef.id,
                orderNumber = orderNumber,
                shippingMethod = shippingMethod,
                destinationAddress = destAddrSummary,
                destinationLatitude = destinationLatitude,
                destinationLongitude = destinationLongitude
            )

            val batch = db.batch()
            batch.set(orderRef, orderPayload)
            batch.set(deliveryRef, trackingPayload)
            cartItems.filter { it.id.isNotBlank() }.forEach { item ->
                val cartRef = db.collection("users").document(uid).collection("cart").document(item.id)
                batch.delete(cartRef)
            }
            if (appliedTradeIn != null && appliedTradeIn.id.isNotBlank() && tradeInDiscount > 0.0) {
                val tiRef = db.collection("users").document(uid).collection("tradeIns").document(appliedTradeIn.id)
                batch.delete(tiRef)
            }
            if (redeemWelcomeBonus && safeWelcomeDiscount > 0.0) {
                val rewardRef = db.collection("users").document(uid).collection("rewards").document("welcome_bonus")
                batch.update(
                    rewardRef,
                    mapOf(
                        "redeemed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            // Decrement live store inventory stock for matching SKUs
            val orderedQtyByProduct = cartItems.groupBy { it.productId }
                .mapValues { (_, list) -> list.sumOf { it.quantity } }
            inventoryItems.forEach { inv ->
                val decQty = orderedQtyByProduct[inv.productId] ?: 0L
                if (decQty > 0L && inv.id.isNotBlank()) {
                    val invRef = db.collection("users").document(uid).collection("inventory").document(inv.id)
                    val nextStock = (inv.stockCount - decQty).coerceIn(0L, 10000L)
                    batch.update(
                        invRef,
                        mapOf(
                            "stockCount" to nextStock,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun ensureDeliveryTrackingForOrder(
        order: Order,
        destinationLatitude: Double?,
        destinationLongitude: Double?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/deliveries/${order.id}"
        return try {
            val uid = requireUserId()
            if (order.id.isBlank() || OrderStatus.fromRaw(order.status) == OrderStatus.CANCELLED) {
                return Result.success(Unit)
            }
            val deliveryRef = db.collection("users").document(uid).collection("deliveries").document(order.id)
            docPath = deliveryRef.path
            val existing = deliveryRef.get().await()
            if (existing.exists()) return Result.success(Unit)

            val shippingMethod = ShippingMethod.fromRaw(order.shippingMethod)
            val destAddr = "${order.shippingAddress}, ${order.shippingCityZip}".trim().take(240)
                .ifBlank { "Verified Delivery Address" }
            val payload = buildInitialDeliveryPayload(
                uid = uid,
                orderId = order.id,
                orderNumber = order.orderNumber.ifBlank { "VM-ORDER" },
                shippingMethod = shippingMethod,
                destinationAddress = destAddr,
                destinationLatitude = destinationLatitude,
                destinationLongitude = destinationLongitude
            )
            deliveryRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateDeliveryDestinationPin(
        orderId: String,
        latitude: Double,
        longitude: Double,
        addressSummary: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/deliveries/$orderId"
        return try {
            val uid = requireUserId()
            require(orderId.isNotBlank()) { "Order ID must not be blank" }
            val safeLat = latitude.coerceIn(-90.0, 90.0)
            val safeLng = longitude.coerceIn(-180.0, 180.0)
            val safeAddr = addressSummary.trim().take(240).ifBlank { "GPS Pinned Destination" }
            val deliveryRef = db.collection("users").document(uid).collection("deliveries").document(orderId)
            docPath = deliveryRef.path
            deliveryRef.update(
                mapOf(
                    "destinationLatitude" to safeLat,
                    "destinationLongitude" to safeLng,
                    "destinationAddress" to safeAddr,
                    "lastCheckpointNote" to "Customer updated live drop-off GPS coordinates.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun buildInitialDeliveryPayload(
        uid: String,
        orderId: String,
        orderNumber: String,
        shippingMethod: ShippingMethod,
        destinationAddress: String,
        destinationLatitude: Double?,
        destinationLongitude: Double?
    ): Map<String, Any> {
        val destLat = (destinationLatitude ?: 30.2849).coerceIn(-90.0, 90.0)
        val destLng = (destinationLongitude ?: -97.7341).coerceIn(-180.0, 180.0)
        val originLat = if (destinationLatitude != null) {
            (destLat - 0.042).coerceIn(-89.5, 89.5)
        } else {
            30.2672
        }
        val originLng = if (destinationLongitude != null) {
            (destLng - 0.036).coerceIn(-179.5, 179.5)
        } else {
            -97.7431
        }
        val courierName = if (shippingMethod == ShippingMethod.SAME_DAY) {
            "VoltExpress Same-Day Courier"
        } else {
            "VoltPriority 2-Day Air & Ground"
        }
        val courierVehicle = if (shippingMethod == ShippingMethod.SAME_DAY) {
            "EV Van #VM-14"
        } else {
            "Priority Hub Sprinter #VM-208"
        }
        val etaMinutes = if (shippingMethod == ShippingMethod.SAME_DAY) 135L else 1440L
        return mapOf(
            "userId" to uid,
            "orderId" to orderId,
            "orderNumber" to orderNumber.take(24),
            "deliveryStage" to DeliveryStage.ORDER_CONFIRMED.name,
            "courierName" to courierName,
            "courierVehicle" to courierVehicle,
            "trackingCode" to "VOLT-${orderNumber.removePrefix("VM-")}".take(40),
            "currentLocationLabel" to "VoltMobile Regional Fulfillment Hub",
            "lastCheckpointNote" to "Order confirmed & factory-sealed IMEI check queued.",
            "courierLatitude" to originLat,
            "courierLongitude" to originLng,
            "originLatitude" to originLat,
            "originLongitude" to originLng,
            "destinationLatitude" to destLat,
            "destinationLongitude" to destLng,
            "destinationAddress" to destinationAddress.take(240),
            "etaMinutes" to etaMinutes,
            "progressPercent" to DeliveryStage.ORDER_CONFIRMED.defaultProgress.toLong(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    // --- INVENTORY MANAGEMENT ---

    override suspend fun seedInitialInventoryIfEmpty(force: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory"
        return try {
            val uid = requireUserId()
            val invCol = db.collection("users").document(uid).collection("inventory")
            docPath = invCol.path
            if (!force) {
                val existing = invCol.limit(1).get().await()
                if (!existing.isEmpty) return Result.success(Unit)
            }
            val batch = db.batch()
            StoreCatalog.products.forEach { product ->
                val docRef = invCol.document(product.id)
                val defaultStorage = product.storageOptions.firstOrNull()?.label ?: "256GB"
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "brand" to product.brand.take(40),
                    "model" to product.name.take(120),
                    "price" to product.basePrice,
                    "storageCapacity" to defaultStorage.take(30),
                    "stockCount" to product.inStockCount.toLong().coerceIn(0L, 10000L),
                    "drawableKey" to product.drawableKey.take(64),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun createInventoryItem(
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long,
        drawableKey: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory"
        return try {
            val uid = requireUserId()
            val cleanBrand = brand.trim()
            val cleanModel = model.trim()
            val cleanStorage = storageCapacity.trim()
            require(cleanBrand.length in 1..40) { "Brand must be 1 to 40 characters" }
            require(cleanModel.length in 1..120) { "Model must be 1 to 120 characters" }
            require(price > 0.0 && price <= 10000.0) { "Price must be between $0.01 and $10,000" }
            require(cleanStorage.length in 2..30) { "Storage capacity must be 2 to 30 characters" }
            require(stockCount in 0L..10000L) { "Stock count must be between 0 and 10,000" }

            val docRef = db.collection("users").document(uid).collection("inventory").document()
            docPath = docRef.path
            val slug = "sku_${docRef.id}".take(64)
            val payload = mapOf(
                "userId" to uid,
                "productId" to slug,
                "brand" to cleanBrand,
                "model" to cleanModel,
                "price" to price,
                "storageCapacity" to cleanStorage,
                "stockCount" to stockCount,
                "drawableKey" to drawableKey.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateInventoryItem(
        inventoryId: String,
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory/$inventoryId"
        return try {
            val uid = requireUserId()
            require(inventoryId.isNotBlank()) { "Inventory ID must not be blank" }
            val cleanBrand = brand.trim()
            val cleanModel = model.trim()
            val cleanStorage = storageCapacity.trim()
            require(cleanBrand.length in 1..40) { "Brand must be 1 to 40 characters" }
            require(cleanModel.length in 1..120) { "Model must be 1 to 120 characters" }
            require(price > 0.0 && price <= 10000.0) { "Price must be between $0.01 and $10,000" }
            require(cleanStorage.length in 2..30) { "Storage capacity must be 2 to 30 characters" }
            require(stockCount in 0L..10000L) { "Stock count must be between 0 and 10,000" }

            val docRef = db.collection("users").document(uid).collection("inventory").document(inventoryId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "brand" to cleanBrand,
                    "model" to cleanModel,
                    "price" to price,
                    "storageCapacity" to cleanStorage,
                    "stockCount" to stockCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun adjustInventoryStock(inventoryId: String, newStockCount: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory/$inventoryId"
        return try {
            val uid = requireUserId()
            require(inventoryId.isNotBlank()) { "Inventory ID must not be blank" }
            val clamped = newStockCount.coerceIn(0L, 10000L)
            val docRef = db.collection("users").document(uid).collection("inventory").document(inventoryId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "stockCount" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteInventoryItem(inventoryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory/$inventoryId"
        return try {
            val uid = requireUserId()
            require(inventoryId.isNotBlank()) { "Inventory ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("inventory").document(inventoryId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun cancelOrder(orderId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/$orderId"
        return try {
            val uid = requireUserId()
            require(orderId.isNotBlank()) { "Order ID must not be blank" }
            val orderRef = db.collection("users").document(uid).collection("orders").document(orderId)
            val deliveryRef = db.collection("users").document(uid).collection("deliveries").document(orderId)
            docPath = orderRef.path
            val deliverySnap = try {
                deliveryRef.get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            val batch = db.batch()
            batch.update(
                orderRef,
                mapOf(
                    "status" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (deliverySnap != null && deliverySnap.exists()) {
                val currentStage = deliverySnap.getString("deliveryStage")
                if (currentStage != DeliveryStage.CANCELLED.name && currentStage != DeliveryStage.DELIVERED.name) {
                    batch.update(
                        deliveryRef,
                        mapOf(
                            "deliveryStage" to DeliveryStage.CANCELLED.name,
                            "lastCheckpointNote" to "Order cancelled by customer before delivery.",
                            "etaMinutes" to 0L,
                            "progressPercent" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
