package dev.jdbenitez94.criollo.testing

import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Shared classpath / package smoke checks for KryptoStore packaging requirements
 * (REQ-PKG-04). Kept here so module jvmTests do not clone the same asserts.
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
