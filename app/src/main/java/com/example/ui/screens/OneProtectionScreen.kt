package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportTicket
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.UserProfile
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPaySuccess
import com.example.ui.theme.EasyPaySuccessContainer
import com.example.ui.theme.EasyPayWarning
import com.example.ui.theme.EasyPayWarningContainer
import com.example.ui.theme.EasyPayWhite

private data class FaqItem(val question: String, val answer: String)

private val faqList = listOf(
    FaqItem(
        "Como funciona a conversão de Dólares (USD) para Kwanzas (Kz)?",
        "Antes de confirmar qualquer pedido, a EasyPay One apresenta o preço na loja de origem em USD, a comissão de serviço, o envio estimado e a conversão indicativa em Kwanzas."
    ),
    FaqItem(
        "Os pagamentos nesta versão movem dinheiro real?",
        "Não. Nesta primeira versão protótipo todos os métodos de pagamento são simulados para demonstrar o fluxo completo a parceiros e investidores. Integrações com instituições financeiras autorizadas serão ligadas na fase de produção."
    ),
    FaqItem(
        "Como funciona a garantia One Protection?",
        "Acompanhamos o artigo desde a compra internacional até à entrega em Angola. Em caso de avaria, extravio ou divergência, a equipa analisa o pedido de apoio e aciona a proteção ao consumidor."
    ),
    FaqItem(
        "Quais províncias de Angola têm entrega disponível?",
        "Luanda tem entregas diretas em 24–72h após chegada ao país. Outras províncias (Benguela, Huíla, Huambo, Cabinda, etc.) recebem via rede logística nacional parceira."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneProtectionScreen(
    userProfile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    tickets: List<SupportTicket>,
    isBusy: Boolean,
    onSubmitTicket: (
        customerName: String,
        customerEmail: String,
        orderNumber: String,
        category: String,
        subject: String,
        description: String,
        onComplete: () -> Unit,
    ) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(TicketCategory.ATRASO.label) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var orderNumber by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expandedFaqIndex by remember { mutableStateOf<Int?>(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "One Protection",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Apoio ao cliente, reclamações e proteção do consumidor",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Consumer Protection Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EasyPayDeepNavy)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(14.dp), color = EasyPayBlue) {
                        Icon(
                            imageVector = Icons.Filled.GppGood,
                            contentDescription = "Proteção do consumidor",
                            tint = EasyPayWhite,
                            modifier = Modifier.padding(12.dp).size(28.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Garantia de Compra Protegida",
                            style = MaterialTheme.typography.titleMedium,
                            color = EasyPayWhite
                        )
                        Text(
                            text = "Transparência total em taxas, rastreio verificado e mediação direta com lojas internacionais para clientes em Angola.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EasyPayWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Contact Team Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Contacto da equipa EasyPay One", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = EasyPayBlue, modifier = Modifier.size(18.dp))
                        Text("suporte@easypayone.ao (Institucional)", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Call, contentDescription = null, tint = EasyPayBlue, modifier = Modifier.size(18.dp))
                        Text("+244 923 000 100 • Luanda, Seg–Sáb 08h–18h", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Complaint / Support Form
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = EasyPayBlue)
                        Text("Formulário de reclamação ou apoio", style = MaterialTheme.typography.titleMedium)
                    }

                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Motivo do pedido") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            TicketCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.label) },
                                    onClick = {
                                        selectedCategory = cat.label
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = orderNumber,
                        onValueChange = { orderNumber = it },
                        label = { Text("Nº da encomenda (opcional, ex.: EP1-2026-...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_ticket_order")
                    )

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Assunto *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_ticket_subject")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descrição detalhada (mín. 10 caracteres) *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("input_ticket_desc")
                    )

                    Button(
                        onClick = {
                            onSubmitTicket(
                                userProfile?.fullName?.ifBlank { fallbackName } ?: fallbackName,
                                userProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                                orderNumber,
                                selectedCategory,
                                subject,
                                description
                            ) {
                                orderNumber = ""
                                subject = ""
                                description = ""
                            }
                        },
                        enabled = !isBusy && subject.trim().length >= 3 && description.trim().length >= 10,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_submit_ticket"),
                        colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = EasyPayWhite, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Enviar pedido de apoio")
                        }
                    }
                }
            }
        }

        // Ticket History
        item {
            Text(
                text = "Histórico de pedidos de apoio (${tickets.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (tickets.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sem reclamações ou pedidos registados até ao momento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(tickets, key = { it.id }) { ticket ->
                val statusEnum = TicketStatus.fromCode(ticket.status)
                val badgeBg = when (statusEnum) {
                    TicketStatus.ABERTO -> EasyPayWarningContainer
                    TicketStatus.EM_ANALISE -> EasyPayBlueContainer
                    TicketStatus.RESOLVIDO -> EasyPaySuccessContainer
                }
                val badgeFg = when (statusEnum) {
                    TicketStatus.ABERTO -> EasyPayWarning
                    TicketStatus.EM_ANALISE -> EasyPayBlue
                    TicketStatus.RESOLVIDO -> EasyPaySuccess
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ticket.category, style = MaterialTheme.typography.labelMedium, color = EasyPayBlue)
                            Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                                Text(
                                    text = statusEnum.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(ticket.subject, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = ticket.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (ticket.adminResponse.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = EasyPayBlueContainer.copy(alpha = 0.6f)) {
                                Text(
                                    text = "Resposta EasyPay One: ${ticket.adminResponse}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EasyPayDeepNavy,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // FAQs
        item {
            Text(
                text = "Perguntas frequentes",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(faqList.indices.toList()) { idx ->
            val faq = faqList[idx]
            val expanded = expandedFaqIndex == idx
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { expandedFaqIndex = if (expanded) null else idx }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = faq.question,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Fechar resposta" else "Ver resposta"
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
