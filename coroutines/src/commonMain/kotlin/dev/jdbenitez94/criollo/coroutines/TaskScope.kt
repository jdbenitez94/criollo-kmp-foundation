package dev.jdbenitez94.criollo.coroutines

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

/**
 * Registry of keyed coroutine tasks scoped to a parent [CoroutineScope].
 *
 * Use one instance per lifecycle owner (ViewModel via `taskScope()`, Composable via `rememberTaskScope()`).
 *
 * Implementations must treat Idle/Running resets as identity-guarded: when a job completes, the key
 * returns to [TaskJobState.Idle] only if that same [Job] instance is still registered. Concurrent
 * [launch]/[cancel]/ and completion callbacks are safe from any thread.
 */
public interface TaskScope {
    /**
     * Starts [block] under [key] using [policy], or skips/replaces an existing active job.
     */
    public fun launch(
        key: TaskKey,
        policy: TaskPolicy = TaskPolicy.SkipIfActive,
        block: suspend CoroutineScope.() -> Unit,
    ): TaskLaunchResult

    /** Cancels the active job for [key], if any, and marks it Idle. */
    public fun cancel(key: TaskKey)

    /** Cancels every registered job and resets all keys to Idle. */
    public fun cancelAll()

    /** Returns true when [key] currently has an active job. */
    public fun isActive(key: TaskKey): Boolean
}

/** Creates a [TaskScope] bound to [coroutineScope]. */
public fun TaskScope(coroutineScope: CoroutineScope): TaskScope = DefaultTaskScope(coroutineScope)

internal fun removeJobIfCurrent(
    jobs: MutableMap<TaskKey, Job>,
    key: TaskKey,
    completedJob: Job,
) {
    if (jobs[key] === completedJob) {
        jobs.remove(key)
    }
}
