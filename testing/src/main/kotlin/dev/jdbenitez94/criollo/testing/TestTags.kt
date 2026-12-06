package dev.jdbenitez94.criollo.testing

import org.junit.jupiter.api.Tag

/**
 * Canonical JUnit 5 `@Tag` constants shared across Criollo projects so Gradle `excludeTags` / `includeTags`
 * filters stay consistent instead of relying on ad-hoc strings.
 */
public object TestTags {
    /** Tag value for Robolectric suites. */
    public const val ROBOLECTRIC: String = "robolectric"

    /** Tag value for integration suites. */
    public const val INTEGRATION: String = "integration"

    /** Tag value for intentionally slow suites. */
    public const val SLOW: String = "slow"

    /** Tag value for suites that require Docker. */
    public const val DOCKER: String = "docker"
}

/**
 * Marks a test class or method as a Robolectric suite (`@Tag(TestTags.ROBOLECTRIC)`).
 *
 * Excluded from default unit test tasks by `TestingConventionsPlugin` and executed via dedicated
 * sequential `*Robolectric` tasks.
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Tag(TestTags.ROBOLECTRIC)
public annotation class RobolectricTest

/** Marks a test class or method as an integration suite (`@Tag(TestTags.INTEGRATION)`). */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Tag(TestTags.INTEGRATION)
public annotation class IntegrationTest

/** Marks a test class or method as a slow suite (`@Tag(TestTags.SLOW)`). */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Tag(TestTags.SLOW)
public annotation class SlowTest

/** Marks a test class or method as requiring Docker (`@Tag(TestTags.DOCKER)`). */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Tag(TestTags.DOCKER)
public annotation class DockerTest
