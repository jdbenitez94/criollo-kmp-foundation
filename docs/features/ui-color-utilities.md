---
title: "UI Color Utilities"
description: "Compose Multiplatform Color CSS/ARGB helpers plus window size, system bars, theme, and splash primitives."
category: "features"
tags:
  - "ui"
  - "compose"
  - "color"
updated: "2026-12-01"
---

## UI Color Utilities

The `:ui` module (`dev.jdbenitez94.criollo:ui`) provides Compose Multiplatform UI utilities: `Color`
formatting helpers in `commonMain`, plus platform primitives for window size class, system bars,
theme bootstrap, and splash readiness.

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:ui")
```

## Color CSS and ARGB Formatting

All helpers live in `dev.jdbenitez94.criollo.ui` and use pure Kotlin Multiplatform APIs (no JVM-only `String.format`).

| Function                               | Output format                                               | `Color.Unspecified` fallback |
| :------------------------------------- | :---------------------------------------------------------- | :--------------------------- |
| `Color.toCssHex(includeAlpha = false)` | `#RRGGBB` or `#RRGGBBAA` (uppercase)                        | `#000000` or `#00000000`     |
| `Color.toArgbHex()`                    | `AARRGGBB` (uppercase, no `#`)                              | `00000000`                   |
| `Color.toCssRgba()`                    | `rgba(r, g, b, a)` (`r,g,b` in `0..255`, `a` in `0.0..1.0`) | `rgba(0, 0, 0, 0.0)`         |

```kotlin
import androidx.compose.ui.graphics.Color
import dev.jdbenitez94.criollo.ui.toArgbHex
import dev.jdbenitez94.criollo.ui.toCssHex
import dev.jdbenitez94.criollo.ui.toCssRgba

val hex = Color(0.5f, 0f, 1f).toCssHex() // "#8000FF"
val hexAlpha = Color(1f, 0f, 0f, 0.5f).toCssHex(includeAlpha = true) // "#FF000080"
val argb = Color.Black.toArgbHex() // "FF000000"
val rgba = Color(1f, 0f, 0f, 0.5f).toCssRgba() // "rgba(255, 0, 0, 0.5019608)"
```

## Multiplatform UI Primitives

- **`WindowWidthSizeClass` / `LocalWindowWidthSizeClass` / `WindowSizeClassProvider`**: Material 3 width
  breakpoints (`Compact < 600dp`, `Medium < 840dp`, `Expanded >= 840dp`) measured via `BoxWithConstraints`.
- **`PlatformSystemBarStyle(darkTheme, backgroundColor, webDarkThemeClass, webLightThemeClass)`**: updates
  Android status/navigation bar appearance via `WindowInsetsControllerCompat` and Web `color-scheme`,
  theme classes, and `<meta name="theme-color">`.
- **`KeyboardOptions.withNativeTextInput()`**: enables `usingNativeTextInput(true)` on iOS; no-op elsewhere.
- **`Modifier.authFieldAutofill(AuthFieldAutofill)`**: attaches `ContentType.EmailAddress` / `ContentType.Password` semantics on Android.
- **`SelectableTextScope`**: shared `SelectionContainer` with `PointerIcon.Text` hover cursor.
- **`ThemeMode` / `rememberIsSystemInDarkTheme(themeMode, webStorageKey)`**: resolves dark theme
  across targets and observes `(prefers-color-scheme: dark)` on Web with optional
  `localStorage`/`sessionStorage` persistence.
- **`rememberIsBootstrapWebInDarkTheme(webDarkThemeClass)`**: reads the initial Web shell theme class to avoid FOUC.
- **`markWebSplashComposeReady()`**: signals `window.appShell.splash.markComposeReady()` on Web (no-op elsewhere).

## See also

- [Quick Start](../guides/quick-start.md)
- [Artifact Matrix](../reference/artifact-matrix.md)
