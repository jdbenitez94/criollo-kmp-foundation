package dev.jdbenitez94.criollo.kryptostore.crypto

/**
 * Optional logging hook for KryptoStore. Default is a no-op so the library has no
 * hard dependency on app logging frameworks.
 */
public fun interface KryptoLog {
    /** Reports an error with optional [t] and a lazily evaluated [msg]. */
    public fun error(t: Throwable?, msg: () -> String)

    /** Built-in [KryptoLog] implementations. */
    public companion object {
        /** Discard all log events. */
        public val NoOp: KryptoLog = KryptoLog { _, _ -> }
    }
}
