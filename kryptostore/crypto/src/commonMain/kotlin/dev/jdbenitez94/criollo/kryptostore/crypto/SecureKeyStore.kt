package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
internal class SecureKeyRotator(
    private val store: SecureKeyStore,
    private val config: KeyRotationConfig = KeyRotationConfig.DEFAULT,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : KeyRotator {
    public override suspend fun rotateKeyIfNeeded(): Boolean {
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

    public override suspend fun commitRotationStamp() {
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
    public suspend fun readKey(): ByteArray

    /** Legacy single-key write (account `aes_key`). */
    public suspend fun writeKey(key: ByteArray)

    public suspend fun readActiveKeyId(): String

    public suspend fun setActiveKeyId(keyId: String)

    public suspend fun readKey(keyId: String): ByteArray

    public suspend fun writeKey(keyId: String, key: ByteArray)

    public suspend fun listKeyIds(): List<String>

    public suspend fun deleteKey(keyId: String)

    public suspend fun readLastRotationMillis(): Long

    public suspend fun writeLastRotationMillis(value: Long)

    public suspend fun readReencryptPendingMillis(): Long

    public suspend fun writeReencryptPendingMillis(value: Long)
}

internal expect fun randomPlatformAesKey(): ByteArray

@OptIn(ExperimentalTime::class)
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
