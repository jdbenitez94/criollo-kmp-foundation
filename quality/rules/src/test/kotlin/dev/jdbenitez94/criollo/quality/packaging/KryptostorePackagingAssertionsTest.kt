package dev.jdbenitez94.criollo.quality.packaging

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class KryptostorePackagingAssertionsTest {
    @Test
    fun `when assert foundation kryptostore package then accepts valid and rejects invalid`() {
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
    fun `when assert jvm classpath excludes forbidden artifacts then accepts clean and rejects forbidden`() {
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
    fun `when assert jvm classpath excludes forbidden artifacts then tokens only uses default classpath`() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
            tokens = listOf("security-crypto", "datastore-tink"),
        )
    }

    @Test
    fun `when assert jvm classpath excludes forbidden artifacts then rejects datastore tink`() {
        assertThrows<AssertionError> {
            KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
                classpath = "/libs/datastore-tink-1.0.jar",
            )
        }
    }

    @Test
    fun `when assert jvm classpath excludes forbidden artifacts then default classpath when property missing`() {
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
