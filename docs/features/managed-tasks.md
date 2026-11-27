---
title: "Managed Tasks (TaskScope)"
description: "Keyed coroutine management with SkipIfActive, ReplaceActive, and Debounce policies."
category: "features"
tags:
  - "coroutines"
  - "taskscope"
  - "viewmodel"
  - "compose"
updated: "2026-11-27"
---

# Managed Tasks (`TaskScope`)

Keyed coroutine management for ViewModels and Compose without fire-and-forget `launch` calls.

```mermaid
flowchart LR
    CALL["tasks.launch(key, policy)"] -->|"SkipIfActive"| SKIP["Skip if Running"]
    CALL -->|"ReplaceActive"| REPL["Cancel Previous and Start"]
    CALL -->|"Debounce(duration)"| DEB["Delay &amp; Coalesce"]
```

## Dependencies

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
api("dev.jdbenitez94.criollo:coroutines")
// Optional adapters:
implementation("dev.jdbenitez94.criollo:coroutines-viewmodel")
implementation("dev.jdbenitez94.criollo:coroutines-compose")
```

## Core Types

| Type               | Role                                                    |
|:-------------------|:--------------------------------------------------------|
| `TaskKey`          | Stable task identifier (`TaskKey.of("feature.action")`) |
| `TaskPolicy`       | `SkipIfActive`, `ReplaceActive`, `Debounce(Duration)`   |
| `TaskLaunchResult` | `Started(handle)` or `Skipped`                          |
| `TaskHandle`       | Cancel a started task without exposing raw `Job`        |
| `TaskScope`        | Registry bound to a parent `CoroutineScope`             |
| `taskState(key)`   | `StateFlow<TaskJobState>` (`Idle` / `Running`)          |

## ViewModel & Compose Usage

```kotlin
class SignInViewModel : ViewModel() {
    private val tasks by taskScope()

    fun onSubmit() {
        tasks.launch(TaskKey.of("auth.sign_in"), TaskPolicy.SkipIfActive) {
            // side effect
        }
    }
}

@Composable
fun SignInScreen() {
    val tasks = rememberTaskScope()
    // cancels all tasks on Composable dispose
}
```
