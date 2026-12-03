import dev.jdbenitez94.criollo.buildlogic.ProjectConfig
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.engine.plugins.DokkaHtmlPluginParameters

class DokkaConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("org.jetbrains.dokka")
        target.extensions.configure(DokkaExtension::class.java) {
            moduleName.set(
                if (target == target.rootProject) {
                    "criollo-kmp-foundation"
                } else {
                    target.path.removePrefix(":").replace(":", "-")
                },
            )
            dokkaPublications.named("html") {
                includes.from(target.rootProject.file("config/dokka/module-docs.md"))
            }
            dokkaSourceSets.configureEach {
                sourceLink {
                    localDirectory.set(target.rootDir)
                    remoteUrl("https://github.com/jdbenitez94/criollo-kmp-foundation/tree/v${ProjectConfig.version}")
                    remoteLineSuffix.set("#L")
                }
                perPackageOption {
                    matchingRegex.set(".*\\.internal.*")
                    suppress.set(true)
                }
            }
            pluginsConfiguration.named("html", DokkaHtmlPluginParameters::class.java) {
                customAssets.from(
                    target.rootProject.file("assets/icon.svg"),
                    target.rootProject.file("config/dokka/logo-icon.svg"),
                )
                customStyleSheets.from(target.rootProject.file("config/dokka/logo-styles.css"))
                footerMessage.set("© 2026 Criollo KMP Foundation · Apache-2.0 License")
                homepageLink.set(ProjectConfig.Publishing.websiteUrl)
            }
        }
    }
}
