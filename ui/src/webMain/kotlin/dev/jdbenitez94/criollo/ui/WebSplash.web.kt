package dev.jdbenitez94.criollo.ui

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

@OptIn(ExperimentalWasmJsInterop::class)
public actual fun markWebSplashComposeReady() {
    js(
        """
        (typeof window.appShell !== "undefined"
          && window.appShell.splash
          && typeof window.appShell.splash.markComposeReady === "function"
          ? window.appShell.splash.markComposeReady()
          : undefined)
        """,
    )
}
