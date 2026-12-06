package dev.jdbenitez94.criollo.annotations

/**
 * Standard coverage counter categories reported by Kover, JaCoCo, Codecov, and Codacy.
 *
 * Note: Kover's `verify {}` DSL gates [LINE], [BRANCH], and [INSTRUCTION]; [CLASS] and [METHOD]
 * represent summary report counters (useful for marker classes or synthetic constructors).
 */
public enum class CoverageMetric {
    /** Class-level coverage counter. */
    CLASS,

    /** Method-level coverage counter. */
    METHOD,

    /** Line-level coverage counter. */
    LINE,

    /** Branch-level coverage counter. */
    BRANCH,

    /** Bytecode instruction-level coverage counter. */
    INSTRUCTION,
}
