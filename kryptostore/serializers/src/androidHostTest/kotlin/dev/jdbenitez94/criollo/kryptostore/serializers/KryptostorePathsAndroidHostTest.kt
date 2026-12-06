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
    fun resolveDataStoreFile_requiresInitialize() {
        kryptostoreAndroidFilesDir = null
        val error = assertFails {
            KryptostorePaths.file("settings.pb")
        }
        assertTrue(error.message.orEmpty().contains("KryptostoreAndroid.initialize"))
    }

    @Test
    fun resolveDataStoreFile_afterInstall() {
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
    fun quarantineNamedWebStore_noOpOnAndroidHost() {
        quarantineNamedWebStore("unused")
    }

    @Test
    fun platformFileSystem_isSystem() {
        assertTrue(kryptostoreFileSystem != null)
        assertTrue(kryptostoreUsesFileStorage)
    }
}
