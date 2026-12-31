package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Hotel
import com.example.data.UserProfile
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.RatingPill
import com.example.ui.components.StayEaseImage
import com.example.ui.components.StayEaseTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun CompareHotelsScreen(
    comparedHotels: List<Hotel>,
    onBack: () -> Unit,
    onRemoveCompare: (String) -> Unit,
    onOpenHotelDetails: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(
            title = "Compare Hotels",
            subtitle = "${comparedHotels.size} selected (up to 3)",
            onBack = onBack
        )

        if (comparedHotels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Tap 'Compare' on any hotel listing to compare price, ratings, and amenities side-by-side.", style = MaterialTheme.typography.bodyLarge, color = InkSecondary)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                comparedHotels.forEach { hotel ->
                    ElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.width(230.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box {
                                StayEaseImage(
                                    resId = hotel.galleryImages.first(),
                                    contentDescription = hotel.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(125.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                IconButton(
                                    onClick = { onRemoveCompare(hotel.id) },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove from compare", tint = PureWhite)
                                }
                            }
                            Text(hotel.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${hotel.area}, ${hotel.city}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            HorizontalDivider()
                            CompareMetric("Price / Night", formatInr(hotel.startingPrice))
                            CompareMetric("Guest Rating", "${hotel.guestRating} ★ (${hotel.reviewCount})")
                            CompareMetric("Category", hotel.category.label)
                            CompareMetric("Distance", hotel.distanceFromCenter)
                            CompareMetric("Free Wi-Fi", if (hotel.hasFreeWifi) "Yes" else "No")
                            CompareMetric("Swimming Pool", if (hotel.hasPool) "Yes" else "No")
                            CompareMetric("Breakfast", if (hotel.hasBreakfast) "Included" else "Paid Extra")
                            CompareMetric("Couple Friendly", if (hotel.isCoupleFriendly) "Yes" else "No")
                            CompareMetric("Cancellation", if (hotel.hasFreeCancellation) "Free Cancel" else "Partial")
                            BrandPrimaryButton(
                                text = "View Stay",
                                onClick = { onOpenHotelDetails(hotel.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        Text(value, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
    }
}

@Composable
fun RewardsScreen(
    userProfile: UserProfile,
    onBack: () -> Unit,
    onOpenOffers: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Rewards & Referrals", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = NavyDeep,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(userProfile.tierName.uppercase(), style = MaterialTheme.typography.labelMedium, color = OrangeAccent)
                        Text("${userProfile.loyaltyPoints} Points", style = MaterialTheme.typography.displaySmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        Text("Worth up to ${formatInr(userProfile.loyaltyPoints / 2)} in instant hotel discounts.", style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.85f))
                    }
                }
            }

            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Refer & Earn ₹500", style = MaterialTheme.typography.titleLarge)
                        Text("Share your referral code with friends. They get 30% OFF their first stay, and you earn 500 Bliss Stays Points!", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        Surface(
                            color = OrangeContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(userProfile.referralCode, style = MaterialTheme.typography.titleLarge, color = OrangeDeep, fontWeight = FontWeight.Bold)
                                TextButton(onClick = {
                                    clipboard.setText(AnnotatedString(userProfile.referralCode))
                                    copied = true
                                }) {
                                    Text(if (copied) "Copied!" else "Copy Code", color = OrangeAccent)
                                }
                            }
                        }
                        BrandPrimaryButton(
                            text = "Invite Friends",
                            icon = Icons.Filled.Share,
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Join Bliss Stays with my code ${userProfile.referralCode} for 30% OFF your first hotel booking!")
                                }
                                context.startActivity(Intent.createChooser(intent, "Invite via"))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenOffers,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) {
                    Text("Browse Active Coupon Codes")
                }
            }
        }
    }
}

@Composable
fun SavedPaymentsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Saved Payments", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = OrangeAccent)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bliss Stays Wallet", style = MaterialTheme.typography.titleMedium)
                            Text("Available Balance: ₹4,250", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                        }
                    }
                }
            }
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.QrCode2, contentDescription = null, tint = NavyDeep)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Google Pay / UPI", style = MaterialTheme.typography.titleMedium)
                            Text("aarav@okicici · Primary UPI", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                }
            }
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.CreditCard, contentDescription = null, tint = NavyDeep)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("HDFC Regalia Credit Card", style = MaterialTheme.typography.titleMedium)
                            Text("•••• •••• •••• 8891 · Exp 08/29", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyReviewsScreen(
    hotels: List<Hotel>,
    onBack: () -> Unit,
    onOpenHotelReviews: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "My Reviews", subtitle = "Tap any property to rate or read reviews", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(hotels, key = { it.id }) { hotel ->
                val firstRev = hotel.reviews.firstOrNull()
                ElevatedCard(
                    onClick = { onOpenHotelReviews(hotel.id) },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(hotel.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            RatingPill(rating = hotel.guestRating)
                        }
                        if (firstRev != null) {
                            Text("\"${firstRev.comment}\"", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        Text("Tap to write or view all ${hotel.reviewCount} reviews →", style = MaterialTheme.typography.labelMedium, color = OrangeAccent)
                    }
                }
            }
        }
    }
}
