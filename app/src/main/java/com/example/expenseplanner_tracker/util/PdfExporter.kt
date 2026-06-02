package com.example.expenseplanner_tracker.util

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.annotation.RequiresApi
import com.example.expenseplanner_tracker.R
import com.example.expenseplanner_tracker.model.ExpenseCategory
import com.example.expenseplanner_tracker.model.Transaction
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.model.displayNameRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.toColorInt

object PdfExporter {

    private const val PAGE_WIDTH = 595 // A4 Width in points
    private const val PAGE_HEIGHT = 842 // A4 Height in points
    private const val MARGIN = 40f
    private const val BOTTOM_LIMIT = 780f

    @SuppressLint("DefaultLocale")
    fun exportMonthlyData(
        context: Context,
        uri: Uri,
        transactions: List<Transaction>,
        month: Int,
        year: Int,
        totalIncome: Double,
        totalExpenses: Double,
        totalSavings: Double,
        livingExpenses: Double,
        entertainmentExpenses: Double,
        householdExpenses: Double,
        otherExpenses: Double
    ): Boolean {
        var outputStream: java.io.OutputStream? = null
        val document = PdfDocument()

        try {
            val contentResolver = context.contentResolver
            val pfd = contentResolver.openFileDescriptor(uri, "w") ?: return false
            val fos = java.io.FileOutputStream(pfd.fileDescriptor)
            outputStream = fos

            val monthCalendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.MONTH, month)
            }
            val monthStrLong = monthCalendar.getDisplayName(java.util.Calendar.MONTH, java.util.Calendar.LONG, Locale.getDefault()) ?: ""
            val monthStr = "$monthStrLong $year"

            // Setup paints
            val titlePaint = Paint().apply {
                color = "#FFFFFF".toColorInt()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 14f
                isAntiAlias = true
            }

            val subtitlePaint = Paint().apply {
                color = "#6359E9".toColorInt()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 14f
                isAntiAlias = true
            }

            val headerLabelPaint = Paint().apply {
                color = "#606D8A".toColorInt()
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                textSize = 9f
                isAntiAlias = true
            }

            val headerValPaint = Paint().apply {
                color = "#0C0F17".toColorInt()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 14f
                isAntiAlias = true
            }

            val textPaint = Paint().apply {
                color = "#1F2937".toColorInt()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textSize = 9f
                isAntiAlias = true
            }

            val boldTextPaint = Paint().apply {
                color = "#1F2937".toColorInt()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 9f
                isAntiAlias = true
            }

            val tableHeaderPaint = Paint().apply {
                color = "#4B5563".toColorInt()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 9f
                isAntiAlias = true
            }

            val linePaint = Paint().apply {
                color = "#E5E7EB".toColorInt()
                strokeWidth = 1f
                style = Paint.Style.STROKE
            }

            val fillPaint = Paint().apply {
                style = Paint.Style.FILL
            }

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            var currentY = 50f

            // --- PAGE 1 HEADER ---
            // Draw indigo top banner
            fillPaint.color = "#6359E9".toColorInt()
            val bannerRect = RectF(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 50f)
            canvas.drawRoundRect(bannerRect, 8f, 8f, fillPaint)

            canvas.drawText(context.getString(R.string.monthly_financial_report), MARGIN + 15f, currentY + 30f, titlePaint)

            currentY += 65f

            // Draw Document Info Metadata
            canvas.drawText(context.getString(R.string.report_period), MARGIN, currentY, headerLabelPaint)
            //canvas.drawText("GENERATED ON", PAGE_WIDTH - MARGIN - 120f, currentY, headerLabelPaint)

            currentY += 14f
            canvas.drawText(monthStr.uppercase(), MARGIN, currentY, headerValPaint)
            //val currentDateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            //canvas.drawText(currentDateStr, PAGE_WIDTH - MARGIN - 120f, currentY, headerValPaint)

            currentY += 25f

            // Separator Line
            canvas.drawLine(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY, linePaint)

            currentY += 15f

