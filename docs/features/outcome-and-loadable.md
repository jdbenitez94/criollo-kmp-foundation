---
title: "Outcome and Loadable"
description: "UI-oriented async triad Outcome<T>, kotlin.Result.toOutcome(), and progress-aware Loadable<T>."
category: "features"
tags:
  - "result"
  - "outcome"
  - "loadable"
  - "flow"
updated: "2026-11-27"
---

# Outcome and Loadable

`dev.jdbenitez94.criollo.result` provides `Outcome<out T>` (**Loading → Success / Error**) without colliding with `kotlin.Result`, plus `Loadable<out T>` for loads that report progress.

```mermaid
flowchart LR
    FLOW["Flow&lt;T&gt;"] -->|"asOutcome()"| OUT["Outcome&lt;T&gt;<br/>(Loading / Success / Error)"]
    KR["kotlin.Result&lt;T&gt;"] -->|"toOutcome()<br/>(rethrows CancellationException)"| OUT
    LF["LoadFlow&lt;T&gt;"] -->|"asLoadable()"| LOAD["Loadable&lt;T&gt;<br/>(Loading(progress) / Success / Error)"]
    OUT <-->|"toLoadable() / toOutcome()"| LOAD
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:result")
```

## `Outcome<T>` & `asOutcome()`

```kotlin
repository.observeItems()
    .asOutcome()
    .collect { outcome ->
        when (outcome) {
            is Outcome.Loading -> showSpinner()
            is Outcome.Success -> show(outcome.data)
            is Outcome.Error -> showError(outcome.exception)
        }
    }
```

`kotlin.Result<T>.toOutcome()` converts a `kotlin.Result` to `Outcome` while rethrowing `CancellationException` so structured concurrency is preserved.

## `Loadable<T>` (Loads with Progress)

```kotlin
download(url)
    .asLoadable()
    .collect { state ->
        when (state) {
            is Loadable.Loading -> showProgress(state.progress) // null = indeterminate
            is Loadable.Success -> show(state.data)
            is Loadable.Error -> showError(state.exception)
        }
    }
```

Interop: `Loadable.toOutcome()` (drops progress) and `Outcome.toLoadable()` (`Loading` becomes indeterminate).
