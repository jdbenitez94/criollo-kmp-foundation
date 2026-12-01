package dev.jdbenitez94.criollo.kryptostore.crypto

/**
 * Test-only injection points for Android crypto (host/instrumented tests). Must remain at defaults in production.
 */
internal object AndroidCryptoTestSeams {
    /** When swapped, bypasses [AndroidKeystoreMasterAeadFactory] (requires JVM host or in-memory AEAD). */
    var androidMasterAeadFactory: AndroidMasterAeadFactory = AndroidKeystoreMasterAeadFactory
}
