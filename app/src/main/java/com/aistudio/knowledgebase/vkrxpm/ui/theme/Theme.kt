package com.aistudio.knowledgebase.vkrxpm.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Main theme composable for the app.
 * Handles light/dark theme and applies system UI colors.
 */
@Composable
fun SampleAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    // Set system UI colors based on theme
    SideEffect {
        val window = (context as? android.app.Activity)?.window ?: return@SideEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        val isLight = !darkTheme
        insetsController.isAppearanceLightStatusBars = isLight
        insetsController.isAppearanceLightNavigationBars = isLight
        window.statusBarColor = if (isLight) Color(0xFF006D6A).toArgb() else Color(0xFF121212).toArgb()
        window.navigationBarColor = if (isLight) Color(0xFFF8FDFD).toArgb() else Color(0xFF121212).toArgb()
    }

    AppColorScheme(darkTheme = darkTheme) {
        MaterialTheme(
            typography = Typography(),
            content = content
        )
    }
}
