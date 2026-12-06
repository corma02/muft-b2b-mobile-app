package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.entity.OrderEntity
import com.example.data.repository.FibertechRepository
import com.example.ui.theme.FiberAmber
import com.example.ui.theme.FiberCyan
import com.example.ui.theme.FiberGreen
import com.example.ui.theme.FiberNavyDark
import com.example.ui.theme.FiberNavyPrimary
import com.example.ui.theme.FiberRed
import com.example.ui.theme.FiberTeal
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.FibertechViewModel

@Composable
fun MainDashboardScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val lowStockItems by viewModel.lowStockItems.collectAsState()
    val pendingApprovalCount by viewModel.pendingApprovalCount.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotifCount = notifications.count { !it.isRead }

    var showSettingsDialog by remember { mutableStateOf(false) }

    val role = currentUser?.role ?: "SALES"
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
    ) {
        // Top Industrial Header Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(FiberNavyDark, FiberNavyPrimary)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FiberCyan.copy(alpha = 0.4f))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_fibertech_logo),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "PT MANDIRI UTAMA FIBERTECH",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = currentUser?.companyName ?: "Portal ERP Terintegrasi",
                                style = MaterialTheme.typography.labelSmall,
                                color = FiberCyan
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Notification Bell
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.Notifications) },
                            modifier = Modifier.testTag("nav_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifCount > 0) {
                                        Badge(containerColor = FiberRed) {
                                            Text("$unreadNotifCount", color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifikasi", tint = Color.White)
                            }
                        }

                        // Settings Button (Gantikan tombol power)
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("settings_button")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Pengaturan", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // User Profile & Role Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.1f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.fullName ?: "Pengguna Resmi",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Akses Aktif: ${getRoleTitle(role)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FiberCyan
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (role) {
                                "MANAGER" -> Color(0xFF1976D2)
                                "WAREHOUSE" -> FiberAmber
                                else -> FiberTeal
                            }
                        ) {
                            Text(
                                text = if (role == "SALES") "KLIEN" else role,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Factory Image Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_fibertech_hero),
                    contentDescription = "Pabrik Fibertech",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, FiberNavyDark.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Fasilitas Manufaktur Tangki FRP & Bio Septic Tank",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Standardisasi Teknis Berkelanjutan & Layanan B2B Terintegrasi",
                        style = MaterialTheme.typography.labelSmall,
                        color = FiberCyan
                    )
                }
            }
        }

        // Real-Time KPI Stats Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickKpiCard(
                title = "Total PO",
                value = "${orders.size}",
                subtitle = "Berjalan",
                color = FiberNavyPrimary,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.navigateTo(AppScreen.OrderDetail(""))
            }

            if (role == "SALES") {
                QuickKpiCard(
                    title = "Katalog Produk",
                    value = "${viewModel.catalogProducts.size}",
                    subtitle = "Manufaktur FRP",
                    color = FiberCyan,
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.navigateTo(AppScreen.ProductCatalog)
                }
            } else {
                QuickKpiCard(
                    title = "Approval",
                    value = "$pendingApprovalCount",
                    subtitle = "Menunggu",
                    color = if (pendingApprovalCount > 0) FiberAmber else FiberGreen,
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.navigateTo(AppScreen.ManagerApprovals)
                }

                QuickKpiCard(
                    title = "Stok ROP",
                    value = "${lowStockItems.size}",
                    subtitle = "Item Kritis",
                    color = if (lowStockItems.isNotEmpty()) FiberRed else FiberTeal,
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.navigateTo(AppScreen.InventoryLog)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Role-Specific Action Modules
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Modul Utama Kerja (${getRoleTitle(role)}):",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (role) {
                "SALES" -> {
                    // Feature 1: Role Sales / Klien
                    ActionModuleCard(
                        title = "Kalkulator Estimasi Tangki FRP",
                        description = "Hitung volume air (m³), kebutuhan panel modul SMC, & estimasi biaya otomatis",
                        icon = Icons.Default.Calculate,
                        color = FiberCyan,
                        badge = "Hitung Otomatis",
                        testTag = "menu_tank_calculator"
                    ) {
                        viewModel.navigateTo(AppScreen.TankCalculator)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Katalog Produk & Spesifikasi",
                        description = "Daftar produk manufaktur: Roof tank, septic tank biotech, toilet portable & lining",
                        icon = Icons.Default.MenuBook,
                        color = FiberTeal,
                        badge = "SNI & ISO",
                        testTag = "menu_product_catalog"
                    ) {
                        viewModel.navigateTo(AppScreen.ProductCatalog)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Pengajuan Penawaran (PO Draft B2B)",
                        description = "Konversi kalkulasi menjadi draf pesanan resmi & ajukan approval ke manajerial",
                        icon = Icons.Default.PostAdd,
                        color = FiberNavyPrimary,
                        badge = "B2B Quota",
                        testTag = "menu_create_quotation"
                    ) {
                        viewModel.navigateTo(AppScreen.CreateQuotation())
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Pelacakan Status Pesanan & Invoice PDF",
                        description = "Pantau status pesanan (Draf, Pending Review, Approval, Pabrikasi, Kirim) & unduh ringkasan PDF",
                        icon = Icons.Default.TrackChanges,
                        color = FiberGreen,
                        badge = "Status & Dokumen",
                        testTag = "menu_order_tracking"
                    ) {
                        viewModel.navigateTo(AppScreen.OrderDetail(""))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Layanan Pelanggan & Tiket CS B2B",
                        description = "Konsultasi spesifikasi teknis tangki custom, kendala PO, & bantuan BAST",
                        icon = Icons.Default.SupportAgent,
                        color = FiberTeal,
                        badge = "Helpdesk CS",
                        testTag = "menu_support_tickets"
                    ) {
                        viewModel.navigateTo(AppScreen.SupportTickets())
                    }
                }

                "WAREHOUSE" -> {
                    // Feature 2: Role Staf Gudang / Operasional
                    ActionModuleCard(
                        title = "Pencatatan Barang Masuk & Keluar",
                        description = "Catat mutasi cepat saat material tiba dari supplier atau keluar ke lini pabrikasi",
                        icon = Icons.Default.Inventory,
                        color = FiberAmber,
                        badge = "Fast Logging",
                        testTag = "menu_inventory_log"
                    ) {
                        viewModel.navigateTo(AppScreen.InventoryLog)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Stock Opname Mobile Langsung",
                        description = "Verifikasi fisik persediaan gudang berkala langsung dari smartphone & cek selisih",
                        icon = Icons.Default.AssignmentTurnedIn,
                        color = FiberTeal,
                        badge = "Audit Lapangan",
                        testTag = "menu_stock_opname"
                    ) {
                        viewModel.navigateTo(AppScreen.StockOpname)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Peringatan Stok Minimum (Stock Alert)",
                        description = "${lowStockItems.size} Item berada di bawah Reorder Point. Rekomendasi order ke supplier.",
                        icon = Icons.Default.Warning,
                        color = FiberRed,
                        badge = "Batas Kritis ROP",
                        testTag = "menu_stock_alert"
                    ) {
                        viewModel.navigateTo(AppScreen.InventoryLog)
                    }
                }

                "MANAGER" -> {
                    // Feature 3: Role Manajer / Supervisor
                    ActionModuleCard(
                        title = "Persetujuan Penawaran (Approval System)",
                        description = "$pendingApprovalCount Penawaran B2B memerlukan persetujuan harga khusus dari Manajer",
                        icon = Icons.Default.AssignmentTurnedIn,
                        color = FiberAmber,
                        badge = "$pendingApprovalCount Pending",
                        testTag = "menu_manager_approval"
                    ) {
                        viewModel.navigateTo(AppScreen.ManagerApprovals)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Dashboard Ringkasan Eksekutif",
                        description = "Grafik analitik transaksi berjalan, ketersediaan produk, & performa bisnis",
                        icon = Icons.Default.BarChart,
                        color = FiberNavyPrimary,
                        badge = "Eksekutif",
                        testTag = "menu_executive_dashboard"
                    ) {
                        viewModel.navigateTo(AppScreen.ExecutiveAnalytics)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ActionModuleCard(
                        title = "Log Riwayat Aktivitas & ERP Server",
                        description = "Audit trail real-time Firestore, rekap aktivitas manajerial & tiket CS eskalasi",
                        icon = Icons.Default.CloudDone,
                        color = FiberTeal,
                        badge = "Real-Time Audit",
                        testTag = "menu_erp_sync"
                    ) {
                        viewModel.navigateTo(AppScreen.AuditLogs)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Orders Section
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pesanan Proyek Terbaru:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = "Lihat Semua",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = FiberTeal,
                    modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.OrderDetail("")) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            orders.take(3).forEach { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.navigateTo(AppScreen.OrderDetail(order.id)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = order.id, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FiberNavyPrimary)
                            Text(text = order.clientCompany, style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155))
                            Text(text = order.productType, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                        StatusBadge(status = order.status)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }

    if (showSettingsDialog) {
        SettingsDialog(
            viewModel = viewModel,
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@Composable
fun QuickKpiCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = color
            )
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = Color.Black)
        }
    }
}

@Composable
fun ActionModuleCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    badge: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.12f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun getRoleTitle(role: String): String {
    return when (role) {
        "SALES" -> "Klien (Pemesanan & Estimasi)"
        "WAREHOUSE" -> "Staf Gudang (Manajemen Stok)"
        "MANAGER" -> "Manajer / Supervisor (Approval & Pengawasan)"
        else -> role
    }
}

@Composable
fun SettingsDialog(
    viewModel: FibertechViewModel,
    onDismiss: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = FiberNavyPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pengaturan & Profil",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Section 1: Akun Pengguna & Role
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = FiberNavyPrimary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser?.fullName ?: "Pengguna Resmi",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = FiberNavyDark
                                )
                                Text(
                                    text = currentUser?.email ?: "email@fibertech.co.id",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFFCBD5E1))
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Akses Peran (Role):", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(getRoleTitle(currentUser?.role ?: "SALES"), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = FiberTeal
                            ) {
                                Text(
                                    text = currentUser?.role ?: "SALES",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Logout Button inside Settings Account section
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                viewModel.logout()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FiberRed)
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = FiberRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Keluar dari Akun (Logout)", fontSize = 12.sp, color = FiberRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section 2: Pengaturan Tema (Mode Gelap / Terang)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = if (isDarkTheme) FiberAmber else FiberNavyPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isDarkTheme) "Mode Gelap (Dark Mode)" else "Mode Terang (Light Mode)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FiberNavyDark
                                    )
                                    Text(
                                        text = "Ubah tema tampilan visual aplikasi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { viewModel.toggleDarkTheme(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = FiberNavyPrimary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section 3: Informasi Versi Aplikasi
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Informasi Versi Aplikasi", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("PT Mandiri Utama Fibertech ERP Mobile", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark)
                        Text("Versi: v1.0.0 (Build 2026.1)", style = MaterialTheme.typography.labelSmall, color = FiberTeal)
                        Text("Sistem Integrasi Manufaktur & Penjualan B2B ISO 9001", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
            }
        }
    )
}
