---
title: "Outcome and Loadable"
description: "UI-oriented async triad Outcome<T>, kotlin.Result.toOutcome(), and progress-aware Loadable<T>."
category: "features"
tags:
  - "result"
  - "outcome"
  - "loadable"
  - "flow"
updated: "2026-12-01"
---

## Outcome and Loadable

`dev.jdbenitez94.criollo.result` provides `Outcome<out T>` (**Loading → Success / Error**) without colliding with
`kotlin.Result`, plus `Loadable<out T>` for long-running loads that report progress.

```mermaid
flowchart LR
    FLOW["Flow<T>"] -->|"asOutcome()"| OUT["Outcome<T><br/>(Loading / Success / Error)"]
    KR["kotlin.Result<T>"] -->|"toOutcome()<br/>(rethrows CancellationException)"| OUT
    LF["LoadFlow<T>"] -->|"asLoadable()"| LOAD["Loadable<T><br/>(Loading(progress) / Success / Error)"]
    OUT -->|"toLoadable()"| LOAD
    LOAD -->|"toOutcome()"| OUT
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:result")
```

## `Outcome<out T>`

`Outcome<out T>` models the standard presentation-layer async triad:

- `Outcome.Loading` — operation in flight
- `Outcome.Success<T>(val data: T)` — terminal or emitted value
- `Outcome.Error(val exception: Throwable)` — non-cancellation failure

### Flow Adapter (`asOutcome()`)

```kotlin
repository.observeItems()
    .asOutcome()
    .collect { outcome ->
        when (outcome) {
            is Outcome.Loading -> showSpinner()
            is Outcome.Success -> render(outcome.data)
            is Outcome.Error -> showError(outcome.exception)
        }
    }
```

> [!IMPORTANT]
> `asOutcome()` rethrows `CancellationException` before emitting `Outcome.Error`, preserving structured concurrency.

### `kotlin.Result<T>.toOutcome()`

Converts a standard library `kotlin.Result<T>` into `Outcome<T>` while guarding against swallowed cancellations:

```kotlin
val outcome: Outcome<User> = suspendRunCatchingCancellable { api.fetchUser() }.toOutcome()
```

If the `kotlin.Result` holds a `CancellationException`, `toOutcome()` rethrows it instead of wrapping it in `Outcome.Error`.

## `Loadable<out T>` (Progress-Aware Loads)

Use `Loadable<out T>` when the UI needs a determinate or indeterminate progress bar (downloads, uploads, syncs).

| Upstream `LoadEvent`                 | Emitted `Loadable`                                             |
| :----------------------------------- | :------------------------------------------------------------- |
| Collection start                     | `Loadable.Loading()` (indeterminate)                           |
| `LoadEvent.Progress(fraction)`       | `Loadable.Loading(progress = fraction)`                        |
| `LoadEvent.Progress(current, total)` | `Loadable.Loading(progress = current / total, current, total)` |
| `LoadEvent.Done(value)`              | `Loadable.Success(value)`                                      |
| Upstream failure                     | `Loadable.Error(cause)` (`CancellationException` is rethrown)  |

```kotlin
fun download(url: String): LoadFlow<ByteArray> = flow {
    emit(LoadEvent.Progress(current = 50L, total = 100L))
    emit(LoadEvent.Done(bytes))
}

download(url)
    .asLoadable()
    .collect { state ->
        when (state) {
            is Loadable.Loading -> showProgress(state.progress) // null = indeterminate
            is Loadable.Success -> saveFile(state.data)
            is Loadable.Error -> showError(state.exception)
        }
    }
```

### Validation Invariants & Interop

- `Loadable.Loading` validates `progress in 0f..1f` (or `null`), `current >= 0L` (or `null`), and `total >= 0L` (or `null`), throwing `IllegalArgumentException` otherwise.
- `Loadable<T>.toOutcome()` drops progress metadata and maps `Loadable.Loading` → `Outcome.Loading`.
- `Outcome<T>.toLoadable()` maps `Outcome.Loading` → indeterminate `Loadable.Loading()`.
