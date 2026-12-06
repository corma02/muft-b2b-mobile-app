package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.OrderEntity
import com.example.data.entity.StockItemEntity
import com.example.data.entity.StockLogEntity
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WarehouseInventoryScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val stockItems by viewModel.allStockItems.collectAsState()
    val stockLogs by viewModel.recentStockLogs.collectAsState()

    // 2.A RINGKASAN KPI REAL-TIME
    val productionOrdersCount = remember(orders) {
        orders.count { it.status == "Pabrikasi" || it.status == "FABRICATION" || it.status == "PROSES_PABRIKASI" }
    }
    val shippingOrdersCount = remember(orders) {
        orders.count { it.status == "Kirim" || it.status == "SHIPPING" || it.status == "Dalam Pengiriman" }
    }
    val criticalRopCount = remember(stockItems) {
        stockItems.count { it.currentStock <= it.minStock }
    }

    var selectedTab by remember { mutableStateOf(0) } // 0: Antrean Kirim, 1: Stok & Opname, 2: Log Mutasi
    var selectedCategory by remember { mutableStateOf("Semua") }
    val categories = listOf("Semua", "Bahan Baku Kimia", "Serat Fiberglass", "Rangka & Baut", "Barang Jadi")

    // Filtered orders for Tab 0
    val warehouseOrders = remember(orders) {
        orders.filter {
            it.status == "Pabrikasi" || it.status == "FABRICATION" || it.status == "PROSES_PABRIKASI" ||
            it.status == "Kirim" || it.status == "SHIPPING" || it.status == "Dalam Pengiriman" ||
            it.status == "Diterima" || it.status == "RECEIVED"
        }
    }

    // Modal States
    var selectedOrderForShipping by remember { mutableStateOf<OrderEntity?>(null) }
    var selectedItemForInbound by remember { mutableStateOf<StockItemEntity?>(null) }
    var selectedItemForOpname by remember { mutableStateOf<StockItemEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top App Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FiberNavyDark,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.MainDashboard) },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Portal Operasional & Gudang",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Petugas: ${currentUser?.fullName ?: "Ahmad Fauzi (Gudang)"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = FiberCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2.A 3 KARTU KPI REAL-TIME GUDANG
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WarehouseKpiBadge("Antrean Produksi", "$productionOrdersCount", FiberAmber, Modifier.weight(1f))
                    WarehouseKpiBadge("Dalam Pengiriman", "$shippingOrdersCount", FiberTeal, Modifier.weight(1f))
                    WarehouseKpiBadge("Stok Kritis (ROP)", "$criticalRopCount", if (criticalRopCount > 0) FiberRed else FiberGreen, Modifier.weight(1f))
                }
            }
        }

        // TABS: 0 (Antrean Kirim), 1 (Stok & Opname), 2 (Log Mutasi)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = FiberNavyPrimary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Antrean Kirim ($productionOrdersCount)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Stok & Opname", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Log Mutasi", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        when (selectedTab) {
            0 -> {
                // 2.B TAB 1 — ANTREAN PABRIKASI & PENGIRIMAN
                if (warehouseOrders.isEmpty()) {
                    WarehouseEmptyBox("Tidak ada antrean pesanan dalam pabrikasi atau pengiriman saat ini.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(warehouseOrders, key = { it.id }) { order ->
                            WarehouseOrderCard(
                                order = order,
                                onProcessShipment = { selectedOrderForShipping = order }
                            )
                        }
                    }
                }
            }

            1 -> {
                // 2.C TAB 2 — MANAJEMEN STOK & STOCK OPNAME
                Column(modifier = Modifier.fillMaxSize()) {
                    // Category Filter Chips
                    LazyRow(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FiberTeal,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    val filteredStock = remember(stockItems, selectedCategory) {
                        if (selectedCategory == "Semua") stockItems
                        else stockItems.filter { it.category == selectedCategory }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredStock, key = { it.id }) { item ->
                            StockItemWarehouseCard(
                                item = item,
                                onAddInbound = { selectedItemForInbound = item },
                                onOpname = { selectedItemForOpname = item }
                            )
                        }
                    }
                }
            }

            2 -> {
                // 2.D TAB 3 — LOG RIWAYAT MUTASI GUDANG
                var selectedMutationFilter by remember { mutableStateOf("Semua") }
                val mutationFilters = listOf("Semua", "MASUK", "KELUAR", "OPNAME")

                val filteredLogs = remember(stockLogs, selectedMutationFilter) {
                    if (selectedMutationFilter == "Semua") stockLogs
                    else stockLogs.filter { it.type.contains(selectedMutationFilter, ignoreCase = true) }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(mutationFilters) { filter ->
                            FilterChip(
                                selected = selectedMutationFilter == filter,
                                onClick = { selectedMutationFilter = filter },
                                label = { Text(filter, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FiberNavyPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    if (filteredLogs.isEmpty()) {
                        WarehouseEmptyBox("Belum ada catatan mutasi gudang.")
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredLogs, key = { it.id }) { log ->
                                InventoryMutationCardItem(log = log)
                            }
                        }
                    }
                }
            }
        }

        // Modal Dialogs
        selectedOrderForShipping?.let { order ->
            DispatchSuratJalanDialog(
                order = order,
                onDismiss = { selectedOrderForShipping = null },
                onConfirmShipment = { suratJalan, armada, sopir, catatan ->
                    selectedOrderForShipping = null
                    viewModel.shipOrderWithSuratJalan(order.id, suratJalan, armada, sopir, catatan) {}
                }
            )
        }

        selectedItemForInbound?.let { item ->
            InboundProductionDialog(
                item = item,
                onDismiss = { selectedItemForInbound = null },
                onConfirm = { qty, notes ->
                    selectedItemForInbound = null
                    viewModel.recordStock(item.id, "MASUK", qty, "Hasil Produksi Pabrik", notes)
                }
            )
        }

        selectedItemForOpname?.let { item ->
            StockOpnameDialog(
                item = item,
                onDismiss = { selectedItemForOpname = null },
                onConfirm = { physical, reason ->
                    selectedItemForOpname = null
                    viewModel.submitStockOpname(item.id, physical, reason)
                }
            )
        }
    }
}

