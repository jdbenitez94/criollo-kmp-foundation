package dev.jdbenitez94.criollo.result

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlin.coroutines.cancellation.CancellationException

/**
 * Async triad for UI / presentation layers: loading → success or error.
 */
public sealed interface Outcome<out T> {
    /** Successful value. */
    public data class Success<T>(val data: T) : Outcome<T>

    /** Failed load with [exception]. */
    public data class Error(val exception: Throwable) : Outcome<Nothing>

    /** In-flight load without progress detail. */
    public data object Loading : Outcome<Nothing>
}

/**
 * Maps upstream emissions to [Outcome.Success], emits [Outcome.Loading] on start,
 * and [Outcome.Error] when the upstream fails.
 *
 * [CancellationException] is rethrown so structured concurrency is preserved.
 */
public fun <T> Flow<T>.asOutcome(): Flow<Outcome<T>> = map<T, Outcome<T>> { Outcome.Success(it) }
    .onStart { emit(Outcome.Loading) }
    .catch { cause ->
        cause.rethrowIfCancellation()
        emit(Outcome.Error(cause))
    }

/**
 * Converts a [kotlin.Result] to [Outcome].
 *
 * [CancellationException] is rethrown so structured concurrency is preserved.
 */
public fun <T> kotlin.Result<T>.toOutcome(): Outcome<T> {
    exceptionOrNull()?.rethrowIfCancellation()
    return fold(
        onSuccess = { Outcome.Success(it) },
        onFailure = { Outcome.Error(it) },
    )
}

internal fun Throwable.rethrowIfCancellation() {
    if (this is CancellationException) throw this
}
