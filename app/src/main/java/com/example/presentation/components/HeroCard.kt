package com.example.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HeroCard(
    todayTotal: Float,
    todayMorning: Float,
    todayEvening: Float,
    monthTotal: Float,
    pricePerLitre: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveTransition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(24.dp)
    ) {
        // Subtle animated milk wave on background
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .align(Alignment.BottomCenter)
        ) {
            val width = size.width
            val height = size.height
            val waveHeight = 16.dp.toPx()
            val baseLine = height - 30.dp.toPx()

            val path = Path()
            path.moveTo(0f, height)
            path.lineTo(0f, baseLine)

            for (x in 0..width.toInt() step 5) {
                val relativeX = x.toFloat() / width
                val y = baseLine + waveHeight * sin(relativeX * 2 * PI.toFloat() * 1.5f + wavePhase)
                path.lineTo(x.toFloat(), y)
            }
            path.lineTo(width, height)
            path.close()

            drawPath(
                path = path,
                color = textColor.copy(alpha = 0.05f)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TODAY'S MILK",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = String.format("%.1f", todayTotal),
                            style = MaterialTheme.typography.displayLarge,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor
                        )
                        Text(
                            text = " L",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${String.format("%.0f", todayTotal * pricePerLitre)} payable today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor.copy(alpha = 0.65f)
                    )
                }

                // 80dp glass circle logo matching JD rounded layout
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(textColor.copy(alpha = 0.07f), shape = RoundedCornerShape(40.dp))
                        .border(1.5.dp, textColor.copy(alpha = 0.15f), shape = RoundedCornerShape(40.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🥛",
                        fontSize = 32.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Morning, Evening, Month rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Morning pill
                PillColumnItem(
                    emoji = "🌅",
                    label = "MORNING",
                    value = String.format("%.1f", todayMorning),
                    unit = " L",
                    textColor = textColor,
                    modifier = Modifier.weight(1f)
                )

                // Evening pill
                PillColumnItem(
                    emoji = "🌙",
                    label = "EVENING",
                    value = String.format("%.1f", todayEvening),
                    unit = " L",
                    textColor = textColor,
                    modifier = Modifier.weight(1f)
                )

                // Month pill
                PillColumnItem(
                    emoji = "📅",
                    label = "THIS MONTH",
                    value = String.format("%.1f", monthTotal),
                    unit = " L",
                    textColor = textColor,
                    modifier = Modifier.weight(1.1f)
                )
            }
        }
    }
}

@Composable
fun PillColumnItem(
    emoji: String,
    label: String,
    value: String,
    unit: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(textColor.copy(alpha = 0.06f), shape = RoundedCornerShape(14.dp))
            .border(1.dp, textColor.copy(alpha = 0.1f), shape = RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.65f),
                letterSpacing = 0.4.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                )
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    color = textColor.copy(alpha = 0.6f)
                )
            }
        }
    }
}
