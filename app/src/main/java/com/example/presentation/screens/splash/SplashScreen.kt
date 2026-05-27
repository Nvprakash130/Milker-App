package com.example.presentation.screens.splash

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.MilkerApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.math.sin

@Composable
fun SplashScreen(navController: NavController, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appContainer = (context.applicationContext as com.example.MilkerApplication).container

    // Animated states for entry transition
    var startAnimation by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logo_scale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(1000),
        label = "logo_alpha"
    )

    // Staggered oscillation for bubbles
    val infiniteTransition = rememberInfiniteTransition(label = "bubbleTransition")
    val bubbleOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble1"
    )
    val bubbleOffset2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -80f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble2"
    )

    // Animated sine wave phases
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splashWavePhase"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2500) // Duration: 2.5 seconds

        // Determine destination based on whether onboarding is needed
        // For a seamless demo, we navigate to onboarding first, then home!
        val settings = appContainer.repository.getSettings().first()
        // If username has been modified or customized, skip onboarding, else show onboarding
        if (settings.userName == "Prakash") {
            navController.navigate("onboarding") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1D4ED8),
                        Color(0xFF2563EB),
                        Color(0xFF60A5FA)
                    )
                )
            )
    ) {
        // Floating bubbles inside Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Bubble 1
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 70.dp.toPx(),
                center = Offset(width * 0.2f, height * 0.25f + bubbleOffset1)
            )

            // Bubble 2
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 50.dp.toPx(),
                center = Offset(width * 0.8f, height * 0.15f + bubbleOffset2)
            )

            // Bubble 3
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 40.dp.toPx(),
                center = Offset(width * 0.15f, height * 0.7f + bubbleOffset2 * 0.7f)
            )

            // Bubble 4
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 60.dp.toPx(),
                center = Offset(width * 0.85f, height * 0.65f + bubbleOffset1 * 1.2f)
            )
        }

        // Milk wave at bottom
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .align(Alignment.BottomCenter)
        ) {
            val width = size.width
            val height = size.height
            val baseLine1 = height - 120.dp.toPx()
            val baseLine2 = height - 100.dp.toPx()
            val waveHeight = 24.dp.toPx()

            // Wave layer 1 (back)
            val path1 = Path()
            path1.moveTo(0f, height)
            path1.lineTo(0f, baseLine1)
            for (x in 0..width.toInt() step 5) {
                val relativeX = x.toFloat() / width
                val y = baseLine1 + waveHeight * sin(relativeX * 2 * Math.PI.toFloat() * 1.2f + wavePhase)
                path1.lineTo(x.toFloat(), y)
            }
            path1.lineTo(width, height)
            path1.close()
            drawPath(path = path1, color = Color.White.copy(alpha = 0.08f))

            // Wave layer 2 (front)
            val path2 = Path()
            path2.moveTo(0f, height)
            path2.lineTo(0f, baseLine2)
            for (x in 0..width.toInt() step 5) {
                val relativeX = x.toFloat() / width
                val y = baseLine2 + waveHeight * sin(relativeX * 2 * Math.PI.toFloat() * 1.5f - wavePhase + 1.2f)
                path2.lineTo(x.toFloat(), y)
            }
            path2.lineTo(width, height)
            path2.close()
            drawPath(path = path2, color = Color.White.copy(alpha = 0.05f))
        }

        // Animated Central logo + content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App logo card Box
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .clip(RoundedCornerShape(36.dp))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🥛",
                    fontSize = 64.sp,
                    modifier = Modifier
                        .graphicsLayer(
                            scaleX = logoScale,
                            scaleY = logoScale,
                            alpha = logoAlpha
                        )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App Name
            Text(
                text = "Milker",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier
                    .graphicsLayer(alpha = logoAlpha)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Track Every Drop".uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.75f),
                letterSpacing = 2.sp,
                modifier = Modifier
                    .graphicsLayer(alpha = logoAlpha)
            )

            // Staggered pulsing loader dots
            Spacer(modifier = Modifier.height(48.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val dotPulse by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(700, delayMillis = index * 200, easing = EaseInOutSine),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = dotPulse))
                    )
                }
            }
        }
    }
}
