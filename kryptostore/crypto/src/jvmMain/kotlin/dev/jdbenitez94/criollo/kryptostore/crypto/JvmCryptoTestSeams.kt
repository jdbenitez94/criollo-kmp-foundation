package dev.jdbenitez94.criollo.kryptostore.crypto

/**
 * Test-only injection points for JVM crypto. Must remain null in production so Linux CI never
 * loads Security.framework / Crypt32.
 */
internal object JvmCryptoTestSeams {
    /** When non-null, used instead of loading macOS Security.framework in [MacOsKeychainMasterKeyStore]. */
    @Volatile
    var macOsKeychainSecurityOverride: SecurityLibrary? = null

    /** When non-null, used instead of loading Crypt32 in [WindowsDpapiMasterKeyStore]. */
    @Volatile
    var windowsCrypt32Override: WindowsCrypt32Library? = null
}
