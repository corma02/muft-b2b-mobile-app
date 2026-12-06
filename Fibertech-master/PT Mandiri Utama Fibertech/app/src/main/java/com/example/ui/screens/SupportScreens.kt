package com.example.ui.screens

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
    var showCreateDialog by remember { mutableStateOf(initialOrderId.isNotBlank()) }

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
                                text = "Layanan CS & Tiket Konsultasi",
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

                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = FiberTeal),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Buat Tiket", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Ticket List
            if (tickets.isEmpty()) {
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
                            text = "Belum Ada Tiket Konsultasi CS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                        Text(
                            text = "Gunakan tombol '+ Buat Tiket' untuk mengajukan pertanyaan teknis tangki custom, kendala PO, atau bantuan BAST.",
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
                    items(tickets, key = { it.id }) { ticket ->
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
                onSubmit = { orderId, kategori, subjek, pesanAwal ->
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
                            // Handled via ViewModel _userMessage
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
    onSubmit: (orderId: String, kategori: String, subjek: String, pesanAwal: String) -> Unit
) {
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
        onDismissRequest = onDismiss,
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
                    if (subjek.isBlank() || pesanAwal.isBlank()) return@Button
                    isSubmitting = true
                    onSubmit(orderId, kategori, subjek, pesanAwal)
                },
                enabled = !isSubmitting && subjek.isNotBlank() && pesanAwal.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Kirim Tiket", color = Color.White, fontWeight = FontWeight.Bold)
                }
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
fun TicketDetailScreen(
    viewModel: FibertechViewModel,
    ticketDocId: String,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.listenTicketMessages(ticketDocId).collectAsState(initial = emptyList())
    val tickets by viewModel.clientTickets.collectAsState()
    val ticket = remember(tickets, ticketDocId) { tickets.find { it.id == ticketDocId } }

    var replyText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var showResolveDialog by remember { mutableStateOf(false) }

    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }
    val listState = rememberLazyListState()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                            Text(
                                text = "Kategori: ${t.kategori}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FiberTeal
                            )
                            if (t.order_id.isNotBlank()) {
                                Text(
                                    text = "Referensi Order: ${t.order_id}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FiberNavyPrimary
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
                items(messages, key = { it.id }) { msg ->
                    ChatBubbleItem(message = msg, currentUid = currentUid)
                }
            }

            // Bottom Input or Resolved Banner
            if (ticket?.status == "RESOLVED") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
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
                    modifier = Modifier.fillMaxWidth(),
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
}

@Composable
fun ChatBubbleItem(
    message: TicketMessage,
    currentUid: String
) {
    val isClientSender = message.sender_role == "client" || message.sender_id == currentUid

    val dateStr = remember(message.timestamp) {
        if (message.timestamp != null) {
            SimpleDateFormat("HH:mm", Locale("id", "ID")).format(message.timestamp)
        } else {
            "Baru saja"
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isClientSender) Arrangement.End else Arrangement.Start
    ) {
        if (isClientSender) {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp),
                color = FiberNavyPrimary,
                modifier = Modifier.widthIn(max = 280.dp)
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
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, FiberTeal.copy(alpha = 0.3f)),
                shadowElevation = 1.dp,
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (message.sender_role == "manager") FiberAmber.copy(alpha = 0.15f) else FiberTeal.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (message.sender_role == "manager") "Manajer Fibertech" else "CS Admin Fibertech",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (message.sender_role == "manager") FiberAmber else FiberTeal,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = FiberNavyDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}
