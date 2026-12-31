package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ChatMessage
import com.example.data.Hotel
import com.example.data.SampleCatalog
import com.example.data.SupportTicket
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.RatingPill
import com.example.ui.components.StayEaseTopBar
import com.example.ui.theme.*

@Composable
fun ReviewsScreen(
    hotel: Hotel,
    onBack: () -> Unit,
    onSubmitReview: (rating: Float, comment: String, stayType: String, photoTag: String?) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var stayType by remember { mutableStateOf("Couple Stay") }
    var commentText by remember { mutableStateOf("") }
    var attachedPhotoName by remember { mutableStateOf<String?>(null) }
    var submittedBanner by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            attachedPhotoName = "Experience Photo Attached"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(
            title = "Reviews & Ratings",
            subtitle = "${hotel.name} · ${hotel.guestRating}★ (${hotel.reviewCount})",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Rate Your Stay", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                IconButton(onClick = { selectedStars = star }) {
                                    Icon(
                                        imageVector = if (star <= selectedStars) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = "$star stars",
                                        tint = AmberStar,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Couple Stay", "Family Trip", "Business").forEach { type ->
                                FilterChip(
                                    selected = stayType == type,
                                    onClick = { stayType = type },
                                    label = { Text(type) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            label = { Text("Share your hotel experience...") },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(attachedPhotoName ?: "Add Photo")
                            }
                            BrandPrimaryButton(
                                text = "Submit Review",
                                enabled = commentText.isNotBlank(),
                                onClick = {
                                    onSubmitReview(selectedStars.toFloat(), commentText, stayType, attachedPhotoName)
                                    commentText = ""
                                    attachedPhotoName = null
                                    submittedBanner = true
                                }
                            )
                        }
                        if (submittedBanner) {
                            Text("Thank you! Your review is now live.", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                        }
                    }
                }
            }

            item {
                Text("Verified Guest Reviews", style = MaterialTheme.typography.titleLarge)
            }

            items(hotel.reviews, key = { it.id }) { rev ->
                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(rev.authorName, style = MaterialTheme.typography.titleSmall)
                                Text("${rev.stayType} · ${rev.date}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                            RatingPill(rating = rev.rating)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        if (rev.photoLabel != null) {
                            Surface(color = NavyContainer, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Image, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(14.dp))
                                    Text(rev.photoLabel, style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportScreen(
    tickets: List<SupportTicket>,
    chatMessages: List<ChatMessage>,
    onBack: () -> Unit,
    onSendChat: (String) -> Unit,
    onRaiseTicket: (subject: String, category: String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Help & FAQs, 1 = Live Chat, 2 = Tickets
    var expandedFaqIndex by remember { mutableIntStateOf(-1) }
    var chatInput by remember { mutableStateOf("") }
    var showComplaintDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(
            title = "Help & Customer Support",
            subtitle = "24/7 Priority Assistance",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001234567")))
                    }
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Call support", tint = OrangeAccent)
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab, contentColor = OrangeAccent) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("FAQs & Topics") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Live Chat") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Tickets (${tickets.size})") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Quick Support Categories", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SupportTopicCard(Icons.Filled.Hotel, "Booking", Modifier.weight(1f)) { selectedTab = 1 }
                            SupportTopicCard(Icons.Filled.Payments, "Payment", Modifier.weight(1f)) { selectedTab = 1 }
                            SupportTopicCard(Icons.Filled.Cancel, "Cancellation", Modifier.weight(1f)) { selectedTab = 1 }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001234567")))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Call Support")
                            }
                            BrandPrimaryButton(
                                text = "Raise Complaint",
                                onClick = { showComplaintDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge)
                    }

                    items(SampleCatalog.faqs.indices.toList()) { idx ->
                        val (q, a) = SampleCatalog.faqs[idx]
                        val expanded = expandedFaqIndex == idx
                        ElevatedCard(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedFaqIndex = if (expanded) -1 else idx }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(q, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                                }
                                if (expanded) {
                                    Text(a, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(chatMessages, key = { it.id }) { msg ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = if (msg.isFromUser) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Surface(
                                    color = if (msg.isFromUser) NavyDeep else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(16.dp),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.widthIn(max = 290.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (msg.isFromUser) PureWhite else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = msg.time,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (msg.isFromUser) PureWhite.copy(alpha = 0.7f) else InkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Surface(tonalElevation = 4.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text("Ask about booking, refund, or check-in...") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("support_chat_input")
                            )
                            FilledIconButton(
                                onClick = {
                                    onSendChat(chatInput)
                                    chatInput = ""
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = OrangeAccent, contentColor = PureWhite)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        BrandPrimaryButton(
                            text = "Raise a New Complaint / Request",
                            icon = Icons.Filled.Add,
                            onClick = { showComplaintDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(tickets, key = { it.ticketId }) { ticket ->
                        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(ticket.ticketId, style = MaterialTheme.typography.labelLarge, color = NavyLight)
                                    Surface(
                                        color = if (ticket.status == "Resolved") EmeraldSoft else OrangeContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = ticket.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ticket.status == "Resolved") EmeraldSuccess else OrangeDeep,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(ticket.subject, style = MaterialTheme.typography.titleMedium)
                                Text("${ticket.category} · Updated ${ticket.updatedAt}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComplaintDialog) {
        var subject by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Booking Support") }
        AlertDialog(
            onDismissRequest = { showComplaintDialog = false },
            title = { Text("Raise Support Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Booking Support", "Payment Support", "Cancellation").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Describe your issue") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRaiseTicket(subject, category)
                        showComplaintDialog = false
                        selectedTab = 2
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = PureWhite)
                ) {
                    Text("Submit Ticket")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComplaintDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SupportTopicCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = OrangeAccent)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
