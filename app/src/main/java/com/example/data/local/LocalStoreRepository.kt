package com.example.data.local

import androidx.room.withTransaction
import com.example.data.StoreDataSource
import com.example.data.catalog.StoreCatalog
import com.example.data.model.CartItem
import com.example.data.model.DeliveryStage
import com.example.data.model.DeliveryTracking
import com.example.data.model.InventoryItem
import com.example.data.model.Order
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.ShippingMethod
import com.example.data.model.StoreProduct
import com.example.data.model.TradeInCondition
import com.example.data.model.TradeInQuote
import com.example.data.model.WelcomeReward
import com.example.data.model.WishlistItem
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date
import java.util.UUID
import kotlin.random.Random

class LocalStoreRepository(
    private val db: VoltMobileDatabase,
    private val currentUserId: String
) : StoreDataSource {

    private val dao = db.localStoreDao()

    private fun requireUserId(): String {
        return currentUserId.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in to access VoltMobile.")
    }

    private fun Long.toTimestamp(): Timestamp = Timestamp(Date(this))

    override fun observeCart(userId: String): Flow<List<CartItem>> =
        dao.observeCart(userId).map { list ->
            list.map {
                CartItem(
                    id = it.id,
                    userId = it.userId,
                    productId = it.productId,
                    productName = it.productName,
                    brand = it.brand,
                    selectedColor = it.selectedColor,
                    selectedStorage = it.selectedStorage,
                    selectedCarrier = it.selectedCarrier,
                    unitPrice = it.unitPrice,
                    quantity = it.quantity,
                    drawableKey = it.drawableKey,
                    createdAt = it.createdAtEpochMs.toTimestamp(),
                    updatedAt = it.updatedAtEpochMs.toTimestamp()
                )
            }
        }

    override fun observeWishlist(userId: String): Flow<List<WishlistItem>> =
        dao.observeWishlist(userId).map { list ->
            list.map {
                WishlistItem(
                    id = it.productId,
                    userId = it.userId,
                    productId = it.productId,
                    productName = it.productName,
                    brand = it.brand,
                    basePrice = it.basePrice,
                    drawableKey = it.drawableKey,
                    createdAt = it.createdAtEpochMs.toTimestamp()
                )
            }
        }

    override fun observeOrders(userId: String): Flow<List<Order>> =
        dao.observeOrders(userId).map { list ->
            list.map {
                Order(
                    id = it.id,
                    userId = it.userId,
                    orderNumber = it.orderNumber,
                    status = it.status,
                    itemsSummary = it.itemsSummary,
                    itemCount = it.itemCount,
                    items = decodeLineItems(it.itemsJson),
                    subtotal = it.subtotal,
                    tradeInDiscount = it.tradeInDiscount,
                    welcomeDiscount = it.welcomeDiscount,
                    freeGift = it.freeGift,
                    shippingCost = it.shippingCost,
                    taxAmount = it.taxAmount,
                    totalAmount = it.totalAmount,
                    shippingName = it.shippingName,
                    shippingAddress = it.shippingAddress,
                    shippingCityZip = it.shippingCityZip,
                    contactPhone = it.contactPhone,
                    shippingMethod = it.shippingMethod,
                    paymentMethod = it.paymentMethod,
                    createdAt = it.createdAtEpochMs.toTimestamp(),
                    updatedAt = it.updatedAtEpochMs.toTimestamp()
                )
            }
        }

    override fun observeDeliveries(userId: String): Flow<List<DeliveryTracking>> =
        dao.observeDeliveries(userId).map { list ->
            list.map {
                DeliveryTracking(
                    id = it.orderId,
                    userId = it.userId,
                    orderId = it.orderId,
                    orderNumber = it.orderNumber,
                    deliveryStage = it.deliveryStage,
                    courierName = it.courierName,
                    courierVehicle = it.courierVehicle,
                    trackingCode = it.trackingCode,
                    currentLocationLabel = it.currentLocationLabel,
                    lastCheckpointNote = it.lastCheckpointNote,
                    courierLatitude = it.courierLatitude,
                    courierLongitude = it.courierLongitude,
                    originLatitude = it.originLatitude,
                    originLongitude = it.originLongitude,
                    destinationLatitude = it.destinationLatitude,
                    destinationLongitude = it.destinationLongitude,
                    destinationAddress = it.destinationAddress,
                    etaMinutes = it.etaMinutes,
                    progressPercent = it.progressPercent,
                    createdAt = it.createdAtEpochMs.toTimestamp(),
                    updatedAt = it.updatedAtEpochMs.toTimestamp()
                )
            }
        }

    override fun observeTradeIns(userId: String): Flow<List<TradeInQuote>> =
        dao.observeTradeIns(userId).map { list ->
            list.map {
                TradeInQuote(
                    id = it.id,
                    userId = it.userId,
                    deviceModel = it.deviceModel,
                    storage = it.storage,
                    condition = it.condition,
                    estimatedValue = it.estimatedValue,
                    applied = it.applied,
                    createdAt = it.createdAtEpochMs.toTimestamp(),
                    updatedAt = it.updatedAtEpochMs.toTimestamp()
                )
            }
        }

    override fun observeInventory(userId: String): Flow<List<InventoryItem>> =
        dao.observeInventory(userId).map { list ->
            list.map {
                InventoryItem(
                    id = it.id,
                    userId = it.userId,
                    productId = it.productId,
                    brand = it.brand,
                    model = it.model,
                    price = it.price,
                    storageCapacity = it.storageCapacity,
                    stockCount = it.stockCount,
                    drawableKey = it.drawableKey,
                    createdAt = it.createdAtEpochMs.toTimestamp(),
                    updatedAt = it.updatedAtEpochMs.toTimestamp()
                )
            }
        }

    override fun observeWelcomeReward(userId: String): Flow<WelcomeReward?> =
        dao.observeWelcomeReward(userId).map { entity ->
            entity?.let {
                WelcomeReward(
                    id = "welcome_bonus",
                    userId = it.userId,
                    title = it.title,
                    creditAmount = it.creditAmount,
                    minOrderSubtotal = it.minOrderSubtotal,
                    redeemed = it.redeemed,
                    createdAt = it.createdAtEpochMs.toTimestamp(),
                    updatedAt = it.updatedAtEpochMs.toTimestamp()
                )
            }
        }

    override suspend fun seedWelcomeRewardIfNew(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            dao.insertWelcomeRewardIfAbsent(
                LocalWelcomeRewardEntity(
                    userId = uid,
                    title = "Welcome Sign-Up Bonus",
                    creditAmount = 100.0,
                    minOrderSubtotal = 300.0,
                    redeemed = false,
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addToCart(
        product: StoreProduct,
        selectedColor: String,
        selectedStorage: String,
        selectedCarrier: String,
        unitPrice: Double,
        existingCart: List<CartItem>
    ): Result<Unit> {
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
                return updateCartQuantity(matchingItem.id, (matchingItem.quantity + 1L).coerceAtMost(10L))
            }

            val now = System.currentTimeMillis()
            dao.upsertCartItem(
                LocalCartItemEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    productId = product.id,
                    productName = product.name.take(120),
                    brand = product.brand.take(40),
                    selectedColor = selectedColor.take(40),
                    selectedStorage = selectedStorage.take(20),
                    selectedCarrier = selectedCarrier.take(30),
                    unitPrice = unitPrice,
                    quantity = 1L,
                    drawableKey = product.drawableKey.take(64),
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID must not be blank" }
            if (newQuantity <= 0L) {
                dao.deleteCartItem(cartItemId, uid)
            } else {
                dao.updateCartQuantity(cartItemId, uid, newQuantity.coerceIn(1L, 10L), System.currentTimeMillis())
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID must not be blank" }
            dao.deleteCartItem(cartItemId, uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleWishlist(product: StoreProduct, isCurrentlySaved: Boolean): Result<Boolean> {
        return try {
            val uid = requireUserId()
            if (isCurrentlySaved) {
                dao.deleteWishlistItem(uid, product.id)
                Result.success(false)
            } else {
                dao.insertWishlistItem(
                    LocalWishlistItemEntity(
                        userId = uid,
                        productId = product.id,
                        productName = product.name.take(120),
                        brand = product.brand.take(40),
                        basePrice = product.basePrice,
                        drawableKey = product.drawableKey.take(64),
                        createdAtEpochMs = System.currentTimeMillis()
                    )
                )
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveTradeInQuote(
        deviceModel: String,
        storage: String,
        condition: TradeInCondition,
        estimatedValue: Double,
        applied: Boolean,
        existingQuotes: List<TradeInQuote>
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(deviceModel.trim().length in 2..80) { "Invalid device model" }
            require(estimatedValue in 10.0..2000.0) { "Estimated value out of bounds" }
            val now = System.currentTimeMillis()
            db.withTransaction {
                if (applied) {
                    dao.unapplyAllTradeIns(uid, now)
                }
                dao.insertTradeIn(
                    LocalTradeInEntity(
                        id = UUID.randomUUID().toString(),
                        userId = uid,
                        deviceModel = deviceModel.trim().take(80),
                        storage = storage.trim().take(20),
                        condition = condition.name,
                        estimatedValue = estimatedValue,
                        applied = applied,
                        createdAtEpochMs = now,
                        updatedAtEpochMs = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleTradeInApplied(
        quoteId: String,
        apply: Boolean,
        allQuotes: List<TradeInQuote>
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(quoteId.isNotBlank()) { "Trade-in quote ID must not be blank" }
            val now = System.currentTimeMillis()
            db.withTransaction {
                if (apply) {
                    dao.unapplyAllTradeIns(uid, now)
                }
                dao.updateTradeInApplied(quoteId, uid, apply, now)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTradeInQuote(quoteId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(quoteId.isNotBlank()) { "Trade-in quote ID must not be blank" }
            dao.deleteTradeIn(quoteId, uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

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
            val lineItems = cartItems.map {
                OrderLineItem(
                    productId = it.productId,
                    productName = it.productName,
                    selectedColor = it.selectedColor,
                    selectedStorage = it.selectedStorage,
                    selectedCarrier = it.selectedCarrier,
                    unitPrice = it.unitPrice,
                    quantity = it.quantity
                )
            }
            val now = System.currentTimeMillis()
            val safeWelcomeDiscount = welcomeDiscount.coerceIn(0.0, 100.0)
            val orderedQtyByProduct = cartItems.groupBy { it.productId }
                .mapValues { (_, list) -> list.sumOf { it.quantity } }

            val orderId = UUID.randomUUID().toString()
            val trackingEntity = buildInitialLocalTrackingEntity(
                uid = uid,
                orderId = orderId,
                orderNumber = orderNumber,
                shippingMethod = shippingMethod,
                destinationAddress = "$cleanAddr, $cleanCityZip".take(240),
                destinationLatitude = destinationLatitude,
                destinationLongitude = destinationLongitude,
                now = now
            )

            db.withTransaction {
                dao.insertOrder(
                    LocalOrderEntity(
                        id = orderId,
                        userId = uid,
                        orderNumber = orderNumber,
                        status = OrderStatus.CONFIRMED.name,
                        itemsSummary = summary,
                        itemCount = itemCount,
                        itemsJson = encodeLineItems(lineItems),
                        subtotal = subtotal,
                        tradeInDiscount = tradeInDiscount,
                        welcomeDiscount = safeWelcomeDiscount,
                        freeGift = freeGift.trim().take(80),
                        shippingCost = shippingCost.coerceAtLeast(0.0),
                        taxAmount = taxAmount,
                        totalAmount = totalAmount.coerceAtLeast(1.0),
                        shippingName = cleanName,
                        shippingAddress = cleanAddr,
                        shippingCityZip = cleanCityZip,
                        contactPhone = cleanPhone,
                        shippingMethod = shippingMethod.name,
                        paymentMethod = paymentMethod.take(50),
                        createdAtEpochMs = now,
                        updatedAtEpochMs = now
                    )
                )
                dao.insertDeliveryIfAbsent(trackingEntity)
                dao.clearCartForUser(uid)
                if (appliedTradeIn != null && appliedTradeIn.id.isNotBlank() && tradeInDiscount > 0.0) {
                    dao.deleteTradeIn(appliedTradeIn.id, uid)
                }
                if (redeemWelcomeBonus && safeWelcomeDiscount > 0.0) {
                    dao.markWelcomeRewardRedeemed(uid, now)
                }
                inventoryItems.forEach { inv ->
                    val decQty = orderedQtyByProduct[inv.productId] ?: 0L
                    if (decQty > 0L && inv.id.isNotBlank()) {
                        val nextStock = (inv.stockCount - decQty).coerceIn(0L, 10000L)
                        dao.updateInventoryStock(inv.id, uid, nextStock, now)
                    }
                }
            }
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun ensureDeliveryTrackingForOrder(
        order: Order,
        destinationLatitude: Double?,
        destinationLongitude: Double?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (order.id.isBlank() || OrderStatus.fromRaw(order.status) == OrderStatus.CANCELLED) {
                return Result.success(Unit)
            }
            val now = System.currentTimeMillis()
            val destAddr = "${order.shippingAddress}, ${order.shippingCityZip}".trim().take(240)
                .ifBlank { "Verified Delivery Address" }
            dao.insertDeliveryIfAbsent(
                buildInitialLocalTrackingEntity(
                    uid = uid,
                    orderId = order.id,
                    orderNumber = order.orderNumber.ifBlank { "VM-ORDER" },
                    shippingMethod = ShippingMethod.fromRaw(order.shippingMethod),
                    destinationAddress = destAddr,
                    destinationLatitude = destinationLatitude,
                    destinationLongitude = destinationLongitude,
                    now = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateDeliveryDestinationPin(
        orderId: String,
        latitude: Double,
        longitude: Double,
        addressSummary: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(orderId.isNotBlank()) { "Order ID must not be blank" }
            dao.updateDeliveryDestination(
                orderId = orderId,
                userId = uid,
                lat = latitude.coerceIn(-90.0, 90.0),
                lng = longitude.coerceIn(-180.0, 180.0),
                address = addressSummary.trim().take(240).ifBlank { "GPS Pinned Destination" },
                note = "Customer updated live drop-off GPS coordinates.",
                updatedAt = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildInitialLocalTrackingEntity(
        uid: String,
        orderId: String,
        orderNumber: String,
        shippingMethod: ShippingMethod,
        destinationAddress: String,
        destinationLatitude: Double?,
        destinationLongitude: Double?,
        now: Long
    ): LocalDeliveryTrackingEntity {
        val destLat = (destinationLatitude ?: 30.2849).coerceIn(-90.0, 90.0)
        val destLng = (destinationLongitude ?: -97.7341).coerceIn(-180.0, 180.0)
        val originLat = if (destinationLatitude != null) (destLat - 0.042).coerceIn(-89.5, 89.5) else 30.2672
        val originLng = if (destinationLongitude != null) (destLng - 0.036).coerceIn(-179.5, 179.5) else -97.7431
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
        return LocalDeliveryTrackingEntity(
            orderId = orderId,
            userId = uid,
            orderNumber = orderNumber.take(24),
            deliveryStage = DeliveryStage.ORDER_CONFIRMED.name,
            courierName = courierName,
            courierVehicle = courierVehicle,
            trackingCode = "VOLT-${orderNumber.removePrefix("VM-")}".take(40),
            currentLocationLabel = "VoltMobile Regional Fulfillment Hub",
            lastCheckpointNote = "Order confirmed & factory-sealed IMEI check queued.",
            courierLatitude = originLat,
            courierLongitude = originLng,
            originLatitude = originLat,
            originLongitude = originLng,
            destinationLatitude = destLat,
            destinationLongitude = destLng,
            destinationAddress = destinationAddress.take(240),
            etaMinutes = etaMinutes,
            progressPercent = DeliveryStage.ORDER_CONFIRMED.defaultProgress.toLong(),
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )
    }

    override suspend fun seedInitialInventoryIfEmpty(force: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (!force && dao.countInventory(uid) > 0) {
                return Result.success(Unit)
            }
            val now = System.currentTimeMillis()
            val entities = StoreCatalog.products.map { product ->
                val defaultStorage = product.storageOptions.firstOrNull()?.label ?: "256GB"
                LocalInventoryEntity(
                    id = "${uid}_${product.id}",
                    userId = uid,
                    productId = product.id,
                    brand = product.brand.take(40),
                    model = product.name.take(120),
                    price = product.basePrice,
                    storageCapacity = defaultStorage.take(30),
                    stockCount = product.inStockCount.toLong().coerceIn(0L, 10000L),
                    drawableKey = product.drawableKey.take(64),
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            }
            dao.upsertInventoryItems(entities)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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

            val rowId = UUID.randomUUID().toString()
            val slug = "sku_${rowId.replace("-", "").take(16)}"
            val now = System.currentTimeMillis()
            dao.upsertInventoryItem(
                LocalInventoryEntity(
                    id = rowId,
                    userId = uid,
                    productId = slug,
                    brand = cleanBrand,
                    model = cleanModel,
                    price = price,
                    storageCapacity = cleanStorage,
                    stockCount = stockCount,
                    drawableKey = drawableKey.take(64),
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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

            dao.updateInventoryItem(
                id = inventoryId,
                userId = uid,
                brand = cleanBrand,
                model = cleanModel,
                price = price,
                storageCapacity = cleanStorage,
                stockCount = stockCount,
                updatedAt = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun adjustInventoryStock(inventoryId: String, newStockCount: Long): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(inventoryId.isNotBlank()) { "Inventory ID must not be blank" }
            dao.updateInventoryStock(inventoryId, uid, newStockCount.coerceIn(0L, 10000L), System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteInventoryItem(inventoryId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(inventoryId.isNotBlank()) { "Inventory ID must not be blank" }
            dao.deleteInventoryItem(inventoryId, uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelOrder(orderId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(orderId.isNotBlank()) { "Order ID must not be blank" }
            val now = System.currentTimeMillis()
            db.withTransaction {
                dao.cancelOrder(orderId, uid, OrderStatus.CANCELLED.name, now)
                dao.cancelDeliveryTracking(
                    orderId = orderId,
                    userId = uid,
                    stage = DeliveryStage.CANCELLED.name,
                    note = "Order cancelled by customer before delivery.",
                    updatedAt = now
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun encodeLineItems(items: List<OrderLineItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("productId", item.productId)
                    put("productName", item.productName)
                    put("selectedColor", item.selectedColor)
                    put("selectedStorage", item.selectedStorage)
                    put("selectedCarrier", item.selectedCarrier)
                    put("unitPrice", item.unitPrice)
                    put("quantity", item.quantity)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeLineItems(json: String): List<OrderLineItem> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { index ->
                val obj = arr.getJSONObject(index)
                OrderLineItem(
                    productId = obj.optString("productId"),
                    productName = obj.optString("productName"),
                    selectedColor = obj.optString("selectedColor"),
                    selectedStorage = obj.optString("selectedStorage"),
                    selectedCarrier = obj.optString("selectedCarrier"),
                    unitPrice = obj.optDouble("unitPrice", 0.0),
                    quantity = obj.optLong("quantity", 1L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
