---
title: "Runtime and Retry"
description: "Cancellation-safe runCatchingCancellable and exponential backoff retryWithBackoff."
category: "features"
tags:
  - "runtime"
  - "retry"
  - "cancellation"
updated: "2026-11-27"
---

# Runtime & Retry

Shared coroutine runtime utilities in `dev.jdbenitez94.criollo.runtime`.

```mermaid
flowchart TD
    START["retryWithBackoff(policy)"] --> RUN["Execute block(attempt)"]
    RUN -->|"Success"| DONE["Return value"]
    RUN -->|"CancellationException"| RETHROW["Rethrow immediately"]
    RUN -->|"Other Throwable"| CHECK{"attempt &lt; maxAttempts<br/>&amp;&amp; shouldRetry(e)?"}
    CHECK -->|"Yes"| DELAY["Delay(backoff + jitter)"] --> RUN
    CHECK -->|"No"| FAIL["Rethrow Throwable"]
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:runtime")
```

## Cancellation-safe `runCatching`

- `runCatchingCancellable { ... }` / `suspendRunCatchingCancellable { ... }`: never swallow `CancellationException`.
- `onFailureExceptCancellation { ... }` / `getOrElseCancellable { ... }` / `rethrowCancellation()`.

## Retry with Backoff

```kotlin
val value = retryWithBackoff(
    policy = RetryPolicy(
        maxAttempts = 3,
        initialBackoff = 100.milliseconds,
        maxBackoff = 5.seconds,
    ),
) { attempt ->
    api.fetch(attempt)
}
```
