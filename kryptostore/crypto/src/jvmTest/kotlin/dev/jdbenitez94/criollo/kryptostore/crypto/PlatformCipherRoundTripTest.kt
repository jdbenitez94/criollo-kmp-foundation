package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isFalse
import java.nio.file.Files
import kotlin.test.assertFails

/** Permissions best-effort and DB name constant checks. */
class PlatformCipherRoundTripTest {
    @Test
    fun `when jvm cipher round trips with aad then and rejects wrong aad`() = runTest {
        val home = Files.createTempDirectory("kryptostore-crypto-test").toFile()
        val previousHome = System.getProperty("user.home")
        System.setProperty("user.home", home.absolutePath)
        try {
            val appId = "roundtrip-${System.nanoTime()}"
            val stack = createPlatformCryptoStack(appId)
            val runtime = CryptoRuntime(stack)
            runtime.initialize()

            val aad = "store|v1".encodeToByteArray()
            val plain = "hello-kryptostore".encodeToByteArray()
            val cipher = runtime.cipher
            val encrypted = cipher.encrypt(plain, aad)
            val decrypted = cipher.decrypt(encrypted, aad)
            expectThat(decrypted.toList()).isEqualTo(plain.toList())

            assertFails {
                cipher.decrypt(encrypted, "wrong|v1".encodeToByteArray())
            }
        } finally {
            if (previousHome != null) {
                System.setProperty("user.home", previousHome)
            } else {
                System.clearProperty("user.home")
            }
            home.deleteRecursively()
        }
    }

    @Test
    fun `when web crypto db name then is indexed db not local storage`() {
        expectThat(WEB_CRYPTO_DB_NAME).isEqualTo("app-crypto")
        val workerSource = javaClass.classLoader
            .getResourceAsStream("crypto-worker-source.js")
            ?.bufferedReader()
            ?.readText()
        // Resource may be absent on jvmTest classpath; assert constant + optional file.
        if (workerSource != null) {
            expectThat(workerSource.contains("const CRYPTO_DB_NAME = 'app-crypto'")).isEqualTo(true)
            expectThat(workerSource.contains("CRYPTO_DB_VERSION = 1")).isEqualTo(true)
            expectThat(workerSource.contains("localStorage")).isFalse()
            expectThat(workerSource.contains("rotateIfNeeded")).isEqualTo(true)
        }
    }
}
