plugins {
    alias(libs.plugins.criollo.kmp.library)
    alias(libs.plugins.org.jetbrains.compose)
    alias(libs.plugins.org.jetbrains.kotlin.plugin.compose)
}

kotlin {
    @Suppress("UnstableApiUsage")
    android {
        // commonTest exists; without host tests AGP warns on every sync/assemble.
        withHostTest {}
    }
    sourceSets {
        commonMain.dependencies {
            api(libs.org.jetbrains.compose.runtime)
            api(libs.org.jetbrains.compose.ui)
            api(libs.org.jetbrains.compose.ui.graphics)
            api(libs.org.jetbrains.compose.foundation)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
        }
        commonTest.dependencies {
            implementation(libs.org.jetbrains.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.io.strikt.bom))
            implementation(libs.io.strikt.core)
            implementation(libs.org.jetbrains.compose.ui.test.junit4)
            implementation(compose.desktop.currentOs)
        }
    }
}
