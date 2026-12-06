package dev.jdbenitez94.criollo.result

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlin.coroutines.cancellation.CancellationException

/**
 * Async state for long-running loads that can report progress (downloads, uploads, sync).
 *
 * Use [Outcome] when a plain spinner is enough; use [Loadable] when the UI needs a progress bar.
 */
public sealed interface Loadable<out T> {
    /**
     * Load in flight. [progress] is a fraction in `0f..1f`, or `null` when indeterminate.
     * [current] and [total] optionally track raw units (e.g. bytes); when [progress] is `null`
     * and [current] != null and [total] != null && [total] > 0, [progress] is not autofilled
     * unless constructed via [LoadEvent.Progress] or explicitly provided.
     */
    public data class Loading(val progress: Float? = null, val current: Long? = null, val total: Long? = null) : Loadable<Nothing> {
        init {
            require(progress == null || progress in 0f..1f) {
                "progress must be in 0f..1f or null, was $progress"
            }
            require(current == null || current >= 0L) {
                "current must be >= 0 or null, was $current"
            }
            require(total == null || total >= 0L) {
                "total must be >= 0 or null, was $total"
            }
        }
    }

    /** Successful value. */
    public data class Success<T>(val data: T) : Loadable<T>

    /** Failed load with [exception]. */
    public data class Error(val exception: Throwable) : Loadable<Nothing>
}

/**
 * Events emitted by a producer that reports progress before delivering its value.
 */
public sealed interface LoadEvent<out T> {
    /** Intermediate progress. [fraction] in `0f..1f`, or `null` when indeterminate. */
    public data class Progress(val fraction: Float? = null, val current: Long? = null, val total: Long? = null) : LoadEvent<Nothing> {
        public constructor(current: Long, total: Long?) : this(
            fraction = if (total != null && total > 0L) {
                (current.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            },
            current = current,
            total = total,
        )
    }

    /** Final (or next) value. */
    public data class Done<T>(val value: T) : LoadEvent<T>
}

/** Shorthand for a [Flow] of [LoadEvent]s, e.g. the return type of download or upload producer. */
public typealias LoadFlow<T> = Flow<LoadEvent<T>>

/**
 * Maps [LoadEvent]s to [Loadable]: emits [Loadable.Loading] (indeterminate) on start,
 * [LoadEvent.Progress] to [Loadable.Loading] with progress, [LoadEvent.Done] to [Loadable.Success],
 * and upstream failures to [Loadable.Error].
 *
 * [CancellationException] is rethrown so structured concurrency is preserved.
 */
public fun <T> LoadFlow<T>.asLoadable(): Flow<Loadable<T>> = map<LoadEvent<T>, Loadable<T>> { event ->
    when (event) {
        is LoadEvent.Progress -> Loadable.Loading(event.fraction, event.current, event.total)
        is LoadEvent.Done -> Loadable.Success(event.value)
    }
}
    .onStart { emit(Loadable.Loading()) }
    .catch { cause ->
        cause.rethrowIfCancellation()
        emit(Loadable.Error(cause))
    }

/** Converts to [Outcome]; progress information is dropped. */
public fun <T> Loadable<T>.toOutcome(): Outcome<T> =
    when (this) {
        is Loadable.Loading -> {
            Outcome.Loading
        }

        is Loadable.Success -> {
            Outcome.Success(data)
        }

        else -> {
            Outcome.Error((this as Loadable.Error).exception)
        }
    }

/** Converts to [Loadable]; [Outcome.Loading] becomes an indeterminate [Loadable.Loading]. */
public fun <T> Outcome<T>.toLoadable(): Loadable<T> =
    when (this) {
        is Outcome.Loading -> {
            Loadable.Loading()
        }

        is Outcome.Success -> {
            Loadable.Success(data)
        }

        else -> {
            Loadable.Error((this as Outcome.Error).exception)
        }
    }
