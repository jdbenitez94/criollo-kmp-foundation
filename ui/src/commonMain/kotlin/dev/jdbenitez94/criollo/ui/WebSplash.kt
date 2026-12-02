package dev.jdbenitez94.criollo.ui

/**
 * Signals the HTML splash handoff script (`window.appShell.splash.markComposeReady()`) that
 * Compose has composed the root shell on Web. No-op on non-Web targets.
 */
public expect fun markWebSplashComposeReady()
