package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.DeliveryAddress
import com.example.data.model.DemoCatalogSeed
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PlatformConfig
import com.example.data.model.UserProfile
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPayError
import com.example.ui.theme.EasyPayWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    addresses: List<DeliveryAddress>,
    orders: List<Order>,
    platformConfig: PlatformConfig,
    isAdminAuthorized: Boolean,
    onUpdateProfile: (fullName: String, phone: String, province: String, defaultAddress: String) -> Unit,
    onAddAddress: (
        label: String,
        recipientName: String,
        phone: String,
        province: String,
        municipality: String,
        streetDetails: String,
        primaryAddress: Boolean,
    ) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showUsdPreview by remember { mutableStateOf(true) }

    val displayName = userProfile?.fullName?.takeIf { it.isNotBlank() } ?: fallbackName.ifBlank { "Cliente EasyPay One" }
    val displayEmail = userProfile?.email?.takeIf { it.isNotBlank() } ?: fallbackEmail
    val displayPhone = userProfile?.phone?.takeIf { it.isNotBlank() } ?: "+244 923 000 000"
    val initials = displayName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "EP" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Perfil do cliente",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Identity Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(EasyPayBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = EasyPayWhite
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(displayName, style = MaterialTheme.typography.titleLarge)
                            Text(displayEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(displayPhone, style = MaterialTheme.typography.bodySmall, color = EasyPayBlue)
                        }
                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("btn_edit_profile")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar perfil")
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Província principal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(userProfile?.province ?: "Luanda", style = MaterialTheme.typography.labelLarge)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Morada padrão", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = userProfile?.defaultAddress?.ifBlank { "Luanda, Angola" } ?: "Luanda, Angola",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Moradas de entrega
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Moradas de entrega (${addresses.size})", style = MaterialTheme.typography.titleMedium)
                TextButton(
                    onClick = { showAddAddressDialog = true },
                    modifier = Modifier.testTag("btn_add_address")
                ) {
                    Icon(Icons.Filled.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Adicionar")
                }
            }
        }

        if (addresses.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nenhuma morada adicional guardada. Adicione moradas em Luanda ou noutras províncias para entregas rápidas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(addresses, key = { it.id }) { addr ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EasyPayBlue)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${addr.label} • ${addr.recipientName}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${addr.streetDetails}, ${addr.municipality}, ${addr.province}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(addr.phone, style = MaterialTheme.typography.labelSmall, color = EasyPayBlue)
                        }
                        IconButton(onClick = { onDeleteAddress(addr.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover morada")
                        }
                    }
                }
            }
        }

        // Histórico resumido de compras
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = EasyPayBlue)
                        Text("Histórico de compras (${orders.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    if (orders.isEmpty()) {
                        Text(
                            text = "As suas solicitações registadas no One Pay aparecerão aqui.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        orders.take(3).forEach { ord ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${ord.orderNumber} (${OrderStatus.fromCode(ord.status).label})", style = MaterialTheme.typography.bodySmall)
                                Text(CurrencyFormatter.formatKz(ord.totalKz), style = MaterialTheme.typography.labelMedium, color = EasyPayBlue)
                            }
                        }
                    }
                }
            }
        }

        // Definições & Visão de Expansão
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = EasyPayBlue)
                        Text("Definições da conta", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notificações de estado de encomenda", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mostrar dupla moeda (USD + Kz)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = showUsdPreview, onCheckedChange = { showUsdPreview = it })
                    }
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = EasyPayBlue, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Expansão Regional EasyPay One", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = platformConfig.expansionCountries,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Painel Administrativo (Separado e Protegido)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = EasyPayBlueContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = EasyPayDeepNavy)
                        Text("Equipa EasyPay One", style = MaterialTheme.typography.titleMedium, color = EasyPayDeepNavy)
                    }
                    Text(
                        text = if (isAdminAuthorized) {
                            "Acesso administrativo disponível para a sua conta autorizada."
                        } else {
                            "Área reservada e protegida para a equipa operacional EasyPay One."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = EasyPayDeepNavy
                    )
                    Button(
                        onClick = onOpenAdminPanel,
                        colors = ButtonDefaults.buttonColors(containerColor = EasyPayDeepNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_open_admin_panel")
                    ) {
                        Text("Abrir Painel Administrativo", color = EasyPayWhite)
                    }
                }
            }
        }

        // Terminar sessão
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_sign_out"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EasyPayError)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Terminar sessão")
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initialName = displayName,
            initialPhone = displayPhone,
            initialProvince = userProfile?.province ?: "Luanda",
            initialAddress = userProfile?.defaultAddress ?: "",
            onDismiss = { showEditProfileDialog = false },
            onSave = { n, p, prov, addr ->
                onUpdateProfile(n, p, prov, addr)
                showEditProfileDialog = false
            }
        )
    }

    if (showAddAddressDialog) {
        AddAddressDialog(
            defaultName = displayName,
            defaultPhone = displayPhone,
            onDismiss = { showAddAddressDialog = false },
            onSave = { lbl, rec, ph, prov, muni, street, primary ->
                onAddAddress(lbl, rec, ph, prov, muni, street, primary)
                showAddAddressDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileDialog(
    initialName: String,
    initialPhone: String,
    initialProvince: String,
    initialAddress: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var province by remember { mutableStateOf(initialProvince) }
    var address by remember { mutableStateOf(initialAddress) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar dados do cliente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome completo") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefone") }, singleLine = true)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Província") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DemoCatalogSeed.angolaProvinces.forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { province = p; expanded = false })
                        }
                    }
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Morada padrão") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, phone, province, address) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAddressDialog(
    defaultName: String,
    defaultPhone: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Boolean) -> Unit,
) {
    var label by remember { mutableStateOf("Casa") }
    var recipient by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var province by remember { mutableStateOf("Luanda") }
    var municipality by remember { mutableStateOf("Belas") }
    var street by remember { mutableStateOf("") }
    var primary by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova morada de entrega") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Etiqueta (ex.: Casa, Trabalho)") }, singleLine = true)
                OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("Destinatário") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefone") }, singleLine = true)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Província") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DemoCatalogSeed.angolaProvinces.forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { province = p; expanded = false })
                        }
                    }
                }
                OutlinedTextField(value = municipality, onValueChange = { municipality = it }, label = { Text("Município") }, singleLine = true)
                OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Rua / Bairro / Referência") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(label, recipient, phone, province, municipality, street, primary) },
                enabled = street.trim().length >= 3 && municipality.trim().length >= 2
            ) {
                Text("Guardar morada")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
