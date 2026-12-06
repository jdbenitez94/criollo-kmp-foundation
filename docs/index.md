---
title: "Criollo KMP Foundation"
description: "Kotlin Multiplatform building blocks for the Criollo architecture under dev.jdbenitez94.criollo."
category: "moc"
tags:
  - "criollo"
  - "kmp"
  - "home"
updated: "2026-12-01"
---

## Criollo KMP Foundation

Kotlin Multiplatform building blocks for the Criollo architecture under **`dev.jdbenitez94.criollo`**.

- **Coroutines (`:coroutines*`):** Keyed coroutine execution (`TaskScope`) with `SkipIfActive`,
  `ReplaceActive`, and `Debounce` policies, plus `ViewModel` and Compose adapters.
- **Outcome & Loadable (`:result`):** Cancellation-safe `Outcome<out T>` async triad
  (`Loading` / `Success` / `Error`), `kotlin.Result<T>.toOutcome()`, and progress-aware `Loadable<out T>`.
- **Runtime (`:runtime`):** `retryWithBackoff` with exponential backoff + jitter and cancellation-safe `runCatchingCancellable`.
- **KryptoStore (`:kryptostore*`):** Multiplatform encrypted DataStore backed by Tink, Android Keystore, iOS Keychain, and WebCrypto IndexedDB.
- **UI (`:ui`):** Compose Multiplatform `Color` CSS/ARGB helpers, `WindowSizeClassProvider`, `PlatformSystemBarStyle`, `SelectableTextScope`, and theme/splash bootstrap.
- **Tooling (`:testing`, `:project-conventions`):** JUnit 5 `@Tag` filtering, `MainTestDispatcherExtension`, and shared `.editorconfig` / Detekt policy sync.

Browse the [Knowledge Base MOC](README.md), start with the [Quick Start](guides/quick-start.md), or inspect the [Artifact Matrix](reference/artifact-matrix.md).
