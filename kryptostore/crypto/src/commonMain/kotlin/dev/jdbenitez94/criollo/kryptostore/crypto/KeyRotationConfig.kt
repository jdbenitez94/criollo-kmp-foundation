package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

/**
 * Policy for automatic time-based key rotation in [createPlatformCryptoStack].
 */
public data class KeyRotationConfig(public val rotationPeriod: Duration = 90.days, public val initialBackoff: Duration = 500.milliseconds, public val maxRetries: Int = 3) {
    /** Presets for [KeyRotationConfig]. */
    public companion object {
        /** Default rotation policy (90-day rotation period). */
        public val DEFAULT: KeyRotationConfig = KeyRotationConfig()
    }
}
