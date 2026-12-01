package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable

/**
 * User-selectable theme preference.
 */
public enum class ThemeMode {
    System,
    Light,
    Dark,
}

/**
 * Resolves whether dark theme should be active for [themeMode].
 *
 * On Web, observes `(prefers-color-scheme: dark)` media query changes and, when [webStorageKey]
 * is non-null, persists `themeMode.name` to `localStorage` and `sessionStorage`.
 */
@Composable
public expect fun rememberIsSystemInDarkTheme(themeMode: ThemeMode, webStorageKey: String? = null): Boolean
