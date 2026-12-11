package dev.jdbenitez94.criollo.kryptostore

import dev.jdbenitez94.criollo.quality.packaging.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Packaging and IndexedDB resource sanity checks. */
class CorePackagingTest {
    @Test
    fun `when public api package then is foundation kryptostore`() {
        val pkg = Class.forName(
            "dev.jdbenitez94.criollo.kryptostore.EncryptedProtoDataStoreKt",
        ).packageName
        KryptostorePackagingAssertions.assertFoundationKryptostorePackage(pkg)
    }

    @Test
    fun `when jvm classpath then excludes forbidden artifacts`() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
    }

    @Test
    fun `when indexed db resource then uses app proto database`() {
        val stream = assertNotNull(
            javaClass.classLoader.getResourceAsStream("indexeddb.js"),
            "indexeddb.js must be on the jvmTest classpath",
        )
        val source = stream.bufferedReader().use { it.readText() }
        assertTrue(source.contains("const PROTO_DB_NAME = 'app-proto'"))
        assertFalse(source.contains("localStorage"))
    }
}
