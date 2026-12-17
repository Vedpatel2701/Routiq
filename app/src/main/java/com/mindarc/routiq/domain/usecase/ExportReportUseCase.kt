package com.mindarc.routiq.domain.usecase

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.mindarc.routiq.domain.model.MonthlyReport
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter
import java.util.Locale

class ExportReportUseCase {

    fun generatePdfReport(context: Context, report: MonthlyReport): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 portrait size in points
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subTitlePaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 12f
        }
        val headerPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 11f
        }
        val cardBgPaint = Paint().apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }
        val cardBorderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        var y = 40f
        val margin = 40f

        // Title
        val monthStr = report.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
        canvas.drawText("ROUTIQ - Monthly Report", margin, y, titlePaint)
        y += 20f
        canvas.drawText("Period: $monthStr", margin, y, subTitlePaint)
        y += 30f

        // Financial Summary Box
        val boxHeight = 110f
        canvas.drawRoundRect(margin, y, 595f - margin, y + boxHeight, 12f, 12f, cardBgPaint)
        canvas.drawRoundRect(margin, y, 595f - margin, y + boxHeight, 12f, 12f, cardBorderPaint)

        var boxY = y + 25f
        canvas.drawText("FINANCIAL SUMMARY", margin + 15f, boxY, headerPaint)
        boxY += 22f
        canvas.drawText("Morning Sabha Fine: ₹%.2f".format(report.fineSummary.morningResult.totalFine), margin + 15f, boxY, textPaint)
        canvas.drawText("Evening Sabha Fine: ₹%.2f".format(report.fineSummary.eveningResult.totalFine), margin + 260f, boxY, textPaint)
        boxY += 20f
        canvas.drawText("Total Sabha Fine: ₹%.2f".format(report.fineSummary.totalSabhaFine), margin + 15f, boxY, textPaint)
        canvas.drawText("Breakfast Expenses: ₹%.2f".format(report.totalBreakfastExpense), margin + 260f, boxY, textPaint)
        boxY += 24f

        val totalPaint = Paint().apply {
            color = Color.parseColor("#0284C7")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("COMBINED TOTAL EXPENSE: ₹%.2f".format(report.combinedTotalExpense), margin + 15f, boxY, totalPaint)

        y += boxHeight + 30f

        // Attendance & Statistics Section
        canvas.drawText("ATTENDANCE STATISTICS", margin, y, headerPaint)
        y += 20f
        canvas.drawText("Overall Attendance: %.1f%%".format(report.fineSummary.overallAttendancePct), margin, y, textPaint)
        canvas.drawText("Morning Absences: ${report.fineSummary.morningResult.absentCount} (Rate: ₹%.0f/absent)".format(report.fineSummary.morningResult.finePerAbsence), margin + 250f, y, textPaint)
        y += 18f
        canvas.drawText("Evening Absences: ${report.fineSummary.eveningResult.absentCount} (Rate: ₹%.0f/absent)".format(report.fineSummary.eveningResult.finePerAbsence), margin + 250f, y, textPaint)
        y += 18f
        canvas.drawText("Breakfast Days: ${report.totalBreakfastDays} | Skipped: ${report.totalSkippedBreakfasts} | Leave: ${report.totalLeaveBreakfasts}", margin, y, textPaint)

        y += 35f

        pdfDocument.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val pdfFile = File(exportDir, "Routiq_Report_${report.yearMonth.format(DateTimeFormatter.ofPattern("yyyy_MM"))}.pdf")

        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return pdfFile
    }

    fun generateCsvReport(context: Context, report: MonthlyReport): File {
        val monthStr = report.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
        val csvBuilder = StringBuilder()

        csvBuilder.append("ROUTIQ MONTHLY REPORT - $monthStr\n\n")
        csvBuilder.append("SUMMARY\n")
        csvBuilder.append("Overall Attendance Pct,%.1f%%\n".format(report.fineSummary.overallAttendancePct))
        csvBuilder.append("Morning Fine Rate,₹%.2f per absence\n".format(report.fineSummary.morningResult.finePerAbsence))
        csvBuilder.append("Morning Absences,${report.fineSummary.morningResult.absentCount}\n")
        csvBuilder.append("Morning Total Fine,₹%.2f\n".format(report.fineSummary.morningResult.totalFine))
        csvBuilder.append("Evening Fine Rate,₹%.2f per absence\n".format(report.fineSummary.eveningResult.finePerAbsence))
        csvBuilder.append("Evening Absences,${report.fineSummary.eveningResult.absentCount}\n")
        csvBuilder.append("Evening Total Fine,₹%.2f\n".format(report.fineSummary.eveningResult.totalFine))
        csvBuilder.append("Total Sabha Fine,₹%.2f\n".format(report.fineSummary.totalSabhaFine))
        csvBuilder.append("Breakfast Days,${report.totalBreakfastDays}\n")
        csvBuilder.append("Skipped Breakfasts,${report.totalSkippedBreakfasts}\n")
        csvBuilder.append("Leave Breakfasts,${report.totalLeaveBreakfasts}\n")
        csvBuilder.append("Total Breakfast Expenses,₹%.2f\n".format(report.totalBreakfastExpense))
        csvBuilder.append("COMBINED TOTAL EXPENSE,₹%.2f\n\n".format(report.combinedTotalExpense))

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val csvFile = File(exportDir, "Routiq_Report_${report.yearMonth.format(DateTimeFormatter.ofPattern("yyyy_MM"))}.csv")

        csvFile.writeText(csvBuilder.toString())
        return csvFile
    }

    fun getShareIntent(context: Context, file: File, mimeType: String): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
