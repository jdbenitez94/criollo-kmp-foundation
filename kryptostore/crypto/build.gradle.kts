import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

plugins {
    alias(libs.plugins.criollo.kmp.library)
}

kotlin {
    android {
        withHostTest {}
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        val jvmAndAndroidMain = create("jvmAndAndroidMain") {
            dependsOn(commonMain.get())
            dependencies {
                // Shared Android/JVM Tink APIs; compileOnly so androidMain gets tink-android
                // and jvmMain gets tink without duplicate class collisions in downstream Android apps.
                compileOnly(libs.com.google.crypto.tink)
            }
        }
        commonMain.dependencies {
            api(project(":annotations"))
        }
        androidMain {
            dependsOn(jvmAndAndroidMain)
            dependencies {
                implementation(libs.com.google.crypto.tink.android)
            }
        }
        jvmMain {
            dependsOn(jvmAndAndroidMain)
            dependencies {
                implementation(libs.com.google.crypto.tink)
                implementation(libs.net.java.dev.jna)
                implementation(libs.net.java.dev.jna.platform)
            }
        }
        iosMain.dependencies {
            implementation(libs.dev.whyoleg.cryptography.core)
            implementation(libs.dev.whyoleg.cryptography.provider.apple)
        }
        jvmTest.dependencies {
            implementation(project(":quality:rules"))
        }
        // Device tests are Android-instrumented (JUnit4); Jupiter is not dex-compatible here.
        named("androidDeviceTest") {
            dependencies {
                implementation(libs.junit)
                implementation(libs.androidx.test.ext.junit)
                implementation(libs.androidx.test.runner)
            }
        }
    }
}

extensions.configure<KoverProjectExtension> {
    reports {
        filters {
            excludes {
                // AndroidKeyStore is unavailable in JVM host tests; all surrounding Android orchestration
                // is covered through an injected in-memory master AEAD.
                classes(
                    "dev.jdbenitez94.criollo.kryptostore.crypto." +
                        "AndroidKeystoreMasterAeadFactory",
                    // Kotlin emits this uncallable JVM bridge; '?' matches the '$' that Kover
                    // otherwise treats as an end-anchor in class-name filters.
                    "dev.jdbenitez94.criollo.kryptostore.crypto." +
                        "AlgorithmProvider?DefaultImpls",
                )
            }
        }
    }
}
