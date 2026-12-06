package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OrderStatus
import com.example.data.model.ProductCategory
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayBlueLight
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPaySuccess
import com.example.ui.theme.EasyPayWarning
import com.example.ui.theme.EasyPayWarningContainer
import com.example.ui.theme.EasyPayWhite

@Composable
fun EasyPayLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    inverted: Boolean = false,
) {
    val bgBrush = if (inverted) {
        Brush.linearGradient(listOf(EasyPayWhite, Color(0xFFEAF1FF)))
    } else {
        Brush.linearGradient(listOf(EasyPayBlue, EasyPayDeepNavy))
    }
    val fgColor = if (inverted) EasyPayBlue else EasyPayWhite
    val accentColor = if (inverted) EasyPayDeepNavy else Color(0xFF60A5FA)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.18f)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w * 0.5f, h * 0.48f)
            val radius = minOf(w, h) * 0.36f

            // Globe circle + meridians
            drawCircle(
                color = fgColor.copy(alpha = 0.9f),
                radius = radius,
                center = center,
                style = Stroke(width = w * 0.06f)
            )
            drawArc(
                color = accentColor,
                startAngle = -35f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(w * 0.06f, h * 0.14f),
                size = Size(w * 0.88f, h * 0.72f),
                style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
            )
            // Shopping bag silhouette at lower center
            val bagW = w * 0.44f
            val bagH = h * 0.38f
            val bagLeft = (w - bagW) * 0.5f
            val bagTop = h * 0.46f
            drawRoundRect(
                color = fgColor,
                topLeft = Offset(bagLeft, bagTop),
                size = Size(bagW, bagH),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawArc(
                color = fgColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(bagLeft + bagW * 0.22f, bagTop - bagH * 0.32f),
                size = Size(bagW * 0.56f, bagH * 0.56f),
                style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun EasyPayWordmark(
    modifier: Modifier = Modifier,
    inverted: Boolean = false,
    showSlogan: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EasyPayLogoMark(size = 44.dp, inverted = inverted)
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "EasyPay",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (inverted) EasyPayWhite else EasyPayDeepNavy
                )
                Spacer(Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (inverted) EasyPayWhite.copy(alpha = 0.2f) else EasyPayBlue
                ) {
                    Text(
                        text = "ONE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EasyPayWhite,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            if (showSlogan) {
                Text(
                    text = "Angola ligada ao mundo",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (inverted) EasyPayWhite.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DemoNoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
    isWarningTone: Boolean = false,
) {
    val bgColor = if (isWarningTone) EasyPayWarningContainer else EasyPayBlueContainer
    val contentColor = if (isWarningTone) Color(0xFF92400E) else EasyPayDeepNavy
    val iconColor = if (isWarningTone) EasyPayWarning else EasyPayBlue

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Aviso demonstrativo",
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = contentColor
            )
        }
    }
}

@Composable
fun ProductVisualImage(
    imageKey: String,
    category: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val drawableRes = when {
        imageKey.contains("elec", ignoreCase = true) ||
            category == ProductCategory.ELETRONICOS.label -> R.drawable.img_cat_electronics_1796547916472
        imageKey.contains("home", ignoreCase = true) ||
            category == ProductCategory.CASA.label -> R.drawable.img_cat_home_1796547916414
        imageKey.contains("hero", ignoreCase = true) -> R.drawable.img_hero_global_1796547915371
        else -> R.drawable.img_cat_fashion_1796547916956
    }
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Crop
    )
}

fun categoryIconFor(categoryLabel: String): ImageVector = when (categoryLabel) {
    ProductCategory.ELETRONICOS.label -> Icons.Filled.Devices
    ProductCategory.MODA.label -> Icons.Filled.Checkroom
    ProductCategory.CALCADO.label -> Icons.AutoMirrored.Filled.DirectionsRun
    ProductCategory.DESPORTO.label -> Icons.Filled.SportsSoccer
    ProductCategory.CASA.label -> Icons.Filled.Chair
    ProductCategory.ACESSORIOS.label -> Icons.Filled.Watch
    else -> Icons.Filled.ShoppingBag
}

@Composable
fun OrderStatusTimeline(
    currentStatus: OrderStatus,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OrderStatus.entries.forEachIndexed { index, step ->
            val reached = index <= currentStatus.stepIndex
            val isCurrent = index == currentStatus.stepIndex

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> EasyPayBlue
                                    reached -> EasyPaySuccess
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .border(
                                width = if (isCurrent) 2.dp else 0.dp,
                                color = if (isCurrent) EasyPayBlueLight else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = EasyPayWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    if (index < OrderStatus.entries.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(20.dp)
                                .background(
                                    if (index < currentStatus.stepIndex) EasyPaySuccess
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
                Column(modifier = Modifier.padding(top = 2.dp)) {
                    Text(
                        text = step.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (reached) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isCurrent) {
                        Text(
                            text = "Estado atual (Demonstração)",
                            style = MaterialTheme.typography.labelSmall,
                            color = EasyPayBlue
                        )
                    }
                }
            }
        }
    }
}
