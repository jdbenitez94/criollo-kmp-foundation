package dev.jdbenitez94.criollo.kryptostore.crypto

/**
 * Evaluates whether the active encryption key is due for rotation and rotates it when needed.
 */
public interface KeyRotator {
    /**
     * Rotates the active key if the configured rotation period has elapsed.
     *
     * @return `true` if a new primary/active key was promoted (triggering store re-encryption),
     * or `false` if no rotation occurred.
     */
    public suspend fun rotateKeyIfNeeded(): Boolean

    /**
     * Persists the rotation-completion timestamp after registered stores re-encrypt successfully (REQ-ROT-02).
     *
     * Invoked by [CryptoRuntime.initialize] only when [rotateKeyIfNeeded] returned `true` and
     * [StoreRegistry.reEncryptAll] completed without error.
     */
    public suspend fun commitRotationStamp()
}
