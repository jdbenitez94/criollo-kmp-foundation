package dev.jdbenitez94.criollo.coroutines.viewmodel

import dev.jdbenitez94.criollo.coroutines.TaskKey
import kotlin.test.Test
import kotlin.test.assertEquals

class ViewModelTaskScopeSmokeTest {
    @Test
    fun `when task key then is stable for viewmodel modules`() {
        assertEquals(TaskKey.of("vm-smoke"), TaskKey.of("vm-smoke"))
    }
}
