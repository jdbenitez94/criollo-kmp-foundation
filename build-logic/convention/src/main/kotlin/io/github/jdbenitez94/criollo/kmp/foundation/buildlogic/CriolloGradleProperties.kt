package io.github.jdbenitez94.criollo.kmp.foundation.buildlogic

import org.gradle.api.Project
import java.io.File
import java.util.Properties

/**
 * Reads a property in order of precedence:
 * 1. CLI `-P` or `gradle.properties` (via Gradle Provider)
 * 2. `local.properties` in `rootProject` (or parent directory for included builds)
 */
fun Project.readCriolloProperty(name: String): String? {
    providers.gradleProperty(name).orNull?.takeIf { it.isNotBlank() }?.let { return it }

    val localPropsFile = sequenceOf(
        File(rootProject.rootDir, "local.properties"),
        rootProject.rootDir.parentFile?.let { File(it, "local.properties") },
    ).filterNotNull().firstOrNull { it.isFile } ?: return null

    val props = Properties()
    localPropsFile.inputStream().use { props.load(it) }
    return props.getProperty(name)?.takeIf { it.isNotBlank() }
}

/**
 * Reads a boolean flag from `-P`, `gradle.properties`, then `local.properties`.
 */
fun Project.readCriolloBooleanProperty(name: String, default: Boolean = false): Boolean =
    readCriolloProperty(name)?.toBoolean() ?: default
