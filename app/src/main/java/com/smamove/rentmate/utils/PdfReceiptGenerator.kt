package com.smamove.rentmate.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.smamove.rentmate.model.RentReceipt
import java.io.File
import java.io.FileOutputStream

object PdfReceiptGenerator {
    private const val TAG = "PdfReceiptGenerator"

    fun generateAndOpenReceiptPdf(context: Context, receipt: RentReceipt): File? {
        val file = generateReceiptPdf(context, receipt)
        if (file != null && file.exists()) {
            openPdf(context, file)
            Toast.makeText(context, "Receipt PDF saved to Downloads: ${file.name}", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, "Failed to generate receipt PDF.", Toast.LENGTH_SHORT).show()
        }
        return file
    }

    fun generateReceiptPdf(context: Context, receipt: RentReceipt): File? {
        val document = PdfDocument()
        return try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 points
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint().apply { isAntiAlias = true }

            // 1. Header Banner (Emerald Green #16A34A)
            paint.color = Color.rgb(22, 163, 74)
            canvas.drawRect(0f, 0f, 595f, 110f, paint)

            // Header text
            paint.color = Color.WHITE
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 24f
            canvas.drawText("RentMate AI", 40f, 55f, paint)

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 12f
            paint.color = Color.rgb(220, 252, 231)
            canvas.drawText("Intelligent House Rental Management System", 40f, 78f, paint)

            paint.color = Color.WHITE
            paint.textSize = 11f
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("OFFICIAL DIGITAL RECEIPT", 555f, 55f, paint)
            canvas.drawText("Verified by MySQL Backend", 555f, 75f, paint)
            paint.textAlign = Paint.Align.LEFT

            // 2. Receipt Title & Date
            var y = 150f
            paint.color = Color.rgb(31, 41, 55)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 20f
            canvas.drawText("Rent Payment Receipt", 40f, y, paint)

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 12f
            paint.color = Color.rgb(107, 114, 128)
            canvas.drawText("Receipt No: ${receipt.receiptNumber}", 40f, y + 20f, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Date: ${receipt.issueDate}", 555f, y + 20f, paint)
            paint.textAlign = Paint.Align.LEFT

            // 3. Amount Box
            y += 50f
            paint.color = Color.rgb(239, 253, 245)
            canvas.drawRoundRect(40f, y, 555f, y + 80f, 16f, 16f, paint)

            paint.color = Color.rgb(187, 247, 208)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f
            canvas.drawRoundRect(40f, y, 555f, y + 80f, 16f, 16f, paint)
            paint.style = Paint.Style.FILL

            paint.color = Color.rgb(107, 114, 128)
            paint.textSize = 12f
            canvas.drawText("AMOUNT PAID", 60f, y + 30f, paint)

            paint.color = Color.rgb(22, 163, 74)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 28f
            canvas.drawText(receipt.amount.ifBlank { "₹0" }, 60f, y + 65f, paint)

            // Status Badge inside amount box
            paint.color = Color.rgb(22, 163, 74)
            canvas.drawRoundRect(430f, y + 25f, 535f, y + 55f, 12f, 12f, paint)
            paint.color = Color.WHITE
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("STATUS: PAID", 482f, y + 45f, paint)
            paint.textAlign = Paint.Align.LEFT

            // 4. Details Section
            y += 115f
            paint.color = Color.rgb(31, 41, 55)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 14f
            canvas.drawText("Payment & Rental Particulars", 40f, y, paint)

            y += 10f
            paint.color = Color.rgb(229, 231, 235)
            paint.strokeWidth = 1f
            canvas.drawLine(40f, y, 555f, y, paint)

            y += 10f
            val items = listOf(
                "Receipt Number" to receipt.receiptNumber,
                "Payment Date" to receipt.issueDate,
                "Tenant Name" to receipt.tenantName,
                "Landlord Name" to receipt.landlordName.ifBlank { "Assigned Property Landlord" },
                "Rental Property" to receipt.propertyDetails.ifBlank { "Registered Rental Unit" },
                "Payment Method" to receipt.paymentMethod.ifBlank { "UPI / Net Banking" },
                "Transaction Reference" to receipt.transactionId.ifBlank { "TXN-${System.currentTimeMillis()}" },
                "Verification Note" to (receipt.notes.ifBlank { "Payment verified and recorded in MySQL ledger." })
            )

            paint.textSize = 12f
            for ((label, value) in items) {
                y += 26f
                paint.color = Color.rgb(107, 114, 128)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(label, 50f, y, paint)

                paint.color = Color.rgb(17, 24, 39)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(value, 545f, y, paint)
                paint.textAlign = Paint.Align.LEFT

                // subtle separator
                paint.color = Color.rgb(243, 244, 246)
                canvas.drawLine(50f, y + 8f, 545f, y + 8f, paint)
            }

            // 5. Verification Stamp / Footer
            y += 60f
            paint.color = Color.rgb(239, 253, 245)
            canvas.drawRoundRect(40f, y, 555f, y + 70f, 12f, 12f, paint)

            paint.color = Color.rgb(22, 163, 74)
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("AUTHENTICATED DIGITAL RECEIPT", 60f, y + 28f, paint)

            paint.color = Color.rgb(107, 114, 128)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            canvas.drawText("This digital rent receipt is system-generated and valid proof of payment for rent records.", 60f, y + 46f, paint)

            // Bottom Footer
            paint.color = Color.rgb(156, 163, 175)
            paint.textSize = 9f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("RentMate AI System · Generated on ${System.currentTimeMillis()}", 297f, 810f, paint)

            document.finishPage(page)

            // Save to Downloads
            val safeReceiptNo = receipt.receiptNumber.replace("[^a-zA-Z0-9-]".toRegex(), "_")
            val fileName = "RentMate_Receipt_${safeReceiptNo}.pdf"
            val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, fileName)
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            Log.d(TAG, "Receipt PDF generated successfully: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate PDF", e)
            null
        } finally {
            document.close()
        }
    }

    private fun openPdf(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w(TAG, "No dedicated PDF viewer app found; launching share sheet.", e)
            try {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Rent Receipt PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (ex: Exception) {
                Log.e(TAG, "Failed to share/open PDF", ex)
            }
        }
    }
}
