package com.example.data

import com.example.data.model.CartItem
import com.example.data.model.DeliveryTracking
import com.example.data.model.InventoryItem
import com.example.data.model.Order
import com.example.data.model.ShippingMethod
import com.example.data.model.StoreProduct
import com.example.data.model.TradeInCondition
import com.example.data.model.TradeInQuote
import com.example.data.model.WelcomeReward
import com.example.data.model.WishlistItem
import kotlinx.coroutines.flow.Flow

interface StoreDataSource {
    fun observeCart(userId: String): Flow<List<CartItem>>
    fun observeWishlist(userId: String): Flow<List<WishlistItem>>
    fun observeOrders(userId: String): Flow<List<Order>>
    fun observeDeliveries(userId: String): Flow<List<DeliveryTracking>>
    fun observeTradeIns(userId: String): Flow<List<TradeInQuote>>
    fun observeInventory(userId: String): Flow<List<InventoryItem>>
    fun observeWelcomeReward(userId: String): Flow<WelcomeReward?>

    suspend fun seedWelcomeRewardIfNew(): Result<Unit>

    suspend fun addToCart(
        product: StoreProduct,
        selectedColor: String,
        selectedStorage: String,
        selectedCarrier: String,
        unitPrice: Double,
        existingCart: List<CartItem>
    ): Result<Unit>

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit>
    suspend fun removeFromCart(cartItemId: String): Result<Unit>
    suspend fun toggleWishlist(product: StoreProduct, isCurrentlySaved: Boolean): Result<Boolean>

    suspend fun saveTradeInQuote(
        deviceModel: String,
        storage: String,
        condition: TradeInCondition,
        estimatedValue: Double,
        applied: Boolean,
        existingQuotes: List<TradeInQuote>
    ): Result<Unit>

    suspend fun toggleTradeInApplied(
        quoteId: String,
        apply: Boolean,
        allQuotes: List<TradeInQuote>
    ): Result<Unit>

    suspend fun deleteTradeInQuote(quoteId: String): Result<Unit>

    suspend fun placeOrder(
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
        inventoryItems: List<InventoryItem> = emptyList(),
        destinationLatitude: Double? = null,
        destinationLongitude: Double? = null
    ): Result<String>

    suspend fun ensureDeliveryTrackingForOrder(
        order: Order,
        destinationLatitude: Double? = null,
        destinationLongitude: Double? = null
    ): Result<Unit>

    suspend fun updateDeliveryDestinationPin(
        orderId: String,
        latitude: Double,
        longitude: Double,
        addressSummary: String
    ): Result<Unit>

    suspend fun seedInitialInventoryIfEmpty(force: Boolean = false): Result<Unit>

    suspend fun createInventoryItem(
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long,
        drawableKey: String = "pro_max"
    ): Result<Unit>

    suspend fun updateInventoryItem(
        inventoryId: String,
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long
    ): Result<Unit>

    suspend fun adjustInventoryStock(inventoryId: String, newStockCount: Long): Result<Unit>
    suspend fun deleteInventoryItem(inventoryId: String): Result<Unit>
    suspend fun cancelOrder(orderId: String): Result<Unit>
}
