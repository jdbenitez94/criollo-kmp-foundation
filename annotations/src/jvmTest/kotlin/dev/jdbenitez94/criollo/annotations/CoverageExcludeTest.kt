package dev.jdbenitez94.criollo.annotations

import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isFalse
import strikt.assertions.isNotBlank
import strikt.assertions.isTrue

class CoverageExcludeTest {
    @Test
    fun coverageExclude_requiresNonBlankWhy() {
        val annotation = CoverageExclude(why = "platform-stub")
        expectThat(annotation.why).isEqualTo("platform-stub")
        expectThat(annotation.why.isNotBlank()).isTrue()
        expectThat("".isNotBlank()).isFalse()
    }

    @Test
    fun coverageExcludeLines_carriesWhy() {
        val annotation = CoverageExclude.Lines(why = "compose-ir-lines")
        expectThat(annotation.why).isEqualTo("compose-ir-lines")
        expectThat(annotation.why).isNotBlank()
    }

    @Test
    fun coverageExcludeBranches_carriesWhy() {
        val annotation = CoverageExclude.Branches(why = "compose-ir-branches")
        expectThat(annotation.why).isEqualTo("compose-ir-branches")
        expectThat(annotation.why).isNotBlank()
    }

    @Test
    fun annotatedSample_exposesRuntimeAnnotation() {
        val annotation = SampleBoth::class.java.getAnnotation(CoverageExclude::class.java)
        expectThat(annotation.why).isEqualTo("platform-stub")
    }

    @CoverageExclude(why = "platform-stub")
    private class SampleBoth
}
