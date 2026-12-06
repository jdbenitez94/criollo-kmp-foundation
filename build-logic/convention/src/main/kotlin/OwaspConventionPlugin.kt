import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.owasp.dependencycheck.gradle.extension.DependencyCheckExtension
import java.io.File
import java.util.Properties

/**
 * Configures OWASP Dependency-Check.
 * Applied lazily from root `build.gradle.kts` only when `dependencyCheck*` tasks are requested.
 */
class OwaspConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("org.owasp.dependencycheck")

        target.extensions.configure<DependencyCheckExtension> {
            failBuildOnCVSS.set(7.0f)
            // NVD API 503/outages should not fail CI when cached data + datafeed exist.
            failOnError.set(false)
            suppressionFile.set("config/owasp/suppressions.xml")

            nvd {
                apiKey.set(readNvdApiKey(target.rootDir))
                validForHours.set(168)
                datafeedUrl.set("https://dependency-check.github.io/DependencyCheck_Builder/nvd_cache/nvdcve-{0}.json.gz")
            }

            val nvdDir = System.getenv("OWASP_NVD_DIR")
            if (!nvdDir.isNullOrBlank()) {
                data {
                    directory.set(nvdDir)
                }
            }

            // KMP/JVM/Android libraries — skip ecosystem analyzers we never ship.
            analyzers {
                assemblyEnabled.set(false)
                msbuildEnabled.set(false)
                nuspecEnabled.set(false)
                nugetconfEnabled.set(false)
                bundleAuditEnabled.set(false)
                nodePackage.enabled.set(false)
                nodeAudit.enabled.set(false)
                retirejs.enabled.set(false)
            }
        }
    }

    private fun readNvdApiKey(rootDir: File): String? {
        val fromEnv = System.getenv("NVD_API_KEY")
        if (!fromEnv.isNullOrBlank()) return fromEnv
        val localProps = File(rootDir, "local.properties")
        if (!localProps.isFile) return null
        val props = Properties()
        localProps.inputStream().use { props.load(it) }
        return props.getProperty("nvdApiKey")
    }
}
