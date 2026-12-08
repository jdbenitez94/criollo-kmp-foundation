package dev.jdbenitez94.criollo.kryptostore.serializers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

class KryptostorePathsTest {
    @Test
    fun `when file resolves under home datastore on then jvm`() {
        val path = KryptostorePaths.file("settings.pb")
        assertTrue(
            path.toString().endsWith("/.kryptostore/datastore/settings.pb") ||
                path.toString().endsWith("""\.kryptostore\datastore\settings.pb"""),
        )
        assertEquals("settings.pb", path.name)
    }

    @Test
    fun `when file rejects blank and nested then names`() {
        assertFailsWith<IllegalArgumentException> { KryptostorePaths.file("  ") }
        assertFailsWith<IllegalArgumentException> { KryptostorePaths.file("a/b.pb") }
    }

    @Test
    fun `when platform file system then is available on jvm`() {
        assertTrue(kryptostoreFileSystem != null)
        assertTrue(kryptostoreUsesFileStorage)
        val fs = requireKryptostoreFileSystem()
        assertSame(requireKryptostoreFileSystem(fileSystem = fs), fs)
    }

    @Test
    fun `when resolve then fails when user home missing`() {
        val previous = System.getProperty("user.home")
        try {
            System.clearProperty("user.home")
            assertFailsWith<IllegalStateException> {
                KryptostorePaths.file("settings.pb")
            }
        } finally {
            if (previous != null) {
                System.setProperty("user.home", previous)
            }
        }
    }

    @Test
    fun `when quarantine named web store then is no op on jvm`() {
        quarantineNamedWebStore("unused-on-jvm")
    }
}
