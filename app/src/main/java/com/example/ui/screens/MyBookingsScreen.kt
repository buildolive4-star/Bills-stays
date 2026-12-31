package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MyBookingsScreen(
    bookings: List<BookingRecord>,
    onExploreHotels: () -> Unit,
    onViewBookingDetails: (String) -> Unit,
    onCancelBooking: (String) -> Unit,
    onWriteReview: (hotelId: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = BookingStatus.entries
    val filtered = remember(bookings, selectedTab) {
        bookings.filter { it.status == tabs[selectedTab] }
    }
    var pendingCancelId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        StayEaseTopBar(title = "My Bookings", subtitle = "Manage upcoming & past stays")

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = OrangeAccent
        ) {
            tabs.forEachIndexed { index, status ->
                val count = bookings.count { it.status == status }
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text("${status.label} ($count)") },
                    modifier = Modifier.testTag("bookings_tab_${status.name}")
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                StayEaseEmptyState(type = EmptyStateType.NO_BOOKINGS, onAction = onExploreHotels)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered, key = { it.bookingId }) { booking ->
                    BookingCard(
                        booking = booking,
                        onViewDetails = { onViewBookingDetails(booking.bookingId) },
                        onCancel = { pendingCancelId = booking.bookingId },
                        onWriteReview = { onWriteReview(booking.hotelId) }
                    )
                }
            }
        }
    }

    if (pendingCancelId != null) {
        AlertDialog(
            onDismissRequest = { pendingCancelId = null },
            title = { Text("Cancel Booking?") },
            text = { Text("Are you sure you want to cancel reservation #$pendingCancelId? Eligible refunds are processed automatically.") },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(pendingCancelId!!)
                        pendingCancelId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = PureWhite)
                ) {
                    Text("Confirm Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelId = null }) {
                    Text("Keep Booking")
                }
            }
        )
    }
}

@Composable
private fun BookingCard(
    booking: BookingRecord,
    onViewDetails: () -> Unit,
    onCancel: () -> Unit,
    onWriteReview: () -> Unit
) {
    val (statusBg, statusFg) = when (booking.status) {
        BookingStatus.UPCOMING -> EmeraldSoft to EmeraldSuccess
        BookingStatus.COMPLETED -> NavyContainer to NavyDeep
        BookingStatus.CANCELLED -> CrimsonSoft to CrimsonError
    }

    ElevatedCard(
        onClick = onViewDetails,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.bookingId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ID: ${booking.bookingId}", style = MaterialTheme.typography.labelLarge, color = NavyLight)
                Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = booking.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StayEaseImage(
                    resId = booking.hotelImage,
                    contentDescription = booking.hotelName,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(booking.hotelName, style = MaterialTheme.typography.titleMedium)
                    Text("${booking.checkInDate} → ${booking.checkOutDate}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    Text("${booking.roomName} · ${booking.roomsCount} Room(s)", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(formatInr(booking.finalPaid), style = MaterialTheme.typography.titleMedium, color = NavyDeep, fontWeight = FontWeight.Bold)
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp)) {
                            Text(booking.paymentStatus, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("View Details")
                }
                if (booking.status == BookingStatus.UPCOMING) {
                    OutlinedButton(
                        onClick = onCancel,
                        border = BorderStroke(1.dp, CrimsonError),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                } else if (booking.status == BookingStatus.COMPLETED) {
                    Button(
                        onClick = onWriteReview,
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Rate Stay")
                    }
                }
            }
        }
    }
}

