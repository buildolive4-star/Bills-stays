package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.data.SearchFilterState
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HotelDetailsScreen(
    hotel: Hotel,
    filterState: SearchFilterState,
    isWishlisted: Boolean,
    isCompared: Boolean,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onToggleCompare: () -> Unit,
    onSelectDates: (String, String, Int) -> Unit,
    onOpenRoomSelection: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenMap: () -> Unit,
    onBookNow: () -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { hotel.galleryImages.size })
    var showCalendarDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = formatInr(hotel.startingPrice),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatInr(hotel.originalPrice),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = "per night · ${hotel.discountPercent}% off",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSuccess
                        )
                    }

                    BrandPrimaryButton(
                        text = "Book Now",
                        onClick = onBookNow,
                        modifier = Modifier
                            .widthIn(min = 156.dp)
                            .testTag("hotel_details_book_now")
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Full-width Swipeable Image Gallery
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        StayEaseImage(
                            resId = hotel.galleryImages[page],
                            contentDescription = "${hotel.name} photo ${page + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                )
                            )
                    )

                    // Top Floating Actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("details_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NavyDeep)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Check out ${hotel.name} in ${hotel.city} from ${formatInr(hotel.startingPrice)}/night on Bliss Stays!")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Hotel"))
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PureWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share hotel", tint = NavyDeep, modifier = Modifier.size(20.dp))
                                }
                            }
                            IconButton(onClick = onToggleCompare) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isCompared) OrangeAccent else PureWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.CompareArrows,
                                        contentDescription = "Compare hotel",
                                        tint = if (isCompared) PureWhite else NavyDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            IconButton(onClick = onToggleWishlist) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PureWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Wishlist",
                                        tint = if (isWishlisted) CrimsonError else NavyDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Gallery Counter & Badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = OrangeAccent, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "${hotel.category.label} · ${hotel.discountPercent}% OFF",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${hotel.galleryImages.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Title, Location & Ratings
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(hotel.starRating) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = AmberStar, modifier = Modifier.size(16.dp))
                        }
                        Text(" ${hotel.starRating}-Star Property", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    }
                    Text(hotel.name, style = MaterialTheme.typography.headlineMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(hotel.fullAddress, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    }
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RatingPill(rating = hotel.guestRating, reviewCount = hotel.reviewCount)
                        Text("Excellent · Verified guest reviews", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                    }
                }
            }

            // Availability Calendar & Stay Strip
            item {
                Surface(
                    onClick = { showCalendarDialog = true },
                    color = NavyContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = NavyDeep)
                            Column {
                                Text("Availability Calendar", style = MaterialTheme.typography.labelSmall, color = NavyLight)
                                Text(
                                    text = "${filterState.checkInDate} → ${filterState.checkOutDate} (${filterState.nights} Nights)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyDeep
                                )
                            }
                        }
                        Text("Change", style = MaterialTheme.typography.labelLarge, color = OrangeAccent)
                    }
                }
            }

            // Description & Highlights
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("About This Property", style = MaterialTheme.typography.titleLarge)
                    Text(hotel.description, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hotel.highlights.forEach { hl ->
                            Surface(color = OrangeContainer, shape = RoundedCornerShape(10.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Filled.Verified, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(14.dp))
                                    Text(hl, style = MaterialTheme.typography.labelMedium, color = OrangeDeep)
                                }
                            }
                        }
                    }
                }
            }

            // Available Room Types Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Available Room Types (${hotel.rooms.size})",
                        actionLabel = "Select Room",
                        onAction = onOpenRoomSelection
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hotel.rooms) { room ->
                            OutlinedCard(
                                onClick = onOpenRoomSelection,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.width(240.dp)
                            ) {
                                Column {
                                    StayEaseImage(
                                        resId = room.imageRes,
                                        contentDescription = room.name,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(118.dp)
                                    )
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(room.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${room.bedType} · Max ${room.maxGuests} Guests · ${room.roomSizeSqFt} sq.ft", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                        Text("${if (room.hasAc) "AC" else "Non-AC"} · ${room.bathroomDetails}", style = MaterialTheme.typography.labelSmall, color = NavyLight)
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(formatInr(room.pricePerNight), style = MaterialTheme.typography.titleMedium, color = NavyDeep, fontWeight = FontWeight.Bold)
                                            Text("${room.roomsLeft} left", style = MaterialTheme.typography.labelSmall, color = CrimsonError)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Amenities
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Property Amenities", style = MaterialTheme.typography.titleLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hotel.amenities.forEach { amenity ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                                    Text(amenity, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Check-in / Check-out, Rules & Cancellation Policy
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Check-in, Rules & Cancellation", style = MaterialTheme.typography.titleLarge)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(color = NavyContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Check-in", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                    Text(hotel.checkInTime, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                                }
                            }
                            Surface(color = NavyContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Check-out", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                    Text(hotel.checkOutTime, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                                }
                            }
                        }
                        Surface(
                            color = if (hotel.hasFreeCancellation) EmeraldSoft else OrangeContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = hotel.cancellationPolicy,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hotel.hasFreeCancellation) EmeraldSuccess else OrangeDeep,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        hotel.rules.forEach { rule ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp))
                                Text(rule, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                        }
                    }
                }
            }

            // Guest Reviews
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Guest Reviews (${hotel.reviewCount})", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = onOpenReviews) {
                            Text("All & Write Review", color = OrangeAccent)
                        }
                    }
                    hotel.reviews.take(2).forEach { rev ->
                        ElevatedCard(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(rev.authorName, style = MaterialTheme.typography.titleSmall)
                                        Text("${rev.stayType} · ${rev.date}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    }
                                    RatingPill(rating = rev.rating)
                                }
                                Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            }
                        }
                    }
                }
            }

            // Map Location, Nearby Attractions & Hotel Contact
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Location & Nearby Attractions", style = MaterialTheme.typography.titleLarge)
                    Surface(
                        onClick = onOpenMap,
                        color = NavyContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Filled.Map, contentDescription = null, tint = OrangeAccent)
                                Column {
                                    Text(hotel.area, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                                    Text("Tap to explore hotel pin on interactive map", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                            }
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = NavyDeep)
                        }
                    }
                    hotel.nearbyAttractions.forEach { attr ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• ${attr.name}", style = MaterialTheme.typography.bodyMedium)
                            Text(attr.distance, style = MaterialTheme.typography.labelMedium, color = NavyLight)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Hotel Desk: ${hotel.contactPhone} · ${hotel.contactEmail}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showCalendarDialog) {
        DateSelectionSheet(
            currentCheckIn = filterState.checkInDate,
            currentCheckOut = filterState.checkOutDate,
            currentNights = filterState.nights,
            onDismiss = { showCalendarDialog = false },
            onConfirm = { i, o, n ->
                onSelectDates(i, o, n)
                showCalendarDialog = false
            }
        )
    }
}
