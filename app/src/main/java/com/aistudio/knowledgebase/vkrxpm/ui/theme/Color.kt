package com.aistudio.knowledgebase.vkrxpm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF80CBC4),
    secondary = Color(0xFF4DB6AC),
    tertiary = Color(0xFFFFD54F),
    surface = Color(0xFF1E1E1E),
    background = Color(0xFF121212),
    error = Color(0xFFCF6679),
    onPrimary = Color(0xFF003737),
    onSecondary = Color(0xFF003837),
    onTertiary = Color(0xFF3D2B00),
    onSurface = Color(0xFFE6E6E6),
    onBackground = Color(0xFFE6E6E6),
    onError = Color(0xFF000000),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF006D6A),
    secondary = Color(0xFF006C68),
    tertiary = Color(0xFF6B5E00),
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFF8FDFD),
    error = Color(0xFFBA1A1A),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1D1D),
    onBackground = Color(0xFF1A1D1D),
    onError = Color(0xFFFFFFFF),
)

@Composable
fun AppColorScheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(colorScheme = colorScheme, content = content)
}
