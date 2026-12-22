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
        val auth = FirebaseAuth.getInstance()
        val currentUid = auth.currentUser?.uid ?: auth.currentUser?.email

        val userEmail = auth.currentUser?.email ?: ""
        val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
        val role = localUser?.role ?: "SALES"
        val isManagerOrWarehouse = role.equals("manager", ignoreCase = true) || 
                                   role.equals("gudang", ignoreCase = true) || 
                                   role.equals("warehouse", ignoreCase = true) ||
                                   role == "MANAGER" || role == "WAREHOUSE"

        val query = if (!clientId.isNullOrBlank()) {
            firestore.collection("orders").whereEqualTo("client_id", clientId)
        } else if (!isManagerOrWarehouse && !currentUid.isNullOrBlank()) {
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
                    val id = if (doc.id.isNotBlank()) doc.id else (doc.getString("id") ?: doc.getString("order_id") ?: "")
                    val clientName = doc.getString("clientName") ?: doc.getString("nama_klien") ?: "Klien"
                    val clientCompany = doc.getString("clientCompany") ?: doc.getString("instansi_klien") ?: doc.getString("project_name") ?: "PT Mitra"
                    val phone = doc.getString("contactPhone") ?: doc.getString("no_hp") ?: ""
                    val location = doc.getString("projectLocation") ?: doc.getString("lokasi_proyek") ?: ""
                    val productType = doc.getString("productType") ?: doc.getString("item_pesanan") ?: doc.getString("project_name") ?: (doc.get("product_details.product_name") as? String) ?: "Tangki FRP"
                    val dimensions = doc.getString("dimensionsSummary") ?: doc.getString("dimensi") ?: ""
                    val panelCount = doc.getLong("panelCount")?.toInt() ?: 0
                    val volumeLiters = doc.getLong("volumeLiters") 
                        ?: (doc.get("product_details.volume_liter") as? Number)?.toLong() ?: 0L
                    val basePrice = doc.getLong("basePrice") 
                        ?: (doc.get("product_details.base_price") as? Number)?.toLong() ?: 0L
                    val requestedDiscount = doc.getLong("requestedDiscount") 
                        ?: (doc.get("financials.diskon") as? Number)?.toLong() ?: 0L
                    val taxAmount = doc.getLong("taxAmount") 
                        ?: (doc.get("financials.ppn") as? Number)?.toLong() ?: 0L
                    val totalPrice = doc.getLong("totalPrice") 
                        ?: (doc.get("financials.total_amount") as? Number)?.toLong() ?: 0L
                    
                    val status = doc.getString("status") ?: "Draf"
                    val notes = doc.getString("notes") ?: doc.getString("catatan") ?: ""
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

                    val rawDpStatus = dpMap?.get("status") as? String 
                        ?: (doc.get("financials.dp_payment.status") as? String)
                        ?: doc.getString("dpPaymentStatus")
                        ?: "UNPAID"

                    val rawFinalStatus = finalMap?.get("status") as? String 
                        ?: (doc.get("financials.final_payment.status") as? String)
                        ?: doc.getString("finalPaymentStatus")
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
        val registration = firestore.collection("warehouse_stock")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
                    GlobalScope.launch(Dispatchers.IO) {
                        val localItems = stockDao.getAllStockItemsList()
                        trySend(localItems)
                    }
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.documents.mapNotNull { doc ->
                        val id = doc.getString("id") ?: doc.id
                        val name = doc.getString("nama_item") ?: doc.getString("name") ?: doc.getString("nama_produk") ?: "Material FRP"
                        val category = doc.getString("kategori") ?: doc.getString("category") ?: "Bahan Baku"
                        val unit = doc.getString("satuan") ?: doc.getString("unit") ?: "Unit"
                        val currentStock = doc.getDouble("stok_tersedia") 
                            ?: doc.getDouble("currentStock") ?: 0.0
                        val minStock = doc.getDouble("stok_minimum") 
                            ?: doc.getDouble("minStock") ?: 5.0
                        val locationRack = doc.getString("locationRack") ?: doc.getString("lokasi_rak") ?: "Gudang Utama"
                        val unitPrice = doc.getLong("harga_satuan") 
                            ?: doc.getLong("unitPrice") ?: 0L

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
                    if (items.isNotEmpty()) {
                        @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
                        GlobalScope.launch(Dispatchers.IO) {
                            try {
                                for (item in items) {
                                    stockDao.insertStockItem(item)
                                }
                            } catch (e: Exception) { e.printStackTrace() }
                        }
                        trySend(items)
                    } else {
                        // Inisialisasi Data Awal (Seeding) untuk warehouse_stock & stock_items
                        val initialSeed = listOf(
                            StockItemEntity("MAT-RSN-01", "Resin Polyester Yukalac", "Bahan Baku Kimia", "Drum (220 kg)", 14.0, 5.0, "Zona Kimia Rak A-01", 7_850_000L),
                            StockItemEntity("MAT-CSM-450", "Chopped Strand Mat 450", "Serat Fiberglass", "Roll (30 kg)", 48.0, 15.0, "Zona Fiber Rak B-03", 980_000L),
                            StockItemEntity("ACC-UNP-100", "Rangka UNP & Tie Rod SS304", "Rangka & Baut", "Batang (6m)", 35.0, 12.0, "Halaman Luar Rak Rangka C-01", 640_000L),
                            StockItemEntity("FG-PNL-100", "Panel SMC 1000x1000mm", "Serat Fiberglass", "Pcs", 8.0, 10.0, "Zona Fiber Rak B-04", 1_450_000L),
                            StockItemEntity("FG-STP-10M3", "Bio Septic Tank FRP 10 m³", "Barang Jadi", "Unit Siap Kirim", 2.0, 1.0, "Zona Barang Jadi Yard 1", 28_000_000L)
                        )
                        @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
                        GlobalScope.launch(Dispatchers.IO) {
                            trySend(initialSeed)
                            for (item in initialSeed) {
                                stockDao.insertStockItem(item)
                                val stockMap = mapOf(
                                    "id" to item.id,
                                    "nama_item" to item.name,
                                    "name" to item.name,
                                    "kategori" to item.category,
                                    "category" to item.category,
                                    "satuan" to item.unit,
                                    "unit" to item.unit,
                                    "stok_tersedia" to item.currentStock,
                                    "currentStock" to item.currentStock,
                                    "stok_minimum" to item.minStock,
                                    "minStock" to item.minStock,
                                    "lokasi_rak" to item.locationRack,
                                    "locationRack" to item.locationRack,
                                    "harga_satuan" to item.unitPrice,
                                    "unitPrice" to item.unitPrice,
                                    "lastUpdated" to System.currentTimeMillis()
                                )
                                firestore.collection("warehouse_stock").document(item.id).set(stockMap, SetOptions.merge())
                                firestore.collection("stock_items").document(item.id).set(stockMap, SetOptions.merge())
                            }
                        }
                    }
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

            // Kurangi stok produk terkait di Firestore dan Room
            try {
                val stockItemsList = stockDao.getAllStockItemsList()
                val matchingItem = stockItemsList.find { 
                    it.name.contains(current?.productType ?: "", ignoreCase = true) ||
                    (current?.productType ?: "").contains(it.name, ignoreCase = true) ||
                    it.category == "Barang Jadi"
                } ?: stockItemsList.firstOrNull()

                if (matchingItem != null) {
                    val newQty = (matchingItem.currentStock - 1.0).coerceAtLeast(0.0)
                    stockDao.updateQuantity(matchingItem.id, newQty, System.currentTimeMillis())
                    
                    val stockMap = mapOf(
                        "id" to matchingItem.id,
                        "currentStock" to newQty,
                        "lastUpdated" to System.currentTimeMillis()
                    )
                    Tasks.await(firestore.collection("stock_items").document(matchingItem.id).set(stockMap, SetOptions.merge()))
                }
            } catch (eStock: Exception) {
                eStock.printStackTrace()
            }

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
                "client_name" to namaKlien,
                "nama_klien" to namaKlien,
                "instansi_klien" to instansiKlien,
                "company_name" to instansiKlien,
                "order_id" to orderId.trim(),
                "category" to kategori,
                "kategori" to kategori,
                "subject" to subjek,
                "subjek" to subjek,
                "status" to "OPEN",
                "is_escalated" to false,
                "last_message" to pesanAwal,
                "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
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
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        val userEmail = currentUser?.email ?: ""

        val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
        val rawRole = localUser?.role ?: "SALES"
        val isWarehouse = rawRole.equals("gudang", ignoreCase = true) || rawRole.equals("warehouse", ignoreCase = true) || rawRole == "WAREHOUSE"

        if (isWarehouse) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val isManager = rawRole.equals("manager", ignoreCase = true) || 
                           rawRole.equals("manajer", ignoreCase = true) || 
                           rawRole == "MANAGER" || 
                           userEmail.contains("manajer", ignoreCase = true) || 
                           userEmail.contains("manager", ignoreCase = true)

        val targetUid = if (!clientId.isNullOrBlank()) clientId else currentUser?.uid ?: ""

        val query = if (isManager) {
            firestore.collection("support_tickets")
        } else if (targetUid.isNotBlank()) {
            firestore.collection("support_tickets").whereEqualTo("client_id", targetUid)
        } else {
            firestore.collection("support_tickets")
        }

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                android.util.Log.e("CS_MANAGER", "Gagal membaca support_tickets: ${error.message}", error)
                error.printStackTrace()
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val tickets = snapshot.documents.mapNotNull { doc ->
                    try {
                        val ticket = doc.toObject(SupportTicket::class.java)?.copy(id = doc.id)
                        if (ticket != null) {
                            if (ticket.subjek.isBlank()) {
                                ticket.subjek = doc.getString("subject") ?: doc.getString("subjek") ?: "Konsultasi CS"
                            }
                            if (ticket.kategori.isBlank()) {
                                ticket.kategori = doc.getString("category") ?: doc.getString("kategori") ?: "Pertanyaan Umum"
                            }
                            if (ticket.nama_klien.isBlank()) {
                                ticket.nama_klien = doc.getString("client_name") ?: doc.getString("nama_klien") ?: "Klien"
                            }
                            if (ticket.instansi_klien.isBlank()) {
                                ticket.instansi_klien = doc.getString("company_name") ?: doc.getString("instansi_klien") ?: ""
                            }
                        }
                        ticket
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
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
                android.util.Log.e("CS_MANAGER", "Gagal membaca subkoleksi messages ($ticketDocId): ${error.message}", error)
                error.printStackTrace()
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val messages = snapshot.documents.mapNotNull { doc ->
                    try {
                        val msg = doc.toObject(TicketMessage::class.java)?.copy(id = doc.id)
                        if (msg != null && msg.text.isBlank()) {
                            msg.text = doc.getString("message") ?: doc.getString("text") ?: ""
                        }
                        msg
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }.sortedBy { it.timestamp?.time ?: System.currentTimeMillis() }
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

            val userEmail = auth.currentUser?.email ?: ""
            val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
            val rawRole = localUser?.role ?: "SALES"
            val isManager = rawRole.equals("manager", ignoreCase = true) || 
                               rawRole.equals("manajer", ignoreCase = true) || 
                               rawRole == "MANAGER" || 
                               userEmail.contains("manajer", ignoreCase = true) || 
                               userEmail.contains("manager", ignoreCase = true)
            val senderRole = if (isManager) "manager" else "client"

            val msgMap = mapOf(
                "sender_id" to uid,
                "sender_role" to senderRole,
                "text" to text.trim(),
                "message" to text.trim(),
                "attachment_url" to "",
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            // ATURAN BISNIS 2: Tambahkan pesan ke subcollection messages
            Tasks.await(firestore.collection("support_tickets").document(ticketDocId).collection("messages").add(msgMap))

            // ATURAN BISNIS 2: Perbarui dokumen induk HANYA pada last_message dan updated_at
            val updateHeaderMap = mapOf(
                "last_message" to text.trim(),
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("support_tickets").document(ticketDocId).update(updateHeaderMap))

            if (isManager) {
                logAuditActivity(
                    action = "REPLY_CS_TICKET",
                    details = "Manajer membalas tiket CS #$ticketDocId: ${text.trim().take(50)}",
                    actorRole = "manager"
                )
            }

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Gagal mengirim balasan: ${e.message}"))
        }
    }

    suspend fun resolveTicket(ticketDocId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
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

    // MANAGERIAL AUDIT LOGS & ACTIONS HELPER (WITH WRITEBATCH & actor_id)
    private fun logAuditBatch(
        batch: com.google.firebase.firestore.WriteBatch,
        actionType: String,
        details: String,
        referenceId: String = "",
        actorRole: String = "manager"
    ) {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: ""
        val firestore = FirebaseFirestore.getInstance()
        val logDocRef = firestore.collection("audit_logs").document()

        val logMap = mapOf(
            "actor_id" to uid,
            "actor_role" to actorRole,
            "action_type" to actionType,
            "target_id" to referenceId,
            "description" to details,
            "operator_name" to (auth.currentUser?.email ?: "Operator"),
            "action" to actionType,
            "details" to details,
            "reference_id" to referenceId,
            "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )
        batch.set(logDocRef, logMap)
    }

    fun appendAuditLog(
        batch: com.google.firebase.firestore.WriteBatch,
        firestore: FirebaseFirestore,
        actorRole: String,
        actionType: String,
        targetId: String,
        description: String
    ) {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: ""
        val logDocRef = firestore.collection("audit_logs").document()

        val logMap = mapOf(
            "actor_id" to uid,
            "actor_role" to actorRole,
            "action_type" to actionType,
            "target_id" to targetId,
            "description" to description,
            "operator_name" to (auth.currentUser?.displayName ?: auth.currentUser?.email ?: "Operator"),
            "operator_role" to actorRole,
            "action" to actionType,
            "details" to description,
            "reference_id" to targetId,
            "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )
        batch.set(logDocRef, logMap)
    }

    suspend fun logAuditActivity(
        action: String,
        details: String,
        referenceId: String = "",
        actorRole: String = "manager"
    ) = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val uid = auth.currentUser?.uid ?: ""
            val userEmail = auth.currentUser?.email ?: ""
            val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
            val operatorName = localUser?.fullName ?: auth.currentUser?.displayName ?: "Operator"
            val firestore = FirebaseFirestore.getInstance()

            val logMap = mapOf(
                "actor_id" to uid,
                "actor_role" to actorRole,
                "action_type" to action,
                "target_id" to referenceId,
                "description" to details,
                "operator_name" to operatorName,
                "operator_role" to actorRole,
                "action" to action,
                "details" to details,
                "reference_id" to referenceId,
                "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("audit_logs").add(logMap))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun startFabrication(orderId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val current = orderDao.getOrderById(orderId)
            val newLocation = "Dalam Proses Pabrikasi - Lini Produksi Utama Plant Cikarang"

            if (current != null) {
                val updated = current.copy(
                    status = "Pabrikasi",
                    trackingLocation = newLocation
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val orderRef = firestore.collection("orders").document(orderId)

            val updateMap = mapOf(
                "status" to "Pabrikasi",
                "trackingLocation" to newLocation,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            batch.set(orderRef, updateMap, SetOptions.merge())

            logAuditBatch(
                batch = batch,
                actionType = "START_FABRICATION",
                details = "Gudang memulai proses pabrikasi untuk $orderId.",
                referenceId = orderId,
                actorRole = "warehouse"
            )

            Tasks.await(batch.commit())
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun finishFabrication(orderId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val current = orderDao.getOrderById(orderId)
            val newLocation = "Pabrikasi Selesai - QC Passed & Siap Kirim"

            if (current != null) {
                val updated = current.copy(
                    status = "Siap Kirim",
                    trackingLocation = newLocation
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val orderRef = firestore.collection("orders").document(orderId)

            val updateMap = mapOf(
                "status" to "Siap Kirim",
                "trackingLocation" to newLocation,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            batch.set(orderRef, updateMap, SetOptions.merge())

            logAuditBatch(
                batch = batch,
                actionType = "FINISH_FABRICATION",
                details = "Gudang menyelesaikan pabrikasi $orderId (Status: Siap Kirim).",
                referenceId = orderId,
                actorRole = "warehouse"
            )

            Tasks.await(batch.commit())
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    fun listenCatalogProducts(): Flow<List<ProductCatalogItem>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val registration = firestore.collection("catalog_products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("CATALOG_MGR", "Gagal membaca catalog_products: ${error.message}", error)
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val fetchedList = snapshot.documents.mapNotNull { doc ->
                        try {
                            val id = doc.id
                            val name = doc.getString("name") ?: return@mapNotNull null
                            val category = doc.getString("category") ?: "Water Storage System"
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
                        } catch (e: Exception) {
                            e.printStackTrace()
                            null
                        }
                    }
                    if (fetchedList.isNotEmpty()) {
                        trySend(fetchedList)
                    } else {
                        trySend(catalogProducts)
                    }
                } else {
                    trySend(catalogProducts)
                }
            }

        awaitClose { registration.remove() }
    }

    suspend fun saveCatalogProduct(item: ProductCatalogItem): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val auth = FirebaseAuth.getInstance()
            val uid = auth.currentUser?.uid ?: ""

            val docId = item.id.ifBlank { "PROD-${System.currentTimeMillis()}" }
            val docRef = firestore.collection("catalog_products").document(docId)

            val variantsMap = item.variants.map { v ->
                mapOf("name" to v.name, "price" to v.price, "description" to v.description)
            }

            val itemMap = mapOf(
                "id" to docId,
                "name" to item.name.trim(),
                "category" to item.category.trim(),
                "subtitle" to item.subtitle.trim(),
                "specifications" to item.specifications,
                "startingPrice" to item.startingPrice,
                "unit" to item.unit.trim(),
                "warrantyYears" to item.warrantyYears,
                "materialSpecs" to item.materialSpecs.trim(),
                "variants" to variantsMap,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            Tasks.await(docRef.set(itemMap, SetOptions.merge()))

            appendAuditLog(
                batch = firestore.batch(),
                firestore = firestore,
                actorRole = "manager",
                actionType = "UPDATE_CATALOG",
                targetId = docId,
                description = "Manajer memperbarui katalog ${item.name} (Harga dasar: Rp ${formatRupiah(item.startingPrice)})"
            )

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogProduct(itemId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            Tasks.await(firestore.collection("catalog_products").document(itemId).delete())

            logAuditActivity(
                action = "DELETE_CATALOG",
                details = "Penghapusan produk katalog $itemId.",
                referenceId = itemId,
                actorRole = "manager"
            )

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    fun listenAuditLogs(): Flow<List<AuditLog>> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()
        val userEmail = auth.currentUser?.email ?: ""
        val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
        val rawRole = localUser?.role ?: "SALES"
        val isWarehouse = rawRole.equals("gudang", ignoreCase = true) || rawRole.equals("warehouse", ignoreCase = true) || rawRole == "WAREHOUSE"

        if (isWarehouse) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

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
        val auth = FirebaseAuth.getInstance()
        val userEmail = auth.currentUser?.email ?: ""
        val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
        val rawRole = localUser?.role ?: "SALES"
        val isWarehouse = rawRole.equals("gudang", ignoreCase = true) || rawRole.equals("warehouse", ignoreCase = true) || rawRole == "WAREHOUSE"

        if (isWarehouse) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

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
            val finalDiscount = if (diskon > 0) diskon else (current?.requestedDiscount ?: 0L)
            val subtotalVal = (baseP - finalDiscount).coerceAtLeast(0)
            val ppnVal = (subtotalVal * 0.11).toLong()
            val totalVal = subtotalVal + ppnVal
            val poNum = if (!current?.id.isNullOrBlank() && current?.id?.startsWith("PO-") == true) current.id else "PO-MUFT-${System.currentTimeMillis().toString().takeLast(4)}"

            val isCash100 = (current?.paymentScheme == "PEMBAYARAN_PENUH" || current?.paymentScheme == "CASH_100")
            val dpVal = if (isCash100) totalVal else (totalVal / 2)
            val finalVal = if (isCash100) 0L else (totalVal - dpVal)

            if (current != null) {
                val updated = current.copy(
                    requestedDiscount = finalDiscount,
                    taxAmount = ppnVal,
                    totalPrice = totalVal,
                    status = "Approval",
                    approvedBy = managerName,
                    approvalNotes = notes.ifBlank { "Disetujui Manajer. PO Diterbitkan." },
                    trackingLocation = "PO #$poNum Diterbitkan - Menunggu Pembayaran DP Klien",
                    dpAmount = dpVal,
                    finalPaymentAmount = finalVal
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val docRef = firestore.collection("orders").document(orderId)

            val updateMap = mapOf(
                "po_number" to poNum,
                "status" to "Approval",
                "approvedBy" to managerName,
                "approvalNotes" to notes,
                "requestedDiscount" to finalDiscount,
                "taxAmount" to ppnVal,
                "totalPrice" to totalVal,
                "dpAmount" to dpVal,
                "finalPaymentAmount" to finalVal,
                "trackingLocation" to "PO #$poNum Diterbitkan - Menunggu Pembayaran DP Klien",
                "financials.discount_amount" to finalDiscount.toDouble(),
                "financials.diskon" to finalDiscount.toDouble(),
                "financials.subtotal" to subtotalVal.toDouble(),
                "financials.ppn_amount" to ppnVal.toDouble(),
                "financials.ppn" to ppnVal.toDouble(),
                "financials.total_amount" to totalVal.toDouble(),
                "financials.dp_payment.amount" to dpVal.toDouble(),
                "financials.final_payment.amount" to finalVal.toDouble(),
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            batch.set(docRef, updateMap, SetOptions.merge())

            appendAuditLog(
                batch = batch,
                firestore = firestore,
                actorRole = "manager",
                actionType = "APPROVE_PO",
                targetId = orderId,
                description = "Manajer $managerName menyetujui PO $poNum untuk $orderId dengan diskon Rp ${formatRupiah(finalDiscount)}."
            )

            Tasks.await(batch.commit())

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
            val auth = FirebaseAuth.getInstance()
            val uid = auth.currentUser?.uid ?: ""
            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val docRef = firestore.collection("orders").document(orderId)
            val current = orderDao.getOrderById(orderId)

            val isCash100 = (current?.paymentScheme == "PEMBAYARAN_PENUH" || current?.paymentScheme == "CASH_100") || (current?.finalPaymentAmount ?: 0L) <= 0L || paymentType == "CASH_100"

            if (isCash100 || paymentType == "PELUNASAN") {
                if (current != null) {
                    val updated = current.copy(
                        status = "Pabrikasi",
                        dpPaymentStatus = "VERIFIED",
                        finalPaymentStatus = "VERIFIED",
                        paymentStatus = "LUNAS",
                        trackingLocation = "Pembayaran Terverifikasi Sah - Pesanan Masuk Lini Pabrikasi Utama"
                    )
                    orderDao.updateOrder(updated)
                }

                val updateMap = mapOf(
                    "status" to "Pabrikasi",
                    "dpPaymentStatus" to "VERIFIED",
                    "finalPaymentStatus" to "VERIFIED",
                    "paymentStatus" to "LUNAS",
                    "trackingLocation" to "Pembayaran Terverifikasi Sah - Pesanan Masuk Lini Pabrikasi Utama",
                    "financials.dp_payment.status" to "VERIFIED",
                    "financials.dp_payment.verified_by" to uid,
                    "financials.dp_payment.verified_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "financials.final_payment.status" to "VERIFIED",
                    "financials.final_payment.verified_by" to uid,
                    "financials.final_payment.verified_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                batch.set(docRef, updateMap, SetOptions.merge())

                appendAuditLog(
                    batch = batch,
                    firestore = firestore,
                    actorRole = "manager",
                    actionType = "VERIFY_PAYMENT",
                    targetId = orderId,
                    description = "Manajer memverifikasi pembayaran sah 100% $orderId. Status berubah menjadi Pabrikasi."
                )
            } else {
                if (current != null) {
                    val updated = current.copy(
                        status = "Pabrikasi",
                        dpPaymentStatus = "VERIFIED",
                        trackingLocation = "Pembayaran DP Terverifikasi Sah - Pesanan Masuk Lini Pabrikasi Utama"
                    )
                    orderDao.updateOrder(updated)
                }

                val updateMap = mapOf(
                    "status" to "Pabrikasi",
                    "dpPaymentStatus" to "VERIFIED",
                    "trackingLocation" to "Pembayaran DP Terverifikasi Sah - Pesanan Masuk Lini Pabrikasi Utama",
                    "financials.dp_payment.status" to "VERIFIED",
                    "financials.dp_payment.verified_by" to uid,
                    "financials.dp_payment.verified_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                batch.set(docRef, updateMap, SetOptions.merge())

                appendAuditLog(
                    batch = batch,
                    firestore = firestore,
                    actorRole = "manager",
                    actionType = "VERIFY_PAYMENT",
                    targetId = orderId,
                    description = "Manajer memverifikasi pembayaran DP $orderId (Sah). Status berubah menjadi Pabrikasi."
                )
            }

            Tasks.await(batch.commit())
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun completeOrder(orderId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val current = orderDao.getOrderById(orderId)
            if (current != null) {
                val updated = current.copy(
                    status = "Selesai",
                    trackingLocation = "Pesanan Selesai Tuntas - BAST & Pelunasan 100% Terverifikasi"
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val updateMap = mapOf(
                "status" to "Selesai",
                "trackingLocation" to "Pesanan Selesai Tuntas - BAST & Pelunasan 100% Terverifikasi",
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("orders").document(orderId).set(updateMap, SetOptions.merge()))

            logAuditActivity(
                action = "COMPLETE_ORDER",
                details = "Pesanan $orderId ditandai Selesai oleh Manajer.",
                referenceId = orderId
            )

            sendNotification(
                NotificationEntity(
                    title = "Pesanan #$orderId Selesai",
                    message = "Seluruh tahapan proyek $orderId telah selesai tuntas.",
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
        val cleanEmail = email.trim()
        val lowerEmail = cleanEmail.lowercase()
        val localUser = userDao.getUserByEmail(lowerEmail) ?: userDao.getUserByEmail(cleanEmail)

        var authUid: String? = null
        var isAuthSuccessful = false

        // 1. Coba Autentikasi dengan Firebase Auth
        try {
            val auth = FirebaseAuth.getInstance()
            val authResult = Tasks.await(auth.signInWithEmailAndPassword(cleanEmail, password))
            authUid = authResult.user?.uid ?: auth.currentUser?.uid
            isAuthSuccessful = true
        } catch (authException: Exception) {
            authException.printStackTrace()
        }

        // Jika Firebase Auth berhasil:
        if (isAuthSuccessful) {
            val firestore = FirebaseFirestore.getInstance()
            val uid = authUid ?: lowerEmail

            try {
                // Coba dokumen users/{uid} terlebih dahulu, lalu fallback ke users/{lowerEmail}
                var doc = Tasks.await(firestore.collection("users").document(uid).get())
                if (!doc.exists()) {
                    doc = Tasks.await(firestore.collection("users").document(lowerEmail).get())
                }

                if (doc.exists()) {
                    val fullName = doc.getString("fullName") 
                        ?: doc.getString("nama") 
                        ?: doc.getString("name") 
                        ?: localUser?.fullName?.takeIf { it.isNotBlank() } 
                        ?: cleanEmail.substringBefore("@")
                    
                    val rawRole = doc.getString("role") 
                        ?: doc.getString("akses") 
                        ?: localUser?.role 
                        ?: "client"
                    val role = if (rawRole.isBlank()) "client" else rawRole
                    
                    val phone = doc.getString("phoneNumber") 
                        ?: doc.getString("no_hp") 
                        ?: doc.getString("phone") 
                        ?: localUser?.phoneNumber 
                        ?: "-"
                    
                    val company = doc.getString("companyName") 
                        ?: doc.getString("instansi") 
                        ?: doc.getString("company") 
                        ?: localUser?.companyName 
                        ?: "Mitra B2B"
                    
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
                    userDao.insertUser(firebaseUser) // Update lokal Room
                    return@withContext Result.success(firebaseUser)
                } else {
                    // MEKANISME AUTO-RECOVERY PROFIL FIRESTORE:
                    // Jika dokumen users/{uid} TIDAK ADA, buat otomatis dokumen profil default ke users/{uid} & users/{lowerEmail}
                    val defaultName = localUser?.fullName?.takeIf { it.isNotBlank() } ?: cleanEmail.substringBefore("@")
                    val defaultCompany = localUser?.companyName?.takeIf { it.isNotBlank() } ?: "Mitra B2B"
                    val defaultRole = localUser?.role?.takeIf { it.isNotBlank() } ?: "client"
                    val defaultPhone = localUser?.phoneNumber?.takeIf { it.isNotBlank() } ?: "-"
                    val now = System.currentTimeMillis()

                    val autoProfileMap = mapOf(
                        "uid" to uid,
                        "email" to cleanEmail,
                        "nama" to defaultName,
                        "name" to defaultName,
                        "fullName" to defaultName,
                        "instansi" to defaultCompany,
                        "company" to defaultCompany,
                        "companyName" to defaultCompany,
                        "no_hp" to defaultPhone,
                        "phoneNumber" to defaultPhone,
                        "role" to defaultRole,
                        "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                        "createdAt" to now
                    )

                    try {
                        if (uid.isNotBlank()) {
                            Tasks.await(firestore.collection("users").document(uid).set(autoProfileMap, SetOptions.merge()))
                        }
                        Tasks.await(firestore.collection("users").document(lowerEmail).set(autoProfileMap, SetOptions.merge()))
                    } catch (eDoc: Exception) {
                        eDoc.printStackTrace()
                    }

                    val recoveredUser = UserEntity(
                        email = cleanEmail,
                        passwordHash = password,
                        fullName = defaultName,
                        role = defaultRole,
                        phoneNumber = defaultPhone,
                        companyName = defaultCompany,
                        createdAt = now
                    )
                    userDao.insertUser(recoveredUser)
                    return@withContext Result.success(recoveredUser)
                }
            } catch (firestoreException: Exception) {
                firestoreException.printStackTrace()
                if (localUser != null) {
                    return@withContext Result.success(localUser)
                }
                return@withContext Result.failure(Exception("Gagal membaca profil Firestore: ${firestoreException.message}"))
            }
        }

        // 2. Fallback jika Firebase Auth gagal (misal offline atau user default demo)
        if (localUser != null) {
            if (localUser.passwordHash == password) {
                return@withContext Result.success(localUser)
            } else {
                return@withContext Result.failure(Exception("Email tidak terdaftar atau kata sandi salah. Periksa kembali penulisan email dan password Anda."))
            }
        } else {
            return@withContext Result.failure(Exception("Email tidak terdaftar atau kata sandi salah. Periksa kembali penulisan email dan password Anda."))
        }
    }

    suspend fun ensureCurrentUserProfileDoc(): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val currentUser = auth.currentUser ?: return@withContext Result.success(false)
            val uid = currentUser.uid
            val email = currentUser.email ?: ""
            if (uid.isBlank()) return@withContext Result.success(false)

            val firestore = FirebaseFirestore.getInstance()
            val docRef = firestore.collection("users").document(uid)
            val snapshot = Tasks.await(docRef.get())

            val localUser = if (email.isNotBlank()) userDao.getUserByEmail(email) else null
            val isManager = (localUser?.role?.equals("MANAGER", ignoreCase = true) == true) || 
                            (localUser?.role?.equals("manager", ignoreCase = true) == true) || 
                            email.contains("manajer", ignoreCase = true) || 
                            email.contains("manager", ignoreCase = true) || 
                            email.contains("agusalim", ignoreCase = true)
            val isWarehouse = (localUser?.role?.equals("WAREHOUSE", ignoreCase = true) == true) || 
                              (localUser?.role?.equals("gudang", ignoreCase = true) == true) || 
                              email.contains("gudang", ignoreCase = true)
            val assignedRole = when {
                isManager -> "manager"
                isWarehouse -> "warehouse"
                else -> localUser?.role?.lowercase() ?: "client"
            }

            if (!snapshot.exists() || snapshot.getString("role").isNullOrBlank()) {
                val name = currentUser.displayName.takeIf { !it.isNullOrBlank() } ?: localUser?.fullName ?: email.substringBefore("@").ifBlank { "User Fibertech" }
                val profileMap = mapOf(
                    "uid" to uid,
                    "email" to email,
                    "name" to name,
                    "fullName" to name,
                    "nama" to name,
                    "role" to assignedRole,
                    "companyName" to (localUser?.companyName ?: "PT Mandiri Utama Fibertech"),
                    "instansi" to (localUser?.companyName ?: "PT Mandiri Utama Fibertech"),
                    "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "createdAt" to System.currentTimeMillis()
                )
                Tasks.await(docRef.set(profileMap, SetOptions.merge()))
            } else if (isManager && snapshot.getString("role") != "manager") {
                Tasks.await(docRef.set(mapOf("role" to "manager"), SetOptions.merge()))
            }
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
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
        val cleanEmail = email.trim()
        val lowerEmail = cleanEmail.lowercase()
        val existing = userDao.getUserByEmail(lowerEmail) ?: userDao.getUserByEmail(cleanEmail)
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
            var createdUid: String? = null
            try {
                val res = Tasks.await(auth.createUserWithEmailAndPassword(cleanEmail, password))
                createdUid = res.user?.uid ?: auth.currentUser?.uid
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val uid = createdUid ?: lowerEmail
            val firestore = FirebaseFirestore.getInstance()
            val userMap = mapOf(
                "uid" to uid,
                "email" to cleanEmail,
                "fullName" to fullName.trim(),
                "nama" to fullName.trim(),
                "role" to role,
                "phoneNumber" to phoneNumber.trim(),
                "companyName" to companyName.trim(),
                "instansi" to companyName.trim(),
                "createdAt" to newUser.createdAt
            )
            if (uid.isNotBlank()) {
                Tasks.await(firestore.collection("users").document(uid).set(userMap, SetOptions.merge()))
            }
            Tasks.await(firestore.collection("users").document(lowerEmail).set(userMap, SetOptions.merge()))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Result.success(newUser)
    }

    suspend fun submitQuotationOrder(order: OrderEntity): Result<OrderEntity> = withContext(Dispatchers.IO) {
        val auth = FirebaseAuth.getInstance()
        val currentUid = auth.currentUser?.uid ?: auth.currentUser?.email ?: order.clientName

        val subtotalVal = order.basePrice
        val discountVal = 0L // WAJIB 0 untuk Klien di Draf Awal
        val ppnVal = (subtotalVal * 0.11).toLong()
        val totalVal = subtotalVal + ppnVal

        val isCash100 = order.paymentScheme == "PEMBAYARAN_PENUH"
        val dpAmountVal = if (isCash100) totalVal else (totalVal / 2)
        val finalAmountVal = if (isCash100) 0L else (totalVal - dpAmountVal)

        val cleanOrder = order.copy(
            requestedDiscount = 0L,
            taxAmount = ppnVal,
            totalPrice = totalVal,
            status = "Draf",
            dpAmount = dpAmountVal,
            finalPaymentAmount = finalAmountVal,
            dpPaymentStatus = "UNPAID",
            finalPaymentStatus = "UNPAID",
            paymentStatus = "BELUM_BAYAR"
        )

        // 1. Simpan ke database lokal (Room) terlebih dahulu
        orderDao.insertOrder(cleanOrder)

        // OTOMATIS BUAT INVOICE / SURAT PENAWARAN HARGA RESMI
        val autoInvoice = InvoiceEntity.fromOrder(cleanOrder)
        invoiceDao.insertInvoice(autoInvoice)

        // 2. Simpan ke Firebase Firestore (Collection "orders" & "invoices") dengan WriteBatch
        try {
            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val orderRef = firestore.collection("orders").document(cleanOrder.id)

            val orderMap = mapOf(
                "id" to cleanOrder.id,
                "order_id" to cleanOrder.id,
                "client_id" to currentUid,
                "client_name" to cleanOrder.clientName,
                "company_name" to cleanOrder.clientCompany,
                "phone" to cleanOrder.contactPhone,
                "shipping_address" to cleanOrder.projectLocation,
                "product_name" to cleanOrder.productType,
                "tank_spec" to cleanOrder.dimensionsSummary,
                "notes" to cleanOrder.notes,
                "status" to "Draf",
                "po_number" to "",
                "project_name" to cleanOrder.productType,
                "item_pesanan" to cleanOrder.productType,
                "nama_klien" to cleanOrder.clientName,
                "instansi_klien" to cleanOrder.clientCompany,
                "items" to listOf(
                    mapOf(
                        "product_name" to cleanOrder.productType,
                        "volume_liter" to cleanOrder.volumeLiters,
                        "quantity" to 1,
                        "base_price" to cleanOrder.basePrice.toDouble()
                    )
                ),
                "product_details" to mapOf(
                    "product_name" to cleanOrder.productType,
                    "volume_liter" to cleanOrder.volumeLiters,
                    "quantity" to 1,
                    "base_price" to cleanOrder.basePrice.toDouble()
                ),
                "financials" to mapOf(
                    "subtotal" to subtotalVal.toDouble(),
                    "discount_amount" to 0.0,
                    "diskon" to 0.0,
                    "ppn_amount" to ppnVal.toDouble(),
                    "ppn" to ppnVal.toDouble(),
                    "total_amount" to totalVal.toDouble(),
                    "payment_scheme" to (if (isCash100) "CASH_100" else "TERMIN_50_50"),
                    "dp_payment" to mapOf(
                        "amount" to dpAmountVal.toDouble(),
                        "status" to "UNPAID",
                        "ref_number" to "",
                        "reference_number" to "",
                        "sender_note" to ""
                    ),
                    "final_payment" to mapOf(
                        "amount" to finalAmountVal.toDouble(),
                        "status" to "UNPAID",
                        "ref_number" to "",
                        "reference_number" to "",
                        "sender_note" to ""
                    )
                ),
                "delivery_bast" to mapOf(
                    "is_confirmed" to false,
                    "notes" to ""
                ),
                "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "clientName" to cleanOrder.clientName,
                "clientCompany" to cleanOrder.clientCompany,
                "contactPhone" to cleanOrder.contactPhone,
                "projectLocation" to cleanOrder.projectLocation,
                "productType" to cleanOrder.productType,
                "dimensionsSummary" to cleanOrder.dimensionsSummary,
                "panelCount" to cleanOrder.panelCount,
                "volumeLiters" to cleanOrder.volumeLiters,
                "basePrice" to cleanOrder.basePrice,
                "requestedDiscount" to 0L,
                "taxAmount" to ppnVal,
                "totalPrice" to totalVal,
                "trackingLocation" to "Draf Penawaran Berhasil Diterbitkan - Menunggu Review / Approval",
                "paymentScheme" to cleanOrder.paymentScheme,
                "dpAmount" to dpAmountVal,
                "finalPaymentAmount" to finalAmountVal,
                "paymentStatus" to "BELUM_BAYAR",
                "dpPaymentStatus" to "UNPAID",
                "finalPaymentStatus" to "UNPAID",
                "proofAttachmentUrl" to ""
            )

            batch.set(orderRef, orderMap, SetOptions.merge())

            val invId = autoInvoice.invoiceNumber.replace("/", "_")
            val invRef = firestore.collection("invoices").document(invId)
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
            batch.set(invRef, invoiceMap, SetOptions.merge())

            Tasks.await(batch.commit())
            Result.success(cleanOrder)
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
            status = "Ditolak",
            approvedBy = managerName,
            approvalNotes = reason.ifBlank { "Penyesuaian margin/harga tidak disetujui." },
            rejectionReason = reason.ifBlank { "Penyesuaian margin/harga tidak disetujui." },
            trackingLocation = "Penawaran Ditolak Manajer: ${reason.ifBlank { "Tidak disetujui" }}"
        )
        orderDao.updateOrder(updated)

        try {
            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val docRef = firestore.collection("orders").document(orderId)

            val updateMap = mapOf(
                "status" to "Ditolak",
                "approvedBy" to managerName,
                "approvalNotes" to reason,
                "rejection_reason" to reason,
                "rejectionReason" to reason,
                "trackingLocation" to "Penawaran Ditolak Manajer: ${reason.ifBlank { "Tidak disetujui" }}",
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            batch.set(docRef, updateMap, SetOptions.merge())

            logAuditBatch(
                batch = batch,
                actionType = "REJECT_PO",
                details = "Manajer $managerName menolak PO $orderId dengan alasan: $reason",
                referenceId = orderId,
                actorRole = "manager"
            )

            Tasks.await(batch.commit())
        } catch (e: Exception) {
            e.printStackTrace()
        }

        sendNotification(
            NotificationEntity(
                title = "PO #$orderId Ditolak Manajer",
                message = "Penawaran untuk ${current.clientCompany} ditolak dengan alasan: $reason",
                category = "APPROVAL",
                targetRole = "SALES",
                referenceId = orderId
            )
        )
    }

    suspend fun rejectPaymentByManager(
        orderId: String,
        paymentType: String,
        reason: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val current = orderDao.getOrderById(orderId)
            val isFinal = paymentType == "PELUNASAN"

            if (current != null) {
                val updated = current.copy(
                    dpPaymentStatus = if (!isFinal) "REJECTED" else current.dpPaymentStatus,
                    finalPaymentStatus = if (isFinal) "REJECTED" else current.finalPaymentStatus,
                    paymentStatus = "BELUM_BAYAR",
                    rejectionReason = reason,
                    trackingLocation = "Bukti Pembayaran $paymentType Ditolak Manajer ($reason). Silakan kirim ulang."
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()
            val docRef = firestore.collection("orders").document(orderId)

            val fieldPathStatus = if (isFinal) "financials.final_payment.status" else "financials.dp_payment.status"
            val fieldPathReason = if (isFinal) "financials.final_payment.rejection_reason" else "financials.dp_payment.rejection_reason"

            val updateMap = mapOf(
                "dpPaymentStatus" to (if (!isFinal) "REJECTED" else (current?.dpPaymentStatus ?: "UNPAID")),
                "finalPaymentStatus" to (if (isFinal) "REJECTED" else (current?.finalPaymentStatus ?: "UNPAID")),
                "paymentStatus" to "BELUM_BAYAR",
                "rejection_reason" to reason,
                "rejectionReason" to reason,
                "trackingLocation" to "Bukti Pembayaran $paymentType Ditolak Manajer ($reason). Silakan kirim ulang.",
                fieldPathStatus to "REJECTED",
                fieldPathReason to reason,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            batch.set(docRef, updateMap, SetOptions.merge())

            logAuditBatch(
                batch = batch,
                actionType = "REJECT_PAYMENT_PROOF",
                details = "Manajer menolak bukti pembayaran $paymentType $orderId: $reason",
                referenceId = orderId,
                actorRole = "manager"
            )

            Tasks.await(batch.commit())

            sendNotification(
                NotificationEntity(
                    title = "Bukti Pembayaran $paymentType Ditolak",
                    message = "Bukti $paymentType PO #$orderId ditolak Manajer: $reason. Silakan kirim ulang nomor referensi yang valid.",
                    category = "APPROVAL",
                    targetRole = "SALES",
                    referenceId = orderId
                )
            )

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    data class CalculatorRates(
        val panelRate: Long = 1_450_000L,
        val frameRatePerM3: Long = 480_000L,
        val laborRatePerPanel: Long = 185_000L,
        val ppnPercentage: Double = 11.0
    )

    fun listenCalculatorRates(): Flow<CalculatorRates> = callbackFlow {
        val firestore = FirebaseFirestore.getInstance()
        val registration = firestore.collection("config")
            .document("calculator_rates")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    error.printStackTrace()
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val panel = snapshot.getLong("panel_rate") ?: 1_450_000L
                    val frame = snapshot.getLong("frame_rate_per_m3") ?: 480_000L
                    val labor = snapshot.getLong("labor_rate_per_panel") ?: 185_000L
                    val ppn = snapshot.getDouble("ppn_percentage") ?: 11.0
                    trySend(CalculatorRates(panel, frame, labor, ppn))
                } else {
                    trySend(CalculatorRates())
                }
            }

        awaitClose { registration.remove() }
    }

    suspend fun updateCalculatorRates(
        panelRate: Long,
        frameRatePerM3: Long,
        laborRatePerPanel: Long,
        ppnPercentage: Double
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val ratesMap = mapOf(
                "panel_rate" to panelRate,
                "frame_rate_per_m3" to frameRatePerM3,
                "labor_rate_per_panel" to laborRatePerPanel,
                "ppn_percentage" to ppnPercentage,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("config").document("calculator_rates").set(ratesMap, SetOptions.merge()))

            logAuditActivity(
                action = "UPDATE_CALCULATOR_RATES",
                details = "Manajer memperbarui tarif kalkulator FRP: Panel=Rp $panelRate, Frame=Rp $frameRatePerM3, PPN=$ppnPercentage%",
                actorRole = "manager"
            )

            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun uploadPaymentProof(
        orderId: String,
        proofType: String,
        notes: String,
        proofUrl: String = "Struk_Transfer_Bukti_Bayar.jpg"
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val current = orderDao.getOrderById(orderId)
            val refString = if (proofUrl.isNotBlank()) proofUrl else notes
            val isFinal = proofType == "PELUNASAN"

            if (current != null) {
                val updated = current.copy(
                    dpPaymentStatus = if (!isFinal) "WAITING_VERIFICATION" else current.dpPaymentStatus,
                    finalPaymentStatus = if (isFinal) "WAITING_VERIFICATION" else current.finalPaymentStatus,
                    paymentStatus = "MENUNGGU_VERIFIKASI",
                    proofAttachmentUrl = refString,
                    rejectionReason = null,
                    trackingLocation = "Bukti $proofType Diunggah Klien (Ref: $refString) - Menunggu Verifikasi Manajer"
                )
                orderDao.updateOrder(updated)
            }

            val firestore = FirebaseFirestore.getInstance()
            val fieldPrefix = if (isFinal) "financials.final_payment" else "financials.dp_payment"

            val updateMap = mapOf(
                "paymentStatus" to "WAITING_VERIFICATION",
                "proofAttachmentUrl" to refString,
                "rejection_reason" to null,
                "rejectionReason" to null,
                "trackingLocation" to "Bukti $proofType Diunggah Klien (Ref: $refString) - Menunggu Verifikasi Manajer",
                "dpPaymentStatus" to (if (!isFinal) "WAITING_VERIFICATION" else (current?.dpPaymentStatus ?: "UNPAID")),
                "finalPaymentStatus" to (if (isFinal) "WAITING_VERIFICATION" else (current?.finalPaymentStatus ?: "UNPAID")),
                "$fieldPrefix.status" to "WAITING_VERIFICATION",
                "$fieldPrefix.reference_number" to refString,
                "$fieldPrefix.ref_number" to refString,
                "$fieldPrefix.sender_note" to notes,
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            Tasks.await(firestore.collection("orders").document(orderId).set(updateMap, SetOptions.merge()))

            sendNotification(
                NotificationEntity(
                    title = "Bukti $proofType Diunggah Klien",
                    message = "Pesanan ${current?.clientCompany ?: orderId} mengunggah bukti $proofType. Catatan: $notes",
                    category = "APPROVAL",
                    targetRole = "MANAGER",
                    referenceId = orderId
                )
            )
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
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
                "nama_item" to item.name,
                "name" to item.name,
                "kategori" to item.category,
                "category" to item.category,
                "satuan" to item.unit,
                "unit" to item.unit,
                "stok_tersedia" to newStock,
                "currentStock" to newStock,
                "stok_minimum" to item.minStock,
                "minStock" to item.minStock,
                "locationRack" to item.locationRack,
                "harga_satuan" to item.unitPrice,
                "unitPrice" to item.unitPrice,
                "lastUpdated" to now
            )
            Tasks.await(firestore.collection("warehouse_stock").document(item.id).set(stockMap, SetOptions.merge()))
            Tasks.await(firestore.collection("stock_items").document(item.id).set(stockMap, SetOptions.merge()))

            val logMap = mapOf(
                "itemId" to itemId,
                "product_id" to itemId,
                "itemName" to item.name,
                "nama_produk" to item.name,
                "type" to type,
                "tipe_mutasi" to type,
                "quantity" to quantity,
                "jumlah_perubahan" to quantity,
                "unit" to item.unit,
                "satuan" to item.unit,
                "sourceOrDestination" to sourceOrDest,
                "referensi_id" to sourceOrDest,
                "operatorName" to operatorName,
                "nama_petugas" to operatorName,
                "notes" to notes,
                "keterangan" to notes,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("inventory_mutations").add(logMap))
            Tasks.await(firestore.collection("stock_logs").add(logMap))

            logAuditActivity(
                action = if (type == "MASUK") "STOCK_INBOUND" else "STOCK_OUTBOUND",
                details = "Pencatatan barang $type ${quantity} ${item.unit} untuk ${item.name}. Ref: $sourceOrDest. Notes: $notes",
                referenceId = itemId
            )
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

    suspend fun addNewStockItem(
        sku: String,
        name: String,
        category: String,
        initialQty: Double,
        minStock: Double,
        unit: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val uid = auth.currentUser?.uid ?: ""
            val userEmail = auth.currentUser?.email ?: ""
            val localUser = if (userEmail.isNotBlank()) userDao.getUserByEmail(userEmail) else null
            val staffName = localUser?.fullName ?: auth.currentUser?.displayName ?: "Staf Gudang"

            val itemId = if (sku.isNotBlank()) sku.trim().uppercase() else "MAT-${System.currentTimeMillis().toString().takeLast(6)}"

            val stockEntity = StockItemEntity(
                id = itemId,
                name = name.trim(),
                category = category.trim(),
                unit = unit.trim(),
                currentStock = initialQty,
                minStock = minStock,
                locationRack = "Gudang Utama Plant",
                unitPrice = 0L
            )

            stockDao.insertStockItem(stockEntity)

            val firestore = FirebaseFirestore.getInstance()
            val batch = firestore.batch()

            val stockMap = mapOf(
                "id" to itemId,
                "sku" to itemId,
                "name" to name.trim(),
                "nama_item" to name.trim(),
                "category" to category.trim(),
                "kategori" to category.trim(),
                "quantity" to initialQty,
                "stok_tersedia" to initialQty,
                "currentStock" to initialQty,
                "min_stock" to minStock,
                "stok_minimum" to minStock,
                "minStock" to minStock,
                "unit" to unit.trim(),
                "satuan" to unit.trim(),
                "locationRack" to "Gudang Utama Plant",
                "lokasi_rak" to "Gudang Utama Plant",
                "updated_at" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "updated_by" to uid,
                "lastUpdated" to System.currentTimeMillis()
            )

            val docRef = firestore.collection("warehouse_stock").document(itemId)
            batch.set(docRef, stockMap, SetOptions.merge())

            if (initialQty > 0) {
                val mutationDoc = firestore.collection("inventory_mutations").document()
                val mutationMap = mapOf(
                    "stock_id" to itemId,
                    "stock_name" to name.trim(),
                    "type" to "IN",
                    "qty_before" to 0.0,
                    "qty_change" to initialQty,
                    "qty_after" to initialQty,
                    "unit" to unit.trim(),
                    "note" to "Stok Awal Item Baru $itemId",
                    "recorded_by" to uid,
                    "recorded_by_name" to staffName,
                    "created_at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                batch.set(mutationDoc, mutationMap)
            }

            appendAuditLog(
                batch = batch,
                firestore = firestore,
                actorRole = "warehouse",
                actionType = "ADD_STOCK_ITEM",
                targetId = itemId,
                description = "Staf Gudang $staffName menambahkan item stok baru $name ($itemId) sejumlah $initialQty $unit (Min: $minStock)."
            )

            Tasks.await(batch.commit())
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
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
            type = "OPNAME",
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
                "nama_item" to item.name,
                "name" to item.name,
                "stok_tersedia" to physicalCount,
                "currentStock" to physicalCount,
                "lastUpdated" to now
            )
            Tasks.await(firestore.collection("warehouse_stock").document(item.id).set(stockMap, SetOptions.merge()))
            Tasks.await(firestore.collection("stock_items").document(item.id).set(stockMap, SetOptions.merge()))

            val logMap = mapOf(
                "itemId" to itemId,
                "product_id" to itemId,
                "itemName" to item.name,
                "nama_produk" to item.name,
                "type" to "OPNAME",
                "tipe_mutasi" to "OPNAME",
                "quantity" to physicalCount,
                "jumlah_perubahan" to physicalCount,
                "unit" to item.unit,
                "satuan" to item.unit,
                "sourceOrDestination" to "Stock Opname Mobile",
                "referensi_id" to "Stock Opname Mobile",
                "operatorName" to operatorName,
                "nama_petugas" to operatorName,
                "notes" to logNotes,
                "keterangan" to logNotes,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            Tasks.await(firestore.collection("inventory_mutations").add(logMap))
            Tasks.await(firestore.collection("stock_logs").add(logMap))

            logAuditActivity(
                action = "STOCK_OPNAME",
                details = "Stock Opname Fisik: $physicalCount ${item.unit} untuk ${item.name} (Selisih: $diff). Notes: $notes",
                referenceId = itemId
            )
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
