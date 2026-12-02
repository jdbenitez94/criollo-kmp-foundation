package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.document

@Composable
public actual fun rememberIsBootstrapWebInDarkTheme(webDarkThemeClass: String): Boolean = remember(webDarkThemeClass) {
    document.documentElement?.classList?.contains(webDarkThemeClass) == true
}
