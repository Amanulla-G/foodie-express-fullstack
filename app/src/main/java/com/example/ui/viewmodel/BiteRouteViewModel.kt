package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.LocalRestaurantCatalog
import com.example.data.model.CartItem
import com.example.data.model.DeliveryAddress
import com.example.data.model.FoodOrder
import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.data.model.Restaurant
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.BiteRouteRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val restaurant: Restaurant? = null,
    val items: List<CartItem> = emptyList(),
    val tipCents: Long = 2000L,
    val deliveryNote: String = ""
) {
    val itemCount: Int get() = items.sumOf { it.quantity }
    val subtotalCents: Long get() = items.sumOf { it.lineTotalCents }
    val deliveryFeeCents: Long get() = restaurant?.deliveryFeeCents ?: 0L
    val totalCents: Long get() = subtotalCents + deliveryFeeCents + tipCents
}

class BiteRouteViewModel(
    private val repository: BiteRouteRepository,
    val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String?
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val addressesState: StateFlow<UiState<List<DeliveryAddress>>> = repository.observeAddresses(currentUserId)
        .map<List<DeliveryAddress>, UiState<List<DeliveryAddress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing addresses", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load addresses"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val ordersState: StateFlow<UiState<List<FoodOrder>>> = repository.observeOrders(currentUserId)
        .map<List<FoodOrder>, UiState<List<FoodOrder>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing orders", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load orders"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCuisine = MutableStateFlow("All")
    val selectedCuisine: StateFlow<String> = _selectedCuisine.asStateFlow()

    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly.asStateFlow()

    private val _cartState = MutableStateFlow(CartUiState())
    val cartState: StateFlow<CartUiState> = _cartState.asStateFlow()

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder: StateFlow<Boolean> = _isPlacingOrder.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val activeTrackingJobs = mutableMapOf<String, Job>()

    init {
        viewModelScope.launch {
            val initResult = repository.ensureUserInitialized(
                userId = currentUserId,
                displayName = userDisplayName,
                email = userEmail
            )
            initResult.onFailure { error ->
                _userMessage.value = error.localizedMessage ?: "Could not sync account settings"
            }
        }

        // Automatically drive real-time courier updates in Firestore for any active order
        viewModelScope.launch {
            ordersState.collect { state ->
                if (state is UiState.Success) {
                    val activeOrders = state.data.filter { it.orderStatus.isActive }
                    val activeIds = activeOrders.map { it.id }.toSet()

                    // Cancel jobs for orders that became terminal
                    val finishedKeys = activeTrackingJobs.keys.filterNot { it in activeIds }
                    finishedKeys.forEach { key ->
                        activeTrackingJobs.remove(key)?.cancel()
                    }

                    // Start live courier progression for newly active orders
                    activeOrders.forEach { order ->
                        if (order.id.isNotBlank() && !activeTrackingJobs.containsKey(order.id)) {
                            activeTrackingJobs[order.id] = launchLiveTrackingSimulation(order)
                        }
                    }
                }
            }
        }
    }

    private fun launchLiveTrackingSimulation(initialOrder: FoodOrder): Job {
        return viewModelScope.launch {
            val steps = listOf(
                TrackingMilestone(OrderStatus.PLACED, 8L, 18L, 0.0),
                TrackingMilestone(OrderStatus.PREPARING, 24L, 15L, 0.0),
                TrackingMilestone(OrderStatus.PREPARING, 38L, 12L, 0.05),
                TrackingMilestone(OrderStatus.PICKED_UP, 52L, 10L, 0.18),
                TrackingMilestone(OrderStatus.EN_ROUTE, 68L, 7L, 0.48),
                TrackingMilestone(OrderStatus.EN_ROUTE, 82L, 4L, 0.76),
                TrackingMilestone(OrderStatus.ARRIVING, 94L, 2L, 0.93),
                TrackingMilestone(OrderStatus.DELIVERED, 100L, 0L, 1.0)
            )

            // Resume from the milestone just after the order's current progress
            val startIndex = steps.indexOfFirst { it.progress > initialOrder.progressPercent }
                .let { if (it == -1) steps.lastIndex else it }

            for (idx in startIndex until steps.size) {
                delay(3200L)
                // Re-check latest state before writing to avoid writing to a cancelled/delivered order
                val currentOrders = (ordersState.value as? UiState.Success)?.data.orEmpty()
                val latest = currentOrders.firstOrNull { it.id == initialOrder.id }
                if (latest == null || !latest.orderStatus.isActive) {
                    break
                }

                val step = steps[idx]
                val (lat, lng) = LocalRestaurantCatalog.interpolateRoute(
                    startLat = latest.restaurantLat,
                    startLng = latest.restaurantLng,
                    endLat = latest.customerLat,
                    endLng = latest.customerLng,
                    fraction = step.routeFraction
                )
                val result = repository.updateOrderTracking(
                    userId = currentUserId,
                    orderId = latest.id,
                    status = step.status,
                    progressPercent = step.progress,
                    etaMinutes = step.etaMinutes,
                    courierLat = lat,
                    courierLng = lng
                )
                if (result.isFailure) {
                    break
                }
            }
            activeTrackingJobs.remove(initialOrder.id)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCuisine(cuisine: String) {
        _selectedCuisine.value = cuisine
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.update { !it }
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    fun toggleFavoriteRestaurant(restaurantId: String) {
        val currentFavorites = (profileState.value as? UiState.Success)?.data?.favoriteRestaurantIds.orEmpty()
        viewModelScope.launch {
            repository.toggleFavoriteRestaurant(currentUserId, restaurantId, currentFavorites)
                .onFailure { _userMessage.value = it.localizedMessage ?: "Failed to update favorite" }
        }
    }

    fun addToCart(restaurant: Restaurant, menuItem: MenuItem, quantityDelta: Int = 1, notes: String = "") {
        _cartState.update { current ->
            // If switching restaurants, start a fresh bag for the new restaurant
            val baseItems = if (current.restaurant?.id == restaurant.id) current.items else emptyList()
            val existingIdx = baseItems.indexOfFirst { it.menuItem.id == menuItem.id && it.specialNotes == notes }
            val updatedItems = if (existingIdx >= 0) {
                baseItems.mapIndexedNotNull { idx, item ->
                    if (idx == existingIdx) {
                        val nextQty = item.quantity + quantityDelta
                        if (nextQty <= 0) null else item.copy(quantity = nextQty)
                    } else item
                }
            } else if (quantityDelta > 0) {
                baseItems + CartItem(menuItem = menuItem, quantity = quantityDelta, specialNotes = notes.trim())
            } else {
                baseItems
            }

            if (updatedItems.isEmpty()) {
                CartUiState(tipCents = current.tipCents, deliveryNote = current.deliveryNote)
            } else {
                current.copy(restaurant = restaurant, items = updatedItems)
            }
        }
    }

    fun updateCartItemQuantity(menuItemId: String, specialNotes: String, newQuantity: Int) {
        _cartState.update { current ->
            val updated = current.items.mapNotNull { item ->
                if (item.menuItem.id == menuItemId && item.specialNotes == specialNotes) {
                    if (newQuantity <= 0) null else item.copy(quantity = newQuantity)
                } else item
            }
            if (updated.isEmpty()) {
                CartUiState(tipCents = current.tipCents, deliveryNote = current.deliveryNote)
            } else {
                current.copy(items = updated)
            }
        }
    }

    fun clearCart() {
        _cartState.value = CartUiState()
    }

    fun updateTipCents(tipCents: Long) {
        _cartState.update { it.copy(tipCents = tipCents) }
    }

    fun updateDeliveryNoteDraft(note: String) {
        _cartState.update { it.copy(deliveryNote = note.take(140)) }
    }

    fun reorderPastOrder(order: FoodOrder): Boolean {
        val restaurant = LocalRestaurantCatalog.findRestaurant(order.restaurantId)
        if (restaurant == null) {
            _userMessage.value = "Restaurant menu is no longer available"
            return false
        }
        val rebuiltItems = order.items.mapNotNull { line ->
            val menuItem = restaurant.menuItems.firstOrNull { it.id == line.menuItemId }
                ?: restaurant.menuItems.firstOrNull { it.name == line.name }
            menuItem?.let {
                CartItem(
                    menuItem = it,
                    quantity = line.quantity.toInt().coerceAtLeast(1),
                    specialNotes = line.specialNotes
                )
            }
        }
        if (rebuiltItems.isEmpty()) {
            _userMessage.value = "Could not restore items from that order"
            return false
        }
        _cartState.value = CartUiState(
            restaurant = restaurant,
            items = rebuiltItems,
            tipCents = order.tipCents,
            deliveryNote = order.deliveryNote
        )
        _userMessage.value = "Added ${rebuiltItems.sumOf { it.quantity }} items from ${restaurant.name} to bag"
        return true
    }

    fun placeOrder(
        address: DeliveryAddress?,
        onOrderCreated: (String) -> Unit
    ) {
        val cart = _cartState.value
        val restaurant = cart.restaurant
        if (restaurant == null || cart.items.isEmpty()) {
            _userMessage.value = "Your bag is empty"
            return
        }
        if (address == null) {
            _userMessage.value = "Please select or add a delivery address"
            return
        }
        if (_isPlacingOrder.value) return

        viewModelScope.launch {
            _isPlacingOrder.value = true
            val result = repository.placeOrder(
                userId = currentUserId,
                restaurant = restaurant,
                cartItems = cart.items,
                address = address,
                deliveryNoteOverride = cart.deliveryNote,
                tipCents = cart.tipCents
            )
            _isPlacingOrder.value = false
            result.onSuccess { orderId ->
                _cartState.value = CartUiState()
                onOrderCreated(orderId)
            }.onFailure { error ->
                _userMessage.value = error.localizedMessage ?: "Failed to place order"
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            activeTrackingJobs.remove(orderId)?.cancel()
            repository.cancelOrder(currentUserId, orderId)
                .onSuccess { _userMessage.value = "Order cancelled" }
                .onFailure { _userMessage.value = it.localizedMessage ?: "Unable to cancel order" }
        }
    }

    fun markOrderDeliveredNow(order: FoodOrder) {
        viewModelScope.launch {
            activeTrackingJobs.remove(order.id)?.cancel()
            repository.updateOrderTracking(
                userId = currentUserId,
                orderId = order.id,
                status = OrderStatus.DELIVERED,
                progressPercent = 100L,
                etaMinutes = 0L,
                courierLat = order.customerLat,
                courierLng = order.customerLng
            ).onFailure {
                _userMessage.value = it.localizedMessage ?: "Unable to complete delivery"
            }
        }
    }

    fun saveAddress(
        label: String,
        streetAddress: String,
        deliveryNote: String,
        lat: Double,
        lng: Double,
        setAsDefault: Boolean
    ) {
        val existing = (addressesState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            repository.saveAddress(
                userId = currentUserId,
                label = label,
                streetAddress = streetAddress,
                deliveryNote = deliveryNote,
                lat = lat,
                lng = lng,
                setAsDefault = setAsDefault,
                existingAddresses = existing
            ).onSuccess {
                _userMessage.value = "Delivery address saved"
            }.onFailure {
                _userMessage.value = it.localizedMessage ?: "Could not save address"
            }
        }
    }

    fun setDefaultAddress(addressId: String) {
        val existing = (addressesState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            repository.setDefaultAddress(currentUserId, addressId, existing)
                .onFailure { _userMessage.value = it.localizedMessage ?: "Could not update default address" }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            repository.deleteAddress(currentUserId, addressId)
                .onSuccess { _userMessage.value = "Address removed" }
                .onFailure { _userMessage.value = it.localizedMessage ?: "Could not remove address" }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeTrackingJobs.values.forEach { it.cancel() }
        activeTrackingJobs.clear()
    }

    private data class TrackingMilestone(
        val status: OrderStatus,
        val progress: Long,
        val etaMinutes: Long,
        val routeFraction: Double
    )

    private companion object {
        const val TAG = "BiteRouteVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
