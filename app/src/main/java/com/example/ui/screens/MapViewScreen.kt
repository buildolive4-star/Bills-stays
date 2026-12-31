package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun MapViewScreen(
    hotels: List<Hotel>,
    initialSelectedHotelId: String? = null,
    wishlistIds: Set<String>,
    onBackToList: () -> Unit,
    onOpenHotelDetails: (String) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    var selectedHotelId by remember {
        mutableStateOf(initialSelectedHotelId ?: hotels.firstOrNull()?.id ?: "h1")
    }
    val selectedHotel = remember(hotels, selectedHotelId) {
        hotels.firstOrNull { it.id == selectedHotelId } ?: hotels.firstOrNull()
    }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7EFF6))
    ) {
        // Interactive Map Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        panOffset = Offset(
                            x = (panOffset.x + dragAmount.x).coerceIn(-160f, 160f),
                            y = (panOffset.y + dragAmount.y).coerceIn(-160f, 160f)
                        )
                    }
                }
        ) {
            val mapWidthPx = constraints.maxWidth.toFloat()
            val mapHeightPx = constraints.maxHeight.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Coastal water edge
                val waterPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.28f + panOffset.x * 0.3f, 0f)
                    cubicTo(
                        size.width * 0.16f + panOffset.x * 0.3f, size.height * 0.38f,
                        size.width * 0.32f + panOffset.x * 0.3f, size.height * 0.62f,
                        size.width * 0.12f + panOffset.x * 0.3f, size.height
                    )
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(waterPath, color = Color(0xFFB8DAF5))

                // Green parks
                drawCircle(
                    color = Color(0xFFCDE9D5),
                    radius = 120f,
                    center = Offset(size.width * 0.78f + panOffset.x, size.height * 0.26f + panOffset.y)
                )
                drawCircle(
                    color = Color(0xFFCDE9D5),
                    radius = 95f,
                    center = Offset(size.width * 0.50f + panOffset.x, size.height * 0.62f + panOffset.y)
                )

                // Road grid lines
                val roadColor = Color.White.copy(alpha = 0.88f)
                for (i in 1..6) {
                    val y = size.height * (i * 0.15f) + panOffset.y
                    drawLine(roadColor, Offset(0f, y), Offset(size.width, y - 35f), strokeWidth = 10f)
                }
                for (i in 1..4) {
                    val x = size.width * (i * 0.22f) + panOffset.x
                    drawLine(roadColor, Offset(x, 0f), Offset(x + 25f, size.height), strokeWidth = 9f)
                }
                // Highlight main boulevard
                drawLine(
                    color = Color(0xFFFFD8B8),
                    start = Offset(0f, size.height * 0.44f + panOffset.y),
                    end = Offset(size.width, size.height * 0.36f + panOffset.y),
                    strokeWidth = 14f
                )

                // Current user GPS pulse
                val userCenter = Offset(size.width * 0.50f + panOffset.x, size.height * 0.47f + panOffset.y)
                drawCircle(NavyLight.copy(alpha = 0.18f), radius = 46f, center = userCenter)
                drawCircle(PureWhite, radius = 16f, center = userCenter)
                drawCircle(NavyDeep, radius = 10f, center = userCenter)
                drawCircle(NavyDeep, radius = 46f, center = userCenter, style = Stroke(width = 2f))
            }

            // Hotel Price Pins
            hotels.forEach { hotel ->
                val isSelected = hotel.id == selectedHotel?.id
                val pinX = (mapWidthPx * hotel.mapXFraction + panOffset.x - 90f).roundToInt()
                val pinY = (mapHeightPx * hotel.mapYFraction + panOffset.y - 45f).roundToInt()

                Surface(
                    onClick = { selectedHotelId = hotel.id },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) OrangeAccent else NavyDeep,
                    shadowElevation = if (isSelected) 10.dp else 4.dp,
                    border = BorderStroke(2.dp, PureWhite),
                    modifier = Modifier
                        .offset { IntOffset(pinX, pinY) }
                        .heightIn(min = 48.dp)
                        .testTag("map_pin_${hotel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Hotel,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = formatInr(hotel.startingPrice),
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Top Floating Controls (Map / List toggle + Recenter)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBackToList,
                color = PureWhite,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("map_list_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.FormatListBulleted, contentDescription = null, tint = NavyDeep)
                    Text("List View", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                }
            }

            Surface(
                onClick = { panOffset = Offset.Zero },
                color = PureWhite,
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.MyLocation, contentDescription = "Center on my location", tint = OrangeAccent)
                }
            }
        }

        // Bottom Hotel Preview Card
        if (selectedHotel != null) {
            ElevatedCard(
                onClick = { onOpenHotelDetails(selectedHotel.id) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StayEaseImage(
                        resId = selectedHotel.galleryImages.first(),
                        contentDescription = selectedHotel.name,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RatingPill(rating = selectedHotel.guestRating)
                            IconButton(onClick = { onToggleWishlist(selectedHotel.id) }) {
                                Icon(
                                    imageVector = if (selectedHotel.id in wishlistIds) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Wishlist",
                                    tint = if (selectedHotel.id in wishlistIds) CrimsonError else InkMuted
                                )
                            }
                        }
                        Text(
                            text = selectedHotel.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedHotel.area} · ${selectedHotel.distanceFromCenter}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatInr(selectedHotel.startingPrice)}/night",
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyDeep,
                                fontWeight = FontWeight.Bold
                            )
                            Text("View Details →", style = MaterialTheme.typography.labelLarge, color = OrangeAccent)
                        }
                    }
                }
            }
        }
    }
}
