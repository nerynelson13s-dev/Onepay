package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.PlatformConfig
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.UserProfile
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.ProductVisualImage
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPayWhite
import com.example.ui.theme.JetBrainsMono

@Composable
fun DashboardScreen(
    userProfile: UserProfile?,
    fallbackName: String,
    products: List<Product>,
    platformConfig: PlatformConfig,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmitted: () -> Unit,
    onQuickActionShop: () -> Unit,
    onQuickActionPay: () -> Unit,
    onQuickActionDelivery: () -> Unit,
    onQuickActionSupport: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onSimulateTopUp: (Double) -> Unit,
) {
    val greetingName = userProfile?.fullName?.takeIf { it.isNotBlank() }
        ?: fallbackName.ifBlank { "Cliente" }
    val demoBalance = userProfile?.demoBalanceKz ?: 450000.0
    val featuredProducts = products.filter { it.featured }.ifEmpty { products.take(4) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Saudação personalizada
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Olá, $greetingName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Angola ligada ao mundo • ${userProfile?.province ?: "Luanda"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EasyPayBlueContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = EasyPayBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Conta Ativa",
                            style = MaterialTheme.typography.labelSmall,
                            color = EasyPayDeepNavy
                        )
                    }
                }
            }
        }

        // Cartão de Saldo Demonstrativo
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(EasyPayDeepNavy, EasyPayBlue)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Saldo Demonstrativo (Teste)",
                                style = MaterialTheme.typography.labelLarge,
                                color = EasyPayWhite.copy(alpha = 0.85f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EasyPayWhite.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "SEM VALOR REAL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EasyPayWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = CurrencyFormatter.formatKz(demoBalance),
                            style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMono),
                            color = EasyPayWhite
                        )

                        Text(
                            text = "Câmbio indicativo: 1 USD ≈ ${CurrencyFormatter.formatKz(platformConfig.exchangeRateKzPerUsd)} • Versão protótipo",
                            style = MaterialTheme.typography.bodySmall,
                            color = EasyPayWhite.copy(alpha = 0.82f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onSimulateTopUp(demoBalance) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EasyPayWhite,
                                    contentColor = EasyPayDeepNavy
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("btn_demo_topup")
                            ) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Simular +100.000 Kz", style = MaterialTheme.typography.labelMedium)
                            }

                            TextButton(
                                onClick = onQuickActionPay,
                                colors = ButtonDefaults.textButtonColors(contentColor = EasyPayWhite)
                            ) {
                                Text("Ir para One Pay →")
                            }
                        }
                    }
                }
            }
        }

        // Barra de pesquisa
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Pesquisar produtos internacionais (ex.: Sony, Nike, Apple)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Pesquisar") },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        TextButton(onClick = onSearchSubmitted) {
                            Text("Ver")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_search_bar")
            )
        }

        // 4 Botões principais: Comprar, Pagamentos, Encomendas, Suporte
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Acesso rápido",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Comprar",
                        subtitle = "One Shopping",
                        icon = Icons.Filled.ShoppingBag,
                        onClick = onQuickActionShop,
                        modifier = Modifier.weight(1f).testTag("btn_quick_comprar")
                    )
                    QuickActionTile(
                        title = "Pagamentos",
                        subtitle = "One Pay",
                        icon = Icons.Filled.CreditCard,
                        onClick = onQuickActionPay,
                        modifier = Modifier.weight(1f).testTag("btn_quick_pagamentos")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Encomendas",
                        subtitle = "One Delivery",
                        icon = Icons.Filled.LocalShipping,
                        onClick = onQuickActionDelivery,
                        modifier = Modifier.weight(1f).testTag("btn_quick_encomendas")
                    )
                    QuickActionTile(
                        title = "Suporte",
                        subtitle = "One Protection",
                        icon = Icons.Filled.Security,
                        onClick = onQuickActionSupport,
                        modifier = Modifier.weight(1f).testTag("btn_quick_suporte")
                    )
                }
            }
        }

        // Categorias
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Categorias internacionais",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(onClick = onQuickActionShop) {
                        Text("Ver tudo")
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ProductCategory.entries) { category ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onCategorySelected(category.label) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIconFor(category.label),
                                    contentDescription = category.label,
                                    tint = EasyPayBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Produtos em destaque
        item {
            Text(
                text = "Produtos em destaque",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(featuredProducts, key = { it.id }) { product ->
            FeaturedProductCard(
                product = product,
                exchangeRateKz = platformConfig.exchangeRateKzPerUsd,
                onClick = { onProductClick(product) },
                onAddToCart = { onAddToCart(product) }
            )
        }

        item {
            DemoNoticeBanner(
                text = "Protótipo EasyPay One: preços internacionais, conversões em Kwanzas e pagamentos são demonstrativos para validação do projeto."
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EasyPayBlueContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = EasyPayBlue,
                    modifier = Modifier.padding(10.dp).size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FeaturedProductCard(
    product: Product,
    exchangeRateKz: Double,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
) {
    val estimatedKz = product.priceUsd * exchangeRateKz
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProductVisualImage(
                imageKey = product.imageKey,
                category = product.category,
                contentDescription = product.title,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EasyPayBlueContainer
                ) {
                    Text(
                        text = "${product.storeName} • ${product.originCountry}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EasyPayDeepNavy,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = CurrencyFormatter.formatUsd(product.priceUsd),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "≈ ${CurrencyFormatter.formatKz(estimatedKz)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = EasyPayBlue
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EasyPayBlue,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAddToCart)
                    .testTag("btn_featured_add_${product.id}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = "Adicionar ${product.title} ao carrinho",
                        tint = EasyPayWhite
                    )
                }
            }
        }
    }
}
