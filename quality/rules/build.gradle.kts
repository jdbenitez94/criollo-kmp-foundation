plugins {
    alias(libs.plugins.org.jetbrains.kotlin.jvm)
    alias(libs.plugins.convention.junit5)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
}

kotlin {
    explicitApi()
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

dependencies {
    implementation(libs.org.jetbrains.kotlin.test)
    testImplementation(project(":annotations"))
    testImplementation(libs.com.lemonappdev.konsist)
}
