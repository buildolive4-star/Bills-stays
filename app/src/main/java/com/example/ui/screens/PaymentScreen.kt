package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PaymentMethod
import com.example.ui.BookingDraft
import com.example.ui.PaymentUiState
import com.example.ui.StayEaseViewModel
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.StayEaseTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun PaymentScreen(
    draft: BookingDraft,
    priceBreakdown: StayEaseViewModel.PriceBreakdown,
    paymentState: PaymentUiState,
    simulateFailure: Boolean,
    onBack: () -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit,
    onToggleSimulateFailure: (Boolean) -> Unit,
    onPayNow: () -> Unit,
    onResetPaymentState: () -> Unit,
    onPaymentSuccess: (bookingId: String) -> Unit
) {
    var upiId by remember { mutableStateOf("aarav@okicici") }
    var cardNumber by remember { mutableStateOf("4532 •••• •••• 8891") }
    var cardExpiry by remember { mutableStateOf("08/29") }
    var cardCvv by remember { mutableStateOf("418") }
    var selectedBank by remember { mutableStateOf("HDFC Bank") }

    LaunchedEffect(paymentState) {
        if (paymentState is PaymentUiState.Success) {
            onPaymentSuccess(paymentState.bookingId)
        }
    }

    Scaffold(
        topBar = {
            StayEaseTopBar(title = "Secure Payment", subtitle = "Choose your preferred payment mode", onBack = onBack)
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp, shadowElevation = 12.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("256-bit SSL Encrypted · PCI-DSS Compliant", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                    BrandPrimaryButton(
                        text = if (paymentState is PaymentUiState.Processing) "Processing Payment..." else "Pay Now · ${formatInr(priceBreakdown.finalPayable)}",
                        enabled = paymentState !is PaymentUiState.Processing,
                        onClick = onPayNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pay_now_button")
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Amount Summary Card
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Payment Summary", style = MaterialTheme.typography.titleMedium)
                        PriceRow("Room & Meal Charges", formatInr(priceBreakdown.roomSubtotal + priceBreakdown.mealTotal))
                        PriceRow("Taxes & GST", formatInr(priceBreakdown.taxes))
                        if (priceBreakdown.couponDiscount + priceBreakdown.loyaltyDiscount > 0) {
                            PriceRow(
                                "Total Savings",
                                "-${formatInr(priceBreakdown.couponDiscount + priceBreakdown.loyaltyDiscount)}",
                                EmeraldSuccess
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        PriceRow("Amount to Pay", formatInr(priceBreakdown.finalPayable), NavyDeep, bold = true)
                    }
                }
            }

            // Failure Feedback Banner if simulated failure occurred
            if (paymentState is PaymentUiState.Failed) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CrimsonSoft),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CrimsonError)
                                Text("Payment Failed", style = MaterialTheme.typography.titleMedium, color = CrimsonError)
                            }
                            Text(paymentState.reason, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onToggleSimulateFailure(false)
                                        onResetPaymentState()
                                        onPayNow()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = PureWhite)
                                ) {
                                    Text("Retry Payment")
                                }
                                TextButton(onClick = onResetPaymentState) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }
            }

            // Prototype Simulation Mode Switch
            item {
                Surface(
                    color = NavyContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Prototype Failure Simulation", style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                            Text("Toggle ON to preview gateway error & retry UI", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Switch(
                            checked = simulateFailure,
                            onCheckedChange = onToggleSimulateFailure,
                            modifier = Modifier.testTag("simulate_failure_switch")
                        )
                    }
                }
            }

            item {
                Text("Select Payment Method", style = MaterialTheme.typography.titleLarge)
            }

            items(PaymentMethod.entries) { method ->
                val selected = draft.selectedPaymentMethod == method
                OutlinedCard(
                    onClick = { onSelectMethod(method) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (selected) OrangeAccent else MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (selected) OrangeContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_method_${method.name}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(color = NavyContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when (method.group) {
                                                "UPI" -> Icons.Filled.QrCode2
                                                "Cards" -> Icons.Filled.CreditCard
                                                "Banking" -> Icons.Filled.AccountBalance
                                                else -> Icons.Filled.AccountBalanceWallet
                                            },
                                            contentDescription = null,
                                            tint = NavyDeep
                                        )
                                    }
                                }
                                Column {
                                    Text(method.label, style = MaterialTheme.typography.titleMedium)
                                    Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                            }
                            RadioButton(selected = selected, onClick = { onSelectMethod(method) })
                        }

                        if (selected && method == PaymentMethod.UPI) {
                            OutlinedTextField(
                                value = upiId,
                                onValueChange = { upiId = it },
                                label = { Text("Enter UPI ID") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (selected && (method == PaymentMethod.DEBIT_CARD || method == PaymentMethod.CREDIT_CARD)) {
                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { cardNumber = it },
                                label = { Text("Card Number") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = cardExpiry,
                                    onValueChange = { cardExpiry = it },
                                    label = { Text("MM/YY") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = cardCvv,
                                    onValueChange = { if (it.length <= 4) cardCvv = it },
                                    label = { Text("CVV") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else if (selected && method == PaymentMethod.NET_BANKING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("HDFC Bank", "ICICI", "SBI", "Axis").forEach { bank ->
                                    FilterChip(
                                        selected = selectedBank == bank,
                                        onClick = { selectedBank = bank },
                                        label = { Text(bank) }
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
