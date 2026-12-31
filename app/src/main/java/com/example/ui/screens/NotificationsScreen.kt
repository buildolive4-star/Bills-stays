package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.NotificationCategory
import com.example.ui.components.EmptyStateType
import com.example.ui.components.StayEaseEmptyState
import com.example.ui.components.StayEaseTopBar
import com.example.ui.theme.*

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onRestoreSample: () -> Unit,
    onOpenBooking: (String) -> Unit,
    onOpenOffers: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(NotificationCategory.ALL) }
    val filtered = remember(notifications, selectedCategory) {
        if (selectedCategory == NotificationCategory.ALL) notifications
        else notifications.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(
            title = "Notifications",
            subtitle = "${notifications.count { it.isUnread }} unread alerts",
            onBack = onBack,
            actions = {
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onMarkAllRead) { Text("Read All", color = NavyPrimary) }
                    IconButton(onClick = onClearAll) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear all notifications")
                    }
                }
            }
        )

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                StayEaseEmptyState(type = EmptyStateType.NO_NOTIFICATIONS, onAction = onRestoreSample)
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NotificationCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { notif ->
                    ElevatedCard(
                        onClick = {
                            onMarkRead(notif.id)
                            if (notif.linkedBookingId != null) {
                                onOpenBooking(notif.linkedBookingId)
                            } else if (notif.category == NotificationCategory.OFFER || notif.category == NotificationCategory.PROMO) {
                                onOpenOffers()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (notif.isUnread) NavyContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = if (notif.isUnread) OrangeContainer else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (notif.category) {
                                            NotificationCategory.BOOKING -> Icons.Filled.Hotel
                                            NotificationCategory.PAYMENT -> Icons.Filled.Payments
                                            NotificationCategory.OFFER, NotificationCategory.PROMO -> Icons.Filled.LocalOffer
                                            NotificationCategory.CANCELLATION -> Icons.Filled.Cancel
                                            else -> Icons.Filled.NotificationsActive
                                        },
                                        contentDescription = null,
                                        tint = if (notif.isUnread) OrangeAccent else NavyPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(notif.category.label, style = MaterialTheme.typography.labelSmall, color = OrangeAccent)
                                    Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                }
                                Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            if (notif.isUnread) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(OrangeAccent)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
