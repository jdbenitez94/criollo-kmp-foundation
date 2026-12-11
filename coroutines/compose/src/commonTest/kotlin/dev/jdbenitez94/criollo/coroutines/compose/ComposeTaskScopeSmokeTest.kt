package dev.jdbenitez94.criollo.coroutines.compose

import dev.jdbenitez94.criollo.coroutines.TaskKey
import kotlin.test.Test
import kotlin.test.assertEquals

class ComposeTaskScopeSmokeTest {
    @Test
    fun `when task key then is stable for compose modules`() {
        assertEquals(TaskKey.of("compose-smoke"), TaskKey.of("compose-smoke"))
    }
}
