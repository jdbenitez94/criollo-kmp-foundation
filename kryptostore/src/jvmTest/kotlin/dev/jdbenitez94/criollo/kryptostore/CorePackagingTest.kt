package dev.jdbenitez94.criollo.kryptostore

import dev.jdbenitez94.criollo.testing.KryptostorePackagingAssertions
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** REQ-PKG-04, REQ-PKG-05; IndexedDB resource sanity for REQ-STO-02. */
class CorePackagingTest {
    @Test
    fun publicApiPackage_isFoundationKryptostore() {
        val pkg = Class.forName(
            "dev.jdbenitez94.criollo.kryptostore.EncryptedProtoDataStoreKt",
        ).packageName
        KryptostorePackagingAssertions.assertFoundationKryptostorePackage(pkg)
    }

    @Test
    fun jvmClasspath_excludesForbiddenArtifacts() {
        KryptostorePackagingAssertions.assertJvmClasspathExcludesForbiddenArtifacts()
    }

    @Test
    fun indexedDbResource_usesAppProtoDatabase() {
        val stream = assertNotNull(
            javaClass.classLoader.getResourceAsStream("indexeddb.js"),
            "indexeddb.js must be on the jvmTest classpath",
        )
        val source = stream.bufferedReader().use { it.readText() }
        assertTrue(source.contains("const PROTO_DB_NAME = 'app-proto'"))
        assertFalse(source.contains("localStorage"))
    }
}
