package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.AuthScreen
import com.example.auth.LocalAuthManager
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.data.firebase.StoreRepository
import com.example.data.local.LocalStoreRepository
import com.example.data.local.VoltMobileDatabase
import com.example.data.model.UiState
import com.example.ui.screens.BagCheckoutScreen
import com.example.ui.screens.ComparePhonesScreen
import com.example.ui.screens.DeliveryTrackingScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.OrdersAccountScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.TradeInScreen
import com.example.ui.theme.VoltMobileTheme
import com.example.viewmodel.StoreViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private const val ROUTE_EXPLORE = "explore"
private const val ROUTE_INVENTORY = "inventory"
private const val ROUTE_COMPARE = "compare"
private const val ROUTE_TRADE_IN = "trade_in"
private const val ROUTE_BAG = "bag"
private const val ROUTE_TRACKING = "tracking"
private const val ROUTE_ORDERS = "orders"
private const val ROUTE_DETAIL = "detail/{productId}"

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelNavItem(ROUTE_EXPLORE, "Store", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    TopLevelNavItem(ROUTE_INVENTORY, "Inventory", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    TopLevelNavItem(ROUTE_BAG, "Bag", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    TopLevelNavItem(ROUTE_TRACKING, "Track", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
    TopLevelNavItem(ROUTE_ORDERS, "Orders", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoltMobileTheme {
                AppContent()
            }
        }
    }
}

private sealed interface ActiveUserSession {
    val userId: String
    val displayName: String?
    val email: String?
    val isCloudGoogle: Boolean

    data class Local(
        override val userId: String,
        override val displayName: String
    ) : ActiveUserSession {
        override val email: String? = null
        override val isCloudGoogle: Boolean = false
    }

    data class CloudGoogle(
        override val userId: String,
        override val displayName: String?,
        override val email: String?
    ) : ActiveUserSession {
        override val isCloudGoogle: Boolean = true
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val db = remember(context) { VoltMobileDatabase.getInstance(context) }
    val localAuthManager = remember(db) { LocalAuthManager(db.localAuthDao()) }

    var googleUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val localSession by localAuthManager.observeActiveSession().collectAsStateWithLifecycle(initialValue = null)

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            googleUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val activeSession: ActiveUserSession? = when {
        localSession != null -> localSession?.let {
            ActiveUserSession.Local(userId = it.userId, displayName = it.displayName)
        }
        googleUser != null -> googleUser?.let {
            ActiveUserSession.CloudGoogle(userId = it.uid, displayName = it.displayName, email = it.email)
        }
        else -> null
    }

    if (activeSession == null) {
        AuthScreen(
            localAuthManager = localAuthManager,
            onLocalAuthSuccess = {},
            onGoogleAuthSuccess = { googleUser = Firebase.auth.currentUser }
        )
    } else {
        key(activeSession.userId) {
            VoltMobileStoreShell(
                session = activeSession,
                localAuthManager = localAuthManager
            )
        }
    }
}

@Composable
private fun VoltMobileStoreShell(
    session: ActiveUserSession,
    localAuthManager: LocalAuthManager
) {
    val currentUserId = session.userId
    val userName = session.displayName
    val userEmail = session.email

    val storeViewModel: StoreViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dataSource = if (session.isCloudGoogle) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val firestore = FirebaseFirestore.getInstance(databaseId)
                    StoreRepository(firestore)
                } else {
                    LocalStoreRepository(VoltMobileDatabase.getInstance(app), currentUserId)
                }
                StoreViewModel(dataSource, currentUserId)
            }
        }
    )

    LaunchedEffect(userName) {
        storeViewModel.prefillCheckoutName(userName)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val cartState by storeViewModel.cartState.collectAsStateWithLifecycle()
    val wishlistState by storeViewModel.wishlistState.collectAsStateWithLifecycle()
    val ordersState by storeViewModel.ordersState.collectAsStateWithLifecycle()
    val deliveriesState by storeViewModel.deliveriesState.collectAsStateWithLifecycle()
    val tradeInsState by storeViewModel.tradeInsState.collectAsStateWithLifecycle()
    val inventoryState by storeViewModel.inventoryState.collectAsStateWithLifecycle()
    val welcomeRewardState by storeViewModel.welcomeRewardState.collectAsStateWithLifecycle()
    val allProducts by storeViewModel.allStoreProducts.collectAsStateWithLifecycle()
    val products by storeViewModel.filteredProducts.collectAsStateWithLifecycle()
    val searchQuery by storeViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by storeViewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedBrand by storeViewModel.selectedBrand.collectAsStateWithLifecycle()
    val sortOption by storeViewModel.sortOption.collectAsStateWithLifecycle()
    val compareLeftId by storeViewModel.compareLeftId.collectAsStateWithLifecycle()
    val compareRightId by storeViewModel.compareRightId.collectAsStateWithLifecycle()
    val checkoutForm by storeViewModel.checkoutForm.collectAsStateWithLifecycle()
    val isLocatingAddress by storeViewModel.isLocatingAddress.collectAsStateWithLifecycle()
    val isSubmittingOrder by storeViewModel.isSubmittingOrder.collectAsStateWithLifecycle()
    val lastPlacedOrderNumber by storeViewModel.lastPlacedOrderNumber.collectAsStateWithLifecycle()
    val selectedTrackingOrderId by storeViewModel.selectedTrackingOrderId.collectAsStateWithLifecycle()
    val isUpdatingTrackingPin by storeViewModel.isUpdatingTrackingPin.collectAsStateWithLifecycle()
    val statusMessage by storeViewModel.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            storeViewModel.clearStatusMessage()
        }
    }

    val bagCount = remember(cartState) {
        (cartState as? UiState.Success)?.data?.sumOf { it.quantity }?.toInt() ?: 0
    }
    val wishlistedIds = remember(wishlistState) {
        (wishlistState as? UiState.Success)?.data?.map { it.productId }?.toSet() ?: emptySet()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
                                    if (dest.route == ROUTE_BAG && bagCount > 0) {
                                        BadgedBox(badge = { Badge { Text(bagCount.toString()) } }) {
                                            Icon(iconVector, contentDescription = dest.label)
                                        }
                                    } else {
                                        Icon(iconVector, contentDescription = dest.label)
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
                                    if (dest.route == ROUTE_BAG && bagCount > 0) {
                                        BadgedBox(badge = { Badge { Text(bagCount.toString()) } }) {
                                            Icon(iconVector, contentDescription = dest.label)
                                        }
                                    } else {
                                        Icon(iconVector, contentDescription = dest.label)
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_EXPLORE
                    ) {
                        composable(ROUTE_EXPLORE) {
                            ExploreScreen(
                                products = products,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                selectedBrand = selectedBrand,
                                sortOption = sortOption,
                                wishlistedIds = wishlistedIds,
                                onSearchChange = storeViewModel::updateSearchQuery,
                                onSelectCategory = storeViewModel::selectCategory,
                                onSelectBrand = storeViewModel::selectBrand,
                                onSelectSort = storeViewModel::selectSort,
                                onToggleWishlist = storeViewModel::toggleWishlist,
                                onQuickAddToCart = storeViewModel::addToCartQuick,
                                onOpenProduct = { productId ->
                                    navController.navigate("detail/$productId")
                                },
                                onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                                onOpenTradeIn = { navController.navigate(ROUTE_TRADE_IN) }
                            )
                        }

                        composable(ROUTE_INVENTORY) {
                            InventoryScreen(
                                inventoryState = inventoryState,
                                onCreateItem = storeViewModel::createInventoryItem,
                                onUpdateItem = storeViewModel::updateInventoryItem,
                                onAdjustStock = storeViewModel::adjustInventoryStock,
                                onDeleteItem = storeViewModel::deleteInventoryItem,
                                onRestockDefaults = storeViewModel::restockDefaultInventory
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val productId = backStackEntry.arguments?.getString("productId") ?: ""
                            val product = allProducts.firstOrNull { it.id == productId }
                                ?: storeViewModel.findProduct(productId)
                            ProductDetailScreen(
                                product = product,
                                isWishlisted = product.id in wishlistedIds,
                                onBack = { navController.popBackStack() },
                                onToggleWishlist = { storeViewModel.toggleWishlist(product) },
                                onCompareProduct = { id ->
                                    val other = allProducts.firstOrNull { it.id != id }?.id ?: id
                                    storeViewModel.setCompareDevices(id, other)
                                    navController.navigate(ROUTE_COMPARE)
                                },
                                onAddToBag = { color, storage, carrier, unitPrice ->
                                    storeViewModel.addToCart(product, color, storage, carrier, unitPrice)
                                }
                            )
                        }

                        composable(ROUTE_COMPARE) {
                            ComparePhonesScreen(
                                leftProductId = compareLeftId,
                                rightProductId = compareRightId,
                                onSelectDevices = storeViewModel::setCompareDevices,
                                onOpenProduct = { productId ->
                                    navController.navigate("detail/$productId")
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_TRADE_IN) {
                            TradeInScreen(
                                tradeInsState = tradeInsState,
                                onSaveQuote = { model, storage, cond, value, apply ->
                                    storeViewModel.saveTradeInQuote(model, storage, cond, value, apply)
                                },
                                onToggleApplied = storeViewModel::toggleTradeInApplied,
                                onDeleteQuote = storeViewModel::deleteTradeInQuote,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_BAG) {
                            BagCheckoutScreen(
                                cartState = cartState,
                                tradeInsState = tradeInsState,
                                welcomeRewardState = welcomeRewardState,
                                checkoutForm = checkoutForm,
                                isLocatingAddress = isLocatingAddress,
                                isSubmittingOrder = isSubmittingOrder,
                                lastPlacedOrderNumber = lastPlacedOrderNumber,
                                onUpdateQuantity = storeViewModel::updateCartQuantity,
                                onRemoveItem = storeViewModel::removeFromCart,
                                onUpdateForm = storeViewModel::updateCheckoutForm,
                                onApplyPromo = storeViewModel::applyPromoCode,
                                onUseCurrentLocation = {
                                    storeViewModel.fillDeliveryFromLocation(context)
                                },
                                onLocationPermissionDenied = {
                                    storeViewModel.showInfoMessage(
                                        "Location permission denied. You can still type your delivery address below."
                                    )
                                },
                                onPlaceOrder = {
                                    storeViewModel.placeOrder {}
                                },
                                onDismissConfirmation = storeViewModel::clearLastPlacedOrder,
                                onNavigateToOrders = { navigateTopLevel(ROUTE_ORDERS) },
                                onNavigateToTracking = { navigateTopLevel(ROUTE_TRACKING) },
                                onNavigateToExplore = { navigateTopLevel(ROUTE_EXPLORE) },
                                onNavigateToTradeIn = { navController.navigate(ROUTE_TRADE_IN) }
                            )
                        }

                        composable(ROUTE_TRACKING) {
                            DeliveryTrackingScreen(
                                ordersState = ordersState,
                                deliveriesState = deliveriesState,
                                selectedOrderId = selectedTrackingOrderId,
                                isCloudGoogle = session.isCloudGoogle,
                                isUpdatingPin = isUpdatingTrackingPin,
                                onSelectOrder = storeViewModel::selectTrackingOrder,
                                onEnsureTrackingForOrder = storeViewModel::ensureTrackingForOrder,
                                onUpdateDropOffPin = { orderId ->
                                    storeViewModel.updateTrackingPinFromDeviceLocation(orderId, context)
                                },
                                onLocationPermissionDenied = {
                                    storeViewModel.showInfoMessage(
                                        "Location permission is needed to update your drop-off GPS pin."
                                    )
                                },
                                onConnectGoogleSync = {
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            scope.launch {
                                                localAuthManager.signOut()
                                            }
                                        },
                                        onAuthError = { msg ->
                                            storeViewModel.showInfoMessage(msg)
                                        },
                                        scope = scope
                                    )
                                },
                                onOpenOrders = { navigateTopLevel(ROUTE_ORDERS) },
                                onBrowseStore = { navigateTopLevel(ROUTE_EXPLORE) }
                            )
                        }

                        composable(ROUTE_ORDERS) {
                            OrdersAccountScreen(
                                userName = userName,
                                userEmail = userEmail,
                                ordersState = ordersState,
                                wishlistState = wishlistState,
                                welcomeRewardState = welcomeRewardState,
                                onCancelOrder = storeViewModel::cancelOrder,
                                onTrackOrder = { orderId ->
                                    storeViewModel.selectTrackingOrder(orderId)
                                    navigateTopLevel(ROUTE_TRACKING)
                                },
                                onOpenProduct = { productId ->
                                    navController.navigate("detail/$productId")
                                },
                                onRemoveWishlist = storeViewModel::toggleWishlist,
                                onSignOut = {
                                    if (session.isCloudGoogle) {
                                        signOut(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    } else {
                                        scope.launch {
                                            localAuthManager.signOut()
                                        }
                                    }
                                },
                                onBrowseStore = { navigateTopLevel(ROUTE_EXPLORE) }
                            )
                        }
                    }
                }
            }
        }
    }
}
