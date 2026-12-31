package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.UserProfile
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.StayEaseTopBar
import com.example.ui.theme.*

private val avatarColors = listOf(OrangeAccent, NavyLight, EmeraldSuccess, Color(0xFF7C3AED))

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    bookingsCount: Int,
    wishlistCount: Int,
    onEditProfile: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenSavedPayments: () -> Unit,
    onOpenMyReviews: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Branded Profile Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyDeep, NavyPrimary)))
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProfileAvatarView(userProfile = userProfile, sizeDp = 70)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(userProfile.fullName, style = MaterialTheme.typography.headlineSmall, color = PureWhite)
                        Text(userProfile.phone, style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.85f))
                        Text(userProfile.email, style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.78f))
                    }
                    IconButton(
                        onClick = onEditProfile,
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = OrangeAccent)
                    }
                }

                Surface(
                    onClick = onOpenRewards,
                    color = PureWhite.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = OrangeAccent)
                            Column {
                                Text(userProfile.tierName, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text("${userProfile.loyaltyPoints} Loyalty Points · Tap for Rewards", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.8f))
                            }
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = PureWhite)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileMenuRow(Icons.Filled.Person, "Edit Profile", "Photo, name, email & mobile", onEditProfile)
            ProfileMenuRow(Icons.Filled.Luggage, "My Bookings", "$bookingsCount total reservations", onOpenBookings)
            ProfileMenuRow(Icons.Filled.Favorite, "My Wishlist", "$wishlistCount saved stays", onOpenWishlist)
            ProfileMenuRow(Icons.Filled.CreditCard, "Saved Payments", "UPI IDs, cards & Bliss Stays Wallet", onOpenSavedPayments)
            ProfileMenuRow(Icons.Filled.RateReview, "My Reviews", "View & share hotel experiences", onOpenMyReviews)
            ProfileMenuRow(Icons.Filled.CardGiftcard, "Offers, Referral & Rewards", "Code ${userProfile.referralCode} · Earn ₹500", onOpenRewards)
            ProfileMenuRow(Icons.Filled.CompareArrows, "Compare Hotels", "Side-by-side price & amenities", onOpenCompare)
            ProfileMenuRow(Icons.Filled.SupportAgent, "Help & Customer Support", "FAQs, Live Chat, Call & Tickets", onOpenSupport)
            ProfileMenuRow(Icons.Filled.Settings, "Settings", "Language, privacy, offline test & more", onOpenSettings)

            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                border = BorderStroke(1.dp, CrimsonError),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("profile_logout_button")
            ) {
                Icon(Icons.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Logout")
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout of Bliss Stays?") },
            text = { Text("You can sign back in anytime with your mobile OTP, email, or Google account.") },
            confirmButton = {
                Button(
                    onClick = { showLogoutDialog = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = PureWhite)
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Stay Signed In") }
            }
        )
    }
}

