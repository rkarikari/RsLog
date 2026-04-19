package com.radiosport.hamlog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.radiosport.hamlog.R

val MonoFont = FontFamily.Monospace  // JetBrains Mono via system or custom

private val DarkColorScheme = darkColorScheme(
    primary          = Primary,
    onPrimary        = Color.White,
    primaryContainer = PrimaryDim,
    secondary        = AccentCyan,
    onSecondary      = Color.Black,
    tertiary         = Lotw,
    background       = BgBase,
    surface          = BgSurface,
    surfaceVariant   = BgElevated,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline          = BorderColor,
    outlineVariant   = BorderSubtle,
    error            = Danger,
    onError          = Color.White,
    inverseSurface   = TextBright,
    inverseOnSurface = BgBase
)

private val HamLogTypography = Typography(
    headlineLarge   = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 28.sp, color = TextBright),
    headlineMedium  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 22.sp, color = TextBright),
    headlineSmall   = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = TextBright),
    titleLarge      = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextBright),
    titleMedium     = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextPrimary),
    titleSmall      = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, color = TextSecondary),
    bodyLarge       = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = TextPrimary),
    bodyMedium      = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, color = TextSecondary),
    bodySmall       = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, color = TextMuted),
    labelLarge      = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary),
    labelMedium     = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, color = TextSecondary),
    labelSmall      = TextStyle(fontWeight = FontWeight.Medium, fontSize = 10.sp, color = TextMuted),
)

@Composable
fun HamLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = HamLogTypography,
        content     = content
    )
}
