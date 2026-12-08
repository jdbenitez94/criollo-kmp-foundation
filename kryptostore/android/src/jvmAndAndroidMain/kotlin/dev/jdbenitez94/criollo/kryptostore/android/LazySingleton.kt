package dev.jdbenitez94.criollo.kryptostore.android

/**
 * Process-local lazy singleton used by Android Context property delegates.
 * Android/JVM only (`jvmAndAndroidMain`) — not compiled for common metadata / JS / Native.
 */
internal class LazySingleton<T>(private val create: () -> T) {
    @Volatile
    private var instance: T? = null
    private val lock = Any()

    fun get(): T = instance ?: synchronized(lock) {
        instance ?: create().also { instance = it }
    }
}
