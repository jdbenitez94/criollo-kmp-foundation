package dev.jdbenitez94.criollo.coroutines

internal actual class TaskScopeLock {
    public actual fun <T> withLock(block: () -> T): T = block()
}
