package dev.jdbenitez94.criollo.kryptostore.serializers

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okio.Buffer
import okio.IOException
import okio.buffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import androidx.datastore.core.CorruptionException as CovCorruption
import androidx.datastore.preferences.core.PreferencesSerializer as CovPrefsSerializer
import androidx.datastore.preferences.core.booleanPreferencesKey as CovBoolKey
import androidx.datastore.preferences.core.mutablePreferencesOf as CovMutablePrefs
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher as CovCipher
import dev.jdbenitez94.criollo.kryptostore.crypto.ENCRYPTED_BLOB_MAGIC as CovMagic

/** Extra ProtoOkio / envelope / prefs branches for 100% serializers coverage. */
class ProtoOkioSerializerCoverageTest {
    @Test
    fun `when read from empty then returns default`() = runTest {
        val serializer = ProtoOkioSerializer(CoverageSample.serializer(), CoverageSample())
        assertEquals(CoverageSample(), serializer.readFrom(Buffer()))
    }

    @Test
    fun `when read from invalid proto then corruption`() = runTest {
        val serializer = ProtoOkioSerializer(CoverageSample.serializer(), CoverageSample())
        assertFailsWith<CovCorruption> {
            serializer.readFrom(Buffer().write(byteArrayOf(0xFF.toByte(), 0x00)))
        }
    }

    @Test
    fun `when read from io exception then corruption`() = runTest {
        val serializer = ProtoOkioSerializer(CoverageSample.serializer(), CoverageSample())
        val broken = object : okio.ForwardingSource(Buffer()) {
            override fun read(sink: Buffer, byteCount: Long): Long = throw IOException("disk fail")
        }.buffer()
        assertFailsWith<CovCorruption> {
            serializer.readFrom(broken)
        }
    }

    @Test
    fun `when write to then encodes`() = runTest {
        val serializer = ProtoOkioSerializer(CoverageSample.serializer(), CoverageSample())
        val buffer = Buffer()
        serializer.writeTo(CoverageSample(flag = true), buffer)
        assertTrue(buffer.size > 0)
        assertEquals(CoverageSample(flag = true), serializer.readFrom(Buffer().write(buffer.readByteArray())))
    }
}

class EnvelopeEmptyPayloadTest {
    @Test
    fun `when encrypted proto empty payload after magic then throws`() = runTest {
        val serializer = EncryptedProtoSerializer(
            inner = ProtoOkioSerializer(CoverageSample.serializer(), CoverageSample()),
            cipher = IdentityCipher(),
            associatedData = AAD,
        )
        val bad = Buffer().writeUtf8(CovMagic).readByteArray()
        assertFailsWith<CovCorruption> {
            serializer.readFrom(Buffer().write(bad))
        }
    }
}

class EncryptedPreferencesCoverageTest {
    @Test
    fun `when empty then returns default value`() = runTest {
        val serializer = EncryptedPreferencesSerializer(cipher = ReversibleTestCipher(), associatedData = AAD)
        assertEquals(serializer.defaultValue, serializer.readFrom(Buffer()))
    }

    @Test
    fun `when plaintext then rejected`() = runTest {
        val flag = CovBoolKey("enabled")
        val sink = Buffer()
        CovPrefsSerializer.writeTo(CovMutablePrefs(flag to true), sink)
        val bytes = sink.readByteArray()
        assertFailsWith<CovCorruption> {
            EncryptedPreferencesSerializer(cipher = ReversibleTestCipher(), associatedData = AAD)
                .readFrom(Buffer().write(bytes))
        }
    }

    @Test
    fun `when plaintext then allowed`() = runTest {
        val flag = CovBoolKey("enabled")
        val encoded = Buffer().also { CovPrefsSerializer.writeTo(CovMutablePrefs(flag to true), it) }.readByteArray()
        val prefs = EncryptedPreferencesSerializer(
            cipher = ReversibleTestCipher(),
            associatedData = AAD,
            allowPlaintextRead = true,
        ).readFrom(Buffer().write(encoded))
        assertEquals(true, prefs[flag])
    }

    @Test
    fun `when empty encrypted payload then throws`() = runTest {
        val serializer = EncryptedPreferencesSerializer(cipher = ReversibleTestCipher(), associatedData = AAD)
        val bad = Buffer().writeUtf8(CovMagic).readByteArray()
        assertFailsWith<CovCorruption> {
            serializer.readFrom(Buffer().write(bad))
        }
    }

    @Test
    fun `when unknown envelope version then throws`() = runTest {
        val serializer = EncryptedPreferencesSerializer(cipher = ReversibleTestCipher(), associatedData = AAD)
        val bad = Buffer()
            .writeUtf8(CovMagic)
            .writeByte(99)
            .write(byteArrayOf(1))
            .readByteArray()
        assertFailsWith<CovCorruption> {
            serializer.readFrom(Buffer().write(bad))
        }
    }
}

class DecryptAllAadsFailTest {
    @Test
    fun `when all aads fail then throws corruption`() = runTest {
        val cipher = object : CovCipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = error("no aad works")
        }
        assertFailsWith<CovCorruption> {
            decryptWithAssociatedDataFallback(
                cipher = cipher,
                ciphertext = byteArrayOf(1, 2, 3),
                associatedData = AAD,
                legacyAssociatedData = "legacy".encodeToByteArray(),
            )
        }
    }
}

class EncryptedStoreOptionsTest {
    @Test
    fun `when resolved associated data then derives when null`() {
        val options = EncryptedStoreOptions().apply {
            storeName = "settings"
            schemaVersion = 2
            associatedData = null
        }
        assertEquals("settings|v2".encodeToByteArray().toList(), options.resolvedAssociatedData().toList())
    }

    @Test
    fun `when apply default store name then sets when default`() {
        val options = EncryptedStoreOptions()
        options.applyDefaultStoreName("web-store")
        assertEquals("web-store", options.storeName)
    }

    @Test
    fun `when apply default store name then keeps custom`() {
        val options = EncryptedStoreOptions().apply { storeName = "custom" }
        options.applyDefaultStoreName("ignored")
        assertEquals("custom", options.storeName)
    }
}

class KryptostoreFileSystemCoverageTest {
    @Test
    fun `when require kryptostore file system then throws when null`() {
        val error = assertFailsWith<IllegalStateException> {
            requireKryptostoreFileSystem(fileSystem = null)
        }
        assertTrue(error.message!!.contains("FileSystem is not available"))
    }
}

@Serializable
private data class CoverageSample(val flag: Boolean = false)