@Composable
fun BookedDetailsScreen(
    booking: BookingRecord,
    onBack: () -> Unit,
    onNavigateToHotelMap: (String) -> Unit,
    onContactSupport: () -> Unit,
    onCancelBooking: (String) -> Unit,
    onModifyBooking: (String, String, String, Int, String) -> Unit
) {
    var showInvoice by remember { mutableStateOf(false) }
    var showModifyDialog by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(
            title = "Booking Details",
            subtitle = "Reservation #${booking.bookingId}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column {
                    StayEaseImage(
                        resId = booking.hotelImage,
                        contentDescription = booking.hotelName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    )
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(booking.hotelName, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            Surface(color = NavyContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(booking.status.label, style = MaterialTheme.typography.labelSmall, color = NavyDeep, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text(booking.hotelAddress, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        Text("Check-in: ${booking.checkInDate} · Check-out: ${booking.checkOutDate}", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                        Text("${booking.roomName} · ${booking.mealPlan.label} · ${booking.roomsCount} Room(s)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Guest Information", style = MaterialTheme.typography.titleMedium)
                    PriceRow("Primary Guest", booking.guestName)
                    PriceRow("Phone", booking.guestPhone)
                    PriceRow("Email", booking.guestEmail)
                    PriceRow("Guests", "${booking.adults} Adults, ${booking.children} Children")
                    PriceRow("Arrival Time", booking.arrivalTime)
                    PriceRow("Special Requests", booking.specialRequests)
                }
            }

            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Payment Details", style = MaterialTheme.typography.titleMedium)
                    PriceRow("Room Charges", formatInr(booking.roomSubtotal))
                    if (booking.mealTotal > 0) PriceRow("Meal Plan", formatInr(booking.mealTotal))
                    PriceRow("Taxes & GST", formatInr(booking.taxes))
                    if (booking.discountAmount > 0) PriceRow("Coupon Discount", "-${formatInr(booking.discountAmount)}", EmeraldSuccess)
                    if (booking.loyaltyUsed > 0) PriceRow("Loyalty Points", "-${formatInr(booking.loyaltyUsed)}", EmeraldSuccess)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    PriceRow("Total (${booking.paymentMethod})", formatInr(booking.finalPaid), NavyDeep, bold = true)
                    PriceRow("Payment Status", booking.paymentStatus, EmeraldSuccess)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showInvoice = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Invoice")
                }
                OutlinedButton(
                    onClick = { onNavigateToHotelMap(booking.hotelId) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Navigate")
                }
            }

            if (booking.status == BookingStatus.UPCOMING) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandPrimaryButton(
                        text = "Modify Booking",
                        icon = Icons.Filled.EditCalendar,
                        onClick = { showModifyDialog = true },
                        containerColor = NavyDeep,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { showCancelConfirm = true },
                        border = BorderStroke(1.dp, CrimsonError),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                    ) {
                        Text("Cancel Booking")
                    }
                }
            }

            OutlinedButton(
                onClick = onContactSupport,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.SupportAgent, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Contact 24/7 Bliss Stays Support")
            }
        }
    }

    if (showInvoice) {
        InvoicePreviewDialog(booking = booking, onDismiss = { showInvoice = false })
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text("Cancel Reservation?") },
            text = { Text("Refund of ${formatInr(booking.finalPaid)} will be initiated to ${booking.paymentMethod}.") },
            confirmButton = {
                Button(
                    onClick = { onCancelBooking(booking.bookingId); showCancelConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = PureWhite)
                ) {
                    Text("Cancel Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) { Text("Keep Stay") }
            }
        )
    }

    if (showModifyDialog) {
        var modIn by remember { mutableStateOf(booking.checkInDate) }
        var modOut by remember { mutableStateOf(booking.checkOutDate) }
        var modAdults by remember { mutableIntStateOf(booking.adults) }
        var modReq by remember { mutableStateOf(booking.specialRequests) }

        AlertDialog(
            onDismissRequest = { showModifyDialog = false },
            title = { Text("Modify Booking") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = modIn, onValueChange = { modIn = it }, label = { Text("Check-in Date") }, singleLine = true)
                    OutlinedTextField(value = modOut, onValueChange = { modOut = it }, label = { Text("Check-out Date") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Adults: $modAdults")
                        Row {
                            IconButton(onClick = { if (modAdults > 1) modAdults-- }) { Icon(Icons.Filled.Remove, contentDescription = null) }
                            IconButton(onClick = { if (modAdults < 8) modAdults++ }) { Icon(Icons.Filled.Add, contentDescription = null) }
                        }
                    }
                    OutlinedTextField(value = modReq, onValueChange = { modReq = it }, label = { Text("Special Requests") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onModifyBooking(booking.bookingId, modIn, modOut, modAdults, modReq)
                        showModifyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = PureWhite)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showModifyDialog = false }) { Text("Cancel") }
            }
        )
    }
}
