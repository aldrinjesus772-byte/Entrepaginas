package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EntrePaginasColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = WoodDark,
    primaryContainer = EspressoCard,
    onPrimaryContainer = CreamText,
    secondary = SageAccent,
    onSecondary = CreamText,
    secondaryContainer = ParchmentBg,
    onSecondaryContainer = WoodDark,
    tertiary = GoldSoft,
    onTertiary = WoodDark,
    background = EspressoDeep,
    onBackground = CreamBody,
    surface = EspressoSurface,
    onSurface = CreamBody,
    surfaceVariant = EspressoCard,
    onSurfaceVariant = CreamSoft,
    outline = GoldBorder,
    outlineVariant = WoodMid,
    error = TerracottaError,
    onError = CreamText
)

private val EntrePaginasShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun EntrePaginasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EntrePaginasColorScheme,
        typography = EntrePaginasTypography,
        shapes = EntrePaginasShapes,
        content = content
    )
}
