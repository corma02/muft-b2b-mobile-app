package com.example.data.model

enum class UserRole(val displayName: String, val description: String) {
    SALES("Klien", "Fokus Pemesanan & Estimasi Tangki"),
    WAREHOUSE("Staf Gudang / Operasional", "Fokus Manajemen Stok & Opname"),
    MANAGER("Manajer / Supervisor", "Fokus Approval & Pengawasan")
}

enum class OrderStatus(val title: String, val stepIndex: Int) {
    DRAFT("Draf", 0),
    PENDING_REVIEW("Pending Review", 1),
    WAITING_APPROVAL("Menunggu Approval", 2),
    APPROVED("Disetujui", 3),
    FABRICATION("Proses Pabrikasi", 4),
    SHIPPING("Dalam Pengiriman", 5),
    COMPLETED("Selesai Diterima", 6),
    REJECTED("Ditolak Manajer", -1)
}

data class TankCalculationResult(
    val length: Double,
    val width: Double,
    val height: Double,
    val volumeM3: Double,
    val volumeLiters: Long,
    val bottomPanels: Int,
    val sidePanels: Int,
    val roofPanels: Int,
    val totalPanels: Int,
    val panelCost: Long,
    val frameCost: Long,
    val laborCost: Long,
    val estimatedTotal: Long,
    val targetRegion: String = "Jabodetabek & Jawa Barat",
    val projectAddress: String = "",
    val estimatedShippingFee: Long = 1_500_000L
) {
    companion object {
        fun calculate(
            length: Double,
            width: Double,
            height: Double,
            targetRegion: String = "Jabodetabek & Jawa Barat",
            projectAddress: String = "",
            panelUnitRate: Long = 1_450_000L,
            frameRatePerM3: Long = 480_000L,
            laborRatePerPanel: Long = 185_000L
        ): TankCalculationResult {
            val volumeM3 = length * width * height
            val volumeLiters = (volumeM3 * 1000).toLong()
            
            // Standard modular FRP panel size 1m x 1m
            val lPanels = Math.ceil(length).toInt().coerceAtLeast(1)
            val wPanels = Math.ceil(width).toInt().coerceAtLeast(1)
            val hPanels = Math.ceil(height).toInt().coerceAtLeast(1)
            
            val bottomPanels = lPanels * wPanels
            val roofPanels = lPanels * wPanels
            val sidePanels = 2 * (lPanels * hPanels) + 2 * (wPanels * hPanels)
            val totalPanels = bottomPanels + roofPanels + sidePanels
            
            val panelCost = totalPanels * panelUnitRate
            val frameCost = (volumeM3 * frameRatePerM3).toLong()
            val laborCost = (totalPanels * laborRatePerPanel)
            val estimatedTotal = panelCost + frameCost + laborCost

            val estimatedShippingFee = when {
                targetRegion.contains("Jawa Tengah", ignoreCase = true) || targetRegion.contains("Jawa Timur", ignoreCase = true) -> 3_500_000L
                targetRegion.contains("Sumatera", ignoreCase = true) || targetRegion.contains("Kalimantan", ignoreCase = true) || targetRegion.contains("Sulawesi", ignoreCase = true) -> 7_500_000L
                targetRegion.contains("Papua", ignoreCase = true) || targetRegion.contains("Timur", ignoreCase = true) -> 15_000_000L
                else -> 1_500_000L
            }
            
            return TankCalculationResult(
                length = length,
                width = width,
                height = height,
                volumeM3 = volumeM3,
                volumeLiters = volumeLiters,
                bottomPanels = bottomPanels,
                sidePanels = sidePanels,
                roofPanels = roofPanels,
                totalPanels = totalPanels,
                panelCost = panelCost,
                frameCost = frameCost,
                laborCost = laborCost,
                estimatedTotal = estimatedTotal,
                targetRegion = targetRegion,
                projectAddress = projectAddress,
                estimatedShippingFee = estimatedShippingFee
            )
        }
    }
}

data class ProductVariant(
    val name: String,
    val price: Long,
    val description: String = ""
)

data class ProductCatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val subtitle: String,
    val specifications: List<String>,
    val startingPrice: Long,
    val unit: String,
    val warrantyYears: Int,
    val materialSpecs: String,
    val variants: List<ProductVariant> = emptyList()
)

