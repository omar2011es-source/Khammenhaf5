package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val GameDarkColorScheme = darkColorScheme(
    primary = TealMint,
    onPrimary = TextOnAccent,
    primaryContainer = TealSoftBg,
    onPrimaryContainer = TealMint,
    secondary = AmberGold,
    onSecondary = TextOnAccent,
    secondaryContainer = AmberSoftBg,
    onSecondaryContainer = AmberGold,
    tertiary = VioletGlow,
    onTertiary = TextOnAccent,
    tertiaryContainer = VioletSoftBg,
    onTertiaryContainer = VioletGlow,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = SurfaceNavy,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = MidnightDeep,
    surfaceContainerLow = SurfaceNavy,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCardHigh,
    surfaceContainerHighest = SurfaceOutline,
    outline = SurfaceOutline,
    outlineVariant = SurfaceCardHigh,
    error = CoralRose,
    onError = TextOnAccent,
    errorContainer = CoralSoftBg,
    onErrorContainer = CoralRose
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KhamenhaTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = GameDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
