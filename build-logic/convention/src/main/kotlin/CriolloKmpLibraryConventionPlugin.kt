import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import dev.jdbenitez94.criollo.buildlogic.KlibModuleNaming
import dev.jdbenitez94.criollo.buildlogic.ProjectConfig
import dev.jdbenitez94.criollo.buildlogic.criolloResolvedVersion
import dev.jdbenitez94.criollo.buildlogic.isXcodeAvailable
import dev.jdbenitez94.criollo.buildlogic.libs
import dev.jdbenitez94.criollo.buildlogic.readCriolloBooleanProperty
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

class CriolloKmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.group = ProjectConfig.group
        target.version = target.criolloResolvedVersion()

        with(target.pluginManager) {
            apply("convention.kover.library")
            apply("convention.ktlint")
            apply("convention.detekt")
            apply("convention.dokka")
            apply("criollo.maven-publish")
        }

        target.configureKmpTargets()
        // After KMP targets exist so jvmTest / androidHostTest source sets are present.
        target.pluginManager.apply("convention.junit5")
        target.plugins.withId("org.jetbrains.kotlin.multiplatform") {
            KlibModuleNaming.configureUniqueModuleName(target)
            KlibModuleNaming.configureDuplicatedUniqueNameStrategy(target)
        }
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class, ExperimentalWasmDsl::class)
    private fun Project.configureKmpTargets() {
        val androidNamespace = when (path) {
            ":coroutines" -> ProjectConfig.Namespaces.coroutines
            ":coroutines:compose" -> ProjectConfig.Namespaces.coroutinesCompose
            ":coroutines:viewmodel" -> ProjectConfig.Namespaces.coroutinesViewmodel
            ":result" -> ProjectConfig.Namespaces.result
            ":runtime" -> ProjectConfig.Namespaces.runtime
            ":kryptostore" -> ProjectConfig.Namespaces.kryptostore
            ":kryptostore:crypto" -> ProjectConfig.Namespaces.kryptostoreCrypto
            ":kryptostore:serializers" -> ProjectConfig.Namespaces.kryptostoreSerializers
            ":kryptostore:preferences" -> ProjectConfig.Namespaces.kryptostorePreferences
            ":kryptostore:android" -> ProjectConfig.Namespaces.kryptostoreAndroid
            ":kryptostore:migrate-android" -> ProjectConfig.Namespaces.kryptostoreMigrateAndroid
            ":ui" -> ProjectConfig.Namespaces.ui
            ":annotations" -> ProjectConfig.Namespaces.annotations
            else -> error("criollo.kmp-library applies only to known library modules (got $path)")
        }

        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        extensions.configure<KotlinMultiplatformExtension> {
            explicitApi()
            @OptIn(ExperimentalAbiValidation::class)
            abiValidation {
                // When Apple targets cannot be compiled on this host (cinterop / cross-compilation
                // disabled), retain their declarations from the committed .klib.api reference dump
                // so Linux `checkKotlinAbi` does not drop iosArm64/iosSimulatorArm64 from Targets.
                keepLocallyUnsupportedTargets.set(true)
            }
            applyDefaultHierarchyTemplate()

            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                this.namespace = androidNamespace
                compileSdk {
                    version = release(ProjectConfig.Android.compileSdk) {
                        minorApiLevel = ProjectConfig.Android.compileSdkMinor
                    }
                }
                minSdk = ProjectConfig.Android.minSdk
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                    freeCompilerArgs.add("-jvm-default=no-compatibility")
                }
            }

            // Always declare Apple targets so klib ABI dumps include iosArm64/iosSimulatorArm64.
            // Linux CI cross-compiles Apple klibs (`kotlin.native.enableKlibsCrossCompilation`
            // defaults to true). Skipping registration made Ubuntu `checkKotlinAbi` emit
            // Targets: [js, wasmJs] and fail against Mac-authored dumps.
            // Publish still requires macOS + Xcode when -Pcriollo.requireAppleTargets=true
            // (cinterop / final Apple binaries / Central must never silently omit iOS).
            val requireAppleTargets = readCriolloBooleanProperty("criollo.requireAppleTargets", default = false)
            val xcodeAvailable = isXcodeAvailable()
            if (requireAppleTargets && !xcodeAvailable) {
                error(
                    "criollo.requireAppleTargets=true but Xcode is not available. " +
                        "Publish Apple klibs from a macOS runner (see docs/publishing.md).",
                )
            }
            iosArm64()
            iosSimulatorArm64()

            jvm {
                compilerOptions {
                    freeCompilerArgs.add("-jvm-default=no-compatibility")
                }
            }
            js {
                browser {
                    if (path in KRYPTOSTORE_JS_BROWSER_TEST_MODULES) {
                        testTask {
                            useKarma {
                                useChromeHeadless()
                            }
                        }
                    }
                }
            }
            wasmJs { browser() }

            if (path in NON_WEB_HIERARCHY_MODULES) {
                val nonWebMain = sourceSets.create("nonWebMain") {
                    dependsOn(sourceSets.getByName("commonMain"))
                }
                sourceSets.getByName("androidMain").dependsOn(nonWebMain)
                sourceSets.getByName("jvmMain").dependsOn(nonWebMain)
                sourceSets.findByName("iosMain")?.dependsOn(nonWebMain)
            }

            val exposeCoroutinesApi = path in COROUTINES_API_MODULES
            val kryptostoreModule = path.startsWith(":kryptostore")
            val testingProject = rootProject.project(":testing")
            sourceSets.configureEach {
                when (name) {
                    "commonMain" -> {
                        dependencies {
                            val coroutines =
                                libs.findLibrary("org-jetbrains-kotlinx-coroutines-core").get()
                            if (exposeCoroutinesApi) {
                                api(coroutines)
                            } else {
                                implementation(coroutines)
                            }
                        }
                    }
                    "commonTest" -> {
                        dependencies {
                            implementation(libs.findLibrary("org-jetbrains-kotlin-test").get())
                            implementation(libs.findLibrary("org-jetbrains-kotlinx-coroutines-test").get())
                        }
                    }
                    "jvmTest", "androidHostTest" -> {
                        dependencies {
                            implementation(
                                project.dependencies.platform(libs.findLibrary("io-strikt-bom").get()),
                            )
                            implementation(libs.findLibrary("io-strikt-core").get())
                            if (kryptostoreModule) {
                                implementation(testingProject)
                            }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        /** Modules that publish kotlinx-coroutines-core as an API dependency. */
        val COROUTINES_API_MODULES = setOf(":coroutines", ":result", ":runtime")

        /** nonWebMain intermediate source set (android/jvm/ios share native-ish storage). */
        val NON_WEB_HIERARCHY_MODULES = setOf(":kryptostore", ":kryptostore:preferences")

        /** Modules that run Karma Chrome Headless storage tests (REQ-STO-02..04). */
        val KRYPTOSTORE_JS_BROWSER_TEST_MODULES = setOf(
            ":kryptostore",
            ":kryptostore:preferences",
            ":kryptostore:crypto",
        )
    }
}
