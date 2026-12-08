package dev.jdbenitez94.criollo.annotations

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CoverageExcludeTest {
    @Test
    fun `when defaults include all five then metrics`() {
        val annotation = CoverageExclude(why = "platform-stub")
        assertEquals("platform-stub", annotation.why)
        assertEquals(
            listOf(
                CoverageMetric.CLASS,
                CoverageMetric.METHOD,
                CoverageMetric.LINE,
                CoverageMetric.BRANCH,
                CoverageMetric.INSTRUCTION,
            ),
            annotation.metrics.toList(),
        )
    }

    @Test
    fun `when supports single and combined then metrics`() {
        val single = CoverageExclude(why = "compose-ir-branches", CoverageMetric.BRANCH)
        assertEquals(listOf(CoverageMetric.BRANCH), single.metrics.toList())

        val combined = CoverageExclude(
            why = "synthetic-edges",
            CoverageMetric.BRANCH,
            CoverageMetric.INSTRUCTION,
        )
        assertEquals(
            listOf(CoverageMetric.BRANCH, CoverageMetric.INSTRUCTION),
            combined.metrics.toList(),
        )
    }

    @Test
    fun `when runtime retention exposes annotation and then metrics`() {
        val annotation = SampleAnnotated::class.java.getAnnotation(CoverageExclude::class.java)
        assertNotNull(annotation)
        assertEquals("marker-class", annotation.why)
        assertEquals(
            listOf(CoverageMetric.CLASS, CoverageMetric.METHOD),
            annotation.metrics.toList(),
        )
        assertEquals(5, CoverageMetric.entries.size)
    }

    @CoverageExclude(why = "marker-class", CoverageMetric.CLASS, CoverageMetric.METHOD)
    private class SampleAnnotated
}
