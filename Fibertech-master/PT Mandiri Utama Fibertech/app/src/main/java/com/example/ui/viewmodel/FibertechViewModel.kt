package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.OrderEntity
import com.example.data.entity.StockItemEntity
import com.example.data.entity.StockLogEntity
import com.example.data.entity.UserEntity
import com.example.data.model.ProductCatalogItem
import com.example.data.model.ProductVariant
import com.example.data.model.TankCalculationResult
import com.example.data.repository.FibertechRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AppScreen {
    object Login : AppScreen()
    object Register : AppScreen()
    object MainDashboard : AppScreen()
    object TankCalculator : AppScreen()
    object ProductCatalog : AppScreen()
    data class CreateQuotation(
        val initialResult: TankCalculationResult? = null,
        val selectedProduct: ProductCatalogItem? = null,
        val selectedVariant: ProductVariant? = null
    ) : AppScreen()
    data class OrderDetail(val orderId: String) : AppScreen()
    data class InvoiceView(val orderId: String) : AppScreen()
    object InventoryLog : AppScreen()
    object StockOpname : AppScreen()
    object ManagerApprovals : AppScreen()
    object ExecutiveAnalytics : AppScreen()
    object Notifications : AppScreen()
    object AuditLogs : AppScreen()
    data class SupportTickets(val initialOrderId: String = "") : AppScreen()
    data class TicketDetail(val ticketDocId: String) : AppScreen()
    object WarehouseFabrication : AppScreen()
    object WarehouseShipping : AppScreen()
    data class WarehouseStock(val initialFilter: String = "ALL") : AppScreen()
    object WarehouseMutations : AppScreen()
}