            // --- FINANCIAL SUMMARY CARDS (2x2 Grid) ---
            val cardW = (PAGE_WIDTH - 2 * MARGIN - 15f) / 2
            val cardH = 50f

            // 1. Total Income (Top-Left)
            drawSummaryCard(
                canvas = canvas,
                x = MARGIN,
                y = currentY,
                width = cardW,
                height = cardH,
                title = context.getString(R.string.pdf_total_income),
                value = String.format("₹%,.2f", totalIncome),
                bgColor = "#E6F4EA", // Light Green
                textColor = "#137333", // Dark Green
                fillPaint = fillPaint,
                textPaint = textPaint,
                boldPaint = boldTextPaint
            )

            // 2. Total Expenses (Top-Right)
            drawSummaryCard(
                canvas = canvas,
                x = MARGIN + cardW + 15f,
                y = currentY,
                width = cardW,
                height = cardH,
                title = context.getString(R.string.pdf_total_expenses),
                value = String.format("₹%,.2f", totalExpenses),
                bgColor = "#FCE8E6", // Light Red
                textColor = "#C5221F", // Dark Red
                fillPaint = fillPaint,
                textPaint = textPaint,
                boldPaint = boldTextPaint
            )

            currentY += cardH + 12f

            // 3. Total Savings (Bottom-Left)
            drawSummaryCard(
                canvas = canvas,
                x = MARGIN,
                y = currentY,
                width = cardW,
                height = cardH,
                title = context.getString(R.string.pdf_total_savings),
                value = String.format("₹%,.2f", totalSavings),
                bgColor = "#FEF7E0", // Light Orange
                textColor = "#B06000", // Dark Orange
                fillPaint = fillPaint,
                textPaint = textPaint,
                boldPaint = boldTextPaint
            )

            // 4. Net Balance (Bottom-Right)
            val netBalance = totalIncome - totalExpenses - totalSavings
            val netBg = if (netBalance >= 0) "#EEF0FC" else "#FCE8E6"
            val netText = if (netBalance >= 0) "#6359E9" else "#C5221F"
            drawSummaryCard(
                canvas = canvas,
                x = MARGIN + cardW + 15f,
                y = currentY,
                width = cardW,
                height = cardH,
                title = context.getString(R.string.pdf_net_balance),
                value = String.format("₹%,.2f", netBalance),
                bgColor = netBg,
                textColor = netText,
                fillPaint = fillPaint,
                textPaint = textPaint,
                boldPaint = boldTextPaint
            )

            currentY += cardH + 25f

            // Separator Line
            canvas.drawLine(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY, linePaint)

            currentY += 15f

            // --- CATEGORY BREAKDOWN TABLE ---
            canvas.drawText(context.getString(R.string.pdf_category_breakdown), MARGIN, currentY, subtitlePaint)
            currentY += 15f

