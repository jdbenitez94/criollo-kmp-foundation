package dev.jdbenitez94.criollo.coroutines

/**
 * Outcome of [TaskScope.launch].
 */
public sealed interface TaskLaunchResult {
    /** Launch started; [handle] tracks the registered job. */
    public data class Started(val handle: TaskHandle) : TaskLaunchResult

    /** Returned when [TaskPolicy.SkipIfActive] prevented a duplicate launch. */
    public data object Skipped : TaskLaunchResult
}
