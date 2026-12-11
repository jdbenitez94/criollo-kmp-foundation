@file:OptIn(dev.jdbenitez94.criollo.annotations.InternalCriolloApi::class)

package dev.jdbenitez94.criollo.kryptostore.serializers

import okio.Path.Companion.toPath
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/** Android host coverage for KryptostorePaths / FileSystem actuals. */
class KryptostorePathsAndroidHostTest {
    @Test
    fun `when resolve data store file then requires initialize`() {
        kryptostoreAndroidFilesDir = null
        val error = assertFails {
            KryptostorePaths.file("settings.pb")
        }
        assertTrue(error.message.orEmpty().contains("KryptostoreAndroid.initialize"))
    }

    @Test
    fun `when resolve data store file then after install`() {
        val dir = File.createTempFile("ks-ser-files", null).apply {
            delete()
            mkdirs()
        }
        try {
            installKryptostoreAndroidFilesDir(dir.absolutePath.toPath())
            val path = KryptostorePaths.file("settings.pb")
            assertEquals("settings.pb", path.name)
            assertTrue(path.toString().contains("datastore"))
        } finally {
            kryptostoreAndroidFilesDir = null
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when quarantine named web store then no op on android host`() {
        quarantineNamedWebStore("unused")
    }

    @Test
    fun `when platform file system then is system`() {
        assertTrue(kryptostoreFileSystem != null)
        assertTrue(kryptostoreUsesFileStorage)
    }
}
