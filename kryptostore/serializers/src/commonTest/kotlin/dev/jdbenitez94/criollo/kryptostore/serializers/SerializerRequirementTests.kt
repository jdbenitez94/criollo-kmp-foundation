package dev.jdbenitez94.criollo.kryptostore.serializers

import androidx.datastore.core.CorruptionException
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.ENCRYPTED_BLOB_MAGIC
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okio.Buffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class EnvelopeFormatTest {
    private val cipher = IdentityCipher()
    private val inner = ProtoOkioSerializer(Sample.serializer(), Sample())

    @Test
    fun `when write then starts with magic and version byte one`() = runTest {
        val serializer = EncryptedProtoSerializer(inner, cipher, associatedData = AAD)
        val buffer = Buffer()
        serializer.writeTo(Sample(enabled = true), buffer)
        val bytes = buffer.readByteArray()
        val magicLen = ENCRYPTED_BLOB_MAGIC.length
        assertEquals(ENCRYPTED_BLOB_MAGIC, bytes.decodeToString(0, magicLen))
        assertEquals(1, bytes[magicLen].toInt())
    }

    @Test
    fun `when unknown envelope version then throws corruption`() = runTest {
        val serializer = EncryptedProtoSerializer(inner, cipher, associatedData = AAD)
        val bad = Buffer()
            .writeUtf8(ENCRYPTED_BLOB_MAGIC)
            .writeByte(99)
            .write(byteArrayOf(1, 2, 3))
            .readByteArray()
        assertFailsWith<CorruptionException> {
            serializer.readFrom(Buffer().write(bad))
        }
    }

    @Test
    fun `when empty payload then returns default value`() = runTest {
        val serializer = EncryptedProtoSerializer(inner, cipher, associatedData = AAD)
        assertEquals(Sample(), serializer.readFrom(Buffer()))
    }
}

class PlaintextMigrationOptionTest {
    private val inner = ProtoOkioSerializer(Sample.serializer(), Sample())

    @Test
    fun `when missing magic allow plaintext read false then throws`() = runTest {
        val serializer = EncryptedProtoSerializer(
            inner = inner,
            cipher = IdentityCipher(),
            associatedData = AAD,
            allowPlaintextRead = false,
        )
        assertFailsWith<CorruptionException> {
            serializer.readFrom(Buffer().write(inner.encodeBytes(Sample(enabled = true))))
        }
    }

    @Test
    fun `when missing magic allow plaintext read true then decodes plain`() = runTest {
        val serializer = EncryptedProtoSerializer(
            inner = inner,
            cipher = IdentityCipher(),
            options = EncryptedStoreOptions {
                associatedData = AAD
                allowPlaintextRead = true
            },
        )
        val plain = inner.encodeBytes(Sample(enabled = true))
        assertEquals(Sample(enabled = true), serializer.readFrom(Buffer().write(plain)))
    }

    @Test
    fun `when options mutation after construction then does not weaken fail closed`() = runTest {
        val options = EncryptedStoreOptions {
            associatedData = AAD
            allowPlaintextRead = false
        }
        val serializer = EncryptedProtoSerializer(
            inner = inner,
            cipher = IdentityCipher(),
            options = options,
        )
        options.allowPlaintextRead = true
        assertFailsWith<CorruptionException> {
            serializer.readFrom(Buffer().write(inner.encodeBytes(Sample(enabled = true))))
        }
    }

    @Test
    fun `when default options constructors then fail closed on plaintext`() = runTest {
        val proto = EncryptedProtoSerializer(inner, IdentityCipher())
        assertFailsWith<CorruptionException> {
            proto.readFrom(Buffer().write(inner.encodeBytes(Sample(enabled = true))))
        }
        val prefs = EncryptedPreferencesSerializer(IdentityCipher())
        assertFailsWith<CorruptionException> {
            prefs.readFrom(Buffer().write(byteArrayOf(1, 2, 3)))
        }
    }
}

