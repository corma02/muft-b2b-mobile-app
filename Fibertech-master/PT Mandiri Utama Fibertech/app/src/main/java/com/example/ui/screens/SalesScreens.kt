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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wc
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.ProductCatalogItem
import com.example.data.model.ProductVariant
import com.example.data.model.TankCalculationResult
import com.example.data.repository.FibertechRepository
import com.example.ui.theme.FiberAmber
import com.example.ui.theme.FiberCyan
import com.example.ui.theme.FiberGreen
import com.example.ui.theme.FiberNavyDark
import com.example.ui.theme.FiberNavyPrimary
import com.example.ui.theme.FiberTeal
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.FibertechViewModel

@Composable
fun TankCalculatorScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    val lengthStr by viewModel.calcLength.collectAsState()
    val widthStr by viewModel.calcWidth.collectAsState()
    val heightStr by viewModel.calcHeight.collectAsState()
    val calcRegionStr by viewModel.calcRegion.collectAsState()
    val calcAddressStr by viewModel.calcAddress.collectAsState()
    val result by viewModel.calculationResult.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isInternalSales = currentUser?.role == "SALES"

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Bar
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
            Column {
                Text(
                    text = "Kalkulator Estimasi Tangki FRP",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = if (isInternalSales) "Hitung volume, BOM panel SMC, & estimasi harga otomatis" else "Hitung volume, pengiriman & total estimasi harga",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preset Dimension Quick Buttons
        Text(
            text = "Ukuran Standar Proyek (Pilihan Cepat):",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PresetButton("3x2x2m (12k L)", modifier = Modifier.weight(1f)) {
                viewModel.calcLength.value = "3.0"
                viewModel.calcWidth.value = "2.0"
                viewModel.calcHeight.value = "2.0"
                viewModel.calculateTank()
            }
            PresetButton("4x3x2.5m (30k L)", modifier = Modifier.weight(1f)) {
                viewModel.calcLength.value = "4.0"
                viewModel.calcWidth.value = "3.0"
                viewModel.calcHeight.value = "2.5"
                viewModel.calculateTank()
            }
            PresetButton("5x4x3m (60k L)", modifier = Modifier.weight(1f)) {
                viewModel.calcLength.value = "5.0"
                viewModel.calcWidth.value = "4.0"
                viewModel.calcHeight.value = "3.0"
                viewModel.calculateTank()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dimension Inputs Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = FiberTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Input Dimensi Tangki Modular (Meter)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DimensionInput(
                        label = "Panjang (P)",
                        value = lengthStr,
                        modifier = Modifier.weight(1f),
                        testTag = "input_length"
                    ) {
                        viewModel.calcLength.value = it
                        viewModel.calculateTank()
                    }

                    DimensionInput(
                        label = "Lebar (L)",
                        value = widthStr,
                        modifier = Modifier.weight(1f),
                        testTag = "input_width"
                    ) {
                        viewModel.calcWidth.value = it
                        viewModel.calculateTank()
                    }

                    DimensionInput(
                        label = "Tinggi (T)",
                        value = heightStr,
                        modifier = Modifier.weight(1f),
                        testTag = "input_height"
                    ) {
                        viewModel.calcHeight.value = it
                        viewModel.calculateTank()
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PERBAIKAN ALUR PENGIRIMAN: Logistics & Shipping Address Estimator Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, tint = FiberTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Estimasi Biaya Logistik & Alamat Pengiriman",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyDark
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Pilih Wilayah Tujuan Proyek:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                val regions = listOf(
                    "Jabodetabek & Jawa Barat",
                    "Jawa Tengah & Jawa Timur",
                    "Sumatera / Kalimantan / Sulawesi",
                    "Papua & Indonesia Timur"
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(regions) { r ->
                        FilterChip(
                            selected = calcRegionStr == r,
                            onClick = {
                                viewModel.calcRegion.value = r
                                viewModel.calculateTank()
                            },
                            label = { Text(r, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FiberNavyPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = calcAddressStr,
                    onValueChange = {
                        viewModel.calcAddress.value = it
                        viewModel.calculateTank()
                    },
                    label = { Text("Alamat Lengkap Proyek (Kota/Kabupaten)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calculation Results Card
        result?.let { calc ->
            val totalIncLogistics = calc.estimatedTotal + calc.estimatedShippingFee

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, FiberCyan.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Header with Total Price
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(FiberNavyDark, FiberNavyPrimary)),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Estimasi (Pabrikasi + Logistik)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FiberCyan
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = FiberAmber
                                ) {
                                    Text(
                                        text = "B2B Standard",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Rp ${FibertechRepository.formatRupiah(totalIncLogistics)}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = "*Sudah termasuk estimasi logistik pengiriman ${calc.targetRegion}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metrics Grid (Volume & Panels)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            title = "Volume Air",
                            value = "${String.format("%.1f", calc.volumeM3)} m³",
                            subtitle = "${FibertechRepository.formatRupiah(calc.volumeLiters)} Liter",
                            icon = Icons.Default.WaterDrop,
                            color = FiberCyan,
                            modifier = Modifier.weight(1f)
                        )

                        MetricCard(
                            title = "Kebutuhan Modul",
                            value = "${calc.totalPanels} Panel",
                            subtitle = "Modul 1x1m SMC",
                            icon = Icons.Default.Layers,
                            color = FiberTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // CONDITIONAL RENDERING OF BOM (Bill of Materials)
                    // If Internal Sales -> render detailed BOM breakdown (panel, frame, labor, logistics).
                    // If Client (Klien) -> render only high-level summary (Dimensi, Volume, Spesifikasi Umum, Logistik, Total).
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (isInternalSales) {
                                Text(
                                    text = "Rincian BOM & Biaya Manufaktur (Akses Sales):",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = FiberNavyDark
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                BreakdownRow("Panel Dinding Keliling (Side Wall)", "${calc.sidePanels} Pcs")
                                BreakdownRow("Panel Dasar / Lantai (Bottom Panel)", "${calc.bottomPanels} Pcs")
                                BreakdownRow("Panel Atap / Cover (Roof Panel)", "${calc.roofPanels} Pcs")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFCBD5E1))
                                BreakdownRow("Biaya Panel FRP SMC @Rp 1.450k", "Rp ${FibertechRepository.formatRupiah(calc.panelCost)}")
                                BreakdownRow("Rangka Skid UNP & Tie Rod SS 304", "Rp ${FibertechRepository.formatRupiah(calc.frameCost)}")
                                BreakdownRow("Jasa Perakitan, Sealant & Hidrotes", "Rp ${FibertechRepository.formatRupiah(calc.laborCost)}")
                                BreakdownRow("Estimasi Biaya Logistik (${calc.targetRegion})", "Rp ${FibertechRepository.formatRupiah(calc.estimatedShippingFee)}")
                            } else {
                                Text(
                                    text = "Spesifikasi Umum Tangki FRP (Akses Klien):",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = FiberNavyDark
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                BreakdownRow("Dimensi Tangki (P x L x T)", "${calc.length}m x ${calc.width}m x ${calc.height}m")
                                BreakdownRow("Kapasitas Air", "${FibertechRepository.formatRupiah(calc.volumeLiters)} Liter (${String.format("%.1f", calc.volumeM3)} m³)")
                                BreakdownRow("Material & Standard", "Sheet Moulding Compound (SMC) SNI & ISO 9001")
                                BreakdownRow("Fitur Keamanan", "Food & Chemical Grade (Anti-Lumut & Anti-Bakteri)")
                                BreakdownRow("Garansi Kebocoran", "10 Tahun Garansi Manufaktur Official")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFCBD5E1))
                                BreakdownRow("Estimasi Logistik Wilayah", "${calc.targetRegion} (Rp ${FibertechRepository.formatRupiah(calc.estimatedShippingFee)})")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // CTA to convert to quotation draft
                    Button(
                        onClick = {
                            viewModel.navigateTo(
                                AppScreen.CreateQuotation(calc)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("convert_to_quotation_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FiberTeal)
                    ) {
                        Icon(Icons.Default.PostAdd, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Konversi ke Draf Penawaran (PO)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PresetButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = FiberNavyPrimary
            )
        }
    }
}

@Composable
fun DimensionInput(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    testTag: String,
    onValueChange: (String) -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = FiberNavyPrimary,
                unfocusedLabelColor = Color.DarkGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp)
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = FiberNavyDark
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Black)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = FiberNavyDark)
    }
}

@Composable
fun ProductCatalogScreen(
    viewModel: FibertechViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        "Semua",
        "Water Storage System",
        "Waste Water Treatment",
        "Sanitation & Mobile Units",
        "Industrial Tanks",
        "Coating & Protection Service"
    )

    val filteredProducts = remember(selectedCategory, searchQuery) {
        viewModel.catalogProducts.filter { item ->
            val matchesCategory = if (selectedCategory == "Semua") true else item.category == selectedCategory
            val matchesSearch = if (searchQuery.isBlank()) true else {
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.subtitle.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true) ||
                item.specifications.any { it.contains(searchQuery, ignoreCase = true) }
            }
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top Bar Header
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
                    text = "Katalog Produk Manufaktur FRP",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = "PT Mandiri Utama Fibertech - Standard SNI & ISO",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
        }

        // Search Bar (Bilah Pencarian Produk & SNI)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari produk, spesifikasi, atau kode SNI...", fontSize = 13.sp, color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FiberTeal) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Bersihkan", tint = Color.Gray)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Horizontal Category Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FiberNavyPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Product List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredProducts) { item ->
                ProductCatalogCard(
                    product = item,
                    onEstimate = {
                        viewModel.navigateTo(AppScreen.TankCalculator)
                    },
                    onOrderQuotation = { product, variant ->
                        viewModel.navigateTo(
                            AppScreen.CreateQuotation(
                                selectedProduct = product,
                                selectedVariant = variant
                            )
                        )
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun ProductCatalogCard(
    product: ProductCatalogItem,
    onEstimate: () -> Unit,
    onOrderQuotation: (ProductCatalogItem, ProductVariant?) -> Unit
) {
    var showSpecsModal by remember { mutableStateOf(false) }
    var showVariantModal by remember { mutableStateOf(false) }
    var selectedVariant by remember { mutableStateOf(product.variants.firstOrNull()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Visual Graphic Header / Schematic Illustration Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(FiberNavyDark, FiberNavyPrimary, Color(0xFF132B45))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FiberCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (product.id) {
                                        "PROD-FRP-BIO-SEPTIC" -> Icons.Default.Biotech
                                        "PROD-FRP-TOILET" -> Icons.Default.Wc
                                        "PROD-FRP-CHEM-TANK" -> Icons.Default.Science
                                        "PROD-FRP-LINING" -> Icons.Default.Engineering
                                        else -> Icons.Default.WaterDrop
                                    },
                                    contentDescription = null,
                                    tint = FiberCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = FiberTeal
                            ) {
                                Text(
                                    text = product.category,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "SKEMATIK TEKNIS SNI & ISO 9001",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color.LightGray
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FiberGreen.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, FiberGreen.copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = FiberGreen, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Garansi ${product.warrantyYears} Th",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = product.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = FiberTeal,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Progressive Disclosure: Ringkasan 2 Spesifikasi Utama
                Text(
                    text = "Spesifikasi Utama:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))

                product.specifications.take(2).forEach { spec ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = FiberTeal,
                            modifier = Modifier
                                .size(14.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = spec,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }

                // Tombol Progressive Disclosure Modal
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { showSpecsModal = true }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = FiberNavyPrimary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Lihat Detail Spesifikasi Lengkap & Mutu...",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberNavyPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Pricing Bar & Action Buttons (Seragam "Ajukan Penawaran")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Mulai dari",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Text(
                            text = "Rp ${FibertechRepository.formatRupiah(product.startingPrice)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyPrimary
                        )
                        Text(
                            text = product.unit,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (product.id == "PROD-FRP-ROOF") {
                            OutlinedButton(
                                onClick = onEstimate,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Kalkulator", fontSize = 11.sp)
                            }
                        }

                        Button(
                            onClick = {
                                if (product.variants.isNotEmpty()) {
                                    showVariantModal = true
                                } else {
                                    onOrderQuotation(product, null)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
                        ) {
                            Text("Ajukan Penawaran", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal Progressive Disclosure: Detail Spesifikasi Lengkap & Standar Mutu
    if (showSpecsModal) {
        AlertDialog(
            onDismissRequest = { showSpecsModal = false },
            title = {
                Text(
                    text = "Spesifikasi & Standar Mutu ${product.name}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Standar Bahan & Sertifikasi:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberTeal
                    )
                    Text(
                        text = product.materialSpecs,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Daftar Spesifikasi Lengkap:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    product.specifications.forEach { s ->
                        Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = FiberTeal, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = s, style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Garansi Kebocoran: ${product.warrantyYears} Tahun Garansi Resmi PT Mandiri Utama Fibertech.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FiberGreen
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSpecsModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
                ) {
                    Text("Tutup", color = Color.White)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Modal Varian Kapasitas & Spesifikasi Sebelum Ajukan Penawaran
    if (showVariantModal) {
        AlertDialog(
            onDismissRequest = { showVariantModal = false },
            title = {
                Text(
                    text = "Pilih Varian & Kapasitas ${product.name}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Pilih varian kapasitas yang sesuai kebutuhan proyek Anda:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    product.variants.forEach { variant ->
                        val isSelected = selectedVariant?.name == variant.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedVariant = variant },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) FiberCyan.copy(alpha = 0.12f) else Color(0xFFF8FAFC),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) FiberCyan else Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedVariant = variant },
                                    colors = RadioButtonDefaults.colors(selectedColor = FiberNavyPrimary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = variant.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = FiberNavyDark
                                    )
                                    Text(
                                        text = variant.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "Rp ${FibertechRepository.formatRupiah(variant.price)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FiberNavyPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showVariantModal = false
                        onOrderQuotation(product, selectedVariant)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Lanjutkan ke Form Penawaran", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showVariantModal = false },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Batal")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun CreateQuotationScreen(
    viewModel: FibertechViewModel,
    initialResult: TankCalculationResult? = null,
    selectedProduct: ProductCatalogItem? = null,
    selectedVariant: ProductVariant? = null,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isInternalSales = currentUser?.role == "SALES"

    var clientCompany by remember { mutableStateOf(currentUser?.companyName ?: "PT Waskita Karya (Persero) Tbk") }
    var clientName by remember { mutableStateOf(currentUser?.fullName ?: "Ir. Hendra Gunawan") }
    var phone by remember { mutableStateOf(currentUser?.phoneNumber ?: "+62 812-3456-7890") }

    val defaultLocation = initialResult?.let {
        if (it.projectAddress.isNotBlank()) "${it.projectAddress} (${it.targetRegion})"
        else it.targetRegion
    } ?: "Proyek Pembangunan Gedung Pusat, Jakarta Timur"

    var projectLocation by remember { mutableStateOf(defaultLocation) }

    val defaultProductType = selectedProduct?.name ?: "FRP Modular Roof Tank Heavy Duty"
    var productType by remember { mutableStateOf(defaultProductType) }

    val defaultDim = when {
        selectedVariant != null -> "${selectedVariant.name} (${selectedVariant.description})"
        selectedProduct != null -> selectedProduct.subtitle
        initialResult != null -> "${initialResult.length}m x ${initialResult.width}m x ${initialResult.height}m (${FibertechRepository.formatRupiah(initialResult.volumeLiters)} Liter)"
        else -> "4.0m x 3.0m x 2.0m (24.000 Liter)"
    }

    var dimensionsSummary by remember { mutableStateOf(defaultDim) }

    val defaultBasePrice = when {
        selectedVariant != null -> selectedVariant.price.toString()
        selectedProduct != null -> selectedProduct.startingPrice.toString()
        initialResult != null -> (initialResult.estimatedTotal + initialResult.estimatedShippingFee).toString()
        else -> "52000000"
    }

    var basePriceStr by remember { mutableStateOf(defaultBasePrice) }
    var discountStr by remember { mutableStateOf("0") }
    var paymentScheme by remember { mutableStateOf("TERMIN") } // "TERMIN" or "PEMBAYARAN_PENUH"
    var notes by remember {
        mutableStateOf(
            if (selectedProduct != null) "Pengajuan penawaran resmi untuk produk ${selectedProduct.name} - ${selectedVariant?.name ?: "Standard Unit"}."
            else "Pengajuan penawaran resmi B2B standar PT Mandiri Utama Fibertech."
        )
    }

    val basePrice = basePriceStr.toLongOrNull() ?: 0L

    // CELAH LOGIKA BISNIS FIX:
    // Untuk Sales: Menggunakan input diskon manual jika disetujui (discountStr).
    // Untuk Klien: Diskon ditiadakan (0) pada tahap draf awal. Diskon HANYA boleh diberikan oleh internal perusahaan saat review/approval.
    val discount = if (isInternalSales) (discountStr.toLongOrNull() ?: 0L) else 0L

    val subtotal = (basePrice - discount).coerceAtLeast(0)
    val ppn = (subtotal * 0.11).toLong()
    val total = subtotal + ppn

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
            Column {
                Text(
                    text = "Pengajuan Penawaran B2B (PO Draft)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Text(
                    text = "Formulir resmi PT Mandiri Utama Fibertech",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Data Klien & Lokasi Proyek",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = clientCompany,
                    onValueChange = { clientCompany = it },
                    label = { Text("Nama Perusahaan / Instansi") },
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

                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Nama Penanggung Jawab (PIC)") },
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

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor Kontak / WhatsApp") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = projectLocation,
                    onValueChange = { projectLocation = it },
                    label = { Text("Alamat / Lokasi Pengiriman Proyek") },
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
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Specification & Price Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Spesifikasi & Kalkulasi Harga",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = productType,
                    onValueChange = { productType = it },
                    label = { Text("Tipe Produk Fiberglass") },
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

                OutlinedTextField(
                    value = dimensionsSummary,
                    onValueChange = { dimensionsSummary = it },
                    label = { Text("Dimensi & Kapasitas Volume") },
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

                if (isInternalSales) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = basePriceStr,
                            onValueChange = { basePriceStr = it },
                            label = { Text("Harga Dasar (Rp)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = discountStr,
                            onValueChange = { discountStr = it },
                            label = { Text("Diskon Khusus (Rp)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                } else {
                    // TUGAS 3: HARGA DASAR DIKUNCI (READ-ONLY = #F3F4F6 & #6B7280) & DISKON DIHILANGKAN SAMA SEKALI
                    OutlinedTextField(
                        value = basePriceStr,
                        onValueChange = { },
                        readOnly = true,
                        enabled = false,
                        label = { Text("Harga Dasar Pabrikasi + Logistik (Dikunci System)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = Color(0xFF6B7280),
                            disabledContainerColor = Color(0xFFF3F4F6),
                            disabledLabelColor = Color(0xFF6B7280),
                            disabledBorderColor = Color(0xFFCBD5E1)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Spacer(modifier = Modifier.height(10.dp))

                // KOMPONEN SKEMA PEMBAYARAN (1. Pembayaran Penuh, 2. Termin DP 50%)
                Text(
                    text = "Pilih Skema Pembayaran B2B:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = FiberNavyDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = paymentScheme == "TERMIN",
                        onClick = { paymentScheme = "TERMIN" },
                        colors = RadioButtonDefaults.colors(selectedColor = FiberNavyPrimary)
                    )
                    Column(
                        modifier = Modifier
                            .clickable { paymentScheme = "TERMIN" }
                            .padding(start = 4.dp)
                    ) {
                        Text(
                            text = "Termin B2B (DP 50% & Pelunasan 50%)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                        Text(
                            text = "Syarat 3: 50% DP pabrikasi - 50% pelunasan sebelum kirim BAST",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = paymentScheme == "PEMBAYARAN_PENUH",
                        onClick = { paymentScheme = "PEMBAYARAN_PENUH" },
                        colors = RadioButtonDefaults.colors(selectedColor = FiberNavyPrimary)
                    )
                    Column(
                        modifier = Modifier
                            .clickable { paymentScheme = "PEMBAYARAN_PENUH" }
                            .padding(start = 4.dp)
                    ) {
                        Text(
                            text = "Pembayaran Penuh / Cash 100%",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = FiberNavyDark
                        )
                        Text(
                            text = "Pelunasan 100% langsung di awal pembuatan PO",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Tambahan / Permintaan Khusus") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Price Summary Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        BreakdownRow("Subtotal", "Rp ${FibertechRepository.formatRupiah(subtotal)}")
                        BreakdownRow("PPN 11%", "Rp ${FibertechRepository.formatRupiah(ppn)}")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFCBD5E1))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Penawaran (PO)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = FiberNavyDark
                            )
                            Text(
                                text = "Rp ${FibertechRepository.formatRupiah(total)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = FiberTeal
                            )
                        }

                        if (paymentScheme == "TERMIN") {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFCBD5E1))
                            BreakdownRow("Wajib DP 50% (Awal Pabrikasi)", "Rp ${FibertechRepository.formatRupiah(total / 2)}")
                            BreakdownRow("Pelunasan 50% (Sebelum Kirim)", "Rp ${FibertechRepository.formatRupiah(total - (total / 2))}")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Submit Button
        Button(
            onClick = {
                viewModel.submitQuotation(
                    clientName = clientName,
                    clientCompany = clientCompany,
                    phone = phone,
                    location = projectLocation,
                    productType = productType,
                    dimensions = dimensionsSummary,
                    panelCount = initialResult?.totalPanels ?: 36,
                    volumeLiters = initialResult?.volumeLiters ?: 24000L,
                    basePrice = basePrice,
                    discount = discount,
                    notes = notes,
                    paymentScheme = paymentScheme
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_po_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FiberNavyPrimary)
        ) {
            Icon(Icons.Default.PostAdd, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Kirim Pengajuan Penawaran ke Manajer",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
