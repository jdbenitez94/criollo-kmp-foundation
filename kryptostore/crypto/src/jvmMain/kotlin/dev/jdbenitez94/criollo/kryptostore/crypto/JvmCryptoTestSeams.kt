package dev.jdbenitez94.criollo.kryptostore.crypto

import com.sun.jna.Pointer
import com.sun.jna.platform.win32.Kernel32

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

    /** Override for [Kernel32.LocalFree] in [WindowsDpapiMasterKeyStore]. */
    @Volatile
    var windowsLocalFreeOverride: ((Pointer) -> Unit)? = null

    fun freeLocalMemory(pointer: Pointer) {
        val override = windowsLocalFreeOverride
        if (override != null) {
            override(pointer)
        } else {
            Kernel32.INSTANCE.LocalFree(pointer)
        }
    }
}
