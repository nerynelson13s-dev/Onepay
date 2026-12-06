package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItem
import com.example.data.model.CurrencyFormatter
import com.example.data.model.DeliveryAddress
import com.example.data.model.PaymentMethodType
import com.example.data.model.PlatformConfig
import com.example.data.model.UserProfile
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.ProductVisualImage
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPayWhite
import com.example.ui.theme.JetBrainsMono

@Composable
fun OnePayScreen(
    cartItems: List<CartItem>,
    platformConfig: PlatformConfig,
    userProfile: UserProfile?,
    addresses: List<DeliveryAddress>,
    selectedPaymentMethod: PaymentMethodType,
    isBusy: Boolean,
    onSelectPaymentMethod: (PaymentMethodType) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onGoToShopping: () -> Unit,
    onSubmitSimulatedOrder: (customerName: String, customerPhone: String, deliveryAddress: String) -> Unit,
) {
    val defaultAddressText = remember(userProfile, addresses) {
        val primary = addresses.firstOrNull { it.primaryAddress } ?: addresses.firstOrNull()
        if (primary != null) {
            "${primary.province}, ${primary.municipality} - ${primary.streetDetails}"
        } else {
            userProfile?.defaultAddress?.takeIf { it.isNotBlank() } ?: "Luanda, Talatona"
        }
    }
    var deliveryAddress by remember(defaultAddressText) { mutableStateOf(defaultAddressText) }

    val subtotalUsd = cartItems.sumOf { it.product.priceUsd * it.quantity }
    val serviceFeeUsd = subtotalUsd * (platformConfig.serviceFeePercent / 100.0)
    val deliveryCostUsd = if (cartItems.isEmpty()) 0.0
    else cartItems.maxOfOrNull { it.product.estimatedShippingUsd } ?: platformConfig.baseShippingUsd
    val totalUsd = subtotalUsd + serviceFeeUsd + deliveryCostUsd
    val totalKz = totalUsd * platformConfig.exchangeRateKzPerUsd

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "One Pay",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Resumo de compra e simulação de pagamento local",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            DemoNoticeBanner(
                text = "Pagamentos apenas simulados nesta versão. Nenhum dinheiro real é movimentado; estrutura preparada para futura integração com instituições financeiras autorizadas.",
                isWarningTone = true
            )
        }

        if (cartItems.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(16.dp), color = EasyPayBlueContainer) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = null,
                                tint = EasyPayBlue,
                                modifier = Modifier.padding(16.dp).size(36.dp)
                            )
                        }
                        Text(
                            text = "O seu carrinho está vazio",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Escolha artigos internacionais no One Shopping para consultar a conversão completa e simular a solicitação de compra.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onGoToShopping,
                            colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue),
                            modifier = Modifier.height(48.dp).testTag("btn_empty_pay_to_shop")
                        ) {
                            Text("Explorar One Shopping")
                        }
                    }
                }
            }
        } else {
            item {
                Text("Artigos no pedido (${cartItems.sumOf { it.quantity }})", style = MaterialTheme.typography.titleMedium)
            }

            items(cartItems, key = { it.product.id }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductVisualImage(
                            imageKey = item.product.imageKey,
                            category = item.product.category,
                            contentDescription = item.product.title,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${CurrencyFormatter.formatUsd(item.product.priceUsd)} • ${item.product.storeName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.formatKz(item.product.priceUsd * item.quantity * platformConfig.exchangeRateKzPerUsd),
                                style = MaterialTheme.typography.labelLarge,
                                color = EasyPayBlue
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateQuantity(item.product.id, -1) }
                            ) {
                                Icon(
                                    imageVector = if (item.quantity == 1) Icons.Filled.DeleteOutline else Icons.Filled.Remove,
                                    contentDescription = "Diminuir quantidade"
                                )
                            }
                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.titleMedium
                            )
                            IconButton(
                                onClick = { onUpdateQuantity(item.product.id, 1) }
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Aumentar quantidade")
                            }
                        }
                    }
                }
            }

            // Resumo financeiro transparente
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Resumo da compra",
                            style = MaterialTheme.typography.titleMedium,
                            color = EasyPayDeepNavy
                        )
                        PayBreakdownRow("Subtotal internacional (USD)", CurrencyFormatter.formatUsd(subtotalUsd))
                        PayBreakdownRow(
                            "Comissão de serviço (${platformConfig.serviceFeePercent.toInt()}%)",
                            CurrencyFormatter.formatUsd(serviceFeeUsd)
                        )
                        PayBreakdownRow("Custo de entrega estimado", CurrencyFormatter.formatUsd(deliveryCostUsd))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        PayBreakdownRow("Total em Dólares (USD)", CurrencyFormatter.formatUsd(totalUsd), bold = true)
                        PayBreakdownRow(
                            "Valor total estimado em Kwanzas",
                            CurrencyFormatter.formatKz(totalKz),
                            bold = true,
                            highlight = true
                        )
                        Text(
                            text = "Taxa indicativa aplicada: 1 USD = ${CurrencyFormatter.formatKz(platformConfig.exchangeRateKzPerUsd)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Morada de entrega
            item {
                OutlinedTextField(
                    value = deliveryAddress,
                    onValueChange = { deliveryAddress = it },
                    label = { Text("Morada de entrega em Angola") },
                    modifier = Modifier.fillMaxWidth().testTag("input_pay_address"),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Métodos de pagamento locais (simulados / futuros)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Método de pagamento local (Simulação)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    PaymentMethodType.entries.forEach { method ->
                        val selected = method == selectedPaymentMethod
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectPaymentMethod(method) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) EasyPayBlue else MaterialTheme.colorScheme.outline
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) EasyPayBlueContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectPaymentMethod(method) }
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = method.label,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = method.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Botão submeter solicitação simulada
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onSubmitSimulatedOrder(
                                userProfile?.fullName ?: "Cliente EasyPay One",
                                userProfile?.phone ?: "+244 923 000 000",
                                deliveryAddress
                            )
                        },
                        enabled = !isBusy && deliveryAddress.trim().length >= 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("btn_submit_simulated_payment"),
                        colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = EasyPayWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.CreditCard, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Registar Solicitação Simulada (${CurrencyFormatter.formatKz(totalKz)})",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onGoToShopping,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Adicionar mais produtos")
                    }
                }
            }
        }
    }
}

@Composable
private fun PayBreakdownRow(
    label: String,
    value: String,
    bold: Boolean = false,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMono
            ) else MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
            color = if (highlight) EasyPayBlue else MaterialTheme.colorScheme.onSurface
        )
    }
}
