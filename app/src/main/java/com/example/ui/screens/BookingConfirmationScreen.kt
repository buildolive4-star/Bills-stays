package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BookingRecord
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.StayEaseImage
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun BookingConfirmationScreen(
    booking: BookingRecord,
    onViewBooking: (String) -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    val checkScale = remember { Animatable(0.3f) }
    var showInvoiceDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        checkScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = CircleShape,
            color = EmeraldSoft,
            modifier = Modifier
                .size(96.dp)
                .scale(checkScale.value)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Booking Confirmed",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(60.dp)
                )
            }
        }

        Text(
            text = "Booking Confirmed!",
            style = MaterialTheme.typography.headlineLarge,
            color = NavyDeep,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Your stay is locked in. Confirmation & invoice have been sent to ${booking.guestEmail}.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )

        Surface(
            color = OrangeContainer,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Booking ID: ${booking.bookingId}",
                style = MaterialTheme.typography.titleMedium,
                color = OrangeDeep,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                StayEaseImage(
                    resId = booking.hotelImage,
                    contentDescription = booking.hotelName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                )
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(booking.hotelName, style = MaterialTheme.typography.titleLarge)
                    Text(booking.hotelAddress, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PriceRow("Guest", booking.guestName)
                    PriceRow("Check-in", booking.checkInDate)
                    PriceRow("Check-out", booking.checkOutDate)
                    PriceRow("Room", "${booking.roomName} (${booking.roomsCount}R)")
                    PriceRow("Meal Plan", booking.mealPlan.label)
                    PriceRow("Paid via ${booking.paymentMethod}", formatInr(booking.finalPaid), EmeraldSuccess, bold = true)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { showInvoiceDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
            ) {
                Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Download Invoice")
            }
            OutlinedButton(
                onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${booking.contactPhone}"))
                    context.startActivity(dialIntent)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
            ) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Contact Hotel")
            }
        }

        BrandPrimaryButton(
            text = "View Booking Details",
            onClick = { onViewBooking(booking.bookingId) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("confirmation_view_booking")
        )

        TextButton(onClick = onBackHome) {
            Text("Back to Home", color = NavyPrimary, fontWeight = FontWeight.SemiBold)
        }
    }

    if (showInvoiceDialog) {
        InvoicePreviewDialog(booking = booking, onDismiss = { showInvoiceDialog = false })
    }
}

@Composable
fun InvoicePreviewDialog(
    booking: BookingRecord,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Receipt, contentDescription = null, tint = OrangeAccent)
                Text("Bliss Stays GST Invoice")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Invoice #: INV-${booking.bookingId}", style = MaterialTheme.typography.titleSmall)
                Text("Hotel: ${booking.hotelName}", style = MaterialTheme.typography.bodySmall)
                Text("Guest: ${booking.guestName} (${booking.guestPhone})", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                PriceRow("Room Subtotal", formatInr(booking.roomSubtotal))
                if (booking.mealTotal > 0) PriceRow("Meals", formatInr(booking.mealTotal))
                PriceRow("GST (12%)", formatInr(booking.taxes))
                if (booking.discountAmount > 0) PriceRow("Coupon (${booking.couponCode})", "-${formatInr(booking.discountAmount)}", EmeraldSuccess)
                if (booking.loyaltyUsed > 0) PriceRow("Loyalty Points", "-${formatInr(booking.loyaltyUsed)}", EmeraldSuccess)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                PriceRow("Total Paid (${booking.paymentStatus})", formatInr(booking.finalPaid), NavyDeep, bold = true)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Saved to Downloads", color = EmeraldSuccess)
            }
        }
    )
}
