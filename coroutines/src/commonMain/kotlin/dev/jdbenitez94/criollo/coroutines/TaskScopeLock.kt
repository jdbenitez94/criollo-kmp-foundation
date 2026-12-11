package dev.jdbenitez94.criollo.coroutines

internal expect class TaskScopeLock() {
    fun <T> withLock(block: () -> T): T
}
