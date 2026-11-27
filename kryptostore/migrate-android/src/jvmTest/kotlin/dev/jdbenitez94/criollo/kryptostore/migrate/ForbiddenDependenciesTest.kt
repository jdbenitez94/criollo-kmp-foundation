package dev.jdbenitez94.criollo.kryptostore.migrate

import dev.jdbenitez94.criollo.testing.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test

/** REQ-PKG-04 */
class ForbiddenDependenciesTest {
    @Test
    fun classpath_excludesSecurityCryptoAndDatastoreTink() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
            tokens = listOf("security-crypto", "datastore-tink"),
        )
    }
}
