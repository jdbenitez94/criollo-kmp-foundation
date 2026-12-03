package dev.jdbenitez94.criollo.annotations

/**
 * Marks a declaration to be excluded from Kover coverage verification.
 *
 * [why] must be a non-blank justification (Compose IR residual, platform stub, etc.).
 * Prefer thinning implementation and behavioral tests before annotating; never use this
 * for product/business logic that tests can invoke (tier C).
 *
 * Kover 0.9 excludes the annotated declaration from **both** LINE and BRANCH counters.
 * [Lines] and [Branches] encode intent for reviewers and future metric-scoped filters;
 * they are wired to the same `annotatedBy` exclude today.
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
public annotation class CoverageExclude(val why: String) {
    /**
     * Intent: justify missing **line** coverage on this declaration.
     * Still excludes the whole declaration from Kover 0.9 reports (LINE+BRANCH).
     */
    @Target(AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION)
    @Retention(AnnotationRetention.RUNTIME)
    public annotation class Lines(val why: String)

    /**
     * Intent: justify missing **branch** coverage on this declaration.
     * Still excludes the whole declaration from Kover 0.9 reports (LINE+BRANCH).
     */
    @Target(AnnotationTarget.CLASS, AnnotationTarget.FILE, AnnotationTarget.FUNCTION)
    @Retention(AnnotationRetention.RUNTIME)
    public annotation class Branches(val why: String)
}
