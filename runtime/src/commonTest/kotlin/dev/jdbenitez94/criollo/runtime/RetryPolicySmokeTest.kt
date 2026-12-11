package dev.jdbenitez94.criollo.runtime

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class RetryPolicySmokeTest {
    @Test
    fun `when default retry policy then has positive max attempts`() {
        assertTrue(RetryPolicy.DEFAULT.maxAttempts >= 1)
        assertTrue(RetryPolicy.DEFAULT.initialBackoff >= 1.milliseconds)
    }
}
