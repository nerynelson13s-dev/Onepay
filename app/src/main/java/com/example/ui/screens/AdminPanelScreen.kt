package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PlatformConfig
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.UserProfile
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPayWhite
import com.example.ui.theme.JetBrainsMono

private enum class AdminTab(val label: String) {
    REPORTS("Relatórios"),
    ORDERS("Encomendas"),
    PRODUCTS("Produtos"),
    CLIENTS("Clientes"),
    SUPPORT("Apoio"),
    OPERATIONS("Operações"),
}

@Composable
fun AdminPanelScreen(
    isAdminAuthorized: Boolean,
    isAdminUnlocked: Boolean,
    authEmail: String,
    orders: List<Order>,
    products: List<Product>,
    clients: List<UserProfile>,
    tickets: List<SupportTicket>,
    platformConfig: PlatformConfig,
    isBusy: Boolean,
    onUnlock: (String) -> Boolean,
    onLockAndExit: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveProduct: (
        productId: String?,
        title: String,
        description: String,
        category: String,
        storeName: String,
        originCountry: String,
        priceUsd: Double,
        estimatedShippingUsd: Double,
        imageKey: String,
        featured: Boolean,
        active: Boolean,
        stockStatus: String,
        onDone: () -> Unit,
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: OrderStatus, trackingCode: String) -> Unit,
    onUpdateTicket: (ticketId: String, status: TicketStatus, response: String) -> Unit,
    onToggleUserStatus: (targetUid: String, currentStatus: String) -> Unit,
    onSavePlatformConfig: (Double, Double, Double, Boolean, Boolean, String) -> Unit,
) {
    BackHandler { onLockAndExit() }

    var selectedTab by remember { mutableStateOf(AdminTab.REPORTS) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Dark Navy Admin Top Bar (visually separated from Customer Area)
        Surface(color = EasyPayDeepNavy, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onLockAndExit,
                        modifier = Modifier.testTag("btn_admin_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Sair do painel administrativo",
                            tint = EasyPayWhite
                        )
                    }
                    Column {
                        Text(
                            text = "Painel Administrativo",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EasyPayWhite
                        )
                        Text(
                            text = "EasyPay One • Gestão Operacional",
                            style = MaterialTheme.typography.labelSmall,
                            color = EasyPayWhite.copy(alpha = 0.78f)
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(8.dp), color = EasyPayBlue) {
                    Text(
                        text = if (isAdminUnlocked) "AUTORIZADO" else "PROTEGIDO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EasyPayWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (!isAdminUnlocked) {
            // Protected Gate
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(shape = RoundedCornerShape(16.dp), color = EasyPayBlueContainer) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = EasyPayDeepNavy,
                                modifier = Modifier.padding(14.dp).size(36.dp)
                            )
                        }
                        Text("Acesso Restrito à Equipa", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Sessão atual: $authEmail",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!isAdminAuthorized) {
                            DemoNoticeBanner(
                                text = "Esta conta não possui privilégios administrativos na base de dados. Apenas contas autorizadas pela equipa EasyPay One podem aceder.",
                                isWarningTone = true
                            )
                            OutlinedButton(
                                onClick = onLockAndExit,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Voltar à Área do Cliente")
                            }
                        } else {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = {
                                    pinInput = it
                                    pinError = null
                                },
                                label = { Text("Código operacional da equipa") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("input_admin_pin")
                            )
                            Text(
                                text = "Código protótipo: EP-2026",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (pinError != null) {
                                Text(pinError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            Button(
                                onClick = {
                                    if (!onUnlock(pinInput)) {
                                        pinError = "Código operacional inválido."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EasyPayDeepNavy),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_unlock_admin")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Desbloquear Painel")
                            }
                        }
                    }
                }
            }
        } else {
            // Unlocked Admin Workspace
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AdminTab.entries) { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label) }
                    )
                }
            }

            when (selectedTab) {
                AdminTab.REPORTS -> AdminSalesReportsTab(
                    orders = orders,
                    products = products,
                    clients = clients,
                    tickets = tickets
                )
                AdminTab.ORDERS -> AdminOrdersTab(
                    orders = orders,
                    onUpdateOrderStatus = onUpdateOrderStatus
                )
                AdminTab.PRODUCTS -> AdminProductsTab(
                    products = products,
                    isBusy = isBusy,
                    onSeedCatalog = onSeedCatalog,
                    onSaveProduct = onSaveProduct,
                    onDeleteProduct = onDeleteProduct
                )
                AdminTab.CLIENTS -> AdminClientsTab(
                    clients = clients,
                    onToggleUserStatus = onToggleUserStatus
                )
                AdminTab.SUPPORT -> AdminSupportTab(
                    tickets = tickets,
                    onUpdateTicket = onUpdateTicket
                )
                AdminTab.OPERATIONS -> AdminOperationsTab(
                    platformConfig = platformConfig,
                    isBusy = isBusy,
                    onSaveConfig = onSavePlatformConfig
                )
            }
        }
    }
}