class AssociatedDataFallbackTest {
    @Test
    fun `when legacy aad decrypts then and rewrite uses primary`() = runTest {
        val legacyAad = "legacy-aad".encodeToByteArray()
        val newAad = "new-aad".encodeToByteArray()
        val inner = ProtoOkioSerializer(Sample.serializer(), Sample())
        val serializer = EncryptedProtoSerializer(
            inner = inner,
            cipher = SelectiveTestCipher(newAad, legacyAad),
            associatedData = newAad,
            legacyAssociatedData = legacyAad,
        )
        val legacyCipher = SelectiveTestCipher(legacyAad)
        val legacyBytes = Buffer()
            .writeUtf8(ENCRYPTED_BLOB_MAGIC)
            .writeByte(1)
            .write(legacyCipher.encrypt(inner.encodeBytes(Sample(enabled = true)), legacyAad))
            .readByteArray()

        assertEquals(Sample(enabled = true), serializer.readFrom(Buffer().write(legacyBytes)))

        val rewritten = Buffer()
        serializer.writeTo(Sample(enabled = true), rewritten)
        // Decrypt with primary-only cipher succeeds (rewrite used primary AAD).
        val primaryOnly = EncryptedProtoSerializer(
            inner = inner,
            cipher = SelectiveTestCipher(newAad),
            associatedData = newAad,
        )
        assertEquals(Sample(enabled = true), primaryOnly.readFrom(Buffer().write(rewritten.readByteArray())))
    }

    @Test
    fun `when legacy aad equal to primary then skips duplicate candidate`() = runTest {
        val aad = "same-aad".encodeToByteArray()
        var decryptAttempts = 0
        val cipher = object : Cipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
                decryptAttempts++
                return message
            }
        }
        val plaintext = decryptWithAssociatedDataFallback(
            cipher = cipher,
            ciphertext = byteArrayOf(1, 2, 3),
            associatedData = aad,
            legacyAssociatedData = aad.copyOf(),
        )
        assertEquals(listOf<Byte>(1, 2, 3), plaintext.toList())
        assertEquals(1, decryptAttempts)
    }
}

class DecryptCancellationTest {
    @Test
    fun `when cancellation during decrypt then propagates`() = runTest {
        val cipher = object : Cipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = throw CancellationException("cancelled mid-decrypt")
        }
        assertFailsWith<CancellationException> {
            decryptWithAssociatedDataFallback(
                cipher = cipher,
                ciphertext = byteArrayOf(1, 2, 3),
                associatedData = AAD,
            )
        }
    }
}

class EncryptedPreferencesRoundTripTest {
    @Test
    fun `when preferences then round trip`() = runTest {
        val key = booleanPreferencesKey("enabled")
        val serializer = EncryptedPreferencesSerializer(
            cipher = ReversibleTestCipher(),
            associatedData = AAD,
        )
        val buffer = Buffer()
        serializer.writeTo(
            mutablePreferencesOf(key to true),
            buffer,
        )
        val bytes = buffer.readByteArray()
        assertEquals(ENCRYPTED_BLOB_MAGIC, bytes.decodeToString(0, ENCRYPTED_BLOB_MAGIC.length))
        assertEquals(true, serializer.readFrom(Buffer().write(bytes))[key])
    }
}

class EncryptedProtoRoundTripTest {
    @Test
    fun `when proto then round trip`() = runTest {
        val serializer = EncryptedProtoSerializer(
            inner = ProtoOkioSerializer(Sample.serializer(), Sample()),
            cipher = ReversibleTestCipher(),
            associatedData = AAD,
        )
        val buffer = Buffer()
        serializer.writeTo(Sample(enabled = true), buffer)
        val bytes = buffer.readByteArray()
        assertTrue(bytes.startsWithEncryptedBlobMagic())
        assertEquals(Sample(enabled = true), serializer.readFrom(Buffer().write(bytes)))
    }

    @Test
    fun `when derive store associated data then matches spec`() {
        assertEquals(
            "settings|v1".encodeToByteArray().toList(),
            deriveStoreAssociatedData("settings", 1).toList(),
        )
    }
}

@Serializable
internal data class Sample(val enabled: Boolean = false)

internal val AAD = "test-associated-data".encodeToByteArray()

internal class IdentityCipher : Cipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
}

internal class ReversibleTestCipher : Cipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message.reversedArray()
    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message.reversedArray()
}

internal class SelectiveTestCipher(private vararg val acceptedAads: ByteArray) : Cipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        require(acceptedAads.any { it.contentEquals(associatedData) })
        return message.reversedArray()
    }

    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        require(acceptedAads.any { it.contentEquals(associatedData) })
        return message.reversedArray()
    }
}
