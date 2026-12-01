package dev.jdbenitez94.criollo.kryptostore.crypto

import com.google.crypto.tink.Aead
import com.google.crypto.tink.subtle.AesGcmJce

internal class JvmMasterKeyAead(private val appId: String) : Aead {
    private val delegate: Aead by lazy {
        val store = JvmSecureMasterKeyStore.current(appId)
        val keyBytes = store.readOrCreate("$appId.master")
        AesGcmJce(keyBytes)
    }

    public override fun encrypt(plaintext: ByteArray, associatedData: ByteArray?): ByteArray = delegate.encrypt(plaintext, associatedData)

    public override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray?): ByteArray = delegate.decrypt(ciphertext, associatedData)
}

internal interface JvmSecureMasterKeyStore {
    public fun readOrCreate(account: String): ByteArray

    companion object {
        fun current(appId: String = "default"): JvmSecureMasterKeyStore {
            val os = System.getProperty("os.name").lowercase()
            return when {
                os.contains("mac") -> MacOsKeychainMasterKeyStore

                os.contains("win") -> {
                    // P2(C-02): DPAPI or Windows Credential Manager — do not land a partial JNA/CryptoAPI stub.
                    System.err.println(
                        "[kryptostore-crypto] P2 TODO: Windows JVM master-key path uses a plaintext sealed file " +
                            "under ~/.kryptostore/$appId (no DPAPI). Treat as user-profile readable until " +
                            "Win32 CryptProtectData / Credential Manager integration ships.",
                    )
                    PosixSealedFileMasterKeyStore(appId)
                }

                else -> {
                    System.err.println(
                        "[kryptostore-crypto] WARNING: JVM secure master-key storage for '$os' uses a " +
                            "POSIX-sealed file under ~/.kryptostore/$appId (reduced security vs Keychain). " +
                            "Do not use this for production secrets on shared machines.",
                    )
                    PosixSealedFileMasterKeyStore(appId)
                }
            }
        }
    }
}
