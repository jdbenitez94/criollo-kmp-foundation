import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Shared convention plugin for Compose Multiplatform library modules (`:coroutines:compose`, `:ui`).
 */
class CriolloComposeLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("criollo.kmp-library")
        target.pluginManager.apply("org.jetbrains.compose")
        target.pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    }
}
