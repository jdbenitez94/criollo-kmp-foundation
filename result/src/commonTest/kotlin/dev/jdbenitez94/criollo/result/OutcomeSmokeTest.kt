package dev.jdbenitez94.criollo.result

import kotlin.test.Test
import kotlin.test.assertTrue

class OutcomeSmokeTest {
    @Test
    fun `when outcome success then isSuccess`() {
        val outcome: Outcome<Int> = Outcome.Success(1)
        assertTrue(outcome is Outcome.Success)
    }
}
