package com.example.ui.screens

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
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.OrderStatusTimeline
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPaySuccess
import com.example.ui.theme.EasyPaySuccessContainer
import com.example.ui.theme.JetBrainsMono

@Composable
fun OneDeliveryScreen(
    orders: List<Order>,
    onGoToShopping: () -> Unit,
) {
    val illustrativeOrder = Order(
        id = "demo_sample_order",
        orderNumber = "EP1-DEMO-0901",
        productSummary = "1x Auscultadores Sony WH-1000XM5 (Exemplo ilustrativo)",
        itemCount = 1,
        subtotalUsd = 329.0,
        serviceFeeUsd = 26.32,
        deliveryCostUsd = 24.0,
        totalUsd = 379.32,
        exchangeRateKz = 925.0,
        totalKz = 350871.0,
        paymentModeLabel = "Dados demonstrativos ilustrativos",
        deliveryAddress = "Luanda, Talatona — Condomínio Girassol",
        status = OrderStatus.EM_TRANSITO.code,
        simulatedPaymentStatus = "SIMULADO_CONFIRMADO_DEMO",
        trackingCode = "EP1-INTL-DEMO901",
        demoRecord = true
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "One Delivery",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Acompanhamento logístico internacional até Angola",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            DemoNoticeBanner(
                text = "Estados logísticos e códigos de rastreio abaixo utilizam dados demonstrativos claramente identificados para apresentação do protótipo."
            )
        }

        if (orders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = EasyPayBlueContainer.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = null,
                            tint = EasyPayBlue,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ainda não criou encomendas nesta conta",
                                style = MaterialTheme.typography.titleSmall,
                                color = EasyPayDeepNavy
                            )
                            Text(
                                text = "Abaixo mostramos um exemplo demonstrativo das 6 etapas. Crie uma solicitação no One Pay para ver o seu pedido em tempo real.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                OrderTrackingCard(
                    order = illustrativeOrder,
                    isIllustrativeSample = true
                )
            }

            item {
                Button(
                    onClick = onGoToShopping,
                    colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_delivery_to_shop")
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Simular nova compra no One Shopping")
                }
            }
        } else {
            items(orders, key = { it.id }) { order ->
                OrderTrackingCard(order = order, isIllustrativeSample = false)
            }
        }
    }
}

@Composable
private fun OrderTrackingCard(
    order: Order,
    isIllustrativeSample: Boolean,
) {
    val status = OrderStatus.fromCode(order.status)
    val isDelivered = status == OrderStatus.ENTREGUE

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono
                        ),
                        color = EasyPayDeepNavy
                    )
                    Text(
                        text = "Rastreio: ${order.trackingCode}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDelivered) EasyPaySuccessContainer else EasyPayBlueContainer
                ) {
                    Text(
                        text = if (isIllustrativeSample) "EXEMPLO DEMO" else status.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDelivered) EasyPaySuccess else EasyPayBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = order.productSummary,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total: ${CurrencyFormatter.formatUsd(order.totalUsd)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = CurrencyFormatter.formatKz(order.totalKz),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono
                    ),
                    color = EasyPayBlue
                )
            }

            Text(
                text = "Entrega: ${order.deliveryAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Pagamento: ${order.paymentModeLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            OrderStatusTimeline(currentStatus = status)
        }
    }
}
