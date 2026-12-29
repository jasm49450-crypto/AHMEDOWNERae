package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BaytnaLightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = CrispWhite,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = NavyDeep,
    secondary = TealPrimary,
    onSecondary = CrispWhite,
    secondaryContainer = SlateVariantLight,
    onSecondaryContainer = NavyDeep,
    tertiary = GoldAccent,
    onTertiary = CrispWhite,
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = NavyDeep,
    background = IvorySurface,
    onBackground = InkPrimaryLight,
    surface = SlateCardLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SlateVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = SlateOutlineLight,
    error = DangerRed,
    onError = CrispWhite
)

private val BaytnaDarkColorScheme = darkColorScheme(
    primary = TealLight,
    onPrimary = NavySurfaceDark,
    primaryContainer = NavyRich,
    onPrimaryContainer = CrispWhite,
    secondary = TealPrimary,
    onSecondary = CrispWhite,
    secondaryContainer = NavyCardElevatedDark,
    onSecondaryContainer = InkPrimaryDark,
    tertiary = GoldLight,
    onTertiary = NavySurfaceDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = GoldLight,
    background = NavySurfaceDark,
    onBackground = InkPrimaryDark,
    surface = NavyCardDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = NavyCardElevatedDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = SlateOutlineDark,
    error = DangerRedDark,
    onError = NavySurfaceDark
)

val BaytnaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BaytnaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BaytnaDarkColorScheme else BaytnaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BaytnaTypography,
        shapes = BaytnaShapes,
        content = content
    )
}
