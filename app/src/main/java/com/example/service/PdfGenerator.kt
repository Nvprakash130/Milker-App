package com.example.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.local.MilkEntry
import com.example.data.preferences.AppSettings
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PdfGenerator(private val context: Context) {

    fun generateInvoicePdf(
        monthStr: String, // "2026-05"
        entries: List<MilkEntry>,
        settings: AppSettings
    ): File? {
        val pdfDocument = PdfDocument()

        // Page definition: Standard A4 size - 595 x 842 points
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint()
        val textPaint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
        }

        // Draw border accent line
        paint.color = Color.parseColor("#1D4ED8") // RoyalBlue
        canvas.drawRect(0f, 0f, 595f, 15f, paint)

        // Draw Title Block
        textPaint.apply {
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#1E3A8A")
        }
        canvas.drawText("🥛 MILKER", 40f, 60f, textPaint)

        textPaint.apply {
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            color = Color.GRAY
        }
        canvas.drawText("SMART HOUSEHOLD MILK DELIVERY LOG", 40f, 75f, textPaint)

        // Title info
        val monthLabel = try {
            val date = LocalDate.parse("$monthStr-01")
            date.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        } catch (e: Exception) {
            monthStr
        }

        textPaint.apply {
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#1D4ED8")
        }
        canvas.drawText("INVOICE SUMMARY: $monthLabel", 300f, 60f, textPaint)

        textPaint.apply {
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            color = Color.DKGRAY
        }
        canvas.drawText("Generated on: ${LocalDate.now()}", 300f, 75f, textPaint)
        canvas.drawText("Customer: ${settings.userName}", 300f, 90f, textPaint)

        // Divider
        paint.color = Color.LTGRAY
        canvas.drawLine(40f, 110f, 555f, 110f, paint)

        // Summary Calculations Box
        val totalMorning = entries.sumOf { it.morningLitres.toDouble() }.toFloat()
        val totalEvening = entries.sumOf { it.eveningLitres.toDouble() }.toFloat()
        val grandTotalLitres = totalMorning + totalEvening
        val billAmount = grandTotalLitres * settings.pricePerLitre

        paint.color = Color.parseColor("#EFF6FF") // Light Royal Blue Tint
        canvas.drawRect(40f, 125f, 555f, 195f, paint)

        textPaint.apply {
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#1E3A8A")
        }
        canvas.drawText("Summary Stats", 60f, 145f, textPaint)

        textPaint.apply {
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            color = Color.BLACK
        }
        canvas.drawText("Morning Total: $totalMorning L", 60f, 165f, textPaint)
        canvas.drawText("Evening Total: $totalEvening L", 60f, 180f, textPaint)
        canvas.drawText("Total Litres: $grandTotalLitres L", 220f, 165f, textPaint)
        canvas.drawText("Price per Litre: ₹${settings.pricePerLitre}", 220f, 180f, textPaint)

        // Grand Total visual anchor
        textPaint.apply {
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#16A34A") // Green
        }
        canvas.drawText("Total Amount: ₹$billAmount", 370f, 165f, textPaint)

        // Grid Header
        val startY = 220f
        paint.color = Color.parseColor("#1E3A8A")
        canvas.drawRect(40f, startY, 555f, startY + 25f, paint)

        textPaint.apply {
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.WHITE
        }
        canvas.drawText("Day", 55f, startY + 17f, textPaint)
        canvas.drawText("Date", 100f, startY + 17f, textPaint)
        canvas.drawText("Morning (L)", 190f, startY + 17f, textPaint)
        canvas.drawText("Evening (L)", 290f, startY + 17f, textPaint)
        canvas.drawText("Total (L)", 390f, startY + 17f, textPaint)
        canvas.drawText("Amount (₹)", 480f, startY + 17f, textPaint)

        // Entries List (maximum 31 items fits comfortably within remaining pageheight)
        var currentY = startY + 25f
        val sortedEntries = entries.sortedBy { it.date }

        textPaint.apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            color = Color.BLACK
        }

        val rowHeight = 16f
        sortedEntries.forEachIndexed { idx, item ->
            // Zebra striping
            if (idx % 2 == 1) {
                paint.color = Color.parseColor("#F9FAFB")
                canvas.drawRect(40f, currentY, 555f, currentY + rowHeight, paint)
            }

            // Row dividers
            paint.color = Color.parseColor("#F3F4F6")
            canvas.drawLine(40f, currentY + rowHeight, 555f, currentY + rowHeight, paint)

            val dateParts = item.date.split("-")
            val dayOfMonthStr = dateParts.lastOrNull() ?: ""

            // Formatting date to localized output
            val dateLabel = try {
                val d = LocalDate.parse(item.date)
                d.format(DateTimeFormatter.ofPattern("dd-MMM"))
            } catch (e: Exception) {
                item.date
            }

            canvas.drawText(dayOfMonthStr, 55f, currentY + 12f, textPaint)
            canvas.drawText(dateLabel, 100f, currentY + 12f, textPaint)
            canvas.drawText(item.morningLitres.toString(), 210f, currentY + 12f, textPaint)
            canvas.drawText(item.eveningLitres.toString(), 310f, currentY + 12f, textPaint)
            canvas.drawText(item.totalLitres.toString(), 410f, currentY + 12f, textPaint)
            
            val dailyAmount = item.totalLitres * settings.pricePerLitre
            canvas.drawText("₹$dailyAmount", 485f, currentY + 12f, textPaint)

            currentY += rowHeight
        }

        // Draw Table Outline
        paint.apply {
            color = Color.LTGRAY
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRect(40f, startY, 555f, currentY, paint)

        // Footer block
        textPaint.apply {
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            color = Color.GRAY
        }
        canvas.drawText("Thank you for using Milker App to log your deliveries. Prepared digitally.", 40f, 800f, textPaint)

        pdfDocument.finishPage(page)

        // Save PDF file in cache or files directory
        val fileName = "Invoice_Milker_${monthStr.replace("-", "_")}.pdf"
        val outputDirectory = File(context.cacheDir, "invoices").apply { mkdirs() }
        val pdfFile = File(outputDirectory, fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(pdfFile))
            pdfDocument.close()
            return pdfFile
        } catch (e: java.io.IOException) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }
    }
}
