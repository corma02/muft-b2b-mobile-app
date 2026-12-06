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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.OrderEntity
import com.example.data.model.AuditLog
import com.example.data.model.SupportTicket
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
import java.util.Locale

@Composable
fun ManagerApprovalScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.allOrders.collectAsState()

    // TAB 0: Penawaran Baru (status Draf / DRAFT / PENDING_REVIEW / WAITING_APPROVAL)
    val newQuotationOrders = remember(orders) {
        orders.filter {
            it.status == "Draf" || it.status == "DRAFT" || it.status == "PENDING_REVIEW" || it.status == "WAITING_APPROVAL"
        }
    }

    // TAB 1: Verifikasi Bayar (financials.dp_payment.status == WAITING_VERIFICATION or paymentStatus == MENUNGGU_VERIFIKASI)
    val paymentVerificationOrders = remember(orders) {
        orders.filter {
            it.paymentStatus == "MENUNGGU_VERIFIKASI" || it.dpPaymentStatus == "WAITING_VERIFICATION" || it.finalPaymentStatus == "WAITING_VERIFICATION"
        }
    }

    // TAB 2: Riwayat Approval (status != Draf)
    val previousDecisions = remember(orders) {
        orders.filter {
            it.status != "Draf" && it.status != "DRAFT" && it.status != "PENDING_REVIEW"
        }
    }

    var selectedTab by remember { mutableStateOf(0) } // 0: Penawaran Baru, 1: Verifikasi Bayar, 2: Riwayat Approval

    var selectedOrderForAction by remember { mutableStateOf<OrderEntity?>(null) }
    var actionType by remember { mutableStateOf("APPROVE") } // APPROVE, REJECT, VALIDATE_PAYMENT

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top Nav Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FiberNavyDark,
            shadowElevation = 4.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(AppScreen.MainDashboard) },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sistem Approval Manajerial B2B",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Verifikasi Draf Penawaran, Diskon & Pembayaran Klien",
                        style = MaterialTheme.typography.bodySmall,
                        color = FiberCyan
                    )
                }
            }
        }

        // 3 TABS (Penawaran Baru, Verifikasi Bayar, Riwayat Approval)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = FiberNavyPrimary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Penawaran Baru (${newQuotationOrders.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Verifikasi Bayar (${paymentVerificationOrders.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Riwayat Approval", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        when (selectedTab) {
            0 -> {
                // TAB 0: Penawaran Baru
                if (newQuotationOrders.isEmpty()) {
                    EmptyStateBox(message = "Tidak ada penawaran Draf baru yang membutuhkan approval Manajer saat ini.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(newQuotationOrders, key = { it.id }) { order ->
                            NewQuotationCard(
                                order = order,
                                onApprove = {
                                    selectedOrderForAction = order
                                    actionType = "APPROVE"
                                },
                                onReject = {
                                    selectedOrderForAction = order
                                    actionType = "REJECT"
                                }
                            )
                        }
                    }
                }
            }

            1 -> {
                // TAB 1: Verifikasi Bayar
                if (paymentVerificationOrders.isEmpty()) {
                    EmptyStateBox(message = "Tidak ada konfirmasi pembayaran DP atau Pelunasan dari Klien yang perlu divalidasi.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(paymentVerificationOrders, key = { it.id }) { order ->
                            PaymentVerificationCard(
                                order = order,
                                onValidate = {
                                    selectedOrderForAction = order
                                    actionType = "VALIDATE_PAYMENT"
                                }
                            )
                        }
                    }
                }
            }

            2 -> {
                // TAB 2: Riwayat Approval
                if (previousDecisions.isEmpty()) {
                    EmptyStateBox(message = "Belum ada riwayat approval transaksi.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(previousDecisions, key = { it.id }) { order ->
                            PreviousDecisionCard(order = order)
                        }
                    }
                }
            }
        }

        // Modal Action Dialog
        selectedOrderForAction?.let { order ->
            ApprovalDecisionDialog(
                order = order,
                actionType = actionType,
                onDismiss = { selectedOrderForAction = null },
                onConfirmApprove = { notes, diskon ->
                    selectedOrderForAction = null
                    viewModel.approveQuotationWithDiscount(order.id, notes, diskon) {}
                },
                onConfirmReject = { reason ->
                    selectedOrderForAction = null
                    viewModel.rejectOrder(order.id, reason)
                },
                onConfirmValidate = { paymentType ->
                    selectedOrderForAction = null
                    viewModel.validatePaymentByManager(order.id, paymentType) {}
                }
            )
        }
    }
}

