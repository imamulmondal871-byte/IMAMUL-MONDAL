package com.example.data.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.model.InvoiceRecord
import com.example.data.model.MarketplaceOrder
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.formatSouthAsianPrice
import com.example.ui.i18n.AppStrings
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoicePdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    fun fromOrder(order: MarketplaceOrder): InvoiceRecord {
        val parts = order.listingTitle.trim().split(" ", limit = 2)
        val brand = parts.firstOrNull().orEmpty().ifBlank { "Mobile" }
        val model = parts.getOrNull(1).orEmpty().ifBlank { order.listingTitle }
        val qty = order.quantity.coerceAtLeast(1L)
        val unit = if (order.unitPrice > 0L) order.unitPrice else (order.price / qty).coerceAtLeast(1L)
        val subtotal = unit * qty
        val discount = order.discountAmount.coerceIn(0L, subtotal)
        val gstAmt = order.gstAmount.coerceAtLeast(0L)
        val total = if (order.finalTotal > 0L) order.finalTotal else order.price
        val invNo = order.invoiceNumber?.takeIf { it.isNotBlank() }
            ?: "MB-ORD-${order.id.takeLast(6).uppercase()}"

        return InvoiceRecord(
            id = order.id,
            invoiceNumber = invNo,
            issuerId = order.sellerId,
            issuerName = order.sellerName,
            shopName = order.sellerName,
            orderId = order.id,
            listingId = order.listingId,
            buyerId = order.buyerId,
            brand = brand,
            model = model,
            customerName = order.buyerName,
            customerPhone = order.contactPhone,
            customerAddress = buildString {
                if (!order.deliveryAddress.isNullOrBlank()) append("${order.deliveryAddress}, ")
                append(order.deliveryCity)
            },
            country = order.country,
            currency = order.currency,
            quantity = qty,
            unitPrice = unit,
            subtotal = subtotal,
            discountAmount = discount,
            gstRatePct = order.gstRatePct,
            gstAmount = gstAmt,
            finalTotal = total,
            paymentMethod = order.paymentMethod,
            paymentStatus = order.paymentStatus,
            paymentReference = order.paymentReference,
            notes = order.buyerNote,
            createdAt = order.createdAt
        )
    }

    fun generatePdfFile(context: Context, invoice: InvoiceRecord, strings: AppStrings): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeName = invoice.invoiceNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "$safeName.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        drawInvoicePage(page.canvas, invoice, strings)
        doc.finishPage(page)

        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()
        return file
    }

    fun openOrSharePdf(
        context: Context,
        invoice: InvoiceRecord,
        strings: AppStrings,
        shareDirectly: Boolean
    ): Result<Uri> {
        return try {
            val file = generatePdfFile(context, invoice, strings)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = if (shareDirectly) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "${strings.invoiceLabel} ${invoice.invoiceNumber}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            val chooser = Intent.createChooser(
                intent,
                if (shareDirectly) strings.shareInvoicePdf else strings.openInvoicePdf
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(uri)
        } catch (e: Exception) {
            Log.e("InvoicePdfGenerator", "Failed to export PDF invoice", e)
            Result.failure(e)
        }
    }

    private fun drawInvoicePage(canvas: Canvas, invoice: InvoiceRecord, s: AppStrings) {
        val headerBg = Paint().apply { color = Color.rgb(13, 21, 25) }
        val cardBg = Paint().apply { color = Color.rgb(245, 247, 249) }
        val accentBg = Paint().apply { color = Color.rgb(19, 107, 66) }
        val linePaint = Paint().apply {
            color = Color.rgb(210, 218, 224)
            strokeWidth = 1f
        }
        val whiteTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(190, 210, 215)
            textSize = 11f
        }
        val mintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 212, 191)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 11f
        }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(217, 119, 6)
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Top Header Band
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 118f, headerBg)
        canvas.drawText(
            invoice.shopName?.takeIf { it.isNotBlank() } ?: s.appName,
            MARGIN,
            46f,
            whiteTitlePaint
        )
        canvas.drawText(
            "${s.appName} · ${s.countryName(invoice.parsedCountry)} (${invoice.currency})",
            MARGIN,
            66f,
            mintPaint
        )
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            .format(invoice.createdAt?.toDate() ?: Date())
        canvas.drawText("${s.invoiceDateLabel}: $dateStr", MARGIN, 86f, whiteSubPaint)

        // Right-side TAX INVOICE label
        val rightX = PAGE_WIDTH - MARGIN - 165f
        canvas.drawText(s.taxInvoiceHeader, rightX, 46f, whiteTitlePaint)
        canvas.drawText("#${invoice.invoiceNumber}", rightX, 68f, mintPaint)
        canvas.drawText("${s.sellerPrefix}: ${invoice.issuerName}", rightX, 88f, whiteSubPaint)

        // Customer Section
        var y = 144f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 78f, cardBg)
        canvas.drawText(s.billToCustomerTitle, MARGIN + 12f, y + 20f, boldPaint)
        canvas.drawText("${s.customerNameLabel}: ${invoice.customerName}", MARGIN + 12f, y + 38f, bodyPaint)
        canvas.drawText("${s.customerPhoneLabel}: ${invoice.customerPhone}", MARGIN + 12f, y + 54f, bodyPaint)
        if (!invoice.customerAddress.isNullOrBlank()) {
            canvas.drawText("${s.orderAddressLabel.removeSuffix(" *")}: ${invoice.customerAddress}", MARGIN + 12f, y + 70f, bodyPaint)
        }

        // Line Items Table Header
        y += 102f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f, headerBg)
        val colItem = MARGIN + 10f
        val colQty = 315f
        val colUnit = 365f
        val colTotal = 465f
        val whiteHeader = Paint(boldPaint).apply { color = Color.WHITE; textSize = 11f }
        canvas.drawText("${s.brandLabel.removeSuffix(" *")} & ${s.phoneNameShort}", colItem, y + 18f, whiteHeader)
        canvas.drawText(s.qtyShortLabel, colQty, y + 18f, whiteHeader)
        canvas.drawText(s.unitPriceLabel, colUnit, y + 18f, whiteHeader)
        canvas.drawText(s.amountLabel, colTotal, y + 18f, whiteHeader)

        // Line Item Row
        y += 48f
        canvas.drawText("${invoice.brand} ${invoice.model}", colItem, y, boldPaint)
        canvas.drawText("${invoice.quantity}", colQty, y, bodyPaint)
        canvas.drawText(formatSouthAsianPrice(invoice.unitPrice, invoice.currency), colUnit, y, bodyPaint)
        canvas.drawText(formatSouthAsianPrice(invoice.subtotal, invoice.currency), colTotal, y, boldPaint)

        if (!invoice.imei.isNullOrBlank()) {
            y += 16f
            canvas.drawText("${s.imeiDisplayLabel}: ${invoice.imei}", colItem, y, bodyPaint)
        }

        y += 18f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)

        // Summary Calculations Box
        y += 26f
        val sumLabelX = 320f
        val sumValX = 465f

        canvas.drawText(s.subtotalLabel, sumLabelX, y, bodyPaint)
        canvas.drawText(formatSouthAsianPrice(invoice.subtotal, invoice.currency), sumValX, y, bodyPaint)

        y += 20f
        canvas.drawText(s.discountLabel, sumLabelX, y, bodyPaint)
        canvas.drawText("- ${formatSouthAsianPrice(invoice.discountAmount, invoice.currency)}", sumValX, y, bodyPaint)

        val taxable = (invoice.subtotal - invoice.discountAmount).coerceAtLeast(0L)
        y += 20f
        canvas.drawText(s.taxableAmountLabel, sumLabelX, y, bodyPaint)
        canvas.drawText(formatSouthAsianPrice(taxable, invoice.currency), sumValX, y, bodyPaint)

        y += 20f
        canvas.drawText("${s.gstLabel} (${invoice.gstRatePct}%)", sumLabelX, y, bodyPaint)
        canvas.drawText("+ ${formatSouthAsianPrice(invoice.gstAmount, invoice.currency)}", sumValX, y, bodyPaint)

        y += 14f
        canvas.drawLine(sumLabelX, y, PAGE_WIDTH - MARGIN, y, linePaint)

        y += 24f
        canvas.drawText(s.finalTotalLabel, sumLabelX, y, boldPaint)
        canvas.drawText(formatSouthAsianPrice(invoice.finalTotal, invoice.currency), sumValX, y, totalPaint)

        // Payment Info Box
        y += 42f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 66f, cardBg)
        val payMethod = PaymentMethod.fromRaw(invoice.paymentMethod)
        val payStatus = PaymentStatus.fromRaw(invoice.paymentStatus)
        canvas.drawText(
            "${s.paymentMethodTitle.removeSuffix(" *")}: ${s.paymentMethodLabel(payMethod)} (${s.paymentStatusLabel(payStatus)})",
            MARGIN + 12f,
            y + 22f,
            boldPaint
        )
        if (!invoice.paymentReference.isNullOrBlank()) {
            canvas.drawText("${s.paymentRefPrefix}: ${invoice.paymentReference}", MARGIN + 12f, y + 40f, bodyPaint)
        }
        if (!invoice.notes.isNullOrBlank()) {
            canvas.drawText(invoice.notes.take(85), MARGIN + 12f, y + 56f, bodyPaint)
        }

        // Paid Stamp & Footer
        y += 96f
        if (payStatus == PaymentStatus.PAID) {
            canvas.drawRoundRect(MARGIN, y, MARGIN + 120f, y + 30f, 8f, 8f, accentBg)
            val stampPaint = Paint(boldPaint).apply { color = Color.WHITE }
            canvas.drawText(s.paymentStatusLabel(payStatus).uppercase(), MARGIN + 16f, y + 19f, stampPaint)
        }

        canvas.drawLine(MARGIN, PAGE_HEIGHT - 64f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 64f, linePaint)
        canvas.drawText(
            "${s.appName} — ${s.authorizedInvoiceFooter}",
            MARGIN,
            PAGE_HEIGHT - 42f,
            bodyPaint
        )
    }
}
