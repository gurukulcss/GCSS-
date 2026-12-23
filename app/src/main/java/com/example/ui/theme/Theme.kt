package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GcssLightColorScheme = lightColorScheme(
    primary = AdminBlue,
    onPrimary = CardWhite,
    primaryContainer = AdminBlueSoft,
    onPrimaryContainer = NavyText,
    secondary = StudentOrange,
    onSecondary = CardWhite,
    secondaryContainer = StudentOrangeSoft,
    onSecondaryContainer = StudentOrangeDark,
    tertiary = Emerald,
    onTertiary = CardWhite,
    background = AppBackground,
    onBackground = Slate900,
    surface = CardWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = CardBorder,
    outlineVariant = DividerLight,
    error = RedAlert,
    onError = CardWhite,
    errorContainer = RedSoft,
    onErrorContainer = RedAlert
)

private val GcssShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GcssTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GcssLightColorScheme,
        typography = GcssTypography,
        shapes = GcssShapes,
        content = content
    )
}
