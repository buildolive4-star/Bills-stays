package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.data.HotelCategory
import com.example.data.SearchFilterState
import com.example.data.SortOption
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
    hotels: List<Hotel>,
    filterState: SearchFilterState,
    wishlistIds: Set<String>,
    compareIds: List<String>,
    isOffline: Boolean,
    onRetryOnline: () -> Unit,
    onBack: (() -> Unit)?,
    onOpenLocationSearch: () -> Unit,
    onOpenMapView: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenHotelDetails: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onUpdateFilters: ((SearchFilterState) -> SearchFilterState) -> Unit,
    onClearFilters: () -> Unit
) {
    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Search Summary Header
        Surface(
            color = NavyDeep,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBackIosNew, contentDescription = "Back", tint = PureWhite)
                        }
                    }
                    Surface(
                        onClick = onOpenLocationSearch,
                        color = PureWhite.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = filterState.query.ifBlank { "Explore All Stays" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite
                                )
                                Text(
                                    text = "${filterState.checkInDate.take(6)} · ${filterState.nights}N · ${filterState.adults + filterState.children} Guests",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onOpenMapView,
                        modifier = Modifier.testTag("results_map_button")
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = "Map View", tint = PureWhite)
                    }
                    if (compareIds.isNotEmpty()) {
                        IconButton(onClick = onOpenCompare) {
                            BadgedBox(badge = { Badge(containerColor = OrangeAccent) { Text(compareIds.size.toString()) } }) {
                                Icon(Icons.Filled.CompareArrows, contentDescription = "Compare Hotels", tint = PureWhite)
                            }
                        }
                    }
                }

                // Quick Sort / Filter Bar
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterActionChip(
                            label = "Sort: ${filterState.sortOption.label}",
                            icon = Icons.Filled.SwapVert,
                            selected = filterState.sortOption != SortOption.RECOMMENDED,
                            onClick = { showSortSheet = true },
                            tag = "sort_chip"
                        )
                    }
                    item {
                        FilterActionChip(
                            label = "Filters",
                            icon = Icons.Filled.Tune,
                            selected = filterState.filterFreeCancellation || filterState.filterCoupleFriendly ||
                                filterState.filterBreakfast || filterState.filterPool || filterState.minStarRating > 0,
                            onClick = { showFilterSheet = true },
                            tag = "filters_chip"
                        )
                    }
                    item {
                        FilterActionChip(
                            label = "Couple Friendly",
                            icon = Icons.Filled.Favorite,
                            selected = filterState.filterCoupleFriendly,
                            onClick = { onUpdateFilters { it.copy(filterCoupleFriendly = !it.filterCoupleFriendly) } },
                            tag = "couple_chip"
                        )
                    }
                    item {
                        FilterActionChip(
                            label = "Free Cancellation",
                            icon = Icons.Filled.Verified,
                            selected = filterState.filterFreeCancellation,
                            onClick = { onUpdateFilters { it.copy(filterFreeCancellation = !it.filterFreeCancellation) } },
                            tag = "cancel_chip"
                        )
                    }
                    item {
                        FilterActionChip(
                            label = "Pool",
                            icon = Icons.Filled.Pool,
                            selected = filterState.filterPool,
                            onClick = { onUpdateFilters { it.copy(filterPool = !it.filterPool) } },
                            tag = "pool_chip"
                        )
                    }
                }
            }
        }

        if (isOffline) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                StayEaseEmptyState(type = EmptyStateType.NO_INTERNET, onAction = onRetryOnline)
            }
        } else if (hotels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                StayEaseEmptyState(type = EmptyStateType.NO_SEARCH_RESULTS, onAction = onClearFilters)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${hotels.size} verified stays found",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkSecondary
                        )
                        TextButton(onClick = onOpenMapView) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp), tint = OrangeAccent)
                            Spacer(Modifier.width(4.dp))
                            Text("View on Map", color = OrangeAccent)
                        }
                    }
                }

                items(hotels, key = { it.id }) { hotel ->
                    HotelListingCard(
                        hotel = hotel,
                        isWishlisted = hotel.id in wishlistIds,
                        isCompared = hotel.id in compareIds,
                        onToggleWishlist = { onToggleWishlist(hotel.id) },
                        onToggleCompare = { onToggleCompare(hotel.id) },
                        onClick = { onOpenHotelDetails(hotel.id) }
                    )
                }
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(onDismissRequest = { showSortSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Sort Hotels By", style = MaterialTheme.typography.headlineSmall)
                SortOption.entries.forEach { option ->
                    val selected = option == filterState.sortOption
                    Surface(
                        onClick = { onSortChange(option); showSortSheet = false },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) NavyContainer else Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(option.label, style = MaterialTheme.typography.titleMedium)
                            RadioButton(selected = selected, onClick = { onSortChange(option); showSortSheet = false })
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showFilterSheet) {
        FiltersBottomSheet(
            filterState = filterState,
            onDismiss = { showFilterSheet = false },
            onReset = { onClearFilters(); showFilterSheet = false },
            onApply = { updated -> onUpdateFilters { updated }; showFilterSheet = false }
        )
    }
}

@Composable
private fun FilterActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) OrangeAccent else PureWhite.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, if (selected) OrangeAccent else PureWhite.copy(alpha = 0.25f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = PureWhite)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FiltersBottomSheet(
    filterState: SearchFilterState,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (SearchFilterState) -> Unit
) {
    var draft by remember { mutableStateOf(filterState) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filters", style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onReset) {
                    Text("Clear All", color = OrangeAccent)
                }
            }

            // Price Slider
            Column {
                Text(
                    text = "Max Price per Night: ${formatInr(draft.maxPrice)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = draft.maxPrice.toFloat(),
                    onValueChange = { draft = draft.copy(maxPrice = it.toInt()) },
                    valueRange = 1500f..20000f,
                    colors = SliderDefaults.colors(thumbColor = OrangeAccent, activeTrackColor = OrangeAccent)
                )
            }

            // Star Rating
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Hotel Star Rating", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Any", 3 to "3★+", 4 to "4★+", 5 to "5★").forEach { (stars, label) ->
                        FilterChip(
                            selected = draft.minStarRating == stars,
                            onClick = { draft = draft.copy(minStarRating = stars) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Property Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Property Type", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HotelCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = draft.selectedCategory == cat,
                            onClick = { draft = draft.copy(selectedCategory = cat) },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            // Amenities & Policies
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Amenities & Stay Preferences", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(selected = draft.filterAcOnly, onClick = { draft = draft.copy(filterAcOnly = !draft.filterAcOnly) }, label = { Text("AC Rooms") })
                    FilterChip(selected = draft.filterFreeWifi, onClick = { draft = draft.copy(filterFreeWifi = !draft.filterFreeWifi) }, label = { Text("Free Wi-Fi") })
                    FilterChip(selected = draft.filterPool, onClick = { draft = draft.copy(filterPool = !draft.filterPool) }, label = { Text("Swimming Pool") })
                    FilterChip(selected = draft.filterParking, onClick = { draft = draft.copy(filterParking = !draft.filterParking) }, label = { Text("Parking") })
                    FilterChip(selected = draft.filterBreakfast, onClick = { draft = draft.copy(filterBreakfast = !draft.filterBreakfast) }, label = { Text("Breakfast Included") })
                    FilterChip(selected = draft.filterCoupleFriendly, onClick = { draft = draft.copy(filterCoupleFriendly = !draft.filterCoupleFriendly) }, label = { Text("Couple Friendly") })
                    FilterChip(selected = draft.filterFamilyFriendly, onClick = { draft = draft.copy(filterFamilyFriendly = !draft.filterFamilyFriendly) }, label = { Text("Family Friendly") })
                    FilterChip(selected = draft.filterFreeCancellation, onClick = { draft = draft.copy(filterFreeCancellation = !draft.filterFreeCancellation) }, label = { Text("Free Cancellation") })
                }
            }

            BrandPrimaryButton(
                text = "Show Matching Hotels",
                onClick = { onApply(draft) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            )
        }
    }
}
