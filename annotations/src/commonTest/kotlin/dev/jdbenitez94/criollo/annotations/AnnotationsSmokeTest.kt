package dev.jdbenitez94.criollo.annotations

import kotlin.test.Test
import kotlin.test.assertEquals

class AnnotationsSmokeTest {
    @Test
    fun `when coverage metric values then are stable`() {
        assertEquals("LINE", CoverageMetric.LINE.name)
        assertEquals("BRANCH", CoverageMetric.BRANCH.name)
    }
}
