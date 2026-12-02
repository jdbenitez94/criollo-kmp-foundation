package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

@Composable
public actual fun rememberIsSystemInDarkTheme(themeMode: ThemeMode, webStorageKey: String?): Boolean = if (themeMode == ThemeMode.Light) {
    false
} else if (themeMode == ThemeMode.Dark) {
    true
} else {
    isSystemInDarkTheme()
}
