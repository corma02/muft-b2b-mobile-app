package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.OrderEntity
import com.example.data.model.OrderStatus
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
fun OrderTrackingScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.allOrders.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedFilter by remember { mutableStateOf("Semua") }
    val filters = listOf("Semua", "PENDING_REVIEW", "WAITING_APPROVAL", "FABRICATION", "SHIPPING", "RECEIVED", "COMPLETED")

    var selectedOrderForPdf by remember { mutableStateOf<OrderEntity?>(null) }

    val filteredOrders = remember(orders, selectedFilter) {
        if (selectedFilter == "Semua") orders
        else orders.filter { it.status == selectedFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
            Column {
                Text(
                    text = "Pelacakan Status Pesanan (B2B)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = "Alur Real-time: Draf, Review, Approval, Pabrikasi, Kirim, Diterima, Selesai",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // Status Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { f ->
                val label = when (f) {
                    "Semua" -> "Semua Pesanan"
                    "PENDING_REVIEW" -> "Pending Review"
                    "WAITING_APPROVAL" -> "Menunggu Approval"
                    "FABRICATION" -> "Proses Pabrikasi"
                    "SHIPPING" -> "Pengiriman"
                    "RECEIVED" -> "Diterima"
                    "COMPLETED" -> "Selesai"
                    else -> f
                }
                FilterChip(
                    selected = selectedFilter == f,
                    onClick = { selectedFilter = f },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FiberNavyPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada pesanan dengan status ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredOrders) { order ->
                    OrderTrackingCard(
                        order = order,
                        onViewPdf = { viewModel.navigateTo(AppScreen.InvoiceView(order.id)) },
                        onCardClick = { viewModel.navigateTo(AppScreen.OrderDetail(order.id)) }
                    )
                }
                item { Spacer(modifier = Modifier.height(30.dp)) }
            }
        }
    }

    // PDF Invoice Viewer Modal Dialog
    selectedOrderForPdf?.let { order ->
        PdfInvoiceDialog(
            order = order,
            onDismiss = { selectedOrderForPdf = null }
        )
    }
}

