package dev.jdbenitez94.criollo.buildlogic

import org.gradle.api.GradleException
import org.gradle.api.Project

/**
 * Validates that a version string follows Semantic Versioning (SemVer).
 *
 * Expected format: `MAJOR.MINOR.PATCH[-prerelease][+build]`
 *
 * @throws GradleException if the format is invalid.
 */
fun validateSemVer(version: String) {
    val semverPattern = Regex("""^\d+\.\d+\.\d+(-[\w\-.]+)?(\+[\w\-.]+)?$""")
    if (!semverPattern.matches(version)) {
        throw GradleException(
            "Invalid SemVer format: $version. Expected format: MAJOR.MINOR.PATCH[-prerelease][+build]",
        )
    }
}

/**
 * Effective publish/build version: `-Pcriollo.version=…` overrides [ProjectConfig.version]
 * (used for Central Portal SNAPSHOT publishes from `dev`).
 */
fun Project.criolloResolvedVersion(): String {
    val override = readCriolloProperty("criollo.version")
    return override?.also { validateSemVer(it) } ?: ProjectConfig.version
}