@Composable
fun ProfileAvatarView(userProfile: UserProfile, sizeDp: Int) {
    val bg = avatarColors[userProfile.avatarIndex % avatarColors.size]
    if (!userProfile.customPhotoUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(userProfile.customPhotoUri),
            contentDescription = "Profile photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
    } else {
        Surface(
            color = bg,
            shape = CircleShape,
            modifier = Modifier.size(sizeDp.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = userProfile.fullName.firstOrNull()?.uppercase() ?: "A",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = NavyContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(20.dp))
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

@Composable
fun EditProfileScreen(
    userProfile: UserProfile,
    onBack: () -> Unit,
    onSave: (fullName: String, email: String, phone: String, avatarIndex: Int, photoUri: String?) -> Unit
) {
    var name by remember { mutableStateOf(userProfile.fullName) }
    var email by remember { mutableStateOf(userProfile.email) }
    var phone by remember { mutableStateOf(userProfile.phone) }
    var avatarIndex by remember { mutableIntStateOf(userProfile.avatarIndex) }
    var photoUri by remember { mutableStateOf(userProfile.customPhotoUri) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Edit Profile", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileAvatarView(
                userProfile = userProfile.copy(fullName = name, avatarIndex = avatarIndex, customPhotoUri = photoUri),
                sizeDp = 96
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Photo")
                }
                if (photoUri != null) {
                    TextButton(onClick = { photoUri = null }) { Text("Use Monogram") }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                avatarColors.forEachIndexed { idx, color ->
                    Surface(
                        onClick = { avatarIndex = idx; photoUri = null },
                        shape = CircleShape,
                        color = color,
                        border = if (avatarIndex == idx && photoUri == null) BorderStroke(3.dp, NavyDeep) else null,
                        modifier = Modifier.size(48.dp)
                    ) {}
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            BrandPrimaryButton(
                text = "Save Changes",
                onClick = {
                    onSave(name, email, phone, avatarIndex, photoUri)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SettingsScreen(
    language: String,
    pushEnabled: Boolean,
    promoEnabled: Boolean,
    locationPrivacy: Boolean,
    offlineSimulated: Boolean,
    onBack: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onPushChange: (Boolean) -> Unit,
    onPromoChange: (Boolean) -> Unit,
    onLocationPrivacyChange: (Boolean) -> Unit,
    onOfflineChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    var showLangDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Settings", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Preferences", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLangDialog = true }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Language Selection", style = MaterialTheme.typography.titleSmall)
                            Text(language, style = MaterialTheme.typography.bodySmall, color = OrangeAccent)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null)
                    }
                    HorizontalDivider()
                    SettingSwitchRow("Booking & Check-in Alerts", "Receive push updates for upcoming stays", pushEnabled, onPushChange)
                    SettingSwitchRow("Promotional Offers", "Flash deals, weekend discounts & coupons", promoEnabled, onPromoChange)
                    SettingSwitchRow("Location Privacy", "Only share GPS location while searching", locationPrivacy, onLocationPrivacyChange)
                    HorizontalDivider()
                    SettingSwitchRow(
                        "Simulate Offline Mode",
                        "Toggle ON to preview the No Internet empty state",
                        offlineSimulated,
                        onOfflineChange
                    )
                }
            }

            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Security & Legal", style = MaterialTheme.typography.titleMedium)
                    SettingNavItem("Change Password") { showPasswordDialog = true }
                    SettingNavItem("Terms & Conditions") { infoDialogTitle = "Terms & Conditions" }
                    SettingNavItem("Privacy Policy") { infoDialogTitle = "Privacy Policy" }
                    SettingNavItem("About Bliss Stays (v1.0)") { infoDialogTitle = "About Bliss Stays" }
                }
            }

            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, CrimsonError),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) {
                Text("Logout")
            }
        }
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = { showLangDialog = false },
            title = { Text("Select App Language") },
            text = {
                Column {
                    listOf("English", "हिन्दी (Hindi)", "मराठी (Marathi)", "தமிழ் (Tamil)").forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLanguageChange(lang); showLangDialog = false }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = language == lang, onClick = { onLanguageChange(lang); showLangDialog = false })
                            Text(lang, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLangDialog = false }) { Text("Close") } }
        )
    }

    if (showPasswordDialog) {
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var updated by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (updated) {
                        Text("Password updated successfully!", color = EmeraldSuccess)
                    } else {
                        OutlinedTextField(value = oldPass, onValueChange = { oldPass = it }, label = { Text("Current Password") }, singleLine = true)
                        OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("New Password") }, singleLine = true)
                    }
                }
            },
            confirmButton = {
                if (updated) {
                    TextButton(onClick = { showPasswordDialog = false }) { Text("Done") }
                } else {
                    Button(onClick = { updated = true }) { Text("Update") }
                }
            }
        )
    }

    if (infoDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(infoDialogTitle!!) },
            text = {
                Text(
                    when (infoDialogTitle) {
                        "Privacy Policy" -> "Bliss Stays encrypts guest IDs and payment tokens with 256-bit SSL and never shares personal contact details without booking consent."
                        "Terms & Conditions" -> "Bookings are governed by the property's check-in rules, local ID verification standards, and displayed cancellation timelines."
                        else -> "Bliss Stays v1.0 · Premium Hotel Discovery & Booking User Panel Prototype crafted with Deep Blue, Crisp White & Orange aesthetics."
                    }
                )
            },
            confirmButton = { TextButton(onClick = { infoDialogTitle = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingNavItem(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = InkMuted)
    }
}
