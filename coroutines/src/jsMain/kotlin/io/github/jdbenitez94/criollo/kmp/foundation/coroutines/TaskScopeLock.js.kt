package io.github.jdbenitez94.criollo.kmp.foundation.coroutines

internal actual class TaskScopeLock {
    public actual fun <T> withLock(block: () -> T): T = block()
}
