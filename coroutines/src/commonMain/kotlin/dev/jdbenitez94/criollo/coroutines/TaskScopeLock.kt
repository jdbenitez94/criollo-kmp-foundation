package dev.jdbenitez94.criollo.coroutines

internal expect class TaskScopeLock() {
    public fun <T> withLock(block: () -> T): T
}
