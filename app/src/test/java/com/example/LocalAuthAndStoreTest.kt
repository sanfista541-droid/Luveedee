package com.example

import com.example.auth.LocalAuthManager
import com.example.data.StoreDataSource
import com.example.data.catalog.StoreCatalog
import com.example.data.local.ActiveLocalSessionEntity
import com.example.data.local.LocalAuthDao
import com.example.data.local.LocalUserEntity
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
import com.example.data.model.UiState
import com.example.data.model.WelcomeReward
import com.example.data.model.WishlistItem
import com.example.viewmodel.StoreViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class LocalAuthAndStoreTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `local auth signUp hashes password, prevents duplicates, signIn and signOut work`() = runTest {
        val dao = FakeLocalAuthDao()
        val authManager = LocalAuthManager(dao)

        // Reject short password
        val shortPass = authManager.signUp("Ada", "Lovelace", "123")
        assertTrue(shortPass.isFailure)

        // Valid sign up
        val signUpResult = authManager.signUp("  Ada ", " Lovelace ", "UltraSecure99")
        assertTrue(signUpResult.isSuccess)
        val session = signUpResult.getOrThrow()
        assertEquals("Ada Lovelace", session.displayName)
        assertEquals("Ada Lovelace", authManager.observeActiveSession().first()?.displayName)

        // Stored password hash must not be plaintext
        val storedUser = dao.findUserByAccountKey("ada|lovelace")
        assertNotNull(storedUser)
        assertNotEquals("UltraSecure99", storedUser!!.passwordHashHex)
        assertTrue(storedUser.saltHex.isNotBlank())

        // Duplicate account rejected regardless of casing
        val duplicate = authManager.signUp("ada", "LOVELACE", "AnotherPass123")
        assertTrue(duplicate.isFailure)

        // Sign out clears session
        authManager.signOut()
        assertNull(authManager.observeActiveSession().first())

        // Wrong password rejected
        val wrongPass = authManager.signIn("Ada", "Lovelace", "WrongPassword")
        assertTrue(wrongPass.isFailure)

        // Correct password restores session
        val signInResult = authManager.signIn("ada", "lovelace", "UltraSecure99")
        assertTrue(signInResult.isSuccess)
        assertEquals(session.userId, authManager.observeActiveSession().first()?.userId)
    }

    @Test
    fun `store viewModel applies 100 dollar welcome bonus, free gift, free shipping, and updates inventory`() = runTest {
        val repo = FakeStoreDataSource()
        val userId = "local_test_user"
        val vm = StoreViewModel(repo, userId)

        // Keep SharingStarted.WhileSubscribed flows active during test
        val collectors = listOf(
            backgroundScope.launch { vm.cartState.collect {} },
            backgroundScope.launch { vm.welcomeRewardState.collect {} },
            backgroundScope.launch { vm.inventoryState.collect {} },
            backgroundScope.launch { vm.ordersState.collect {} },
            backgroundScope.launch { vm.deliveriesState.collect {} },
            backgroundScope.launch { vm.tradeInsState.collect {} }
        )
        advanceUntilIdle()

        val reward = (vm.welcomeRewardState.value as UiState.Success).data
        assertNotNull(reward)
        assertEquals(100.0, reward!!.creditAmount, 0.001)
        assertFalse(reward.redeemed)

        val iphone = StoreCatalog.products.first { it.id == "iphone_16_pro_max" }
        vm.addToCartQuick(iphone)
        advanceUntilIdle()

        val cart = (vm.cartState.value as UiState.Success).data
        assertEquals(1, cart.size)
        assertEquals(1199.0, cart.first().unitPrice, 0.001)

        vm.updateCheckoutForm {
            it.copy(
                shippingName = "Ada Lovelace",
                shippingAddress = "101 Innovation Way",
                shippingCityZip = "Austin, TX 78701",
                contactPhone = "5125550199",
                selectedFreeGift = StoreCatalog.freeGifts.first(),
                applyWelcomeBonus = true
            )
        }

        var placedOrderNumber: String? = null
        vm.placeOrder { placedOrderNumber = it }
        advanceUntilIdle()

        assertNotNull(placedOrderNumber)
        val orders = (vm.ordersState.value as UiState.Success).data
        assertEquals(1, orders.size)
        val order = orders.first()
        assertEquals(100.0, order.welcomeDiscount, 0.001)
        assertEquals(0.0, order.shippingCost, 0.001)
        assertEquals(StoreCatalog.freeGifts.first(), order.freeGift)

        val updatedReward = (vm.welcomeRewardState.value as UiState.Success).data
        assertTrue(updatedReward!!.redeemed)
        assertTrue((vm.cartState.value as UiState.Success).data.isEmpty())

        val deliveries = (vm.deliveriesState.value as UiState.Success).data
        assertEquals(1, deliveries.size)
        assertEquals(placedOrderNumber, deliveries.first().orderNumber)
        assertEquals(DeliveryStage.ORDER_CONFIRMED.name, deliveries.first().deliveryStage)

        collectors.forEach { it.cancel() }
    }

    @Test
    fun `store catalog includes apple and major global smartphone brands`() {
        val catalogBrands = StoreCatalog.products.map { it.brand }.toSet()
        listOf(
            "Apple", "Samsung", "Google", "Xiaomi", "OnePlus",
            "OPPO", "Vivo", "Motorola", "Sony", "Nothing", "Asus", "Honor", "Realme", "Huawei"
        ).forEach { expectedBrand ->
            assertTrue("Missing brand: $expectedBrand", expectedBrand in catalogBrands)
        }
        assertTrue(StoreCatalog.products.any { it.name.contains("iPhone", ignoreCase = true) })
    }
}

