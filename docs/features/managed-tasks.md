---
title: "Managed Tasks (TaskScope)"
description: "Keyed coroutine management with SkipIfActive, ReplaceActive, and Debounce policies for ViewModels and Compose."
category: "features"
tags:
  - "coroutines"
  - "taskscope"
  - "viewmodel"
  - "compose"
updated: "2026-12-01"
---

## Managed Tasks (`TaskScope`)

`TaskScope` provides keyed coroutine job management for ViewModels, Compose UIs, and domain coordinators without fire-and-forget `launch` calls.

```mermaid
flowchart LR
    CALL["tasks.launch(key, policy)"] -->|"SkipIfActive"| SKIP["Skip if Running"]
    CALL -->|"ReplaceActive"| REPL["Cancel Previous and Start"]
    CALL -->|"Debounce(duration)"| DEB["Delay and Coalesce"]
```

## When to Use `TaskScope` vs Flow Operators

| Situation                                          | Prefer                                             |
| :------------------------------------------------- | :------------------------------------------------- |
| One-off actions (submit, sync, save on click)      | `TaskScope` with `SkipIfActive` or `ReplaceActive` |
| Rapid user input coalesced into one side effect    | `TaskPolicy.Debounce(duration)`                    |
| Continuous stream of values (search query, sensor) | `Flow.debounce` + `flatMapLatest`                  |
| State that drives UI directly                      | `StateFlow` / UI state, not task registry          |

`TaskScope` solves **job registry** problems (duplicate submits, cancel-previous, debounced side effects). It does not replace reactive pipelines.

## Dependencies

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:coroutines")
// Optional adapters:
implementation("dev.jdbenitez94.criollo:coroutines-viewmodel")
implementation("dev.jdbenitez94.criollo:coroutines-compose")
```

`kotlinx-coroutines-core` is exposed transitively (`api`) from `coroutines`.

## Core API

| Type               | Role                                                    |
| :----------------- | :------------------------------------------------------ |
| `TaskKey`          | Stable task identifier (`TaskKey.of("feature.action")`) |
| `TaskPolicy`       | `SkipIfActive`, `ReplaceActive`, `Debounce(Duration)`   |
| `TaskLaunchResult` | `Started(handle)` or `Skipped`                          |
| `TaskHandle`       | Cancel a started task without exposing raw `Job`        |
| `TaskScope`        | Registry bound to a parent `CoroutineScope`             |
| `taskState(key)`   | `StateFlow<TaskJobState>` (`Idle` / `Running`)          |

## Usage Patterns

### ViewModel (`coroutines-viewmodel`)

```kotlin
class SignInViewModel(
    private val auth: AuthRepository,
) : ViewModel() {
    private val tasks by taskScope()
    val isSubmitting: StateFlow<Boolean> = tasks
        .taskState(AppTaskKey.SignInSubmit.key)
        .map { it == TaskJobState.Running }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun onSubmit(email: String) {
        tasks.launch(AppTaskKey.SignInSubmit.key, TaskPolicy.SkipIfActive) {
            auth.signIn(email)
        }
    }
}
```

### Compose (`coroutines-compose`)

```kotlin
@Composable
fun RefreshButton(onRefresh: suspend () -> Unit) {
    val tasks = rememberTaskScope()
    Button(
        onClick = {
            tasks.launch(TaskKey.of("ui.refresh"), TaskPolicy.SkipIfActive) {
                onRefresh()
            }
        },
    ) {
        Text("Refresh")
    }
}
```

`rememberTaskScope()` cancels all active tasks automatically when the Composable leaves' composition.

### Typed Keys Pattern

Define keys once per feature using `feature.action` naming to avoid collisions:

```kotlin
sealed interface AppTaskKey {
    val key: TaskKey

    data object SignInSubmit : AppTaskKey {
        override val key: TaskKey = TaskKey.of("auth.sign_in")
    }
}
```

## Concurrency & Cancellation Guarantees

- `TaskKey.of(...)` rejects blank keys with `IllegalArgumentException`.
- Active job maps are protected by platform-appropriate synchronization (`TaskScopeLock` on JVM/Android/Native/JS/Wasm).
- Stale job completions never evict a newer `ReplaceActive` job (`removeJobIfCurrent`).
- `cancel(key)` and `cancelAll()` cancel tracked jobs and reset `taskState(key)` to `TaskJobState.Idle`.

## Anti-Patterns

- **Global singleton `TaskScope`:** Tasks from different screens collide; bind one `TaskScope` per lifecycle owner.
- **Unstructured `Job()` inside `launch`:** Breaks parent scope cancellation.
- **Using `TaskScope` as a UI state holder:** Keep domain/UI state in `StateFlow` and use `TaskScope` strictly for side effect orchestration.
