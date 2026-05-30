package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.Invoice
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfInvoiceGenerator {
    fun generateReceiptPdf(context: Context, invoice: Invoice, lang: String): File? {
        val width = 300
        val itemsCount = invoice.items.size
        val height = 370 + (itemsCount * 25) + 120

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 13f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val boldPaint = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        var y = 30f

        // Draw header
        canvas.drawText("--- SMART POS ---", (width / 2).toFloat(), y, titlePaint)
        y += 20f

        val subtitle = if (lang == "ar") "فاتورة مبيعات مبسطة" else "Simplified Tax Invoice"
        canvas.drawText(subtitle, (width / 2).toFloat(), y, Paint(titlePaint).apply { textSize = 11f })
        y += 20f

        // Draw Store Info
        textPaint.textAlign = Paint.Align.CENTER
        val vatNoStr = if (lang == "ar") "الرقم الضريبي: ٣١٠١٢٣٤٥٦٧٠٠٠٠٣" else "VAT NO: 310123456700003"
        canvas.drawText(vatNoStr, (width / 2).toFloat(), y, textPaint)
        y += 15f

        val addressStr = if (lang == "ar") "المملكة العربية السعودية، الرياض" else "Riyadh, Saudi Arabia"
        canvas.drawText(addressStr, (width / 2).toFloat(), y, textPaint)
        y += 15f

        // Draw separator
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("=================================", 10f, y, textPaint)
        y += 15f

        // Invoice Details
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val formattedDate = sdf.format(Date(invoice.timestamp))

        canvas.drawText("${if (lang == "ar") "رقم الفاتورة:" else "Inv No:"} ${invoice.invoiceNumber}", 15f, y, boldPaint)
        y += 15f
        canvas.drawText("${if (lang == "ar") "التاريخ:" else "Date:"} $formattedDate", 15f, y, textPaint)
        y += 15f
        if (!invoice.customerName.isNullOrEmpty()) {
            canvas.drawText("${if (lang == "ar") "العميل:" else "Customer:"} ${invoice.customerName}", 15f, y, textPaint)
            y += 15f
        }
        val pMethodTranslated = if (invoice.paymentMethod == "Cash") {
            if (lang == "ar") "نقدي" else "Cash"
        } else {
            if (lang == "ar") "شبكة / بطاقة" else "Card"
        }
        canvas.drawText("${if (lang == "ar") "طريقة الدفع:" else "Payment:"} $pMethodTranslated", 15f, y, textPaint)
        y += 15f

        // separator
        canvas.drawText("---------------------------------", 10f, y, textPaint)
        y += 15f

        // Items Header
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(if (lang == "ar") "المنتج" else "Item", 15f, y, boldPaint)

        val priceHeaderPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(if (lang == "ar") "سعر" else "Price", 180f, y, priceHeaderPaint)
        canvas.drawText(if (lang == "ar") "الكمية" else "Qty", 230f, y, priceHeaderPaint)
        canvas.drawText(if (lang == "ar") "المجموع" else "Total", 285f, y, priceHeaderPaint)
        y += 15f

        canvas.drawText("---------------------------------", 10f, y, textPaint)
        y += 15f

        // Draw items
        textPaint.textAlign = Paint.Align.LEFT
        for (item in invoice.items) {
            val itemName = if (lang == "ar") item.nameAr else item.nameEn
            val nameToShow = if (itemName.length > 20) itemName.substring(0, 18) + ".." else itemName
            canvas.drawText(nameToShow, 15f, y, textPaint)

            val rightAlignPaint = Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(String.format(Locale.US, "%.2f", item.price), 180f, y, rightAlignPaint)
            canvas.drawText("x${item.quantity}", 230f, y, rightAlignPaint)
            canvas.drawText(String.format(Locale.US, "%.2f", item.price * item.quantity), 285f, y, rightAlignPaint)
            y += 20f
        }

        canvas.drawText("---------------------------------", 10f, y, textPaint)
        y += 15f

        // Accounting totals
        val labelAlignPaint = Paint(textPaint).apply { textAlign = Paint.Align.LEFT }
        val valAlignPaint = Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }

        val subtotal = invoice.totalAmount / 1.15
        val taxVal = invoice.totalAmount - subtotal

        canvas.drawText(if (lang == "ar") "الإجمالي الخاضع للضريبة:" else "Taxable Amount:", 15f, y, labelAlignPaint)
        canvas.drawText(String.format(Locale.US, "%.2f", subtotal), 285f, y, valAlignPaint)
        y += 15f

        canvas.drawText(if (lang == "ar") "ضريبة القيمة المضافة ومصاريفها (١٥٪):" else "VAT (15%):", 15f, y, labelAlignPaint)
        canvas.drawText(String.format(Locale.US, "%.2f", taxVal), 285f, y, valAlignPaint)
        y += 15f

        // Total
        val largeBoldName = Paint(boldPaint).apply { textAlign = Paint.Align.LEFT; textSize = 10f }
        val largeBoldVal = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT; textSize = 10f }
        canvas.drawText(if (lang == "ar") "الإجمالي الكلي شامل الضريبة:" else "Total Amount (Incl. VAT):", 15f, y, largeBoldName)
        canvas.drawText(String.format(Locale.US, "%.2f %s", invoice.totalAmount, if (lang == "ar") "ريال" else "SAR"), 285f, y, largeBoldVal)
        y += 20f

        canvas.drawText(if (lang == "ar") "المبلغ المقبوض من العميل:" else "Tendered Cash Amount:", 15f, y, labelAlignPaint)
        canvas.drawText(String.format(Locale.US, "%.2f", invoice.paidAmount), 285f, y, valAlignPaint)
        y += 15f

        canvas.drawText(if (lang == "ar") "مبلغ الباقي المراد إعادته:" else "Remaining Change Due:", 15f, y, labelAlignPaint)
        canvas.drawText(String.format(Locale.US, "%.2f", invoice.changeAmount), 285f, y, valAlignPaint)
        y += 20f

        canvas.drawText("=================================", 10f, y, textPaint)
        y += 15f

        // Footer Message
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(if (lang == "ar") "نشكركم على ثقتكم الغالية!" else "Thank you for your business!", (width / 2).toFloat(), y, boldPaint)
        y += 15f

        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(if (lang == "ar") "نقاط البيع الذكية - تطبيق متكامل ومترابط" else "Smart POS - All-In-One Solution", (width / 2).toFloat(), y, textPaint)

        pdfDocument.finishPage(page)

        val cacheDir = context.cacheDir
        val receiptFile = File(cacheDir, "receipt_${invoice.invoiceNumber}.pdf")

        return try {
            val fos = FileOutputStream(receiptFile)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()
            receiptFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }
}