data class SupportTicket(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    @get:com.google.firebase.firestore.PropertyName("ticket_id") @set:com.google.firebase.firestore.PropertyName("ticket_id") var ticket_id: String = "",
    @get:com.google.firebase.firestore.PropertyName("client_id") @set:com.google.firebase.firestore.PropertyName("client_id") var client_id: String = "",
    @get:com.google.firebase.firestore.PropertyName("nama_klien") @set:com.google.firebase.firestore.PropertyName("nama_klien") var nama_klien: String = "",
    @get:com.google.firebase.firestore.PropertyName("instansi_klien") @set:com.google.firebase.firestore.PropertyName("instansi_klien") var instansi_klien: String = "",
    @get:com.google.firebase.firestore.PropertyName("order_id") @set:com.google.firebase.firestore.PropertyName("order_id") var order_id: String = "",
    @get:com.google.firebase.firestore.PropertyName("kategori") @set:com.google.firebase.firestore.PropertyName("kategori") var kategori: String = "Pertanyaan Umum",
    @get:com.google.firebase.firestore.PropertyName("subjek") @set:com.google.firebase.firestore.PropertyName("subjek") var subjek: String = "",
    @get:com.google.firebase.firestore.PropertyName("status") @set:com.google.firebase.firestore.PropertyName("status") var status: String = "OPEN",
    @get:com.google.firebase.firestore.PropertyName("is_escalated") @set:com.google.firebase.firestore.PropertyName("is_escalated") var is_escalated: Boolean = false,
    @get:com.google.firebase.firestore.PropertyName("last_message") @set:com.google.firebase.firestore.PropertyName("last_message") var last_message: String = "",
    @com.google.firebase.firestore.ServerTimestamp @get:com.google.firebase.firestore.PropertyName("updated_at") @set:com.google.firebase.firestore.PropertyName("updated_at") var updated_at: java.util.Date? = null
)

data class TicketMessage(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    @get:com.google.firebase.firestore.PropertyName("sender_id") @set:com.google.firebase.firestore.PropertyName("sender_id") var sender_id: String = "",
    @get:com.google.firebase.firestore.PropertyName("sender_name") @set:com.google.firebase.firestore.PropertyName("sender_name") var sender_name: String = "",
    @get:com.google.firebase.firestore.PropertyName("sender_role") @set:com.google.firebase.firestore.PropertyName("sender_role") var sender_role: String = "client",
    @get:com.google.firebase.firestore.PropertyName("text") @set:com.google.firebase.firestore.PropertyName("text") var text: String = "",
    @get:com.google.firebase.firestore.PropertyName("attachment_url") @set:com.google.firebase.firestore.PropertyName("attachment_url") var attachment_url: String = "",
    @com.google.firebase.firestore.ServerTimestamp @get:com.google.firebase.firestore.PropertyName("timestamp") @set:com.google.firebase.firestore.PropertyName("timestamp") var timestamp: java.util.Date? = null
)

data class AuditLog(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    @get:com.google.firebase.firestore.PropertyName("action") @set:com.google.firebase.firestore.PropertyName("action") var action: String = "",
    @get:com.google.firebase.firestore.PropertyName("action_type") @set:com.google.firebase.firestore.PropertyName("action_type") var action_type: String = "",
    @get:com.google.firebase.firestore.PropertyName("actor_id") @set:com.google.firebase.firestore.PropertyName("actor_id") var actor_id: String = "",
    @get:com.google.firebase.firestore.PropertyName("actor_role") @set:com.google.firebase.firestore.PropertyName("actor_role") var actor_role: String = "manager",
    @get:com.google.firebase.firestore.PropertyName("operator_name") @set:com.google.firebase.firestore.PropertyName("operator_name") var operator_name: String = "",
    @get:com.google.firebase.firestore.PropertyName("operator_role") @set:com.google.firebase.firestore.PropertyName("operator_role") var operator_role: String = "MANAGER",
    @get:com.google.firebase.firestore.PropertyName("details") @set:com.google.firebase.firestore.PropertyName("details") var details: String = "",
    @get:com.google.firebase.firestore.PropertyName("description") @set:com.google.firebase.firestore.PropertyName("description") var description: String = "",
    @get:com.google.firebase.firestore.PropertyName("reference_id") @set:com.google.firebase.firestore.PropertyName("reference_id") var reference_id: String = "",
    @get:com.google.firebase.firestore.PropertyName("target_id") @set:com.google.firebase.firestore.PropertyName("target_id") var target_id: String = "",
    @com.google.firebase.firestore.ServerTimestamp @get:com.google.firebase.firestore.PropertyName("timestamp") @set:com.google.firebase.firestore.PropertyName("timestamp") var timestamp: java.util.Date? = null,
    @com.google.firebase.firestore.ServerTimestamp @get:com.google.firebase.firestore.PropertyName("created_at") @set:com.google.firebase.firestore.PropertyName("created_at") var created_at: java.util.Date? = null
)
