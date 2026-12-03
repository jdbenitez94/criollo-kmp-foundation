import org.cyclonedx.gradle.CyclonedxAggregateTask
import org.cyclonedx.gradle.CyclonedxDirectTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType

/**
 * Configures CycloneDX 3.x SBOM generation (`cyclonedxDirectBom` + `cyclonedxBom`).
 * Applied lazily from root `build.gradle.kts` only when CycloneDX tasks are requested.
 */
class CycloneDxConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("org.cyclonedx.bom")

        target.tasks.withType<CyclonedxDirectTask>().configureEach {
            includeConfigs.set(listOf("runtimeClasspath", "compileClasspath"))
        }

        target.tasks.withType<CyclonedxAggregateTask>().configureEach {
            jsonOutput.set(target.layout.buildDirectory.file("reports/sbom/bom.json"))
            xmlOutput.unsetConvention()
        }
    }
}
