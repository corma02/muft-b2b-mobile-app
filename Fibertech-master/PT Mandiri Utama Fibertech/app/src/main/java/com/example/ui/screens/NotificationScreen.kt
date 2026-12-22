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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.NotificationEntity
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
fun NotificationScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.notifications.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top Nav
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pusat Notifikasi Real-Time",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = "Pembaruan otomatis status pesanan, stok & approval",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            OutlinedButton(
                onClick = { viewModel.markAllNotificationsRead() },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("mark_all_read_button")
            ) {
                Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp), tint = FiberTeal)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Dibaca", fontSize = 11.sp, color = FiberTeal)
            }
        }

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Tidak ada notifikasi saat ini.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications) { notif ->
                    NotificationCard(
                        notif = notif,
                        onClick = {
                            val refId = notif.referenceId.orEmpty()
                            val orders = viewModel.allOrders.value
                            val validOrderExists = refId.isNotBlank() && orders.any { it.id == refId }
                            when {
                                notif.title.contains("Tiket", ignoreCase = true) || notif.message.contains("tiket", ignoreCase = true) -> {
                                    if (refId.isNotBlank()) {
                                        viewModel.navigateTo(AppScreen.TicketDetail(refId))
                                    } else {
                                        viewModel.navigateTo(AppScreen.SupportTickets())
                                    }
                                }
                                validOrderExists -> viewModel.navigateTo(AppScreen.OrderDetail(refId))
                                notif.category == "APPROVAL" -> viewModel.navigateTo(AppScreen.ManagerApprovals)
                                notif.category == "STOCK" -> viewModel.navigateTo(AppScreen.InventoryLog)
                                notif.category == "ERP" -> viewModel.navigateTo(AppScreen.AuditLogs)
                                refId.startsWith("PO") -> {
                                    val firstId = orders.firstOrNull()?.id
                                    if (firstId != null) {
                                        viewModel.navigateTo(AppScreen.OrderDetail(firstId))
                                    } else {
                                        viewModel.navigateTo(AppScreen.MainDashboard)
                                    }
                                }
                                else -> viewModel.navigateTo(AppScreen.MainDashboard)
                            }
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(30.dp)) }
            }
        }
    }
}

@Composable
fun NotificationCard(
    notif: NotificationEntity,
    onClick: () -> Unit = {}
) {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateStr = sdf.format(Date(notif.timestamp))

    val (icon, color) = when (notif.category) {
        "STOCK" -> Icons.Default.Warning to FiberRed
        "APPROVAL" -> Icons.Default.AssignmentTurnedIn to FiberAmber
        "ERP" -> Icons.Default.CloudDone to FiberTeal
        else -> Icons.Default.LocalShipping to FiberNavyPrimary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.12f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = notif.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.LightGray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notif.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569)
                )

                if (notif.referenceId != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ref ID: ${notif.referenceId}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = FiberTeal
                    )
                }
            }
        }
    }
}