@Composable
fun WarehouseKpiBadge(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
            Text(text = title, fontSize = 9.sp, color = color, maxLines = 1)
        }
    }
}

@Composable
fun WarehouseOrderCard(
    order: OrderEntity,
    onProcessShipment: () -> Unit
) {
    val isPabrikasi = order.status == "Pabrikasi" || order.status == "FABRICATION" || order.status == "PROSES_PABRIKASI"
    val isKirim = order.status == "Kirim" || order.status == "SHIPPING" || order.status == "Dalam Pengiriman"
    val isDiterima = order.status == "Diterima" || order.status == "RECEIVED" || order.status == "Selesai"

    // Eligibility check for shipping
    val isFullyPaid = (order.paymentScheme == "PEMBAYARAN_PENUH" && (order.dpPaymentStatus == "VERIFIED" || order.paymentStatus == "LUNAS")) ||
                      (order.paymentScheme != "PEMBAYARAN_PENUH" && order.finalPaymentStatus == "VERIFIED")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = order.id, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyPrimary)

                // 2.B BADGE STATUS KELAYAKAN BAYAR
                if (isFullyPaid) {
                    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFDCFCE7)) {
                        Text(text = "Lunas / Siap Kirim", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = FiberGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                } else {
                    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFFEF3C7)) {
                        Text(text = "Menunggu Pelunasan Termin", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFD97706), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = order.clientCompany, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark)
            Text(text = "Spesifikasi: ${order.productType} (${order.dimensionsSummary})", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
            Text(text = "Tujuan: ${order.projectLocation}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)

            if (order.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Catatan Proyek: \"${order.notes}\"", style = MaterialTheme.typography.labelSmall, color = FiberTeal)
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                isPabrikasi -> {
                    Button(
                        onClick = onProcessShipment,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Proses Pengiriman / Terbitkan Surat Jalan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                isKirim -> {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1F5F9), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Status: ${order.trackingLocation ?: "Dalam Pengiriman Armada Ekspedisi"}", style = MaterialTheme.typography.bodySmall, color = FiberNavyDark)
                        }
                    }
                }

                isDiterima -> {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFDCFCE7), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FiberGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "BAST Selesai: ${order.trackingLocation ?: "Diterima Klien di Lokasi Proyek"}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FiberGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StockItemWarehouseCard(
    item: StockItemEntity,
    onAddInbound: () -> Unit,
    onOpname: () -> Unit
) {
    val isLow = item.currentStock <= item.minStock

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark)
                    Text(text = "${item.id} • Kategori: ${item.category} • Rak: ${item.locationRack}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isLow) Color(0xFFFFEBEE) else Color(0xFFDCFCE7)
                ) {
                    Text(
                        text = if (isLow) "Kritis / ROP" else "Aman",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isLow) FiberRed else FiberGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Stok Tersedia: ${item.currentStock} ${item.unit} (Min: ${item.minStock})", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FiberNavyPrimary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddInbound,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FiberTeal)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Barang Masuk", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onOpname,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
                ) {
                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stock Opname", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InventoryMutationCardItem(log: StockLogEntity) {
    val dateStr = remember(log.timestamp) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(log.timestamp))
    }

    val (badgeColor, badgeBg, prefix) = when (log.type) {
        "MASUK" -> Triple(FiberGreen, Color(0xFFDCFCE7), "+")
        "KELUAR" -> Triple(FiberRed, Color(0xFFFFEBEE), "-")
        else -> Triple(FiberAmber, Color(0xFFFEF3C7), "±")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = badgeBg,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = prefix, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = badgeColor)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = log.itemName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark)
                    Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                Text(text = "Jumlah: $prefix${log.quantity} ${log.unit} • Ref: ${log.sourceOrDestination}", style = MaterialTheme.typography.labelSmall, color = FiberTeal)
                Text(text = "Petugas: ${log.operatorName} • Notes: ${log.notes}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun DispatchSuratJalanDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onConfirmShipment: (suratJalanNo: String, expeditionArmada: String, driverName: String, shippingNotes: String) -> Unit
) {
    var suratJalanNo by remember { mutableStateOf("SJ-MUFT-2026-${(100..999).random()}") }
    var expeditionArmada by remember { mutableStateOf("Truk Kontainer Fuso #B-9142-TF") }
    var driverName by remember { mutableStateOf("Pak Supriatna") }
    var shippingNotes by remember { mutableStateOf("Barang terikat aman, terpal waterproof terpasang.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Terbitkan Surat Jalan Pengiriman", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(text = "Proyek: ${order.clientCompany}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                Text(text = "Spesifikasi: ${order.productType}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = suratJalanNo,
                    onValueChange = { suratJalanNo = it },
                    label = { Text("Nomor Surat Jalan *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = expeditionArmada,
                    onValueChange = { expeditionArmada = it },
                    label = { Text("Armada / Ekspedisi Pengirim") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = driverName,
                    onValueChange = { driverName = it },
                    label = { Text("Nama Sopir / Penanggung Jawab Armada") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = shippingNotes,
                    onValueChange = { shippingNotes = it },
                    label = { Text("Catatan Pengiriman Gudang") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmShipment(suratJalanNo, expeditionArmada, driverName, shippingNotes) },
                colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Proses Kirim & Terbitkan SJ", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                Text("Batal")
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun InboundProductionDialog(
    item: StockItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (quantity: Double, notes: String) -> Unit
) {
    var quantityStr by remember { mutableStateOf("1.0") }
    var notes by remember { mutableStateOf("Hasil produksi selesai pabrikasi plant Cikarang") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("+ Tambah Barang Masuk Hasil Produksi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Item: ${item.name}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                Text(text = "Stok Saat Ini: ${item.currentStock} ${item.unit}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { quantityStr = it },
                    label = { Text("Jumlah Unit Masuk (${item.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Produksi / Batch Number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityStr.toDoubleOrNull() ?: 1.0
                    onConfirm(qty, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Simpan Barang Masuk", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) { Text("Batal") }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun StockOpnameDialog(
    item: StockItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (physicalCount: Double, reason: String) -> Unit
) {
    var physicalStr by remember { mutableStateOf("${item.currentStock}") }
    var reason by remember { mutableStateOf("Penyesuaian audit fisik stok opname bulanan") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Audit Stock Opname Lapangan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Item: ${item.name}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                Text(text = "Stok Sistem: ${item.currentStock} ${item.unit}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = physicalStr,
                    onValueChange = { physicalStr = it },
                    label = { Text("Jumlah Stok Fisik Aktual (${item.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Alasan Penyesuaian Audit") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val physical = physicalStr.toDoubleOrNull() ?: item.currentStock
                    onConfirm(physical, reason)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Simpan Audit Opname", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) { Text("Batal") }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun WarehouseEmptyBox(message: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Inventory, contentDescription = null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun StockOpnameScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    WarehouseInventoryScreen(viewModel = viewModel, modifier = modifier)
}
