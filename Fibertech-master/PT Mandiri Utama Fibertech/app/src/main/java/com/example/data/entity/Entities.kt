package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val fullName: String,
    val role: String, // SALES, WAREHOUSE, MANAGER
    val phoneNumber: String,
    val companyName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String, // e.g. "PO-2026-081"
    val clientName: String,
    val clientCompany: String,
    val contactPhone: String,
    val projectLocation: String,
    val productType: String,
    val dimensionsSummary: String,
    val panelCount: Int,
    val volumeLiters: Long,
    val basePrice: Long,
    val requestedDiscount: Long,
    val taxAmount: Long, // 11% PPN
    val totalPrice: Long,
    val status: String, // DRAFT, WAITING_APPROVAL, APPROVED, FABRICATION, SHIPPING, COMPLETED, REJECTED
    val notes: String,
    val createdAt: Long = System.currentTimeMillis(),
    val approvedBy: String? = null,
    val approvalNotes: String? = null,
    val trackingLocation: String? = "Pabrik Utama PT Mandiri Utama Fibertech - Cikarang",
    val estimatedDeliveryDays: Int = 14,
    val paymentScheme: String = "TERMIN", // "PEMBAYARAN_PENUH" or "TERMIN"
    val dpAmount: Long = 0L,
    val finalPaymentAmount: Long = 0L,
    val paymentStatus: String = "BELUM_BAYAR", // "BELUM_BAYAR", "MENUNGGU_VERIFIKASI", "LUNAS"
    val dpPaymentStatus: String = "UNPAID", // "UNPAID", "WAITING_VERIFICATION", "VERIFIED", "REJECTED"
    val finalPaymentStatus: String = "UNPAID", // "UNPAID", "WAITING_VERIFICATION", "VERIFIED", "REJECTED"
    val proofAttachmentUrl: String? = null,
    val rejectionReason: String? = null
)

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey val id: String, // e.g. "MAT-RSN-01"
    val name: String,
    val category: String, // Bahan Baku Kimia, Serat Fiberglass, Rangka & Baut, Barang Jadi
    val unit: String, // Drum (220kg), Roll (30kg), Pcs, Set
    val currentStock: Double,
    val minStock: Double, // Reorder Point
    val locationRack: String,
    val unitPrice: Long,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_logs")
data class StockLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val itemName: String,
    val type: String, // MASUK, KELUAR, OPNAME_PENYESUAIAN
    val quantity: Double,
    val unit: String,
    val sourceOrDestination: String,
    val operatorName: String,
    val notes: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String, // ORDER, STOCK, APPROVAL, ERP
    val targetRole: String, // ALL, SALES, WAREHOUSE, MANAGER
    val referenceId: String? = null,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val invoiceNumber: String, // e.g. "3839/PH/MUF/2026"
    val orderId: String,                   // PO reference ID
    val clientName: String,
    val clientCompany: String,
    val dateFormatted: String,             // e.g. "9/23/2026"
    val subject: String = "PENAWARAN HARGA",
    val productName: String,
    val capacityLiters: Long,
    val quantity: Int = 1,
    val unitPrice: Long,
    val totalPrice: Long,                  // Item subtotal
    val shippingFee: Long = 500000L,       // Ongkir
    val grandTotal: Long,                  // Total + Ongkir
    val terbilang: String,                 // e.g. "#DELAPAN JUTA DUA RATUS LIMA PULUH RIBU RUPIAH#"
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromOrder(
            order: OrderEntity,
            customInvoiceNo: String? = null,
            shippingFee: Long = 0L
        ): InvoiceEntity {
            val dateStr = java.text.SimpleDateFormat("M/d/yyyy", java.util.Locale.US)
                .format(java.util.Date(order.createdAt))
            val invNo = customInvoiceNo ?: "${(3000..4000).random()}/PH/MUF/${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)}"
            
            val baseP = if (order.basePrice > 0) order.basePrice else order.totalPrice
            val subtotal = (baseP - order.requestedDiscount).coerceAtLeast(0)
            val ppn = if (order.taxAmount > 0) order.taxAmount else (subtotal * 0.11).toLong()
            val grand = if (order.totalPrice > 0) order.totalPrice else (subtotal + ppn + shippingFee)
            val terbilangStr = com.example.util.TerbilangHelper.toWords(grand)

            return InvoiceEntity(
                invoiceNumber = invNo,
                orderId = order.id,
                clientName = order.clientName,
                clientCompany = order.clientCompany,
                dateFormatted = dateStr,
                subject = "PENAWARAN HARGA",
                productName = order.productType,
                capacityLiters = order.volumeLiters,
                quantity = if (order.panelCount > 0 && order.productType.contains("Toilet", ignoreCase = true)) order.panelCount else 1,
                unitPrice = subtotal,
                totalPrice = subtotal,
                shippingFee = shippingFee,
                grandTotal = grand,
                terbilang = terbilangStr,
                createdAt = order.createdAt
            )
        }
    }
}

