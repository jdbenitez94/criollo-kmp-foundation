package dev.jdbenitez94.criollo.kryptostore.serializers

import dev.jdbenitez94.criollo.testing.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test

class ForbiddenDependenciesTest {
    @Test
    fun `when public api package then is foundation kryptostore`() {
        KryptostorePackagingAssertions.assertFoundationKryptostorePackage(
            EncryptedProtoSerializer::class.java.packageName,
        )
    }

    @Test
    fun `when jvm classpath then excludes forbidden artifacts`() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
    }
}