            // Draw Category Table Header
            fillPaint.color = "#F3F4F6".toColorInt()
            canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 18f, fillPaint)

            canvas.drawText(context.getString(R.string.classification_group), MARGIN + 10f, currentY + 12f, tableHeaderPaint)
            canvas.drawText(context.getString(R.string.pdf_spent_amount), MARGIN + 250f, currentY + 12f, tableHeaderPaint)
            canvas.drawText(context.getString(R.string.pdf_percent_of_total), PAGE_WIDTH - MARGIN - 120f, currentY + 12f, tableHeaderPaint)

            currentY += 18f

            val categoryData = listOf(
                Pair(context.getString(ExpenseCategory.LIVING_EXPENSES.displayNameRes), livingExpenses),
                Pair(context.getString(ExpenseCategory.ENTERTAINMENT.displayNameRes), entertainmentExpenses),
                Pair(context.getString(ExpenseCategory.HOUSEHOLD_EXPENSES.displayNameRes), householdExpenses),
                Pair(context.getString(ExpenseCategory.SAVINGS.displayNameRes), totalSavings),
                Pair(context.getString(ExpenseCategory.OTHERS.displayNameRes), otherExpenses)
            ).filter { it.second > 0 }

            if (categoryData.isEmpty()) {
                canvas.drawText(context.getString(R.string.pdf_no_transactions), MARGIN + 10f, currentY + 15f, textPaint)
                currentY += 25f
            } else {
                val totalForPercent = totalExpenses.coerceAtLeast(1.0)
                categoryData.forEach { (catName, amount) ->
                    canvas.drawLine(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY, linePaint)
                    canvas.drawText(catName, MARGIN + 10f, currentY + 13f, textPaint)
                    canvas.drawText(String.format("₹%,.2f", amount), MARGIN + 250f, currentY + 13f, textPaint)
                    
                    val percent = (amount / totalForPercent) * 100.0
                    canvas.drawText(String.format("%.1f%%", percent), PAGE_WIDTH - MARGIN - 120f, currentY + 13f, textPaint)
                    currentY += 18f
                }
            }

            currentY += 20f

            // Separator Line
            canvas.drawLine(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY, linePaint)

            currentY += 15f

            // --- TRANSACTION DETAILS TABLE ---
            canvas.drawText(context.getString(R.string.pdf_transaction_details), MARGIN, currentY, subtitlePaint)
            currentY += 15f

            // Define Table columns
            // Date(75) | Title(175) | Type(60) | Category/Details(110) | Amount(95) -> Total = 515
            val colDateX = MARGIN
            val colTitleX = MARGIN + 75f
            val colTypeX = MARGIN + 250f
            val colCatX = MARGIN + 310f
            val colAmtX = PAGE_WIDTH - MARGIN // Right aligned

            fun drawTableHeader(c: Canvas, y: Float) {
                fillPaint.color = "#F3F4F6".toColorInt()
                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 18f, fillPaint)
                c.drawText(context.getString(R.string.pdf_col_date), colDateX + 5f, y + 12f, tableHeaderPaint)
                c.drawText(context.getString(R.string.pdf_col_title), colTitleX, y + 12f, tableHeaderPaint)
                c.drawText(context.getString(R.string.pdf_col_type), colTypeX, y + 12f, tableHeaderPaint)
                c.drawText(context.getString(R.string.pdf_col_category_detail), colCatX, y + 12f, tableHeaderPaint)
                
                val amtPaint = Paint(tableHeaderPaint).apply { textAlign = Paint.Align.RIGHT }
                c.drawText(context.getString(R.string.pdf_col_amount), colAmtX - 5f, y + 12f, amtPaint)
            }

            drawTableHeader(canvas, currentY)
            currentY += 18f

            val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

            transactions.forEachIndexed { index, tx ->
                // Check if we need to paginate
                if (currentY + 20f > BOTTOM_LIMIT) {
                    // Draw Footer on current page
                    drawFooter(canvas, context, pageNumber)
                    document.finishPage(page)

                    // Start new page
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas

                    currentY = 50f
                    // Draw mini header for page continuation
                    val detailsCont = "${context.getString(R.string.pdf_transaction_details)}..."
                    canvas.drawText(detailsCont, MARGIN, currentY, subtitlePaint)
                    currentY += 15f

                    drawTableHeader(canvas, currentY)
                    currentY += 18f
                }

                // Zebra striping
                if (index % 2 == 1) {
                    fillPaint.color = "#F9FAFB".toColorInt()
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 18f, fillPaint)
                }

                val formattedDate = dateFormatter.format(Date(tx.date))
                canvas.drawText(formattedDate, colDateX + 5f, currentY + 12f, textPaint)

                // Truncate title if it's too long
                var titleText = tx.title
                val titleWidth = colTypeX - colTitleX - 10f
                val titleCharCount = textPaint.breakText(titleText, 0, titleText.length, true, titleWidth, null)
                if (titleCharCount < titleText.length) {
                    titleText = titleText.substring(0, (titleCharCount - 3).coerceAtLeast(1)) + "..."
                }
                canvas.drawText(titleText, colTitleX, currentY + 12f, textPaint)

                // Type details
                canvas.drawText(context.getString(tx.type.displayNameRes), colTypeX, currentY + 12f, textPaint)

                // Category or Source/Goal details
                val detailText = when (tx.type) {
                    TransactionType.INCOME -> tx.sourceOrGoal ?: context.getString(R.string.income)
                    TransactionType.EXPENSE -> tx.category?.let { context.getString(it.displayNameRes) } ?: context.getString(R.string.expense)
                    TransactionType.SAVING -> tx.sourceOrGoal ?: context.getString(R.string.saving)
                }
                var catText = detailText
                val catWidth = colAmtX - colCatX - 90f
                val catCharCount = textPaint.breakText(catText, 0, catText.length, true, catWidth, null)
                if (catCharCount < catText.length) {
                    catText = catText.substring(0, (catCharCount - 3).coerceAtLeast(1)) + "..."
                }
                canvas.drawText(catText, colCatX, currentY + 12f, textPaint)

                // Amount coloring
                val prefix = when (tx.type) {
                    TransactionType.INCOME -> "+"
                    TransactionType.EXPENSE -> "-"
                    TransactionType.SAVING -> "+"
                }
                val colorHex = when (tx.type) {
                    TransactionType.INCOME -> "#10B981" // Green
                    TransactionType.EXPENSE -> "#EF4444" // Red
                    TransactionType.SAVING -> "#10B981" // Green
                }

                val amtPaint = Paint(boldTextPaint).apply {
                    color = colorHex.toColorInt()
                    textAlign = Paint.Align.RIGHT
                }
                val amtStr = String.format("%s₹%,.2f", prefix, tx.amount)
                canvas.drawText(amtStr, colAmtX - 5f, currentY + 12f, amtPaint)

                currentY += 18f
            }

            // Draw footer on final page
            drawFooter(canvas, context, pageNumber)
            document.finishPage(page)

            // Write PDF
            if (outputStream != null) {
                document.writeTo(outputStream)
            }
            return true

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            try {
                outputStream?.close()
            } catch (e: Exception) {
                // ignore
            }
            document.close()
        }
    }

    private fun drawSummaryCard(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        title: String,
        value: String,
        bgColor: String,
        textColor: String,
        fillPaint: Paint,
        textPaint: Paint,
        boldPaint: Paint
    ) {
        val cardRect = RectF(x, y, x + width, y + height)
        fillPaint.color = bgColor.toColorInt()
        canvas.drawRoundRect(cardRect, 6f, 6f, fillPaint)

        // Draw card border
        val borderPaint = Paint().apply {
            color = "#E5E7EB".toColorInt()
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }
        canvas.drawRoundRect(cardRect, 6f, 6f, borderPaint)

        // Draw card title
        val titleColorPaint = Paint(textPaint).apply {
            color = "#4B5563".toColorInt()
            textSize = 8f
        }
        canvas.drawText(title, x + 10f, y + 18f, titleColorPaint)

        // Draw card value
        val valColorPaint = Paint(boldPaint).apply {
            color = textColor.toColorInt()
            textSize = 12f
        }
        canvas.drawText(value, x + 10f, y + 36f, valColorPaint)
    }

    private fun drawFooter(canvas: Canvas, context: Context, pageNumber: Int) {
        val footerPaint = Paint().apply {
            color = "#9CA3AF".toColorInt()
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textSize = 8f
            isAntiAlias = true
        }

        val footerLinePaint = Paint().apply {
            color = "#E5E7EB".toColorInt()
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }

        canvas.drawLine(MARGIN, 800f, PAGE_WIDTH - MARGIN, 800f, footerLinePaint)
        canvas.drawText(context.getString(R.string.pdf_footer_text), MARGIN, 815f, footerPaint)
        
        val pageText = "${context.getString(R.string.pdf_page)} $pageNumber"
        val textWidth = footerPaint.measureText(pageText)
        canvas.drawText(pageText, PAGE_WIDTH - MARGIN - textWidth, 815f, footerPaint)
    }
}
