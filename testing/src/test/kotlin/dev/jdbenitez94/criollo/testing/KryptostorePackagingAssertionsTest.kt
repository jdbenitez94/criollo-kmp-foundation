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

    @Test
    fun assertJvmClasspathExcludesForbiddenArtifacts_tokensOnlyUsesDefaultClasspath() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
            tokens = listOf("security-crypto", "datastore-tink"),
        )
    }

    @Test
    fun assertJvmClasspathExcludesForbiddenArtifacts_rejectsDatastoreTink() {
        assertThrows<AssertionError> {
            KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
                classpath = "/libs/datastore-tink-1.0.jar",
            )
        }
    }

    @Test
    fun assertJvmClasspathExcludesForbiddenArtifacts_defaultClasspathWhenPropertyMissing() {
        val key = "java.class.path"
        val previous = System.getProperty(key)
        try {
            System.clearProperty(key)
            KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
        } finally {
            when (previous) {
                null -> System.clearProperty(key)
                else -> System.setProperty(key, previous)
            }
        }
    }
}
