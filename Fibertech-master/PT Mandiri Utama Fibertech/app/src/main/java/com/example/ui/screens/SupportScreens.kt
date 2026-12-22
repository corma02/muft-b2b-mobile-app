package com.example.ui.screens

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
import com.example.ui.theme.FiberAmber
import com.example.ui.theme.FiberCyan
import com.example.ui.theme.FiberGreen
import com.example.ui.theme.FiberNavyDark
import com.example.ui.theme.FiberNavyPrimary
import com.example.ui.theme.FiberRed
import com.example.ui.theme.FiberTeal
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.FibertechViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportTicketsScreen(
    viewModel: FibertechViewModel,
    initialOrderId: String = "",
    modifier: Modifier = Modifier
) {
    val tickets by viewModel.clientTickets.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val rawRole = currentUser?.role ?: "SALES"
    val isManager = rawRole.equals("manager", ignoreCase = true) || rawRole.equals("manajer", ignoreCase = true)

    var showCreateDialog by remember { mutableStateOf(initialOrderId.isNotBlank()) }
    var selectedTab by remember { mutableStateOf(0) }

    val filteredTickets = remember(tickets, selectedTab, isManager) {
        if (!isManager) tickets
        else when (selectedTab) {
            0 -> tickets.filter { it.status == "OPEN" }
            1 -> tickets.filter { it.status == "RESOLVED" }
            else -> tickets
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FiberNavyDark,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
                                text = if (isManager) "Kelola Tiket CS & Konsultasi B2B" else "Layanan CS & Tiket Konsultasi",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "PT Mandiri Utama Fibertech",
                                style = MaterialTheme.typography.bodySmall,
                                color = FiberCyan
                            )
                        }
                    }

                    if (!isManager) {
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Buat Tiket", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = FiberTeal.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FiberTeal)
                        ) {
                            Text(
                                text = "Portal Manajer CS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FiberTeal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            if (isManager) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = FiberNavyPrimary
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("OPEN (${tickets.count { it.status == "OPEN" }})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("RESOLVED (${tickets.count { it.status == "RESOLVED" }})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Semua (${tickets.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            // Ticket List
            if (filteredTickets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SupportAgent,
                            contentDescription = null,
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isManager) "Tidak Ada Tiket dalam Kategori Ini" else "Belum Ada Tiket Konsultasi CS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                        Text(
                            text = if (isManager) "Tiket konsultasi dari Klien akan muncul di sini secara real-time." else "Gunakan tombol '+ Buat Tiket' untuk mengajukan pertanyaan teknis tangki custom, kendala PO, atau bantuan BAST.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTickets, key = { it.id }) { ticket ->
                        TicketCardItem(
                            ticket = ticket,
                            onClick = { viewModel.navigateTo(AppScreen.TicketDetail(ticket.id)) }
                        )
                    }
                }
            }
        }

        // Create Ticket Modal Dialog
        if (showCreateDialog) {
            CreateTicketDialog(
                initialOrderId = initialOrderId,
                onDismiss = { showCreateDialog = false },
                onSubmit = { orderId, kategori, subjek, pesanAwal, onError ->
                    viewModel.createSupportTicket(
                        orderId = orderId,
                        kategori = kategori,
                        subjek = subjek,
                        pesanAwal = pesanAwal,
                        onSuccess = { docId ->
                            showCreateDialog = false
                            viewModel.navigateTo(AppScreen.TicketDetail(docId))
                        },
                        onError = { error ->
                            onError(error)
                        }
                    )
                }
            )
        }
    }
}

