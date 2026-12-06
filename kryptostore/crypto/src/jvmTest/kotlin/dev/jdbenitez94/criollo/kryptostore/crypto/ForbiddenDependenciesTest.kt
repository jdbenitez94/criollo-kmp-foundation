package dev.jdbenitez94.criollo.kryptostore.crypto

import dev.jdbenitez94.criollo.testing.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * REQ-PKG-04, REQ-PKG-05 — classpath + package smoke checks.
 */
class ForbiddenDependenciesTest {
    @Test
    fun publicApiPackage_isFoundationKryptostore() {
        KryptostorePackagingAssertions.assertFoundationKryptostorePackage(Cipher::class.java.packageName)
    }

    @Test
    fun jvmClasspath_excludesForbiddenArtifacts() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
    }

    @Test
    fun encryptedBlobMagic_unchangedForWireCompat() {
        assertEquals(ENCRYPTED_BLOB_MAGIC, "SVBLENC1")
    }
}
