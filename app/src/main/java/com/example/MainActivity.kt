package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.clip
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

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (showTopLevelNav && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NavigationRailItem(
                                selected = currentRoute == Routes.EXPLORE,
                                onClick = { navigateTopLevel(Routes.EXPLORE) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == Routes.EXPLORE) Icons.Rounded.RestaurantMenu else Icons.Outlined.RestaurantMenu,
                                        contentDescription = "Kitchens"
                                    )
                                },
                                label = { Text("KITCHENS") }
                            )
                            NavigationRailItem(
                                selected = currentRoute == Routes.ORDERS,
                                onClick = { navigateTopLevel(Routes.ORDERS) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (activeOrders.isNotEmpty()) {
                                                Badge { Text(activeOrders.size.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (currentRoute == Routes.ORDERS) Icons.Rounded.Radar else Icons.Outlined.Radar,
                                            contentDescription = "Dispatch"
                                        )
                                    }
                                },
                                label = { Text("DISPATCH") }
                            )
                            NavigationRailItem(
                                selected = currentRoute == Routes.ACCOUNT,
                                onClick = { navigateTopLevel(Routes.ACCOUNT) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == Routes.ACCOUNT) Icons.Rounded.Person else Icons.Outlined.Person,
                                        contentDescription = "Vault"
                                    )
                                },
                                label = { Text("VAULT") }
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
                                ExploreScreen(
                                    userName = userDisplayName,
                                    defaultAddress = defaultAddress,
                                    favoriteIds = favoriteIds,
                                    activeOrder = primaryActiveOrder,
                                    cartState = cartState,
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
                                    onQuickAddDish = { restaurant, dish ->
                                        viewModel.addToCart(restaurant, dish, 1, "")
                                    },
                                    onTrackActiveOrder = { orderId ->
                                        navController.navigate(Routes.tracking(orderId))
                                    }
                                )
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
                                    onExploreClick = { navigateTopLevel(Routes.EXPLORE) }
                                )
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

                // Bottom Overlay: Floating Bag Bar + Floating Architectural Dock
                if (showTopLevelNav) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (cartState.itemCount > 0 && currentRoute != Routes.ACCOUNT) {
                            FloatingBagBar(
                                cartState = cartState,
                                onOpenCart = { showCartSheet = true }
                            )
                        }

                        if (!useRail) {
                            FloatingAtelierDock(
                                currentRoute = currentRoute,
                                activeOrderCount = activeOrders.size,
                                onSelectRoute = ::navigateTopLevel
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

@Composable
private fun FloatingAtelierDock(
    currentRoute: String?,
    activeOrderCount: Int,
    onSelectRoute: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockTabItem(
                label = "KITCHENS",
                icon = if (currentRoute == Routes.EXPLORE) Icons.Rounded.RestaurantMenu else Icons.Outlined.RestaurantMenu,
                selected = currentRoute == Routes.EXPLORE,
                badgeCount = 0,
                onClick = { onSelectRoute(Routes.EXPLORE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_explore")
            )
            DockTabItem(
                label = "DISPATCH",
                icon = if (currentRoute == Routes.ORDERS) Icons.Rounded.Radar else Icons.Outlined.Radar,
                selected = currentRoute == Routes.ORDERS,
                badgeCount = activeOrderCount,
                onClick = { onSelectRoute(Routes.ORDERS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_orders")
            )
            DockTabItem(
                label = "VAULT",
                icon = if (currentRoute == Routes.ACCOUNT) Icons.Rounded.Person else Icons.Outlined.Person,
                selected = currentRoute == Routes.ACCOUNT,
                badgeCount = 0,
                onClick = { onSelectRoute(Routes.ACCOUNT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_account")
            )
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                if (badgeCount > 0 && !selected) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary)
                            .align(Alignment.TopEnd)
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
