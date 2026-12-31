package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*

private fun categoryIcon(category: HotelCategory): ImageVector = when (category) {
    HotelCategory.BUDGET -> Icons.Filled.Savings
    HotelCategory.LUXURY -> Icons.Filled.Diamond
    HotelCategory.COUPLE -> Icons.Filled.Favorite
    HotelCategory.FAMILY -> Icons.Filled.FamilyRestroom
    HotelCategory.RESORT -> Icons.Filled.BeachAccess
    HotelCategory.APARTMENT -> Icons.Filled.Apartment
    HotelCategory.VILLA -> Icons.Filled.Villa
    HotelCategory.BUSINESS -> Icons.Filled.BusinessCenter
    HotelCategory.ALL -> Icons.Filled.Hotel
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userProfile: UserProfile,
    searchFilter: SearchFilterState,
    hotels: List<Hotel>,
    wishlistIds: Set<String>,
    recentlyViewedIds: List<String>,
    compareCount: Int,
    unreadNotifications: Int,
    isOffline: Boolean,
    onRetryOnline: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenLocationSearch: () -> Unit,
    onSearchHotels: () -> Unit,
    onSelectCategory: (HotelCategory) -> Unit,
    onSelectDestination: (String) -> Unit,
    onOpenHotelDetails: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenOffers: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenRewards: () -> Unit,
    onUpdateDates: (String, String, Int) -> Unit,
    onUpdateGuestsRooms: (Int, Int, Int) -> Unit
) {
    var showDateSheet by remember { mutableStateOf(false) }
    var showGuestsSheet by remember { mutableStateOf(false) }

    if (isOffline) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            StayEaseEmptyState(type = EmptyStateType.NO_INTERNET, onAction = onRetryOnline)
        }
        return
    }

    val categories = remember { HotelCategory.entries.filter { it != HotelCategory.ALL } }
    val recommendedHotels = remember(hotels) { hotels.filter { it.isRecommended } }
    val nearbyHotels = remember(hotels) { hotels.filter { it.isNearUser } }
    val bestDealHotels = remember(hotels) { hotels.filter { it.isBestDeal } }
    val recentlyViewed = remember(hotels, recentlyViewedIds) {
        recentlyViewedIds.mapNotNull { id -> hotels.firstOrNull { it.id == id } }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header + Overlapping Search Card
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                        .background(
                            Brush.verticalGradient(listOf(NavyDeep, NavyPrimary))
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = OrangeAccent,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = userProfile.fullName.firstOrNull()?.uppercase() ?: "A",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Hello, Welcome Back!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        text = userProfile.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    onClick = onOpenLocationSearch,
                                    color = PureWhite.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = searchFilter.selectedCity,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier.testTag("home_notifications_button")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (unreadNotifications > 0) {
                                                Badge(containerColor = OrangeAccent, contentColor = PureWhite) {
                                                    Text(unreadNotifications.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Notifications,
                                            contentDescription = "Notifications",
                                            tint = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Elevated Search Card
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 122.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Destination Field
                        Surface(
                            onClick = onOpenLocationSearch,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("home_destination_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = OrangeAccent)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (searchFilter.query.isBlank()) "Where do you want to go?" else searchFilter.query,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (searchFilter.query.isBlank()) InkMuted else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(Icons.Filled.MyLocation, contentDescription = "Current location", tint = NavyLight, modifier = Modifier.size(18.dp))
                            }
                        }

                        // Dates + Guests Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = { showDateSheet = true },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .heightIn(min = 54.dp)
                                    .testTag("home_dates_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.DateRange, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text("Check-in / Out", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        Text(
                                            text = "${searchFilter.checkInDate.take(6)} - ${searchFilter.checkOutDate.take(6)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { showGuestsSheet = true },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("home_guests_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Group, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text("Guests & Rooms", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        Text(
                                            text = "${searchFilter.adults + searchFilter.children}G · ${searchFilter.rooms}R",
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        BrandPrimaryButton(
                            text = "Search Hotels",
                            icon = Icons.Filled.Search,
                            onClick = onSearchHotels,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_hotels_button")
                        )
                    }
                }
            }
        }

        // Categories Row (8 categories)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Browse by Category")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { cat ->
                        val selected = searchFilter.selectedCategory == cat
                        Surface(
                            onClick = { onSelectCategory(cat) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) NavyDeep else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) NavyDeep else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("category_${cat.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = null,
                                    tint = if (selected) OrangeAccent else NavyPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Utility Strip: Loyalty Points & Compare
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onOpenRewards,
                    color = NavyContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 60.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = OrangeAccent)
                        Column {
                            Text("${userProfile.loyaltyPoints} Pts", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                            Text(userProfile.tierName, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                }
                Surface(
                    onClick = onOpenCompare,
                    color = OrangeContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 60.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CompareArrows, contentDescription = null, tint = OrangeAccent)
                        Column {
                            Text("Compare ($compareCount)", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                            Text("Side-by-side stays", style = MaterialTheme.typography.labelSmall, color = OrangeDeep)
                        }
                    }
                }
            }
        }

        // Popular Destinations
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Popular Destinations", actionLabel = "Explore All", onAction = onSearchHotels)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SampleCatalog.destinations) { dest ->
                        Card(
                            onClick = { onSelectDestination(dest.name) },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .width(152.dp)
                                .height(176.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                StayEaseImage(
                                    resId = dest.imageRes,
                                    contentDescription = dest.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, NavyDeep.copy(alpha = 0.86f))
                                            )
                                        )
                                )
                                if (dest.isTrending) {
                                    Surface(
                                        color = OrangeAccent,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "TRENDING",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                ) {
                                    Text(dest.name, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                    Text(
                                        text = "${dest.hotelCount} stays · From ${formatInr(dest.startingPrice)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Exclusive Offers Banner Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Exclusive Offers", actionLabel = "All Coupons", onAction = onOpenOffers)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SampleCatalog.coupons.take(3)) { coupon ->
                        Surface(
                            onClick = onOpenOffers,
                            shape = RoundedCornerShape(18.dp),
                            color = NavyDeep,
                            modifier = Modifier.width(276.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = OrangeAccent,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = PureWhite)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(coupon.categoryLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = OrangeAccent)
                                    Text(coupon.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Use Code: ${coupon.code}", style = MaterialTheme.typography.labelMedium, color = PureWhite.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recommended Hotels
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Recommended Hotels", actionLabel = "View All", onAction = onSearchHotels)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(recommendedHotels, key = { it.id }) { hotel ->
                        CompactHotelCard(
                            hotel = hotel,
                            isWishlisted = hotel.id in wishlistIds,
                            onToggleWishlist = { onToggleWishlist(hotel.id) },
                            onClick = { onOpenHotelDetails(hotel.id) }
                        )
                    }
                }
            }
        }

        // Hotels Near You
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Hotels Near You", actionLabel = "Map View", onAction = onSearchHotels)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(nearbyHotels, key = { "near_${it.id}" }) { hotel ->
                        CompactHotelCard(
                            hotel = hotel,
                            isWishlisted = hotel.id in wishlistIds,
                            onToggleWishlist = { onToggleWishlist(hotel.id) },
                            onClick = { onOpenHotelDetails(hotel.id) }
                        )
                    }
                }
            }
        }

        // Best Deals
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Best Deals Today", actionLabel = "Grab Deals", onAction = onSearchHotels)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(bestDealHotels, key = { "deal_${it.id}" }) { hotel ->
                        CompactHotelCard(
                            hotel = hotel,
                            isWishlisted = hotel.id in wishlistIds,
                            onToggleWishlist = { onToggleWishlist(hotel.id) },
                            onClick = { onOpenHotelDetails(hotel.id) }
                        )
                    }
                }
            }
        }

        // Recently Viewed Hotels
        if (recentlyViewed.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Recently Viewed Hotels")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(recentlyViewed, key = { "recent_${it.id}" }) { hotel ->
                            CompactHotelCard(
                                hotel = hotel,
                                isWishlisted = hotel.id in wishlistIds,
                                onToggleWishlist = { onToggleWishlist(hotel.id) },
                                onClick = { onOpenHotelDetails(hotel.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDateSheet) {
        DateSelectionSheet(
            currentCheckIn = searchFilter.checkInDate,
            currentCheckOut = searchFilter.checkOutDate,
            currentNights = searchFilter.nights,
            onDismiss = { showDateSheet = false },
            onConfirm = { inDate, outDate, nights ->
                onUpdateDates(inDate, outDate, nights)
                showDateSheet = false
            }
        )
    }

    if (showGuestsSheet) {
        GuestsRoomsSheet(
            adults = searchFilter.adults,
            children = searchFilter.children,
            rooms = searchFilter.rooms,
            onDismiss = { showGuestsSheet = false },
            onConfirm = { a, c, r ->
                onUpdateGuestsRooms(a, c, r)
                showGuestsSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSelectionSheet(
    currentCheckIn: String,
    currentCheckOut: String,
    currentNights: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit
) {
    val presetRanges = listOf(
        Triple("14 Jan 2027", "16 Jan 2027", 2),
        Triple("18 Jan 2027", "21 Jan 2027", 3),
        Triple("24 Jan 2027", "26 Jan 2027", 2),
        Triple("01 Feb 2027", "05 Feb 2027", 4),
        Triple("14 Feb 2027", "15 Feb 2027", 1)
    )
    var selected by remember { mutableStateOf(Triple(currentCheckIn, currentCheckOut, currentNights)) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Select Stay Dates", style = MaterialTheme.typography.headlineSmall)
            Text("Choose flexible check-in & check-out dates", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            presetRanges.forEach { range ->
                val isSelected = selected.first == range.first && selected.second == range.second
                Surface(
                    onClick = { selected = range },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) NavyContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) NavyDeep else Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${range.first} → ${range.second}", style = MaterialTheme.typography.titleMedium)
                            Text("${range.third} Night${if (range.third > 1) "s" else ""} · Free cancellation window", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        if (isSelected) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = OrangeAccent)
                        }
                    }
                }
            }
            BrandPrimaryButton(
                text = "Confirm Dates (${selected.third} Nights)",
                onClick = { onConfirm(selected.first, selected.second, selected.third) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestsRoomsSheet(
    adults: Int,
    children: Int,
    rooms: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Int) -> Unit
) {
    var a by remember { mutableIntStateOf(adults) }
    var c by remember { mutableIntStateOf(children) }
    var r by remember { mutableIntStateOf(rooms) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Guests & Rooms", style = MaterialTheme.typography.headlineSmall)
            StepperRow("Adults", "Ages 13+", a, onMinus = { if (a > 1) a-- }, onPlus = { if (a < 10) a++ })
            StepperRow("Children", "Ages 0–12", c, onMinus = { if (c > 0) c-- }, onPlus = { if (c < 6) c++ })
            StepperRow("Rooms", "Multi-room stays supported", r, onMinus = { if (r > 1) r-- }, onPlus = { if (r < 5) r++ })
            BrandPrimaryButton(
                text = "Apply ($a Adults, $c Children · $r Room${if (r > 1) "s" else ""})",
                onClick = { onConfirm(a, c, r) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun StepperRow(
    title: String,
    subtitle: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = onMinus) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease $title")
            }
            Text(value.toString(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.widthIn(min = 24.dp))
            FilledTonalIconButton(onClick = onPlus) {
                Icon(Icons.Filled.Add, contentDescription = "Increase $title")
            }
        }
    }
}
