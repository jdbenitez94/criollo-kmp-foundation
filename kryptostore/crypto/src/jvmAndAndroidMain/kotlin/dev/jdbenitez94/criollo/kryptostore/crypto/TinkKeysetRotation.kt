package dev.jdbenitez94.criollo.kryptostore.crypto

import com.google.crypto.tink.Aead
import com.google.crypto.tink.BinaryKeysetReader
import com.google.crypto.tink.BinaryKeysetWriter
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.PredefinedAeadParameters
import java.io.ByteArrayOutputStream

/** Returns true when rotation is not due yet (period still active). */
internal fun isWithinRotationPeriod(
    lastRotationEpochMs: Long,
    nowEpochMs: Long,
    rotationPeriodMs: Long,
): Boolean = lastRotationEpochMs != 0L && (nowEpochMs - lastRotationEpochMs) <= rotationPeriodMs

/** True when no rotation stamp exists yet (record stamp without rotating). */
internal fun isUnsetRotationStamp(lastRotationEpochMs: Long): Boolean = lastRotationEpochMs == 0L

/** SharedPreferences / rotation-metadata keys for Tink time-based rotators. */
internal object TinkRotationStampKeys {
    const val LAST_ROTATION = "last_rotation_timestamp"
    const val REENCRYPT_PENDING_MS = "reencrypt_pending_ms"
}

/** Parsed JVM `rotation.properties` payload (atomic multi-line or legacy single-epoch). */
internal data class JvmRotationState(val lastRotationMs: Long, val reencryptPendingMs: Long)

internal fun parseJvmRotationFileText(text: String): JvmRotationState {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) {
        return JvmRotationState(0L, 0L)
    }
    if (!trimmed.contains('=')) {
        return JvmRotationState(lastRotationMs = trimmed.toLongOrNull() ?: 0L, reencryptPendingMs = 0L)
    }
    val props = java.util.Properties()
    trimmed.lineSequence().forEach { line ->
        val separator = line.indexOf('=')
        if (separator > 0) {
            props.setProperty(line.substring(0, separator).trim(), line.substring(separator + 1).trim())
        }
    }
    return JvmRotationState(
        lastRotationMs = props.parseRotationEpochMs("lastRotation"),
        reencryptPendingMs = props.parseRotationEpochMs("reencryptPending"),
    )
}

internal fun formatJvmRotationFileText(lastRotationMs: Long, reencryptPendingMs: Long): String = buildString {
    append("lastRotation=")
    append(lastRotationMs)
    append('\n')
    append("reencryptPending=")
    append(reencryptPendingMs)
    append('\n')
}

private fun java.util.Properties.parseRotationEpochMs(key: String): Long {
    val raw = getProperty(key) ?: return 0L
    return raw.toLongOrNull() ?: 0L
}

/** Adds a new AES256-GCM primary entry to [this] keyset (previous primaries remain for decrypt). */
internal fun KeysetHandle.withRotatedAes256GcmPrimary(): KeysetHandle {
    val newEntry = KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
        .withRandomId()
        .makePrimary()
    return KeysetHandle.newBuilder(this).addEntry(newEntry).build()
}

@Suppress("DEPRECATION") // Tink 1.16+ deprecates both TinkProtoKeysetFormat and KeysetHandle.*WithAssociatedData.
internal fun KeysetHandle.serializeEncryptedKeyset(masterAead: Aead, associatedData: ByteArray): ByteArray =
    ByteArrayOutputStream().use { out ->
        writeWithAssociatedData(BinaryKeysetWriter.withOutputStream(out), masterAead, associatedData)
        out.toByteArray()
    }

@Suppress("DEPRECATION") // Tink 1.16+ deprecates both TinkProtoKeysetFormat and KeysetHandle.*WithAssociatedData.
internal fun ByteArray.parseEncryptedKeyset(masterAead: Aead, associatedData: ByteArray): KeysetHandle =
    KeysetHandle.readWithAssociatedData(BinaryKeysetReader.withBytes(this), masterAead, associatedData)
