package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.entity.OrderEntity
import com.example.data.repository.FibertechRepository
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    fun generateAndOpenOrderPdf(context: Context, order: OrderEntity) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 in Points
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint()

        // Background
        canvas.drawColor(Color.WHITE)

        // Header Banner Background
        paint.color = Color.parseColor("#0F172A") // FiberNavyDark
        canvas.drawRect(0f, 0f, 595f, 100f, paint)

        // Company Title & ISO Standard
        titlePaint.color = Color.WHITE
        titlePaint.textSize = 18f
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PT MANDIRI UTAMA FIBERTECH", 30f, 40f, titlePaint)

        titlePaint.textSize = 11f
        titlePaint.color = Color.parseColor("#00E5FF") // FiberCyan
        canvas.drawText("SURAT PENAWARAN HARGA & INVOICE RESMI", 30f, 60f, titlePaint)

        titlePaint.textSize = 9f
        titlePaint.color = Color.LTGRAY
        canvas.drawText("ISO 9001:2015 & SNI Standard Fiberglass Manufacturing", 30f, 78f, titlePaint)

        // Header Right: PO Number & Date
        val headerRightPaint = Paint().apply {
            color = Color.WHITE
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val poNo = if (order.status == "Draf" || order.status == "DRAFT") "DRAFT-${order.id.takeLast(4)}" else order.id
        canvas.drawText("No. PO: $poNo", 565f, 45f, headerRightPaint)

        val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
            .format(java.util.Date(order.createdAt))
        headerRightPaint.color = Color.parseColor("#00E5FF")
        canvas.drawText("Tanggal: $dateStr", 565f, 65f, headerRightPaint)

        // Body Section: Client Info
        val labelPaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
        }

        var y = 130f
        canvas.drawText("INFORMASI KLIEN & PROYEK:", 30f, y, labelPaint)
        y += 18f
        canvas.drawText("Instansi / Perusahaan : ${order.clientCompany}", 30f, y, textPaint)
        y += 16f
        canvas.drawText("PIC Klien           : ${order.clientName} (${order.contactPhone})", 30f, y, textPaint)
        y += 16f
        canvas.drawText("Lokasi Proyek       : ${order.projectLocation}", 30f, y, textPaint)

        // Line separator
        y += 20f
        paint.color = Color.parseColor("#CBD5E1")
        paint.strokeWidth = 1f
        canvas.drawLine(30f, y, 565f, y, paint)

        // Order Specs Section
        y += 25f
        canvas.drawText("SPESIFIKASI TEKNIS TANGKI FRP:", 30f, y, labelPaint)
        y += 18f
        canvas.drawText("Tipe Produk         : ${order.productType}", 30f, y, textPaint)
        y += 16f
        canvas.drawText("Dimensi & Kapasitas  : ${order.dimensionsSummary}", 30f, y, textPaint)
        y += 16f
        canvas.drawText("Jumlah Panel Modul   : ${order.panelCount} Panel SMC", 30f, y, textPaint)
        y += 16f
        canvas.drawText("Volume Total        : ${order.volumeLiters} Liter (${order.volumeLiters / 1000.0} m³)", 30f, y, textPaint)

        // Price Breakdown Box
        y += 25f
        paint.color = Color.parseColor("#F8FAFC")
        canvas.drawRoundRect(30f, y, 565f, y + 130f, 10f, 10f, paint)

        val boxBorderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(30f, y, 565f, y + 130f, 10f, 10f, boxBorderPaint)

        var boxY = y + 22f
        val rightTextPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("Harga Dasar Pabrikasi", 45f, boxY, textPaint)
        canvas.drawText("Rp ${FibertechRepository.formatRupiah(order.basePrice)}", 550f, boxY, rightTextPaint)

        boxY += 20f
        canvas.drawText("Diskon Kontrak B2B", 45f, boxY, textPaint)
        canvas.drawText("- Rp ${FibertechRepository.formatRupiah(order.requestedDiscount)}", 550f, boxY, rightTextPaint)

        boxY += 20f
        canvas.drawText("PPN (11%)", 45f, boxY, textPaint)
        canvas.drawText("+ Rp ${FibertechRepository.formatRupiah(order.taxAmount)}", 550f, boxY, rightTextPaint)

        boxY += 15f
        canvas.drawLine(45f, boxY, 550f, boxY, paint)

        boxY += 20f
        val grandPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val grandRightPaint = Paint().apply {
            color = Color.parseColor("#00838F") // FiberTeal
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Grand Total Transaksi (Inc. PPN)", 45f, boxY, grandPaint)
        canvas.drawText("Rp ${FibertechRepository.formatRupiah(order.totalPrice)}", 550f, boxY, grandRightPaint)

        // Payment Status Stamp Box
        y += 150f
        val (stampText, stampColorBg, stampTextColor) = when {
            order.paymentStatus == "LUNAS" || (order.dpPaymentStatus == "VERIFIED" && order.finalPaymentStatus == "VERIFIED") ->
                Triple("STAMP: LUNAS TERVERIFIKASI (100%)", Color.parseColor("#DCFCE7"), Color.parseColor("#15803D"))
            order.dpPaymentStatus == "VERIFIED" ->
                Triple("STAMP: DP 50% TERVERIFIKASI", Color.parseColor("#E0F2FE"), Color.parseColor("#0369A1"))
            else ->
                Triple("STAMP: MENUNGGU PEMBAYARAN", Color.parseColor("#FEF3C7"), Color.parseColor("#B45309"))
        }

        val stampBgPaint = Paint().apply { color = stampColorBg }
        canvas.drawRoundRect(30f, y, 565f, y + 36f, 8f, 8f, stampBgPaint)

        val stampTextPaint = Paint().apply {
            color = stampTextColor
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(stampText, 297.5f, y + 23f, stampTextPaint)

        // Footer & Terms
        y += 55f
        val footerPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
        }
        canvas.drawText("KETERANGAN & REKENING PEMBAYARAN:", 30f, y, labelPaint)
        y += 14f
        canvas.drawText("1. Bank BCA Cab. Ratu Plaza - No. Rekening: 5250372525 a/n Eka Kusmadewi", 30f, y, footerPaint)
        y += 12f
        canvas.drawText("2. Garansi Kebocoran 15 Hari sejak tanggal BAST ditandatangani.", 30f, y, footerPaint)
        y += 12f
        canvas.drawText("3. Penawaran harga resmi terbitan sistem B2B PT Mandiri Utama Fibertech.", 30f, y, footerPaint)

        pdfDocument.finishPage(page)

        // Write PDF file to cache
        try {
            val fileDir = File(context.cacheDir, "pdf")
            if (!fileDir.exists()) fileDir.mkdirs()
            val file = File(fileDir, "PO_${poNo.replace('/', '_')}.pdf")

            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            // Open via Intent with FileProvider
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka PDF Invoice/Penawaran"))
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
        }
    }
}
