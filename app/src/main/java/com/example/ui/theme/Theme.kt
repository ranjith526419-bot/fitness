package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ColorErrorSoft = androidx.compose.ui.graphics.Color(0xFFFCA5A5)

private val FitTrackDarkColorScheme = darkColorScheme(
    primary = KineticGreen,
    onPrimary = OnKineticGreen,
    primaryContainer = EmeraldDim,
    onPrimaryContainer = PulseLime,
    secondary = PulseLime,
    onSecondary = OnKineticGreen,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = WaterBlue,
    onTertiary = ObsidianBlack,
    tertiaryContainer = WaterBlueDim,
    onTertiaryContainer = WaterBlue,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = DeepCarbon,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepCarbon,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfaceHighest,
    outline = CardBorderBright,
    outlineVariant = CardBorder,
    error = ErrorRed,
    onError = TextPrimary,
    errorContainer = ErrorContainer,
    onErrorContainer = ColorErrorSoft
)

@Composable
fun FitTrackTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = FitTrackDarkColorScheme,
        typography = FitTrackTypography,
        shapes = FitTrackShapes,
        content = content
    )
}
