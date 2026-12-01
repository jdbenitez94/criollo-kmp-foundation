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
    fun asLoadable_emitsIndeterminateLoadingThenProgressThenSuccess() = runTest {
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
    fun asLoadable_emitsLoadingThenError() = runTest {
        val boom = IllegalStateException("boom")
        val values = flow<LoadEvent<Int>> { throw boom }.asLoadable().toList()

        expectThat(values).containsExactly(
            Loadable.Loading(),
            Loadable.Error(boom),
        )
    }

    @Test
    fun asLoadable_rethrowsCancellationException() = runTest {
        expectThrows<CancellationException> {
            flow<LoadEvent<Int>> { throw CancellationException("stop") }.asLoadable().toList()
        }
    }

    @Test
    fun loadFlow_aliasWorksWithAsLoadable() = runTest {
        val source: LoadFlow<Int> = flow { emit(LoadEvent.Done(42)) }

        expectThat(source.asLoadable().toList()).containsExactly(
            Loadable.Loading(),
            Loadable.Success(42),
        )
    }

    @Test
    fun loading_rejectsOutOfRangeProgress() {
        expectThrows<IllegalArgumentException> { Loadable.Loading(1.5f) }
        expectThrows<IllegalArgumentException> { Loadable.Loading(-0.1f) }
    }

    @Test
    fun loading_acceptsBoundsAndNull() {
        expectThat(Loadable.Loading(0f).progress).isEqualTo(0f)
        expectThat(Loadable.Loading(1f).progress).isEqualTo(1f)
        expectThat(Loadable.Loading().progress).isNull()
    }

    @Test
    fun progress_withCurrentAndTotal_computesFractionAndForwardsUnits() = runTest {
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
    fun progress_secondaryConstructor_nullFractionWhenTotalZero() {
        val progress = LoadEvent.Progress(current = 10L, total = 0L)
        expectThat(progress.fraction).isNull()
        expectThat(progress.total).isEqualTo(0L)
        expectThat(progress.current).isEqualTo(10L)
    }

    @Test
    fun toOutcome_mapsAllStatesAndDropsProgress() {
        val boom = IllegalStateException("boom")
        expectThat(Loadable.Loading(0.5f).toOutcome()).isEqualTo(Outcome.Loading)
        expectThat(Loadable.Success(1).toOutcome()).isEqualTo(Outcome.Success(1))
        expectThat(Loadable.Error(boom).toOutcome()).isEqualTo(Outcome.Error(boom))
    }

    @Test
    fun toLoadable_mapsAllStates() {
        val boom = IllegalStateException("boom")
        expectThat(Outcome.Loading.toLoadable()).isEqualTo(Loadable.Loading())
        expectThat(Outcome.Success(1).toLoadable()).isEqualTo(Loadable.Success(1))
        expectThat(Outcome.Error(boom).toLoadable()).isEqualTo(Loadable.Error(boom))
    }

    @Test
    fun loading_rejectsNegativeCurrentAndTotal() {
        expectThrows<IllegalArgumentException> { Loadable.Loading(current = -1L) }
        expectThrows<IllegalArgumentException> { Loadable.Loading(total = -1L) }
    }
}
