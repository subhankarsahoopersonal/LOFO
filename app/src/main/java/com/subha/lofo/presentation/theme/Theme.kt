package com.subha.lofo.presentation.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color

val WarmBeige = Color(0xFFF3E8D6)
val PrimaryBlue = Color(0xFF4A60D4)
val CardBeige = Color(0xFFFDF8F2)
val TextDark = Color(0xFF1A1A1A)
val TextGray = Color(0xFF666666)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    background = WarmBeige,
    surface = CardBeige,
    onPrimary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun LOFOTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            var context = view.context
            while (context is android.content.ContextWrapper) {
                if (context is Activity) break
                context = context.baseContext
            }
            if (context is Activity) {
                context.window.statusBarColor = WarmBeige.toArgb()
                // true = dark status bar icons (needed for light backgrounds)
                WindowCompat.getInsetsController(context.window, view).isAppearanceLightStatusBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}