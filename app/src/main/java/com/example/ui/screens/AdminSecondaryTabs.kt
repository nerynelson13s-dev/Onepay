package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.PlatformConfig
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.UserProfile
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayErrorContainer
import com.example.ui.theme.EasyPaySuccess
import com.example.ui.theme.EasyPaySuccessContainer

@Composable
fun AdminClientsTab(
    clients: List<UserProfile>,
    onToggleUserStatus: (targetUid: String, currentStatus: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Gestão de clientes (${clients.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(clients, key = { it.id }) { client ->
            val active = client.accountStatus == "ACTIVE"
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(client.fullName, style = MaterialTheme.typography.titleSmall)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) EasyPaySuccessContainer else EasyPayErrorContainer
                        ) {
                            Text(
                                text = client.accountStatus,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) EasyPaySuccess else MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text("${client.email} • ${client.phone}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${client.province} • Saldo Demo: ${CurrencyFormatter.formatKz(client.demoBalanceKz)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { onToggleUserStatus(client.id, client.accountStatus) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (active) "Suspender conta" else "Reativar conta")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSupportTab(
    tickets: List<SupportTicket>,
    onUpdateTicket: (ticketId: String, status: TicketStatus, response: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Pedidos de apoio (${tickets.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(tickets, key = { it.id }) { ticket ->
            var status by remember(ticket.id, ticket.status) { mutableStateOf(TicketStatus.fromCode(ticket.status)) }
            var response by remember(ticket.id, ticket.adminResponse) { mutableStateOf(ticket.adminResponse) }
            var expanded by remember { mutableStateOf(false) }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${ticket.customerName} (${ticket.category})", style = MaterialTheme.typography.labelMedium, color = EasyPayBlue)
                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall)
                    Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = status.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Estado do pedido") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            TicketStatus.entries.forEach { st ->
                                DropdownMenuItem(text = { Text(st.label) }, onClick = { status = st; expanded = false })
                            }
                        }
                    }

                    OutlinedTextField(
                        value = response,
                        onValueChange = { response = it },
                        label = { Text("Resposta ao cliente") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onUpdateTicket(ticket.id, status, response) },
                        colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar resposta")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminOperationsTab(
    platformConfig: PlatformConfig,
    isBusy: Boolean,
    onSaveConfig: (Double, Double, Double, Boolean, Boolean, String) -> Unit,
) {
    var rateText by remember(platformConfig) { mutableStateOf(platformConfig.exchangeRateKzPerUsd.toString()) }
    var feeText by remember(platformConfig) { mutableStateOf(platformConfig.serviceFeePercent.toString()) }
    var shipText by remember(platformConfig) { mutableStateOf(platformConfig.baseShippingUsd.toString()) }
    var shoppingEnabled by remember(platformConfig) { mutableStateOf(platformConfig.internationalShoppingEnabled) }
    var simOnly by remember(platformConfig) { mutableStateOf(platformConfig.paymentsSimulationOnly) }
    var countries by remember(platformConfig) { mutableStateOf(platformConfig.expansionCountries) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Controlo de operações", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it },
                        label = { Text("Taxa indicativa (Kz por 1 USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it },
                        label = { Text("Comissão de serviço (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = shipText,
                        onValueChange = { shipText = it },
                        label = { Text("Envio base internacional (USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = countries,
                        onValueChange = { countries = it },
                        label = { Text("Mercados ativos e expansão africana") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("One Shopping ativo", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = shoppingEnabled, onCheckedChange = { shoppingEnabled = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Modo de pagamentos simulados (v1)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = simOnly, onCheckedChange = { simOnly = it })
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = EasyPayBlueContainer) {
                        Text(
                            text = "Arquitetura preparada para integração futura com gateways financeiros licenciados em Angola e parceiros logísticos na SADC.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Button(
                        onClick = {
                            onSaveConfig(
                                rateText.toDoubleOrNull() ?: 925.0,
                                feeText.toDoubleOrNull() ?: 8.0,
                                shipText.toDoubleOrNull() ?: 18.0,
                                shoppingEnabled,
                                simOnly,
                                countries
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Guardar parâmetros operacionais")
                    }
                }
            }
        }
    }
}
