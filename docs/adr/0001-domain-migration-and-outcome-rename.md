---
title: "ADR 0001: Domain Migration and Outcome Rename"
description: "Migrate Maven group to dev.jdbenitez94.criollo and rename Result<T> to Outcome<T> in :result."
category: "adr"
tags:
  - "adr"
  - "domain"
  - "result"
  - "outcome"
updated: "2026-12-01"
---

## ADR 0001: Domain Migration and `Outcome` Rename

**Status:** Accepted (Phase 2)

## Context

1. `criollo-kmp-foundation` previously published under `io.github.jdbenitez94.criollo.kmp.foundation`, and needed to align all foundation artifacts under the personal domain `dev.jdbenitez94.criollo`.
2. `Result<out T>` in `:result` collided with `kotlin.Result<T>` whenever both were in scope, forcing consumers to maintain local `typealias Outcome<T>` bridges.

## Decision

- Migrate the Maven group, Kotlin package root, Android namespaces, and Gradle plugin IDs to **`dev.jdbenitez94.criollo`**.
- Keep the `:result` module name and `dev.jdbenitez94.criollo.result` package, while renaming `Result<out T>` → **`Outcome<out T>`**,
  `Flow<T>.asResult()` → **`Flow<T>.asOutcome()`**, and `Loadable<T>.toResult()` → **`Loadable<T>.toOutcome()`**.
- Add **`kotlin.Result<T>.toOutcome()`** with a `CancellationException` rethrow guard so structured concurrency is never swallowed.

```mermaid
flowchart LR
    KR["kotlin.Result<T>"] -->|"toOutcome()<br/>(rethrows CancellationException)"| OUT["Outcome<T><br/>(Loading / Success / Error)"]
    FLOW["Flow<T>"] -->|"asOutcome()"| OUT
    OUT -->|"toLoadable()"| LOAD["Loadable<T><br/>(progress 0f..1f)"]
    LOAD -->|"toOutcome()"| OUT
```

## Consequences

- Zero symbol collision with `kotlin.Result` in consumer codebases.
- Breaking pre-1.0 change (`0.2.1` → `0.3.0`), tracked via Kotlin 2.x `abiValidation()` dumps.
