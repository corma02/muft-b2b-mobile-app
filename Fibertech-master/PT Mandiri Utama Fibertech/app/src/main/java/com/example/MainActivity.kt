package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.data.database.AppDatabase
import com.example.data.repository.FibertechRepository
import com.example.ui.screens.CreateQuotationScreen
import com.example.ui.screens.ExecutiveDashboardScreen
import com.example.ui.screens.InvoiceScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainDashboardScreen
import com.example.ui.screens.ManagerApprovalScreen
import com.example.ui.screens.NotificationScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ProductCatalogScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.StockOpnameScreen
import com.example.ui.screens.TankCalculatorScreen
import com.example.ui.screens.WarehouseInventoryScreen
import com.example.ui.theme.FibertechTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.FibertechViewModel
import com.example.ui.viewmodel.FibertechViewModelFactory

import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.statusBarsPadding

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Aktifkan Edge-to-Edge display untuk kerapian Status Bar
        enableEdgeToEdge()

        // Inisialisasi Room Database, Repository, dan ViewModel
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FibertechRepository(
            userDao = database.userDao(),
            orderDao = database.orderDao(),
            stockDao = database.stockDao(),
            notificationDao = database.notificationDao(),
            invoiceDao = database.invoiceDao()
        )
        val viewModelFactory = FibertechViewModelFactory(repository)
        val viewModel: FibertechViewModel by viewModels { viewModelFactory }

        // Set Jetpack Compose UI dengan padding Status Bar otomatis
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            FibertechTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FibertechApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun FibertechApp(viewModel: FibertechViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val context = LocalContext.current
    var backPressedTime by remember { mutableStateOf(0L) }

    // Double Back Press to Exit on Root Screen
    BackHandler(enabled = currentScreen is AppScreen.MainDashboard || currentScreen is AppScreen.Login) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - backPressedTime < 2000) {
            (context as? ComponentActivity)?.finish()
        } else {
            backPressedTime = currentTime
            Toast.makeText(context, "Tekan sekali lagi untuk keluar dari aplikasi", Toast.LENGTH_SHORT).show()
        }
    }

    // Intercept Back Press on Sub-screens to return to MainDashboard
    BackHandler(enabled = currentScreen !is AppScreen.MainDashboard && currentScreen !is AppScreen.Login) {
        viewModel.navigateTo(AppScreen.MainDashboard)
    }

    when (val screen = currentScreen) {
        is AppScreen.Login -> LoginScreen(viewModel = viewModel)
        is AppScreen.Register -> RegisterScreen(viewModel = viewModel)
        is AppScreen.MainDashboard -> MainDashboardScreen(viewModel = viewModel)
        is AppScreen.TankCalculator -> TankCalculatorScreen(viewModel = viewModel)
        is AppScreen.ProductCatalog -> ProductCatalogScreen(viewModel = viewModel)
        is AppScreen.CreateQuotation -> CreateQuotationScreen(
            viewModel = viewModel,
            initialResult = screen.initialResult,
            selectedProduct = screen.selectedProduct,
            selectedVariant = screen.selectedVariant
        )
        is AppScreen.OrderDetail -> OrderDetailScreen(viewModel = viewModel, orderId = screen.orderId)
        is AppScreen.InvoiceView -> InvoiceScreen(viewModel = viewModel, orderId = screen.orderId)
        is AppScreen.InventoryLog -> WarehouseInventoryScreen(viewModel = viewModel)
        is AppScreen.StockOpname -> StockOpnameScreen(viewModel = viewModel)
        is AppScreen.ManagerApprovals -> ManagerApprovalScreen(viewModel = viewModel)
        is AppScreen.ExecutiveAnalytics -> ExecutiveDashboardScreen(viewModel = viewModel)
        is AppScreen.Notifications -> NotificationScreen(viewModel = viewModel)
        is AppScreen.AuditLogs -> com.example.ui.screens.AuditLogsScreen(viewModel = viewModel)
        is AppScreen.SupportTickets -> com.example.ui.screens.SupportTicketsScreen(viewModel = viewModel, initialOrderId = screen.initialOrderId)
        is AppScreen.TicketDetail -> com.example.ui.screens.TicketDetailScreen(viewModel = viewModel, ticketDocId = screen.ticketDocId)
        is AppScreen.WarehouseFabrication -> com.example.ui.screens.WarehouseFabricationScreen(viewModel = viewModel)
        is AppScreen.WarehouseShipping -> com.example.ui.screens.WarehouseShippingScreen(viewModel = viewModel)
        is AppScreen.WarehouseStock -> com.example.ui.screens.WarehouseStockScreen(viewModel = viewModel, initialFilter = screen.initialFilter)
        is AppScreen.WarehouseMutations -> com.example.ui.screens.WarehouseMutationScreen(viewModel = viewModel)
    }
}
