package com.example.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MilkEntry
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEntryBottomSheet(
    entry: MilkEntry?,
    pricePerLitre: Float,
    onDismissRequest: () -> Unit,
    onSave: (morningLitres: Float, eveningLitres: Float, notes: String, isPreMarked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (entry == null) return

    val date = remember(entry.date) {
        try {
            LocalDate.parse(entry.date)
        } catch (e: Exception) {
            LocalDate.now()
        }
    }

    val formattedDate = remember(date) {
        date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM YYYY", Locale.ENGLISH))
    }

    var morningLitres by remember(entry) { mutableStateOf(entry.morningLitres) }
    var eveningLitres by remember(entry) { mutableStateOf(entry.eveningLitres) }
    var notes by remember(entry) { mutableStateOf(entry.notes) }
    var isPreMarked by remember(entry) { mutableStateOf(entry.isPreMarked) }

    var customMorningText by remember { mutableStateOf("") }
    var customEveningText by remember { mutableStateOf("") }

    var isCustomMorning by remember { mutableStateOf(false) }
    var isCustomEvening by remember { mutableStateOf(false) }

    val liveTotal = morningLitres + eveningLitres
    val liveAmount = liveTotal * pricePerLitre

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), shape = RoundedCornerShape(2.dp))
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EDITING ENTRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(17.dp))
                        .clickable { onDismissRequest() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✕", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), modifier = Modifier.padding(bottom = 20.dp))

            // Morning delivery section
            Text(
                text = "🌅 Morning Milk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.5.dp,
                        color = if (morningLitres > 0) RoyalBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isCustomMorning) customMorningText.ifEmpty { "0" } else morningLitres.toString(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalBlue
                            )
                            Text(text = "litre", style = MaterialTheme.typography.bodySmall, color = RoyalBlue.copy(alpha = 0.8f))
                        }

                        // Column spacing and quick selects
                        Column(horizontalAlignment = Alignment.End) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0f, 0.5f, 1f, 1.5f).forEach { value ->
                                    val isSelected = !isCustomMorning && morningLitres == value
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (isSelected) RoyalBlue else MaterialTheme.colorScheme.surface)
                                            .clickable {
                                                isCustomMorning = false
                                                morningLitres = value
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (value == 0f) "None" else "${value}L",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else RoyalBlue
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(2f, 2.5f).forEach { value ->
                                    val isSelected = !isCustomMorning && morningLitres == value
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (isSelected) RoyalBlue else MaterialTheme.colorScheme.surface)
                                            .clickable {
                                                isCustomMorning = false
                                                morningLitres = value
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${value}L",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else RoyalBlue
                                        )
                                    }
                                }

                                // Custom button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (isCustomMorning) RoyalBlue else MaterialTheme.colorScheme.surface)
                                        .clickable {
                                            isCustomMorning = true
                                            customMorningText = if (morningLitres > 0f) morningLitres.toString() else ""
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Custom",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCustomMorning) Color.White else RoyalBlue
                                    )
                                }
                            }
                        }
                    }

                    if (isCustomMorning) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextField(
                            value = customMorningText,
                            onValueChange = {
                                customMorningText = it
                                val parsed = it.toFloatOrNull()
                                if (parsed != null) {
                                    morningLitres = parsed
                                }
                            },
                            placeholder = { Text("Enter litres (e.g. 1.25)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = RoyalBlue
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Evening delivery section
            Text(
                text = "🌙 Evening Milk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.5.dp,
                        color = if (eveningLitres > 0) SuccessGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isCustomEvening) customEveningText.ifEmpty { "0" } else eveningLitres.toString(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SuccessGreen
                            )
                            Text(text = "litre", style = MaterialTheme.typography.bodySmall, color = SuccessGreen.copy(alpha = 0.8f))
                        }

                        // Evening switches
                        Column(horizontalAlignment = Alignment.End) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0f, 0.5f, 1f, 1.5f).forEach { value ->
                                    val isSelected = !isCustomEvening && eveningLitres == value
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (isSelected) SuccessGreen else MaterialTheme.colorScheme.surface)
                                            .clickable {
                                                isCustomEvening = false
                                                eveningLitres = value
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (value == 0f) "None" else "${value}L",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else SuccessGreen
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(2f, 2.5f).forEach { value ->
                                    val isSelected = !isCustomEvening && eveningLitres == value
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (isSelected) SuccessGreen else MaterialTheme.colorScheme.surface)
                                            .clickable {
                                                isCustomEvening = false
                                                eveningLitres = value
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${value}L",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else SuccessGreen
                                        )
                                    }
                                }

                                // Custom button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (isCustomEvening) SuccessGreen else MaterialTheme.colorScheme.surface)
                                        .clickable {
                                            isCustomEvening = true
                                            customEveningText = if (eveningLitres > 0f) eveningLitres.toString() else ""
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Custom",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCustomEvening) Color.White else SuccessGreen
                                    )
                                }
                            }
                        }
                    }

                    if (isCustomEvening) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextField(
                            value = customEveningText,
                            onValueChange = {
                                customEveningText = it
                                val parsed = it.toFloatOrNull()
                                if (parsed != null) {
                                    eveningLitres = parsed
                                }
                            },
                            placeholder = { Text("Enter litres (e.g. 1.25)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = SuccessGreen
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Notes and Holiday Checkbox
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "📝 Notes & Holiday",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("Notes (e.g. Holiday, Travel)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .clickable { 
                        isPreMarked = !isPreMarked
                        if (isPreMarked) {
                            morningLitres = 0f
                            eveningLitres = 0f
                        }
                    }
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🗓️", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Mark as No Delivery",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Skips reminders for this day",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = isPreMarked,
                    onCheckedChange = { checked ->
                        isPreMarked = checked
                        if (checked) {
                            morningLitres = 0f
                            eveningLitres = 0f
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Total summary bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalBlue.copy(alpha = 0.08f), shape = RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total for today",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RoyalBlue
                    )
                    Text(
                        text = String.format(Locale.ENGLISH, "%.1f L · ₹%.0f", liveTotal, liveAmount),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(text = "Cancel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        onSave(morningLitres, eveningLitres, notes, isPreMarked)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp)
                ) {
                    Text(text = "✓ Save Changes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
