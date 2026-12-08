package dev.jdbenitez94.criollo.kryptostore

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher as IdbTestCipher
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions as IdbEncOptions
import dev.jdbenitez94.criollo.kryptostore.serializers.StoreLocator as IdbLocator

/** web typed store uses IndexedDB via StoreLocator. */
class IndexedDbStorageTest {
    @Test
    fun `when plain proto platform locator then persists across recreate`() = runTest {
        val name = "plain-proto-${Uuid.random()}"
        val locator = IdbLocator.platform(
            producePath = { error("unused on web") },
            name = name,
        )
        val first = createPlainProtoDataStore(
            kSerializer = WebSample.serializer(),
            defaultValue = WebSample(),
            locator = locator,
        )
        assertEquals(WebSample(), first.data.first())
        first.updateData { WebSample(theme = "dark") }
        assertEquals(WebSample(theme = "dark"), first.data.first())

        val second = createPlainProtoDataStore(
            kSerializer = WebSample.serializer(),
            defaultValue = WebSample(),
            locator = IdbLocator.named(name),
        )
        assertEquals(WebSample(theme = "dark"), second.data.first())
    }

    @Test
    fun `when encrypted proto named locator then persists across recreate`() = runTest {
        val name = "enc-proto-${Uuid.random()}"
        val cipher = IndexedDbRotateCipher()
        val options = IdbEncOptions().apply { storeName = name }
        val first = createEncryptedProtoDataStore(
            cipher = cipher,
            kSerializer = WebSample.serializer(),
            defaultValue = WebSample(),
            locator = IdbLocator.named(name),
            options = options,
        )
        first.updateData { WebSample(theme = "secure") }
        assertEquals(WebSample(theme = "secure"), first.data.first())

        val second = createEncryptedProtoDataStore(
            cipher = cipher,
            kSerializer = WebSample.serializer(),
            defaultValue = WebSample(),
            locator = IdbLocator.named(name),
            options = options,
        )
        assertEquals(WebSample(theme = "secure"), second.data.first())
    }

    @Test
    fun `when produce path encrypted when file system null then throws`() {
        val error = assertFails {
            createEncryptedProtoDataStore(
                cipher = IndexedDbRotateCipher(),
                kSerializer = WebSample.serializer(),
                defaultValue = WebSample(),
                producePath = { error("unused") },
            )
        }
        assertTrue(error.message!!.contains("FileSystem is not available"))
    }

    @Test
    fun `when produce path plain when file system null then throws`() {
        val error = assertFails {
            createPlainProtoDataStore(
                kSerializer = WebSample.serializer(),
                defaultValue = WebSample(),
                producePath = { error("unused") },
            )
        }
        assertTrue(error.message!!.contains("FileSystem is not available"))
    }

    @Test
    fun `when try lock then acquires runs block and unlocks without deadlock`() = runTest {
        val name = "trylock-${Uuid.random()}"
        val coordinator = WebIndexedDbCoordinator(name)
        val result = coordinator.tryLock { acquired ->
            assertTrue(acquired)
            val nested = coordinator.tryLock { nestedAcquired -> nestedAcquired }
            assertTrue(nested)
            "ok"
        }
        assertEquals("ok", result)
    }

    @Test
    fun `when closing IndexedDbStorage connection then close is safe and idempotent`() = runTest {
        val name = "close-conn-${Uuid.random()}"
        val serializer = object : androidx.datastore.core.okio.OkioSerializer<WebSample> {
            override val defaultValue: WebSample = WebSample()
            override suspend fun readFrom(source: okio.BufferedSource): WebSample = defaultValue
            override suspend fun writeTo(t: WebSample, sink: okio.BufferedSink) = Unit
        }
        val storage = IndexedDbStorage(
            serializer = serializer,
            name = name,
        )
        val connection = storage.createConnection()
        connection.close()
        connection.close()
    }
}

@Serializable
private data class WebSample(val theme: String = "system")

/** Rotates bytes left by one for IndexedDB encrypted round-trips. */
private class IndexedDbRotateCipher : IdbTestCipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        if (message.isEmpty()) return message
        return ByteArray(message.size) { index ->
            message[(index + 1) % message.size]
        }
    }

    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        if (message.isEmpty()) return message
        return ByteArray(message.size) { index ->
            message[(index + message.size - 1) % message.size]
        }
    }
}
