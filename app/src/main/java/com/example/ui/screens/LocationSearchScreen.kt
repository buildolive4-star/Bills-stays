package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.data.SampleCatalog
import com.example.ui.components.StayEaseTopBar
import com.example.ui.theme.*

@Composable
fun LocationSearchScreen(
    currentQuery: String,
    recentSearches: List<String>,
    hotels: List<Hotel>,
    onBack: () -> Unit,
    onSelectLocation: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onOpenMapSelection: () -> Unit
) {
    var text by remember { mutableStateOf(currentQuery) }

    val suggestions = remember(text, hotels) {
        val q = text.trim().lowercase()
        val cityHits = SampleCatalog.destinations.filter {
            q.isEmpty() || it.name.lowercase().contains(q) || it.state.lowercase().contains(q)
        }.map { "${it.name}" to "${it.hotelCount} verified stays · ${it.state}" }
        val hotelHits = if (q.isNotEmpty()) {
            hotels.filter {
                it.name.lowercase().contains(q) || it.area.lowercase().contains(q)
            }.map { it.name to "${it.area}, ${it.city}" }
        } else emptyList()
        (hotelHits + cityHits).distinctBy { it.first }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Select Destination", subtitle = "Cities, neighborhoods, or hotels", onBack = onBack)

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Search city, area or hotel (e.g., Goa, BKC)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = OrangeAccent) },
                trailingIcon = {
                    if (text.isNotEmpty()) {
                        IconButton(onClick = { text = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("location_search_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { onSelectLocation("Goa") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use Current GPS")
                }
                OutlinedButton(
                    onClick = onOpenMapSelection,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick on Map")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (recentSearches.isNotEmpty() && text.isBlank()) {
                item {
                    Text("Recent Searches", style = MaterialTheme.typography.titleSmall, color = InkSecondary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentSearches) { item ->
                            InputChip(
                                selected = false,
                                onClick = { onSelectLocation(item) },
                                label = { Text(item) },
                                leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = { onRemoveRecent(item) }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (text.isBlank()) "Popular & Nearby Locations" else "Matching Destinations & Hotels",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSecondary
                )
            }

            items(suggestions) { (title, subtitle) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectLocation(title) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = NavyContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.LocationCity, contentDescription = null, tint = NavyDeep)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = InkMuted)
                    }
                }
            }

            item {
                TextButton(
                    onClick = { onSelectLocation("") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Show All Hotels Across India", color = OrangeAccent)
                }
            }
        }
    }
}
