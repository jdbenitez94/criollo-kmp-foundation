package dev.jdbenitez94.criollo.coroutines

internal actual class TaskScopeLock {
    private val lock = Any()

    actual fun <T> withLock(block: () -> T): T = synchronized(lock, block)
}
