package io.github.jdbenitez94.criollo.kmp.foundation.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job

/**
 * Opaque handle to a task started by [TaskScope].
 */
public class TaskHandle internal constructor(internal val job: Job) {
    public val isActive: Boolean
        get() = job.isActive

    public fun cancel() {
        job.cancel()
    }

    public fun cancel(cause: CancellationException) {
        job.cancel(cause)
    }

    public override fun equals(other: Any?): Boolean = other is TaskHandle && job === other.job

    public override fun hashCode(): Int = job.hashCode()
}
