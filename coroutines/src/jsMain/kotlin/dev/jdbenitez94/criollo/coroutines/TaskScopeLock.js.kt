package dev.jdbenitez94.criollo.coroutines

internal actual class TaskScopeLock {
    actual fun <T> withLock(block: () -> T): T = block()
}
