package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class SecureKeyRotator(
    private val store: SecureKeyStore,
    private val config: KeyRotationConfig = KeyRotationConfig.DEFAULT,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : KeyRotator {
    override suspend fun rotateKeyIfNeeded(): Boolean {
        val pending = store.readReencryptPendingMillis()
        if (pending != 0L) {
            return true
        }
        val lastRotation = store.readLastRotationMillis()
        val now = nowMillis()
        val rotated = when {
            lastRotation == 0L -> {
                // First initialize: stamp without rotating (matches Android/JVM Tink rotators).
                store.writeLastRotationMillis(now)
                false
            }

            (now - lastRotation) <= config.rotationPeriod.inWholeMilliseconds -> false

            else -> {
                val newKeyId = Uuid.random().toString()
                store.writeKey(newKeyId, randomPlatformAesKey())
                store.setActiveKeyId(newKeyId)
                store.writeReencryptPendingMillis(now)
                true
            }
        }
        return rotated
    }

    override suspend fun commitRotationStamp() {
        val pending = store.readReencryptPendingMillis()
        if (pending == 0L) {
            return
        }
        store.writeLastRotationMillis(pending)
        store.writeReencryptPendingMillis(0L)
    }
}

internal interface SecureKeyStore {
    /** Legacy single-key read (account `aes_key`). */
    suspend fun readKey(): ByteArray

    /** Legacy single-key write (account `aes_key`). */
    suspend fun writeKey(key: ByteArray)

    suspend fun readActiveKeyId(): String

    suspend fun setActiveKeyId(keyId: String)

    suspend fun readKey(keyId: String): ByteArray

    suspend fun writeKey(keyId: String, key: ByteArray)

    suspend fun listKeyIds(): List<String>

    suspend fun deleteKey(keyId: String)

    suspend fun readLastRotationMillis(): Long

    suspend fun writeLastRotationMillis(value: Long)

    suspend fun readReencryptPendingMillis(): Long

    suspend fun writeReencryptPendingMillis(value: Long)
}

internal expect fun randomPlatformAesKey(): ByteArray

internal fun createAesPlatformStack(
    store: SecureKeyStore,
    rotationConfig: KeyRotationConfig = KeyRotationConfig.DEFAULT,
    nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
): PlatformCryptoStack {
    val versionedCipher = VersionedAesGcmCipher(store)
    val rotator = SecureKeyRotator(store, rotationConfig, nowMillis)
    return PlatformCryptoStack(
        cipher = versionedCipher,
        keyRotator = object : KeyRotator {
            override suspend fun rotateKeyIfNeeded(): Boolean {
                val rotated = rotator.rotateKeyIfNeeded()
                if (rotated) versionedCipher.clearKeyCache()
                return rotated
            }

            override suspend fun commitRotationStamp() {
                rotator.commitRotationStamp()
            }
        },
        postMigrationCleanup = {
            val activeKeyId = store.readActiveKeyId()
            store.listKeyIds()
                .filter { it != activeKeyId }
                .forEach { keyId -> store.deleteKey(keyId) }
            versionedCipher.clearKeyCache()
        },
    )
}
