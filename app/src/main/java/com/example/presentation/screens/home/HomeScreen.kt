package com.example.presentation.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.presentation.components.HeroCard
import com.example.presentation.components.MilkEntryItem
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel, modifier: Modifier = Modifier) {
    val allEntries by viewModel.allEntries.collectAsState()
    val todayEntry by viewModel.todayEntry.collectAsState()
    val monthTotalLitres by viewModel.monthTotalLitres.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var showEditSheet by remember { mutableStateOf(false) }
    var selectedEntryToEdit by remember { mutableStateOf<MilkEntry?>(null) }

    val todayStr = LocalDate.now().toString()

    val displayGreeting = remember {
        val hour = java.time.LocalTime.now().hour
        when {
            hour < 12 -> "Good Morning 👋"
            hour < 17 -> "Good Afternoon 👋"
            else -> "Good Evening 👋"
        }
    }

    val displayDate = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM YYYY", Locale.ENGLISH))
    }

    // Success toast notification triggers
    var showSuccessToast by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }
    var toastSub by remember { mutableStateOf("") }

    LaunchedEffect(showSuccessToast) {
        if (showSuccessToast) {
            delay(3000)
            showSuccessToast = false
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(navController = navController)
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
                    .testTag("home_scroll")
            ) {
                // Top header bar (sleek theme approach)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 12.dp)
                            .padding(horizontal = 21.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = displayGreeting,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = settings.userName,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.testTag("home_user_name")
                                )
                                Text(
                                    text = displayDate,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            val initials = remember(settings.userName) {
                                settings.userName.trim().split("\\s+".toRegex())
                                    .filter { it.isNotEmpty() }
                                    .take(2)
                                    .map { it.first().uppercase() }
                                    .joinToString("")
                                    .ifEmpty { "ME" }
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Main body section (aligns cleanly under header)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        // Holiday Banner Mode
                        if (todayEntry?.isPreMarked == true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(WarningOrange.copy(alpha = 0.12f))
                                    .border(1.dp, WarningOrange, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🗓️", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Today is Pre-Marked: Holiday / No Delivery",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = WarningOrange
                                        )
                                        Text(
                                            text = todayEntry?.notes?.ifEmpty { "Delivery reminders are deactivated." } ?: "Delivery reminders are deactivated.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Hero total card
                        HeroCard(
                            todayTotal = todayEntry?.totalLitres ?: 0f,
                            todayMorning = todayEntry?.morningLitres ?: 0f,
                            todayEvening = todayEntry?.eveningLitres ?: 0f,
                            monthTotal = monthTotalLitres,
                            pricePerLitre = settings.pricePerLitre,
                            modifier = Modifier.testTag("hero_card")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Mic voice assistant micro-card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_assistant_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🎙️ AI Voice Assistant",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                // Pulsing circles behind mic button
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(90.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), shape = CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.secondary
                                                    )
                                                )
                                            )
                                            .clickable {
                                                navController.navigate("voice")
                                            }
                                            .testTag("home_mic_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "🎤", fontSize = 28.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Tap and speak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf("Half litre morning", "1 litre evening").forEach { sampleText ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(99.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .clickable {
                                                    navController.navigate("voice")
                                                }
                                        ) {
                                            Text(
                                                text = sampleText,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Quick actions grid
                        Text(
                            text = "Quick Actions",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // 2x2 Clean grid alignment
                        Row(modifier = Modifier.fillMaxWidth()) {
                            QuickActionItem(
                                emoji = "🌅",
                                name = "Add Morning",
                                sub = "Log morning milk",
                                tintColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp)
                                    .testTag("action_add_morning")
                            ) {
                                selectedEntryToEdit = todayEntry ?: MilkEntry(date = todayStr)
                                showEditSheet = true
                            }
                            QuickActionItem(
                                emoji = "🌙",
                                name = "Add Evening",
                                sub = "Log evening milk",
                                tintColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 6.dp)
                                    .testTag("action_add_evening")
                            ) {
                                selectedEntryToEdit = todayEntry ?: MilkEntry(date = todayStr)
                                showEditSheet = true
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            QuickActionItem(
                                emoji = "📅",
                                name = "Calendar",
                                sub = "View all entries",
                                tintColor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp)
                                    .testTag("action_calendar")
                            ) {
                                navController.navigate("calendar")
                            }
                            QuickActionItem(
                                emoji = "📊",
                                name = "Monthly Report",
                                sub = "Bills & analytics",
                                tintColor = Color(0xFF8B4A60),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 6.dp)
                                    .testTag("action_report")
                            ) {
                                navController.navigate("report")
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Recent Entries Title
                        Text(
                            text = "Recent Entries",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }

                // Render lists of last 7 entries
                val recentEntries = allEntries.take(7)
                if (recentEntries.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 80.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = "No entries yet. Tap the mic to add your first entry! 🥛",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp)
                                    .testTag("empty_state_text")
                            )
                        }
                    }
                } else {
                    items(recentEntries, key = { it.date }) { entry ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            MilkEntryItem(
                                entry = entry,
                                pricePerLitre = settings.pricePerLitre,
                                onTap = {
                                    selectedEntryToEdit = entry
                                    showEditSheet = true
                                },
                                onEdit = {
                                    selectedEntryToEdit = entry
                                    showEditSheet = true
                                },
                                onDelete = {
                                    viewModel.deleteEntry(entry)
                                    toastMessage = "Entry deleted!"
                                    toastSub = "${entry.date} removed successfully"
                                    showSuccessToast = true
                                }
                            )
                        }
                    }
                    // Spacer for scrolling
                    item {
                        Spacer(modifier = Modifier.height(90.dp))
                    }
                }
            }

            // Floating Custom Success Toast notification
            AnimatedVisibility(
                visible = showSuccessToast,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SuccessGreen, Color(0xFF10B981))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color.White.copy(alpha = 0.2f), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✓", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = toastMessage, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = toastSub, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                        }
                        Text(
                            text = "✕",
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clickable { showSuccessToast = false }
                        )
                    }
                }
            }
        }
    }

    // Modal Edit Sheet launcher
    if (showEditSheet && selectedEntryToEdit != null) {
        EditEntryBottomSheet(
            entry = selectedEntryToEdit,
            pricePerLitre = settings.pricePerLitre,
            onDismissRequest = {
                showEditSheet = false
                selectedEntryToEdit = null
            },
            onSave = { morning, evening, notes, isPreMarked ->
                selectedEntryToEdit?.let {
                    viewModel.saveEntry(it.date, morning, evening, notes, isPreMarked)
                    toastMessage = "Entry updated!"
                    toastSub = "${it.date} updated successfully"
                    showSuccessToast = true
                }
                showEditSheet = false
                selectedEntryToEdit = null
            }
        )
    }
}

@Composable
fun QuickActionItem(
    emoji: String,
    name: String,
    sub: String,
    tintColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(tintColor, shape = RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = sub,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
