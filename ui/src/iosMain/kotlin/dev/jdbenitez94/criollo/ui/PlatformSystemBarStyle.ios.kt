package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
public actual fun PlatformSystemBarStyle(
    darkTheme: Boolean,
    backgroundColor: Color,
    webDarkThemeClass: String?,
    webLightThemeClass: String?,
) {
    // No-op on iOS.
}
