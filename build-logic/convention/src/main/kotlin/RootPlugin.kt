import dev.jdbenitez94.criollo.buildlogic.AndroidxMetadataStubKlibs
import dev.jdbenitez94.criollo.buildlogic.ProjectConfig
import dev.jdbenitez94.criollo.buildlogic.VerifyKlibMetadata
import dev.jdbenitez94.criollo.buildlogic.configureXcodeAvailability
import dev.jdbenitez94.criollo.buildlogic.criolloResolvedVersion
import dev.jdbenitez94.criollo.buildlogic.libsVersion
import dev.jdbenitez94.criollo.buildlogic.readCriolloBooleanProperty
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.Directory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.gradle.work.DisableCachingByDefault
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsPlugin
import org.jetbrains.kotlin.gradle.targets.js.npm.tasks.RootPackageJsonTask
import org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootEnvSpec
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeTest

@DisableCachingByDefault(because = "Deletes kotlinTransformedMetadataLibraries outputs.")
abstract class CleanKotlinTransformedMetadataTask : DefaultTask() {
    @get:Internal
    abstract val transformedMetadataDirs: ListProperty<Directory>

    @TaskAction
    fun run() {
        VerifyKlibMetadata.cleanTransformedMetadataDirs(
            transformedMetadataDirs.get().map { it.asFile },
        )
    }
}

@DisableCachingByDefault(because = "Strips AndroidX metadata stub klibs from transformed metadata outputs.")
abstract class StripAllAndroidxMetadataStubKlibsTask : DefaultTask() {
    @get:Internal
    abstract val transformedMetadataDirs: ListProperty<Directory>

    @get:Input
    abstract val includeComposeRuntime: Property<Boolean>

    @TaskAction
    fun run() {
        AndroidxMetadataStubKlibs.stripAllDirectories(
            transformedMetadataDirs.get().map { it.asFile },
            includeComposeRuntime = includeComposeRuntime.get(),
        )
    }
}

class RootPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        require(target == target.rootProject) {
            "convention.root must be applied to the root project"
        }

        val resolvedVersion = target.criolloResolvedVersion()
        target.configureXcodeAvailability()

        target.allprojects {
            group = ProjectConfig.group
            version = resolvedVersion
        }

        // Prefer host Node/Yarn (CI/local) — avoid Maven Central org.nodejs / com.yarnpkg resolution failures.
        target.allprojects {
            plugins.withType<NodeJsPlugin> {
                the<NodeJsEnvSpec>().download.set(false)
            }
            plugins.withType<YarnPlugin> {
                the<YarnRootEnvSpec>().download.set(false)
            }
        }

        // Apply Detekt on root first so convention.ktlint can detect the Detekt 2 line
        // when choosing ktlint-engine vs ktlint-engine-legacy.
        target.pluginManager.apply("convention.detekt")
        target.pluginManager.apply("convention.kover.aggregation")
        target.pluginManager.apply("convention.dokka")
        val dokkaDeps = target.dependencies
        listOf(
            ":annotations",
            ":coroutines",
            ":coroutines:compose",
            ":coroutines:viewmodel",
            ":result",
            ":runtime",
            ":kryptostore",
            ":kryptostore:crypto",
            ":kryptostore:serializers",
            ":kryptostore:preferences",
            ":kryptostore:android",
            ":kryptostore:migrate-android",
            ":ui",
            ":testing",
        ).forEach { path ->
            dokkaDeps.add("dokka", dokkaDeps.project(mapOf("path" to path)))
        }

        target.subprojects {
            pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
                pluginManager.apply("convention.detekt")
                pluginManager.apply("convention.ktlint")
                configureExpectActualClasses()
                configureKmpTestAndMetadataSafeguards()
            }
        }

        val installGitHooks = target.tasks.register("installGitHooks", InstallGitHooksTask::class.java) {
            group = "verification"
            description = "Points git core.hooksPath at gradle/hooks and marks hooks executable."
            rootDirProperty.set(target.layout.projectDirectory)
        }

        target.registerRootVerificationTasks(installGitHooks)
        target.registerRootAggregatorTasks()
        target.registerLocalCloudParityTask()
        target.registerKotlinYarnLockTasks()
        target.preRealizeRootPackageJsonTasks()

        target.gradle.projectsEvaluated {
            val stripAll = target.tasks.named("stripAllAndroidxMetadataStubKlibs")
            target.subprojects.forEach { subproject ->
                subproject.plugins.withId("org.jetbrains.kotlin.multiplatform") {
                    subproject.tasks.matching { task ->
                        task.name.startsWith("compile") && task.name.endsWith("KotlinMetadata")
                    }.configureEach {
                        stripAll.configure { dependsOn(this@configureEach) }
                    }
                }
            }
            if (!target.readCriolloBooleanProperty("criollo.ios.parallelNativeLinks", default = false)) {
                target.serializeKotlinNativeLinkTasks()
            }
        }

        target.libsVersion("kotlin")
    }

    /**
     * KGP's `:rootPackageJson` / `:wasmRootPackageJson` configure blocks iterate `allprojects`
     * `TaskContainer`s without acquiring subproject model locks (KT-48241).
     */
    private fun Project.preRealizeRootPackageJsonTasks() {
        gradle.projectsEvaluated {
            tasks.withType<RootPackageJsonTask>().forEach { _ -> }
        }
    }

    private fun Project.configureExpectActualClasses() {
        plugins.withId("org.jetbrains.kotlin.multiplatform") {
            extensions.configure<KotlinMultiplatformExtension> {
                targets.configureEach {
                    compilations.configureEach {
                        compileTaskProvider.configure {
                            compilerOptions {
                                freeCompilerArgs.add("-Xexpect-actual-classes")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun Project.configureKmpTestAndMetadataSafeguards() {
        val kotlinTransformedMetadata =
            layout.buildDirectory.dir("kotlinTransformedMetadataLibraries")
        tasks.matching { task ->
            task.name.startsWith("transform") && task.name.endsWith("DependenciesMetadata")
        }.configureEach {
            outputs.upToDateWhen {
                !AndroidxMetadataStubKlibs.areStubsMarkedStripped(
                    kotlinTransformedMetadata.get().asFile,
                )
            }
            doFirst {
                AndroidxMetadataStubKlibs.clearStubsStrippedMarker(
                    kotlinTransformedMetadata.get().asFile,
                )
            }
        }
        tasks.withType<KotlinJsTest>().configureEach {
            failOnNoDiscoveredTests.set(false)
        }
        tasks.withType<KotlinNativeTest>().matching { task ->
            task.name == "iosSimulatorArm64Test"
        }.configureEach {
            failOnNoDiscoveredTests.set(false)
        }
        tasks.withType<Test>().matching { task ->
            task.name == "testAndroidHostTest"
        }.configureEach {
            failOnNoDiscoveredTests.set(false)
        }
    }

    private fun Project.registerRootVerificationTasks(installGitHooks: TaskProvider<out Task>) {
        val ktlintCheck = tasks.register("ktlintCheck") {
            group = "verification"
            description = "Runs KtLint on all subprojects that apply convention.ktlint."
        }

        val qualityCheck = tasks.register("qualityCheck") {
            group = "verification"
            description = "Runs Detekt, KtLint, Kover verification, and JVM tooling tests."
            dependsOn(
                installGitHooks,
                "koverVerify",
                ":project-conventions:check",
                ":testing:test",
            )
        }

        tasks.register("formatAndCheck") {
            group = "verification"
            description = "Auto-formats with KtLint and runs all quality checks."
            dependsOn(qualityCheck)
        }

        val rootDetekt = tasks.named("detekt")
        val formatAndCheck = tasks.named("formatAndCheck")
        val buildLogicDetekt = gradle.includedBuild("build-logic").task(":convention:detekt")
        qualityCheck.configure {
            dependsOn(ktlintCheck, rootDetekt, buildLogicDetekt)
        }

        subprojects {
            val subproject = this
            pluginManager.withPlugin("org.jlleitschuh.gradle.ktlint") {
                ktlintCheck.configure {
                    dependsOn(subproject.tasks.named("ktlintCheck"))
                }
                formatAndCheck.configure {
                    dependsOn(subproject.tasks.named("ktlintFormat"))
                }
            }
            pluginManager.withPlugin("io.gitlab.arturbosch.detekt") {
                rootDetekt.configure {
                    dependsOn(subproject.tasks.named("detekt"))
                }
            }
            pluginManager.withPlugin("dev.detekt") {
                rootDetekt.configure {
                    dependsOn(subproject.tasks.named("detekt"))
                }
            }
        }
    }

    private fun Project.registerLocalCloudParityTask() {
        val coverageEnabled = readCriolloBooleanProperty("localCloudParity.coverage", default = false)
        val strictMarkdown = readCriolloBooleanProperty("localCloudParity.strictMarkdown", default = true)
        val strictDuplication = readCriolloBooleanProperty("localCloudParity.strictDuplication", default = true)
        val localCloudParity = tasks.register<LocalCloudParityTask>("localCloudParity") {
            group = "verification"
            description =
                "Optional local cloud parity: markdownlint + jscpd; with -PlocalCloudParity.coverage=true " +
                "also runs tests + koverXmlReport and best-effort Codecov/Codacy uploads. " +
                "Complexity: use detekt / qualityCheck."
            rootDirProperty.set(layout.projectDirectory)
            codecovSlug.set("jdbenitez94/criollo-kmp-foundation")
            runCoverageUploads.set(coverageEnabled)
            failOnMarkdownlint.set(strictMarkdown)
            failOnJscpd.set(strictDuplication)
            koverReportFile.set(layout.buildDirectory.file("reports/kover/report.xml"))
        }
        if (coverageEnabled) {
            localCloudParity.configure {
                dependsOn("jvmLibraryTests", "koverXmlReport")
            }
        }

        tasks.register<SyncObsidianDocsFilterTask>("syncObsidianDocsFilter") {
            group = "documentation"
            description = "Synchronizes .vault/ symlinks and Obsidian CSS allowlist for documentation folders."
            rootDirProperty.set(layout.projectDirectory)
            outputCssFile.set(layout.projectDirectory.file(".vault/.obsidian/snippets/hide-non-doc-folders.css"))
        }

        tasks.register("preparePullRequest") {
            group = "verification"
            description =
                "Run before opening a PR (localCloudParity). Used by gradle/hooks/pre-pr."
            dependsOn(localCloudParity)
        }
    }

    private fun Project.registerRootAggregatorTasks() {
        val apiDump = tasks.register("apiDump") {
            group = "verification"
            description = "Updates binary compatibility (.api) dump baselines for all published modules."
        }
        val apiCheck = tasks.register("apiCheck") {
            group = "verification"
            description = "Verifies binary compatibility (.api) baselines for all published modules."
        }
        subprojects {
            val sub = this
            sub.tasks.matching { task -> task.name == "updateKotlinAbi" }.configureEach {
                apiDump.configure { dependsOn(this@configureEach) }
            }
            sub.tasks.matching { task -> task.name == "checkKotlinAbi" }.configureEach {
                apiCheck.configure { dependsOn(this@configureEach) }
            }
        }

        val transformedMetadataDirs = transformedMetadataDirsForSubprojects()

        tasks.register("cleanKotlinTransformedMetadata", CleanKotlinTransformedMetadataTask::class.java) {
            group = "build"
            description = "Deletes kotlinTransformedMetadataLibraries in all subprojects (stale AndroidX stub klibs)."
            this.transformedMetadataDirs.set(transformedMetadataDirs)
        }

        tasks.register("stripAllAndroidxMetadataStubKlibs", StripAllAndroidxMetadataStubKlibsTask::class.java) {
            group = "build"
            description = "Removes Google AndroidX metadata stub klibs from all KMP subprojects."
            this.transformedMetadataDirs.set(transformedMetadataDirs)
            includeComposeRuntime.set(true)
        }

        val sentinelTransformedDirs =
            VerifyKlibMetadata.sentinelModulePaths.associateWith { modulePath ->
                project(modulePath).layout.buildDirectory.dir("kotlinTransformedMetadataLibraries").get().asFile
            }
        tasks.register("verifyKlibMetadata") {
            group = "verification"
            description =
                "Fails if sentinel modules contain AndroidX metadata stub klibs alongside JetBrains artifacts."
            dependsOn(
                ":coroutines:compose:compileCommonMainKotlinMetadata",
                ":coroutines:viewmodel:compileCommonMainKotlinMetadata",
                ":kryptostore:android:compileCommonMainKotlinMetadata",
                ":kryptostore:migrate-android:compileCommonMainKotlinMetadata",
                "stripAllAndroidxMetadataStubKlibs",
            )
            doLast {
                VerifyKlibMetadata.verifySentinelDirs(sentinelTransformedDirs)
            }
        }

        registerJvmLibraryTestsAggregator()
        registerBrowserAndIosTestAggregators()
        registerPublishToMavenLocalAggregator()
    }

    private fun Project.registerJvmLibraryTestsAggregator() {
        tasks.register("jvmLibraryTests") {
            group = "verification"
            description = "Runs JVM unit tests for all library modules."
            dependsOn(
                ":annotations:jvmTest",
                ":coroutines:jvmTest",
                ":coroutines:compose:jvmTest",
                ":coroutines:viewmodel:jvmTest",
                ":result:jvmTest",
                ":runtime:jvmTest",
                ":kryptostore:jvmTest",
                ":kryptostore:crypto:jvmTest",
                ":kryptostore:serializers:jvmTest",
                ":kryptostore:preferences:jvmTest",
                ":kryptostore:android:jvmTest",
                ":kryptostore:crypto:testAndroidHostTest",
                ":kryptostore:serializers:testAndroidHostTest",
                ":kryptostore:android:testAndroidHostTest",
                ":kryptostore:migrate-android:jvmTest",
                ":ui:jvmTest",
                ":testing:test",
                ":quality:rules:test",
                "verifyKlibMetadata",
            )
        }
    }

    private fun Project.registerBrowserAndIosTestAggregators() {
        val kmpBrowserTestModules = listOf(
            ":annotations",
            ":coroutines",
            ":coroutines:compose",
            ":coroutines:viewmodel",
            ":result",
            ":runtime",
            ":kryptostore",
            ":kryptostore:crypto",
            ":kryptostore:serializers",
            ":kryptostore:preferences",
            ":ui",
        )

        tasks.register("kryptostoreJsBrowserTests") {
            group = "verification"
            description =
                "Runs kryptostore JS browser tests (IndexedDB / localStorage / WebCrypto)."
            dependsOn(
                ":kryptostore:jsBrowserTest",
                ":kryptostore:preferences:jsBrowserTest",
                ":kryptostore:crypto:jsBrowserTest",
                ":kryptostore:serializers:jsBrowserTest",
            )
        }

        tasks.register("allJsBrowserTests") {
            group = "verification"
            description = "Runs jsBrowserTest for every published multiplatform library module."
            dependsOn(kmpBrowserTestModules.map { modulePath -> "$modulePath:jsBrowserTest" })
        }

        tasks.register("allWasmJsBrowserTests") {
            group = "verification"
            description = "Runs wasmJsBrowserTest for every published multiplatform library module."
            dependsOn(kmpBrowserTestModules.map { modulePath -> "$modulePath:wasmJsBrowserTest" })
        }

        tasks.register("allIosSimulatorTests") {
            group = "verification"
            description =
                "Runs iosSimulatorArm64Test for every published multiplatform library module (macOS/Xcode)."
            dependsOn(kmpBrowserTestModules.map { modulePath -> "$modulePath:iosSimulatorArm64Test" })
        }
    }

    private fun Project.registerPublishToMavenLocalAggregator() {
        tasks.register("publishToMavenLocal") {
            group = "publishing"
            description = "Publishes the BOM, library modules, and the project-conventions plugin locally."
            dependsOn(
                ":bom:publishToMavenLocal",
                ":annotations:publishToMavenLocal",
                ":coroutines:publishToMavenLocal",
                ":coroutines:compose:publishToMavenLocal",
                ":coroutines:viewmodel:publishToMavenLocal",
                ":result:publishToMavenLocal",
                ":runtime:publishToMavenLocal",
                ":kryptostore:publishToMavenLocal",
                ":kryptostore:crypto:publishToMavenLocal",
                ":kryptostore:serializers:publishToMavenLocal",
                ":kryptostore:preferences:publishToMavenLocal",
                ":kryptostore:android:publishToMavenLocal",
                ":ui:publishToMavenLocal",
                ":kryptostore:migrate-android:publishToMavenLocal",
                ":testing:publishToMavenLocal",
                ":project-conventions:publishToMavenLocal",
            )
        }
    }

    private fun Project.registerKotlinYarnLockTasks() {
        tasks.matching { it.name == "kotlinStoreYarnLock" }.configureEach {
            dependsOn("kotlinUpgradeYarnLock")
        }
        tasks.matching { it.name == "kotlinWasmStoreYarnLock" }.configureEach {
            dependsOn("kotlinWasmUpgradeYarnLock")
        }

        tasks.register("upgradeKotlinYarnLocks") {
            group = "build setup"
            description =
                "Upgrades both JS (kotlin-js-store/yarn.lock) and " +
                "Wasm (kotlin-js-store/wasm/yarn.lock) yarn lock files."
            dependsOn("kotlinUpgradeYarnLock", "kotlinWasmUpgradeYarnLock")
        }

        tasks.register("checkKotlinYarnLocks") {
            group = "verification"
            description =
                "Fails if either the JS or Wasm Kotlin yarn lock is out of date. " +
                "Run upgradeKotlinYarnLocks locally to fix."
            dependsOn("kotlinStoreYarnLock", "kotlinWasmStoreYarnLock")
        }

        tasks.matching { it.name.contains("PackageLock") }.configureEach {
            enabled = false
        }
    }
}

private fun Project.transformedMetadataDirsForSubprojects() =
    subprojects.map { subproject ->
        subproject.layout.buildDirectory.dir("kotlinTransformedMetadataLibraries").get()
    }

private fun Project.serializeKotlinNativeLinkTasks() {
    val linkTasks = subprojects
        .filter { it.plugins.hasPlugin("org.jetbrains.kotlin.multiplatform") }
        .flatMap { subproject ->
            subproject.tasks.matching { task ->
                val name = task.name
                name.startsWith("link") && name.contains("Ios", ignoreCase = true)
            }.toList()
        }.sortedBy { it.path }
    for (index in 1 until linkTasks.size) {
        linkTasks[index].dependsOn(linkTasks[index - 1])
    }
}
