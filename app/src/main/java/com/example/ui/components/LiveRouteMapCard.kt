package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.catalog.LocalRestaurantCatalog
import com.example.data.model.FoodOrder
import com.example.data.model.OrderStatus

@Composable
fun LiveRouteMapCard(
    order: FoodOrder,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val mapBg = if (isDark) Color(0xFF231D1A) else Color(0xFFF5EFE6)
    val blockColor = if (isDark) Color(0xFF2D2622) else Color(0xFFECE3D6)
    val roadMajor = if (isDark) Color(0xFF3E3530) else Color(0xFFFFFFFF)
    val roadMinor = if (isDark) Color(0xFF332B27) else Color(0xFFF8F4EE)
    val parkColor = if (isDark) Color(0xFF1D3326) else Color(0xFFD7EAD9)
    val primaryCoral = MaterialTheme.colorScheme.primary
    val herbGreen = MaterialTheme.colorScheme.tertiary
    val saffronAmber = MaterialTheme.colorScheme.secondary

    val waypoints = LocalRestaurantCatalog.routeWaypoints(
        startLat = order.restaurantLat,
        startLng = order.restaurantLng,
        endLat = order.customerLat,
        endLng = order.customerLng
    )

    val minLat = minOf(order.restaurantLat, order.customerLat, order.courierLat)
    val maxLat = maxOf(order.restaurantLat, order.customerLat, order.courierLat)
    val minLng = minOf(order.restaurantLng, order.customerLng, order.courierLng)
    val maxLng = maxOf(order.restaurantLng, order.customerLng, order.courierLng)

    val latSpan = (maxLat - minLat).coerceAtLeast(0.008)
    val lngSpan = (maxLng - minLng).coerceAtLeast(0.008)

    val targetNormX = ((order.courierLng - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
    val targetNormY = (1.0 - (order.courierLat - minLat) / latSpan).toFloat().coerceIn(0f, 1f)

    val animatedCourierX by animateFloatAsState(
        targetValue = targetNormX,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "courierX"
    )
    val animatedCourierY by animateFloatAsState(
        targetValue = targetNormY,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "courierY"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "courierPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(mapBg)
            ) {
                val w = size.width
                val h = size.height
                val padX = w * 0.16f
                val padY = h * 0.22f
                val usableW = w - padX * 2
                val usableH = h - padY * 2

                fun toCanvas(lat: Double, lng: Double): Offset {
                    val nx = ((lng - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                    val ny = (1.0 - (lat - minLat) / latSpan).toFloat().coerceIn(0f, 1f)
                    return Offset(padX + nx * usableW, padY + ny * usableH)
                }

                // Urban blocks
                val cols = 5
                val rows = 4
                val cellW = w / cols
                val cellH = h / rows
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val isPark = (r == 1 && c == 3) || (r == 2 && c == 1)
                        drawRoundRect(
                            color = if (isPark) parkColor else blockColor,
                            topLeft = Offset(c * cellW + 8f, r * cellH + 8f),
                            size = Size(cellW - 16f, cellH - 16f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }
                }

                // Neighborhood streets
                for (c in 1 until cols) {
                    val x = c * cellW
                    drawLine(
                        color = if (c % 2 == 0) roadMajor else roadMinor,
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = if (c % 2 == 0) 14f else 8f
                    )
                }
                for (r in 1 until rows) {
                    val y = r * cellH
                    drawLine(
                        color = if (r % 2 == 0) roadMajor else roadMinor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = if (r % 2 == 0) 14f else 8f
                    )
                }

                val routeOffsets = waypoints.map { (lat, lng) -> toCanvas(lat, lng) }
                val fullPath = Path().apply {
                    routeOffsets.forEachIndexed { index, pt ->
                        if (index == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }

                // Remaining dashed route
                drawPath(
                    path = fullPath,
                    color = primaryCoral.copy(alpha = 0.38f),
                    style = Stroke(
                        width = 10f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                    )
                )

                val restaurantPt = routeOffsets.first()
                val customerPt = routeOffsets.last()
                val courierPt = Offset(
                    x = padX + animatedCourierX * usableW,
                    y = padY + animatedCourierY * usableH
                )

                // Active solid path up to courier
                val progressFraction = (order.progressPercent / 100f).coerceIn(0f, 1f)
                val completedPts = mutableListOf(restaurantPt)
                if (progressFraction > 0.1f) {
                    val maxIdx = (progressFraction * (routeOffsets.size - 1)).toInt()
                        .coerceIn(0, routeOffsets.lastIndex)
                    for (i in 1..maxIdx) {
                        completedPts.add(routeOffsets[i])
                    }
                }
                completedPts.add(courierPt)
                val activePath = Path().apply {
                    completedPts.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }
                drawPath(
                    path = activePath,
                    color = primaryCoral,
                    style = Stroke(
                        width = 11f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Restaurant marker
                drawCircle(color = Color.White, radius = 20f, center = restaurantPt)
                drawCircle(color = saffronAmber, radius = 14f, center = restaurantPt)

                // Customer destination marker
                drawCircle(color = Color.White, radius = 20f, center = customerPt)
                drawCircle(color = herbGreen, radius = 14f, center = customerPt)

                // Courier live pulsing marker
                if (order.orderStatus.isActive) {
                    drawCircle(
                        color = primaryCoral.copy(alpha = pulseAlpha),
                        radius = pulseRadius,
                        center = courierPt
                    )
                }
                drawCircle(color = Color.White, radius = 22f, center = courierPt)
                drawCircle(color = primaryCoral, radius = 16f, center = courierPt)
            }

            // Top-left live ETA chip
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 4.dp,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                when (order.orderStatus) {
                                    OrderStatus.DELIVERED -> MaterialTheme.colorScheme.tertiary
                                    OrderStatus.CANCELLED -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (order.orderStatus) {
                            OrderStatus.DELIVERED -> "Delivered to door"
                            OrderStatus.CANCELLED -> "Order cancelled"
                            else -> "ETA ${order.etaMinutes} min • ${order.progressPercent}%"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Bottom legend bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapLegendBadge(
                        icon = Icons.Rounded.Storefront,
                        tint = saffronAmber,
                        label = order.restaurantName
                    )
                    MapLegendBadge(
                        icon = Icons.Rounded.DeliveryDining,
                        tint = primaryCoral,
                        label = order.courierName
                    )
                    MapLegendBadge(
                        icon = Icons.Rounded.Home,
                        tint = herbGreen,
                        label = "You"
                    )
                }
            }
        }
    }
}

@Composable
private fun MapLegendBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(
                text = label.take(16),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
