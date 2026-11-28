package dev.jdbenitez94.criollo.kryptostore.serializers

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.ENCRYPTED_BLOB_MAGIC
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.protobuf.ProtoBuf
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource
import okio.IOException

/**
 * Unencrypted [OkioSerializer] backed by `kotlinx-serialization-protobuf` [ProtoBuf].
 *
 * Throws [CorruptionException] when protobuf decoding or disk I/O fails.
 */
@OptIn(ExperimentalSerializationApi::class)
public class ProtoOkioSerializer<T : Any>(private val kSerializer: KSerializer<T>, override val defaultValue: T) : OkioSerializer<T> {
    public override suspend fun readFrom(source: BufferedSource): T = try {
        val bytes = source.readByteArray()
        if (bytes.isEmpty()) {
            defaultValue
        } else {
            ProtoBuf.decodeFromByteArray(kSerializer, bytes)
        }
    } catch (e: SerializationException) {
        throw CorruptionException("Cannot read proto.", e)
    } catch (e: IOException) {
        throw CorruptionException("Cannot read proto from disk.", e)
    }

    public override suspend fun writeTo(t: T, sink: BufferedSink) {
        sink.write(ProtoBuf.encodeToByteArray(kSerializer, t))
    }

    public fun encodeBytes(value: T): ByteArray = ProtoBuf.encodeToByteArray(kSerializer, value)

    public fun decodeBytes(bytes: ByteArray): T = ProtoBuf.decodeFromByteArray(kSerializer, bytes)
}

/**
 * AEAD-encrypted [OkioSerializer] wrapping [ProtoOkioSerializer] with the `SVBLENC1` v1 envelope.
 *
 * Fails closed with [CorruptionException] on unencrypted payloads unless
 * [EncryptedStoreOptions.allowPlaintextRead] is explicitly enabled for migration.
 */
public class EncryptedProtoSerializer<T : Any>(
    private val inner: ProtoOkioSerializer<T>,
    private val cipher: Cipher,
    private val options: EncryptedStoreOptions = EncryptedStoreOptions(),
) : OkioSerializer<T> {
    public constructor(
        inner: ProtoOkioSerializer<T>,
        cipher: Cipher,
        associatedData: ByteArray,
        legacyAssociatedData: ByteArray? = null,
        allowPlaintextRead: Boolean = false,
    ) : this(
        inner = inner,
        cipher = cipher,
        options = encryptedStoreOptionsOf(associatedData, legacyAssociatedData, allowPlaintextRead),
    )

    public override val defaultValue: T
        get() = inner.defaultValue

    public override suspend fun readFrom(source: BufferedSource): T {
        val bytes = source.readByteArray()
        return when {
            bytes.isEmpty() -> defaultValue
            bytes.startsWithEncryptedBlobMagic() -> inner.decodeBytes(readEncryptedEnvelope(bytes, cipher, options))
            options.allowPlaintextRead -> inner.decodeBytes(bytes)
            else -> rejectPlaintextPayload()
        }
    }

    public override suspend fun writeTo(t: T, sink: BufferedSink) {
        writeEncryptedEnvelope(inner.encodeBytes(t), cipher, options.resolvedAssociatedData(), sink)
    }
}

/**
 * AEAD-encrypted [OkioSerializer] for AndroidX [Preferences] using the `SVBLENC1` v1 envelope.
 *
 * Fails closed with [CorruptionException] on unencrypted payloads unless
 * [EncryptedStoreOptions.allowPlaintextRead] is explicitly enabled for migration.
 */
public class EncryptedPreferencesSerializer(private val cipher: Cipher, private val options: EncryptedStoreOptions = EncryptedStoreOptions()) : OkioSerializer<Preferences> {
    public constructor(
        cipher: Cipher,
        associatedData: ByteArray,
        legacyAssociatedData: ByteArray? = null,
        allowPlaintextRead: Boolean = false,
    ) : this(
        cipher = cipher,
        options = encryptedStoreOptionsOf(associatedData, legacyAssociatedData, allowPlaintextRead),
    )

    private val inner = PreferencesSerializer

    public override val defaultValue: Preferences
        get() = inner.defaultValue

    public override suspend fun readFrom(source: BufferedSource): Preferences {
        val bytes = source.readByteArray()
        return when {
            bytes.isEmpty() -> defaultValue

            bytes.startsWithEncryptedBlobMagic() ->
                inner.readFrom(Buffer().write(readEncryptedEnvelope(bytes, cipher, options)))

            options.allowPlaintextRead -> inner.readFrom(Buffer().write(bytes))

            else -> rejectPlaintextPayload()
        }
    }

    public override suspend fun writeTo(t: Preferences, sink: BufferedSink) {
        val plainBuffer = Buffer()
        inner.writeTo(t, plainBuffer)
        writeEncryptedEnvelope(plainBuffer.readByteArray(), cipher, options.resolvedAssociatedData(), sink)
    }
}

private fun encryptedStoreOptionsOf(associatedData: ByteArray, legacyAssociatedData: ByteArray?, allowPlaintextRead: Boolean): EncryptedStoreOptions = EncryptedStoreOptions {
    this.associatedData = associatedData
    this.legacyAssociatedData = legacyAssociatedData
    this.allowPlaintextRead = allowPlaintextRead
}

private suspend fun writeEncryptedEnvelope(plain: ByteArray, cipher: Cipher, associatedData: ByteArray, sink: BufferedSink) {
    val encrypted = cipher.encrypt(plain, associatedData)
    sink.writeUtf8(ENCRYPTED_BLOB_MAGIC)
    sink.writeByte(ENCRYPTION_ENVELOPE_VERSION)
    sink.write(encrypted)
}

private suspend fun readEncryptedEnvelope(bytes: ByteArray, cipher: Cipher, options: EncryptedStoreOptions): ByteArray {
    val payload = bytes.copyOfRange(ENCRYPTED_BLOB_MAGIC.length, bytes.size)
    if (payload.isEmpty()) throw CorruptionException("Encrypted payload is empty.")
    if (payload.first().toInt() != ENCRYPTION_ENVELOPE_VERSION) {
        throw CorruptionException("Unsupported encryption envelope version: ${payload.first().toInt()}")
    }
    return decryptWithAssociatedDataFallback(
        cipher = cipher,
        ciphertext = payload.copyOfRange(1, payload.size),
        associatedData = options.resolvedAssociatedData(),
        legacyAssociatedData = options.legacyAssociatedData,
    )
}
