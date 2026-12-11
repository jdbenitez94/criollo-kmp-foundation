plugins {
    alias(libs.plugins.criollo.kmp.library)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.serialization)
}

kotlin {
    android {
        withHostTest {}
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":kryptostore:crypto"))
            api(project(":annotations"))
            api(libs.androidx.datastore.core.okio)
            api(libs.androidx.datastore.preferences.core)
            implementation(libs.org.jetbrains.kotlinx.serialization.protobuf)
        }
        jvmTest.dependencies {
            implementation(libs.com.squareup.okio.fakefilesystem)
            implementation(project(":quality:rules"))
        }
        named("androidHostTest") {
            dependencies {
                implementation(libs.org.jetbrains.kotlin.test)
            }
        }
    }
}
