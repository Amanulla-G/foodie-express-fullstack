package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import java.util.Locale

@Composable
fun LiveRouteMapCard(
    order: FoodOrder,
    modifier: Modifier = Modifier
) {
    val mapBg = Color(0xFF14110F)
    val blockColor = Color(0xFF1B1714)
    val parkColor = Color(0xFF14271C)
    val roadMajor = Color(0xFF332B24)
    val roadMinor = Color(0xFF25201B)

    val saffronGold = MaterialTheme.colorScheme.primary
    val tandoorRust = MaterialTheme.colorScheme.secondary
    val cardamomGreen = MaterialTheme.colorScheme.tertiary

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

    val infiniteTransition = rememberInfiniteTransition(label = "radarPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 18f,
        targetValue = 52f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(264.dp),
        shape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 8.dp,
            bottomStart = 8.dp,
            bottomEnd = 24.dp
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                val padY = h * 0.24f
                val usableW = w - padX * 2
                val usableH = h - padY * 2

                fun toCanvas(lat: Double, lng: Double): Offset {
                    val nx = ((lng - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                    val ny = (1.0 - (lat - minLat) / latSpan).toFloat().coerceIn(0f, 1f)
                    return Offset(padX + nx * usableW, padY + ny * usableH)
                }

                // Urban blocks in obsidian blueprint style
                val cols = 6
                val rows = 4
                val cellW = w / cols
                val cellH = h / rows
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val isPark = (r == 1 && c == 4) || (r == 2 && c == 1)
                        drawRoundRect(
                            color = if (isPark) parkColor else blockColor,
                            topLeft = Offset(c * cellW + 7f, r * cellH + 7f),
                            size = Size(cellW - 14f, cellH - 14f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }

                // Hairline city avenue grid
                for (c in 1 until cols) {
                    val x = c * cellW
                    drawLine(
                        color = if (c % 2 == 0) roadMajor else roadMinor,
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = if (c % 2 == 0) 6f else 3f
                    )
                }
                for (r in 1 until rows) {
                    val y = r * cellH
                    drawLine(
                        color = if (r % 2 == 0) roadMajor else roadMinor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = if (r % 2 == 0) 6f else 3f
                    )
                }

                val routeOffsets = waypoints.map { (lat, lng) -> toCanvas(lat, lng) }
                val fullPath = Path().apply {
                    routeOffsets.forEachIndexed { index, pt ->
                        if (index == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }

                // Upcoming vector route
                drawPath(
                    path = fullPath,
                    color = tandoorRust.copy(alpha = 0.45f),
                    style = Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), 0f)
                    )
                )

                val restaurantPt = routeOffsets.first()
                val customerPt = routeOffsets.last()
                val courierPt = Offset(
                    x = padX + animatedCourierX * usableW,
                    y = padY + animatedCourierY * usableH
                )

                // Completed saffron route trail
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
                    color = saffronGold,
                    style = Stroke(
                        width = 9f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Kitchen node
                drawCircle(color = mapBg, radius = 19f, center = restaurantPt)
                drawCircle(color = tandoorRust, radius = 12f, center = restaurantPt)

                // Customer destination node
                drawCircle(color = mapBg, radius = 19f, center = customerPt)
                drawCircle(color = cardamomGreen, radius = 12f, center = customerPt)

                // Courier radar beacon
                if (order.orderStatus.isActive) {
                    drawCircle(
                        color = saffronGold.copy(alpha = pulseAlpha),
                        radius = pulseRadius,
                        center = courierPt,
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = saffronGold.copy(alpha = pulseAlpha * 0.45f),
                        radius = pulseRadius * 0.68f,
                        center = courierPt
                    )
                }
                drawCircle(color = mapBg, radius = 20f, center = courierPt)
                drawCircle(color = saffronGold, radius = 13f, center = courierPt)
            }

            // Top HUD row: Live status chip + GPS coordinates
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when (order.orderStatus) {
                                        OrderStatus.DELIVERED -> cardamomGreen
                                        OrderStatus.CANCELLED -> MaterialTheme.colorScheme.error
                                        else -> saffronGold
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (order.orderStatus) {
                                OrderStatus.DELIVERED -> "DELIVERED"
                                OrderStatus.CANCELLED -> "CANCELLED"
                                else -> "ETA ${order.etaMinutes} MIN • ${order.progressPercent}%"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.3f°N %.3f°E", order.courierLat, order.courierLng),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Bottom HUD legend strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                    RadarLegendTag(
                        icon = Icons.Rounded.Storefront,
                        tint = tandoorRust,
                        label = order.restaurantName
                    )
                    RadarLegendTag(
                        icon = Icons.Rounded.DeliveryDining,
                        tint = saffronGold,
                        label = order.courierName
                    )
                    RadarLegendTag(
                        icon = Icons.Rounded.Home,
                        tint = cardamomGreen,
                        label = "Drop Point"
                    )
                }
            }
        }
    }
}

@Composable
private fun RadarLegendTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label.take(15),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}
