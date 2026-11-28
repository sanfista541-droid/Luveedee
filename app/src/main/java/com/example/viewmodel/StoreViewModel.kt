package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StoreDataSource
import com.example.data.catalog.StoreCatalog
import com.example.data.model.CartItem
import com.example.data.model.ColorOption
import com.example.data.model.DeliveryTracking
import com.example.data.model.DeviceSpecs
import com.example.data.model.InventoryItem
import com.example.data.model.Order
import com.example.data.model.ProductCategory
import com.example.data.model.ShippingMethod
import com.example.data.model.StorageOption
import com.example.data.model.StoreProduct
import com.example.data.model.TradeInCondition
import com.example.data.model.TradeInQuote
import com.example.data.model.UiState
import com.example.data.model.WelcomeReward
import com.example.data.model.WishlistItem
import com.example.location.DeliveryLocationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW("Price: Low–High"),
    PRICE_HIGH("Price: High–Low"),
    TOP_RATED("Top Rated")
}

data class CheckoutFormState(
    val shippingName: String = "",
    val shippingAddress: String = "",
    val shippingCityZip: String = "",
    val contactPhone: String = "",
    val shippingMethod: ShippingMethod = ShippingMethod.EXPRESS,
    val paymentMethod: String = "Google Pay",
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val applyWelcomeBonus: Boolean = true,
    val selectedFreeGift: String = StoreCatalog.freeGifts.first(),
    val locationPinLabel: String? = null,
    val destinationLatitude: Double? = null,
    val destinationLongitude: Double? = null
)

