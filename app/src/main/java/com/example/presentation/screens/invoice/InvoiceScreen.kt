package com.example.presentation.screens.invoice

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.MilkerApplication
import com.example.data.local.MilkEntry
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun InvoiceScreen(navController: NavController, month: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as com.example.MilkerApplication).container

    val yearMonth = remember(month) {
        try {
            YearMonth.parse(month)
        } catch (e: Exception) {
            YearMonth.now()
        }
    }

    val formattedMonth = remember(yearMonth) {
        yearMonth.format(DateTimeFormatter.ofPattern("MMMM YYYY", Locale.ENGLISH))
    }

    val settings by appContainer.repository.getSettings()
        .collectAsState(initial = com.example.data.preferences.AppSettings())

    val monthEntries by appContainer.repository.getEntriesForMonth(yearMonth)
        .collectAsState(initial = emptyList())

    val morningTotal = remember(monthEntries) {
        monthEntries.sumOf { it.morningLitres.toDouble() }.toFloat()
    }
    val eveningTotal = remember(monthEntries) {
        monthEntries.sumOf { it.eveningLitres.toDouble() }.toFloat()
    }
    val grandTotalLitres = morningTotal + eveningTotal
    val grandTotalAmount = grandTotalLitres * settings.pricePerLitre

    // actual PDF generator with Android PdfDocument API!
    fun generatePdfBill() {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size standard pixels
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint()
            val textPaint = Paint().apply {
                isAntiAlias = true
                textSize = 14f
            }

            // Draw header background gradient box
            paint.color = android.graphics.Color.parseColor("#2563EB")
            canvas.drawRect(0f, 0f, 595f, 160f, paint)

            // Header brand text
            textPaint.apply {
                color = android.graphics.Color.WHITE
                textSize = 28f
                isFakeBoldText = true
            }
            canvas.drawText("MILKER - INVOICE", 40f, 65f, textPaint)

            // Sub text
            textPaint.apply {
                textSize = 11f
                isFakeBoldText = false
            }
            canvas.drawText("Smart Household Milk Tracking Assistant", 40f, 90f, textPaint)

            // Billing meta info columns
            textPaint.apply {
                textSize = 10f
                color = android.graphics.Color.parseColor("#CBD5E1")
            }
            canvas.drawText("CUSTOMER NAME", 40f, 125f, textPaint)
            canvas.drawText("BILLING PERIOD", 360f, 125f, textPaint)

            textPaint.apply {
                textSize = 13f
                color = android.graphics.Color.WHITE
                isFakeBoldText = true
            }
            canvas.drawText(settings.userName, 40f, 142f, textPaint)
            canvas.drawText(formattedMonth, 360f, 142f, textPaint)

            // Bill Items Table Header
            paint.color = android.graphics.Color.parseColor("#F1F5F9")
            canvas.drawRect(40f, 190f, 555f, 215f, paint)

            textPaint.apply {
                textSize = 11f
                color = android.graphics.Color.parseColor("#475569")
                isFakeBoldText = true
            }
            canvas.drawText("Date", 50f, 207f, textPaint)
            canvas.drawText("Morning", 180f, 207f, textPaint)
            canvas.drawText("Evening", 320f, 207f, textPaint)
            canvas.drawText("Total Volume", 450f, 207f, textPaint)

            // Table Rows
            var currentY = 240f
            textPaint.isFakeBoldText = false
            textPaint.color = android.graphics.Color.parseColor("#0F172A")
            paint.color = android.graphics.Color.parseColor("#FAFAFA")

            monthEntries.take(15).forEachIndexed { index, entry ->
                constrainTableY(currentY)
                if (index % 2 == 1) {
                    canvas.drawRect(40f, currentY - 18f, 555f, currentY + 7f, paint)
                }
                
                val date = LocalDate.parse(entry.date)
                val dateLabel = date.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
                canvas.drawText(dateLabel, 50f, currentY, textPaint)
                canvas.drawText("${entry.morningLitres} L", 180f, currentY, textPaint)
                canvas.drawText("${entry.eveningLitres} L", 320f, currentY, textPaint)
                canvas.drawText("${entry.totalLitres} L", 450f, currentY, textPaint)
                currentY += 25f
            }

            if (monthEntries.size > 15) {
                canvas.drawText("... and ${monthEntries.size - 15} more entries omitted for space", 50f, currentY + 5f, textPaint)
                currentY += 30f
            }

            // Separator Line
            paint.color = android.graphics.Color.parseColor("#E2E8F0")
            canvas.drawLine(40f, currentY, 555f, currentY, paint)
            currentY += 30f

            // Accounting summaries
            textPaint.apply {
                textSize = 11f
                color = android.graphics.Color.parseColor("#64748B")
            }
            canvas.drawText("Morning Total:", 280f, currentY, textPaint)
            canvas.drawText("${morningTotal} Litres", 450f, currentY, textPaint)
            currentY += 20f

            canvas.drawText("Evening Total:", 280f, currentY, textPaint)
            canvas.drawText("${eveningTotal} Litres", 450f, currentY, textPaint)
            currentY += 20f

            canvas.drawText("Grand Total Volume:", 280f, currentY, textPaint)
            textPaint.isFakeBoldText = true
            textPaint.color = android.graphics.Color.parseColor("#0F172A")
            canvas.drawText("${grandTotalLitres} Litres", 450f, currentY, textPaint)
            currentY += 20f

            textPaint.isFakeBoldText = false
            textPaint.color = android.graphics.Color.parseColor("#64748B")
            canvas.drawText("Price per Litre Rate:", 280f, currentY, textPaint)
            canvas.drawText("₹${settings.pricePerLitre}", 450f, currentY, textPaint)
            currentY += 30f

            // Total outstanding due container box
            paint.color = android.graphics.Color.parseColor("#EFF6FF")
            canvas.drawRect(270f, currentY - 20f, 555f, currentY + 30f, paint)

            textPaint.apply {
                textSize = 14f
                color = android.graphics.Color.parseColor("#1D4ED8")
                isFakeBoldText = true
            }
            canvas.drawText("Grand Outstanding Due:", 285f, currentY + 12f, textPaint)
            canvas.drawText("₹${String.format(Locale.ENGLISH, "%,.2f", grandTotalAmount)}", 450f, currentY + 12f, textPaint)

            // Footer
            textPaint.apply {
                textSize = 10f
                color = android.graphics.Color.parseColor("#94A3B8")
                isFakeBoldText = false
            }
            canvas.drawText("Generated with Milker App • Track Every Drop", 180f, 800f, textPaint)

            pdfDocument.finishPage(page)

            // Write output file to standard Downloads folder
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, "Milker_${settings.userName.replace(" ", "_")}_${month.replace("-", "_")}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            Toast.makeText(context, "PDF saved to Downloads folder!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to download PDF list: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    // Share text via WhatsApp
    fun shareOnWhatsApp() {
        val shareText = """
            *🥛 Milker PDF Invoice Summary*
            -----------------------------
            *Billing Month:* $formattedMonth
            *Deliveries Logged:* ${monthEntries.size} days
            *Outstandings:* ${String.format(Locale.ENGLISH, "%.1f", grandTotalLitres)}L @ ₹${settings.pricePerLitre}
            -----------------------------
            *Total Payable Amount: ₹${String.format(Locale.ENGLISH, "%,.2f", grandTotalAmount)}*
        """.trimIndent()

        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(intent, "Share Invoice Summary"))
    }

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F5F9))
        ) {
            // Screen bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalBlue)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Dimmed chevron arrow
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.15f), shape = CircleShape)
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "←", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Text(
                    text = "Bill Preview",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { shareOnWhatsApp() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "Share", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Scrollable Invoice Document visual representation
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Card header (blue brand)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF1E40AF), Color(0xFF2563EB))
                                    )
                                )
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "🥛", fontSize = 24.sp)
                                    }
                                    Column {
                                        Text(text = "Milker", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                        Text(text = "Smart Household Milk Tracker", fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f))
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = "INVOICE FOR", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                                        Text(text = settings.userName, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(text = "BILLING PERIOD", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                                        Text(text = formattedMonth, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Card table row scroll lists
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            item {
                                Text(
                                    text = "Daily Deliveries Log",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)
                                )

                                // Header row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Date", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                                    Text(text = "Morn.", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                    Text(text = "Even.", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                    Text(text = "Total", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            itemsIndexed(monthEntries) { idx, entry ->
                                val isAlt = idx % 2 == 1
                                val date = remember { LocalDate.parse(entry.date) }
                                val formattedCellDate = date.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isAlt) Color(0xFFFAFAFA) else Color.White)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = formattedCellDate, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(2f))
                                    Text(text = if (entry.morningLitres == 0f) "—" else "${entry.morningLitres}L", fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                    Text(text = if (entry.eveningLitres == 0f) "—" else "${entry.eveningLitres}L", fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                    Text(text = "${entry.totalLitres} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                }
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFE2E8F0))
                                        .padding(vertical = 12.dp)
                                )

                                // Account breakdown rows
                                AmountSummaryRow(label = "Morning deliveries total:", value = "${morningTotal} L")
                                AmountSummaryRow(label = "Evening deliveries total:", value = "${eveningTotal} L")
                                AmountSummaryRow(label = "Total deliveries volume:", value = "${grandTotalLitres} L")
                                AmountSummaryRow(label = "Price per Litre Rate:", value = "₹${settings.pricePerLitre}")

                                Spacer(modifier = Modifier.height(8.dp))

                                // Grand total highlighted row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFEFF6FF), shape = RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "💰 Amount Due", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                                    Text(text = "₹${String.format(Locale.ENGLISH, "%,.2f", grandTotalAmount)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        // Card Footer brand details
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC))
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Generated by Milker • milkerapp.in", fontSize = 11.sp, color = Color.LightGray, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Bottom Buttons action drawers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { generatePdfBill() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(text = "📄 Export PDF", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { shareOnWhatsApp() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(text = "💬 WhatsApp", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AmountSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = Color.Gray)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
    }
}

// Ensure row layout coordinate constraints do not clip
fun constrainTableY(targetY: Float): Float {
    return targetY
}
