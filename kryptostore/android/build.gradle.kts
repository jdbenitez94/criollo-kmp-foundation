plugins {
    alias(libs.plugins.criollo.kmp.library)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.serialization)
}

kotlin {
    android {
        withHostTest {}
    }
    sourceSets {
        val jvmAndAndroidMain = create("jvmAndAndroidMain") {
            dependsOn(commonMain.get())
        }
        androidMain {
            dependsOn(jvmAndAndroidMain)
        }
        jvmMain {
            dependsOn(jvmAndAndroidMain)
        }
        commonMain.dependencies {
            // Android-only DX; other targets publish empty metadata artifacts.
            api(project(":kryptostore"))
            api(project(":kryptostore:preferences"))
            api(project(":kryptostore:crypto"))
            api(project(":annotations"))
            api(libs.androidx.datastore.core.okio)
            api(libs.androidx.datastore.preferences.core)
            implementation(libs.org.jetbrains.kotlinx.serialization.protobuf)
        }
        jvmTest.dependencies {
            implementation(project(":quality:rules"))
        }
        named("androidHostTest") {
            dependencies {
                implementation(libs.org.jetbrains.kotlinx.serialization.protobuf)
            }
        }
    }
}
