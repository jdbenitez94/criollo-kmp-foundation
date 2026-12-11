package dev.jdbenitez94.criollo.quality.packaging

import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Shared classpath / package smoke checks for KryptoStore packaging requirements.
 * Lives in `:quality:rules` (not published) so foundation jvmTests share asserts
 * without exposing monorepo packaging rules on the `:testing` Maven artifact.
 */
public object KryptostorePackagingAssertions {
    private val forbiddenClasspathTokens = listOf(
        "security-crypto",
        "datastore-tink",
    )

    /** Asserts [packageName] is under the foundation KryptoStore namespace. */
    public fun assertFoundationKryptostorePackage(packageName: String) {
        assertTrue(
            packageName.startsWith("dev.jdbenitez94.criollo.kryptostore"),
            "Unexpected package: $packageName",
        )
        assertFalse(packageName.contains("composeApp"), "Unexpected composeApp in $packageName")
    }

    /** Asserts [classpath] does not contain forbidden artifact [tokens]. */
    public fun assertJvmClasspathExcludesForbiddenArtifacts(classpath: String = System.getProperty("java.class.path").orEmpty(), tokens: List<String> = forbiddenClasspathTokens) {
        tokens.forEach { token ->
            assertFalse(
                classpath.contains(token),
                "Forbidden artifact token '$token' found on jvmTest classpath",
            )
        }
    }
}
