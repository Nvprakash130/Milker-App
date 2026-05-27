package com.example.presentation.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import kotlinx.coroutines.launch

data class OnboardingPage(
    val step: Int,
    val emoji: String,
    val badge: String,
    val badgeColor: Color,
    val gradientColors: List<Color>,
    val title: String,
    val subtitle: String,
    val buttonColor: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(navController: NavController, modifier: Modifier = Modifier) {
    val pages = listOf(
        OnboardingPage(
            step = 1,
            emoji = "📦",
            badge = "Step 1 of 3",
            badgeColor = RoyalBlue,
            gradientColors = listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE)),
            title = "Smart Milk Tracking",
            subtitle = "Track daily milk deliveries effortlessly. Know exactly what was delivered every morning and evening.",
            buttonColor = RoyalBlue
        ),
        OnboardingPage(
            step = 2,
            emoji = "🎙️",
            badge = "Step 2 of 3",
            badgeColor = SuccessGreen,
            gradientColors = listOf(Color(0xFFF0FDF4), Color(0xFFDCFCE7)),
            title = "Voice Assistant",
            subtitle = "Just speak naturally. Milker understands you. Add entries with a simple voice command.",
            buttonColor = SuccessGreen
        ),
        OnboardingPage(
            step = 3,
            emoji = "📊",
            badge = "Step 3 of 3",
            badgeColor = WarningOrange,
            gradientColors = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)),
            title = "Monthly Bills Made Easy",
            subtitle = "Automatically calculate litres and payments. Export and share your monthly bill in one tap.",
            buttonColor = WarningOrange
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val currentPage = pages[pagerState.currentPage]

        // Top illustration area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(Brush.verticalGradient(currentPage.gradientColors))
                .padding(top = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            // Floating background circles
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(Color.White.copy(alpha = 0.4f), shape = RoundedCornerShape(100.dp))
            )
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(70.dp))
            )

            Text(
                text = currentPage.emoji,
                fontSize = 90.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("onboarding_emoji")
            )
        }

        // Card Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Badge Chip
            Box(
                modifier = Modifier
                    .background(currentPage.badgeColor.copy(alpha = 0.1f), shape = RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("onboarding_badge")
            ) {
                Text(
                    text = currentPage.badge,
                    color = currentPage.badgeColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = currentPage.title,
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag("onboarding_title")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle
            Text(
                text = currentPage.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.testTag("onboarding_subtitle")
            )

            Spacer(modifier = Modifier.weight(1f))

            // Page Indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val active = pagerState.currentPage == index
                    val animWidth by androidx.compose.animation.core.animateDpAsState(
                        targetValue = if (active) 24.dp else 6.dp, label = "dotWidth"
                    )
                    Box(
                        modifier = Modifier
                            .width(animWidth)
                            .height(6.dp)
                            .background(
                                color = if (active) currentPage.buttonColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Navigation Button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skip Button
                OutlinedButton(
                    onClick = {
                        // Directly navigate to home
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("btn_skip")
                ) {
                    Text(text = "Skip", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Continue Button
                Button(
                    onClick = {
                        if (pagerState.currentPage < pages.size - 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            navController.navigate("home") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentPage.buttonColor),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp)
                        .testTag("btn_continue")
                ) {
                    Text(
                        text = if (pagerState.currentPage == pages.size - 1) "Get Started ✓" else "Continue →",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
