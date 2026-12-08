@file:OptIn(ExperimentalCoroutinesApi::class)

package dev.jdbenitez94.criollo.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.api.expectThrows
import strikt.assertions.isA
import strikt.assertions.isEqualTo
import strikt.assertions.isFalse
import strikt.assertions.isNotEqualTo
import strikt.assertions.isTrue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.milliseconds

class TaskScopeTest {

    private val testKey = TaskKey.of("test.task")

    /**
     * Starts a long SkipIfActive job that swallows cancellation; returns whether it completed.
     */
    private fun TestScope.launchCancellableLongJob(scope: TaskScope): AtomicBoolean {
        val completed = AtomicBoolean(false)
        scope.launch(testKey, TaskPolicy.SkipIfActive) {
            try {
                delay(1_000.milliseconds)
                completed.set(true)
            } catch (_: CancellationException) {
            }
        }
        runCurrent()
        return completed
    }

    /** Scope + Started handle after scheduling a long SkipIfActive job. */
    private fun TestScope.startLongSkipIfActiveJob(): Pair<TaskScope, TaskLaunchResult.Started> {
        val scope = TaskScope(backgroundScope)
        val started = scope.launch(testKey, TaskPolicy.SkipIfActive) {
            delay(1_000.milliseconds)
        } as TaskLaunchResult.Started
        runCurrent()
        return scope to started
    }

    @Nested
    inner class SkipIfActive {

        @Test
        fun `when skip if active then returns skipped`() = runTest {
            val scope = TaskScope(backgroundScope)
            var executions = 0

            val first = scope.launch(testKey, TaskPolicy.SkipIfActive) {
                executions++
            }
            val second = scope.launch(testKey, TaskPolicy.SkipIfActive) {
                executions++
            }

            runCurrent()
            expectThat(first).isA<TaskLaunchResult.Started>()
            expectThat(second).isEqualTo(TaskLaunchResult.Skipped)
            expectThat(executions).isEqualTo(1)
        }

        @Test
        fun `when launch then uses default skip if active policy`() = runTest {
            val scope = TaskScope(backgroundScope)
            var executions = 0

            scope.launch(testKey) {
                executions++
            }
            val skipped = scope.launch(testKey) {
                executions++
            }

            runCurrent()
            expectThat(skipped).isEqualTo(TaskLaunchResult.Skipped)
            expectThat(executions).isEqualTo(1)
        }

        @Test
        fun `when invoke on completion then allows relaunch after complete`() = runTest {
            val scope = TaskScope(backgroundScope)
            var executions = 0

            scope.launch(testKey, TaskPolicy.SkipIfActive) {
                executions++
            }
            runCurrent()
            expectThat(scope.isActive(testKey)).isFalse()

            val second = scope.launch(testKey, TaskPolicy.SkipIfActive) {
                executions++
            }
            runCurrent()
            expectThat(second).isA<TaskLaunchResult.Started>()
            expectThat(executions).isEqualTo(2)
        }
    }

    @Nested
    inner class ReplaceActive {

        @Test
        fun `when replace active then cancels previous`() = runTest {
            val scope = TaskScope(backgroundScope)
            var lastCompleted = 0

            scope.launch(testKey, TaskPolicy.ReplaceActive) {
                try {
                    delay(1_000.milliseconds)
                    lastCompleted = 1
                } catch (_: CancellationException) {
                }
            }
            scope.launch(testKey, TaskPolicy.ReplaceActive) {
                lastCompleted = 2
            }

            advanceTimeBy(1_500.milliseconds)
            runCurrent()
            expectThat(lastCompleted).isEqualTo(2)
        }

        @Test
        fun `when replace active then never reports idle while replacement runs`() = runTest {
            val scope = TaskScope(backgroundScope)
            val state = scope.taskState(testKey)
            val observed = mutableListOf<TaskJobState>()

            scope.launch(testKey, TaskPolicy.ReplaceActive) {
                try {
                    delay(1_000.milliseconds)
                } catch (_: CancellationException) {
                }
            }
            runCurrent()
            expectThat(state.value).isEqualTo(TaskJobState.Running)

            scope.launch(testKey, TaskPolicy.ReplaceActive) {
                delay(1_000.milliseconds)
            }
            // Drain the canceled job's completion callback before the replacement starts.
            runCurrent()
            observed += state.value
            expectThat(observed.toList()).isEqualTo(listOf(TaskJobState.Running))
            expectThat(scope.isActive(testKey)).isTrue()
        }

        @Test
        fun `when invoke on completion then does not remove replacement job`() = runTest {
            val scope = TaskScope(backgroundScope)

            scope.launch(testKey, TaskPolicy.ReplaceActive) {
                try {
                    delay(1_000.milliseconds)
                } catch (_: CancellationException) {
                }
            }
            scope.launch(testKey, TaskPolicy.ReplaceActive) {
                delay(100.milliseconds)
            }

            advanceTimeBy(150.milliseconds)
            runCurrent()
            expectThat(scope.isActive(testKey)).isFalse()
        }
    }

