package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.StayEaseImage
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val badge: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int
)

private val onboardingPages = listOf(
    OnboardingPage(
        badge = "CURATED STAYS",
        title = "Discover Hotels",
        description = "Explore 1,500+ handpicked boutique townhouses, beachfront villas, and luxury resorts with transparent pricing.",
        icon = Icons.Filled.Hotel,
        imageRes = R.drawable.img_hotel_luxury_resort_1798682678205
    ),
    OnboardingPage(
        badge = "INSTANT CHECKOUT",
        title = "Book Your Stay Easily",
        description = "Compare rooms, apply instant UPI or bank coupons, and confirm your stay in under 30 seconds with zero hidden fees.",
        icon = Icons.Filled.Bolt,
        imageRes = R.drawable.img_hotel_boutique_suite_1798682679507
    ),
    OnboardingPage(
        badge = "BLISS GOLD",
        title = "Enjoy Premium Experiences",
        description = "Unlock couple-friendly check-in, free cancellation perks, loyalty points, and 24/7 live concierge support.",
        icon = Icons.Filled.WorkspacePremium,
        imageRes = R.drawable.img_hotel_villa_pool_1798682678779
    )
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Bliss ",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Stays",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OrangeAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = onboardingPages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(min = 280.dp, max = 380.dp)
                            .clip(RoundedCornerShape(28.dp))
                    ) {
                        StayEaseImage(
                            resId = page.imageRes,
                            contentDescription = page.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, NavyDeep.copy(alpha = 0.72f))
                                    )
                                )
                        )
                        Surface(
                            color = OrangeAccent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(page.icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                                Text(page.badge, style = MaterialTheme.typography.labelSmall, color = PureWhite)
                            }
                        }

                        Surface(
                            color = PureWhite.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldSuccess)
                                )
                                Text(
                                    text = "Verified Bliss Stays Quality",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyDeep
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingPages.size) { i ->
                        val selected = pagerState.currentPage == i
                        val width by animateDpAsState(if (selected) 28.dp else 8.dp, label = "dotW")
                        val color by animateColorAsState(if (selected) OrangeAccent else SlateBorder, label = "dotC")
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                val isLast = pagerState.currentPage == onboardingPages.lastIndex
                BrandPrimaryButton(
                    text = if (isLast) "Get Started" else "Next",
                    icon = if (isLast) null else Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = {
                        if (isLast) {
                            onComplete()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_next_button")
                )
            }
        }
    }
}
