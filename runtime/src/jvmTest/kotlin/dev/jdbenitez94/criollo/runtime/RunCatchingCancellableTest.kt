package dev.jdbenitez94.criollo.runtime

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.api.expectThrows
import strikt.assertions.isA
import strikt.assertions.isEqualTo
import strikt.assertions.isFalse
import strikt.assertions.isGreaterThanOrEqualTo
import strikt.assertions.isLessThanOrEqualTo
import strikt.assertions.isNotNull
import strikt.assertions.isNull
import strikt.assertions.isTrue
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

class RunCatchingCancellableTest {
    @Test
    fun `when sync then success`() {
        val result = runCatchingCancellable { "ok" }
        expectThat(result.isSuccess).isTrue()
        expectThat(result.getOrNull()).isEqualTo("ok")
    }

    @Test
    fun `when sync then failure becomes result`() {
        val result = runCatchingCancellable { error("boom") }
        expectThat(result.isFailure).isTrue()
        expectThat(result.exceptionOrNull()?.message).isEqualTo("boom")
    }

    @Test
    fun `when sync then wraps error as failure`() {
        val boom = OutOfMemoryError("simulated")
        val result = runCatchingCancellable { throw boom }
        expectThat(result.isFailure).isTrue()
        expectThat(result.exceptionOrNull()).isA<OutOfMemoryError>()
    }

    @Test
    fun `when sync then rethrows cancellation`() {
        expectThrows<CancellationException> {
            runCatchingCancellable {
                throw CancellationException("cancelled")
            }
        }
    }

    @Test
    fun `when suspend then success`() = runTest {
        val result = suspendRunCatchingCancellable {
            delay(1.milliseconds)
            "ok"
        }
        expectThat(result.isSuccess).isTrue()
        expectThat(result.getOrNull()).isEqualTo("ok")
    }

    @Test
    fun `when suspend then failure becomes result`() = runTest {
        val result = suspendRunCatchingCancellable {
            delay(1.milliseconds)
            error("boom")
        }
        expectThat(result.isFailure).isTrue()
        expectThat(result.exceptionOrNull()).isNotNull()
    }

    @Test
    fun `when suspend then wraps error as failure`() = runTest {
        val boom = OutOfMemoryError("simulated")
        val result = suspendRunCatchingCancellable {
            throw boom
        }
        expectThat(result.isFailure).isTrue()
        expectThat(result.exceptionOrNull()).isA<OutOfMemoryError>()
    }

    @Test
    fun `when suspend then rethrows cancellation`() = runTest {
        expectThrows<CancellationException> {
            suspendRunCatchingCancellable {
                throw CancellationException("cancelled")
            }
        }
    }

    @Test
    fun `when suspend then cancellation during delay does not complete block`() = runTest {
        var completed = false
        val job = launch {
            suspendRunCatchingCancellable {
                delay(1_000.milliseconds)
                completed = true
                "never"
            }
        }
        job.cancel(CancellationException("stop"))
        job.join()
        expectThat(job.isCancelled).isTrue()
        expectThat(completed).isFalse()
    }

    @Test
    fun `when on failure except cancellation then rethrows cancellation`() {
        val result: Result<String> = Result.failure(CancellationException("stop"))
        expectThrows<CancellationException> {
            result.onFailureExceptCancellation { error("should not handle cancellation") }
        }
    }

    @Test
    fun `when on failure except cancellation then handles other errors`() {
        var handled = false
        val result: Result<String> = Result.failure(IllegalStateException("x"))
        result.onFailureExceptCancellation { handled = true }
        expectThat(handled).isTrue()
        expectThat(result.exceptionOrNull()).isNotNull()
    }

    @Test
    fun `when on failure or rethrow then passes through success`() {
        var handled = false
        val result = Result.success("ok").onFailureOrRethrow<IllegalStateException, String> {
            handled = true
        }
        expectThat(handled).isFalse()
        expectThat(result.getOrNull()).isEqualTo("ok")
    }

    @Test
    fun `when on failure or rethrow then rethrows matching type`() {
        val result: Result<String> = Result.failure(IllegalArgumentException("bad"))
        expectThrows<IllegalArgumentException> {
            result.onFailureOrRethrow<IllegalArgumentException, String> { error("no") }
        }
    }

    @Test
    fun `when on failure or rethrow then handles non matching type`() {
        var handled = false
        val result: Result<String> = Result.failure(IllegalStateException("x"))
        result.onFailureOrRethrow<IllegalArgumentException, String> { handled = true }
        expectThat(handled).isTrue()
    }

    @Test
    fun `when get or else cancellable then rethrows cancellation`() {
        val result: Result<String> = Result.failure(CancellationException("stop"))
        expectThrows<CancellationException> {
            result.getOrElseCancellable { "fallback" }
        }
    }

    @Test
    fun `when get or else cancellable then uses fallback for other errors`() {
        val result: Result<String> = Result.failure(IllegalStateException("x"))
        expectThat(result.getOrElseCancellable { "fallback" }).isEqualTo("fallback")
    }

    @Test
    fun `when get or else cancellable then returns success value`() {
        expectThat(Result.success("ok").getOrElseCancellable { "fallback" }).isEqualTo("ok")
    }

