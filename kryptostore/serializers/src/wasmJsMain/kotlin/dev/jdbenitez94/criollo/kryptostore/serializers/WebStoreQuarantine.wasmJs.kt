package dev.jdbenitez94.criollo.kryptostore.serializers

/**
 * Wasm preferences still fail closed (corruption rethrow). Synchronous `localStorage`
 * quarantine uses JS DOM APIs that are not on the Wasm classpath; best-effort copy is
 * JS-only until a shared Wasm storage helper exists.
 */
internal actual fun quarantineNamedWebStore(@Suppress("UNUSED_PARAMETER") storeKey: String) {
    // no-op — fail-closed handler still rethrows CorruptionException
}
