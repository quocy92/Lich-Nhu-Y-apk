package com.licham.viet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.licham.viet.data.ThemePreference

val EmeraldPrimary = Color(0xFF0B6E4F)
val EmeraldDark = Color(0xFF084C37)
val EmeraldSoft = Color(0xFFE6F4EE)
val GoldAccent = Color(0xFFD4A017)
val GoldSoft = Color(0xFFFFF6DC)
val CoralAlert = Color(0xFFD94A38)
val SlateBackground = Color(0xFFF5F7F6)
val CardSurface = Color(0xFFFFFFFF)
val DarkBackground = Color(0xFF0E1512)
val DarkSurface = Color(0xFF17221D)
val DarkCardElevated = Color(0xFF1E2C26)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Color(0xFF4D3800),
    background = SlateBackground,
    onBackground = Color(0xFF121C18),
    surface = CardSurface,
    onSurface = Color(0xFF121C18),
    surfaceVariant = Color(0xFFEBF0ED),
    onSurfaceVariant = Color(0xFF4F5E57),
    error = CoralAlert,
    outline = Color(0xFFD5DFDA)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4CD4A3),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF0A523B),
    onPrimaryContainer = Color(0xFFBDF5DD),
    secondary = Color(0xFFF3C64F),
    onSecondary = Color(0xFF3E2E00),
    secondaryContainer = Color(0xFF544108),
    onSecondaryContainer = Color(0xFFFFEBA8),
    background = DarkBackground,
    onBackground = Color(0xFFE6EEEA),
    surface = DarkSurface,
    onSurface = Color(0xFFE6EEEA),
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = Color(0xFFA6B8B0),
    error = Color(0xFFFF7A6B),
    outline = Color(0xFF2D3E37)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelMedium = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun LichAmTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