private class FakeLocalAuthDao : LocalAuthDao {
    private val users = mutableMapOf<String, LocalUserEntity>()
    private val sessionFlow = MutableStateFlow<ActiveLocalSessionEntity?>(null)

    override suspend fun findUserByAccountKey(accountKey: String): LocalUserEntity? = users[accountKey]

    override suspend fun insertUser(user: LocalUserEntity) {
        users[user.accountKey] = user
    }

    override fun observeActiveSession(): Flow<ActiveLocalSessionEntity?> = sessionFlow

    override suspend fun setActiveSession(session: ActiveLocalSessionEntity) {
        sessionFlow.value = session
    }

    override suspend fun clearActiveSession() {
        sessionFlow.value = null
    }
}

private class FakeStoreDataSource : StoreDataSource {
    private val cartFlow = MutableStateFlow<List<CartItem>>(emptyList())
    private val wishlistFlow = MutableStateFlow<List<WishlistItem>>(emptyList())
    private val ordersFlow = MutableStateFlow<List<Order>>(emptyList())
    private val deliveriesFlow = MutableStateFlow<List<DeliveryTracking>>(emptyList())
    private val tradeInsFlow = MutableStateFlow<List<TradeInQuote>>(emptyList())
    private val inventoryFlow = MutableStateFlow<List<InventoryItem>>(emptyList())
    private val rewardFlow = MutableStateFlow<WelcomeReward?>(null)

    override fun observeCart(userId: String): Flow<List<CartItem>> = cartFlow
    override fun observeWishlist(userId: String): Flow<List<WishlistItem>> = wishlistFlow
    override fun observeOrders(userId: String): Flow<List<Order>> = ordersFlow
    override fun observeDeliveries(userId: String): Flow<List<DeliveryTracking>> = deliveriesFlow
    override fun observeTradeIns(userId: String): Flow<List<TradeInQuote>> = tradeInsFlow
    override fun observeInventory(userId: String): Flow<List<InventoryItem>> = inventoryFlow
    override fun observeWelcomeReward(userId: String): Flow<WelcomeReward?> = rewardFlow

    override suspend fun seedWelcomeRewardIfNew(): Result<Unit> {
        if (rewardFlow.value == null) {
            rewardFlow.value = WelcomeReward(
                id = "welcome_bonus",
                userId = "local_test_user",
                title = "Welcome Sign-Up Bonus",
                creditAmount = 100.0,
                minOrderSubtotal = 300.0,
                redeemed = false
            )
        }
        return Result.success(Unit)
    }

    override suspend fun addToCart(
        product: StoreProduct,
        selectedColor: String,
        selectedStorage: String,
        selectedCarrier: String,
        unitPrice: Double,
        existingCart: List<CartItem>
    ): Result<Unit> {
        cartFlow.value = cartFlow.value + CartItem(
            id = UUID.randomUUID().toString(),
            userId = "local_test_user",
            productId = product.id,
            productName = product.name,
            brand = product.brand,
            selectedColor = selectedColor,
            selectedStorage = selectedStorage,
            selectedCarrier = selectedCarrier,
            unitPrice = unitPrice,
            quantity = 1L,
            drawableKey = product.drawableKey
        )
        return Result.success(Unit)
    }