    @Test
    fun `when rethrow cancellation then passes through success`() {
        expectThat(Result.success(1).rethrowCancellation().getOrNull()).isEqualTo(1)
        expectThat(Result.success(1).rethrowCancellation().exceptionOrNull()).isNull()
    }

    @Test
    fun `when rethrow cancellation then passes through non cancellation failure`() {
        val result = Result.failure<Int>(IllegalStateException("x")).rethrowCancellation()
        expectThat(result.isFailure).isTrue()
    }
}

class RetryPolicyTest {
    @Test
    fun `when equals then ignores should retry identity`() {
        val a = RetryPolicy(shouldRetry = { true })
        val b = RetryPolicy(shouldRetry = { false })
        expectThat(a).isEqualTo(b)
        expectThat(a.hashCode()).isEqualTo(b.hashCode())
    }

    @Test
    fun `when equals then considers numeric fields`() {
        val a = RetryPolicy(maxAttempts = 2)
        val b = RetryPolicy(maxAttempts = 3)
        expectThat(a == b).isFalse()
    }

    @Test
    fun `when equals then considers initial backoff`() {
        val a = RetryPolicy(initialBackoff = 100.milliseconds, maxBackoff = 1_000.milliseconds)
        val b = RetryPolicy(initialBackoff = 200.milliseconds, maxBackoff = 1_000.milliseconds)
        expectThat(a == b).isFalse()
    }

    @Test
    fun `when equals then considers max backoff`() {
        val a = RetryPolicy(initialBackoff = 100.milliseconds, maxBackoff = 500.milliseconds)
        val b = RetryPolicy(initialBackoff = 100.milliseconds, maxBackoff = 1_000.milliseconds)
        expectThat(a == b).isFalse()
    }

    @Test
    fun `when equals then considers jitter factor`() {
        val a = RetryPolicy(jitterFactor = 0.0)
        val b = RetryPolicy(jitterFactor = 1.0)
        expectThat(a == b).isFalse()
    }

    @Test
    fun `when accepts boundary jitter factors then passes`() {
        expectThat(RetryPolicy(jitterFactor = 0.0).jitterFactor).isEqualTo(0.0)
        expectThat(RetryPolicy(jitterFactor = 1.0).jitterFactor).isEqualTo(1.0)
    }

    @Test
    fun `when rejects negative jitter factor then passes`() {
        expectThrows<IllegalArgumentException> {
            RetryPolicy(jitterFactor = -0.1)
        }
    }

    @Test
    fun `when copy then overrides selected fields`() {
        val base = RetryPolicy(maxAttempts = 2, jitterFactor = 0.0)
        val copied = base.copy(maxAttempts = 5)
        expectThat(copied.maxAttempts).isEqualTo(5)
        expectThat(copied.jitterFactor).isEqualTo(0.0)
        expectThat(copied.initialBackoff).isEqualTo(base.initialBackoff)
    }

    @Test
    fun `when copy then keeps max attempts when only other fields change`() {
        val base = RetryPolicy(maxAttempts = 4, jitterFactor = 0.0)
        val copied = base.copy(jitterFactor = 0.2, shouldRetry = { false })
        expectThat(copied.maxAttempts).isEqualTo(4)
        expectThat(copied.jitterFactor).isEqualTo(0.2)
        expectThat(copied.shouldRetry(IllegalStateException())).isFalse()
    }

    @Test
    @Suppress("KotlinConstantConditions")
    fun `when equals then same instance`() {
        val policy = RetryPolicy()
        expectThat(policy == policy).isTrue()
    }

    @Test
    fun `when equals then rejects null and other types`() {
        val policy = RetryPolicy()
        @Suppress("EqualsNullCall")
        expectThat(policy.equals(null)).isFalse()
        expectThat(policy.equals("RetryPolicy")).isFalse()
    }

    @Test
    fun `when rejects invalid initial backoff then passes`() {
        expectThrows<IllegalArgumentException> {
            RetryPolicy(initialBackoff = 0.milliseconds)
        }
    }

    @Test
    fun `when rejects max backoff below initial then passes`() {
        expectThrows<IllegalArgumentException> {
            RetryPolicy(
                initialBackoff = 100.milliseconds,
                maxBackoff = 50.milliseconds,
            )
        }
    }

    @Test
    fun `when rejects invalid jitter factor then passes`() {
        expectThrows<IllegalArgumentException> {
            RetryPolicy(jitterFactor = 1.5)
        }
    }

    @Test
    fun `when to string then includes numeric fields`() {
        val text = RetryPolicy(maxAttempts = 2, jitterFactor = 0.0).toString()
        expectThat(text.contains("maxAttempts=2")).isTrue()
        expectThat(text.contains("jitterFactor=0.0")).isTrue()
    }
}

class BackoffWithJitterTest {
    @Test
    fun `when jitter stays within expected range then passes`() {
        val base = 100.milliseconds
        val factor = 0.1
        val random = Random(42)
        repeat(50) {
            val slept = backoffWithJitter(base, factor, random)
            expectThat(slept.inWholeMilliseconds).isGreaterThanOrEqualTo(90)
            expectThat(slept.inWholeMilliseconds).isLessThanOrEqualTo(110)
        }
    }
}
