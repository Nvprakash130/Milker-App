package com.example.presentation.screens.calendar

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import com.example.data.local.MilkEntry
import com.example.presentation.components.BottomNavBar
import com.example.presentation.components.EditEntryBottomSheet
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(navController: NavController, viewModel: CalendarViewModel, modifier: Modifier = Modifier) {
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val monthEntries by viewModel.monthEntries.collectAsState()
    val monthStats by viewModel.monthStats.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var showEditSheet by remember { mutableStateOf(false) }
    var activeEntryToEdit by remember { mutableStateOf<MilkEntry?>(null) }

    val formattedMonthName = remember(selectedMonth) {
        selectedMonth.format(DateTimeFormatter.ofPattern("MMMM YYYY", Locale.ENGLISH))
    }

    // High performance calendar grid calculations
    val firstDayOfMonth = selectedMonth.atDay(1)
    val dayOfWeekVal = firstDayOfMonth.dayOfWeek.value
    val firstDayOffset = if (dayOfWeekVal == 7) 0 else dayOfWeekVal

    val totalDaysInMonth = selectedMonth.lengthOfMonth()
    val prevMonth = selectedMonth.minusMonths(1)
    val prevMonthDays = prevMonth.lengthOfMonth()

    val totalGridCells = 42 // 6 rows of 7 columns

    Scaffold(
        bottomBar = {
            BottomNavBar(navController = navController)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val todayStr = LocalDate.now().toString()
                    val existing = monthEntries.find { it.date == todayStr }
                    activeEntryToEdit = existing ?: MilkEntry(date = todayStr)
                    showEditSheet = true
                },
                containerColor = RoyalBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("calendar_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Today Milk")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("calendar_scroll")
            ) {
                // Header (pin style blue background)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF1D4ED8), Color(0xFF2563EB))
                                )
                            )
                            .padding(top = 22.dp, bottom = 44.dp)
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Milk Tracker",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = formattedMonthName,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.testTag("calendar_month_title")
                                )
                            }

                            // Navigation arrows
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp))
                                        .clickable { viewModel.prevMonth() }
                                        .testTag("btn_prev_month"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev", tint = Color.White)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp))
                                        .clickable { viewModel.nextMonth() }
                                        .testTag("btn_next_month"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White)
                                }
                            }
                        }
                    }
                }

                // Grid overlapping header slightly
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .offset(y = (-20).dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Weekday headers Sunday start
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                                    Text(
                                        text = day,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(36.dp)
                                    )
                                }
                            }

                            // 6x7 day tiles layout
                            for (row in 0 until 6) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    for (col in 0 until 7) {
                                        val index = row * 7 + col

                                        val cellDate = when {
                                            index < firstDayOffset -> {
                                                prevMonth.atDay(prevMonthDays - firstDayOffset + index + 1)
                                            }
                                            index >= firstDayOffset + totalDaysInMonth -> {
                                                selectedMonth.plusMonths(1).atDay(index - firstDayOffset - totalDaysInMonth + 1)
                                            }
                                            else -> {
                                                selectedMonth.atDay(index - firstDayOffset + 1)
                                            }
                                        }

                                        val isCurrentMonth = index >= firstDayOffset && index < firstDayOffset + totalDaysInMonth
                                        val entry = monthEntries.find { it.date == cellDate.toString() }
                                        val isToday = cellDate == LocalDate.now()

                                        CalendarCellItem(
                                            date = cellDate,
                                            isCurrentMonth = isCurrentMonth,
                                            isToday = isToday,
                                            entry = entry,
                                            onClick = {
                                                activeEntryToEdit = entry ?: MilkEntry(date = cellDate.toString())
                                                showEditSheet = true
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Legend Indicators details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).background(RoyalBlue, shape = CircleShape))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Morning delivery", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).background(SuccessGreen, shape = CircleShape))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Evening delivery", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // statistics summary Card details
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 80.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} Summary",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${monthStats.daysLogged} days logged",
                                        fontSize = 13.sp,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Morning Sum Box
                                    StatsSummaryPill(
                                        label = "MORNING",
                                        value = String.format("%.1f L", monthStats.morningTotalLitres),
                                        color = RoyalBlue,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Evening Sum Box
                                    StatsSummaryPill(
                                        label = "EVENING",
                                        value = String.format("%.1f L", monthStats.eveningTotalLitres),
                                        color = SuccessGreen,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Grand Sum Box
                                    StatsSummaryPill(
                                        label = "TOTAL",
                                        value = String.format("%.1f L", monthStats.totalLitres),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet && activeEntryToEdit != null) {
        EditEntryBottomSheet(
            entry = activeEntryToEdit,
            pricePerLitre = settings.pricePerLitre,
            onDismissRequest = {
                showEditSheet = false
                activeEntryToEdit = null
            },
            onSave = { morning, evening, notes, isPreMarked ->
                activeEntryToEdit?.let {
                    viewModel.saveEntry(it.date, morning, evening, notes, isPreMarked)
                }
                showEditSheet = false
                activeEntryToEdit = null
            }
        )
    }
}

@Composable
fun CalendarCellItem(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    entry: MilkEntry?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .padding(1.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = when {
                    isToday -> RoyalBlue
                    entry != null && entry.isPreMarked -> Color.LightGray.copy(alpha = 0.4f)
                    entry != null && entry.totalLitres > 0 -> RoyalBlue.copy(alpha = 0.08f)
                    else -> Color.Transparent
                }
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = if (entry?.isPreMarked == true) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                color = when {
                    isToday -> Color.White
                    entry?.isPreMarked == true -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                }
            )
            Spacer(modifier = Modifier.height(2.dp))
            // Row of dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry != null && entry.morningLitres > 0f) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(if (isToday) Color.White else RoyalBlue, shape = CircleShape)
                    )
                }
                if (entry != null && entry.eveningLitres > 0f) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(if (isToday) Color.White else SuccessGreen, shape = CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun StatsSummaryPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                letterSpacing = 0.4.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}