class StoreViewModel(
    private val repository: StoreDataSource,
    private val currentUserId: String
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.seedInitialInventoryIfEmpty(force = false)
            repository.seedWelcomeRewardIfNew()
        }
    }

    val cartState: StateFlow<UiState<List<CartItem>>> = repository.observeCart(currentUserId)
        .map<List<CartItem>, UiState<List<CartItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing cart", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load shopping bag"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val wishlistState: StateFlow<UiState<List<WishlistItem>>> = repository.observeWishlist(currentUserId)
        .map<List<WishlistItem>, UiState<List<WishlistItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing wishlist", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load wishlist"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val ordersState: StateFlow<UiState<List<Order>>> = repository.observeOrders(currentUserId)
        .map<List<Order>, UiState<List<Order>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing orders", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load orders"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val deliveriesState: StateFlow<UiState<List<DeliveryTracking>>> = repository.observeDeliveries(currentUserId)
        .map<List<DeliveryTracking>, UiState<List<DeliveryTracking>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing delivery tracking", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to stream live delivery tracking"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val tradeInsState: StateFlow<UiState<List<TradeInQuote>>> = repository.observeTradeIns(currentUserId)
        .map<List<TradeInQuote>, UiState<List<TradeInQuote>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing trade-ins", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load trade-in quotes"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val inventoryState: StateFlow<UiState<List<InventoryItem>>> = repository.observeInventory(currentUserId)
        .map<List<InventoryItem>, UiState<List<InventoryItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing inventory", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load store inventory"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val welcomeRewardState: StateFlow<UiState<WelcomeReward?>> = repository.observeWelcomeReward(currentUserId)
        .map<WelcomeReward?, UiState<WelcomeReward?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing welcome reward", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load welcome bonus"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    // Merge curated storefront catalog with live Firestore inventory stock, prices, and custom SKUs
    val allStoreProducts: StateFlow<List<StoreProduct>> = inventoryState
        .map { state ->
            val invList = (state as? UiState.Success)?.data ?: return@map StoreCatalog.products
            if (invList.isEmpty()) return@map StoreCatalog.products
            val invByProductId = invList.associateBy { it.productId }
            val updatedCatalog = StoreCatalog.products.map { product ->
                val inv = invByProductId[product.id]
                if (inv != null) {
                    product.copy(
                        brand = inv.brand,
                        name = inv.model,
                        basePrice = inv.price,
                        inStockCount = inv.stockCount.toInt()
                    )
                } else {
                    product
                }
            }
            val existingIds = StoreCatalog.products.map { it.id }.toSet()
            val customProducts = invList
                .filter { it.productId !in existingIds }
                .map { inv ->
                    StoreProduct(
                        id = inv.productId,
                        brand = inv.brand,
                        name = inv.model,
                        tagline = "Store Inventory SKU • ${inv.storageCapacity} • Factory Unlocked",
                        category = ProductCategory.PRO_FLAGSHIPS,
                        basePrice = inv.price,
                        originalPrice = null,
                        rating = 4.8,
                        reviewCount = 42,
                        inStockCount = inv.stockCount.toInt(),
                        featured = false,
                        newArrival = true,
                        drawableKey = inv.drawableKey,
                        colorOptions = listOf(
                            ColorOption("Obsidian Black", 0xFF1D2025),
                            ColorOption("Natural Titanium", 0xFF9C988F)
                        ),
                        storageOptions = listOf(
                            StorageOption(inv.storageCapacity, 0.0)
                        ),
                        carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
                        specs = DeviceSpecs(
                            display = "6.7\" 120Hz OLED HDR Display",
                            processor = "Flagship 5G Octa-Core Silicon",
                            camera = "50MP Triple Pro Camera Array",
                            battery = "5,000 mAh All-Day Battery",
                            charging = "45W Fast USB-C + Qi2 Wireless",
                            connectivity = "5G Dual-SIM, Wi-Fi 7, NFC",
                            durability = "IP68 Water & Dust Resistant"
                        ),
                        highlights = listOf(
                            "Managed directly from VoltMobile Store Inventory",
                            "Factory unlocked for all major 5G carriers",
                            "Ready for same-day courier or express shipping"
                        )
                    )
                }
            updatedCatalog + customProducts
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StoreCatalog.products
        )

    // --- CATALOG FILTER STATE ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedBrand = MutableStateFlow("All")
    val selectedBrand = _selectedBrand.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.FEATURED)
    val sortOption = _sortOption.asStateFlow()

    val filteredProducts: StateFlow<List<StoreProduct>> = combine(
        allStoreProducts,
        _searchQuery,
        _selectedCategory,
        _selectedBrand,
        _sortOption
    ) { catalog, query, category, brand, sort ->
        val q = query.trim().lowercase()
        val filtered = catalog.filter { product ->
            val matchesCategory = category == ProductCategory.ALL || product.category == category
            val matchesBrand = brand == "All" || product.brand.equals(brand, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                product.name.lowercase().contains(q) ||
                product.brand.lowercase().contains(q) ||
                product.tagline.lowercase().contains(q) ||
                product.specs.processor.lowercase().contains(q)
            matchesCategory && matchesBrand && matchesQuery
        }
        when (sort) {
            SortOption.FEATURED -> filtered.sortedByDescending { it.featured }
            SortOption.PRICE_LOW -> filtered.sortedBy { it.basePrice }
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.basePrice }
            SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = StoreCatalog.products
    )

    // --- COMPARE STATE ---
    private val _compareLeftId = MutableStateFlow("iphone_16_pro_max")
    val compareLeftId = _compareLeftId.asStateFlow()

    private val _compareRightId = MutableStateFlow("galaxy_s25_ultra")
    val compareRightId = _compareRightId.asStateFlow()

    // --- CHECKOUT & UI FEEDBACK ---
    private val _checkoutForm = MutableStateFlow(CheckoutFormState())
    val checkoutForm = _checkoutForm.asStateFlow()

    private val _isLocatingAddress = MutableStateFlow(false)
    val isLocatingAddress = _isLocatingAddress.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder = _isSubmittingOrder.asStateFlow()

    private val _lastPlacedOrderNumber = MutableStateFlow<String?>(null)
    val lastPlacedOrderNumber = _lastPlacedOrderNumber.asStateFlow()

    private val _selectedTrackingOrderId = MutableStateFlow<String?>(null)
    val selectedTrackingOrderId = _selectedTrackingOrderId.asStateFlow()

    private val _isUpdatingTrackingPin = MutableStateFlow(false)
    val isUpdatingTrackingPin = _isUpdatingTrackingPin.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    fun findProduct(productId: String): StoreProduct =
        allStoreProducts.value.firstOrNull { it.id == productId } ?: allStoreProducts.value.first()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun selectBrand(brand: String) {
        _selectedBrand.value = brand
    }

    fun selectSort(sort: SortOption) {
        _sortOption.value = sort
    }

    fun setCompareDevices(leftId: String, rightId: String) {
        _compareLeftId.value = leftId
        _compareRightId.value = rightId
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrderNumber.value = null
    }

    fun prefillCheckoutName(displayName: String?) {
        if (!displayName.isNullOrBlank() && _checkoutForm.value.shippingName.isBlank()) {
            _checkoutForm.value = _checkoutForm.value.copy(shippingName = displayName)
        }
    }

    fun updateCheckoutForm(transform: (CheckoutFormState) -> CheckoutFormState) {
        _checkoutForm.value = transform(_checkoutForm.value)
    }

    fun selectTrackingOrder(orderId: String) {
        _selectedTrackingOrderId.value = orderId
    }

    fun ensureTrackingForOrder(order: Order) {
        viewModelScope.launch {
            repository.ensureDeliveryTrackingForOrder(
                order = order,
                destinationLatitude = _checkoutForm.value.destinationLatitude,
                destinationLongitude = _checkoutForm.value.destinationLongitude
            )
        }
    }

    fun updateTrackingPinFromDeviceLocation(orderId: String, context: Context) {
        if (_isUpdatingTrackingPin.value) return
        _isUpdatingTrackingPin.value = true
        viewModelScope.launch {
            DeliveryLocationHelper.fetchCurrentDeliveryAddress(context.applicationContext)
                .onSuccess { addr ->
                    val summary = "${addr.streetAddress}, ${addr.cityStateZip}".take(240)
                    repository.updateDeliveryDestinationPin(
                        orderId = orderId,
                        latitude = addr.latitude,
                        longitude = addr.longitude,
                        addressSummary = summary
                    ).onSuccess {
                        _statusMessage.value = "Updated live drop-off pin (${addr.coordinatesLabel})"
                    }.onFailure { err ->
                        _statusMessage.value = err.localizedMessage ?: "Could not sync drop-off GPS to Firestore"
                    }
                }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Unable to capture device GPS location"
                }
            _isUpdatingTrackingPin.value = false
        }
    }

    fun fillDeliveryFromLocation(context: Context) {
        if (_isLocatingAddress.value) return
        _isLocatingAddress.value = true
        viewModelScope.launch {
            DeliveryLocationHelper.fetchCurrentDeliveryAddress(context.applicationContext)
                .onSuccess { addr ->
                    _checkoutForm.value = _checkoutForm.value.copy(
                        shippingAddress = addr.streetAddress,
                        shippingCityZip = addr.cityStateZip,
                        locationPinLabel = addr.coordinatesLabel,
                        destinationLatitude = addr.latitude,
                        destinationLongitude = addr.longitude
                    )
                    _statusMessage.value = "Delivery address pinned via device GPS (${addr.coordinatesLabel})"
                }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Unable to fetch delivery location"
                }
            _isLocatingAddress.value = false
        }
    }

    fun showInfoMessage(message: String) {
        _statusMessage.value = message
    }

    fun applyPromoCode(code: String) {
        val clean = code.trim().uppercase()
        if (clean == "VOLT50" || clean == "VOLT10") {
            _checkoutForm.value = _checkoutForm.value.copy(promoCode = clean, promoApplied = true)
            _statusMessage.value = "Promo code $clean applied ($50 off orders $400+)"
        } else {
            _checkoutForm.value = _checkoutForm.value.copy(promoApplied = false)
            _statusMessage.value = "Invalid code. Try VOLT50 for $50 off!"
        }
    }

    fun addToCartQuick(product: StoreProduct) {
        if (product.inStockCount <= 0) {
            _statusMessage.value = "${product.name} is currently out of stock"
            return
        }
        val color = product.colorOptions.firstOrNull()?.name ?: "Standard"
        val storage = product.storageOptions.firstOrNull()?.label ?: "256GB"
        val carrier = product.carrierOptions.firstOrNull() ?: "Unlocked"
        addToCart(product, color, storage, carrier, product.basePrice)
    }

    fun addToCart(
        product: StoreProduct,
        selectedColor: String,
        selectedStorage: String,
        selectedCarrier: String,
        unitPrice: Double
    ) {
        if (product.inStockCount <= 0) {
            _statusMessage.value = "${product.name} is currently out of stock"
            return
        }
        val existingCart = (cartState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.addToCart(
                product = product,
                selectedColor = selectedColor,
                selectedStorage = selectedStorage,
                selectedCarrier = selectedCarrier,
                unitPrice = unitPrice,
                existingCart = existingCart
            ).onSuccess {
                _statusMessage.value = "Added ${product.name} ($selectedStorage) to your bag"
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Could not add item to bag"
            }
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Long) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, newQuantity)
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to update quantity"
                }
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
                .onSuccess { _statusMessage.value = "Removed item from bag" }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to remove item"
                }
        }
    }

    fun toggleWishlist(product: StoreProduct) {
        val savedIds = ((wishlistState.value as? UiState.Success)?.data ?: emptyList())
            .map { it.productId }
            .toSet()
        val isSaved = product.id in savedIds
        viewModelScope.launch {
            repository.toggleWishlist(product, isSaved)
                .onSuccess { nowSaved ->
                    _statusMessage.value = if (nowSaved) {
                        "Saved ${product.name} to wishlist"
                    } else {
                        "Removed ${product.name} from wishlist"
                    }
                }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Wishlist update failed"
                }
        }
    }

    fun saveTradeInQuote(
        deviceModel: String,
        storage: String,
        condition: TradeInCondition,
        estimatedValue: Double,
        applyToBag: Boolean
    ) {
        val existingQuotes = (tradeInsState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.saveTradeInQuote(
                deviceModel = deviceModel,
                storage = storage,
                condition = condition,
                estimatedValue = estimatedValue,
                applied = applyToBag,
                existingQuotes = existingQuotes
            ).onSuccess {
                _statusMessage.value = if (applyToBag) {
                    "Trade-in credit ($${estimatedValue.toInt()}) applied to your bag!"
                } else {
                    "Trade-in quote saved to your account"
                }
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Could not save trade-in quote"
            }
        }
    }

    fun toggleTradeInApplied(quote: TradeInQuote) {
        val allQuotes = (tradeInsState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.toggleTradeInApplied(quote.id, !quote.applied, allQuotes)
                .onSuccess {
                    _statusMessage.value = if (!quote.applied) {
                        "Applied ${quote.deviceModel} trade-in credit"
                    } else {
                        "Removed trade-in credit from bag"
                    }
                }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to toggle trade-in"
                }
        }
    }

    fun deleteTradeInQuote(quoteId: String) {
        viewModelScope.launch {
            repository.deleteTradeInQuote(quoteId)
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to delete quote"
                }
        }
    }

    // --- INVENTORY MANAGEMENT ACTIONS ---

    fun createInventoryItem(
        brand: String,
        model: String,
        priceText: String,
        storageCapacity: String,
        stockText: String
    ) {
        val price = priceText.toDoubleOrNull()
        val stock = stockText.toLongOrNull()
        if (brand.isBlank() || model.isBlank() || storageCapacity.isBlank()) {
            _statusMessage.value = "Brand, model, and storage capacity are required"
            return
        }
        if (price == null || price <= 0.0 || price > 10000.0) {
            _statusMessage.value = "Enter a valid price between $1 and $10,000"
            return
        }
        if (stock == null || stock < 0L || stock > 10000L) {
            _statusMessage.value = "Enter a valid stock count between 0 and 10,000"
            return
        }
        viewModelScope.launch {
            repository.createInventoryItem(brand, model, price, storageCapacity, stock)
                .onSuccess { _statusMessage.value = "Added $brand $model to inventory" }
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Failed to add inventory item" }
        }
    }

    fun updateInventoryItem(
        inventoryId: String,
        brand: String,
        model: String,
        priceText: String,
        storageCapacity: String,
        stockText: String
    ) {
        val price = priceText.toDoubleOrNull()
        val stock = stockText.toLongOrNull()
        if (brand.isBlank() || model.isBlank() || storageCapacity.isBlank()) {
            _statusMessage.value = "Brand, model, and storage capacity are required"
            return
        }
        if (price == null || price <= 0.0 || price > 10000.0) {
            _statusMessage.value = "Enter a valid price between $1 and $10,000"
            return
        }
        if (stock == null || stock < 0L || stock > 10000L) {
            _statusMessage.value = "Enter a valid stock count between 0 and 10,000"
            return
        }
        viewModelScope.launch {
            repository.updateInventoryItem(inventoryId, brand, model, price, storageCapacity, stock)
                .onSuccess { _statusMessage.value = "Updated $brand $model inventory" }
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Failed to update inventory" }
        }
    }

    fun adjustInventoryStock(item: InventoryItem, delta: Long) {
        val next = (item.stockCount + delta).coerceIn(0L, 10000L)
        viewModelScope.launch {
            repository.adjustInventoryStock(item.id, next)
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Failed to adjust stock" }
        }
    }

    fun deleteInventoryItem(item: InventoryItem) {
        viewModelScope.launch {
            repository.deleteInventoryItem(item.id)
                .onSuccess { _statusMessage.value = "Removed ${item.model} from inventory" }
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Failed to delete inventory item" }
        }
    }

    fun restockDefaultInventory() {
        viewModelScope.launch {
            repository.seedInitialInventoryIfEmpty(force = true)
                .onSuccess { _statusMessage.value = "Restored default flagship inventory" }
                .onFailure { err -> _statusMessage.value = err.localizedMessage ?: "Failed to restore inventory" }
        }
    }

    fun placeOrder(onOrderPlaced: (String) -> Unit) {
        val cartItems = (cartState.value as? UiState.Success)?.data ?: emptyList()
        if (cartItems.isEmpty()) {
            _statusMessage.value = "Your shopping bag is empty"
            return
        }

        val form = _checkoutForm.value
        if (form.shippingName.trim().length < 2) {
            _statusMessage.value = "Please enter recipient full name"
            return
        }
        if (form.shippingAddress.trim().length < 5) {
            _statusMessage.value = "Please enter a complete street address"
            return
        }
        if (form.shippingCityZip.trim().length < 3) {
            _statusMessage.value = "Please enter city and postal code"
            return
        }
        if (form.contactPhone.trim().length < 6) {
            _statusMessage.value = "Please enter a valid contact phone number"
            return
        }

        val subtotal = cartItems.sumOf { it.unitPrice * it.quantity }
        val welcomeReward = (welcomeRewardState.value as? UiState.Success)?.data
        val eligibleForWelcome = welcomeReward != null &&
            !welcomeReward.redeemed &&
            form.applyWelcomeBonus &&
            subtotal >= welcomeReward.minOrderSubtotal
        val maxAfterMinimum = (subtotal - 1.0).coerceAtLeast(0.0)
        val welcomeDiscount = if (eligibleForWelcome) {
            (welcomeReward?.creditAmount ?: 100.0).coerceAtMost(maxAfterMinimum).coerceIn(0.0, 100.0)
        } else {
            0.0
        }

        val promoDiscount = if (form.promoApplied && subtotal >= 400.0) 50.0 else 0.0
        val activeTradeIn = ((tradeInsState.value as? UiState.Success)?.data ?: emptyList())
            .firstOrNull { it.applied }
        val maxTradeIn = (subtotal - welcomeDiscount - 1.0).coerceAtLeast(0.0)
        val tradeInCredit = ((activeTradeIn?.estimatedValue ?: 0.0) + promoDiscount).coerceAtMost(maxTradeIn)
        val shippingCost = 0.0
        val taxableBase = (subtotal - welcomeDiscount - tradeInCredit).coerceAtLeast(0.0)
        val taxAmount = (taxableBase * 0.0825 * 100.0).toLong() / 100.0
        val totalAmount = (((taxableBase + shippingCost + taxAmount) * 100.0).toLong() / 100.0).coerceAtLeast(1.0)
        val currentInventory = (inventoryState.value as? UiState.Success)?.data ?: emptyList()

        _isSubmittingOrder.value = true
        viewModelScope.launch {
            repository.placeOrder(
                cartItems = cartItems,
                appliedTradeIn = activeTradeIn,
                shippingMethod = form.shippingMethod,
                shippingName = form.shippingName,
                shippingAddress = form.shippingAddress,
                shippingCityZip = form.shippingCityZip,
                contactPhone = form.contactPhone,
                paymentMethod = form.paymentMethod,
                subtotal = subtotal,
                tradeInDiscount = tradeInCredit,
                welcomeDiscount = welcomeDiscount,
                freeGift = form.selectedFreeGift,
                redeemWelcomeBonus = eligibleForWelcome && welcomeDiscount > 0.0,
                shippingCost = shippingCost,
                taxAmount = taxAmount,
                totalAmount = totalAmount,
                inventoryItems = currentInventory,
                destinationLatitude = form.destinationLatitude,
                destinationLongitude = form.destinationLongitude
            ).onSuccess { orderNumber ->
                _isSubmittingOrder.value = false
                _lastPlacedOrderNumber.value = orderNumber
                _checkoutForm.value = _checkoutForm.value.copy(promoApplied = false, promoCode = "")
                onOrderPlaced(orderNumber)
            }.onFailure { err ->
                _isSubmittingOrder.value = false
                _statusMessage.value = err.localizedMessage ?: "Checkout failed. Please review your details."
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelOrder(orderId)
                .onSuccess { _statusMessage.value = "Order cancelled" }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Could not cancel order"
                }
        }
    }

    private companion object {
        const val TAG = "StoreVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
