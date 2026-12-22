package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        OrderEntity::class,
        StockItemEntity::class,
        StockLogEntity::class,
        NotificationEntity::class,
        InvoiceEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun stockDao(): StockDao
    abstract fun notificationDao(): NotificationDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(
            context: Context,
            scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fibertech_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun getInstance(
            context: Context,
            scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
        ): AppDatabase = getDatabase(context, scope)

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(database: AppDatabase) {
            val userDao = database.userDao()
            val orderDao = database.orderDao()
            val stockDao = database.stockDao()
            val notifDao = database.notificationDao()

            // 1. Initial Users
            val initialUsers = listOf(
                UserEntity(
                    email = "manajer@fibertech.co.id",
                    passwordHash = "manajer123",
                    fullName = "Ir. Bambang Wijaya, M.T.",
                    role = "MANAGER",
                    phoneNumber = "+62 812-8877-6601",
                    companyName = "PT Mandiri Utama Fibertech"
                ),
                UserEntity(
                    email = "gudang@fibertech.co.id",
                    passwordHash = "gudang123",
                    fullName = "Ahmad Fauzi",
                    role = "WAREHOUSE",
                    phoneNumber = "+62 813-4455-9922",
                    companyName = "PT Mandiri Utama Fibertech (Plant Cikarang)"
                ),
                UserEntity(
                    email = "sales@fibertech.co.id",
                    passwordHash = "sales123",
                    fullName = "Rina Kusuma, S.E.",
                    role = "SALES",
                    phoneNumber = "+62 817-2233-4455",
                    companyName = "PT Mandiri Utama Fibertech (Commercial Div.)"
                )
            )
            for (u in initialUsers) {
                userDao.insertUser(u)
            }

            // 2. Initial Stock Items
            val initialStock = listOf(
                StockItemEntity(
                    id = "MAT-RSN-01",
                    name = "Resin Isophthalic 2504 (Food & Chemical Grade)",
                    category = "Bahan Baku Kimia",
                    unit = "Drum (220 kg)",
                    currentStock = 14.0,
                    minStock = 5.0,
                    locationRack = "Zona Kimia Rak A-01",
                    unitPrice = 7_850_000L
                ),
                StockItemEntity(
                    id = "MAT-RSN-02",
                    name = "Resin Vinyl Ester Derakane (Super Anti-Corrosion)",
                    category = "Bahan Baku Kimia",
                    unit = "Drum (220 kg)",
                    currentStock = 3.0, // LOW STOCK ALERT
                    minStock = 4.0,
                    locationRack = "Zona Kimia Rak A-02",
                    unitPrice = 14_200_000L
                ),
                StockItemEntity(
                    id = "MAT-CSM-450",
                    name = "Chopped Strand Mat (CSM) 450gsm Jushi",
                    category = "Serat Fiberglass",
                    unit = "Roll (30 kg)",
                    currentStock = 48.0,
                    minStock = 15.0,
                    locationRack = "Zona Fiber Rak B-03",
                    unitPrice = 980_000L
                ),
                StockItemEntity(
                    id = "MAT-WR-600",
                    name = "Woven Roving (WR) 600gsm Structural Core",
                    category = "Serat Fiberglass",
                    unit = "Roll (40 kg)",
                    currentStock = 8.0, // LOW STOCK ALERT
                    minStock = 10.0,
                    locationRack = "Zona Fiber Rak B-04",
                    unitPrice = 1_420_000L
                ),
                StockItemEntity(
                    id = "MAT-GEL-UV",
                    name = "Gelcoat White ISO UV-Stabilizer",
                    category = "Bahan Baku Kimia",
                    unit = "Pail (20 kg)",
                    currentStock = 22.0,
                    minStock = 8.0,
                    locationRack = "Zona Kimia Rak A-05",
                    unitPrice = 1_650_000L
                ),
                StockItemEntity(
                    id = "MAT-KAT-MEP",
                    name = "Katalis MEPOXE Hardener Butanox",
                    category = "Bahan Baku Kimia",
                    unit = "Jerigen (20 kg)",
                    currentStock = 6.0,
                    minStock = 4.0,
                    locationRack = "Zona Bahan Berbahaya B3",
                    unitPrice = 1_850_000L
                ),
                StockItemEntity(
                    id = "ACC-UNP-100",
                    name = "Baja UNP 100 Hot Dip Galvanized Base Frame",
                    category = "Rangka & Baut",
                    unit = "Batang (6m)",
                    currentStock = 35.0,
                    minStock = 12.0,
                    locationRack = "Halaman Luar Rak Rangka C-01",
                    unitPrice = 640_000L
                ),
                StockItemEntity(
                    id = "ACC-BLT-SS",
                    name = "Baut Flange Hex Stainless Steel SUS 304 M12x40",
                    category = "Rangka & Baut",
                    unit = "Kotak (100 pcs)",
                    currentStock = 2.0, // LOW STOCK ALERT
                    minStock = 6.0,
                    locationRack = "Gudang Fastener Rak D-02",
                    unitPrice = 320_000L
                ),
                StockItemEntity(
                    id = "FG-TP-VIP",
                    name = "Toilet Portable Fiberglass VIP Standard Complete",
                    category = "Barang Jadi",
                    unit = "Unit Siap Kirim",
                    currentStock = 5.0,
                    minStock = 2.0,
                    locationRack = "Zona Barang Jadi Yard 2",
                    unitPrice = 14_500_000L
                ),
                StockItemEntity(
                    id = "FG-STP-10M3",
                    name = "Bio Septic Tank FRP 10 m³ Cylinder Horizontal",
                    category = "Barang Jadi",
                    unit = "Unit Siap Kirim",
                    currentStock = 2.0,
                    minStock = 1.0,
                    locationRack = "Zona Barang Jadi Yard 1",
                    unitPrice = 28_000_000L
                )
            )
            stockDao.insertAllStockItems(initialStock)

            // 3. Initial Stock Logs
            val initialLogs = listOf(
                StockLogEntity(
                    itemId = "MAT-RSN-01",
                    itemName = "Resin Isophthalic 2504",
                    type = "MASUK",
                    quantity = 10.0,
                    unit = "Drum (220 kg)",
                    sourceOrDestination = "Supplier PT Justus Kimiaraya (DO #JK-9921)",
                    operatorName = "Ahmad Fauzi",
                    notes = "Material tiba kondisi segel utuh, QC Passed Viscosity test"
                ),
                StockLogEntity(
                    itemId = "MAT-CSM-450",
                    itemName = "Chopped Strand Mat (CSM) 450gsm",
                    type = "KELUAR",
                    quantity = 6.0,
                    unit = "Roll (30 kg)",
                    sourceOrDestination = "Line Pabrikasi Tangki Modular Proyek #PO-2026-077",
                    operatorName = "Ahmad Fauzi",
                    notes = "Dikeluarkan untuk laminasi panel dinding layer 3-5"
                ),
                StockLogEntity(
                    itemId = "ACC-BLT-SS",
                    itemName = "Baut Flange Hex Stainless Steel SUS 304 M12x40",
                    type = "OPNAME_PENYESUAIAN",
                    quantity = 2.0,
                    unit = "Kotak (100 pcs)",
                    sourceOrDestination = "Audit Fisik Gudang Bulanan",
                    operatorName = "Ahmad Fauzi",
                    notes = "Verifikasi fisik stok rak D-02 cocok dengan kartu kontrol"
                )
            )
            for (log in initialLogs) {
                stockDao.insertStockLog(log)
            }

            // 4. Initial Orders
            val initialOrders = listOf(
                OrderEntity(
                    id = "PO-2026-081",
                    clientName = "PT Adhi Karya (Persero) Tbk",
                    clientCompany = "Divisi Gedung & Infrastruktur",
                    contactPhone = "+62 811-9988-7711",
                    projectLocation = "Proyek RSUD Cikarang Baru, Jawa Barat",
                    productType = "FRP Modular Roof Tank Heavy Duty",
                    dimensionsSummary = "4.0m x 3.0m x 2.5m (Volume 30.000 Liter)",
                    panelCount = 47,
                    volumeLiters = 30000,
                    basePrice = 85_000_000L,
                    requestedDiscount = 3_500_000L,
                    taxAmount = 8_965_000L,
                    totalPrice = 90_465_000L,
                    status = "WAITING_APPROVAL",
                    notes = "Mohon persetujuan diskon khusus kontrak B2B volume tinggi. Jadwal site ready 2 minggu.",
                    approvedBy = null,
                    approvalNotes = null,
                    trackingLocation = "Draf Penawaran Menunggu Review Manajerial",
                    paymentScheme = "TERMIN",
                    dpAmount = 45_232_500L,
                    finalPaymentAmount = 45_232_500L,
                    paymentStatus = "BELUM_BAYAR",
                    dpPaymentStatus = "UNPAID",
                    finalPaymentStatus = "UNPAID"
                ),
                OrderEntity(
                    id = "PO-2026-079",
                    clientName = "PT Summarecon Agung Tbk",
                    clientCompany = "Estate Management Mall Serpong",
                    contactPhone = "+62 812-7711-2233",
                    projectLocation = "Summarecon Mall Serpong, Tangerang",
                    productType = "FRP Bio Septic Tank STP 25 m³",
                    dimensionsSummary = "Diameter 2.2m x Panjang 6.8m (25.000 Liter)",
                    panelCount = 0,
                    volumeLiters = 25000,
                    basePrice = 68_000_000L,
                    requestedDiscount = 0L,
                    taxAmount = 7_480_000L,
                    totalPrice = 75_480_000L,
                    status = "FABRICATION",
                    notes = "Laminasi lapis vinyl-ester untuk proteksi air limbah konsentrasi tinggi.",
                    approvedBy = "Ir. Bambang Wijaya, M.T.",
                    approvalNotes = "Disetujui sesuai spesifikasi standar B2B.",
                    trackingLocation = "Pabrik Utama Cikarang - Tahap Curing & Hidrotes Tekanan",
                    paymentScheme = "TERMIN",
                    dpAmount = 37_740_000L,
                    finalPaymentAmount = 37_740_000L,
                    paymentStatus = "BELUM_BAYAR",
                    dpPaymentStatus = "VERIFIED",
                    finalPaymentStatus = "UNPAID"
                ),
                OrderEntity(
                    id = "PO-2026-075",
                    clientName = "PT Wijaya Karya (WIKA)",
                    clientCompany = "Proyek Tol IKN Seksi 3B",
                    contactPhone = "+62 813-1122-3344",
                    projectLocation = "Balikpapan - Penajam Paser Utara, Kaltim",
                    productType = "Toilet Portable Fiberglass VIP Complete (8 Unit)",
                    dimensionsSummary = "Dimensi 1.25m x 1.25m x 2.5m x 8 Unit",
                    panelCount = 8,
                    volumeLiters = 4000,
                    basePrice = 112_000_000L,
                    requestedDiscount = 5_000_000L,
                    taxAmount = 11_770_000L,
                    totalPrice = 118_770_000L,
                    status = "SHIPPING",
                    notes = "Armada Truk Kontainer Ekspedisi Laut Tanjung Perak ke Semayang.",
                    approvedBy = "Ir. Bambang Wijaya, M.T.",
                    approvalNotes = "Disetujui. Koordinasikan segera dengan ekspedisi pelabuhan.",
                    trackingLocation = "Armada Truk Fibertech #B-9142-TF Menuju Depo Pelabuhan",
                    paymentScheme = "TERMIN",
                    dpAmount = 59_385_000L,
                    finalPaymentAmount = 59_385_000L,
                    paymentStatus = "BELUM_BAYAR",
                    dpPaymentStatus = "VERIFIED",
                    finalPaymentStatus = "UNPAID"
                ),
                OrderEntity(
                    id = "PO-2026-068",
                    clientName = "Hotel Santika Premiere Bekasi",
                    clientCompany = "Engineering & Maintenance Dept",
                    contactPhone = "+62 815-5544-3322",
                    projectLocation = "Rooftop Hotel Santika, Bekasi Barat",
                    productType = "FRP Roof Tank Modular 20.000 Liter",
                    dimensionsSummary = "4.0m x 2.5m x 2.0m (20.000 Liter)",
                    panelCount = 38,
                    volumeLiters = 20000,
                    basePrice = 58_000_000L,
                    requestedDiscount = 1_500_000L,
                    taxAmount = 6_215_000L,
                    totalPrice = 62_715_000L,
                    status = "COMPLETED",
                    notes = "Pemasangan tuntas di rooftop, uji kelayakan kebocoran 24 jam lulus (BAST ditandatangani).",
                    approvedBy = "Ir. Bambang Wijaya, M.T.",
                    approvalNotes = "Selesai tuntas dan pembayaran lunas termin 100%.",
                    trackingLocation = "Lokasi Proyek - Selesai & Beroperasi",
                    paymentScheme = "TERMIN",
                    dpAmount = 31_357_500L,
                    finalPaymentAmount = 31_357_500L,
                    paymentStatus = "LUNAS",
                    dpPaymentStatus = "VERIFIED",
                    finalPaymentStatus = "VERIFIED"
                )
            )
            for (order in initialOrders) {
                orderDao.insertOrder(order)
                // Otomatis buat Invoice untuk setiap pesanan awal
                val invoiceDao = database.invoiceDao()
                invoiceDao.insertInvoice(
                    InvoiceEntity.fromOrder(
                        order = order,
                        customInvoiceNo = when (order.id) {
                            "PO-2026-081" -> "3839/PH/MUF/2026"
                            "PO-2026-079" -> "3838/PH/MUF/2026"
                            "PO-2026-075" -> "3835/PH/MUF/2026"
                            else -> "3830/PH/MUF/2026"
                        }
                    )
                )
            }

            // 5. Initial Notifications
            val initialNotifications = listOf(
                NotificationEntity(
                    title = "Penawaran Baru Menunggu Approval",
                    message = "Sales Rina Kusuma mengajukan draft PO #PO-2026-081 untuk PT Adhi Karya dengan pengajuan diskon.",
                    category = "APPROVAL",
                    targetRole = "MANAGER",
                    referenceId = "PO-2026-081"
                ),
                NotificationEntity(
                    title = "Peringatan Stok Bahan Baku Kritis!",
                    message = "Resin Vinyl Ester dan Baut SS SUS 304 berada di bawah batas minimum (Reorder Point).",
                    category = "STOCK",
                    targetRole = "WAREHOUSE",
                    referenceId = "MAT-RSN-02"
                ),
                NotificationEntity(
                    title = "Pesanan Dalam Proses Pabrikasi",
                    message = "Pesanan #PO-2026-079 (PT Summarecon) telah disetujui Manajer dan sedang masuk jadwal laminasi.",
                    category = "ORDER",
                    targetRole = "SALES",
                    referenceId = "PO-2026-079"
                ),
                NotificationEntity(
                    title = "Sinkronisasi Cloud ERP Berhasil",
                    message = "Seluruh modul Transaksi, Stok Gudang, dan Penagihan tersinkron otomatis ke Server ERP Pusat.",
                    category = "ERP",
                    targetRole = "ALL"
                )
            )
            for (notif in initialNotifications) {
                notifDao.insertNotification(notif)
            }
        }
    }
}
