package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

@Composable
public actual fun rememberIsBootstrapWebInDarkTheme(webDarkThemeClass: String): Boolean = isSystemInDarkTheme()
