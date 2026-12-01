package dev.jdbenitez94.criollo.kryptostore.crypto

import org.junit.jupiter.api.Test
import kotlin.test.assertContentEquals

/**
 * Exercises [AndroidKeystoreMasterAeadFactory] against a real Android Keystore (requires connected device/emulator).
 *
 * Not part of JVM host coverage or default Kover aggregation; run via `./gradlew :kryptostore:crypto:assembleAndroidDeviceTest`.
 */
class AndroidKeystoreInstrumentedTest {
    @Test
    fun keystoreMasterAead_encryptDecrypt_roundTrips() {
        val alias = "criollo.p2-crypto.keystore-instrumented"
        val aead = AndroidKeystoreMasterAeadFactory.getOrCreate(alias)
        val associatedData = alias.toByteArray()
        val plain = byteArrayOf(0x0A, 0x0B, 0x0C)
        val cipher = aead.encrypt(plain, associatedData)
        assertContentEquals(plain, aead.decrypt(cipher, associatedData))
    }
}
