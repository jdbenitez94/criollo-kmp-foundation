package dev.jdbenitez94.criollo.kryptostore.android

import dev.jdbenitez94.criollo.quality.packaging.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test

class ForbiddenDependenciesTest {
    @Test
    fun `when classpath then excludes security crypto and datastore tink`() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts(
            tokens = listOf("security-crypto", "datastore-tink"),
        )
    }
}
