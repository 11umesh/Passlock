package com.umesh.passlock.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme =
    lightColorScheme(
        primary = TealPrimary,
        onPrimary = Color.White,
        primaryContainer = TealContainer,
        onPrimaryContainer = TealPrimaryDark,
        secondary = TealLight,
        onSecondary = Color.White,
        tertiary = AccentAmber,
        onTertiary = Color(0xFF3E2723),
        background = LightBackground,
        onBackground = Color(0xFF1A1C1E),
        surface = LightSurface,
        onSurface = Color(0xFF1A1C1E),
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = Color(0xFF5C6B6B),
        outline = Color(0xFFB0BEC5),
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = TealLight,
        onPrimary = TealPrimaryDark,
        primaryContainer = TealPrimaryDark,
        onPrimaryContainer = TealContainer,
        secondary = TealLight,
        onSecondary = TealPrimaryDark,
        tertiary = AccentAmber,
        onTertiary = Color(0xFF3E2723),
        background = DarkBackground,
        onBackground = Color(0xFFE3E8EA),
        surface = DarkSurface,
        onSurface = Color(0xFFE3E8EA),
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = Color(0xFF9EADB0),
        outline = Color(0xFF4A5A5E),
    )

@Composable
fun PasslockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
