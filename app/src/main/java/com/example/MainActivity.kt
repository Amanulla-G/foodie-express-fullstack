package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.catalog.LocalRestaurantCatalog
import com.example.data.model.UiState
import com.example.data.repository.BiteRouteRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.components.AddAddressDialog
import com.example.ui.components.AddressPickerSheet
import com.example.ui.components.CartCheckoutSheet
import com.example.ui.components.FloatingBagBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.RestaurantDetailScreen
import com.example.ui.theme.BiteRouteTheme
import com.example.ui.viewmodel.BiteRouteViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object Routes {
    const val EXPLORE = "explore"
    const val ORDERS = "orders"
    const val ACCOUNT = "account"
    const val RESTAURANT = "restaurant/{restaurantId}"
    const val TRACKING = "tracking/{orderId}"

    fun restaurant(id: String) = "restaurant/$id"
    fun tracking(orderId: String) = "tracking/$orderId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BiteRouteTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            BiteRouteAuthenticatedApp(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "BiteRoute Guest",
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun BiteRouteAuthenticatedApp(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BiteRouteViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BiteRouteViewModel(
                    repository = BiteRouteRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val addressesState by viewModel.addressesState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCuisine by viewModel.selectedCuisine.collectAsStateWithLifecycle()
    val favoritesOnly by viewModel.favoritesOnly.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val addresses = (addressesState as? UiState.Success)?.data.orEmpty()
    val defaultAddress = addresses.firstOrNull { it.defaultAddress } ?: addresses.firstOrNull()
    val favoriteIds = (profileState as? UiState.Success)?.data?.favoriteRestaurantIds.orEmpty()
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val activeOrders = orders.filter { it.orderStatus.isActive }
    val primaryActiveOrder = activeOrders.firstOrNull()

    var showCartSheet by remember { mutableStateOf(false) }
    var showAddressPicker by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute == Routes.EXPLORE ||
        currentRoute == Routes.ORDERS ||
        currentRoute == Routes.ACCOUNT

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        NavigationBarItem(
                            selected = currentRoute == Routes.EXPLORE,
                            onClick = {
                                navController.navigate(Routes.EXPLORE) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.EXPLORE) Icons.Rounded.Explore else Icons.Outlined.Explore,
                                    contentDescription = stringResource(id = R.string.nav_explore)
                                )
                            },
                            label = { Text(stringResource(id = R.string.nav_explore)) },
                            modifier = Modifier.testTag("nav_explore")
                        )
                        NavigationBarItem(
                            selected = currentRoute == Routes.ORDERS,
                            onClick = {
                                navController.navigate(Routes.ORDERS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (activeOrders.isNotEmpty()) {
                                            Badge { Text(activeOrders.size.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentRoute == Routes.ORDERS) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong,
                                        contentDescription = stringResource(id = R.string.nav_orders)
                                    )
                                }
                            },
                            label = { Text(stringResource(id = R.string.nav_orders)) },
                            modifier = Modifier.testTag("nav_orders")
                        )
                        NavigationBarItem(
                            selected = currentRoute == Routes.ACCOUNT,
                            onClick = {
                                navController.navigate(Routes.ACCOUNT) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.ACCOUNT) Icons.Rounded.Person else Icons.Outlined.Person,
                                    contentDescription = stringResource(id = R.string.nav_account)
                                )
                            },
                            label = { Text(stringResource(id = R.string.nav_account)) },
                            modifier = Modifier.testTag("nav_account")
                        )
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
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRailItem(
                            selected = currentRoute == Routes.EXPLORE,
                            onClick = {
                                navController.navigate(Routes.EXPLORE) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.EXPLORE) Icons.Rounded.Explore else Icons.Outlined.Explore,
                                    contentDescription = stringResource(id = R.string.nav_explore)
                                )
                            },
                            label = { Text(stringResource(id = R.string.nav_explore)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute == Routes.ORDERS,
                            onClick = {
                                navController.navigate(Routes.ORDERS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (activeOrders.isNotEmpty()) {
                                            Badge { Text(activeOrders.size.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentRoute == Routes.ORDERS) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong,
                                        contentDescription = stringResource(id = R.string.nav_orders)
                                    )
                                }
                            },
                            label = { Text(stringResource(id = R.string.nav_orders)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute == Routes.ACCOUNT,
                            onClick = {
                                navController.navigate(Routes.ACCOUNT) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.ACCOUNT) Icons.Rounded.Person else Icons.Outlined.Person,
                                    contentDescription = stringResource(id = R.string.nav_account)
                                )
                            },
                            label = { Text(stringResource(id = R.string.nav_account)) }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.EXPLORE,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Routes.EXPLORE) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ExploreScreen(
                                    userName = userDisplayName,
                                    defaultAddress = defaultAddress,
                                    favoriteIds = favoriteIds,
                                    activeOrder = primaryActiveOrder,
                                    searchQuery = searchQuery,
                                    selectedCuisine = selectedCuisine,
                                    favoritesOnly = favoritesOnly,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onSelectCuisine = viewModel::selectCuisine,
                                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                                    onOpenAddressPicker = { showAddressPicker = true },
                                    onToggleFavorite = viewModel::toggleFavoriteRestaurant,
                                    onRestaurantClick = { restaurantId ->
                                        navController.navigate(Routes.restaurant(restaurantId))
                                    },
                                    onTrackActiveOrder = { orderId ->
                                        navController.navigate(Routes.tracking(orderId))
                                    }
                                )

                                if (cartState.itemCount > 0) {
                                    FloatingBagBar(
                                        cartState = cartState,
                                        onOpenCart = { showCartSheet = true },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .widthIn(max = 560.dp)
                                            .padding(horizontal = 20.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }

                        composable(
                            route = Routes.RESTAURANT,
                            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
                        ) { entry ->
                            val restaurantId = entry.arguments?.getString("restaurantId") ?: ""
                            val restaurant = LocalRestaurantCatalog.findRestaurant(restaurantId)
                            if (restaurant != null) {
                                RestaurantDetailScreen(
                                    restaurant = restaurant,
                                    isFavorite = restaurant.id in favoriteIds,
                                    cartState = cartState,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { viewModel.toggleFavoriteRestaurant(restaurant.id) },
                                    onAddItem = { menuItem, delta, notes ->
                                        viewModel.addToCart(restaurant, menuItem, delta, notes)
                                    },
                                    onOpenCart = { showCartSheet = true }
                                )
                            }
                        }

                        composable(Routes.ORDERS) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                OrdersScreen(
                                    ordersState = ordersState,
                                    onOpenTracking = { orderId ->
                                        navController.navigate(Routes.tracking(orderId))
                                    },
                                    onReorder = { order ->
                                        if (viewModel.reorderPastOrder(order)) {
                                            showCartSheet = true
                                        }
                                    },
                                    onExploreClick = {
                                        navController.navigate(Routes.EXPLORE) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                                if (cartState.itemCount > 0) {
                                    FloatingBagBar(
                                        cartState = cartState,
                                        onOpenCart = { showCartSheet = true },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .widthIn(max = 560.dp)
                                            .padding(horizontal = 20.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }

                        composable(
                            route = Routes.TRACKING,
                            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                        ) { entry ->
                            val orderId = entry.arguments?.getString("orderId") ?: ""
                            val order = orders.firstOrNull { it.id == orderId }
                            OrderTrackingScreen(
                                order = order,
                                onBack = { navController.popBackStack() },
                                onCancelOrder = viewModel::cancelOrder,
                                onMarkReceived = viewModel::markOrderDeliveredNow,
                                onReorder = { past ->
                                    if (viewModel.reorderPastOrder(past)) {
                                        showCartSheet = true
                                    }
                                }
                            )
                        }

                        composable(Routes.ACCOUNT) {
                            AccountScreen(
                                displayName = userDisplayName,
                                email = userEmail,
                                addressesState = addressesState,
                                favoriteIds = favoriteIds,
                                onAddAddressClick = { showAddAddressDialog = true },
                                onSetDefaultAddress = viewModel::setDefaultAddress,
                                onDeleteAddress = viewModel::deleteAddress,
                                onOpenRestaurant = { restaurantId ->
                                    navController.navigate(Routes.restaurant(restaurantId))
                                },
                                onSignOutClick = {
                                    signOut(credentialManager = credentialManager, scope = scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        CartCheckoutSheet(
            cartState = cartState,
            addresses = addresses,
            isPlacingOrder = isPlacingOrder,
            onDismiss = { showCartSheet = false },
            onQuantityChange = viewModel::updateCartItemQuantity,
            onTipSelect = viewModel::updateTipCents,
            onNoteChange = viewModel::updateDeliveryNoteDraft,
            onSelectAddress = viewModel::setDefaultAddress,
            onOpenAddAddress = { showAddAddressDialog = true },
            onPlaceOrder = { selectedAddress ->
                viewModel.placeOrder(selectedAddress) { createdOrderId ->
                    showCartSheet = false
                    navController.navigate(Routes.tracking(createdOrderId))
                }
            }
        )
    }

    if (showAddressPicker) {
        AddressPickerSheet(
            addresses = addresses,
            onDismiss = { showAddressPicker = false },
            onSelectDefault = viewModel::setDefaultAddress,
            onDeleteAddress = viewModel::deleteAddress,
            onOpenAddDialog = {
                showAddressPicker = false
                showAddAddressDialog = true
            }
        )
    }

    if (showAddAddressDialog) {
        AddAddressDialog(
            onDismiss = { showAddAddressDialog = false },
            onSave = viewModel::saveAddress
        )
    }
}
