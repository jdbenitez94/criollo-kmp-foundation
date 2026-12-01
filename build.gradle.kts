import dev.jdbenitez94.criollo.buildlogic.readCriolloProperty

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
    alias(libs.plugins.org.owasp.dependencycheck)
    alias(libs.plugins.org.cyclonedx.bom)
}

tasks.cyclonedxBom {
    // Library SBOM for CI artifact (complements Dependency Review + OWASP).
    // Run with --no-parallel on Gradle 9 to avoid unsafe multi-project config resolution.
    setIncludeConfigs(listOf("runtimeClasspath", "compileClasspath"))
    setProjectType("library")
    setSchemaVersion("1.5")
    setDestination(layout.buildDirectory.dir("reports/sbom").get().asFile)
    setOutputName("bom")
    setOutputFormat("json")
}

dependencyCheck {
    failBuildOnCVSS = 7.0f
    // NVD API 503/outages should not fail CI when cached data + datafeed exist.
    failOnError = false
    suppressionFile = "config/owasp/suppressions.xml"

    // Without an NVD API key, CVE DB updates are rate-limited and can take tens of minutes.
    // Request a key: https://nvd.nist.gov/developers/request-an-api-key
    // Provide via env `NVD_API_KEY`, `-PnvdApiKey=…`, or `nvdApiKey` in local.properties.
    nvd {
        apiKey = providers.environmentVariable("NVD_API_KEY").orNull
            ?: readCriolloProperty("nvdApiKey")
        validForHours = 168
        datafeedUrl = "https://dependency-check.github.io/DependencyCheck_Builder/nvd_cache/nvdcve-{0}.json.gz"
    }

    // CI caches this directory separately from Gradle User Home (PR caches are read-only).
    providers.environmentVariable("OWASP_NVD_DIR").orNull?.let { nvdDir ->
        data {
            directory = nvdDir
        }
    }

    // KMP/JVM/Android libraries — skip ecosystem analyzers we never ship.
    analyzers {
        assemblyEnabled = false
        msbuildEnabled = false
        nuspecEnabled = false
        nugetconfEnabled = false
        bundleAuditEnabled = false
        nodePackage.enabled = false
        nodeAudit.enabled = false
        retirejs.enabled = false
    }
}