class FibertechViewModel(
    private val repository: FibertechRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Login)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage = _userMessage.asSharedFlow()

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInvoices: StateFlow<List<InvoiceEntity>> = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStockItems: StateFlow<List<StockItemEntity>> = repository.allStockItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockItems: StateFlow<List<StockItemEntity>> = repository.lowStockItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentStockLogs: StateFlow<List<StockLogEntity>> = repository.recentStockLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingApprovalCount: StateFlow<Int> = repository.pendingApprovalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _catalogProducts = MutableStateFlow<List<ProductCatalogItem>>(repository.catalogProducts)
    val catalogProductsState: StateFlow<List<ProductCatalogItem>> = _catalogProducts.asStateFlow()

    val catalogProducts: List<ProductCatalogItem>
        get() = catalogProductsState.value

    val calculatorRates: StateFlow<FibertechRepository.CalculatorRates> = repository.listenCalculatorRates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FibertechRepository.CalculatorRates())

    val calcLength = MutableStateFlow("4.0")
    val calcWidth = MutableStateFlow("3.0")
    val calcHeight = MutableStateFlow("2.0")
    val calcRegion = MutableStateFlow("Jabodetabek & Jawa Barat")
    val calcAddress = MutableStateFlow("Proyek Pembangunan Gedung Pusat, Jakarta Timur")
    val calculationResult = MutableStateFlow<TankCalculationResult?>(null)

    val isSyncingErp = MutableStateFlow(false)
    val lastSyncMessage = MutableStateFlow("Tersinkron dengan Cloud ERP Fibertech")
    val isDarkTheme = MutableStateFlow(false)

    val clientTickets: StateFlow<List<com.example.data.model.SupportTicket>> = repository.listenClientTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<com.example.data.model.AuditLog>> = repository.listenAuditLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val escalatedTickets: StateFlow<List<com.example.data.model.SupportTicket>> = repository.listenEscalatedTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        throwable.printStackTrace()
        viewModelScope.launch {
            _userMessage.emit("Terjadi kesalahan sistem: ${throwable.message ?: "Periksa koneksi Anda."}")
        }
    }

    init {
        viewModelScope.launch(exceptionHandler) {
            repository.ensureCurrentUserProfileDoc()
            calculateTank()
        }
        viewModelScope.launch(exceptionHandler) {
            repository.listenCatalogProducts().collect { items ->
                _catalogProducts.value = items
            }
        }
    }

    fun fetchInvoiceForOrder(orderId: String, onResult: (InvoiceEntity) -> Unit) {
        viewModelScope.launch {
            val inv = repository.getInvoiceForOrder(orderId)
            if (inv != null) {
                onResult(inv)
            } else {
                val order = repository.allOrders.stateIn(viewModelScope).value.find { it.id == orderId }
                if (order != null) {
                    onResult(InvoiceEntity.fromOrder(order))
                }
            }
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        isDarkTheme.value = enabled
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun calculateTank() {
        val l = calcLength.value.toDoubleOrNull() ?: 1.0
        val w = calcWidth.value.toDoubleOrNull() ?: 1.0
        val h = calcHeight.value.toDoubleOrNull() ?: 1.0
        val reg = calcRegion.value
        val addr = calcAddress.value
        val rates = calculatorRates?.value
        val pRate = rates?.panelRate ?: 1_450_000L
        val fRate = rates?.frameRatePerM3 ?: 480_000L
        val lRate = rates?.laborRatePerPanel ?: 185_000L

        calculationResult.value = TankCalculationResult.calculate(
            length = l.coerceAtLeast(0.5),
            width = w.coerceAtLeast(0.5),
            height = h.coerceAtLeast(0.5),
            targetRegion = reg,
            projectAddress = addr,
            panelUnitRate = pRate,
            frameRatePerM3 = fRate,
            laborRatePerPanel = lRate
        )
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val cleanEmail = email.trim()
        viewModelScope.launch {
            val result = repository.authenticateUser(cleanEmail, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                _currentScreen.value = AppScreen.MainDashboard
                _userMessage.emit("Selamat datang, ${user.fullName} (${user.role})")
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "Login gagal")
            }
        }
    }

    fun loginAsDemo(role: String) {
        val email = when (role) {
            "MANAGER" -> "manajer@fibertech.co.id"
            "WAREHOUSE" -> "gudang@fibertech.co.id"
            else -> "sales@fibertech.co.id"
        }
        val pass = when (role) {
            "MANAGER" -> "manajer123"
            "WAREHOUSE" -> "gudang123"
            else -> "sales123"
        }
        login(email, pass, {}, {})
    }

    fun register(
        email: String, pass: String, fullName: String, role: String, phone: String, company: String,
        onSuccess: () -> Unit, onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim()
        viewModelScope.launch {
            val result = repository.registerUser(cleanEmail, pass, fullName, role, phone, company)
            result.onSuccess { user ->
                _currentUser.value = user
                _currentScreen.value = AppScreen.MainDashboard
                _userMessage.emit("Akun berhasil dibuat! Selamat datang, ${user.fullName}")
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "Registrasi gagal")
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = AppScreen.Login
    }

    fun switchRoleQuick(role: String) {
        loginAsDemo(role)
    }

    fun submitQuotation(
        clientName: String, clientCompany: String, phone: String, location: String,
        productType: String, dimensions: String, panelCount: Int, volumeLiters: Long,
        basePrice: Long, discount: Long, notes: String,
        paymentScheme: String = "TERMIN"
    ) {
        viewModelScope.launch {
            val poNumber = "PO-MUFT-${(1000..9999).random()}"
            val subtotal = (basePrice - discount).coerceAtLeast(0)
            val ppn = (subtotal * 0.11).toLong()
            val total = subtotal + ppn

            val dpAmount = if (paymentScheme == "PEMBAYARAN_PENUH") total else (total / 2)
            val finalPaymentAmount = if (paymentScheme == "PEMBAYARAN_PENUH") 0L else (total - dpAmount)

            val order = OrderEntity(
                id = poNumber,
                clientName = clientName.ifBlank { _currentUser.value?.fullName ?: "Klien" },
                clientCompany = clientCompany.ifBlank { _currentUser.value?.companyName ?: "PT Mitra" },
                contactPhone = phone.ifBlank { _currentUser.value?.phoneNumber ?: "+62" },
                projectLocation = location.ifBlank { "Jakarta" },
                productType = productType,
                dimensionsSummary = dimensions,
                panelCount = panelCount,
                volumeLiters = volumeLiters,
                basePrice = basePrice,
                requestedDiscount = discount,
                taxAmount = ppn,
                totalPrice = total,
                status = "DRAFT", // Draf penawaran awal sesuai Activity Diagram B2B
                notes = notes,
                trackingLocation = "Draf Penawaran Berhasil Diterbitkan - Menunggu Review / Approval",
                paymentScheme = paymentScheme,
                dpAmount = dpAmount,
                finalPaymentAmount = finalPaymentAmount,
                paymentStatus = "BELUM_BAYAR"
            )

            val result = repository.submitQuotationOrder(order)
            if (result.isSuccess) {
                _userMessage.emit("Draf Penawaran $poNumber berhasil disimpan di Firestore!")
                // Pengalihan ke Halaman Detail Pesanan HANYA jika berhasil disimpan ke Firestore
                _currentScreen.value = AppScreen.OrderDetail(poNumber)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Gagal menyimpan data ke Firestore"
                _userMessage.emit("Error: $errorMsg")
            }
        }
    }

    fun uploadPaymentProof(orderId: String, proofType: String, notes: String, proofUrl: String = "Struk_Transfer_Bukti_Bayar.jpg", onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.uploadPaymentProof(orderId, proofType, notes, proofUrl)
            if (res.isSuccess) {
                _userMessage.emit("Bukti $proofType berhasil diunggah! Menunggu verifikasi Manajer.")
                onSuccess()
            } else {
                _userMessage.emit("Gagal mengunggah bukti: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun approveOrder(orderId: String, notes: String, adjustedDiscount: Long? = null) {
        viewModelScope.launch {
            val managerName = _currentUser.value?.fullName ?: "Manajer"
            repository.approveOrder(orderId, managerName, notes, adjustedDiscount)
            _userMessage.emit("Pesanan $orderId telah disetujui!")
        }
    }

    fun rejectOrder(orderId: String, reason: String) {
        viewModelScope.launch {
            val managerName = _currentUser.value?.fullName ?: "Manajer"
            repository.rejectOrder(orderId, managerName, reason)
            _userMessage.emit("Pesanan $orderId ditolak: $reason")
        }
    }

    fun updateCourierShipping(orderId: String, status: String, location: String) {
        viewModelScope.launch {
            repository.updateShippingStatus(orderId, status, location)
            _userMessage.emit("Status pengiriman diperbarui: $status")
        }
    }

    fun recordStock(
        itemId: String, type: String, quantity: Double, sourceOrDest: String, notes: String
    ) {
        viewModelScope.launch {
            val operator = _currentUser.value?.fullName ?: "Staf Gudang"
            val result = repository.recordStockTransaction(
                itemId, type, quantity, sourceOrDest, operator, notes
            )
            result.onSuccess { newStock ->
                _userMessage.emit("Berhasil mencatat barang! Stok terbaru: $newStock")
            }.onFailure { err ->
                _userMessage.emit("Gagal: ${err.message}")
            }
        }
    }

    fun submitStockOpname(itemId: String, physicalCount: Double, notes: String) {
        viewModelScope.launch {
            val operator = _currentUser.value?.fullName ?: "Staf Gudang"
            val result = repository.performStockOpname(itemId, physicalCount, operator, notes)
            result.onSuccess {
                _userMessage.emit("Stock Opname berhasil diverifikasi!")
            }.onFailure { err ->
                _userMessage.emit("Gagal: ${err.message}")
            }
        }
    }

    fun triggerCloudErpSync() {
        viewModelScope.launch {
            isSyncingErp.value = true
            val msg = repository.syncWithCloudErp()
            lastSyncMessage.value = msg
            isSyncingErp.value = false
            _userMessage.emit(msg)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
            _userMessage.emit("Semua notifikasi ditandai telah dibaca")
        }
    }

    // SPESIFIKASI 3: CUSTOMER SERVICE TICKETING ACTIONS & FLOWS
    private var ticketObserveJob: kotlinx.coroutines.Job? = null
    private var activeTicketDocId: String = ""

    private val _ticketMessages = MutableStateFlow<List<com.example.data.model.TicketMessage>>(emptyList())
    val ticketMessages: StateFlow<List<com.example.data.model.TicketMessage>> = _ticketMessages.asStateFlow()

    fun startObservingTicketMessages(ticketDocId: String) {
        if (ticketDocId.isBlank()) return
        if (activeTicketDocId == ticketDocId && ticketObserveJob?.isActive == true) {
            return
        }

        activeTicketDocId = ticketDocId
        _ticketMessages.value = emptyList()

        ticketObserveJob?.cancel()
        ticketObserveJob = viewModelScope.launch(exceptionHandler) {
            repository.listenTicketMessages(ticketDocId).collect { msgs ->
                _ticketMessages.value = msgs
            }
        }
    }

    fun stopObservingTicketMessages() {
        ticketObserveJob?.cancel()
        ticketObserveJob = null
        activeTicketDocId = ""
    }

    fun listenTicketMessages(ticketDocId: String): StateFlow<List<com.example.data.model.TicketMessage>> {
        startObservingTicketMessages(ticketDocId)
        return ticketMessages
    }

    fun createSupportTicket(
        orderId: String,
        kategori: String,
        subjek: String,
        pesanAwal: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.createSupportTicket(orderId, kategori, subjek, pesanAwal)
            result.onSuccess { docId ->
                _userMessage.emit("Tiket CS berhasil dibuat!")
                onSuccess(docId)
            }.onFailure { err ->
                onError(err.message ?: "Gagal membuat tiket")
            }
        }
    }

    fun sendTicketMessage(ticketDocId: String, text: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repository.sendTicketMessage(ticketDocId, text)
            if (res.isSuccess) {
                onSuccess()
            } else {
                _userMessage.emit("Gagal mengirim pesan: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun resolveTicket(ticketDocId: String) {
        viewModelScope.launch {
            val res = repository.resolveTicket(ticketDocId)
            if (res.isSuccess) {
                _userMessage.emit("Tiket berhasil ditandai Selesai.")
            }
        }
    }

    // MANAGERIAL FLOWS & ACTIONS

    fun approveQuotationWithDiscount(
        orderId: String,
        notes: String,
        diskon: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val managerName = _currentUser.value?.fullName ?: "Ir. Bambang Wijaya, M.T."
            val res = repository.approveQuotationWithDiscount(orderId, managerName, notes, diskon)
            if (res.isSuccess) {
                _userMessage.emit("PO $orderId berhasil disetujui & Diterbitkan!")
                onSuccess()
            } else {
                _userMessage.emit("Gagal menyetujui PO: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun validatePaymentByManager(
        orderId: String,
        paymentType: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.validatePaymentByManager(orderId, paymentType)
            if (res.isSuccess) {
                _userMessage.emit("Pembayaran $paymentType $orderId terverifikasi!")
                onSuccess()
            } else {
                _userMessage.emit("Gagal verifikasi pembayaran: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun rejectPaymentByManager(
        orderId: String,
        paymentType: String,
        reason: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.rejectPaymentByManager(orderId, paymentType, reason)
            if (res.isSuccess) {
                _userMessage.emit("Bukti pembayaran $paymentType $orderId ditolak.")
                onSuccess()
            } else {
                _userMessage.emit("Gagal menolak bukti pembayaran: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun updateCalculatorRates(
        panelRate: Long,
        frameRatePerM3: Long,
        laborRatePerPanel: Long,
        ppnPercentage: Double,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.updateCalculatorRates(panelRate, frameRatePerM3, laborRatePerPanel, ppnPercentage)
            if (res.isSuccess) {
                _userMessage.emit("Tarif kalkulator FRP berhasil diperbarui!")
                calculateTank()
                onSuccess()
            } else {
                _userMessage.emit("Gagal memperbarui tarif kalkulator: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun completeOrder(orderId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.completeOrder(orderId)
            if (res.isSuccess) {
                _userMessage.emit("Pesanan $orderId telah diselesaikan (Status: Selesai)!")
                onSuccess()
            } else {
                _userMessage.emit("Gagal menyelesaikan pesanan: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun startFabrication(orderId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.startFabrication(orderId)
            if (res.isSuccess) {
                _userMessage.emit("Proses pabrikasi $orderId dimulai!")
                onSuccess()
            } else {
                _userMessage.emit("Gagal memulai pabrikasi: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun finishFabrication(orderId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.finishFabrication(orderId)
            if (res.isSuccess) {
                _userMessage.emit("Pabrikasi $orderId selesai. Status: Siap Kirim!")
                onSuccess()
            } else {
                _userMessage.emit("Gagal memproses status pabrikasi: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun saveCatalogProduct(
        item: ProductCatalogItem,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch(exceptionHandler) {
            val res = repository.saveCatalogProduct(item)
            if (res.isSuccess) {
                _userMessage.emit("Katalog ${item.name} berhasil diperbarui!")
                onSuccess()
            } else {
                val err = res.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan katalog produk."
                _userMessage.emit("Gagal menyimpan katalog: $err")
                onError(err)
            }
        }
    }

    fun deleteCatalogProduct(itemId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deleteCatalogProduct(itemId)
            if (res.isSuccess) {
                _userMessage.emit("Produk katalog berhasil dihapus.")
                onSuccess()
            } else {
                _userMessage.emit("Gagal menghapus produk katalog: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun addNewStockItem(
        sku: String,
        name: String,
        category: String,
        initialQty: Double,
        minStock: Double,
        unit: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch(exceptionHandler) {
            val res = repository.addNewStockItem(sku, name, category, initialQty, minStock, unit)
            if (res.isSuccess) {
                _userMessage.emit("Item stok $name ($sku) berhasil ditambahkan!")
                onSuccess()
            } else {
                val err = res.exceptionOrNull()?.localizedMessage ?: "Gagal menambahkan item stok."
                _userMessage.emit("Gagal: $err")
                onError(err)
            }
        }
    }

    fun shipOrderWithSuratJalan(
        orderId: String,
        suratJalanNo: String,
        expeditionArmada: String,
        driverName: String,
        shippingNotes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.shipOrderWithSuratJalan(
                orderId = orderId,
                suratJalanNo = suratJalanNo,
                expeditionArmada = expeditionArmada,
                driverName = driverName,
                shippingNotes = shippingNotes
            )
            if (res.isSuccess) {
                _userMessage.emit("Surat Jalan $suratJalanNo berhasil diterbitkan!")
                onSuccess()
            } else {
                _userMessage.emit("Gagal memproses pengiriman: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun refreshManagerData() {
        viewModelScope.launch {
            triggerCloudErpSync()
        }
    }
}

class FibertechViewModelFactory(
    private val repository: FibertechRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FibertechViewModel::class.java)) {
            return FibertechViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}