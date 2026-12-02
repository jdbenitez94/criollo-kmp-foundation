package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Initializes platform crypto (key rotation + re-encrypt + post-init hooks) behind a mutex.
 *
 * [cipher] is only safe to use after [state] is [CryptoRuntimeState.Ready].
 *
 * On rotation the order is: rotate → postRotationInit → [StoreRegistry.reEncryptAll] →
 * [KeyRotator.commitRotationStamp] → postMigrationCleanup → Ready (REQ-ROT-02). The rotation stamp
 * is written only after re-encrypt succeeds. Re-encrypt runs before cleanup so old key
 * material can still decrypt existing ciphertext (notably iOS SecureKeyStore).
 */
public class CryptoRuntime(private val stack: PlatformCryptoStack, private val storeRegistry: StoreRegistry = StoreRegistry(), private val log: KryptoLog = KryptoLog.NoOp) {
    public constructor(
        keyRotator: KeyRotator,
        postRotationInit: suspend () -> Unit,
        postMigrationCleanup: suspend () -> Unit = {},
        cipher: Cipher,
        storeRegistry: StoreRegistry = StoreRegistry(),
        log: KryptoLog = KryptoLog.NoOp,
    ) : this(
        stack = PlatformCryptoStack(
            cipher = cipher,
            keyRotator = keyRotator,
            postRotationInit = postRotationInit,
            postMigrationCleanup = postMigrationCleanup,
        ),
        storeRegistry = storeRegistry,
        log = log,
    )

    /**
     * Active [Cipher] from the underlying [PlatformCryptoStack]; use after [state] reaches [CryptoRuntimeState.Ready].
     */
    public val cipher: Cipher
        get() = stack.cipher

    /** Registry used for post-rotation re-encrypt; register encrypted stores here. */
    public val registry: StoreRegistry
        get() = storeRegistry

    /**
     * Observable initialization state ([CryptoRuntimeState.Initializing], [CryptoRuntimeState.Ready],
     * or [CryptoRuntimeState.Error]).
     */
    public val state: StateFlow<CryptoRuntimeState>
        field = MutableStateFlow<CryptoRuntimeState>(CryptoRuntimeState.Initializing)

    private val initializeMutex = Mutex()

    /**
     * Runs key rotation, post-rotation initialization, store re-encryption, and key cleanup.
     *
     * Idempotent once [CryptoRuntimeState.Ready]; retries if the previous attempt ended in [CryptoRuntimeState.Error].
     */
    public suspend fun initialize() {
        initializeMutex.withLock {
            if (state.value == CryptoRuntimeState.Ready) return
            state.value = CryptoRuntimeState.Initializing
            try {
                val rotationOccurred = stack.keyRotator.rotateKeyIfNeeded()
                stack.postRotationInit()
                if (rotationOccurred) {
                    storeRegistry.reEncryptAll()
                    stack.keyRotator.commitRotationStamp()
                    stack.postMigrationCleanup()
                }
                state.value = CryptoRuntimeState.Ready
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                log.error(e) { "Unable to initialize crypto runtime" }
                state.value = CryptoRuntimeState.Error(e)
            }
        }
    }
}
