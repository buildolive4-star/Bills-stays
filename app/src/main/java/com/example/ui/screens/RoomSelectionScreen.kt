package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.data.MealPlan
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomSelectionScreen(
    hotel: Hotel,
    initialRoomId: String,
    initialMealPlan: MealPlan,
    initialRoomsCount: Int,
    nights: Int,
    onBack: () -> Unit,
    onSelectRoomAndContinue: (roomId: String, mealPlan: MealPlan, roomsCount: Int) -> Unit
) {
    var selectedMealPlan by remember { mutableStateOf(initialMealPlan) }
    var roomsCount by remember { mutableIntStateOf(initialRoomsCount.coerceAtLeast(1)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(
            title = "Choose Your Room",
            subtitle = "${hotel.name} · $nights Night${if (nights > 1) "s" else ""}",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Multi-room & Meal Plan Selector Card
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Number of Rooms", style = MaterialTheme.typography.titleMedium)
                                Text("Book multiple rooms in one reservation", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalIconButton(onClick = { if (roomsCount > 1) roomsCount-- }) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease rooms")
                                }
                                Text(roomsCount.toString(), style = MaterialTheme.typography.titleLarge)
                                FilledTonalIconButton(onClick = { if (roomsCount < 5) roomsCount++ }) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase rooms")
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("Select Meal Option", style = MaterialTheme.typography.titleSmall)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MealPlan.entries.forEach { plan ->
                                val selected = selectedMealPlan == plan
                                Surface(
                                    onClick = { selectedMealPlan = plan },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) NavyContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (selected) NavyDeep else Color.Transparent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(plan.label, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = if (plan.extraPerNight == 0) "Included" else "+${formatInr(plan.extraPerNight)}/night",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) OrangeDeep else InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Room Options List
            items(hotel.rooms, key = { it.id }) { room ->
                val isRecommended = room.id == initialRoomId
                val nightRate = room.pricePerNight + selectedMealPlan.extraPerNight
                val totalEstimate = nightRate * nights * roomsCount

                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                        ) {
                            StayEaseImage(
                                resId = room.imageRes,
                                contentDescription = room.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            )
                            if (isRecommended) {
                                Surface(
                                    color = OrangeAccent,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                ) {
                                    Text("RECOMMENDED", style = MaterialTheme.typography.labelSmall, color = PureWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                            Surface(
                                color = NavyDeep.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "Only ${room.roomsLeft} left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(room.name, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${room.bedType} · Max ${room.maxGuests} Guests · ${room.roomSizeSqFt} sq.ft · ${if (room.hasAc) "AC" else "Non-AC"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Text(
                                text = "Bathroom: ${room.bathroomDetails}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyLight
                            )

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                room.facilities.forEach { f ->
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                                        Text(f, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }

                            Surface(color = EmeraldSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = room.cancellationPolicy,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = formatInr(nightRate),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = NavyDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formatInr(room.originalPricePerNight),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                    Text(
                                        text = "${formatInr(totalEstimate)} for $nights N · $roomsCount Room${if (roomsCount > 1) "s" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }

                                BrandPrimaryButton(
                                    text = "Select Room",
                                    onClick = { onSelectRoomAndContinue(room.id, selectedMealPlan, roomsCount) },
                                    modifier = Modifier.testTag("select_room_${room.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
