package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Applies platform-appropriate system bar / browser chrome styling for [darkTheme] and [backgroundColor].
 *
 * On Web, optionally toggles [webDarkThemeClass] and [webLightThemeClass] on `document.documentElement`,
 * sets `color-scheme`, and updates `<meta name="theme-color">`.
 */
@Composable
public expect fun PlatformSystemBarStyle(
    darkTheme: Boolean,
    backgroundColor: Color,
    webDarkThemeClass: String? = null,
    webLightThemeClass: String? = null,
)
