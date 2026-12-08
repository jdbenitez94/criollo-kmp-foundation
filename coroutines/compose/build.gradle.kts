plugins {
    alias(libs.plugins.criollo.compose.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":coroutines"))
            implementation(libs.org.jetbrains.compose.runtime)
        }
        jvmTest.dependencies {
            implementation(libs.org.jetbrains.compose.ui.test.junit4)
        }
    }
}
