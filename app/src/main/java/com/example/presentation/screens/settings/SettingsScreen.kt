package com.example.presentation.screens.settings

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.presentation.components.BottomNavBar
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TextMuted
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: SettingsViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()

    var showNameDialog by remember { mutableStateOf(false) }
    var inputNameText by remember { mutableStateOf("") }

    var showPriceDialog by remember { mutableStateOf(false) }
    var inputPriceText by remember { mutableStateOf("") }

    var showMorningTimeDialog by remember { mutableStateOf(false) }
    var inputMorningTimeText by remember { mutableStateOf("") }

    var showEveningTimeDialog by remember { mutableStateOf(false) }
    var inputEveningTimeText by remember { mutableStateOf("") }

    var showSpreadsheetDialog by remember { mutableStateOf(false) }
    var inputSpreadsheetText by remember { mutableStateOf("") }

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
                    .testTag("settings_scroll")
            ) {
                // Header (sleek theme approach)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 12.dp)
                            .padding(horizontal = 21.dp)
                    ) {
                        Text(
                            text = "Settings",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("settings_title_label")
                        )
                    }
                }

                // Profile and list section
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        // Profile card details
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    inputNameText = settings.userName
                                    showNameDialog = true
                                }
                                .testTag("profile_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                                        .size(56.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(20.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = settings.userName,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "prakash130@gmail.com",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Edit name",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Reminders Group details
                        SettingsGroupHeader(title = "Reminders")
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("reminders_settings_card")
                        ) {
                            Column {
                                SettingsItemRow(
                                    emoji = "⏰",
                                    label = "Morning Reminder",
                                    sub = "${settings.morningReminderTime} AM daily (Click to change)",
                                    colorTint = Color(0xFFEFF6FF),
                                    modifier = Modifier.clickable {
                                        inputMorningTimeText = settings.morningReminderTime
                                        showMorningTimeDialog = true
                                    },
                                    rightContent = {
                                        CustomToggleSwitch(
                                            checked = settings.morningReminderEnabled,
                                            onCheckedChange = {
                                                viewModel.updateSettings(settings.copy(morningReminderEnabled = it))
                                            }
                                        )
                                    }
                                )
                                SettingsItemRow(
                                    emoji = "🌙",
                                    label = "Evening Reminder",
                                    sub = "${settings.eveningReminderTime} PM daily (Click to change)",
                                    colorTint = Color(0xFFF0FDF4),
                                    modifier = Modifier.clickable {
                                        inputEveningTimeText = settings.eveningReminderTime
                                        showEveningTimeDialog = true
                                    },
                                    rightContent = {
                                        CustomToggleSwitch(
                                            checked = settings.eveningReminderEnabled,
                                            onCheckedChange = {
                                                viewModel.updateSettings(settings.copy(eveningReminderEnabled = it))
                                            }
                                        )
                                    }
                                )
                                SettingsItemRow(
                                    emoji = "🔊",
                                    label = "Voice Reminders",
                                    sub = "Spoken alerts on delivery",
                                    colorTint = Color(0xFFFFFBEB),
                                    hasBottomBorder = false,
                                    rightContent = {
                                        CustomToggleSwitch(
                                            checked = settings.voiceRemindersEnabled,
                                            onCheckedChange = {
                                                viewModel.updateSettings(settings.copy(voiceRemindersEnabled = it))
                                            }
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Voice and Tamil preference group
                        SettingsGroupHeader(title = "Voice & Language")
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("language_settings_card")
                        ) {
                            SettingsItemRow(
                                emoji = "🗣️",
                                label = "Enable Tamil Voice",
                                sub = "தமிழ் குரல் வழிகாட்டி",
                                colorTint = Color(0xFFFDF4FF),
                                hasBottomBorder = false,
                                rightContent = {
                                    CustomToggleSwitch(
                                        checked = settings.tamilVoiceEnabled,
                                        onCheckedChange = {
                                            viewModel.updateSettings(settings.copy(tamilVoiceEnabled = it))
                                        }
                                    )
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Billing Settings group details
                        SettingsGroupHeader(title = "Billing")
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("billing_settings_card")
                        ) {
                            SettingsItemRow(
                                emoji = "💰",
                                label = "Price per Litre Rate",
                                sub = "Currently ₹${settings.pricePerLitre}",
                                colorTint = Color(0xFFECFDF5),
                                hasBottomBorder = false,
                                modifier = Modifier.clickable {
                                    inputPriceText = String.format(Locale.ENGLISH, "%.0f", settings.pricePerLitre)
                                    showPriceDialog = true
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Appearance group details
                        SettingsGroupHeader(title = "Appearance")
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("appearance_settings_card")
                        ) {
                            SettingsItemRow(
                                emoji = "🌓",
                                label = "Dark Mode theme",
                                sub = "Manual theme selection",
                                colorTint = Color(0xFF1E293B),
                                hasBottomBorder = false,
                                rightContent = {
                                    CustomToggleSwitch(
                                        checked = settings.darkModeEnabled,
                                        onCheckedChange = {
                                            viewModel.updateSettings(settings.copy(darkModeEnabled = it))
                                        }
                                    )
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Integrations settings group
                        SettingsGroupHeader(title = "Integrations")
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("integrations_settings_card")
                        ) {
                            Column {
                                SettingsItemRow(
                                    emoji = "📊",
                                    label = "Google Sheets Sync",
                                    sub = if (settings.googleSheetsConnected) "Connected (Tap to edit ID)" else "Not Connected (Tap to configure ID)",
                                    colorTint = Color(0xFFF0FDF4),
                                    modifier = Modifier.clickable {
                                        inputSpreadsheetText = "1_sheets_export_sample_milker_101"
                                        showSpreadsheetDialog = true
                                    },
                                    rightContent = {
                                        CustomToggleSwitch(
                                            checked = settings.googleSheetsConnected,
                                            onCheckedChange = {
                                                viewModel.updateSettings(settings.copy(googleSheetsConnected = it))
                                            }
                                        )
                                    }
                                )
                                if (settings.googleSheetsConnected) {
                                    SettingsItemRow(
                                        emoji = "🌐",
                                        label = "View Current Spreadsheet",
                                        sub = "Opens remote Google Sheets browser link",
                                        colorTint = Color(0xFFECFDF5),
                                        modifier = Modifier.clickable {
                                            try {
                                                val url = "https://docs.google.com/spreadsheets/d/1_sheets_export_sample_milker_101"
                                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "No web browser found!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                }
                                SettingsItemRow(
                                    emoji = "☁️",
                                    label = "Cloud Backup Data",
                                    sub = "Last synced: Today",
                                    colorTint = Color(0xFFEFF6FF),
                                    hasBottomBorder = false,
                                    modifier = Modifier.clickable {
                                        Toast.makeText(context, "Backup synced successfully!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }
            }
        }
    }

    // Name Editor Dialog
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(text = "Change Profile Name", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inputNameText,
                    onValueChange = { inputNameText = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_edit_name")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputNameText.isNotBlank()) {
                            viewModel.updateUserName(inputNameText)
                        }
                        showNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(text = "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Rate Editor Dialog
    if (showPriceDialog) {
        AlertDialog(
            onDismissRequest = { showPriceDialog = false },
            title = { Text(text = "Change Price per Litre", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inputPriceText,
                    onValueChange = { inputPriceText = it },
                    label = { Text("Rate (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("input_edit_price")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = inputPriceText.toFloatOrNull()
                        if (parsed != null && parsed > 0f) {
                            viewModel.updatePrice(parsed)
                        }
                        showPriceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(text = "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPriceDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Morning Time Dialog
    if (showMorningTimeDialog) {
        AlertDialog(
            onDismissRequest = { showMorningTimeDialog = false },
            title = { Text(text = "Edit Morning Reminder Time", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inputMorningTimeText,
                    onValueChange = { inputMorningTimeText = it },
                    label = { Text("Time (e.g. 07:30)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputMorningTimeText.isNotBlank()) {
                            viewModel.updateSettings(settings.copy(morningReminderTime = inputMorningTimeText))
                        }
                        showMorningTimeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(text = "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMorningTimeDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Evening Time Dialog
    if (showEveningTimeDialog) {
        AlertDialog(
            onDismissRequest = { showEveningTimeDialog = false },
            title = { Text(text = "Edit Evening Reminder Time", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inputEveningTimeText,
                    onValueChange = { inputEveningTimeText = it },
                    label = { Text("Time (e.g. 17:30)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputEveningTimeText.isNotBlank()) {
                            viewModel.updateSettings(settings.copy(eveningReminderTime = inputEveningTimeText))
                        }
                        showEveningTimeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(text = "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEveningTimeDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Spreadsheet Dialog
    if (showSpreadsheetDialog) {
        AlertDialog(
            onDismissRequest = { showSpreadsheetDialog = false },
            title = { Text(text = "Configure Spreadsheet ID", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inputSpreadsheetText,
                    onValueChange = { inputSpreadsheetText = it },
                    label = { Text("Google Sheets Spreadsheet ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputSpreadsheetText.isNotBlank()) {
                            viewModel.updateSettings(settings.copy(googleSheetsConnected = true))
                            Toast.makeText(context, "Spreadsheet ID Connected!", Toast.LENGTH_SHORT).show()
                        }
                        showSpreadsheetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(text = "Connect", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSpreadsheetDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsGroupHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextMuted,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
    )
}

@Composable
fun SettingsItemRow(
    emoji: String,
    label: String,
    sub: String,
    colorTint: Color,
    hasBottomBorder: Boolean = true,
    modifier: Modifier = Modifier,
    rightContent: @Composable (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(14.dp, 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(colorTint, shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = sub,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            if (rightContent != null) {
                rightContent()
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Edit detail",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
        if (hasBottomBorder) {
            Divider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun CustomToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (checked) RoyalBlue else Color(0xFFE2E8F0),
        label = "toggle_bg"
    )

    val dotOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 2.dp,
        label = "toggle_dot"
    )

    Box(
        modifier = modifier
            .width(46.dp)
            .height(26.dp)
            .background(containerColor, shape = RoundedCornerShape(13.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = dotOffset)
                .size(20.dp)
                .background(Color.White, shape = CircleShape)
                .clip(CircleShape)
                .border(0.5.dp, Color(0xFFCBD5E1), shape = CircleShape)
        )
    }
}
