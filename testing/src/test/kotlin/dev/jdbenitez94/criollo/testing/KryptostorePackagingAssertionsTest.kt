package dev.jdbenitez94.criollo.testing

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class KryptostorePackagingAssertionsTest {
    @Test
    fun assertFoundationKryptostorePackage_acceptsValidAndRejectsInvalid() {
        KryptostorePackagingAssertions.assertFoundationKryptostorePackage(
            "dev.jdbenitez94.criollo.kryptostore.crypto",
        )
        assertThrows<AssertionError> {
            KryptostorePackagingAssertions.assertFoundationKryptostorePackage("com.other.pkg")
        }
        assertThrows<AssertionError> {
            KryptostorePackagingAssertions.assertFoundationKryptostorePackage(
                "dev.jdbenitez94.criollo.kryptostore.composeApp",
            )
        }
    }

    @Test
    fun assertJvmClasspathExcludesForbiddenArtifacts_acceptsCleanAndRejectsForbidden() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
            classpath = "/some/clean/jar.jar",
        )
        assertThrows<AssertionError> {
            KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
                classpath = "/some/security-crypto-1.0.jar",
            )
        }
    }
}
