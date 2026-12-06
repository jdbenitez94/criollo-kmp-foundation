package dev.jdbenitez94.criollo.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat

private const val LIGHT_LUMINANCE_THRESHOLD = 0.5

@Composable
public actual fun PlatformSystemBarStyle(
    darkTheme: Boolean,
    backgroundColor: Color,
    webDarkThemeClass: String?,
    webLightThemeClass: String?,
) {
    val view = LocalView.current
    if (view.isInEditMode) return

    LaunchedEffect(darkTheme, backgroundColor) {
        val window = view.context.findActivityWindow() ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        val lightBars = ColorUtils.calculateLuminance(backgroundColor.toArgb()) > LIGHT_LUMINANCE_THRESHOLD
        controller.isAppearanceLightStatusBars = lightBars
        controller.isAppearanceLightNavigationBars = lightBars
    }
}

private fun Context.findActivityWindow(): Window? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context.window
        context = context.baseContext
    }
    return null
}
