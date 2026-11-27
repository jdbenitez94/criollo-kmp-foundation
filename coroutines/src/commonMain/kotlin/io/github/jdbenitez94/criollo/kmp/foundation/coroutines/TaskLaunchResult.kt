package io.github.jdbenitez94.criollo.kmp.foundation.coroutines

/**
 * Outcome of [TaskScope.launch].
 */
public sealed interface TaskLaunchResult {
    public data class Started(val handle: TaskHandle) : TaskLaunchResult

    /** Returned when [TaskPolicy.SkipIfActive] prevented a duplicate launch. */
    public data object Skipped : TaskLaunchResult
}
