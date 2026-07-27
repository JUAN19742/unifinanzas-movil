package com.unifinanzas.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val UniFinanzasColorScheme = darkColorScheme(
    primary = AccentMint,
    onPrimary = BackgroundDark,
    secondary = AccentMintDim,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    error = ExpenseCoral
)

/** Always dark — matches the "fintech at night" look throughout the app, regardless of system setting. */
@Composable
fun UniFinanzasTheme(content: @Composable () -> Unit) {
    val colorScheme = UniFinanzasColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        val window = (view.context as android.app.Activity).window
        window.statusBarColor = colorScheme.background.toArgb()
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = UniFinanzasTypography,
        content = content
    )
}
