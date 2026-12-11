import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.withType

/**
 * Shared convention plugin for Compose Multiplatform library modules (`:coroutines:compose`, `:ui`).
 *
 * Browser smoke tests for these libraries do not use `runComposeUiTest` on JS/Wasm. Declaring
 * `binaries.executable()` just to satisfy Compose's Skiko check has been observed to hang JVM
 * Compose UI tests locally, so we disable the configuration-check tasks instead.
 *
 * JVM Compose UI tests force Skiko software rendering so headless CI / local agents do not hang
 * waiting on a GPU/Metal context.
 */
class CriolloComposeLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("criollo.kmp-library")
        target.pluginManager.apply("org.jetbrains.compose")
        target.pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        target.tasks.configureEach {
            if (name.startsWith("checkComposeUiTestConfiguration")) {
                enabled = false
            }
        }
        target.tasks.withType<Test>().configureEach {
            systemProperty("java.awt.headless", "true")
            systemProperty("org.jetbrains.skiko.renderApi", "SOFTWARE")
        }
    }
}
