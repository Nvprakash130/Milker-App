package com.example.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MilkEntry
import com.example.ui.theme.RoyalBlue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*
import kotlin.math.roundToInt

@Composable
fun MilkEntryItem(
    entry: MilkEntry,
    pricePerLitre: Float,
    onTap: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Custom Swipe-to-reveal implementation
    var swipeOffset by remember { mutableStateOf(0f) }
    val maxSwipeDistance = -140f // Reveal Edit and Delete

    val animatedOffset by animateFloatAsState(
        targetValue = swipeOffset,
        label = "swipe_offset"
    )

    val date = remember(entry.date) {
        try {
            LocalDate.parse(entry.date)
        } catch (e: Exception) {
            LocalDate.now()
        }
    }

    val dayStr = date.dayOfMonth.toString()
    val monthStr = date.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).uppercase()

    val relativeDayTitle = remember(date) {
        val today = LocalDate.now()
        when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        swipeOffset = if (swipeOffset < maxSwipeDistance / 2) {
                            maxSwipeDistance
                        } else {
                            0f
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val newOffset = swipeOffset + dragAmount
                        swipeOffset = newOffset.coerceIn(maxSwipeDistance, 0f)
                    }
                )
            }
    ) {
        // Background swipe actions (Edit & Delete)
        Row(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0xFFF1F5F9))
                .padding(end = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Edit Action (Orange)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(60.dp)
                    .background(Color(0xFFF59E0B))
                    .clickable {
                        swipeOffset = 0f
                        onEdit()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Delete Action (Red)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(60.dp)
                    .background(Color(0xFFEF4444))
                    .clickable {
                        swipeOffset = 0f
                        onDelete()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Foreground Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .background(MaterialTheme.colorScheme.surface)
                .clickable { onTap() }
                .padding(14.dp, 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date cell Box
            Column(
                modifier = Modifier
                    .width(42.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dayStr,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalBlue
                )
                Text(
                    text = monthStr,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = relativeDayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (entry.morningLitres > 0f) {
                        SessionChip(emoji = "🌅", text = "${entry.morningLitres}L", isMorning = true)
                    }
                    if (entry.eveningLitres > 0f) {
                        SessionChip(emoji = "🌙", text = "${entry.eveningLitres}L", isMorning = false)
                    }
                }
            }

            // Total / Amount Due Info
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${entry.totalLitres} L",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "₹${String.format("%.0f", entry.totalLitres * pricePerLitre)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SessionChip(emoji: String, text: String, isMorning: Boolean) {
    Box(
        modifier = Modifier
            .background(
                color = if (isMorning) Color(0xFFFFF7ED) else Color(0xFFF0FDF4),
                shape = RoundedCornerShape(99.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, fontSize = 9.sp)
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isMorning) Color(0xFFC2410C) else Color(0xFF16A34A)
            )
        }
    }
}
