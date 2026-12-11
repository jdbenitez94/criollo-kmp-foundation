package dev.jdbenitez94.criollo.coroutines

import kotlin.test.Test
import kotlin.test.assertEquals

class TaskKeySmokeTest {
    @Test
    fun `when task keys match then equality holds`() {
        val a = TaskKey.of("smoke")
        val b = TaskKey.of("smoke")
        assertEquals(a, b)
    }
}
