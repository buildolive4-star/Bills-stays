package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.data.SearchFilterState
import com.example.data.UserProfile
import com.example.ui.BookingDraft
import com.example.ui.StayEaseViewModel
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.StayEaseImage
import com.example.ui.components.StayEaseTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingDetailsScreen(
    hotel: Hotel,
    draft: BookingDraft,
    filterState: SearchFilterState,
    userProfile: UserProfile,
    priceBreakdown: StayEaseViewModel.PriceBreakdown,
    onBack: () -> Unit,
    onOpenCoupons: () -> Unit,
    onRemoveCoupon: () -> Unit,
    onToggleLoyalty: (Boolean) -> Unit,
    onUpdateGuest: (name: String, phone: String, email: String, adults: Int, children: Int, arrivalTime: String, requests: String) -> Unit,
    onProceedToPayment: () -> Unit
) {
    val room = remember(hotel, draft.roomId) {
        hotel.rooms.firstOrNull { it.id == draft.roomId } ?: hotel.rooms.first()
    }
    var guestName by remember(draft.guestName) { mutableStateOf(draft.guestName) }
    var guestPhone by remember(draft.guestPhone) { mutableStateOf(draft.guestPhone) }
    var guestEmail by remember(draft.guestEmail) { mutableStateOf(draft.guestEmail) }
    var adults by remember(draft.adults) { mutableIntStateOf(draft.adults) }
    var children by remember(draft.children) { mutableIntStateOf(draft.children) }
    var arrivalTime by remember(draft.arrivalTime) { mutableStateOf(draft.arrivalTime) }
    var specialRequests by remember(draft.specialRequests) { mutableStateOf(draft.specialRequests) }

    val quickRequests = listOf("Early Check-in", "High Floor", "Quiet Room", "Airport Pickup", "Baby Crib")
    val arrivalSlots = listOf("12:00 PM - 2:00 PM", "2:00 PM - 4:00 PM", "4:00 PM - 8:00 PM", "Late Check-in (After 8 PM)")

    Scaffold(
        topBar = {
            StayEaseTopBar(title = "Booking Details", subtitle = "Review guest info & price summary", onBack = onBack)
        },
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
                        Text("Final Payable", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(
                            text = formatInr(priceBreakdown.finalPayable),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    BrandPrimaryButton(
                        text = "Proceed to Pay",
                        onClick = {
                            onUpdateGuest(guestName, guestPhone, guestEmail, adults, children, arrivalTime, specialRequests)
                            onProceedToPayment()
                        },
                        modifier = Modifier
                            .widthIn(min = 172.dp)
                            .testTag("proceed_to_payment_button")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stay Summary Mini-Card
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StayEaseImage(
                        resId = hotel.galleryImages.first(),
                        contentDescription = hotel.name,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(hotel.name, style = MaterialTheme.typography.titleMedium)
                        Text("${room.name} · ${draft.roomsCount} Room(s)", style = MaterialTheme.typography.bodySmall, color = NavyLight)
                        Text("${filterState.checkInDate} → ${filterState.checkOutDate} (${filterState.nights}N)", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                        Text("Meal Plan: ${draft.mealPlan.label}", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                }
            }

            // Guest Information
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Primary Guest Details", style = MaterialTheme.typography.titleLarge)
                        if (children > 0) {
                            Surface(color = NavyContainer, shape = RoundedCornerShape(8.dp)) {
                                Text("Family Booking", style = MaterialTheme.typography.labelSmall, color = NavyDeep, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = guestName,
                        onValueChange = { guestName = it },
                        label = { Text("Full Name (as per Photo ID)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = guestPhone,
                        onValueChange = { guestPhone = it },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = guestEmail,
                        onValueChange = { guestEmail = it },
                        label = { Text("Email for Booking Confirmation") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Adults: $adults", style = MaterialTheme.typography.labelLarge)
                                Row {
                                    IconButton(onClick = { if (adults > 1) adults-- }) { Icon(Icons.Filled.Remove, contentDescription = "Less adults") }
                                    IconButton(onClick = { if (adults < 10) adults++ }) { Icon(Icons.Filled.Add, contentDescription = "More adults") }
                                }
                            }
                        }
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Kids: $children", style = MaterialTheme.typography.labelLarge)
                                Row {
                                    IconButton(onClick = { if (children > 0) children-- }) { Icon(Icons.Filled.Remove, contentDescription = "Less children") }
                                    IconButton(onClick = { if (children < 6) children++ }) { Icon(Icons.Filled.Add, contentDescription = "More children") }
                                }
                            }
                        }
                    }

                    Text("Expected Arrival Time", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        arrivalSlots.forEach { slot ->
                            FilterChip(
                                selected = arrivalTime == slot,
                                onClick = { arrivalTime = slot },
                                label = { Text(slot, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Special Requests & Preferences", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        quickRequests.forEach { req ->
                            val active = specialRequests.contains(req)
                            FilterChip(
                                selected = active,
                                onClick = {
                                    specialRequests = if (active) {
                                        specialRequests.replace(req, "").replace(", ,", ",").trim(' ', ',')
                                    } else {
                                        if (specialRequests.isBlank()) req else "$specialRequests, $req"
                                    }
                                },
                                label = { Text(req, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = specialRequests,
                        onValueChange = { specialRequests = it },
                        label = { Text("Additional Requirements (Optional)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Coupon & Loyalty Points Card
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = OrangeAccent)
                            Column {
                                Text(
                                    text = draft.appliedCoupon?.code ?: "Apply Promo Coupon",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (draft.appliedCoupon != null) "Saved ${formatInr(priceBreakdown.couponDiscount)}!" else "View bank, UPI & first-booking offers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (draft.appliedCoupon != null) EmeraldSuccess else InkSecondary
                                )
                            }
                        }
                        if (draft.appliedCoupon != null) {
                            TextButton(onClick = onRemoveCoupon) { Text("Remove", color = CrimsonError) }
                        } else {
                            FilledTonalButton(
                                onClick = onOpenCoupons,
                                modifier = Modifier.testTag("open_coupons_button")
                            ) {
                                Text("View Offers")
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Redeem Bliss Stays Loyalty Points", style = MaterialTheme.typography.titleSmall)
                            Text("Available: ${userProfile.loyaltyPoints} pts (up to ₹1,000 off)", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Switch(
                            checked = draft.useLoyaltyPoints,
                            onCheckedChange = onToggleLoyalty
                        )
                    }
                }
            }

            // Itemized Price Breakdown
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Price Breakdown", style = MaterialTheme.typography.titleLarge)
                    PriceRow("Room Charges (${filterState.nights}N × ${draft.roomsCount}R)", formatInr(priceBreakdown.roomSubtotal))
                    if (priceBreakdown.mealTotal > 0) {
                        PriceRow("Meal Plan (${draft.mealPlan.label})", formatInr(priceBreakdown.mealTotal))
                    }
                    PriceRow("Taxes & GST (12%)", formatInr(priceBreakdown.taxes))
                    if (priceBreakdown.couponDiscount > 0) {
                        PriceRow("Coupon Discount (${draft.appliedCoupon?.code})", "-${formatInr(priceBreakdown.couponDiscount)}", EmeraldSuccess)
                    }
                    if (priceBreakdown.loyaltyDiscount > 0) {
                        PriceRow("Loyalty Points Redeemed", "-${formatInr(priceBreakdown.loyaltyDiscount)}", EmeraldSuccess)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    PriceRow("Total Payable", formatInr(priceBreakdown.finalPayable), NavyDeep, bold = true)
                }
            }
        }
    }
}

@Composable
fun PriceRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) MaterialTheme.colorScheme.onSurface else InkSecondary
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}
