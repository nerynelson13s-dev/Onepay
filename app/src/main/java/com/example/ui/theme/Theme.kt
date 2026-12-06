package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EasyPayLightColors = lightColorScheme(
    primary = EasyPayBlue,
    onPrimary = EasyPayWhite,
    primaryContainer = EasyPayBlueContainer,
    onPrimaryContainer = EasyPayDeepNavy,
    secondary = EasyPayDeepNavy,
    onSecondary = EasyPayWhite,
    secondaryContainer = EasyPaySurfaceVariant,
    onSecondaryContainer = EasyPayDeepNavy,
    tertiary = EasyPayCyanAccent,
    onTertiary = EasyPayWhite,
    background = EasyPaySurface,
    onBackground = EasyPayTextPrimary,
    surface = EasyPayWhite,
    onSurface = EasyPayTextPrimary,
    surfaceVariant = EasyPaySurfaceVariant,
    onSurfaceVariant = EasyPayTextSecondary,
    outline = EasyPayOutline,
    outlineVariant = EasyPaySurfaceVariant,
    error = EasyPayError,
    onError = EasyPayWhite,
    errorContainer = EasyPayErrorContainer,
    onErrorContainer = EasyPayError,
)

private val EasyPayDarkColors = darkColorScheme(
    primary = EasyPayBlueLight,
    onPrimary = EasyPayDeepNavy,
    primaryContainer = EasyPayNavyMuted,
    onPrimaryContainer = EasyPayWhite,
    secondary = Color(0xFF9DBAF5),
    onSecondary = EasyPayDeepNavy,
    secondaryContainer = Color(0xFF132952),
    onSecondaryContainer = EasyPayWhite,
    tertiary = EasyPayCyanAccent,
    onTertiary = EasyPayDeepNavy,
    background = Color(0xFF07132B),
    onBackground = EasyPayWhite,
    surface = EasyPayDeepNavy,
    onSurface = EasyPayWhite,
    surfaceVariant = Color(0xFF152A54),
    onSurfaceVariant = Color(0xFFB4C5E4),
    outline = Color(0xFF284378),
    error = Color(0xFFF87171),
    onError = EasyPayDeepNavy,
    errorContainer = Color(0xFF451212),
    onErrorContainer = Color(0xFFFCA5A5),
)

val EasyPayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EasyPayOneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) EasyPayDarkColors else EasyPayLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EasyPayTypography,
        shapes = EasyPayShapes,
        content = content
    )
}
