package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val OmzooWhiteGoldColorScheme = lightColorScheme(
    primary = OmzooGoldPrimary,
    onPrimary = OmzooTextBlack,
    primaryContainer = OmzooChampagneSoft,
    onPrimaryContainer = OmzooTextBlack,
    secondary = OmzooGoldDeep,
    onSecondary = OmzooPureWhite,
    secondaryContainer = OmzooChampagneMid,
    onSecondaryContainer = OmzooTextBlack,
    tertiary = OmzooGoldBright,
    onTertiary = OmzooTextBlack,
    background = OmzooLightCream,
    onBackground = OmzooTextBlack,
    surface = OmzooPureWhite,
    onSurface = OmzooTextBlack,
    surfaceVariant = OmzooLightCream,
    onSurfaceVariant = OmzooTextDarkGrey,
    outline = OmzooGoldBorder,
    outlineVariant = OmzooGoldBorderSubtle,
    error = OmzooRose,
    onError = Color.White,
)

private val OmzooShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OmzooCrmTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OmzooWhiteGoldColorScheme,
        typography = OmzooTypography,
        shapes = OmzooShapes,
        content = content
    )
}
