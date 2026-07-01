package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = TikTokCyan,
    secondary = TikTokMagenta,
    tertiary = Pink80,
    background = TikTokDeepBlack,
    surface = TikTokBlack,
    onPrimary = TikTokDeepBlack,
    onSecondary = TikTokWhite,
    onBackground = TikTokWhite,
    onSurface = TikTokWhite
)

private val LightColorScheme = lightColorScheme(
    primary = TikTokCyan,
    secondary = TikTokMagenta,
    tertiary = Pink40,
    background = TikTokDeepBlack,
    surface = TikTokBlack,
    onPrimary = TikTokDeepBlack,
    onSecondary = TikTokWhite,
    onBackground = TikTokWhite,
    onSurface = TikTokWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for TikTok-like short video experience
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve our branding design
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
