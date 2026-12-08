package dev.jdbenitez94.criollo.kryptostore.preferences

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue
import kotlin.time.Clock
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher as WebPrefsCipher
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions as WebPrefsOptions
import dev.jdbenitez94.criollo.kryptostore.serializers.StoreLocator as WebPrefsLocator

/** web preferences via localStorage. */
class WebLocalStoragePreferencesTest {
    @Test
    fun `when plain prefs named locator then persists across recreate`() = runTest {
        val name = "plain-prefs-${Clock.System.now().toEpochMilliseconds()}"
        val emailKey = stringPreferencesKey("email")
        val first = createPlainPreferencesDataStore(locator = WebPrefsLocator.named(name))
        first.edit { it[emailKey] = "user@example.com" }
        assertEquals("user@example.com", first.data.first()[emailKey])

        val second = createPlainPreferencesDataStore(locator = WebPrefsLocator.named(name))
        assertEquals("user@example.com", second.data.first()[emailKey])
    }

    @Test
    fun `when encrypted prefs platform locator then persists across recreate`() = runTest {
        val name = "enc-prefs-${Clock.System.now().toEpochMilliseconds()}"
        val cipher = WebPrefsIdentityCipher()
        val key = stringPreferencesKey("token")
        val locator = WebPrefsLocator.platform(
            producePath = { error("unused on web") },
            name = name,
        )
        val first = createEncryptedPreferencesDataStore(
            cipher = cipher,
            locator = locator,
            options = WebPrefsOptions().apply { storeName = name },
        )
        first.edit { it[key] = "abc" }
        assertEquals("abc", first.data.first()[key])

        val second = createEncryptedPreferencesDataStore(
            cipher = cipher,
            locator = WebPrefsLocator.named(name),
            options = WebPrefsOptions().apply { storeName = name },
        )
        assertEquals("abc", second.data.first()[key])
    }

    @Test
    fun `when produce path encrypted when file system null then throws`() {
        val error = assertFails {
            createEncryptedPreferencesDataStore(
                cipher = WebPrefsIdentityCipher(),
                producePath = { error("unused") },
            )
        }
        assertTrue(error.message!!.contains("FileSystem is not available"))
    }
}

/** Identity cipher — encryption is a no-op for localStorage persistence tests. */
private class WebPrefsIdentityCipher : WebPrefsCipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message.copyOf()
    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message.copyOf()
}
