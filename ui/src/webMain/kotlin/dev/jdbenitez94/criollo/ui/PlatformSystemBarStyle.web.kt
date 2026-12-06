package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLMetaElement

@Composable
public actual fun PlatformSystemBarStyle(
    darkTheme: Boolean,
    backgroundColor: Color,
    webDarkThemeClass: String?,
    webLightThemeClass: String?,
) {
    LaunchedEffect(darkTheme, backgroundColor, webDarkThemeClass, webLightThemeClass) {
        (document.documentElement as? HTMLElement)?.let { root ->
            if (webDarkThemeClass != null) {
                root.classList.toggle(webDarkThemeClass, darkTheme)
            }
            if (webLightThemeClass != null) {
                root.classList.toggle(webLightThemeClass, !darkTheme)
            }
            root.style.backgroundColor = backgroundColor.toCssHex()
            root.style.setProperty("color-scheme", if (darkTheme) "dark" else "light")
        }

        val meta =
            document.querySelector("meta[name=theme-color]:not([media])") as? HTMLMetaElement
                ?: (document.createElement("meta") as HTMLMetaElement).also { created ->
                    created.name = "theme-color"
                    document.head?.appendChild(created)
                }
        meta.content = backgroundColor.toCssHex()
    }
}
