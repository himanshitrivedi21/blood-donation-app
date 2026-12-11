package com.example.blooddonationapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HospitalReportPdfGenerator {

    fun generatePdf(context: Context, data: HospitalReportData): File? {

        Log.d("PDF_GEN", "Starting PDF generation...")
        Log.d("PDF_GEN", "Patient: ${data.patientName}")
        Log.d("PDF_GEN", "BP: ${data.bloodPressure}, HB: ${data.hemoglobin}")

        try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Paints
            val titlePaint = Paint().apply {
                color = Color.parseColor("#B71C1C")
                textSize = 22f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            val sectionPaint = Paint().apply {
                color = Color.parseColor("#D32F2F")
                textSize = 16f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val labelPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 12f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val valuePaint = Paint().apply {
                color = Color.BLACK
                textSize = 12f
                isAntiAlias = true
            }

            val linePaint = Paint().apply {
                color = Color.parseColor("#D32F2F")
                strokeWidth = 2f
            }

            val thinLinePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            val footerPaint = Paint().apply {
                color = Color.GRAY
                textSize = 9f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            val left = 40f
            val right = pageWidth - 40f
            val labelX = left + 10f
            val valueX = 230f
            var y = 40f

            // ===== TOP RED BAR =====
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 6f, Paint().apply {
                color = Color.parseColor("#B71C1C")
            })

            // ===== RED CROSS LOGO =====
            y = 50f
            val logoPaint = Paint().apply {
                color = Color.parseColor("#D32F2F")
                isAntiAlias = true
            }
            canvas.drawCircle(pageWidth / 2f, y, 22f, logoPaint)

            val crossPaint = Paint().apply {
                color = Color.WHITE
                strokeWidth = 4f
                isAntiAlias = true
            }
            canvas.drawLine(pageWidth / 2f, y - 13f, pageWidth / 2f, y + 13f, crossPaint)
            canvas.drawLine(pageWidth / 2f - 13f, y, pageWidth / 2f + 13f, y, crossPaint)

            // ===== TITLE =====
            y += 40f
            canvas.drawText("BLOOD DONATION REPORT", pageWidth / 2f, y, titlePaint)

            y += 20f
            val subPaint = Paint().apply {
                color = Color.GRAY
                textSize = 11f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("Hospital Medical Examination Report", pageWidth / 2f, y, subPaint)

            y += 15f
            canvas.drawLine(left, y, right, y, linePaint)

            // ===== REPORT META =====
            y += 22f
            canvas.drawText("Report Date:", labelX, y, labelPaint)
            canvas.drawText(currentDate, valueX, y, valuePaint)

            y += 20f
            canvas.drawText("Hospital:", labelX, y, labelPaint)
            canvas.drawText(data.hospitalName, valueX, y, valuePaint)

            y += 20f
            canvas.drawText("Request ID:", labelX, y, labelPaint)
            canvas.drawText(data.donationRequestId, valueX, y, valuePaint)

            y += 12f
            canvas.drawLine(left, y, right, y, thinLinePaint)

            // ===== PATIENT DETAILS =====
            y += 28f
            val sectionBg = Paint().apply { color = Color.parseColor("#FFEBEE") }
            canvas.drawRect(left, y - 16f, right, y + 5f, sectionBg)
            canvas.drawText("PATIENT / DONOR DETAILS", labelX, y, sectionPaint)

            y += 28f
            canvas.drawText("Full Name:", labelX, y, labelPaint)
            canvas.drawText(data.patientName, valueX, y, valuePaint)
            y += 22f
            canvas.drawLine(labelX, y - 4f, right - 10f, y - 4f, thinLinePaint)

            canvas.drawText("Age:", labelX, y, labelPaint)
            canvas.drawText(data.patientAge, valueX, y, valuePaint)
            y += 22f
            canvas.drawLine(labelX, y - 4f, right - 10f, y - 4f, thinLinePaint)

            canvas.drawText("Blood Group:", labelX, y, labelPaint)
            canvas.drawText(data.patientBloodGroup, valueX, y, valuePaint)
            y += 22f
            canvas.drawLine(labelX, y - 4f, right - 10f, y - 4f, thinLinePaint)

            canvas.drawText("Contact:", labelX, y, labelPaint)
            canvas.drawText(data.patientContact, valueX, y, valuePaint)
            y += 22f
            canvas.drawLine(labelX, y - 4f, right - 10f, y - 4f, thinLinePaint)

            canvas.drawText("Address:", labelX, y, labelPaint)
            canvas.drawText(data.patientAddress, valueX, y, valuePaint)
            y += 22f
            canvas.drawLine(labelX, y - 4f, right - 10f, y - 4f, thinLinePaint)

            // Reason
            if (data.reason.isNotEmpty()) {
                canvas.drawText("Reason:", labelX, y, labelPaint)
                canvas.drawText(data.reason, valueX, y, valuePaint)
                y += 22f
                canvas.drawLine(labelX, y - 4f, right - 10f, y - 4f, thinLinePaint)
            }

            y += 5f
            canvas.drawLine(left, y, right, y, thinLinePaint)

            // ===== MEDICAL RESULTS =====
            y += 28f
            canvas.drawRect(left, y - 16f, right, y + 5f, sectionBg)
            canvas.drawText("MEDICAL EXAMINATION RESULTS", labelX, y, sectionPaint)

            // Table Header
            y += 28f
            val tableHeaderBg = Paint().apply { color = Color.parseColor("#D32F2F") }
            val tableHeaderText = Paint().apply {
                color = Color.WHITE
                textSize = 12f
                isFakeBoldText = true
                isAntiAlias = true
            }
            canvas.drawRect(left, y - 16f, right, y + 5f, tableHeaderBg)
            canvas.drawText("Parameter", labelX, y, tableHeaderText)
            canvas.drawText("Value", 320f, y, tableHeaderText)
            canvas.drawText("Normal Range", 430f, y, tableHeaderText)

            val altBg = Paint().apply { color = Color.parseColor("#FFF5F5") }
            val normalPaint = Paint().apply {
                color = Color.GRAY
                textSize = 10f
                isAntiAlias = true
            }

            val rows = listOf(
                Triple("Blood Pressure", data.bloodPressure, "120/80 mmHg"),
                Triple("Hemoglobin", data.hemoglobin, "12.5-17.5 g/dL"),
                Triple("Pulse Rate", if (data.pulseRate.isEmpty()) "N/A" else data.pulseRate, "60-100 bpm"),
                Triple("Weight", if (data.weight.isEmpty()) "N/A" else data.weight, ">50 kg"),
                Triple("Temperature", if (data.temperature.isEmpty()) "N/A" else data.temperature, "97-99 F"),
                Triple("Blood Collected", if (data.bloodVolumeCollected.isEmpty()) "N/A" else data.bloodVolumeCollected, "350-450 mL")
            )

            rows.forEachIndexed { index, (param, value, normal) ->
                y += 22f
                if (index % 2 == 0) {
                    canvas.drawRect(left, y - 14f, right, y + 7f, altBg)
                }
                canvas.drawText(param, labelX, y, labelPaint)
                canvas.drawText(value, 320f, y, valuePaint)
                canvas.drawText(normal, 430f, y, normalPaint)
            }

            y += 10f
            canvas.drawLine(left, y, right, y, linePaint)

            // ===== NOTES =====
            if (data.notes.isNotEmpty()) {
                y += 25f
                canvas.drawRect(left, y - 16f, right, y + 5f, sectionBg)
                canvas.drawText("ADDITIONAL NOTES", labelX, y, sectionPaint)

                y += 22f
                canvas.drawText(data.notes, labelX, y, valuePaint)
            }

            // ===== FITNESS STATUS =====
            y += 30f
            canvas.drawLine(left, y, right, y, linePaint)
            y += 22f

            val statusPaint = Paint().apply {
                textSize = 14f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val hbValue = data.hemoglobin.replace("[^\\d.]".toRegex(), "").toFloatOrNull()
            val isFit = hbValue != null && hbValue >= 12.5f

            if (isFit) {
                statusPaint.color = Color.parseColor("#2E7D32")
                canvas.drawText("DONOR IS FIT FOR BLOOD DONATION", labelX, y, statusPaint)
            } else {
                statusPaint.color = Color.parseColor("#C62828")
                canvas.drawText("DONOR REQUIRES FURTHER EVALUATION", labelX, y, statusPaint)
            }

            // ===== SIGNATURE =====
            y += 50f
            val sigLinePaint = Paint().apply {
                color = Color.DKGRAY
                strokeWidth = 1f
            }
            canvas.drawLine(left, y, 200f, y, sigLinePaint)
            canvas.drawLine(380f, y, right, y, sigLinePaint)

            y += 15f
            val sigLabel = Paint().apply {
                color = Color.GRAY
                textSize = 10f
                isAntiAlias = true
            }
            canvas.drawText("Doctor's Signature", labelX, y, sigLabel)
            canvas.drawText("Hospital Stamp", 390f, y, sigLabel)

            // ===== FOOTER =====
            val footerY = pageHeight - 30f
            canvas.drawLine(left, footerY - 12f, right, footerY - 12f, linePaint)
            canvas.drawText(
                "Report from ${data.hospitalName} - Blood Donation App",
                pageWidth / 2f, footerY, footerPaint
            )
            canvas.drawText(
                "Generated on: $currentDate",
                pageWidth / 2f, footerY + 12f, footerPaint
            )

            // ===== SAVE FILE =====
            pdfDocument.finishPage(page)

            // Try multiple save locations
            var file: File? = null

            // Try 1: External files directory
            val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            if (docsDir != null) {
                if (!docsDir.exists()) docsDir.mkdirs()
                file = File(docsDir, "Report_${System.currentTimeMillis()}.pdf")
            }

            // Try 2: Cache directory
            if (file == null) {
                val cacheDir = context.cacheDir
                file = File(cacheDir, "Report_${System.currentTimeMillis()}.pdf")
            }

            Log.d("PDF_GEN", "Saving to: ${file?.absolutePath}")

            FileOutputStream(file!!).use { fos ->
                pdfDocument.writeTo(fos)
                fos.flush()
            }
            pdfDocument.close()

            Log.d("PDF_GEN", "PDF saved! Size: ${file.length()} bytes")
            Log.d("PDF_GEN", "File exists: ${file.exists()}")

            return file

        } catch (e: Exception) {
            Log.e("PDF_GEN", "PDF generation FAILED: ${e.message}")
            e.printStackTrace()
            return null
        }
    }
}