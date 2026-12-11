plugins {
    alias(libs.plugins.criollo.kmp.library)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":kryptostore:crypto"))
            api(project(":kryptostore:serializers"))
            api(libs.androidx.datastore.core.okio)
            implementation(libs.org.jetbrains.kotlinx.serialization.protobuf)
        }
        jvmTest {
            resources.srcDir("src/webMain/resources")
        }
        jvmTest.dependencies {
            implementation(libs.com.squareup.okio.fakefilesystem)
            implementation(project(":quality:rules"))
        }
    }
}
