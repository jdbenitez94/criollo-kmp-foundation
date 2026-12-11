package dev.jdbenitez94.criollo.kryptostore.crypto

import dev.jdbenitez94.criollo.quality.packaging.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * classpath + package smoke checks.
 */
class ForbiddenDependenciesTest {
    @Test
    fun `when public api package then is foundation kryptostore`() {
        KryptostorePackagingAssertions.assertFoundationKryptostorePackage(Cipher::class.java.packageName)
    }

    @Test
    fun `when jvm classpath then excludes forbidden artifacts`() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
    }

    @Test
    fun `when encrypted blob magic then unchanged for wire compat`() {
        assertEquals(ENCRYPTED_BLOB_MAGIC, "SVBLENC1")
    }
}
