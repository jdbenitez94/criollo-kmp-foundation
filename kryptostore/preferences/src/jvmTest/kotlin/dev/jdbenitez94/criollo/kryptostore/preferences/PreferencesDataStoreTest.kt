package dev.jdbenitez94.criollo.kryptostore.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.jdbenitez94.criollo.kryptostore.crypto.StoreRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import org.junit.jupiter.api.Test
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher as PrefsTestCipher
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions as PrefsTestOptions
import dev.jdbenitez94.criollo.kryptostore.serializers.StoreLocator as PrefsTestLocator

class PlainPreferencesDataStoreTest {
    @Test
    fun `when plain prefs then round trip without cipher`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-plain-prefs").toFile()
        try {
            val path = dir.resolve("remember.preferences_pb").absolutePath.toPath()
            val store = createPlainPreferencesDataStore(
                locator = PrefsTestLocator.platform(producePath = { path }, name = "remember"),
            )
            val emailKey = stringPreferencesKey("email")
            val flagKey = booleanPreferencesKey("remember")

            store.edit { prefs ->
                prefs[emailKey] = "user@example.com"
                prefs[flagKey] = true
            }

            val prefs = store.data.first()
            assertEquals("user@example.com", prefs[emailKey])
            assertEquals(true, prefs[flagKey])
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when plain prefs path validation then on access`() = runTest {
        val store = createPlainPreferencesDataStore(producePath = { "/tmp/not-prefs-ext".toPath() })
        assertFailsWith<IllegalArgumentException> {
            store.data.first()
        }
    }

    @Test
    fun `when named locator on jvm then fails closed`() {
        assertFails {
            createPlainPreferencesDataStore(locator = PrefsTestLocator.named("remember-email"))
        }
    }

    @Test
    fun `when require preferences pb extension then rejects bad name`() {
        assertFailsWith<IllegalArgumentException> {
            "/tmp/settings.pb".toPath().requirePreferencesPbExtension()
        }
    }
}

/** Named fail-closed off-web and encrypted prefs file round-trip. */
class EncryptedPreferencesDataStoreTest {
    @Test
    fun `when encrypted prefs then file round trip`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-enc-prefs").toFile()
        try {
            val path = dir.resolve("secure.preferences_pb").absolutePath.toPath()
            val key = booleanPreferencesKey("enabled")
            val store = createEncryptedPreferencesDataStore(
                cipher = PreferencesXorCipher(),
                locator = PrefsTestLocator.platform(producePath = { path }, name = "secure"),
                options = PrefsTestOptions().apply { storeName = "secure" },
            )
            store.edit { it[key] = true }
            assertEquals(true, store.data.first()[key])
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when named locator on jvm then fails closed 2`() {
        assertFails {
            createEncryptedPreferencesDataStore(
                cipher = PreferencesXorCipher(),
                locator = PrefsTestLocator.named("secure"),
            )
        }
    }

    @Test
    fun `when create encrypted storage only then uses defaults`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-prefs-storage").toFile()
        try {
            val path = dir.resolve("secure.preferences_pb").absolutePath.toPath()
            val serializer = encryptedPreferencesSerializer(cipher = PreferencesXorCipher())
            val store = createEncryptedPreferencesDataStore(
                storage = androidx.datastore.core.okio.OkioStorage(
                    fileSystem = okio.FileSystem.SYSTEM,
                    serializer = serializer,
                    producePath = { path },
                ),
            )
            val key = booleanPreferencesKey("enabled")
            store.edit { it[key] = true }
            assertEquals(true, store.data.first()[key])
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when create encrypted produce path then omits optional args`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-prefs-omit").toFile()
        try {
            val path = dir.resolve("secure.preferences_pb").absolutePath.toPath()
            val store = createEncryptedPreferencesDataStore(
                cipher = PreferencesXorCipher(),
                producePath = { path },
            )
            val key = booleanPreferencesKey("enabled")
            store.edit { it[key] = false }
            assertEquals(false, store.data.first()[key])
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when create encrypted with registry then re encrypts`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-prefs-reg").toFile()
        try {
            val path = dir.resolve("secure.preferences_pb").absolutePath.toPath()
            val registry = StoreRegistry()
            val store = createEncryptedPreferencesDataStore(
                cipher = PreferencesXorCipher(),
                producePath = { path },
                options = PrefsTestOptions().apply { storeName = "secure" },
                registry = registry,
            )
            val key = booleanPreferencesKey("enabled")
            store.edit { it[key] = true }
            assertEquals(1, registry.size())
            registry.reEncryptAll()
            assertEquals(true, store.data.first()[key])
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when default corruption handler then quarantines on corruption`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-prefs-corrupt").toFile()
        try {
            val path = dir.resolve("secure.preferences_pb").absolutePath.toPath()
            // Seed unreadable bytes so the first read trips the default fail-closed handler.
            okio.FileSystem.SYSTEM.write(path) { writeUtf8("not-a-valid-prefs-envelope") }
            val store = createEncryptedPreferencesDataStore(
                cipher = PreferencesXorCipher(),
                producePath = { path },
                options = PrefsTestOptions().apply { storeName = "secure" },
            )
            assertFailsWith<androidx.datastore.core.CorruptionException> {
                store.data.first()
            }
            assertTrue(okio.FileSystem.SYSTEM.exists("$path.corrupt".toPath()) || !okio.FileSystem.SYSTEM.exists(path))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when create encrypted produce path then respects custom corruption handler`() = runTest {
        val dir = Files.createTempDirectory("kryptostore-prefs-custom-corrupt").toFile()
        try {
            val path = dir.resolve("secure.preferences_pb").absolutePath.toPath()
            okio.FileSystem.SYSTEM.write(path) { writeUtf8("not-a-valid-prefs-envelope") }
            val store = createEncryptedPreferencesDataStore(
                cipher = PreferencesXorCipher(),
                producePath = { path },
                options = PrefsTestOptions().apply { storeName = "secure" },
                corruptionHandler = androidx.datastore.core.handlers.ReplaceFileCorruptionHandler {
                    androidx.datastore.preferences.core.emptyPreferences()
                },
            )
            // Custom handler recovers instead of quarantining → left Elvis branch + no .corrupt.
            store.data.first()
            assertTrue(okio.FileSystem.SYSTEM.exists(path))
            assertTrue(!okio.FileSystem.SYSTEM.exists("$path.corrupt".toPath()))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when encrypted preferences serializer then omits options`() = runTest {
        val serializer = encryptedPreferencesSerializer(cipher = PreferencesXorCipher())
        val buffer = okio.Buffer()
        val empty = serializer.defaultValue
        serializer.writeTo(empty, buffer)
        assertEquals(empty, serializer.readFrom(okio.Buffer().write(buffer.readByteArray())))
    }
}

private class PreferencesXorCipher : PrefsTestCipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = ByteArray(message.size) { index -> (message[index].toInt() xor 0x5A).toByte() }

    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = encrypt(message, associatedData)
}