    override suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        cartFlow.value = if (newQuantity <= 0L) {
            cartFlow.value.filterNot { it.id == cartItemId }
        } else {
            cartFlow.value.map { if (it.id == cartItemId) it.copy(quantity = newQuantity) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        cartFlow.value = cartFlow.value.filterNot { it.id == cartItemId }
        return Result.success(Unit)
    }

    override suspend fun toggleWishlist(product: StoreProduct, isCurrentlySaved: Boolean): Result<Boolean> =
        Result.success(!isCurrentlySaved)

    override suspend fun saveTradeInQuote(
        deviceModel: String,
        storage: String,
        condition: TradeInCondition,
        estimatedValue: Double,
        applied: Boolean,
        existingQuotes: List<TradeInQuote>
    ): Result<Unit> = Result.success(Unit)

    override suspend fun toggleTradeInApplied(
        quoteId: String,
        apply: Boolean,
        allQuotes: List<TradeInQuote>
    ): Result<Unit> = Result.success(Unit)

    override suspend fun deleteTradeInQuote(quoteId: String): Result<Unit> = Result.success(Unit)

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
        val orderNum = "VM-123456"
        val orderId = UUID.randomUUID().toString()
        ordersFlow.value = listOf(
            Order(
                id = orderId,
                userId = "local_test_user",
                orderNumber = orderNum,
                status = OrderStatus.CONFIRMED.name,
                subtotal = subtotal,
                tradeInDiscount = tradeInDiscount,
                welcomeDiscount = welcomeDiscount,
                freeGift = freeGift,
                shippingCost = shippingCost,
                taxAmount = taxAmount,
                totalAmount = totalAmount,
                shippingName = shippingName,
                shippingAddress = shippingAddress,
                shippingCityZip = shippingCityZip,
                contactPhone = contactPhone,
                shippingMethod = shippingMethod.name,
                paymentMethod = paymentMethod
            )
        ) + ordersFlow.value
        deliveriesFlow.value = listOf(
            DeliveryTracking(
                id = orderId,
                userId = "local_test_user",
                orderId = orderId,
                orderNumber = orderNum,
                deliveryStage = DeliveryStage.ORDER_CONFIRMED.name,
                destinationLatitude = destinationLatitude ?: 30.2849,
                destinationLongitude = destinationLongitude ?: -97.7341,
                destinationAddress = "$shippingAddress, $shippingCityZip"
            )
        ) + deliveriesFlow.value
        cartFlow.value = emptyList()
        if (redeemWelcomeBonus) {
            rewardFlow.value = rewardFlow.value?.copy(redeemed = true)
        }
        return Result.success(orderNum)
    }

    override suspend fun ensureDeliveryTrackingForOrder(
        order: Order,
        destinationLatitude: Double?,
        destinationLongitude: Double?
    ): Result<Unit> = Result.success(Unit)

    override suspend fun updateDeliveryDestinationPin(
        orderId: String,
        latitude: Double,
        longitude: Double,
        addressSummary: String
    ): Result<Unit> = Result.success(Unit)

    override suspend fun seedInitialInventoryIfEmpty(force: Boolean): Result<Unit> {
        if (force || inventoryFlow.value.isEmpty()) {
            inventoryFlow.value = StoreCatalog.products.map {
                InventoryItem(
                    id = it.id,
                    userId = "local_test_user",
                    productId = it.id,
                    brand = it.brand,
                    model = it.name,
                    price = it.basePrice,
                    storageCapacity = it.storageOptions.firstOrNull()?.label ?: "256GB",
                    stockCount = it.inStockCount.toLong(),
                    drawableKey = it.drawableKey
                )
            }
        }
        return Result.success(Unit)
    }

    override suspend fun createInventoryItem(
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long,
        drawableKey: String
    ): Result<Unit> = Result.success(Unit)

    override suspend fun updateInventoryItem(
        inventoryId: String,
        brand: String,
        model: String,
        price: Double,
        storageCapacity: String,
        stockCount: Long
    ): Result<Unit> = Result.success(Unit)

    override suspend fun adjustInventoryStock(inventoryId: String, newStockCount: Long): Result<Unit> =
        Result.success(Unit)

    override suspend fun deleteInventoryItem(inventoryId: String): Result<Unit> = Result.success(Unit)

    override suspend fun cancelOrder(orderId: String): Result<Unit> = Result.success(Unit)
}