    @Nested
    inner class Debounce {

        @Test
        fun `when debounce then delays and coalesces`() = runTest {
            val scope = TaskScope(backgroundScope)
            var executions = 0
            var lastValue = 0

            repeat(5) { index ->
                scope.launch(testKey, TaskPolicy.Debounce(300.milliseconds)) {
                    lastValue = index
                    executions++
                }
                advanceTimeBy(50.milliseconds)
            }

            advanceTimeBy(300.milliseconds)
            runCurrent()
            expectThat(executions).isEqualTo(1)
            expectThat(lastValue).isEqualTo(4)
        }

        @Test
        fun `when debounce then cancellation during delay`() = runTest {
            val scope = TaskScope(backgroundScope)
            var executions = 0

            scope.launch(testKey, TaskPolicy.Debounce(300.milliseconds)) {
                executions = 1
            }
            advanceTimeBy(100.milliseconds)
            scope.launch(testKey, TaskPolicy.Debounce(300.milliseconds)) {
                executions = 2
            }
            advanceTimeBy(300.milliseconds)
            runCurrent()
            expectThat(executions).isEqualTo(2)
        }
    }

    @Nested
    inner class Cancel {

        @Test
        fun `when cancel key then stops job`() = runTest {
            val scope = TaskScope(backgroundScope)
            val completed = launchCancellableLongJob(scope)
            scope.cancel(testKey)
            advanceTimeBy(1_500.milliseconds)
            runCurrent()
            expectThat(completed.get()).isFalse()
            expectThat(scope.isActive(testKey)).isFalse()
        }

        @Test
        fun `when cancel all then clears registry`() = runTest {
            val scope = TaskScope(backgroundScope)
            val completed = launchCancellableLongJob(scope)
            scope.cancelAll()
            advanceTimeBy(1_500.milliseconds)
            runCurrent()
            expectThat(completed.get()).isFalse()
            expectThat(scope.isActive(testKey)).isFalse()

            var relaunched = false
            val result = scope.launch(testKey, TaskPolicy.SkipIfActive) {
                relaunched = true
            }
            runCurrent()
            expectThat(result).isA<TaskLaunchResult.Started>()
            expectThat(relaunched).isTrue()
        }

        @Test
        fun `when cancel missing key then is no op`() = runTest {
            TaskScope(backgroundScope).cancel(TaskKey.of("missing"))
        }

        @Test
        fun `when parent scope cancellation then cancels child tasks`() = runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            val parentJob = SupervisorJob()
            val parentScope = CoroutineScope(parentJob + dispatcher)
            val scope = TaskScope(parentScope)
            var completed = false

            scope.launch(testKey, TaskPolicy.SkipIfActive) {
                try {
                    delay(1_000.milliseconds)
                    completed = true
                } catch (_: CancellationException) {
                }
            }
            runCurrent()
            parentJob.cancel()
            advanceTimeBy(1_500.milliseconds)
            runCurrent()
            expectThat(completed).isFalse()
        }
    }

    @Nested
    inner class TaskState {

        @Test
        fun `when task state then starts idle and tracks running`() = runTest {
            val scope = TaskScope(backgroundScope)
            val state = scope.taskState(testKey)

            expectThat(state.value).isEqualTo(TaskJobState.Idle)

            scope.launch(testKey, TaskPolicy.SkipIfActive) {
                delay(1_000.milliseconds)
            }
            runCurrent()
            expectThat(state.value).isEqualTo(TaskJobState.Running)

            scope.cancel(testKey)
            runCurrent()
            expectThat(state.value).isEqualTo(TaskJobState.Idle)
        }

        @Test
        fun `when cancel all then resets task state`() = runTest {
            val scope = TaskScope(backgroundScope)
            val state = scope.taskState(testKey)

            scope.launch(testKey, TaskPolicy.SkipIfActive) {
                delay(1_000.milliseconds)
            }
            runCurrent()
            expectThat(state.value).isEqualTo(TaskJobState.Running)

            scope.cancelAll()
            runCurrent()
            expectThat(state.value).isEqualTo(TaskJobState.Idle)
        }

        @Test
        fun `when is active missing key then is false`() = runTest {
            expectThat(TaskScope(backgroundScope).isActive(TaskKey.of("missing"))).isFalse()
        }

        @Test
        fun `when is active then false when job cancelled via handle before completion callback`() = runTest {
            val (scope, started) = startLongSkipIfActiveJob()
            expectThat(scope.isActive(testKey)).isTrue()
            started.handle.cancel()
            // Completion has not been drained, so the canceled Job is still registered.
            expectThat(scope.isActive(testKey)).isFalse()

            val relaunched = scope.launch(testKey, TaskPolicy.SkipIfActive) {
                delay(1_000.milliseconds)
            }
            expectThat(relaunched).isA<TaskLaunchResult.Started>()
            expectThat(scope.isActive(testKey)).isTrue()
        }

        @Test
        fun `when task state then requires default task scope`() {
            val unsupportedScope = object : TaskScope {
                override fun launch(
                    key: TaskKey,
                    policy: TaskPolicy,
                    block: suspend CoroutineScope.() -> Unit,
                ): TaskLaunchResult = TaskLaunchResult.Skipped

                override fun cancel(key: TaskKey) = Unit

                override fun cancelAll() = Unit

                override fun isActive(key: TaskKey): Boolean = false
            }

            expectThrows<IllegalStateException> {
                unsupportedScope.taskState(testKey)
            }
        }
    }

    @Nested
    inner class KeysAndHandles {

        @Test
        fun `when blank key then throws`() {
            expectThrows<IllegalArgumentException> {
                TaskKey.of(" ")
            }
        }

        @Test
        fun `when task key then equality and string`() {
            val first = TaskKey.of("feature.action")
            val same = TaskKey.of("feature.action")
            val other = TaskKey.of("other")

            expectThat(first).isEqualTo(same)
            expectThat(first.hashCode()).isEqualTo(same.hashCode())
            expectThat(first.toString()).isEqualTo("feature.action")
            expectThat(first == other).isFalse()
            expectThat(first.equals("feature.action")).isFalse()
        }

        @Test
        fun `when task handle then exposes job lifecycle`() = runTest {
            val (_, started) = startLongSkipIfActiveJob()
            expectThat(started.handle.isActive).isTrue()
            started.handle.cancel()
            runCurrent()
            expectThat(started.handle.isActive).isFalse()
            started.handle.cancel(CancellationException("cancelled"))
        }

        @Test
        fun `when task handle then equality uses job identity`() = runTest {
            val scope = TaskScope(backgroundScope)
            val first = scope.launch(testKey, TaskPolicy.SkipIfActive) {
                delay(1_000.milliseconds)
            } as TaskLaunchResult.Started
            val sameJob = first.handle
            val relaunched = scope.launch(testKey, TaskPolicy.ReplaceActive) {
                delay(1_000.milliseconds)
            } as TaskLaunchResult.Started

            runCurrent()
            expectThat(first.handle).isEqualTo(sameJob)
            expectThat(first.handle.hashCode()).isEqualTo(sameJob.hashCode())
            expectThat(first.handle).isNotEqualTo(relaunched.handle)
            expectThat(first.handle.equals("other")).isFalse()
        }
    }

    @Nested
    inner class Concurrency {

        @Test
        fun `when concurrent launch cancel then survives multi thread stress`() = runTest {
            val scope = TaskScope(backgroundScope)
            val state = scope.taskState(testKey)
            val threads = 8
            val iterations = 200
            val pool = Executors.newFixedThreadPool(threads)
            val start = CountDownLatch(1)
            val ops = AtomicInteger(0)

            repeat(threads) {
                pool.submit {
                    start.await()
                    repeat(iterations) { index ->
                        when (index % 3) {
                            0 -> scope.launch(testKey, TaskPolicy.ReplaceActive) {
                                delay(5.milliseconds)
                            }

                            1 -> scope.cancel(testKey)

                            else -> scope.launch(testKey, TaskPolicy.SkipIfActive) {
                                delay(5.milliseconds)
                            }
                        }
                        state.value
                        scope.isActive(testKey)
                        ops.incrementAndGet()
                    }
                }
            }

            start.countDown()
            pool.shutdown()
            expectThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue()
            advanceTimeBy(1_000.milliseconds)
            runCurrent()
            expectThat(ops.get()).isEqualTo(threads * iterations)
            expectThat(state.value).isEqualTo(TaskJobState.Idle)
        }
    }
}
