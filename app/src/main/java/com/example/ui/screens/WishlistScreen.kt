package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun WishlistScreen(
    wishlistedHotels: List<Hotel>,
    onExploreHotels: () -> Unit,
    onOpenHotelDetails: (String) -> Unit,
    onRemoveFromWishlist: (String) -> Unit,
    onBookNow: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        StayEaseTopBar(
            title = "My Wishlist",
            subtitle = "${wishlistedHotels.size} saved stay${if (wishlistedHotels.size == 1) "" else "s"}"
        )

        if (wishlistedHotels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                StayEaseEmptyState(type = EmptyStateType.NO_WISHLIST, onAction = onExploreHotels)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(wishlistedHotels, key = { it.id }) { hotel ->
                    ElevatedCard(
                        onClick = { onOpenHotelDetails(hotel.id) },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wishlist_item_${hotel.id}")
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            ) {
                                StayEaseImage(
                                    resId = hotel.galleryImages.first(),
                                    contentDescription = hotel.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { onRemoveFromWishlist(hotel.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(PureWhite),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Favorite, contentDescription = "Remove from wishlist", tint = CrimsonError, modifier = Modifier.size(20.dp))
                                    }
                                }
                                RatingPill(
                                    rating = hotel.guestRating,
                                    reviewCount = hotel.reviewCount,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                )
                            }
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(hotel.name, style = MaterialTheme.typography.titleLarge)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${hotel.area}, ${hotel.city}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(formatInr(hotel.startingPrice), style = MaterialTheme.typography.titleLarge, color = NavyDeep, fontWeight = FontWeight.Bold)
                                        Text("per night · ${hotel.discountPercent}% off", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                                    }
                                    BrandPrimaryButton(
                                        text = "Book Now",
                                        onClick = { onBookNow(hotel.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
