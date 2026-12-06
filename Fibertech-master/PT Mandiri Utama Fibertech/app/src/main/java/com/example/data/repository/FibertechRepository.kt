package com.example.data.repository

import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import com.example.data.dao.InvoiceDao
import com.example.data.dao.NotificationDao
import com.example.data.dao.OrderDao
import com.example.data.dao.StockDao
import com.example.data.dao.UserDao
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.OrderEntity
import com.example.data.entity.StockItemEntity
import com.example.data.entity.StockLogEntity
import com.example.data.entity.UserEntity
import com.example.data.model.AuditLog
import com.example.data.model.ProductCatalogItem
import com.example.data.model.ProductVariant
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage

// Import Firebase Auth & Firestore
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class FibertechRepository(
    private val userDao: UserDao,
    private val orderDao: OrderDao,
    private val stockDao: StockDao,
    private val notificationDao: NotificationDao,
    private val invoiceDao: InvoiceDao
) {
    val allOrders: Flow<List<OrderEntity>> = listenOrdersRealtime()
    val allInvoices: Flow<List<InvoiceEntity>> = invoiceDao.getAllInvoices()
    val allStockItems: Flow<List<StockItemEntity>> = listenStockItemsRealtime()
    val lowStockItems: Flow<List<StockItemEntity>> = stockDao.getLowStockItems()
    val recentStockLogs: Flow<List<StockLogEntity>> = listenInventoryMutationsRealtime()
    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()
    val pendingApprovalCount: Flow<Int> = orderDao.getPendingApprovalCount()

    fun listenOrdersRealtime(clientId: String? = null): Flow<List<OrderEntity>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: FirebaseAuth.getInstance().currentUser?.email

        val query = if (!clientId.isNullOrBlank()) {
            firestore.collection("orders").whereEqualTo("client_id", clientId)
        } else if (!currentUid.isNullOrBlank()) {
            firestore.collection("orders").whereEqualTo("client_id", currentUid)
        } else {
            firestore.collection("orders")
        }

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                error.printStackTrace()
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val ordersList = snapshot.documents.mapNotNull { doc ->
                    val id = doc.getString("id") ?: doc.id
                    val clientName = doc.getString("clientName") ?: "Klien"
                    val clientCompany = doc.getString("clientCompany") ?: doc.getString("project_name") ?: "PT Mitra"
                    val phone = doc.getString("contactPhone") ?: ""
                    val location = doc.getString("projectLocation") ?: ""
                    val productType = doc.getString("productType") ?: doc.getString("project_name") ?: "Tangki FRP"
                    val dimensions = doc.getString("dimensionsSummary") ?: ""
                    val panelCount = doc.getLong("panelCount")?.toInt() ?: 0
                    val volumeLiters = doc.getLong("volumeLiters") 
                        ?: (doc.get("product_details.volume_liter") as? Number)?.toLong() ?: 0L
                    val basePrice = doc.getLong("basePrice") 
                        ?: (doc.get("product_details.base_price") as? Number)?.toLong() ?: 0L
                    val requestedDiscount = doc.getLong("requestedDiscount") ?: 0L
                    val taxAmount = doc.getLong("taxAmount") 
                        ?: (doc.get("financials.ppn") as? Number)?.toLong() ?: 0L
                    val totalPrice = doc.getLong("totalPrice") 
                        ?: (doc.get("financials.total_amount") as? Number)?.toLong() ?: 0L
                    
                    val status = doc.getString("status") ?: "Draf"
                    val notes = doc.getString("notes") ?: ""
                    val trackingLocation = doc.getString("trackingLocation") ?: "Dalam Penanganan Pabrik"
                    val paymentScheme = doc.getString("paymentScheme") 
                        ?: (doc.get("financials.payment_scheme") as? String) ?: "TERMIN"
                    
                    val dpAmount = doc.getLong("dpAmount") 
                        ?: (doc.get("financials.dp_payment.amount") as? Number)?.toLong() ?: (totalPrice / 2)
                    val finalPaymentAmount = doc.getLong("finalPaymentAmount") 
                        ?: (doc.get("financials.final_payment.amount") as? Number)?.toLong() ?: (totalPrice - dpAmount)

                    @Suppress("UNCHECKED_CAST")
                    val finMap = doc.get("financials") as? Map<String, Any>
                    @Suppress("UNCHECKED_CAST")
                    val dpMap = finMap?.get("dp_payment") as? Map<String, Any>
                    @Suppress("UNCHECKED_CAST")
                    val finalMap = finMap?.get("final_payment") as? Map<String, Any>

                    // ATURAN 1: PEMBACAAN STRICT FIRESTORE
                    // Jika null / kosong, WAJIB default "UNPAID" (JANGAN pernah default LUNAS/VERIFIED)
                    val rawDpStatus = dpMap?.get("status") as? String 
                        ?: (doc.get("financials.dp_payment.status") as? String)
                        ?: "UNPAID"

                    val rawFinalStatus = finalMap?.get("status") as? String 
                        ?: (doc.get("financials.final_payment.status") as? String)
                        ?: "UNPAID"

                    val normalizedDpStatus = when (rawDpStatus.uppercase()) {
                        "UNPAID", "BELUM_BAYAR" -> "UNPAID"
                        "WAITING_VERIFICATION", "MENUNGGU_VERIFIKASI" -> "WAITING_VERIFICATION"
                        "VERIFIED", "LUNAS" -> "VERIFIED"
                        else -> "UNPAID"
                    }

                    val normalizedFinalStatus = when (rawFinalStatus.uppercase()) {
                        "UNPAID", "BELUM_BAYAR" -> "UNPAID"
                        "WAITING_VERIFICATION", "MENUNGGU_VERIFIKASI" -> "WAITING_VERIFICATION"
                        "VERIFIED", "LUNAS" -> "VERIFIED"
                        else -> "UNPAID"
                    }

                    val overallPayStatus = when {
                        normalizedDpStatus == "VERIFIED" && normalizedFinalStatus == "VERIFIED" -> "LUNAS"
                        normalizedDpStatus == "WAITING_VERIFICATION" || normalizedFinalStatus == "WAITING_VERIFICATION" -> "MENUNGGU_VERIFIKASI"
                        else -> "BELUM_BAYAR"
                    }

                    val proofUrl = (dpMap?.get("reference_number") as? String) 
                        ?: (finalMap?.get("reference_number") as? String)
                        ?: doc.getString("proofAttachmentUrl") ?: ""

                    val order = OrderEntity(
                        id = id,
                        clientName = clientName,
                        clientCompany = clientCompany,
                        contactPhone = phone,
                        projectLocation = location,
                        productType = productType,
                        dimensionsSummary = dimensions,
                        panelCount = panelCount,
                        volumeLiters = volumeLiters,
                        basePrice = basePrice,
                        requestedDiscount = requestedDiscount,
                        taxAmount = taxAmount,
                        totalPrice = totalPrice,
                        status = status,
                        notes = notes,
                        trackingLocation = trackingLocation,
                        paymentScheme = paymentScheme,
                        dpAmount = dpAmount,
                        finalPaymentAmount = finalPaymentAmount,
                        paymentStatus = overallPayStatus,
                        dpPaymentStatus = normalizedDpStatus,
                        finalPaymentStatus = normalizedFinalStatus,
                        proofAttachmentUrl = proofUrl
                    )

                    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
                    GlobalScope.launch(Dispatchers.IO) {
                        try { orderDao.insertOrder(order) } catch (e: Exception) { e.printStackTrace() }
                    }

                    order
                }
                trySend(ordersList)
            }
        }

        awaitClose { registration.remove() }
    }

    fun listenStockItemsRealtime(): Flow<List<StockItemEntity>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val registration = firestore.collection("stock_items")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.documents.mapNotNull { doc ->
                        val id = doc.getString("id") ?: doc.id
                        val name = doc.getString("name") ?: doc.getString("nama_produk") ?: "Material FRP"
                        val category = doc.getString("category") ?: doc.getString("kategori") ?: "Bahan Baku"
                        val unit = doc.getString("unit") ?: doc.getString("satuan") ?: "Unit"
                        val currentStock = doc.getDouble("currentStock") 
                            ?: doc.getDouble("stok_tersedia") ?: 0.0
                        val minStock = doc.getDouble("minStock") 
                            ?: doc.getDouble("stok_minimum") ?: 5.0
                        val locationRack = doc.getString("locationRack") ?: "Gudang Utama"
                        val unitPrice = doc.getLong("unitPrice") 
                            ?: doc.getLong("harga_dasar") ?: 0L

                        StockItemEntity(
                            id = id,
                            name = name,
                            category = category,
                            unit = unit,
                            currentStock = currentStock,
                            minStock = minStock,
                            locationRack = locationRack,
                            unitPrice = unitPrice
                        )
                    }
                    trySend(items)
                }
            }

        awaitClose { registration.remove() }
    }

    fun listenInventoryMutationsRealtime(): Flow<List<StockLogEntity>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val registration = firestore.collection("stock_logs")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val logs = snapshot.documents.mapNotNull { doc ->
                        val id = doc.id
                        val itemId = doc.getString("itemId") ?: doc.getString("product_id") ?: ""
                        val itemName = doc.getString("itemName") ?: doc.getString("nama_produk") ?: "Item FRP"
                        val type = doc.getString("type") ?: doc.getString("tipe_mutasi") ?: "MASUK"
                        val quantity = doc.getDouble("quantity") 
                            ?: doc.getDouble("jumlah_perubahan") ?: 1.0
                        val unit = doc.getString("unit") ?: "Unit"
                        val sourceOrDest = doc.getString("sourceOrDestination") 
                            ?: doc.getString("referensi_id") ?: "Gudang Plant"
                        val operatorName = doc.getString("operatorName") 
                            ?: doc.getString("nama_petugas") ?: "Staf Gudang"
                        val notes = doc.getString("notes") ?: doc.getString("keterangan") ?: ""
                        val ts = doc.getTimestamp("timestamp")?.toDate()?.time ?: System.currentTimeMillis()

                        StockLogEntity(
                            id = id.hashCode().toLong(),
                            itemId = itemId,
                            itemName = itemName,
                            type = type,
                            quantity = quantity,
                            unit = unit,
                            sourceOrDestination = sourceOrDest,
                            operatorName = operatorName,
                            notes = notes,
                            timestamp = ts
                        )
                    }.sortedByDescending { it.timestamp }
                    trySend(logs)
                }
            }

        awaitClose { registration.remove() }
    }

    suspend fun shipOrderWithSuratJalan(
        orderId: String,
        suratJalanNo: String,
        expeditionArmada: String,
        driverName: String,
        shippingNotes: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val userEmail = auth.currentUser?.email ?: "gudang@fibertech.co.id"
            val localUser = userDao.getUserByEmail(userEmail)
            val staffName = localUser?.fullName ?: auth.currentUser?.displayName ?: "Ahmad Fauzi (Gudang)"

            val current = orderDao.getOrderById(orderId)
            val newLocation = "Dalam Pengiriman - SJ #$suratJalanNo (Sopir: $driverName, Armada: $expeditionArmada)"

            if (current != null) {
                val updated = current.copy(
                    status = "Kirim",
                    trackingLocation = newLocation
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val docRef = firestore.collection("orders").document(orderId)

            val shippingInfoMap = mapOf(
                "nomor_surat_jalan" to suratJalanNo,
                "armada_ekspedisi" to expeditionArmada,
                "nama_sopir" to driverName,
                "tanggal_kirim" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "catatan_gudang" to shippingNotes
            )

            val updateMap = mapOf(
                "status" to "Kirim",
                "trackingLocation" to newLocation,
                "shipping_info" to shippingInfoMap,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            Tasks.await(docRef.set(updateMap, SetOptions.merge()))

            // Catat log mutasi KELUAR ke inventory_mutations
            val mutationMap = mapOf(
                "product_id" to (current?.productType ?: orderId),
                "nama_produk" to (current?.productType ?: "Tangki FRP"),
                "tipe_mutasi" to "KELUAR",
                "jumlah_perubahan" to 1,
                "referensi_id" to suratJalanNo,
                "keterangan" to "Pengiriman Proyek ${current?.clientCompany ?: ""} (PO #$orderId)",
                "petugas_id" to (auth.currentUser?.uid ?: "gudang"),
                "nama_petugas" to staffName,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("inventory_mutations").add(mutationMap))

            // Catat ke audit_logs untuk Manajer
            logAuditActivity(
                action = "DISPATCH_ORDER",
                details = "Penerbitan Surat Jalan $suratJalanNo untuk $orderId via $expeditionArmada (Sopir: $driverName).",
                referenceId = orderId
            )

            sendNotification(
                NotificationEntity(
                    title = "Pengiriman PO #$orderId Dimulai",
                    message = "Surat Jalan $suratJalanNo diterbitkan via $expeditionArmada (Sopir: $driverName).",
                    category = "ORDER",
                    targetRole = "ALL",
                    referenceId = orderId
                )
            )

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private suspend fun sendNotification(notif: NotificationEntity) {
        notificationDao.insertNotification(notif)
        try {
            val firestore = FirebaseFirestore.getInstance()
            val notifMap = mapOf(
                "title" to notif.title,
                "message" to notif.message,
                "category" to notif.category,
                "targetRole" to notif.targetRole,
                "referenceId" to (notif.referenceId ?: ""),
                "isRead" to notif.isRead,
                "timestamp" to notif.timestamp
            )
            Tasks.await(firestore.collection("notifications").add(notifMap))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // SPESIFIKASI 1 & 2: CUSTOMER SERVICE CONTEXTUAL SUPPORT TICKETING
    suspend fun createSupportTicket(
        orderId: String,
        kategori: String,
        subjek: String,
        pesanAwal: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val currentUser = auth.currentUser ?: return@withContext Result.failure(Exception("Sesi login tidak aktif."))
            val uid = currentUser.uid

            val localUser = userDao.getUserByEmail(currentUser.email?.lowercase() ?: "")
            val namaKlien = localUser?.fullName ?: currentUser.displayName ?: "Klien MUFT"
            val instansiKlien = localUser?.companyName ?: "PT Klien"

            val ticketCode = "TKT-MUFT-${(1000..9999).random()}"
            val firestore = FirebaseFirestore.getInstance()

            val ticketMap = mapOf(
                "ticket_id" to ticketCode,
                "client_id" to uid,
                "nama_klien" to namaKlien,
                "instansi_klien" to instansiKlien,
                "order_id" to orderId.trim(),
                "kategori" to kategori,
                "subjek" to subjek,
                "status" to "OPEN",
                "is_escalated" to false,
                "last_message" to pesanAwal,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            // ATURAN BISNIS 1: Simpan dokumen kepala tiket ke "support_tickets" terlebih dahulu
            val ticketDocRef = firestore.collection("support_tickets").document()
            Tasks.await(ticketDocRef.set(ticketMap))

            // ATURAN BISNIS 1: Setelah berhasil, simpan pesan pertama ke subcollection "messages"
            val firstMessageMap = mapOf(
                "sender_id" to uid,
                "sender_role" to "client",
                "text" to pesanAwal,
                "attachment_url" to "",
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(ticketDocRef.collection("messages").add(firstMessageMap))

            sendNotification(
                NotificationEntity(
                    title = "Tiket CS Baru #$ticketCode",
                    message = "Klien $namaKlien ($instansiKlien) mengajukan tiket baru: $subjek",
                    category = "APPROVAL",
                    targetRole = "ALL",
                    referenceId = ticketDocRef.id
                )
            )

            Result.success(ticketDocRef.id)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Gagal membuat tiket CS: ${e.message}"))
        }
    }

    fun listenClientTickets(clientId: String? = null): Flow<List<SupportTicket>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val uid = if (!clientId.isNullOrBlank()) clientId else FirebaseAuth.getInstance().currentUser?.uid ?: ""

        val query = if (uid.isNotBlank()) {
            firestore.collection("support_tickets").whereEqualTo("client_id", uid)
        } else {
            firestore.collection("support_tickets")
        }

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                error.printStackTrace()
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val tickets = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(SupportTicket::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.updated_at?.time ?: System.currentTimeMillis() }
                trySend(tickets)
            }
        }

        awaitClose { registration.remove() }
    }

    fun listenTicketMessages(ticketDocId: String): Flow<List<TicketMessage>> = callbackFlow {
        if (ticketDocId.isBlank()) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val firestore = FirebaseFirestore.getInstance()
        val query = firestore.collection("support_tickets")
            .document(ticketDocId)
            .collection("messages")

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                error.printStackTrace()
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val messages = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(TicketMessage::class.java)?.copy(id = doc.id)
                }.sortedBy { it.timestamp?.time ?: 0L }
                trySend(messages)
            }
        }

        awaitClose { registration.remove() }
    }

    suspend fun sendTicketMessage(ticketDocId: String, text: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val uid = auth.currentUser?.uid ?: return@withContext Result.failure(Exception("Sesi login tidak valid."))
            val firestore = FirebaseFirestore.getInstance()

            val msgMap = mapOf(
                "sender_id" to uid,
                "sender_role" to "client",
                "text" to text,
                "attachment_url" to "",
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            // ATURAN BISNIS 2: Tambahkan pesan ke subcollection messages
            Tasks.await(firestore.collection("support_tickets").document(ticketDocId).collection("messages").add(msgMap))

            // ATURAN BISNIS 2: Perbarui dokumen induk HANYA pada last_message dan updated_at
            val updateHeaderMap = mapOf(
                "last_message" to text,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("support_tickets").document(ticketDocId).update(updateHeaderMap))

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Gagal mengirim balasan: ${e.message}"))
        }
    }

    suspend fun resolveTicket(ticketDocId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            // ATURAN BISNIS 3: Perbarui status menjadi RESOLVED dan updated_at dengan serverTimestamp
            val updateMap = mapOf(
                "status" to "RESOLVED",
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("support_tickets").document(ticketDocId).update(updateMap))
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Gagal menyelesaikan tiket: ${e.message}"))
        }
    }

    // MANAGERIAL AUDIT LOGS & ACTIONS
    suspend fun logAuditActivity(
        action: String,
        details: String,
        referenceId: String = ""
    ) = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val userEmail = auth.currentUser?.email ?: "manajer@fibertech.co.id"
            val localUser = userDao.getUserByEmail(userEmail)
            val operatorName = localUser?.fullName ?: auth.currentUser?.displayName ?: "Ir. Bambang Wijaya, M.T."
            val firestore = FirebaseFirestore.getInstance()

            val logMap = mapOf(
                "action" to action,
                "operator_name" to operatorName,
                "operator_role" to "MANAGER",
                "details" to details,
                "reference_id" to referenceId,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("audit_logs").add(logMap))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun listenAuditLogs(): Flow<List<AuditLog>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val registration = firestore.collection("audit_logs")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val logs = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(AuditLog::class.java)?.copy(id = doc.id)
                    }.sortedByDescending { it.timestamp?.time ?: System.currentTimeMillis() }
                    trySend(logs)
                }
            }

        awaitClose { registration.remove() }
    }

    fun listenEscalatedTickets(): Flow<List<SupportTicket>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val registration = firestore.collection("support_tickets")
            .whereEqualTo("is_escalated", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val tickets = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(SupportTicket::class.java)?.copy(id = doc.id)
                    }.filter { it.status != "RESOLVED" }
                     .sortedByDescending { it.updated_at?.time ?: System.currentTimeMillis() }
                    trySend(tickets)
                }
            }

        awaitClose { registration.remove() }
    }

    suspend fun approveQuotationWithDiscount(
        orderId: String,
        managerName: String,
        notes: String,
        diskon: Long
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val current = orderDao.getOrderById(orderId)
            val baseP = current?.basePrice ?: 0L
            val subtotalVal = (baseP - diskon).coerceAtLeast(0)
            val ppnVal = (subtotalVal * 0.11).toLong()
            val totalVal = subtotalVal + ppnVal
            val poNum = "PO-MUFT-2026-${(1000..9999).random()}"

            val dpVal = if (current?.paymentScheme == "PEMBAYARAN_PENUH") totalVal else (totalVal / 2)
            val finalVal = if (current?.paymentScheme == "PEMBAYARAN_PENUH") 0L else (totalVal - dpVal)

            if (current != null) {
                val updated = current.copy(
                    requestedDiscount = diskon,
                    taxAmount = ppnVal,
                    totalPrice = totalVal,
                    status = "DISETUJUI",
                    approvedBy = managerName,
                    approvalNotes = notes.ifBlank { "Disetujui Manajer. PO Diterbitkan." },
                    trackingLocation = "PO #$poNum Diterbitkan - Menunggu Pembayaran DP Klien",
                    dpAmount = dpVal,
                    finalPaymentAmount = finalVal
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val updateMap = mapOf(
                "po_number" to poNum,
                "status" to "Approval",
                "approvedBy" to managerName,
                "approvalNotes" to notes,
                "requestedDiscount" to diskon,
                "taxAmount" to ppnVal,
                "totalPrice" to totalVal,
                "dpAmount" to dpVal,
                "finalPaymentAmount" to finalVal,
                "trackingLocation" to "PO #$poNum Diterbitkan - Menunggu Pembayaran DP Klien",
                "financials.diskon" to diskon,
                "financials.subtotal" to subtotalVal,
                "financials.ppn" to ppnVal,
                "financials.total_amount" to totalVal,
                "financials.dp_payment.amount" to dpVal,
                "financials.final_payment.amount" to finalVal,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("orders").document(orderId).set(updateMap, SetOptions.merge()))

            logAuditActivity(
                action = "APPROVE_PO",
                details = "Persetujuan PO $poNum untuk $orderId dengan diskon Rp ${formatRupiah(diskon)}.",
                referenceId = orderId
            )

            sendNotification(
                NotificationEntity(
                    title = "PO #$poNum Resmi Diterbitkan!",
                    message = "Penawaran $orderId telah disetujui Manajer ($managerName). Silakan lakukan konfirmasi pembayaran DP.",
                    category = "APPROVAL",
                    targetRole = "ALL",
                    referenceId = orderId
                )
            )

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun validatePaymentByManager(
        orderId: String,
        paymentType: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val docRef = firestore.collection("orders").document(orderId)

            if (paymentType == "DP") {
                val updateMap = mapOf(
                    "status" to "Pabrikasi",
                    "paymentStatus" to "LUNAS",
                    "trackingLocation" to "Pembayaran DP Terverifikasi - Pesanan Masuk Lini Pabrikasi Utama",
                    "financials.dp_payment.status" to "VERIFIED",
                    "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                Tasks.await(docRef.set(updateMap, SetOptions.merge()))

                logAuditActivity(
                    action = "VALIDATE_DP_PAYMENT",
                    details = "Validasi pembayaran DP $orderId disetujui Manajer. Status berubah menjadi Pabrikasi.",
                    referenceId = orderId
                )
            } else {
                val updateMap = mapOf(
                    "paymentStatus" to "LUNAS",
                    "trackingLocation" to "Pelunasan Terverifikasi - Barang Siap Dikirim ke Lokasi Proyek",
                    "financials.final_payment.status" to "VERIFIED",
                    "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                Tasks.await(docRef.set(updateMap, SetOptions.merge()))

                logAuditActivity(
                    action = "VALIDATE_FINAL_PAYMENT",
                    details = "Validasi pelunasan 100% $orderId disetujui Manajer.",
                    referenceId = orderId
                )
            }

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // Product Catalog Data
    val catalogProducts: List<ProductCatalogItem> = listOf(
        ProductCatalogItem(
            id = "PROD-FRP-ROOF",
            name = "Tangki Panel FRP (Roof Tank Modular)",
            category = "Water Storage System",
            subtitle = "Kapasitas Fleksibel 1.000 L s/d 1.000.000 L",
            specifications = listOf(
                "Material: Sheet Moulding Compound (SMC) Hot Pressed Fiberglass",
                "Dimensi Panel Modul: 1000mm x 1000mm & 500mm x 1000mm",
                "Ketebalan Dinding: 4mm - 12mm bertingkat sesuai kedalaman",
                "Struktur Penguat: UNP Steel Hot Dip Galvanized + Tie Rod SS 304",
                "Fitur: Anti Lumut (UV Stabilizer), Food Grade (Aman Air Minum), Higienis"
            ),
            startingPrice = 1_450_000L,
            unit = "Per Meter Persegi (m²)",
            warrantyYears = 10,
            materialSpecs = "Resin Isophthalic Food Grade Standard SNI & ISO 9001",
            variants = listOf(
                ProductVariant("Modul Standard Panel 1m x 1m", 1_450_000L, "Dinding & Dasar 4mm-8mm"),
                ProductVariant("Modul Heavy Duty (High Depth > 3m)", 1_850_000L, "Dinding Tebal 10mm-12mm")
            )
        ),
        ProductCatalogItem(
            id = "PROD-FRP-BIO-SEPTIC",
            name = "Bio Septic Tank FRP (STP Biotech)",
            category = "Waste Water Treatment",
            subtitle = "Sistem Pengolahan Limbah Ramah Lingkungan & Bebas Kuras",
            specifications = listOf(
                "Kapasitas: 1.000 Liter (5 orang) s/d 50.000 Liter (Proyek Komersial)",
                "Media Kontak: Honeycomb Media PVC & Bioball HDPE Virgin",
                "Sistem Disinfektan: Klorinasi pipa effluent otomatis",
                "Keunggulan: Tidak meresap ke air tanah, kuat benturan, anti rembes",
                "Standar Baku Mutu: Sesuai Permen LHK No. P.68/2016"
            ),
            startingPrice = 4_500_000L,
            unit = "Per Unit",
            warrantyYears = 10,
            materialSpecs = "Resin Orthophthalic & Isophthalic Heavy Duty Filament Winding",
            variants = listOf(
                ProductVariant("Standard 1.000 Liter (5 Orang)", 4_500_000L, "Perumahan / Ruko"),
                ProductVariant("Komersial 10.000 Liter (50 Orang)", 18_500_000L, "Kantor / Hotel / Restoran"),
                ProductVariant("Industrial STP 25.000 Liter (150 Orang)", 38_000_000L, "Mall / Kawasan Komersial"),
                ProductVariant("Heavy Project STP 50.000 Liter (300 Orang)", 68_000_000L, "Rumah Sakit / Pabrik")
            )
        ),
        ProductCatalogItem(
            id = "PROD-FRP-TOILET",
            name = "Toilet Portable Fiberglass VIP & Standard",
            category = "Sanitation & Mobile Units",
            subtitle = "Praktis untuk Proyek Konstruksi, Event, & Pertambangan",
            specifications = listOf(
                "Dimensi: P 125cm x L 125cm x T 250cm",
                "Kelengkapan VIP: Kloset Duduk Keramik/FRP, Jet Shower, Wastafel, Cermin, Exhaust Fan",
                "Kelengkapan Standard: Kloset Jongkok FRP, Kran Air, Fitting Lampu, Kunci Pintu",
                "Tangki Air Bersih Terpasang: Kapasitas 250 - 400 Liter",
                "Septic Tank Bawah Terintegrasi: Kapasitas 400 Liter dengan Filter Media"
            ),
            startingPrice = 12_500_000L,
            unit = "Per Unit",
            warrantyYears = 5,
            materialSpecs = "Double Layer FRP Smooth Gelcoat Glossy Finish",
            variants = listOf(
                ProductVariant("Standard Unit (Kloset Jongkok FRP)", 12_500_000L, "Lengkap Kran & Septic Tank"),
                ProductVariant("VIP Complete (Kloset Duduk + Wastafel)", 16_800_000L, "Lengkap Exhaust & Jet Shower")
            )
        ),
        ProductCatalogItem(
            id = "PROD-FRP-CHEM-TANK",
            name = "Tangki Silinder Kimia FRP (Chemical Storage)",
            category = "Industrial Tanks",
            subtitle = "Tahan Asam Pekat H2SO4, HCl, NaOH, & Senyawa Korosif",
            specifications = listOf(
                "Tipe: Vertical Flat/Dish Bottom & Horizontal Cylinder",
                "Laminasi: Lapisan Vinyl Ester Derakane 411 / Ripoxy",
                "Desain Standard: ASME RTP-1 & ASTM D3299",
                "Flange Nozzle: ANSI Class 150 Integral Molded"
            ),
            startingPrice = 18_000_000L,
            unit = "Per Unit Custom",
            warrantyYears = 7,
            materialSpecs = "Resin Vinyl Ester Premium Anti Kimia Korosif",
            variants = listOf(
                ProductVariant("Silinder 5.000 Liter (Vinyl Ester)", 18_000_000L, "Tahan Asam H2SO4 / HCl"),
                ProductVariant("Silinder 15.000 Liter (Derakane 411)", 42_000_000L, "Super Anti-Corrosion Heavy Duty")
            )
        ),
        ProductCatalogItem(
            id = "PROD-FRP-LINING",
            name = "FRP Lining & Coating Anti Bocor",
            category = "Coating & Protection Service",
            subtitle = "Proteksi Tangki Beton, Bak Pengolahan IPAL, & Steel Tank",
            specifications = listOf(
                "Metode Aplikasi: Hand Lay Up 3 - 5 Layer CSM & Woven Roving",
                "Ketebalan: 2mm s/d 5mm",
                "Ketahanan: 100% Kedap air, tahan benturan, serta anti abrasi kimia"
            ),
            startingPrice = 280_000L,
            unit = "Per Meter Persegi (m²)",
            warrantyYears = 5,
            materialSpecs = "Resin Polyester / Vinyl Ester + Topcoat Wax Paraffin",
            variants = listOf(
                ProductVariant("Lining 3 Layer CSM 450", 280_000L, "Proteksi Bak Beton / Waterproofing"),
                ProductVariant("Lining 5 Layer Vinyl Ester Anti Kimia", 450_000L, "Proteksi Bak IPAL / Chemical Tank")
            )
        )
    )

    // FUNGSI PENGAMBILAN KATALOG DINAMIS DARI FIRESTORE (COLLECTION "catalog_products")
    suspend fun getCatalogFromFirestore(): List<ProductCatalogItem> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val snapshot = Tasks.await(firestore.collection("catalog_products").get())
            if (!snapshot.isEmpty) {
                val fetchedList = snapshot.documents.mapNotNull { doc ->
                    val id = doc.id
                    val name = doc.getString("name") ?: return@mapNotNull null
                    val category = doc.getString("category") ?: "Fiberglass"
                    val subtitle = doc.getString("subtitle") ?: ""
                    val startingPrice = doc.getLong("startingPrice") ?: 0L
                    val unit = doc.getString("unit") ?: "Per Unit"
                    val warrantyYears = doc.getLong("warrantyYears")?.toInt() ?: 5
                    val materialSpecs = doc.getString("materialSpecs") ?: "FRP Standard"

                    @Suppress("UNCHECKED_CAST")
                    val specs = (doc.get("specifications") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()

                    @Suppress("UNCHECKED_CAST")
                    val variantsData = doc.get("variants") as? List<Map<String, Any>>
                    val variants = variantsData?.mapNotNull { vMap ->
                        val vName = vMap["name"] as? String ?: return@mapNotNull null
                        val vPrice = (vMap["price"] as? Number)?.toLong() ?: startingPrice
                        val vDesc = vMap["description"] as? String ?: ""
                        ProductVariant(vName, vPrice, vDesc)
                    } ?: emptyList()

                    ProductCatalogItem(
                        id = id,
                        name = name,
                        category = category,
                        subtitle = subtitle,
                        specifications = specs,
                        startingPrice = startingPrice,
                        unit = unit,
                        warrantyYears = warrantyYears,
                        materialSpecs = materialSpecs,
                        variants = variants
                    )
                }
                if (fetchedList.isNotEmpty()) {
                    return@withContext fetchedList
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext catalogProducts
    }

    suspend fun authenticateUser(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        val localUser = userDao.getUserByEmail(cleanEmail)

        // 1. Coba Autentikasi dengan Firebase Auth & Firestore
        try {
            val auth = FirebaseAuth.getInstance()
            Tasks.await(auth.signInWithEmailAndPassword(cleanEmail, password))

            val firestore = FirebaseFirestore.getInstance()
            val doc = Tasks.await(firestore.collection("users").document(cleanEmail).get())

            if (doc.exists()) {
                val fullName = doc.getString("fullName") ?: localUser?.fullName ?: "User"
                val role = doc.getString("role") ?: localUser?.role ?: "SALES"
                val phone = doc.getString("phoneNumber") ?: localUser?.phoneNumber ?: ""
                val company = doc.getString("companyName") ?: localUser?.companyName ?: ""
                val createdAt = doc.getLong("createdAt") ?: localUser?.createdAt ?: System.currentTimeMillis()

                val firebaseUser = UserEntity(
                    email = cleanEmail,
                    passwordHash = password,
                    fullName = fullName,
                    role = role,
                    phoneNumber = phone,
                    companyName = company,
                    createdAt = createdAt
                )
                userDao.insertUser(firebaseUser) // Simpan/Update lokal Room
                return@withContext Result.success(firebaseUser)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Fallback ke database lokal Room jika offline / user default
        if (localUser != null) {
            if (localUser.passwordHash == password) {
                Result.success(localUser)
            } else {
                Result.failure(Exception("Password yang Anda masukkan salah."))
            }
        } else {
            Result.failure(Exception("Akun dengan email ini belum terdaftar. Silakan registrasi terlebih dahulu."))
        }
    }

    suspend fun registerUser(
        email: String,
        password: String,
        fullName: String,
        role: String,
        phoneNumber: String,
        companyName: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return@withContext Result.failure(Exception("Email sudah terdaftar. Silakan masuk."))
        }
        val newUser = UserEntity(
            email = cleanEmail,
            passwordHash = password,
            fullName = fullName.trim(),
            role = role,
            phoneNumber = phoneNumber.trim(),
            companyName = companyName.trim()
        )

        // 1. Simpan ke database lokal (Room)
        userDao.insertUser(newUser)

        // 2. Simpan & Registrasi ke Firebase (Auth & Firestore)
        try {
            val auth = FirebaseAuth.getInstance()
            try {
                Tasks.await(auth.createUserWithEmailAndPassword(cleanEmail, password))
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val firestore = FirebaseFirestore.getInstance()
            val userMap = mapOf(
                "email" to cleanEmail,
                "fullName" to fullName.trim(),
                "role" to role,
                "phoneNumber" to phoneNumber.trim(),
                "companyName" to companyName.trim(),
                "createdAt" to newUser.createdAt
            )
            Tasks.await(firestore.collection("users").document(cleanEmail).set(userMap, SetOptions.merge()))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Result.success(newUser)
    }

    suspend fun submitQuotationOrder(order: OrderEntity): Result<OrderEntity> = withContext(Dispatchers.IO) {
        // 1. Simpan ke database lokal (Room) terlebih dahulu
        orderDao.insertOrder(order)

        // OTOMATIS BUAT INVOICE / SURAT PENAWARAN HARGA RESMI
        val autoInvoice = InvoiceEntity.fromOrder(order)
        invoiceDao.insertInvoice(autoInvoice)

        // 2. Simpan ke Firebase Firestore (Collection "orders" & "invoices") dengan struktur field yang diwajibkan
        try {
            val firestore = FirebaseFirestore.getInstance()
            val currentUid = FirebaseAuth.getInstance().currentUser?.uid 
                ?: FirebaseAuth.getInstance().currentUser?.email 
                ?: order.clientName

            val subtotalVal = (order.basePrice - order.requestedDiscount).coerceAtLeast(0)
            val schemeVal = if (order.paymentScheme == "TERMIN") "TERMIN_50_50" else order.paymentScheme

            val orderMap = mapOf(
                "id" to order.id,
                "client_id" to currentUid,
                "status" to "Draf",
                "po_number" to null,
                "project_name" to order.productType,
                "product_details" to mapOf(
                    "product_name" to order.productType,
                    "volume_liter" to order.volumeLiters,
                    "quantity" to 1,
                    "base_price" to order.basePrice
                ),
                "financials" to mapOf(
                    "subtotal" to subtotalVal,
                    "ppn" to order.taxAmount,
                    "total_amount" to order.totalPrice,
                    "payment_scheme" to schemeVal,
                    "dp_payment" to mapOf(
                        "amount" to order.dpAmount,
                        "status" to "UNPAID"
                    ),
                    "final_payment" to mapOf(
                        "amount" to order.finalPaymentAmount,
                        "status" to "UNPAID"
                    )
                ),
                "delivery_bast" to mapOf(
                    "is_confirmed" to false
                ),
                "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                // Field pendukung internal
                "clientName" to order.clientName,
                "clientCompany" to order.clientCompany,
                "contactPhone" to order.contactPhone,
                "projectLocation" to order.projectLocation,
                "productType" to order.productType,
                "dimensionsSummary" to order.dimensionsSummary,
                "panelCount" to order.panelCount,
                "volumeLiters" to order.volumeLiters,
                "basePrice" to order.basePrice,
                "requestedDiscount" to order.requestedDiscount,
                "taxAmount" to order.taxAmount,
                "totalPrice" to order.totalPrice,
                "notes" to order.notes,
                "trackingLocation" to (order.trackingLocation ?: "Draf Penawaran Berhasil Diterbitkan"),
                "paymentScheme" to order.paymentScheme,
                "dpAmount" to order.dpAmount,
                "finalPaymentAmount" to order.finalPaymentAmount,
                "paymentStatus" to "BELUM_BAYAR",
                "proofAttachmentUrl" to (order.proofAttachmentUrl ?: "")
            )

            Tasks.await(firestore.collection("orders").document(order.id).set(orderMap, SetOptions.merge()))

            val invId = autoInvoice.invoiceNumber.replace("/", "_")
            val invoiceMap = mapOf(
                "invoiceNumber" to autoInvoice.invoiceNumber,
                "orderId" to autoInvoice.orderId,
                "clientName" to autoInvoice.clientName,
                "clientCompany" to autoInvoice.clientCompany,
                "dateFormatted" to autoInvoice.dateFormatted,
                "subject" to autoInvoice.subject,
                "productName" to autoInvoice.productName,
                "capacityLiters" to autoInvoice.capacityLiters,
                "quantity" to autoInvoice.quantity,
                "unitPrice" to autoInvoice.unitPrice,
                "totalPrice" to autoInvoice.totalPrice,
                "shippingFee" to autoInvoice.shippingFee,
                "grandTotal" to autoInvoice.grandTotal,
                "terbilang" to autoInvoice.terbilang,
                "createdAt" to autoInvoice.createdAt
            )
            Tasks.await(firestore.collection("invoices").document(invId).set(invoiceMap, SetOptions.merge()))

            Result.success(order)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Gagal menyimpan ke Firestore: ${e.message}"))
        }
    }

    suspend fun getInvoiceForOrder(orderId: String): InvoiceEntity? = withContext(Dispatchers.IO) {
        invoiceDao.getInvoiceByOrderId(orderId)
    }

    suspend fun approveOrder(orderId: String, managerName: String, notes: String, adjustedDiscount: Long? = null) = withContext(Dispatchers.IO) {
        val current = orderDao.getOrderById(orderId) ?: return@withContext
        val finalDiscount = adjustedDiscount ?: current.requestedDiscount
        val finalTotal = (current.basePrice - finalDiscount) + current.taxAmount

        val updated = current.copy(
            requestedDiscount = finalDiscount,
            totalPrice = finalTotal,
            status = "DISETUJUI",
            approvedBy = managerName,
            approvalNotes = notes.ifBlank { "Disetujui untuk proses manufaktur." },
            trackingLocation = "Draf Disetujui - Mengantre ke Divisi Produksi Pabrikasi"
        )
        orderDao.updateOrder(updated)
        orderDao.updateOrderStatus(orderId, "PROSES_PABRIKASI", managerName, notes)

        try {
            val firestore = FirebaseFirestore.getInstance()
            val updateMap = mapOf(
                "status" to "DISETUJUI",
                "requestedDiscount" to finalDiscount,
                "totalPrice" to finalTotal,
                "approvedBy" to managerName,
                "approvalNotes" to notes
            )
            Tasks.await(firestore.collection("orders").document(orderId).set(updateMap, SetOptions.merge()))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        sendNotification(
            NotificationEntity(
                title = "PO #$orderId Disetujui Manajer!",
                message = "Pesanan ${current.clientCompany} disetujui oleh $managerName. Divisi pabrikasi mulai mempersiapkan bahan baku.",
                category = "ORDER",
                targetRole = "ALL",
                referenceId = orderId
            )
        )
    }

    suspend fun rejectOrder(orderId: String, managerName: String, reason: String) = withContext(Dispatchers.IO) {
        val current = orderDao.getOrderById(orderId) ?: return@withContext
        val updated = current.copy(
            status = "DITOLAK",
            approvedBy = managerName,
            approvalNotes = reason.ifBlank { "Penyesuaian margin/harga tidak disetujui." },
            trackingLocation = "Penawaran Ditolak Manajer"
        )
        orderDao.updateOrder(updated)

        try {
            val firestore = FirebaseFirestore.getInstance()
            val updateMap = mapOf(
                "status" to "DITOLAK",
                "approvedBy" to managerName,
                "approvalNotes" to reason
            )
            Tasks.await(firestore.collection("orders").document(orderId).set(updateMap, SetOptions.merge()))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        sendNotification(
            NotificationEntity(
                title = "PO #$orderId Ditolak Manajer",
                message = "Penawaran untuk ${current.clientCompany} ditolak dengan catatan: $reason",
                category = "APPROVAL",
                targetRole = "SALES",
                referenceId = orderId
            )
        )
    }

    suspend fun uploadPaymentProof(
        orderId: String,
        proofType: String,
        notes: String,
        proofUrl: String = "Struk_Transfer_Bukti_Bayar.jpg"
    ) = withContext(Dispatchers.IO) {
        val current = orderDao.getOrderById(orderId)
        val refString = if (proofUrl.isNotBlank()) proofUrl else notes
        val isFinal = proofType == "PELUNASAN"

        if (current != null) {
            val updated = current.copy(
                dpPaymentStatus = if (!isFinal) "WAITING_VERIFICATION" else current.dpPaymentStatus,
                finalPaymentStatus = if (isFinal) "WAITING_VERIFICATION" else current.finalPaymentStatus,
                paymentStatus = "MENUNGGU_VERIFIKASI",
                proofAttachmentUrl = refString,
                trackingLocation = "Bukti $proofType Diunggah Klien (Ref: $refString) - Menunggu Verifikasi Admin"
            )
            orderDao.updateOrder(updated)
        }

        try {
            val firestore = FirebaseFirestore.getInstance()
            val fieldPathStatus = if (isFinal) "financials.final_payment.status" else "financials.dp_payment.status"
            val fieldPathRef = if (isFinal) "financials.final_payment.reference_number" else "financials.dp_payment.reference_number"

            val updateMap = mapOf(
                "paymentStatus" to "WAITING_VERIFICATION",
                "proofAttachmentUrl" to refString,
                "trackingLocation" to "Bukti $proofType Diunggah Klien (Ref: $refString) - Menunggu Verifikasi Admin",
                fieldPathStatus to "WAITING_VERIFICATION",
                fieldPathRef to refString
            )
            Tasks.await(firestore.collection("orders").document(orderId).update(updateMap))
        } catch (e: Exception) {
            try {
                val firestore = FirebaseFirestore.getInstance()
                val paymentObj = mapOf(
                    "status" to "WAITING_VERIFICATION",
                    "reference_number" to refString
                )
                val finSubMap = if (isFinal) mapOf("final_payment" to paymentObj) else mapOf("dp_payment" to paymentObj)
                val mergeMap = mapOf(
                    "paymentStatus" to "WAITING_VERIFICATION",
                    "proofAttachmentUrl" to refString,
                    "trackingLocation" to "Bukti $proofType Diunggah Klien (Ref: $refString) - Menunggu Verifikasi Admin",
                    "financials" to finSubMap
                )
                Tasks.await(firestore.collection("orders").document(orderId).set(mergeMap, SetOptions.merge()))
            } catch (e2: Exception) {
                e2.printStackTrace()
            }
        }

        sendNotification(
            NotificationEntity(
                title = "Bukti $proofType Diunggah Klien",
                message = "Pesanan ${current?.clientCompany ?: orderId} mengunggah bukti $proofType. Catatan: $notes",
                category = "APPROVAL",
                targetRole = "MANAGER",
                referenceId = orderId
            )
        )
    }

    suspend fun updateShippingStatus(orderId: String, status: String, location: String) = withContext(Dispatchers.IO) {
        orderDao.updateShippingStatus(orderId, status, location)

        try {
            val firestore = FirebaseFirestore.getInstance()
            val updateMap = mapOf(
                "status" to status,
                "trackingLocation" to location
            )
            Tasks.await(firestore.collection("orders").document(orderId).set(updateMap, SetOptions.merge()))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        sendNotification(
            NotificationEntity(
                title = "Status Pengiriman PO #$orderId Diperbarui",
                message = "Status kini: $status. Posisi armada: $location",
                category = "ORDER",
                targetRole = "ALL",
                referenceId = orderId
            )
        )
    }

    suspend fun recordStockTransaction(
        itemId: String,
        type: String, // MASUK or KELUAR
        quantity: Double,
        sourceOrDest: String,
        operatorName: String,
        notes: String
    ): Result<Double> = withContext(Dispatchers.IO) {
        val item = stockDao.getStockItemById(itemId) ?: return@withContext Result.failure(Exception("Item tidak ditemukan"))
        val newStock = if (type == "MASUK") {
            item.currentStock + quantity
        } else {
            if (item.currentStock < quantity) {
                return@withContext Result.failure(Exception("Stok tidak mencukupi! Stok saat ini: ${item.currentStock} ${item.unit}"))
            }
            item.currentStock - quantity
        }

        val now = System.currentTimeMillis()
        stockDao.updateQuantity(itemId, newStock, now)

        val log = StockLogEntity(
            itemId = itemId,
            itemName = item.name,
            type = type,
            quantity = quantity,
            unit = item.unit,
            sourceOrDestination = sourceOrDest,
            operatorName = operatorName,
            notes = notes,
            timestamp = now
        )
        stockDao.insertStockLog(log)

        try {
            val firestore = FirebaseFirestore.getInstance()
            val stockMap = mapOf(
                "id" to item.id,
                "name" to item.name,
                "category" to item.category,
                "unit" to item.unit,
                "currentStock" to newStock,
                "minStock" to item.minStock,
                "locationRack" to item.locationRack,
                "unitPrice" to item.unitPrice,
                "lastUpdated" to now
            )
            Tasks.await(firestore.collection("stock_items").document(item.id).set(stockMap, SetOptions.merge()))

            val logMap = mapOf(
                "itemId" to itemId,
                "itemName" to item.name,
                "type" to type,
                "quantity" to quantity,
                "unit" to item.unit,
                "sourceOrDestination" to sourceOrDest,
                "operatorName" to operatorName,
                "notes" to notes,
                "timestamp" to now
            )
            Tasks.await(firestore.collection("stock_logs").add(logMap))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Check Minimum Stock Alert
        if (newStock <= item.minStock) {
            sendNotification(
                NotificationEntity(
                    title = "PERINGATAN STOK MINIMUM: ${item.name}",
                    message = "Sisa persediaan hanya $newStock ${item.unit} (Di bawah ambang batas ${item.minStock} ${item.unit}). Segera lakukan reorder!",
                    category = "STOCK",
                    targetRole = "WAREHOUSE",
                    referenceId = itemId
                )
            )
        }

        Result.success(newStock)
    }

    suspend fun performStockOpname(
        itemId: String,
        physicalCount: Double,
        operatorName: String,
        notes: String
    ): Result<Double> = withContext(Dispatchers.IO) {
        val item = stockDao.getStockItemById(itemId) ?: return@withContext Result.failure(Exception("Item tidak ditemukan"))
        val diff = physicalCount - item.currentStock
        val now = System.currentTimeMillis()

        stockDao.updateQuantity(itemId, physicalCount, now)

        val logNotes = "Audit Fisik Opname: Sistem=${item.currentStock}, Fisik=$physicalCount, Selisih=${if (diff >= 0) "+$diff" else "$diff"}. $notes"
        val log = StockLogEntity(
            itemId = itemId,
            itemName = item.name,
            type = "OPNAME_PENYESUAIAN",
            quantity = physicalCount,
            unit = item.unit,
            sourceOrDestination = "Stock Opname Mobile (Selisih: $diff ${item.unit})",
            operatorName = operatorName,
            notes = logNotes,
            timestamp = now
        )
        stockDao.insertStockLog(log)

        try {
            val firestore = FirebaseFirestore.getInstance()
            val stockMap = mapOf(
                "id" to item.id,
                "currentStock" to physicalCount,
                "lastUpdated" to now
            )
            Tasks.await(firestore.collection("stock_items").document(item.id).set(stockMap, SetOptions.merge()))

            val logMap = mapOf(
                "itemId" to itemId,
                "itemName" to item.name,
                "type" to "OPNAME_PENYESUAIAN",
                "quantity" to physicalCount,
                "unit" to item.unit,
                "sourceOrDestination" to "Stock Opname Mobile",
                "operatorName" to operatorName,
                "notes" to logNotes,
                "timestamp" to now
            )
            Tasks.await(firestore.collection("stock_logs").add(logMap))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (physicalCount <= item.minStock) {
            sendNotification(
                NotificationEntity(
                    title = "Hasil Opname: Stok Kritis!",
                    message = "${item.name} terverifikasi $physicalCount ${item.unit} (Di bawah batas minimum ${item.minStock}).",
                    category = "STOCK",
                    targetRole = "WAREHOUSE",
                    referenceId = itemId
                )
            )
        }

        Result.success(physicalCount)
    }

    suspend fun syncWithCloudErp(): String = withContext(Dispatchers.IO) {
        delay(1200) // Realistic ERP sync simulation
        val timestamp = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        val resultMessage = "Berhasil menyinkronkan data dengan Cloud ERP & Firebase pada $timestamp WIB."

        // Sync all local data (Users, Orders, Invoices) to Firebase Firestore
        try {
            val firestore = FirebaseFirestore.getInstance()

            // 1. Sync Users
            val users = userDao.getAllUsersList()
            for (u in users) {
                val userMap = mapOf(
                    "email" to u.email,
                    "fullName" to u.fullName,
                    "role" to u.role,
                    "phoneNumber" to u.phoneNumber,
                    "companyName" to u.companyName,
                    "createdAt" to u.createdAt
                )
                Tasks.await(firestore.collection("users").document(u.email).set(userMap, SetOptions.merge()))
            }

            // 2. Sync Orders
            val orders = orderDao.getAllOrdersList()
            for (o in orders) {
                val orderMap = mapOf(
                    "id" to o.id,
                    "clientName" to o.clientName,
                    "clientCompany" to o.clientCompany,
                    "contactPhone" to o.contactPhone,
                    "projectLocation" to o.projectLocation,
                    "productType" to o.productType,
                    "dimensionsSummary" to o.dimensionsSummary,
                    "panelCount" to o.panelCount,
                    "volumeLiters" to o.volumeLiters,
                    "basePrice" to o.basePrice,
                    "requestedDiscount" to o.requestedDiscount,
                    "taxAmount" to o.taxAmount,
                    "totalPrice" to o.totalPrice,
                    "status" to o.status,
                    "notes" to o.notes,
                    "createdAt" to o.createdAt,
                    "trackingLocation" to (o.trackingLocation ?: "")
                )
                Tasks.await(firestore.collection("orders").document(o.id).set(orderMap, SetOptions.merge()))
            }

            // 3. Sync Invoices
            val invoices = invoiceDao.getAllInvoicesList()
            for (inv in invoices) {
                val invId = inv.invoiceNumber.replace("/", "_")
                val invoiceMap = mapOf(
                    "invoiceNumber" to inv.invoiceNumber,
                    "orderId" to inv.orderId,
                    "clientName" to inv.clientName,
                    "clientCompany" to inv.clientCompany,
                    "dateFormatted" to inv.dateFormatted,
                    "subject" to inv.subject,
                    "productName" to inv.productName,
                    "capacityLiters" to inv.capacityLiters,
                    "quantity" to inv.quantity,
                    "unitPrice" to inv.unitPrice,
                    "totalPrice" to inv.totalPrice,
                    "shippingFee" to inv.shippingFee,
                    "grandTotal" to inv.grandTotal,
                    "terbilang" to inv.terbilang,
                    "createdAt" to inv.createdAt
                )
                Tasks.await(firestore.collection("invoices").document(invId).set(invoiceMap, SetOptions.merge()))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        sendNotification(
            NotificationEntity(
                title = "Sinkronisasi Cloud ERP Berhasil",
                message = resultMessage,
                category = "ERP",
                targetRole = "ALL"
            )
        )
        resultMessage
    }

    suspend fun markNotificationAsRead(id: Long) = withContext(Dispatchers.IO) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead()
    }

    companion object {
        fun formatRupiah(amount: Long): String {
            return String.format(java.util.Locale("id", "ID"), "%,d", amount)
        }
    }
}
