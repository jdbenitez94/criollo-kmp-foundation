package dev.jdbenitez94.criollo.result

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.api.expectThrows
import strikt.assertions.containsExactly
import strikt.assertions.isA
import strikt.assertions.isEqualTo
import kotlin.coroutines.cancellation.CancellationException

class AsOutcomeTest {
    @Test
    fun `when as outcome then emits loading then success`() = runTest {
        val values = flow {
            emit(1)
            emit(2)
        }.asOutcome().toList()

        expectThat(values).containsExactly(
            Outcome.Loading,
            Outcome.Success(1),
            Outcome.Success(2),
        )
    }

    @Test
    fun `when as outcome then emits loading then error`() = runTest {
        val boom = IllegalStateException("boom")
        val values = flow<Int> {
            throw boom
        }.asOutcome().toList()

        expectThat(values).containsExactly(
            Outcome.Loading,
            Outcome.Error(boom),
        )
        expectThat(values[1]).isA<Outcome.Error>().and {
            get { exception }.isEqualTo(boom)
        }
    }

    @Test
    fun `when as outcome then rethrows cancellation exception`() = runTest {
        expectThrows<CancellationException> {
            flow<Int> {
                throw CancellationException("stop")
            }.asOutcome().toList()
        }
    }

    @Test
    fun `when result to outcome then maps success`() {
        expectThat(Result.success(42).toOutcome()).isEqualTo(Outcome.Success(42))
    }

    @Test
    fun `when result to outcome then maps failure`() {
        val boom = IllegalStateException("boom")
        expectThat(Result.failure<Int>(boom).toOutcome()).isEqualTo(Outcome.Error(boom))
    }

    @Test
    fun `when result to outcome then rethrows cancellation exception`() {
        expectThrows<CancellationException> {
            Result.failure<Int>(CancellationException("cancelled")).toOutcome()
        }
    }
}
