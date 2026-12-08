package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.localStorage
import kotlinx.browser.sessionStorage
import kotlinx.browser.window
import org.w3c.dom.events.Event

private const val DARK_MEDIA_QUERY = "(prefers-color-scheme: dark)"

@Composable
public actual fun rememberIsSystemInDarkTheme(themeMode: ThemeMode, webStorageKey: String?): Boolean {
    var systemDark by remember {
        mutableStateOf(runCatching { window.matchMedia(DARK_MEDIA_QUERY).matches }.getOrDefault(false))
    }

    DisposableEffect(Unit) {
        val mediaQuery = runCatching { window.matchMedia(DARK_MEDIA_QUERY) }.getOrNull()
        val listener: (Event) -> Unit = {
            if (mediaQuery != null) {
                systemDark = mediaQuery.matches
            }
        }
        mediaQuery?.addEventListener("change", listener)
        onDispose {
            mediaQuery?.removeEventListener("change", listener)
        }
    }

    if (webStorageKey != null) {
        LaunchedEffect(themeMode, webStorageKey) {
            runCatching {
                localStorage.setItem(webStorageKey, themeMode.name)
                sessionStorage.setItem(webStorageKey, themeMode.name)
            }.let { }
        }
    }

    return when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> systemDark
    }
}