@Composable
fun OrderTrackingCard(
    order: OrderEntity,
    onViewPdf: () -> Unit,
    onCardClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier
            )
            .testTag("order_card_${order.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: PO Number & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.id,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyPrimary
                    )
                    Text(
                        text = order.clientCompany,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF334155)
                    )
                }

                StatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Product & Dim
            Text(
                text = order.productType,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )
            Text(
                text = order.dimensionsSummary,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Step Indicator
            OrderStepProgress(status = order.status)

            Spacer(modifier = Modifier.height(12.dp))

            // Location Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = FiberTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Catatan Admin / Status Lapangan:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Text(
                            text = order.trackingLocation ?: "Dalam Penanganan Pabrik",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = FiberNavyDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Price & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Transaksi (Inc. PPN):",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Text(
                        text = "Rp ${FibertechRepository.formatRupiah(order.totalPrice)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FiberNavyPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onViewPdf,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("download_pdf_button_${order.id}")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Invoice PDF", fontSize = 12.sp, color = FiberTeal, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (color, bg, text) = when (status) {
        "DRAFT", "Draf" -> Triple(Color(0xFF64748B), Color(0xFFF1F5F9), "Draf")
        "PENDING_REVIEW", "Review" -> Triple(Color(0xFFD97706), Color(0xFFFEF3C7), "Pending Review")
        "WAITING_APPROVAL", "DISETUJUI", "APPROVED", "Approval" -> Triple(FiberNavyPrimary, Color(0xFFE0F2FE), "Approval")
        "FABRICATION", "PROSES_PABRIKASI", "Pabrikasi" -> Triple(Color(0xFF0288D1), Color(0xFFE1F5FE), "Proses Pabrikasi")
        "SHIPPING", "Dalam Pengiriman", "Kirim" -> Triple(Color(0xFF7B1FA2), Color(0xFFF3E5F5), "Dalam Pengiriman")
        "RECEIVED", "DITERIMA", "Diterima" -> Triple(Color(0xFF2E7D32), Color(0xFFE8F5E9), "Barang Diterima")
        "COMPLETED", "Selesai" -> Triple(FiberGreen, Color(0xFFDCFCE7), "Selesai")
        "DITOLAK" -> Triple(FiberRed, Color(0xFFFFEBEE), "Ditolak")
        else -> Triple(Color.Gray, Color(0xFFF1F5F9), status)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

private data class StepInfo(val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun OrderStepProgress(status: String) {
    val steps = listOf(
        StepInfo("Draf", Icons.Default.Description),
        StepInfo("Review", Icons.Default.RateReview),
        StepInfo("Approval", Icons.Default.AssignmentTurnedIn),
        StepInfo("Pabrikasi", Icons.Default.Engineering),
        StepInfo("Kirim", Icons.Default.LocalShipping),
        StepInfo("Diterima", Icons.Default.Inbox),
        StepInfo("Selesai", Icons.Default.CheckCircle)
    )

    val currentIndex = when (status) {
        "DRAFT", "Draf" -> 0
        "PENDING_REVIEW", "Review" -> 1
        "WAITING_APPROVAL", "DISETUJUI", "APPROVED", "Approval" -> 2
        "FABRICATION", "PROSES_PABRIKASI", "Pabrikasi" -> 3
        "SHIPPING", "Dalam Pengiriman", "Kirim" -> 4
        "RECEIVED", "DITERIMA", "Diterima" -> 5
        "COMPLETED", "Selesai" -> 6
        "DITOLAK" -> -1
        else -> 1
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp, horizontal = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, step ->
                val isDone = currentIndex >= index && currentIndex != -1
                val isCurrent = currentIndex == index

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = when {
                                    currentIndex == -1 -> FiberRed
                                    isCurrent -> Color(0xFFD97706)
                                    isDone -> FiberTeal
                                    else -> Color(0xFFCBD5E1)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = step.name,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.name,
                        fontSize = 8.5.sp,
                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                        color = when {
                            isCurrent -> FiberNavyDark
                            isDone -> FiberTeal
                            else -> Color(0xFF94A3B8)
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun OfficialInvoiceDocument(
    invoice: InvoiceEntity,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(RoundedCornerShape(8.dp)),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header: Logos (Left) and Company Details (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Logos
                Column(modifier = Modifier.weight(1.3f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0288D1)),
                            modifier = Modifier.padding(end = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(0xFF0288D1), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("~", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("BIORITECH", fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF01579B))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("MANDIRI", fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text("FIBREGLASS", fontSize = 5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = "HIGH QUALITY FIBERGLASS CONCRETE FOR INDUSTRIES",
                        fontSize = 5.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0288D1)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Right side company address
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("PT. MANDIRI UTAMA FIBERTECH", fontSize = 7.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    Text("Jln. Raya Gintung No. 21a, Bogor", fontSize = 6.5.sp, color = Color.Black)
                    Text("mandiriutamafibertech@gmail.com", fontSize = 6.5.sp, color = Color(0xFF0288D1))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(Color(0xFF81D4FA))
            )

            // Ref & Recipient block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Kepada Yth. ${invoice.clientCompany}", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Up. Bpk. ${invoice.clientName}", fontSize = 6.5.sp, color = Color.Black)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("${invoice.dateFormatted} | Perihal: ${invoice.subject}", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("No: ${invoice.invoiceNumber}", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }

            Text(
                text = "Dengan Hormat, Bersama ini kami mengajukan penawaran harga produk fiberglass:",
                fontSize = 6.5.sp,
                color = Color.Black
            )

            // Compact Grid Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.Black)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .background(Color(0xFFF1F5F9)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("No.", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(16.dp).padding(vertical = 3.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("NAMA BARANG", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.2f).padding(horizontal = 2.dp, vertical = 3.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("KAP/L", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f).padding(vertical = 3.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("QTY", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f).padding(vertical = 3.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("HARGA@", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f).padding(vertical = 3.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("JUMLAH", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f).padding(vertical = 3.dp), textAlign = TextAlign.Center)
                }

                HorizontalDivider(color = Color.Black, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1.", fontSize = 6.5.sp, modifier = Modifier.width(16.dp).padding(vertical = 4.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text(invoice.productName, fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.2f).padding(horizontal = 2.dp, vertical = 4.dp))
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("${invoice.capacityLiters}", fontSize = 6.5.sp, modifier = Modifier.weight(0.8f).padding(vertical = 4.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("${invoice.quantity}", fontSize = 6.5.sp, modifier = Modifier.weight(0.5f).padding(vertical = 4.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    // HARGA@ without "Rp" prefix
                    Text(FibertechRepository.formatRupiah(invoice.unitPrice), fontSize = 6.5.sp, modifier = Modifier.weight(1.3f).padding(end = 2.dp, top = 4.dp, bottom = 4.dp), textAlign = TextAlign.End)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    // JUMLAH with "Rp." prefix
                    Text("Rp.${FibertechRepository.formatRupiah(invoice.totalPrice)}", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f).padding(end = 2.dp, top = 4.dp, bottom = 4.dp), textAlign = TextAlign.End)
                }
            }

            // Middle Section: Terbilang & Totals
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, Color.Gray),
                    modifier = Modifier
                        .weight(1.4f)
                        .padding(end = 4.dp)
                ) {
                    Text(
                        text = invoice.terbilang,
                        fontSize = 5.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .border(0.8.dp, Color.Black)
                ) {
                    val subtotalVal = invoice.totalPrice
                    val ppnVal = (subtotalVal * 0.11).toLong()
                    val grandVal = if (invoice.grandTotal > subtotalVal) invoice.grandTotal else (subtotalVal + ppnVal + invoice.shippingFee)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", fontSize = 6.sp, fontWeight = FontWeight.Bold)
                        Text("Rp.${FibertechRepository.formatRupiah(subtotalVal)}", fontSize = 6.sp, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = Color.Black, thickness = 0.8.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("PPN 11%", fontSize = 6.sp)
                        Text("Rp.${FibertechRepository.formatRupiah(ppnVal)}", fontSize = 6.sp)
                    }
                    if (invoice.shippingFee > 0) {
                        HorizontalDivider(color = Color.Black, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ongkir Logistik", fontSize = 6.sp)
                            Text("Rp.${FibertechRepository.formatRupiah(invoice.shippingFee)}", fontSize = 6.sp)
                        }
                    }
                    HorizontalDivider(color = Color.Black, thickness = 0.8.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total (Inc. PPN)", fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Rp.${FibertechRepository.formatRupiah(grandVal)}", fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    HorizontalDivider(color = Color.Black, thickness = 0.8.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Termin 1 (DP 50%)", fontSize = 5.5.sp, color = Color.DarkGray)
                        Text("Rp.${FibertechRepository.formatRupiah(grandVal / 2)}", fontSize = 5.5.sp, color = Color.DarkGray)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Termin 2 (Pelunasan 50%)", fontSize = 5.5.sp, color = Color.DarkGray)
                        Text("Rp.${FibertechRepository.formatRupiah(grandVal - (grandVal / 2))}", fontSize = 5.5.sp, color = Color.DarkGray)
                    }
                }
            }

            // Terms & Stamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.6f)) {
                    Text("KETERANGAN:", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    val terms = listOf(
                        "1. Harga no PPN | 2. DP 50%, 50% Siap kirim",
                        "3. Transfer BCA: 5250372525 a/n Eka Kusmadewi",
                        "4. Garansi 15 Hari | berlaku 5 hari sejak terbit"
                    )
                    terms.forEach { term ->
                        Text(term, fontSize = 5.sp, color = Color.DarkGray, lineHeight = 6.sp)
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hormat kami,", fontSize = 6.5.sp, color = Color.Black)
                    Box(
                        modifier = Modifier
                            .size(width = 50.dp, height = 22.dp)
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(2.dp))
                            .border(0.8.dp, Color(0xFFFFB74D), RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MATERAI", fontSize = 4.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                            Text("BIORITECH SEAL", fontSize = 4.5.sp, color = Color(0xFF01579B), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Text("(PT.MANDIRI UTAMA FIBERTECH)", fontSize = 5.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }

            // Bottom Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF81D4FA), Color(0xFF0288D1))),
                        RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                ) {
                    Text("TANGKI CYLINDER", fontSize = 5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("•", color = Color.White, fontSize = 5.sp)
                    Text("TOILET PORTABLE", fontSize = 5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("•", color = Color.White, fontSize = 5.sp)
                    Text("TANGKI PANEL FRP", fontSize = 5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("•", color = Color.White, fontSize = 5.sp)
                    Text("ROOF SHEET", fontSize = 5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InvoiceScreen(
    viewModel: FibertechViewModel,
    orderId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val orders by viewModel.allOrders.collectAsState()
    val order = orders.find { it.id == orderId } ?: orders.firstOrNull()
    val baseInvoice = remember(order) {
        order?.let { InvoiceEntity.fromOrder(it) } ?: InvoiceEntity(
            invoiceNumber = "3839/PH/MUF/2026",
            orderId = orderId.ifBlank { "PO-2026-081" },
            clientName = "Bpk. ROSYID",
            clientCompany = "PT. TRABS",
            dateFormatted = "9/23/2026",
            productName = "TANGKI PANEL FRP",
            capacityLiters = 1000,
            quantity = 4,
            unitPrice = 75000000L,
            totalPrice = 300000000L,
            shippingFee = 500000L,
            grandTotal = 300500000L,
            terbilang = "#TIGA RATUS JUTA LIMA RATUS RIBU RUPIAH#"
        )
    }

    var isTemplateMode by remember { mutableStateOf(false) } // False = Dokumen Terisi, True = Template Kosong
    var isDownloaded by remember { mutableStateOf(false) }

    // State untuk Uji Kalkulasi Otomatis Pembeli di Template Mode
    var customItemName by remember { mutableStateOf("") }
    var customQtyStr by remember { mutableStateOf("1") }
    var customCapacityStr by remember { mutableStateOf("1000") }
    var customUnitPriceStr by remember { mutableStateOf("0") }

    val qty = customQtyStr.toIntOrNull() ?: 1
    val cap = customCapacityStr.toLongOrNull() ?: 1000L
    val unitP = customUnitPriceStr.toLongOrNull() ?: 0L
    val totalP = unitP * qty
    val ppnP = (totalP * 0.11).toLong()
    val shipping = 500000L
    val grand = totalP + ppnP + shipping
    val customTerbilang = com.example.util.TerbilangHelper.toWords(grand)

    val activeInvoice = if (isTemplateMode && customItemName.isNotBlank()) {
        baseInvoice.copy(
            productName = customItemName,
            quantity = qty,
            capacityLiters = cap,
            unitPrice = unitP,
            totalPrice = totalP,
            shippingFee = shipping,
            grandTotal = grand,
            terbilang = customTerbilang
        )
    } else if (isTemplateMode) {
        baseInvoice.copy(
            productName = "[Isi Nama Barang untuk Uji Kalkulasi]",
            quantity = 0,
            capacityLiters = 0,
            unitPrice = 0,
            totalPrice = 0,
            shippingFee = shipping,
            grandTotal = shipping,
            terbilang = com.example.util.TerbilangHelper.toWords(shipping)
        )
    } else {
        baseInvoice
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        // Top Toolbar Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FiberNavyDark,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.MainDashboard) },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Pratinjau Surat Penawaran (Draft PO)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "No. Ref: ${activeInvoice.invoiceNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FiberCyan
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = FiberGreen
                    ) {
                        Text(
                            text = "RESMI / ISO 9001",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = !isTemplateMode,
                        onClick = { isTemplateMode = false },
                        label = { Text("Dokumen Terisi (Draft PO)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FiberTeal,
                            selectedLabelColor = Color.White
                        )
                    )

                    FilterChip(
                        selected = isTemplateMode,
                        onClick = { isTemplateMode = true },
                        label = { Text("Template Kosong (Uji Kalkulasi)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FiberAmber,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Bar Buttons: Cetak, Bagikan, Simpan PDF
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { printInvoice(context, activeInvoice) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cetak", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { shareInvoice(context, activeInvoice) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = FiberCyan),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = FiberNavyDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bagikan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FiberNavyDark)
                    }

                    Button(
                        onClick = {
                            isDownloaded = true
                            Toast.makeText(
                                context,
                                "Membuka dialog Simpan PDF untuk Invoice #${activeInvoice.invoiceNumber}",
                                Toast.LENGTH_LONG
                            ).show()
                            printInvoice(context, activeInvoice)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDownloaded) FiberGreen else FiberNavyPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isDownloaded) "PDF Tersimpan" else "Simpan PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dedicated Full Document Viewer & Recalculation Input Bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (isTemplateMode) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Simulasi & Pengecekan Kalkulasi Otomatis Pembeli:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                        Text(
                            text = "Format & Kop Surat PT. Mandiri Utama Fibertech dipertahankan. Masukkan harga satuan untuk kalkulasi otomatis:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = customItemName,
                                onValueChange = { customItemName = it },
                                label = { Text("Nama Barang") },
                                modifier = Modifier.weight(1.5f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = customUnitPriceStr,
                                onValueChange = { customUnitPriceStr = it },
                                label = { Text("Harga Satuan (Rp)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = customQtyStr,
                                onValueChange = { customQtyStr = it },
                                label = { Text("Qty") },
                                modifier = Modifier.weight(0.6f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            OfficialInvoiceDocumentFull(invoice = activeInvoice)
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun OfficialInvoiceDocumentFull(
    invoice: InvoiceEntity,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = Color.White,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Section: Logos & Company Address
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.3f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF0288D1)),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(Color(0xFF0288D1), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("~", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("BIORITECH", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF01579B))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("MANDIRI", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text("FIBREGLASS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "HIGH QUALITY FIBERGLASS CONCRETE FOR INDUSTRIES",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0288D1)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("PT. MANDIRI UTAMA FIBERTECH", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    Text("Jln. Raya Gintung No. 21a", fontSize = 10.sp, color = Color.Black)
                    Text("Bogor - Jawa Barat", fontSize = 10.sp, color = Color.Black)
                    Text("mandiriutamafibertech@gmail.com", fontSize = 10.sp, color = Color(0xFF0288D1), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF0288D1), Color(0xFF81D4FA), Color(0xFF0288D1)))
                    )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Metadata Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kepada Yth.", fontSize = 11.sp, color = Color.Gray)
                    Text(invoice.clientCompany, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Up. Bpk. ${invoice.clientName}", fontSize = 11.sp, color = Color.Black)
                }

                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text(invoice.dateFormatted, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Row {
                        Text("Perihal : ", fontSize = 11.sp, color = Color.Gray)
                        Text(invoice.subject, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                    Row {
                        Text("No      : ", fontSize = 11.sp, color = Color.Gray)
                        Text(invoice.invoiceNumber, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FiberNavyPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Dengan Hormat,", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Bersama dengan ini kami bermaksud untuk mengajukan penawaran harga produk - produk fiberglass, dengan spesifikasi sebagai berikut :",
                fontSize = 11.sp,
                color = Color(0xFF334155),
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Items Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.Black)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .background(Color(0xFFF1F5F9)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("No.", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(26.dp).padding(vertical = 8.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("NAMA BARANG", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f).padding(horizontal = 4.dp, vertical = 8.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("KAPTL", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f).padding(vertical = 8.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("QTY", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f).padding(vertical = 8.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("HARGA@", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f).padding(horizontal = 4.dp, vertical = 8.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("JUMLAH", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.0f).padding(horizontal = 4.dp, vertical = 8.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                }

                HorizontalDivider(color = Color.Black, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1.", fontSize = 10.sp, modifier = Modifier.width(26.dp).padding(vertical = 10.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text(invoice.productName, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f).padding(horizontal = 4.dp, vertical = 10.dp), color = FiberNavyDark)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("${FibertechRepository.formatRupiah(invoice.capacityLiters)} L", fontSize = 10.sp, modifier = Modifier.weight(1.2f).padding(vertical = 10.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    Text("${invoice.quantity}", fontSize = 10.sp, modifier = Modifier.weight(0.5f).padding(vertical = 10.dp), textAlign = TextAlign.Center)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    // HARGA@ without "Rp" prefix
                    Text(FibertechRepository.formatRupiah(invoice.unitPrice), fontSize = 10.sp, modifier = Modifier.weight(1.8f).padding(end = 4.dp, top = 10.dp, bottom = 10.dp), textAlign = TextAlign.End, maxLines = 1, softWrap = false)
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Black))
                    // JUMLAH with "Rp " prefix
                    Text("Rp ${FibertechRepository.formatRupiah(invoice.totalPrice)}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(2.0f).padding(end = 4.dp, top = 10.dp, bottom = 10.dp), textAlign = TextAlign.End, color = FiberNavyPrimary, maxLines = 1, softWrap = false)
                }

                Spacer(modifier = Modifier.height(30.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Terbilang & Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFFFF1F2),
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(top = 4.dp, end = 10.dp)
                ) {
                    Text(
                        text = invoice.terbilang,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FiberRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color.Black)
                ) {
                    val subtotalVal = invoice.totalPrice
                    val ppnVal = (subtotalVal * 0.11).toLong()
                    val grandVal = if (invoice.grandTotal > subtotalVal) invoice.grandTotal else (subtotalVal + ppnVal + invoice.shippingFee)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Rp ${FibertechRepository.formatRupiah(subtotalVal)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("PPN 11%", fontSize = 11.sp)
                        Text("Rp ${FibertechRepository.formatRupiah(ppnVal)}", fontSize = 11.sp)
                    }
                    if (invoice.shippingFee > 0) {
                        HorizontalDivider(color = Color.Black, thickness = 1.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ongkir Logistik", fontSize = 11.sp)
                            Text("Rp ${FibertechRepository.formatRupiah(invoice.shippingFee)}", fontSize = 11.sp)
                        }
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total (Inc. PPN)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Rp ${FibertechRepository.formatRupiah(grandVal)}", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = FiberNavyPrimary)
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Termin 1 (DP 50%)", fontSize = 10.sp, color = Color.DarkGray)
                        Text("Rp ${FibertechRepository.formatRupiah(grandVal / 2)}", fontSize = 10.sp, color = Color.DarkGray)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Termin 2 (Pelunasan 50%)", fontSize = 10.sp, color = Color.DarkGray)
                        Text("Rp ${FibertechRepository.formatRupiah(grandVal - (grandVal / 2))}", fontSize = 10.sp, color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Demikian surat penawaran harga ini kami sampaikan, untuk info lanjut bisa menghubungi kami. Atas perhatian dan kerja samanya kami ucapkan terimakasih.",
                fontSize = 11.sp,
                color = Color(0xFF334155),
                lineHeight = 14.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Terms & Stamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text("KETERANGAN", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    Spacer(modifier = Modifier.height(4.dp))
                    val terms = listOf(
                        "1. Harga no PPN",
                        "2. Harga tidak terkait dan dapat berubah sewaktu - waktu",
                        "3. SISTEM PEMBAYARAN",
                        "   - Pembayaran 50% sebagai DP (Down Payment)",
                        "   - Pembayaran 50% Barang siap kirim",
                        "   - Pembayaran 0% Finising Sebelum akan dilakukan test rendam",
                        "4. Pembayaran dapat ditransfer ke :",
                        "   - Bank BCA No. Rek : 5250372525 a/n Eka Kusmadewi, cab. Ratu Plaza",
                        "5. Biaya kuli/preman bukan menjadi tanggung jawab kami.",
                        "6. Garansi kebocoran 15 Hari",
                        "7. Harga tidak termasuk penurunan barang di lokasi dengan forklift atau sejenisnya.",
                        "8. Penawaran harga berlaku 5 hari sejak diterbitkan.",
                        "9. Pengetesan Panel Tank pengadaan air dari pihak pembeli.",
                        "10. Barang yang sudah diterima tetap menjadi milik penjual sepenuhnya sebelum pembayaran dilunasi 100%"
                    )
                    terms.forEach { term ->
                        Text(
                            text = term,
                            fontSize = 8.5.sp,
                            color = Color(0xFF475569),
                            lineHeight = 11.sp,
                            style = androidx.compose.ui.text.TextStyle(
                                fontStyle = if (term.startsWith("   -") || term.startsWith("1.") || term.startsWith("2.") || term.startsWith("3.") || term.startsWith("4.") || term.startsWith("5.") || term.startsWith("6.") || term.startsWith("7.") || term.startsWith("8.") || term.startsWith("9.") || term.startsWith("10.")) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hormat kami ,", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .size(width = 90.dp, height = 50.dp)
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFFFFB74D), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = Color(0xFFD32F2F),
                                shape = RoundedCornerShape(3.dp),
                                modifier = Modifier.padding(1.dp)
                            ) {
                                Text("MATERAI TEMPEL", fontSize = 6.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 3.dp))
                            }
                            Text("BIORITECH", fontSize = 7.5.sp, color = Color(0xFF01579B), fontWeight = FontWeight.ExtraBold)
                            Text("SEAL APPROVED", fontSize = 6.sp, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("(PT. MANDIRI UTAMA FIBERTECH)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF0288D1), Color(0xFF00A8E8), Color(0xFF0288D1))),
                        RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Text("TANGKI CYLINDER", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("•", color = Color.White, fontSize = 8.sp)
                    Text("TOILET PORTABLE", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("•", color = Color.White, fontSize = 8.sp)
                    Text("TANGKI PANEL FRP", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("•", color = Color.White, fontSize = 8.sp)
                    Text("ROOF SHEET", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun shareInvoice(context: Context, invoice: InvoiceEntity) {
    val shareText = """
        *PT. MANDIRI UTAMA FIBERTECH*
        *SURAT PENAWARAN HARGA & INVOICE*
        ------------------------------------
        No. Ref: ${invoice.invoiceNumber}
        Tanggal: ${invoice.dateFormatted}
        
        Kepada Yth: ${invoice.clientCompany}
        Up. Bpk: ${invoice.clientName}
        
        *Spesifikasi Pesanan:*
        1. ${invoice.productName}
           - Kapasitas: ${invoice.capacityLiters} Liter
           - Qty: ${invoice.quantity} Unit
           - Harga Satuan: Rp ${FibertechRepository.formatRupiah(invoice.unitPrice)}
           - Total: Rp ${FibertechRepository.formatRupiah(invoice.totalPrice)}
        
        *Ringkasan Transaksi:*
        - Subtotal: Rp ${FibertechRepository.formatRupiah(invoice.totalPrice)}
        - Ongkir: Rp ${FibertechRepository.formatRupiah(invoice.shippingFee)}
        - *Grand Total: Rp ${FibertechRepository.formatRupiah(invoice.grandTotal)}*
        
        *Terbilang:*
        ${invoice.terbilang}
        
        *Rekening Pembayaran:*
        Bank BCA No. Rek: 5250372525 a/n Eka Kusmadewi (cab. Ratu Plaza)
        
        Sistem Pembayaran:
        - DP 50% saat PO disetujui
        - Pelunasan 50% barang siap kirim
        
        PT. Mandiri Utama Fibertech - Quality Fiberglass Engineering
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Invoice ${invoice.invoiceNumber} - PT Mandiri Utama Fibertech")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan Invoice Via"))
}

fun printInvoice(context: Context, invoice: InvoiceEntity) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? android.print.PrintManager
    val jobName = "Invoice_${invoice.invoiceNumber.replace('/', '_')}"
    
    val webView = android.webkit.WebView(context).apply {
        webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                val printAdapter = createPrintDocumentAdapter(jobName)
                printManager?.print(jobName, printAdapter, android.print.PrintAttributes.Builder().build())
            }
        }
        val htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="utf-8">
            <style>
                body { font-family: 'Helvetica Neue', Arial, sans-serif; margin: 25px; color: #0f172a; font-size: 13px; }
                .header-table { width: 100%; border-bottom: 3px solid #0288d1; padding-bottom: 8px; margin-bottom: 12px; }
                .company-title { font-size: 16px; font-weight: bold; color: #0f172a; }
                .ref-table { width: 100%; margin-bottom: 15px; }
                table.items { width: 100%; border-collapse: collapse; margin-top: 10px; }
                table.items th, table.items td { border: 1px solid #000; padding: 6px 8px; text-align: left; font-size: 12px; }
                table.items th { background-color: #f1f5f9; text-align: center; }
                .terbilang-box { border: 1px solid #94a3b8; color: #d32f2f; font-weight: bold; font-style: italic; padding: 6px 10px; font-size: 11px; margin-top: 8px; width: 55%; float: left; }
                .summary-table { width: 40%; float: right; border-collapse: collapse; margin-top: 8px; }
                .summary-table td { border: 1px solid #000; padding: 4px 8px; font-size: 12px; }
                .clear { clear: both; }
                .footer { margin-top: 20px; font-size: 10px; color: #334155; }
                .signature-box { float: right; width: 35%; text-align: center; margin-top: 15px; }
                .stamp { border: 1px solid #ffb74d; background-color: #fff3e0; padding: 6px; width: 90px; margin: 5px auto; text-align: center; }
            </style>
            </head>
            <body>
                <table class="header-table">
                    <tr>
                        <td>
                            <span style="color:#01579b; font-weight:bold; font-size:14px;">[BIORITECH]</span>
                            <span style="background-color:#d32f2f; color:#fff; padding:2px 6px; font-weight:bold; font-size:12px;">MANDIRI FIBREGLASS</span><br>
                            <small style="color:#0288d1; font-weight:bold;">HIGH QUALITY FIBERGLASS CONCRETE FOR INDUSTRIES</small>
                        </td>
                        <td style="text-align: right;">
                            <span class="company-title">PT. MANDIRI UTAMA FIBERTECH</span><br>
                            Jln. Raya Gintung No. 21a, Bogor - Jawa Barat<br>
                            mandiriutamafibertech@gmail.com
                        </td>
                    </tr>
                </table>

                <table class="ref-table">
                    <tr>
                        <td>
                            <b>Kepada Yth.</b><br>
                            <b>${invoice.clientCompany}</b><br>
                            Up. Bpk. ${invoice.clientName}
                        </td>
                        <td style="text-align: right;">
                            Tanggal: <b>${invoice.dateFormatted}</b><br>
                            Perihal: <b>${invoice.subject}</b><br>
                            No Ref: <b>${invoice.invoiceNumber}</b>
                        </td>
                    </tr>
                </table>

                <p>Dengan Hormat,<br>Bersama dengan ini kami bermaksud untuk mengajukan penawaran harga produk - produk fiberglass, dengan spesifikasi sebagai berikut :</p>

                <table class="items">
                    <thead>
                        <tr>
                            <th style="width:5%">No.</th>
                            <th style="width:45%">NAMA BARANG</th>
                            <th style="width:12%">KAP/L</th>
                            <th style="width:8%">QTY</th>
                            <th style="width:15%">HARGA@</th>
                            <th style="width:15%">JUMLAH</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td style="text-align:center">1.</td>
                            <td><b>${invoice.productName}</b></td>
                            <td style="text-align:center">${invoice.capacityLiters}</td>
                            <td style="text-align:center">${invoice.quantity}</td>
                            <td style="text-align:right">${FibertechRepository.formatRupiah(invoice.unitPrice)}</td>
                            <td style="text-align:right"><b>Rp ${FibertechRepository.formatRupiah(invoice.totalPrice)}</b></td>
                        </tr>
                    </tbody>
                </table>

                <div class="terbilang-box">${invoice.terbilang}</div>
                
                <table class="summary-table">
                    <tr><td>TOTAL</td><td style="text-align:right"><b>Rp ${FibertechRepository.formatRupiah(invoice.totalPrice)}</b></td></tr>
                    <tr><td>Ongkir</td><td style="text-align:right">Rp ${FibertechRepository.formatRupiah(invoice.shippingFee)}</td></tr>
                    <tr><td><b>Grand Total</b></td><td style="text-align:right"><b>Rp ${FibertechRepository.formatRupiah(invoice.grandTotal)}</b></td></tr>
                </table>

                <div class="clear"></div>

                <p style="font-size:11px; margin-top:15px;">Demikian surat penawaran harga ini kami sampaikan, untuk info lanjut bisa menghubungi kami. Atas perhatian dan kerja samanya kami ucapkan terimakasih.</p>

                <div class="footer">
                    <div style="float:left; width:62%; font-size:10px; line-height:1.3;">
                        <b>KETERANGAN:</b><br>
                        1. Harga no PPN<br>
                        2. Harga tidak terkait dan dapat berubah sewaktu - waktu<br>
                        3. SISTEM PEMBAYARAN:<br>
                        &nbsp;&nbsp;&nbsp;- Pembayaran 50% sebagai DP (Down Payment)<br>
                        &nbsp;&nbsp;&nbsp;- Pembayaran 50% Barang siap kirim<br>
                        &nbsp;&nbsp;&nbsp;- Pembayaran 0% Finising Sebelum akan dilakukan test rendam<br>
                        4. Pembayaran dapat ditransfer ke :<br>
                        &nbsp;&nbsp;&nbsp;- Bank BCA No. Rek : 5250372525 a/n Eka Kusmadewi, cab. Ratu Plaza<br>
                        5. Biaya kuli/preman bukan menjadi tanggung jawab kami.<br>
                        6. Garansi kebocoran 15 Hari<br>
                        7. Harga tidak termasuk penurunan barang di lokasi dengan forklift atau sejenisnya.<br>
                        8. Penawaran harga berlaku 5 hari sejak diterbitkan.<br>
                        9. Pengetesan Panel Tank pengadaan air dari pihak pembeli.<br>
                        10. Barang yang sudah diterima tetap menjadi milik penjual sepenuhnya sebelum pembayaran dilunasi 100%
                    </div>
                    <div class="signature-box">
                        Hormat kami,<br>
                        <div class="stamp">
                            <small style="color:#d32f2f; font-weight:bold;">MATERAI TEMPEL</small><br>
                            <b style="color:#01579b;">BIORITECH</b><br>
                            <small style="color:#64748b;">SEAL APPROVED</small>
                        </div>
                        <b>(PT. MANDIRI UTAMA FIBERTECH)</b>
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
        loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }
}


@Composable
fun PdfInvoiceDialog(
    order: OrderEntity,
    onDismiss: () -> Unit
) {
    var isDownloaded by remember { mutableStateOf(false) }
    val invoice = remember(order) { InvoiceEntity.fromOrder(order) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { isDownloaded = true },
                colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isDownloaded) "Tersimpan ke Dokumen" else "Simpan PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Color.Gray)
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pratinjau Surat Penawaran (Draft PO)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FiberNavyPrimary
                ) {
                    Text(
                        text = "PO DRAFT PREVIEW",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                OfficialInvoiceDocument(invoice = invoice)
            }
        }
    )
}

@Composable
fun OrderDetailScreen(
    viewModel: FibertechViewModel,
    orderId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val orders by viewModel.allOrders.collectAsState()
    val order = orders.find { it.id == orderId } ?: orders.firstOrNull()

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var uploadType by remember { mutableStateOf("DP") } // "DP", "PELUNASAN", "BAST"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        if (order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PostAdd, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Belum Ada Pengajuan Pesanan (PO)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Belum ada pengajuan pesanan (PO). Buat penawaran melalui Kalkulator atau Katalog.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.TankCalculator) },
                        colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Buka Kalkulator Estimasi", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val isDraftOrReview = order.status == "DRAFT" || order.status == "Draf" || order.status == "PENDING_REVIEW" || order.status == "Review"
            val isApprovalPhase = order.status == "WAITING_APPROVAL" || order.status == "DISETUJUI" || order.status == "APPROVED" || order.status == "Approval"
            val isFabricationPhase = (order.status == "FABRICATION" || order.status == "PROSES_PABRIKASI" || order.status == "Pabrikasi")
            val isShipping = order.status == "SHIPPING" || order.status == "Dalam Pengiriman" || order.status == "Kirim"
            val isDiterima = order.status == "Diterima" || order.status == "RECEIVED"

            val isCash100 = order.paymentScheme.contains("CASH", ignoreCase = true) ||
                            order.paymentScheme.contains("PEMBAYARAN_PENUH", ignoreCase = true) ||
                            order.finalPaymentAmount <= 0L

            val currentUser by viewModel.currentUser.collectAsState()
            val rawRole = currentUser?.role ?: "SALES"
            val isManager = rawRole.equals("manager", ignoreCase = true) || rawRole.equals("manajer", ignoreCase = true)
            val isWarehouse = rawRole.equals("gudang", ignoreCase = true) || rawRole.equals("warehouse", ignoreCase = true)
            val isClient = !isManager && !isWarehouse

            val isWaitingDpVerification = order.dpPaymentStatus == "WAITING_VERIFICATION" || (isApprovalPhase && (order.paymentStatus == "MENUNGGU_VERIFIKASI" || order.paymentStatus == "WAITING_VERIFICATION"))
            val isWaitingFinalVerification = order.finalPaymentStatus == "WAITING_VERIFICATION" || (isFabricationPhase && (order.paymentStatus == "MENUNGGU_VERIFIKASI" || order.paymentStatus == "WAITING_VERIFICATION"))

            val isNeedsDpUpload = isApprovalPhase && !isWaitingDpVerification && (order.dpPaymentStatus == "UNPAID" || order.dpPaymentStatus == "REJECTED" || order.paymentStatus == "BELUM_BAYAR" || order.paymentStatus == "UNPAID")
            val isNeedsFinalUpload = (isFabricationPhase || isShipping) && !isWaitingFinalVerification && order.paymentScheme != "PEMBAYARAN_PENUH" && order.finalPaymentStatus != "VERIFIED" && (order.finalPaymentStatus == "UNPAID" || order.finalPaymentStatus == "REJECTED")

            val hasBottomButton = isClient && (isShipping || isNeedsDpUpload || isNeedsFinalUpload || isWaitingDpVerification || isWaitingFinalVerification || isDiterima)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (hasBottomButton) 80.dp else 0.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Navigation Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.MainDashboard) },
                            modifier = Modifier.background(Color(0xFFF1F5F9), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = FiberNavyPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Detail Pesanan ${order.id}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = FiberNavyDark
                            )
                            Text(
                                text = order.clientCompany,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Summary & Status Progress Card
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
                                    text = order.id,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = FiberNavyPrimary
                                )
                                StatusBadge(status = order.status)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = order.productType,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = FiberNavyDark
                            )
                            Text(
                                text = order.dimensionsSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF64748B)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OrderStepProgress(status = order.status)
                        }
                    }

                    // TUGAS 1.1: Kotak Informasi Pasif Jika Status Draf / Review
                    if (isDraftOrReview) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF3C7),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Penawaran sedang ditinjau oleh admin PT Mandiri Utama Fibertech. Tombol konfirmasi pembayaran akan aktif setelah status menjadi Approval.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    // TUGAS 1.2 & 1.3: Lencana Kuning "Menunggu Verifikasi oleh Admin"
                    if (isWaitingDpVerification || isWaitingFinalVerification) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF3C7),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isWaitingDpVerification) "Menunggu Verifikasi Pembayaran oleh Admin" else "Menunggu Verifikasi Pelunasan oleh Admin",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. KARTU RINCIAN PEMBAYARAN B2B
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Skema & Status Pembayaran B2B",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FiberNavyDark
                                    )
                                }

                                val (payColor, payBg, payText) = when {
                                    isApprovalPhase && (order.dpPaymentStatus == "UNPAID" || order.paymentStatus == "BELUM_BAYAR") -> Triple(FiberRed, Color(0xFFFFEBEE), if (isCash100) "Menunggu Pembayaran (100%)" else "Menunggu Pembayaran DP")
                                    isApprovalPhase && (order.dpPaymentStatus == "WAITING_VERIFICATION" || order.paymentStatus == "MENUNGGU_VERIFIKASI") -> Triple(Color(0xFFD97706), Color(0xFFFEF3C7), "Menunggu Verifikasi Manajer")
                                    isApprovalPhase && (order.dpPaymentStatus == "VERIFIED" || order.paymentStatus == "LUNAS") -> Triple(FiberGreen, Color(0xFFDCFCE7), if (isCash100) "Lunas Terverifikasi" else "DP Terverifikasi")
                                    isFabricationPhase && order.finalPaymentStatus == "UNPAID" -> Triple(Color(0xFFD97706), Color(0xFFFEF3C7), "Menunggu Pelunasan (50%)")
                                    isFabricationPhase && order.finalPaymentStatus == "WAITING_VERIFICATION" -> Triple(Color(0xFFD97706), Color(0xFFFEF3C7), "Menunggu Verifikasi Manajer")
                                    isFabricationPhase && order.finalPaymentStatus == "VERIFIED" -> Triple(FiberGreen, Color(0xFFDCFCE7), "Pelunasan Terverifikasi")
                                    order.paymentStatus == "LUNAS" || order.paymentStatus == "VERIFIED" -> Triple(FiberGreen, Color(0xFFDCFCE7), "Lunas (Terverifikasi)")
                                    order.paymentStatus == "MENUNGGU_VERIFIKASI" || order.paymentStatus == "WAITING_VERIFICATION" -> Triple(Color(0xFFD97706), Color(0xFFFEF3C7), "Menunggu Verifikasi Manajer")
                                    else -> Triple(FiberRed, Color(0xFFFFEBEE), "Belum Bayar")
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = payBg,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, payColor.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = payText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = payColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(6.dp))

                            val schemeTitle = if (isCash100) "Pembayaran Penuh / Cash 100%" else "Termin (DP 50% & Pelunasan 50%)"
                            DetailRow("Skema Pembayaran", schemeTitle)

                            if (isCash100) {
                                DetailRow("Nominal Pembayaran (100%)", "Rp ${FibertechRepository.formatRupiah(order.totalPrice)}")
                            } else {
                                val dpVal = if (order.dpAmount > 0) order.dpAmount else (order.totalPrice / 2)
                                val finalVal = order.totalPrice - dpVal
                                DetailRow("Nominal DP (50%)", "Rp ${FibertechRepository.formatRupiah(dpVal)}")
                                DetailRow("Nominal Pelunasan (50%)", "Rp ${FibertechRepository.formatRupiah(finalVal)}")
                            }

                            if (!order.proofAttachmentUrl.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.AttachFile, contentDescription = null, tint = FiberNavyPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "No. Ref Transfer: ${order.proofAttachmentUrl}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FiberNavyDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Detailed Field Card (Project Info)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Business, contentDescription = null, tint = FiberNavyPrimary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Informasi Proyek & Kontak Klien",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = FiberNavyDark
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(6.dp))

                            DetailRow("Nama Klien (PIC)", order.clientName, icon = Icons.Default.Person)
                            DetailRow("Perusahaan / Instansi", order.clientCompany, icon = Icons.Default.Business)
                            DetailRow("Kontak Telepon / WA", order.contactPhone, icon = Icons.Default.Phone)
                            DetailRow("Alamat / Lokasi Proyek", order.projectLocation, icon = Icons.Default.LocationOn)
                            DetailRow("Catatan Admin / Status Lapangan", order.trackingLocation ?: "Dalam Penanganan Pabrik", icon = Icons.Default.TrackChanges)
                            DetailRow("Catatan Spesifikasi", order.notes.ifBlank { "-" }, icon = Icons.Default.Description)

                            if (!isWarehouse) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFE2E8F0))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Calculate, contentDescription = null, tint = FiberNavyPrimary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Rincian Transaksi B2B",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FiberNavyDark
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                                Spacer(modifier = Modifier.height(6.dp))

                                DetailRow("Harga Dasar Pabrikasi + Logistik", "Rp ${FibertechRepository.formatRupiah(order.basePrice)}")
                                DetailRow("Diskon Kontrak B2B", "- Rp ${FibertechRepository.formatRupiah(order.requestedDiscount)}")
                                DetailRow("PPN (11%)", "+ Rp ${FibertechRepository.formatRupiah(order.taxAmount)}")

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE2E8F0))

                                DetailRow("Total Nilai PO Inc. PPN", "Rp ${FibertechRepository.formatRupiah(order.totalPrice)}", isBold = true)
                            }
                        }
                    }

                    if (!isWarehouse) {
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.navigateTo(AppScreen.InvoiceView(order.id)) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pratinjau", color = FiberTeal, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            Button(
                                onClick = { com.example.util.PdfGenerator.generateAndOpenOrderPdf(context, order) },
                                modifier = Modifier.weight(1.2f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FiberTeal)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Unduh PDF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            if (isClient) {
                                Button(
                                    onClick = { viewModel.navigateTo(AppScreen.SupportTickets(order.id)) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
                                ) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("CS Helpdesk", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            } else if (isManager && (isDraftOrReview || isWaitingDpVerification || isWaitingFinalVerification)) {
                                Button(
                                    onClick = { viewModel.navigateTo(AppScreen.ManagerApprovals) },
                                    modifier = Modifier.weight(1.2f).height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberAmber)
                                ) {
                                    Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Portal Approval", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 2. TOMBOL AKSI DINAMIS (CONDITIONAL STICKY BOTTOM BUTTON)
            if (hasBottomButton) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        when {
                            isWaitingDpVerification -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFFEF3C7),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Bukti DP telah dikirim, menunggu verifikasi Manajer",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }

                            isWaitingFinalVerification -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFFEF3C7),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Bukti Pelunasan telah dikirim, menunggu verifikasi Manajer",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }

                            isNeedsDpUpload -> {
                                val buttonLabel = if (order.paymentScheme == "PEMBAYARAN_PENUH") "Konfirmasi Pembayaran 100%" else "Konfirmasi Pembayaran DP"
                                Button(
                                    onClick = {
                                        uploadType = if (order.paymentScheme == "PEMBAYARAN_PENUH") "PEMBAYARAN_PENUH" else "DP"
                                        showUploadDialog = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("upload_dp_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = buttonLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }

                            isNeedsFinalUpload -> {
                                Button(
                                    onClick = {
                                        uploadType = "PELUNASAN"
                                        showUploadDialog = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("upload_pelunasan_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Konfirmasi Pelunasan",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }

                            isShipping -> {
                                Button(
                                    onClick = { showConfirmDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("confirm_delivery_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberGreen),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Konfirmasi Terima Barang (BAST)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }

                            isDiterima -> {
                                Button(
                                    onClick = { viewModel.completeOrder(order.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("complete_order_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberGreen),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Selesaikan Pesanan",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }

                            isFabricationPhase && isWarehouse -> {
                                var showDispatchDialog by remember { mutableStateOf(false) }
                                Button(
                                    onClick = { showDispatchDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("dispatch_shipment_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Proses Pengiriman / Surat Jalan",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                if (showDispatchDialog) {
                                    DispatchSuratJalanDialog(
                                        order = order,
                                        onDismiss = { showDispatchDialog = false },
                                        onConfirmShipment = { suratJalan, armada, sopir, catatan ->
                                            showDispatchDialog = false
                                            viewModel.shipOrderWithSuratJalan(order.id, suratJalan, armada, sopir, catatan) {}
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. DIALOG INPUT NOMOR REFERENSI TRANSFER (TANPA UNGGAH FOTO / FIREBASE STORAGE DISABLED)
            if (showUploadDialog) {
                UploadProofDialog(
                    order = order,
                    proofType = uploadType,
                    onDismiss = { showUploadDialog = false },
                    onUploadConfirmed = { notes, refNumber ->
                        showUploadDialog = false
                        viewModel.uploadPaymentProof(order.id, uploadType, notes, refNumber)
                    }
                )
            }

            // 4. DIALOG KONFIRMASI RECEIVE BAST (INPUT TEXT CATATAN BARANG, TANPA UNGGAH FOTO)
            if (showConfirmDialog) {
                var bastNotes by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showConfirmDialog = false },
                    title = {
                        Text(
                            text = "Konfirmasi Penerimaan Barang (BAST)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                    },
                    text = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Apakah Anda yakin barang telah tiba dan sesuai spesifikasi?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = bastNotes,
                                onValueChange = { bastNotes = it },
                                label = { Text("Catatan Verifikasi BAST (Opsional)") },
                                placeholder = { Text("Contoh: Barang lengkap & lolos uji kebocoran 24 jam") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showConfirmDialog = false
                                val noteStr = if (bastNotes.isNotBlank()) "BAST Ditandatangani: $bastNotes" else "Barang Diterima di Lokasi Proyek & Terverifikasi (BAST Ditandatangani)"
                                viewModel.updateCourierShipping(
                                    order.id,
                                    "RECEIVED",
                                    noteStr
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FiberGreen),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Ya, Konfirmasi BAST", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { showConfirmDialog = false },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Batal", color = FiberNavyDark)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}

@Composable
fun UploadProofDialog(
    order: OrderEntity,
    proofType: String,
    onDismiss: () -> Unit,
    onUploadConfirmed: (notes: String, refNumber: String) -> Unit
) {
    var refNumber by remember { mutableStateOf("") }
    var uploadNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Konfirmasi Pembayaran ${if (proofType == "DP") "DP (50%)" else if (proofType == "PELUNASAN") "Pelunasan" else "Cash 100%"}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Konfirmasi dilakukan melalui input Nomor Referensi Transfer Bank (Tanpa Unggah Foto Storage):",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = refNumber,
                    onValueChange = { refNumber = it },
                    label = { Text("Nomor Referensi Transfer Bank") },
                    placeholder = { Text("Contoh: BCA Ref #99881234") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uploadNotes,
                    onValueChange = { uploadNotes = it },
                    label = { Text("Catatan Bank / Nama Rekening Pengirim") },
                    placeholder = { Text("a/n PT Waskita Karya") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fullRef = "Ref: ${refNumber.ifBlank { "998812" }} (${uploadNotes.ifBlank { "Transfer BCA" }})"
                    onUploadConfirmed(uploadNotes, fullRef)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Kirim Konfirmasi Pembayaran", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Batal")
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = FiberTeal,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isBold) FiberNavyPrimary else FiberNavyDark,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.3f)
        )
    }
}

