package dev.jdbenitez94.criollo.result

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.api.expectThrows
import strikt.assertions.containsExactly
import strikt.assertions.isEqualTo
import strikt.assertions.isNull
import kotlin.coroutines.cancellation.CancellationException

class LoadableTest {
    @Test
    fun `when as loadable then emits indeterminate loading then progress then success`() = runTest {
        val values = flow {
            emit(LoadEvent.Progress(0.25f))
            emit(LoadEvent.Progress())
            emit(LoadEvent.Done("ok"))
        }.asLoadable().toList()

        expectThat(values).containsExactly(
            Loadable.Loading(),
            Loadable.Loading(0.25f),
            Loadable.Loading(null),
            Loadable.Success("ok"),
        )
    }

    @Test
    fun `when as loadable then emits loading then error`() = runTest {
        val boom = IllegalStateException("boom")
        val values = flow<LoadEvent<Int>> { throw boom }.asLoadable().toList()

        expectThat(values).containsExactly(
            Loadable.Loading(),
            Loadable.Error(boom),
        )
    }

    @Test
    fun `when as loadable then rethrows cancellation exception`() = runTest {
        expectThrows<CancellationException> {
            flow<LoadEvent<Int>> { throw CancellationException("stop") }.asLoadable().toList()
        }
    }

    @Test
    fun `when load flow then alias works with as loadable`() = runTest {
        val source: LoadFlow<Int> = flow { emit(LoadEvent.Done(42)) }

        expectThat(source.asLoadable().toList()).containsExactly(
            Loadable.Loading(),
            Loadable.Success(42),
        )
    }

    @Test
    fun `when loading then rejects out of range progress`() {
        expectThrows<IllegalArgumentException> { Loadable.Loading(1.5f) }
        expectThrows<IllegalArgumentException> { Loadable.Loading(-0.1f) }
    }

    @Test
    fun `when loading then accepts bounds and null`() {
        expectThat(Loadable.Loading(0f).progress).isEqualTo(0f)
        expectThat(Loadable.Loading(1f).progress).isEqualTo(1f)
        expectThat(Loadable.Loading().progress).isNull()
    }

    @Test
    fun `when progress with current and total then computes fraction and forwards units`() = runTest {
        val values = flow {
            emit(LoadEvent.Progress(current = 50L, total = 100L))
            emit(LoadEvent.Progress(current = 50L, total = null))
            emit(LoadEvent.Done("ok"))
        }.asLoadable().toList()

        expectThat(values).containsExactly(
            Loadable.Loading(),
            Loadable.Loading(progress = 0.5f, current = 50L, total = 100L),
            Loadable.Loading(progress = null, current = 50L, total = null),
            Loadable.Success("ok"),
        )
    }

    @Test
    fun `when progress secondary constructor then null fraction when total zero`() {
        val progress = LoadEvent.Progress(current = 10L, total = 0L)
        expectThat(progress.fraction).isNull()
        expectThat(progress.total).isEqualTo(0L)
        expectThat(progress.current).isEqualTo(10L)
    }

    @Test
    fun `when to outcome then maps all states and drops progress`() {
        val boom = IllegalStateException("boom")
        expectThat(Loadable.Loading(0.5f).toOutcome()).isEqualTo(Outcome.Loading)
        expectThat(Loadable.Success(1).toOutcome()).isEqualTo(Outcome.Success(1))
        expectThat(Loadable.Error(boom).toOutcome()).isEqualTo(Outcome.Error(boom))
    }

    @Test
    fun `when to loadable then maps all states`() {
        val boom = IllegalStateException("boom")
        expectThat(Outcome.Loading.toLoadable()).isEqualTo(Loadable.Loading())
        expectThat(Outcome.Success(1).toLoadable()).isEqualTo(Loadable.Success(1))
        expectThat(Outcome.Error(boom).toLoadable()).isEqualTo(Loadable.Error(boom))
    }

    @Test
    fun `when loading then rejects negative current and total`() {
        expectThrows<IllegalArgumentException> { Loadable.Loading(current = -1L) }
        expectThrows<IllegalArgumentException> { Loadable.Loading(total = -1L) }
    }
}
