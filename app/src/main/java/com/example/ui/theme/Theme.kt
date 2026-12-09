package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BazarDarkColorScheme = darkColorScheme(
    primary = OrangeSellFabBg,
    onPrimary = OrangeSellFabText,
    primaryContainer = NavPillActiveBrown,
    onPrimaryContainer = NavIconActivePeach,
    secondary = MintBrandAccent,
    onSecondary = OnMintBrandAccent,
    secondaryContainer = MintDarkContainer,
    onSecondaryContainer = OnMintDarkContainer,
    tertiary = BadgeFeaturedCyanBg,
    onTertiary = BadgeFeaturedCyanText,
    background = DeepBlackBackground,
    onBackground = TextPrimaryWhite,
    surface = CardSlateSurface,
    onSurface = TextPrimaryWhite,
    surfaceVariant = CardSlateElevated,
    onSurfaceVariant = TextMutedSlate,
    outline = DarkCardBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = Color(0xFFFECACA)
)

val BazarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MobileBazarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BazarDarkColorScheme,
        typography = Typography,
        shapes = BazarShapes,
        content = content
    )
}
