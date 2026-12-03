plugins {
    alias(libs.plugins.convention.root)
    alias(libs.plugins.com.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.org.jetbrains.compose) apply false
    alias(libs.plugins.org.jetbrains.kotlin.plugin.compose) apply false
    alias(libs.plugins.org.jetbrains.kotlin.multiplatform) apply false
    alias(libs.plugins.org.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.org.jetbrains.dokka) apply false
    alias(libs.plugins.org.jlleitschuh.gradle.ktlint) apply false
    alias(libs.plugins.io.gitlab.arturbosch.detekt) apply false
    alias(libs.plugins.dev.detekt) apply false
    // Declared here for version alignment; applied lazily via convention.{cyclonedx,owasp}
    // when those tasks (or enable properties) are requested — keeps parallel CI jobs off their
    // heavy Maven Central classpaths (emulator/Quality were losing races to "Could not find").
    alias(libs.plugins.org.owasp.dependencycheck) apply false
    alias(libs.plugins.org.cyclonedx.bom) apply false
}

val requestedTasks = gradle.startParameter.taskNames.map { it.lowercase() }
val enableOwasp =
    requestedTasks.any { "dependencycheck" in it } ||
        providers.gradleProperty("criollo.enableOwasp").orNull == "true"
val enableCyclonedx =
    requestedTasks.any { "cyclonedx" in it } ||
        providers.gradleProperty("criollo.enableCyclonedx").orNull == "true"

if (enableCyclonedx) {
    pluginManager.apply("convention.cyclonedx")
}
if (enableOwasp) {
    pluginManager.apply("convention.owasp")
}
