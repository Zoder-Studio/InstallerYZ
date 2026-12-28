package com.installeryz.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * InstallerYZ UI theme — Catppuccin Mocha-inspired palette.
 * Approved design tokens from IYZ-UX-001 v1.0.0 FINAL.
 */

// Catppuccin Mocha palette (hex ARGB)
val MochaRosewater = Color(0xFFEBDDBB)
val MochaFlamingo = Color(0xFFF2CDCD)
val MochaPink = Color(0xFFF4B8E4)
val MochaMauve = Color(0xFFCA9EE6)
val MochaRed = Color(0xFFE78284)
val MochaMaroon = Color(0xFFEA999C)
val MochaPeach = Color(0xFFEF9F76)
val MochaYellow = Color(0xFFE5C890)
val MochaGreen = Color(0xFFA6D189)
val MochaTeal = Color(0xFF81C8BE)
val MochaSky = Color(0xFF99D1DB)
val MochaSapphire = Color(0xFF85ADDC)
val MochaBlue = Color(0xFF8CAEE6)
val MochaLavender = Color(0xFFBABBF1)
val MochaText = Color(0xFFCDD6F4)
val MochaSubtext1 = Color(0xFFBAC2DE)
val MochaSubtext0 = Color(0xFFA6ADC8)
val MochaOverlay2 = Color(0xFF9399B2)
val MochaOverlay1 = Color(0xFF7F849C)
val MochaOverlay0 = Color(0xFF6C6F85)
val MochaSurface2 = Color(0xFF585B70)
val MochaSurface1 = Color(0xFF45475A)
val MochaSurface0 = Color(0xFF313244)
val MochaBase = Color(0xFF1E1E2E)
val MochaMantle = Color(0xFF181825)
val MochaCrust = Color(0xFF11111B)

/** Light theme color scheme (Mocha-inspired, light variant). */
val LightColorScheme = lightColorScheme(
    primary = MochaMauve,
    onPrimary = MochaCrust,
    primaryContainer = MochaMauve,
    onPrimaryContainer = MochaMauve,
    secondary = MochaTeal,
    onSecondary = MochaCrust,
    secondaryContainer = MochaTeal,
    onSecondaryContainer = MochaTeal,
    tertiary = MochaPink,
    onTertiary = MochaCrust,
    surface = MochaBase,
    onSurface = MochaText,
    surfaceVariant = MochaSurface0,
    onSurfaceVariant = MochaSubtext0,
    background = MochaBase,
    onBackground = MochaText,
    error = MochaRed,
    onError = MochaCrust,
    inverseSurface = MochaSurface0,
    inverseOnSurface = MochaText,
    inversePrimary = MochaMauve,
    surfaceDim = MochaMantle,
    surfaceBright = MochaBase,
    surfaceContainerLowest = MochaCrust,
    surfaceContainerLow = MochaMantle,
    surfaceContainer = MochaSurface0,
    surfaceContainerHigh = MochaSurface1,
    surfaceContainerHighest = MochaSurface2,
)

/** Dark theme color scheme (Catppuccin Mocha). */
val DarkColorScheme = darkColorScheme(
    primary = MochaMauve,
    onPrimary = MochaCrust,
    primaryContainer = MochaMauve,
    onPrimaryContainer = MochaMauve,
    secondary = MochaTeal,
    onSecondary = MochaCrust,
    secondaryContainer = MochaTeal,
    onSecondaryContainer = MochaTeal,
    tertiary = MochaPink,
    onTertiary = MochaCrust,
    surface = MochaBase,
    onSurface = MochaText,
    surfaceVariant = MochaSurface0,
    onSurfaceVariant = MochaSubtext0,
    background = MochaBase,
    onBackground = MochaText,
    error = MochaRed,
    onError = MochaCrust,
    inverseSurface = MochaSurface0,
    inverseOnSurface = MochaText,
    inversePrimary = MochaMauve,
    surfaceDim = MochaMantle,
    surfaceBright = MochaBase,
    surfaceContainerLowest = MochaCrust,
    surfaceContainerLow = MochaMantle,
    surfaceContainer = MochaSurface0,
    surfaceContainerHigh = MochaSurface1,
    surfaceContainerHighest = MochaSurface2,
)

/** Design tokens. */
object IyzThemeTokens {
    val cornerSmall = 4f
    val cornerMedium = 8f
    val cornerLarge = 12f
    val cornerFull = 1000f

    val textDisplayLarge = 32f
    val textDisplayMedium = 28f
    val textTitleLarge = 22f
    val textTitleMedium = 18f
    val textBodyLarge = 16f
    val textBodyMedium = 14f
    val textLabelLarge = 14f
    val textBodySmall = 12f
    val textLabelSmall = 12f

    val elevationCard = 2f
    val elevationSheet = 8f
}

@Composable
fun InstallerYzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}
