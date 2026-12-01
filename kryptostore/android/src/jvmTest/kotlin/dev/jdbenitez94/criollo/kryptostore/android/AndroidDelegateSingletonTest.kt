package dev.jdbenitez94.criollo.kryptostore.android

import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isSameInstanceAs
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.atomic.AtomicInteger

/**
 * REQ-AND-01 — singleton identity for Context delegates (logic under [ContextDataStoreSingleton]).
 * Full Context file round-trips (REQ-AND-02/03) need androidHostTest / device; covered by
 * preferences/core jvmTest factories until host tests are wired in convention.
 */
class AndroidDelegateSingletonTest {
    @Test
    fun lazySingleton_returnsSameInstance() {
        var creates = 0
        val singleton = LazySingleton {
            creates++
            Any()
        }
        val first = singleton.get()
        val second = singleton.get()
        expectThat(first).isSameInstanceAs(second)
        expectThat(creates).isEqualTo(1)
    }

    @Test
    fun lazySingleton_concurrentGet_invokesFactoryOnce() {
        val creates = AtomicInteger(0)
        val singleton = LazySingleton {
            Thread.sleep(5)
            creates.incrementAndGet()
            Any()
        }
        val barrier = CyclicBarrier(8)
        val threads = (1..8).map {
            Thread {
                barrier.await()
                singleton.get()
            }.also { it.start() }
        }
        threads.forEach { it.join() }
        expectThat(creates.get()).isEqualTo(1)
    }
}
