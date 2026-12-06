package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

@Composable
public actual fun rememberIsSystemInDarkTheme(themeMode: ThemeMode, webStorageKey: String?): Boolean =
    when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> isSystemInDarkTheme()
    }
