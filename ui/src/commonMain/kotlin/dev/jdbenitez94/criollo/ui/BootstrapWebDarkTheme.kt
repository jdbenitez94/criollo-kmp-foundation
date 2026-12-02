package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable

/**
 * Returns whether the initial bootstrap shell is in dark theme.
 *
 * On Web, checks if `document.documentElement.classList` contains [webDarkThemeClass].
 * On non-Web targets, delegates to `isSystemInDarkTheme()`.
 */
@Composable
public expect fun rememberIsBootstrapWebInDarkTheme(webDarkThemeClass: String = "default-theme-dark"): Boolean