@Composable
fun TicketCardItem(
    ticket: SupportTicket,
    onClick: () -> Unit
) {
    val (statusColor, statusBg, statusText) = when (ticket.status) {
        "ESCALATED" -> Triple(FiberAmber, Color(0xFFFEF3C7), "ESKALASI MANAJER")
        "RESOLVED" -> Triple(Color.DarkGray, Color(0xFFF1F5F9), "SELESAI")
        else -> Triple(FiberGreen, Color(0xFFDCFCE7), "OPEN")
    }

    val dateFormatted = remember(ticket.updated_at) {
        if (ticket.updated_at != null) {
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(ticket.updated_at)
        } else {
            "Baru saja"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ticket.ticket_id.ifBlank { "TKT-MUFT" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyPrimary
                    )
                    if (ticket.order_id.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Text(
                                text = ticket.order_id,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FiberNavyDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = ticket.subjek,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )

            Text(
                text = ticket.last_message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kategori: ${ticket.kategori}",
                    style = MaterialTheme.typography.labelSmall,
                    color = FiberTeal
                )
                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTicketDialog(
    initialOrderId: String = "",
    onDismiss: () -> Unit,
    onSubmit: (orderId: String, kategori: String, subjek: String, pesanAwal: String, onError: (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var orderId by remember { mutableStateOf(initialOrderId) }
    var kategori by remember { mutableStateOf("Konsultasi Tangki Custom") }
    var subjek by remember { mutableStateOf("") }
    var pesanAwal by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    val categories = listOf(
        "Konsultasi Tangki Custom",
        "Bantuan Pembayaran & PO",
        "Kendala Pengiriman / BAST",
        "Pertanyaan Umum"
    )

    var expandedCategory by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = FiberNavyPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Buat Tiket Konsultasi CS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Tim Customer Service PT Mandiri Utama Fibertech akan menanggapi tiket Anda secara kontekstual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category Selector
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = !expandedCategory }
                ) {
                    OutlinedTextField(
                        value = kategori,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Tiket") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    kategori = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Order ID Field (Optional)
                OutlinedTextField(
                    value = orderId,
                    onValueChange = { orderId = it },
                    label = { Text("Nomor PO / Order ID (Opsional)") },
                    placeholder = { Text("Contoh: PO-MUFT-4821") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Subjek Field
                OutlinedTextField(
                    value = subjek,
                    onValueChange = { subjek = it },
                    label = { Text("Subjek / Judul Pertanyaan *") },
                    placeholder = { Text("Contoh: Konfirmasi Ketebalan Dinding Panel 8mm") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Pesan Awal Field
                OutlinedTextField(
                    value = pesanAwal,
                    onValueChange = { pesanAwal = it },
                    label = { Text("Pesan Awal / Detail Pertanyaan *") },
                    placeholder = { Text("Tuliskan detail keluhan, pertanyaan spesifikasi, atau kendala transaksi Anda...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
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
                    if (subjek.isBlank() || pesanAwal.isBlank() || isSubmitting) return@Button
                    isSubmitting = true
                    onSubmit(orderId, kategori, subjek, pesanAwal) { error ->
                        isSubmitting = false
                        Toast.makeText(context, "Gagal: $error", Toast.LENGTH_LONG).show()
                    }
                },
                enabled = !isSubmitting && subjek.isNotBlank() && pesanAwal.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mengirim...", color = Color.White)
                } else {
                    Text("Kirim Tiket", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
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
fun TicketDetailScreen(
    viewModel: FibertechViewModel,
    ticketDocId: String,
    modifier: Modifier = Modifier
) {
    val ticketId = ticketDocId
    val messages by viewModel.ticketMessages.collectAsState()
    val tickets by viewModel.clientTickets.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val ticket = remember(tickets, ticketId) { tickets.find { it.id == ticketId } }

    var replyText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var showResolveDialog by remember { mutableStateOf(false) }

    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }
    val listState = rememberLazyListState()

    val displayMessages = remember(messages, ticket) {
        if (messages.isNotEmpty()) {
            messages
        } else if (ticket != null && ticket.last_message.isNotBlank()) {
            listOf(
                TicketMessage(
                    id = "init_${ticket.id}",
                    sender_id = ticket.client_id,
                    sender_role = "client",
                    text = ticket.last_message,
                    timestamp = ticket.updated_at
                )
            )
        } else {
            emptyList()
        }
    }

    // 1. Kunci LaunchedEffect HANYA pada ticketId (String ID tiket, BUKAN objek ticket)
    LaunchedEffect(ticketId) {
        viewModel.startObservingTicketMessages(ticketId)
    }

    // 2. Gunakan DisposableEffect untuk membersihkan listener saat keluar dari layar
    DisposableEffect(ticketId) {
        onDispose {
            viewModel.stopObservingTicketMessages()
        }
    }

    // Scroll to bottom when new messages arrive
    LaunchedEffect(displayMessages.size) {
        if (displayMessages.isNotEmpty()) {
            listState.animateScrollToItem(displayMessages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color(0xFFF8FAFC))
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FiberNavyDark,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.SupportTickets()) },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ticket?.subjek ?: "Detail Tiket CS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                            text = ticket?.ticket_id ?: "TKT-MUFT",
                            style = MaterialTheme.typography.bodySmall,
                            color = FiberCyan
                        )
                    }
                }

                if (ticket != null && ticket.status != "RESOLVED") {
                    Button(
                        onClick = { showResolveDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = FiberGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tandai Selesai", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Ticket Info Banner
        ticket?.let { t ->
            Surface(
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val clientNameStr = listOf(t.instansi_klien, t.nama_klien).filter { it.isNotBlank() }.joinToString(" • ")
                        if (clientNameStr.isNotBlank()) {
                            Text(
                                text = "Klien: $clientNameStr",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FiberNavyPrimary
                            )
                        }
                        Text(
                            text = "Kategori: ${t.kategori}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = FiberTeal
                        )
                        if (t.order_id.isNotBlank()) {
                            Text(
                                text = "PO: ${t.order_id}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FiberNavyDark
                            )
                        }
                    }

                    val (statusColor, statusBg, statusText) = when (t.status) {
                        "ESCALATED" -> Triple(FiberAmber, Color(0xFFFEF3C7), "ESKALASI MANAJER")
                        "RESOLVED" -> Triple(Color.DarkGray, Color(0xFFF1F5F9), "SELESAI")
                        else -> Triple(FiberGreen, Color(0xFFDCFCE7), "OPEN")
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Conversation Chat Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(displayMessages, key = { it.id }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    currentUid = currentUid,
                    currentUserRole = currentUser?.role ?: "client",
                    ticketClientName = ticket?.nama_klien?.ifBlank { ticket?.instansi_klien ?: "" } ?: ""
                )
            }
        }

        // Bottom Input or Resolved Banner
        if (ticket?.status == "RESOLVED") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = Color(0xFFF1F5F9),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tiket ini telah ditandai Selesai. Buat tiket baru jika Anda memerlukan bantuan lain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Ketik balasan pesan Anda...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reply_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (replyText.isBlank() || isSending) return@IconButton
                            isSending = true
                            viewModel.sendTicketMessage(ticketDocId, replyText) {
                                replyText = ""
                                isSending = false
                            }
                        },
                        modifier = Modifier
                            .background(FiberNavyPrimary, CircleShape)
                            .size(44.dp),
                        enabled = !isSending && replyText.isNotBlank()
                        ) {
                            if (isSending) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Confirmation Dialog for Resolving Ticket
        if (showResolveDialog) {
            AlertDialog(
                onDismissRequest = { showResolveDialog = false },
                title = { Text("Tandai Tiket Selesai?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FiberNavyDark) },
                text = { Text("Apakah kendala / pertanyaan Anda sudah teratasi? Tiket ini akan ditutup setelah Anda mengonfirmasi.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showResolveDialog = false
                            viewModel.resolveTicket(ticketDocId)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FiberGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Ya, Selesai", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showResolveDialog = false }, shape = RoundedCornerShape(8.dp)) {
                        Text("Batal")
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
}

@Composable
fun ChatBubbleItem(
    message: TicketMessage,
    currentUid: String,
    currentUserRole: String = "client",
    ticketClientName: String = ""
) {
    val viewerIsManager = currentUserRole.equals("manager", ignoreCase = true) ||
                          currentUserRole.equals("manajer", ignoreCase = true) ||
                          currentUserRole == "MANAGER"

    val senderIsManager = message.sender_role.equals("manager", ignoreCase = true) ||
                          message.sender_role.equals("manajer", ignoreCase = true) ||
                          message.sender_role == "MANAGER"

    val isFromCurrentUser = if (viewerIsManager) senderIsManager else (!senderIsManager || message.sender_id == currentUid)

    val dateStr = remember(message.timestamp) {
        if (message.timestamp != null) {
            SimpleDateFormat("HH:mm", Locale("id", "ID")).format(message.timestamp)
        } else {
            "Baru saja"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalAlignment = if (isFromCurrentUser) Alignment.End else Alignment.Start
    ) {
        // Label Identitas Pengirim di Atas Gelembung Chat
        val senderLabel = if (isFromCurrentUser) {
            if (viewerIsManager) "Anda (Manajer)" else "Anda (Klien)"
        } else {
            if (viewerIsManager) {
                "Klien • ${message.sender_name.ifBlank { ticketClientName.ifBlank { "Mitra B2B" } }}"
            } else {
                "Manajer CS • ${message.sender_name.ifBlank { "PT Mandiri Utama Fibertech" }}"
            }
        }

        Text(
            text = senderLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isFromCurrentUser) FiberNavyPrimary else FiberTeal,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        if (isFromCurrentUser) {
            // SISI KANAN - User Saat Ini (Warna Biru Tua #1E3A5F)
            Surface(
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp),
                color = FiberNavyPrimary,
                modifier = Modifier.widthIn(max = 280.dp),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = FiberCyan,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        } else {
            // SISI KIRI - Lawan Bicara (Warna Abu-abu Terang #F1F5F9 dengan Garis Tepi #CBD5E1)
            Surface(
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 4.dp, bottomEnd = 14.dp),
                color = Color(0xFFF1F5F9),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier.widthIn(max = 280.dp),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}
