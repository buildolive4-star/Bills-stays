package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

enum class EmptyStateType(
    val title: String,
    val subtitle: String,
    val buttonLabel: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    NO_BOOKINGS(
        title = "No Stays Booked Yet",
        subtitle = "Your upcoming trips, past getaways, and instant invoices will appear right here.",
        buttonLabel = "Explore Hotels",
        icon = Icons.Filled.Luggage,
        accentColor = OrangeAccent
    ),
    NO_WISHLIST(
        title = "Your Wishlist is Empty",
        subtitle = "Tap the heart icon on any hotel or villa to save your dream stays for later.",
        buttonLabel = "Discover Stays",
        icon = Icons.Filled.Favorite,
        accentColor = CrimsonError
    ),
    NO_NOTIFICATIONS(
        title = "All Caught Up!",
        subtitle = "Booking confirmations, flash hotel deals, and check-in alerts will land here.",
        buttonLabel = "Restore Sample Alerts",
        icon = Icons.Filled.NotificationsNone,
        accentColor = NavyLight
    ),
    NO_SEARCH_RESULTS(
        title = "No Hotels Match Filters",
        subtitle = "Try broadening your price range, clearing amenities, or searching another neighborhood.",
        buttonLabel = "Reset All Filters",
        icon = Icons.Filled.SearchOff,
        accentColor = OrangeAccent
    ),
    NO_INTERNET(
        title = "No Internet Connection",
        subtitle = "Please check your Wi-Fi or mobile data. Offline mode is simulated in Settings.",
        buttonLabel = "Retry Connection",
        icon = Icons.Filled.WifiOff,
        accentColor = NavyDeep
    )
}

@Composable
fun StayEaseEmptyState(
    type: EmptyStateType,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = type.accentColor.copy(alpha = 0.09f),
                    radius = size.minDimension * 0.45f
                )
                drawCircle(
                    color = NavyContainer.copy(alpha = 0.5f),
                    radius = size.minDimension * 0.33f
                )
                drawRoundRect(
                    color = type.accentColor.copy(alpha = 0.16f),
                    topLeft = Offset(size.width * 0.18f, size.height * 0.14f),
                    size = Size(18f, 18f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(
                    color = OrangeAccent.copy(alpha = 0.25f),
                    radius = 10f,
                    center = Offset(size.width * 0.82f, size.height * 0.26f)
                )
            }
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = type.icon,
                        contentDescription = type.title,
                        tint = type.accentColor,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = type.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = type.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        BrandPrimaryButton(
            text = type.buttonLabel,
            onClick = onAction
        )
    }
}
