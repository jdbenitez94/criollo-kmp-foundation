package dev.jdbenitez94.criollo.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job

/**
 * Opaque handle to a task started by [TaskScope].
 */
public class TaskHandle internal constructor(internal val job: Job) {
    /** Whether the underlying coroutine [Job] is still active. */
    public val isActive: Boolean
        get() = job.isActive

    /** Cancels the task without a cause. */
    public fun cancel() {
        job.cancel()
    }

    /** Cancels the task with the given [cause]. */
    public fun cancel(cause: CancellationException) {
        job.cancel(cause)
    }

    public override fun equals(other: Any?): Boolean = other is TaskHandle && job === other.job

    public override fun hashCode(): Int = job.hashCode()
}