@Composable
fun EmptyStateBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = FiberGreen, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NewQuotationCard(
    order: OrderEntity,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.clientCompany,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark
                    )
                    Text(
                        text = "PIC: ${order.clientName} (${order.contactPhone})",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                StatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${order.productType} • ${order.dimensionsSummary}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )
            Text(
                text = "Lokasi Proyek: ${order.projectLocation}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Pricing details
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    BreakdownRow("Harga Dasar Pabrikasi:", "Rp ${FibertechRepository.formatRupiah(order.basePrice)}")
                    BreakdownRow("Diskon B2B Saat Ini:", "Rp ${FibertechRepository.formatRupiah(order.requestedDiscount)}")
                    BreakdownRow("PPN 11%:", "Rp ${FibertechRepository.formatRupiah(order.taxAmount)}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFCBD5E1))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Kontrak (Inc. PPN):", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = "Rp ${FibertechRepository.formatRupiah(order.totalPrice)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = FiberNavyPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("reject_button_${order.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FiberRed)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tolak", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onApprove,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(44.dp)
                        .testTag("approve_button_${order.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FiberGreen)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Review & Setujui", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PaymentVerificationCard(
    order: OrderEntity,
    onValidate: () -> Unit
) {
    val isFinal = order.finalPaymentStatus == "WAITING_VERIFICATION"
    val payLabel = if (isFinal) "Pelunasan (50%)" else "DP (50%)"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.clientCompany,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = "VERIFIKASI $payLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFD97706),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Produk: ${order.productType}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Text(
                text = "Nominal Tagihan $payLabel: Rp ${FibertechRepository.formatRupiah(if (isFinal) order.finalPaymentAmount else order.dpAmount)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyPrimary
            )

            if (!order.proofAttachmentUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No. Ref Bank Klien: ${order.proofAttachmentUrl}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onValidate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Validasi Pembayaran $payLabel", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PreviousDecisionCard(order: OrderEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.id} • ${order.clientCompany}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                StatusBadge(status = order.status)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${order.productType} (Rp ${FibertechRepository.formatRupiah(order.totalPrice)})",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            if (order.approvedBy != null) {
                Text(
                    text = "Direview oleh: ${order.approvedBy} • Catatan: ${order.approvalNotes ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = FiberTeal,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ApprovalDecisionDialog(
    order: OrderEntity,
    actionType: String, // APPROVE, REJECT, VALIDATE_PAYMENT
    onDismiss: () -> Unit,
    onConfirmApprove: (notes: String, diskon: Long) -> Unit,
    onConfirmReject: (reason: String) -> Unit,
    onConfirmValidate: (paymentType: String) -> Unit
) {
    var discountStr by remember { mutableStateOf("0") }
    var notes by remember {
        mutableStateOf(
            if (actionType == "APPROVE") "Disetujui Manajer. Segera proses produksi pabrikasi."
            else if (actionType == "REJECT") "Mohon maaf diskon melebihi pagu margin produksi B2B."
            else "Pembayaran terverifikasi sesuai mutasi bank resmi PT Mandiri Utama Fibertech."
        )
    }

    val baseP = order.basePrice
    val diskonVal = discountStr.toLongOrNull() ?: 0L
    val subtotalCalc = (baseP - diskonVal).coerceAtLeast(0)
    val ppnCalc = (subtotalCalc * 0.11).toLong()
    val totalCalc = subtotalCalc + ppnCalc
    val dpCalc = totalCalc / 2
    val finalCalc = totalCalc - dpCalc

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    when (actionType) {
                        "APPROVE" -> onConfirmApprove(notes, diskonVal)
                        "REJECT" -> onConfirmReject(notes)
                        "VALIDATE_PAYMENT" -> {
                            val isFinal = order.finalPaymentStatus == "WAITING_VERIFICATION"
                            onConfirmValidate(if (isFinal) "PELUNASAN" else "DP")
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (actionType) {
                        "APPROVE" -> FiberGreen
                        "REJECT" -> FiberRed
                        else -> FiberNavyPrimary
                    }
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = when (actionType) {
                        "APPROVE" -> "Setujui & Terbitkan PO"
                        "REJECT" -> "Konfirmasi Tolak"
                        else -> "Validasi Pembayaran"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = {
            Text(
                text = when (actionType) {
                    "APPROVE" -> "Review & Setujui Penawaran PO"
                    "REJECT" -> "Tolak Penawaran #${order.id}"
                    else -> "Validasi Pembayaran Bank Klien"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(text = "Klien: ${order.clientCompany} (${order.clientName})", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                Text(text = order.productType, style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                if (actionType == "APPROVE") {
                    Text(
                        text = "Pemberian Diskon Proyek Manajerial (Rp):",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text("Diskon Proyek (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Real-Time Recalculation Summary Box
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            BreakdownRow("Harga Dasar Pabrikasi", "Rp ${FibertechRepository.formatRupiah(baseP)}")
                            BreakdownRow("Diskon Manajerial", "- Rp ${FibertechRepository.formatRupiah(diskonVal)}")
                            BreakdownRow("Subtotal", "Rp ${FibertechRepository.formatRupiah(subtotalCalc)}")
                            BreakdownRow("PPN 11%", "Rp ${FibertechRepository.formatRupiah(ppnCalc)}")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFCBD5E1))
                            BreakdownRow("Total Akibat Diskon", "Rp ${FibertechRepository.formatRupiah(totalCalc)}")
                            if (order.paymentScheme != "PEMBAYARAN_PENUH") {
                                BreakdownRow("DP 50% Wajib Klien", "Rp ${FibertechRepository.formatRupiah(dpCalc)}")
                                BreakdownRow("Pelunasan 50% Akhir", "Rp ${FibertechRepository.formatRupiah(finalCalc)}")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (actionType == "APPROVE") "Instruksi Khusus ke Pabrikasi" else if (actionType == "REJECT") "Alasan Penolakan" else "Catatan Validasi Admin") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ExecutiveDashboardScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.allOrders.collectAsState()
    val stockItems by viewModel.allStockItems.collectAsState()
    val isSyncing by viewModel.isSyncingErp.collectAsState()
    val lastSyncMessage by viewModel.lastSyncMessage.collectAsState()

    val totalActiveTransactions = orders.filter { it.status != "DITOLAK" && it.status != "REJECTED" }.sumOf { it.totalPrice }
    val totalOrdersCount = orders.size
    val completedOrders = orders.count { it.status == "COMPLETED" || it.status == "Selesai" || it.status == "Diterima" }
    val inProgressOrders = orders.count { it.status == "Pabrikasi" || it.status == "FABRICATION" || it.status == "SHIPPING" || it.status == "Kirim" || it.status == "Approval" }
    val pendingApproval = orders.count { it.status == "Draf" || it.status == "DRAFT" || it.status == "PENDING_REVIEW" || it.status == "WAITING_APPROVAL" }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Nav
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(AppScreen.MainDashboard) },
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .border(1.dp, Color(0xFFE2E8F0), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = FiberNavyPrimary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dashboard Ringkasan Eksekutif",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = "Pengawasan Bisnis & Analitik PT Mandiri Utama Fibertech",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cloud ERP Sync Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = FiberNavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = FiberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cloud ERP Terhubung",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lastSyncMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB0BEC5)
                    )
                }

                Button(
                    onClick = { viewModel.refreshManagerData() },
                    colors = ButtonDefaults.buttonColors(containerColor = FiberCyan),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isSyncing,
                    modifier = Modifier.testTag("erp_sync_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = FiberNavyDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sinkronkan", color = FiberNavyDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Revenue KPI Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Total Nilai Transaksi Berjalan",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rp ${FibertechRepository.formatRupiah(totalActiveTransactions)}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = FiberNavyPrimary
                )
                Text(
                    text = "$totalOrdersCount Proyek B2B Terdaftar dalam Pipeline",
                    style = MaterialTheme.typography.labelSmall,
                    color = FiberTeal
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Spacer(modifier = Modifier.height(12.dp))

                // Pipeline Bar Visual
                Text(
                    text = "Status Pipeline Transaksi:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                PipelineBarRow("Menunggu Approval Manager", pendingApproval, totalOrdersCount, FiberAmber)
                PipelineBarRow("Dalam Pabrikasi & Logistik", inProgressOrders, totalOrdersCount, FiberTeal)
                PipelineBarRow("Pesanan Selesai & Lunas", completedOrders, totalOrdersCount, FiberGreen)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Key Product Inventory Health
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ketersediaan Stok Produk & Material Utama",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Spacer(modifier = Modifier.height(10.dp))

                stockItems.take(5).forEach { item ->
                    val isLow = item.currentStock <= item.minStock
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = FiberNavyDark)
                            Text(text = "${item.id} • Rak: ${item.locationRack}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isLow) FiberRed.copy(alpha = 0.12f) else FiberGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${item.currentStock} ${item.unit}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isLow) FiberRed else FiberGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun AuditLogsScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val auditLogs by viewModel.auditLogs.collectAsState()
    val escalatedTickets by viewModel.escalatedTickets.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top Nav
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FiberNavyDark,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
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
                        text = "Log Riwayat Aktivitas & ERP Server",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Jejak Audit Real-time Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = FiberCyan
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Escalated Tickets Shortcut Banner
            if (escalatedTickets.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, FiberAmber.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color(0xFFD97706))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tiket CS Eskalasi Manajer (${escalatedTickets.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF78350F)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ada ${escalatedTickets.size} tiket konsultasi klien yang membutuhkan perhatian khusus Manajer.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.SupportTickets()) },
                                colors = ButtonDefaults.buttonColors(containerColor = FiberAmber),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Buka Chat CS Eskalasi", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Jejak Audit Real-Time (audit_logs):",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            if (auditLogs.isEmpty()) {
                item {
                    EmptyStateBox(message = "Belum ada catatan aktivitas audit manajerial.")
                }
            } else {
                items(auditLogs, key = { it.id }) { log ->
                    AuditLogCardItem(log = log)
                }
            }
        }
    }
}

@Composable
fun AuditLogCardItem(log: AuditLog) {
    val dateStr = remember(log.timestamp) {
        if (log.timestamp != null) {
            SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale("id", "ID")).format(log.timestamp)
        } else {
            "Baru saja"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FiberNavyPrimary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = log.action,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = log.details,
                style = MaterialTheme.typography.bodyMedium,
                color = FiberNavyDark
            )

            Text(
                text = "Operator: ${log.operator_name} (${log.operator_role})",
                style = MaterialTheme.typography.labelSmall,
                color = FiberTeal,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun PipelineBarRow(label: String, count: Int, total: Int, color: Color) {
    val fraction = if (total > 0) (count.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155))
            Text(text = "$count Unit (${(fraction * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Color(0xFFE2E8F0), CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .background(color, CircleShape)
            )
        }
    }
}
