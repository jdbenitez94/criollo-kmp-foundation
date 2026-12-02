package dev.jdbenitez94.criollo.kryptostore

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher as IdbTestCipher
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions as IdbEncOptions
import dev.jdbenitez94.criollo.kryptostore.serializers.StoreLocator as IdbLocator

/** REQ-STO-02 — web typed store uses IndexedDB via StoreLocator. */
@OptIn(ExperimentalUuidApi::class)
class IndexedDbStorageTest {
    @Test
    fun plainProto_platformLocator_persistsAcrossRecreate() = runTest {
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
    fun encryptedProto_namedLocator_persistsAcrossRecreate() = runTest {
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
    fun producePath_encrypted_whenFileSystemNull_throws() {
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
    fun producePath_plain_whenFileSystemNull_throws() {
        val error = assertFails {
            createPlainProtoDataStore(
                kSerializer = WebSample.serializer(),
                defaultValue = WebSample(),
                producePath = { error("unused") },
            )
        }
        assertTrue(error.message!!.contains("FileSystem is not available"))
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
