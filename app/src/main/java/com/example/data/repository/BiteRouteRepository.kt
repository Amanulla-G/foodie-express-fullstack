package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.catalog.LocalRestaurantCatalog
import com.example.data.model.CartItem
import com.example.data.model.DeliveryAddress
import com.example.data.model.FoodOrder
import com.example.data.model.OrderStatus
import com.example.data.model.Restaurant
import com.example.data.model.UserProfile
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

class BiteRouteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAddresses(userId: String): Flow<List<DeliveryAddress>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DeliveryAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.defaultAddress }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeOrders(userId: String): Flow<List<FoodOrder>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FoodOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserInitialized(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val profilePath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userDoc = db.collection("users").document(uid)
            val snapshot = userDoc.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "BiteRoute Guest" }.take(80)
                val safeEmail = email?.trim()?.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "favoriteRestaurantIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userDoc.set(payload).await()
            }

            val addressesSnap = userDoc.collection("addresses").limit(1).get().await()
            if (addressesSnap.isEmpty) {
                val preset = LocalRestaurantCatalog.neighborhoodPresets.first()
                val defaultAddrRef = userDoc.collection("addresses").document()
                val addrPayload = mapOf(
                    "userId" to uid,
                    "label" to preset.label,
                    "streetAddress" to preset.streetAddress,
                    "deliveryNote" to preset.deliveryNote,
                    "lat" to preset.lat,
                    "lng" to preset.lng,
                    "defaultAddress" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                defaultAddrRef.set(addrPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun toggleFavoriteRestaurant(
        userId: String,
        restaurantId: String,
        currentFavorites: List<String>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val nextFavorites = if (restaurantId in currentFavorites) {
                currentFavorites.filterNot { it == restaurantId }
            } else {
                (currentFavorites + restaurantId).distinct().take(20)
            }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "favoriteRestaurantIds" to nextFavorites,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAddress(
        userId: String,
        label: String,
        streetAddress: String,
        deliveryNote: String,
        lat: Double,
        lng: Double,
        setAsDefault: Boolean,
        existingAddresses: List<DeliveryAddress>
    ): Result<Unit> {
        val cleanLabel = label.trim().take(30)
        val cleanStreet = streetAddress.trim().take(120)
        val cleanNote = deliveryNote.trim().take(120)
        if (cleanLabel.isEmpty() || cleanStreet.length < 3) {
            return Result.failure(IllegalArgumentException("Please enter a valid label and street address."))
        }
        val path = "users/$userId/addresses"
        return try {
            val uid = requireUserId(userId)
            val addressesCol = db.collection("users").document(uid).collection("addresses")
            if (setAsDefault) {
                existingAddresses.filter { it.defaultAddress }.forEach { addr ->
                    addressesCol.document(addr.id).update(
                        mapOf(
                            "defaultAddress" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val docRef = addressesCol.document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "label" to cleanLabel,
                    "streetAddress" to cleanStreet,
                    "deliveryNote" to cleanNote,
                    "lat" to lat.coerceIn(-90.0, 90.0),
                    "lng" to lng.coerceIn(-180.0, 180.0),
                    "defaultAddress" to (setAsDefault || existingAddresses.isEmpty()),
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

    suspend fun setDefaultAddress(
        userId: String,
        addressId: String,
        existingAddresses: List<DeliveryAddress>
    ): Result<Unit> {
        val path = "users/$userId/addresses/$addressId"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("addresses")
            existingAddresses.forEach { addr ->
                val shouldBeDefault = addr.id == addressId
                if (addr.defaultAddress != shouldBeDefault) {
                    col.document(addr.id).update(
                        mapOf(
                            "defaultAddress" to shouldBeDefault,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(userId: String, addressId: String): Result<Unit> {
        val path = "users/$userId/addresses/$addressId"
        return try {
            val uid = requireUserId(userId)
            require(addressId.isNotBlank()) { "Address ID cannot be blank." }
            db.collection("users").document(uid)
                .collection("addresses").document(addressId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        userId: String,
        restaurant: Restaurant,
        cartItems: List<CartItem>,
        address: DeliveryAddress,
        deliveryNoteOverride: String,
        tipCents: Long
    ): Result<String> {
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("Your bag is empty."))
        }
        val path = "users/$userId/orders"
        return try {
            val uid = requireUserId(userId)
            val orderRef = db.collection("users").document(uid).collection("orders").document()

            val boundedItems = cartItems.take(25)
            val subtotal = boundedItems.sumOf { it.lineTotalCents }
            val deliveryFee = restaurant.deliveryFeeCents
            val safeTip = tipCents.coerceIn(0L, 100000L)
            val total = subtotal + deliveryFee + safeTip
            val totalCount = boundedItems.sumOf { it.quantity.toLong() }.coerceIn(1L, 50L)

            val summary = boundedItems.joinToString(", ") { "${it.quantity}x ${it.menuItem.name}" }
                .take(300)
                .ifBlank { "1x ${restaurant.name} Order" }

            val serializedItems = boundedItems.map { item ->
                mapOf(
                    "menuItemId" to item.menuItem.id,
                    "name" to item.menuItem.name,
                    "quantity" to item.quantity.toLong(),
                    "unitPriceCents" to item.menuItem.priceCents,
                    "specialNotes" to item.specialNotes.take(120)
                )
            }

            val cleanNote = deliveryNoteOverride.trim().ifBlank { address.deliveryNote }.take(140)
            val initialEta = ((restaurant.etaMinMinutes + restaurant.etaMaxMinutes) / 2).toLong().coerceIn(5L, 60L)

            val payload = mapOf(
                "userId" to uid,
                "restaurantId" to restaurant.id,
                "restaurantName" to restaurant.name,
                "restaurantAddress" to restaurant.address,
                "restaurantLat" to restaurant.lat,
                "restaurantLng" to restaurant.lng,
                "deliveryAddress" to address.streetAddress.take(140),
                "deliveryNote" to cleanNote,
                "customerLat" to address.lat,
                "customerLng" to address.lng,
                "courierName" to restaurant.courierName,
                "courierVehicle" to restaurant.courierVehicle,
                "courierRating" to restaurant.courierRating,
                "courierLat" to restaurant.lat,
                "courierLng" to restaurant.lng,
                "status" to OrderStatus.PLACED.raw,
                "progressPercent" to 8L,
                "etaMinutes" to initialEta,
                "itemsSummary" to summary,
                "itemCount" to totalCount,
                "items" to serializedItems,
                "subtotalCents" to subtotal,
                "deliveryFeeCents" to deliveryFee,
                "tipCents" to safeTip,
                "totalCents" to total,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            orderRef.set(payload).await()
            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderTracking(
        userId: String,
        orderId: String,
        status: OrderStatus,
        progressPercent: Long,
        etaMinutes: Long,
        courierLat: Double,
        courierLng: Double
    ): Result<Unit> {
        val path = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId(userId)
            require(orderId.isNotBlank()) { "Order ID cannot be blank." }
            db.collection("users").document(uid)
                .collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to status.raw,
                        "progressPercent" to progressPercent.coerceIn(0L, 100L),
                        "etaMinutes" to etaMinutes.coerceIn(0L, 180L),
                        "courierLat" to courierLat.coerceIn(-90.0, 90.0),
                        "courierLng" to courierLng.coerceIn(-180.0, 180.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(userId: String, orderId: String): Result<Unit> {
        val path = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId(userId)
            require(orderId.isNotBlank()) { "Order ID cannot be blank." }
            db.collection("users").document(uid)
                .collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to OrderStatus.CANCELLED.raw,
                        "etaMinutes" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
