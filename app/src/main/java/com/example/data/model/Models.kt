package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class OrderStatus(val raw: String, val label: String, val subtitle: String) {
    PLACED("placed", "Order Confirmed", "Sent to the restaurant kitchen"),
    PREPARING("preparing", "Kitchen Preparing", "Chefs are cooking your dishes fresh"),
    PICKED_UP("picked_up", "Picked Up", "Courier collected your sealed bag"),
    EN_ROUTE("en_route", "On the Way", "Courier is heading down your route"),
    ARRIVING("arriving", "Arriving Now", "Just around the corner from you"),
    DELIVERED("delivered", "Delivered", "Enjoy your meal!"),
    CANCELLED("cancelled", "Cancelled", "This order was cancelled");

    val isActive: Boolean
        get() = this != DELIVERED && this != CANCELLED

    companion object {
        fun fromRaw(raw: String): OrderStatus {
            return entries.firstOrNull { it.raw == raw } ?: PLACED
        }
    }
}

data class MenuItem(
    val id: String,
    val restaurantId: String,
    val category: String,
    val name: String,
    val description: String,
    val priceCents: Long,
    val dietaryTags: List<String> = emptyList(),
    val isChefPick: Boolean = false,
    val calories: Int = 520
)

data class Restaurant(
    val id: String,
    val name: String,
    val cuisine: String,
    val tagline: String,
    val neighborhood: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val rating: Double,
    val reviewCount: Int,
    val etaMinMinutes: Int,
    val etaMaxMinutes: Int,
    val deliveryFeeCents: Long,
    val distanceKm: Double,
    @DrawableRes val imageRes: Int,
    val courierName: String,
    val courierVehicle: String,
    val courierRating: Double,
    val menuItems: List<MenuItem>
)

data class CartItem(
    val menuItem: MenuItem,
    val quantity: Int,
    val specialNotes: String = ""
) {
    val lineTotalCents: Long get() = menuItem.priceCents * quantity
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val favoriteRestaurantIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeliveryAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Home",
    val streetAddress: String = "",
    val deliveryNote: String = "",
    val lat: Double = 12.9718,
    val lng: Double = 77.6412,
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val menuItemId: String = "",
    val name: String = "",
    val quantity: Long = 1L,
    val unitPriceCents: Long = 0L,
    val specialNotes: String = ""
)

@Keep
@IgnoreExtraProperties
data class FoodOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val restaurantId: String = "",
    val restaurantName: String = "",
    val restaurantAddress: String = "",
    val restaurantLat: Double = 12.9784,
    val restaurantLng: Double = 77.6408,
    val deliveryAddress: String = "",
    val deliveryNote: String = "",
    val customerLat: Double = 12.9718,
    val customerLng: Double = 77.6412,
    val courierName: String = "",
    val courierVehicle: String = "",
    val courierRating: Double = 4.9,
    val courierLat: Double = 12.9784,
    val courierLng: Double = 77.6408,
    val status: String = OrderStatus.PLACED.raw,
    val progressPercent: Long = 8L,
    val etaMinutes: Long = 22L,
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val items: List<OrderLineItem> = emptyList(),
    val subtotalCents: Long = 0L,
    val deliveryFeeCents: Long = 0L,
    val tipCents: Long = 0L,
    val totalCents: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val orderStatus: OrderStatus get() = OrderStatus.fromRaw(status)
}

fun formatPrice(paise: Long): String {
    if (paise <= 0L) return "₹0"
    val rupees = paise / 100
    val remainder = paise % 100
    return if (remainder == 0L) {
        "₹$rupees"
    } else {
        "₹$rupees.${remainder.toString().padStart(2, '0')}"
    }
}