@Composable
private fun AdminSalesReportsTab(
    orders: List<Order>,
    products: List<Product>,
    clients: List<UserProfile>,
    tickets: List<SupportTicket>,
) {
    val totalVolumeKz = orders.sumOf { it.totalKz }
    val totalVolumeUsd = orders.sumOf { it.totalUsd }
    val totalFeesUsd = orders.sumOf { it.serviceFeeUsd }
    val countsByStatus = OrderStatus.entries.map { st ->
        st to orders.count { it.status == st.code }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Relatórios de vendas e operação", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard(
                    title = "Volume Simulado",
                    value = CurrencyFormatter.formatKz(totalVolumeKz),
                    subtitle = CurrencyFormatter.formatUsd(totalVolumeUsd),
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "Comissões Est.",
                    value = CurrencyFormatter.formatUsd(totalFeesUsd),
                    subtitle = "${orders.size} encomendas",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard(
                    title = "Clientes",
                    value = clients.size.toString(),
                    subtitle = "Contas registadas",
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "Apoio / Catálogo",
                    value = "${tickets.count { it.status != TicketStatus.RESOLVIDO.code }} / ${products.size}",
                    subtitle = "Tickets abertos / Artigos",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Distribuição de encomendas por estado", style = MaterialTheme.typography.titleMedium)
                    val maxCount = (countsByStatus.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    countsByStatus.forEach { (status, count) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(status.label, style = MaterialTheme.typography.bodySmall)
                                Text(count.toString(), style = MaterialTheme.typography.labelMedium, color = EasyPayBlue)
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            ) {
                                drawRoundRect(
                                    color = EasyPayBlueContainer,
                                    size = size,
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                                val fraction = count.toFloat() / maxCount.toFloat()
                                if (fraction > 0f) {
                                    drawRoundRect(
                                        color = EasyPayBlue,
                                        topLeft = Offset.Zero,
                                        size = Size(size.width * fraction, size.height),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono), color = EasyPayBlue)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminOrdersTab(
    orders: List<Order>,
    onUpdateOrderStatus: (String, OrderStatus, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Gestão de encomendas (${orders.size})", style = MaterialTheme.typography.titleLarge)
        }
        if (orders.isEmpty()) {
            item {
                Text(
                    "Ainda não existem encomendas registadas pelos clientes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                var selectedStatus by remember(order.id, order.status) {
                    mutableStateOf(OrderStatus.fromCode(order.status))
                }
                var tracking by remember(order.id, order.trackingCode) { mutableStateOf(order.trackingCode) }
                var expanded by remember { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono))
                            Text(CurrencyFormatter.formatKz(order.totalKz), style = MaterialTheme.typography.labelLarge, color = EasyPayBlue)
                        }
                        Text("${order.customerName} • ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                        Text(order.productSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                            OutlinedTextField(
                                value = selectedStatus.label,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Estado One Delivery") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                OrderStatus.entries.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st.label) },
                                        onClick = {
                                            selectedStatus = st
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = tracking,
                            onValueChange = { tracking = it },
                            label = { Text("Código de rastreio") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { onUpdateOrderStatus(order.id, selectedStatus, tracking) },
                            colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Atualizar encomenda")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminProductsTab(
    products: List<Product>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onSaveProduct: (String?, String, String, String, String, String, Double, Double, String, Boolean, Boolean, String, () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
) {
    var showProductDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Produtos (${products.size})", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSeedCatalog, enabled = !isBusy) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Semear")
                    }
                    Button(
                        onClick = { showProductDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Novo")
                    }
                }
            }
        }

        items(products, key = { it.id }) { prod ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${prod.category} • ${prod.storeName} • ${CurrencyFormatter.formatUsd(prod.priceUsd)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteProduct(prod.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover produto")
                    }
                }
            }
        }
    }

    if (showProductDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(ProductCategory.ELETRONICOS.label) }
        var store by remember { mutableStateOf("Amazon US") }
        var country by remember { mutableStateOf("Estados Unidos") }
        var priceText by remember { mutableStateOf("99.0") }
        var shipText by remember { mutableStateOf("18.0") }
        var catExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showProductDialog = false },
            title = { Text("Novo produto internacional") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nome") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descrição") })
                    ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoria") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                            ProductCategory.entries.forEach { cat ->
                                DropdownMenuItem(text = { Text(cat.label) }, onClick = { category = cat.label; catExpanded = false })
                            }
                        }
                    }
                    OutlinedTextField(value = store, onValueChange = { store = it }, label = { Text("Loja") }, singleLine = true)
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("País de origem") }, singleLine = true)
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Preço USD") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = shipText,
                        onValueChange = { shipText = it },
                        label = { Text("Envio USD") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = priceText.toDoubleOrNull() ?: 0.0
                        val ship = shipText.toDoubleOrNull() ?: 18.0
                        val imgKey = when (category) {
                            ProductCategory.ELETRONICOS.label -> "electronics"
                            ProductCategory.CASA.label -> "home"
                            else -> "fashion"
                        }
                        onSaveProduct(
                            null, title, desc, category, store, country,
                            price, ship, imgKey, true, true, "Disponível"
                        ) { showProductDialog = false }
                    },
                    enabled = title.trim().length >= 2 && desc.trim().length >= 5
                ) {
                    Text("Publicar")
                }
            },
            dismissButton = { TextButton(onClick = { showProductDialog = false }) { Text("Cancelar") } }
        )
    }
}
