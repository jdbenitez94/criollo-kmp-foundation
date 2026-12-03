package dev.jdbenitez94.criollo.annotations

/**
 * Marks a declaration to be excluded from Kover coverage verification.
 *
 * [why] must be a non-blank justification (Compose IR residual, platform stub, etc.).
 * Prefer thinning implementation and behavioral tests before annotating; never use this
 * for product/business logic that tests can invoke (tier C).
 *
 * [metrics] encodes which coverage counters are justified (defaults to all 5:
 * [CoverageMetric.CLASS], [CoverageMetric.METHOD], [CoverageMetric.LINE],
 * [CoverageMetric.BRANCH], [CoverageMetric.INSTRUCTION]). Kover 0.9 `annotatedBy`
 * excludes the annotated declaration across all counters; [metrics] documents exact intent
 * for reviewers, Konsist rules, and future metric-scoped filters.
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
public annotation class CoverageExclude(
    val why: String,
    vararg val metrics: CoverageMetric = [
        CoverageMetric.CLASS,
        CoverageMetric.METHOD,
        CoverageMetric.LINE,
        CoverageMetric.BRANCH,
        CoverageMetric.INSTRUCTION,
    ],
)
