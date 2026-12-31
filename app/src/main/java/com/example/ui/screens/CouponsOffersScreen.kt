package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CouponOffer
import com.example.data.SampleCatalog
import com.example.ui.components.StayEaseTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun CouponsOffersScreen(
    appliedCoupon: CouponOffer?,
    currentSubtotal: Int,
    onBack: () -> Unit,
    onApplyCoupon: (CouponOffer) -> Unit,
    onApplyManualCode: (String) -> String?
) {
    var promoInput by remember { mutableStateOf("") }
    var feedbackError by remember { mutableStateOf<String?>(null) }
    var expandedTermsCode by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Coupons & Offers", subtitle = "Save extra on your Bliss Stays booking", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Have a Promo Code?", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = promoInput,
                                onValueChange = { promoInput = it.uppercase(); feedbackError = null },
                                placeholder = { Text("Enter code e.g. STAYFIRST") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("coupon_code_input")
                            )
                            Button(
                                onClick = {
                                    val err = onApplyManualCode(promoInput)
                                    if (err == null) onBack() else feedbackError = err
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = PureWhite),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 52.dp)
                            ) {
                                Text("Apply")
                            }
                        }
                        if (feedbackError != null) {
                            Text(feedbackError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                        }
                    }
                }
            }

            item {
                Text("Available Promotional Offers", style = MaterialTheme.typography.titleLarge)
            }

            items(SampleCatalog.coupons, key = { it.code }) { coupon ->
                val isApplied = appliedCoupon?.code == coupon.code
                val eligible = currentSubtotal >= coupon.minBookingAmount
                val isExpanded = expandedTermsCode == coupon.code

                OutlinedCard(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, if (isApplied) OrangeAccent else MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (isApplied) OrangeContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = NavyDeep, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(14.dp))
                                    Text(coupon.code, style = MaterialTheme.typography.labelLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(color = NavyContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(coupon.categoryLabel, style = MaterialTheme.typography.labelSmall, color = NavyDeep, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }

                        Text(coupon.title, style = MaterialTheme.typography.titleMedium)
                        Text(coupon.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Save ${coupon.discountPercent}% (Up to ${formatInr(coupon.maxDiscount)})", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                                Text("${coupon.validity} · Min ${formatInr(coupon.minBookingAmount)}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                            if (isApplied) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    Text("Applied", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (eligible) {
                                            onApplyCoupon(coupon)
                                            onBack()
                                        } else {
                                            feedbackError = "Add ${formatInr(coupon.minBookingAmount - currentSubtotal)} more to unlock ${coupon.code}"
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (eligible) OrangeAccent else InkMuted,
                                        contentColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("apply_coupon_${coupon.code}")
                                ) {
                                    Text("Apply")
                                }
                            }
                        }

                        TextButton(
                            onClick = { expandedTermsCode = if (isExpanded) null else coupon.code },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(if (isExpanded) "Hide Terms & Conditions" else "View Terms & Conditions", style = MaterialTheme.typography.labelSmall, color = NavyLight)
                        }
                        if (isExpanded) {
                            Text(coupon.terms, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                }
            }
        }
    }
}
