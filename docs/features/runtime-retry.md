---
title: "Runtime and Retry"
description: "Cancellation-safe runCatchingCancellable wrappers and exponential backoff retryWithBackoff."
category: "features"
tags:
  - "runtime"
  - "retry"
  - "cancellation"
updated: "2026-12-01"
---

## Runtime & Retry

`dev.jdbenitez94.criollo.runtime` provides cancellation-safe `Result` wrappers and configurable exponential backoff retries.

```mermaid
flowchart TD
    START["retryWithBackoff(policy)"] --> RUN["Execute block(attempt)"]
    RUN -->|"Success"| DONE["Return value"]
    RUN -->|"CancellationException"| RETHROW["Rethrow immediately"]
    RUN -->|"Other Throwable"| CHECK{"attempt < maxAttempts<br/>and shouldRetry(e)?"}
    CHECK -->|"Yes"| DELAY["Delay(backoff + jitter)"] --> RUN
    CHECK -->|"No"| FAIL["Rethrow Throwable"]
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:runtime")
```

## Cancellation-Safe `runCatching`

Standard-library `runCatching` catches **all** `Throwable`s, including `CancellationException`.
In coroutines, swallowing `CancellationException` breaks structured concurrency
(ViewModel jobs that never stop, delayed cleanup, silent hangs).

| API                                     | Role                                                        |
| :-------------------------------------- | :---------------------------------------------------------- |
| `runCatchingCancellable { ... }`        | Non-suspend; rethrows `CancellationException`               |
| `suspendRunCatchingCancellable { ... }` | Suspend; rethrows `CancellationException`                   |
| `Result.rethrowCancellation()`          | Defensive guard if a `Result` might still hold cancellation |
| `onFailureOrRethrow<E> { ... }`         | Handle failure unless it is type `E` (rethrows `E`)         |
| `onFailureExceptCancellation { ... }`   | Handle failures except `CancellationException`              |
| `getOrElseCancellable { ... }`          | Fallback value without swallowing cancellation              |

```kotlin
val outcome = suspendRunCatchingCancellable { api.fetch() }
    .onFailureExceptCancellation { logger.warn(it) }
    .toOutcome()
```

## Retry with Backoff (`retryWithBackoff`)

`retryWithBackoff` runs a suspend block and retries transient failures with exponential backoff and optional jitter. `CancellationException` is **never** retried.

| Parameter           | Default / Behavior                                            |
| :------------------ | :------------------------------------------------------------ |
| `maxAttempts`       | Total attempts (`>= 1`, 1-based `attempt` passed to `block`)  |
| `initialBackoff`    | Delay before the first retry                                  |
| `maxBackoff`        | Upper cap for exponential backoff                             |
| `backoffMultiplier` | Exponential factor applied per attempt                        |
| `jitterRatio`       | Randomization factor in `0.0..1.0` to avoid thundering herds  |
| `shouldRetry`       | Predicate `(Throwable) -> Boolean` to skip permanent failures |

```kotlin
val payload = retryWithBackoff(
    policy = RetryPolicy(
        maxAttempts = 3,
        initialBackoff = 100.milliseconds,
        maxBackoff = 5.seconds,
    ),
) { attempt ->
    api.fetch(attempt)
}
```

> [!NOTE]
> `RetryPolicy` compares equal by its numeric fields only (`shouldRetry` is excluded from `equals` and `hashCode`).
