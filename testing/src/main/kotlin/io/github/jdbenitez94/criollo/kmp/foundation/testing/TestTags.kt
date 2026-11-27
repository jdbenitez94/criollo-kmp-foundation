package io.github.jdbenitez94.criollo.kmp.foundation.testing

import org.junit.jupiter.api.Tag

/**
 * Canonical JUnit 5 `@Tag` constants shared across Criollo projects so Gradle `excludeTags` / `includeTags`
 * filters stay consistent instead of relying on ad-hoc strings.
 */
public object TestTags {
    public const val ROBOLECTRIC: String = "robolectric"
    public const val INTEGRATION: String = "integration"
    public const val SLOW: String = "slow"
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
