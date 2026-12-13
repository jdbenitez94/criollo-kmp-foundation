package dev.jdbenitez94.criollo.buildlogic

import org.gradle.api.Project
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.plugins.signing.Sign
import org.gradle.plugins.signing.SigningExtension

fun Project.configureCriolloPublishing(artifactIdOverride: String? = null) {
    pluginManager.apply("maven-publish")
    pluginManager.apply("signing")

    val versionString = version.toString().takeUnless { it == "unspecified" } ?: ProjectConfig.version
    require(versionString != "unspecified") {
        "Project $path must have a version (set ProjectConfig.version in build-logic)."
    }
    version = versionString
    group = ProjectConfig.group

    val baseArtifactId = artifactIdOverride ?: canonicalArtifactId(path, name)
    val scmRevision = resolveScmRevision()

    configureJarManifests(versionString, scmRevision)
    configureJavaSourcesAndJavadocJars()
    configureKmpJavadocJar()
    configureMavenPublications(baseArtifactId, versionString, scmRevision)
    configurePublicationSigning()
}

private fun Project.resolveScmRevision(): Provider<String> = providers.environmentVariable("GITHUB_SHA")
    .map { it.take(12) }
    .orElse(
        providers.exec {
            commandLine("git", "rev-parse", "--short", "HEAD")
            isIgnoreExitValue = true
        }.standardOutput.asText.map { it.trim().ifEmpty { "unknown" } },
    )

private fun Project.configureJarManifests(versionString: String, scmRevision: Provider<String>) {
    val licenseFile = rootProject.file("LICENSE")
    val noticeFile = rootProject.file("NOTICE")
    tasks.withType(org.gradle.jvm.tasks.Jar::class.java).configureEach {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        if (licenseFile.isFile) {
            from(licenseFile) {
                into("META-INF")
                rename { "LICENSE.txt" }
            }
        }
        if (noticeFile.isFile) {
            from(noticeFile) {
                into("META-INF")
                rename { "NOTICE.txt" }
            }
        }
        manifest {
            attributes(
                mapOf(
                    "Implementation-Version" to versionString,
                    "SCM-Revision" to scmRevision,
                ),
            )
        }
    }
}

private fun Project.configureJavaSourcesAndJavadocJars() {
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

private fun Project.configureKmpJavadocJar() {
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        val kmpJavadocJar = tasks.register<Jar>("kmpJavadocJar") {
            archiveClassifier.set("javadoc")
        }
        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                if (name == "kotlinMultiplatform" || name == "jvm") {
                    artifact(kmpJavadocJar)
                }
            }
        }
    }
}

private fun Project.configureMavenPublications(
    baseArtifactId: String,
    versionString: String,
    scmRevision: Provider<String>,
) {
    fun configurePublicationArtifactIds() {
        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                groupId = ProjectConfig.group
                // Plugin markers must keep Gradle's artifactId (= plugin id) for resolution.
                if (name.endsWith("PluginMarkerMaven")) {
                    return@configureEach
                }
                artifactId = when (name) {
                    "kotlinMultiplatform", "mavenJava", "pluginMaven" -> baseArtifactId
                    else -> "$baseArtifactId-$name"
                }
            }
        }
    }

    extensions.configure<PublishingExtension> {
        publications.withType<MavenPublication>().configureEach {
            pom {
                name.set(pomNameFor(baseArtifactId))
                description.set(pomDescriptionFor(baseArtifactId))
                url.set(ProjectConfig.Publishing.websiteUrl)
                inceptionYear.set(ProjectConfig.Publishing.inceptionYear)
                licenses {
                    license {
                        name.set(ProjectConfig.Publishing.licenseName)
                        url.set(ProjectConfig.Publishing.licenseUrl)
                        distribution.set(ProjectConfig.Publishing.licenseDistribution)
                    }
                }
                developers {
                    developer {
                        id.set(ProjectConfig.Publishing.developerId)
                        name.set(ProjectConfig.Publishing.developerName)
                        url.set(ProjectConfig.Publishing.developerUrl)
                    }
                }
                scm {
                    url.set(ProjectConfig.Publishing.repoUrl)
                    connection.set("scm:git:https://github.com/jdbenitez94/criollo-kmp-foundation.git")
                    developerConnection.set(
                        "scm:git:ssh://git@github.com/jdbenitez94/criollo-kmp-foundation.git",
                    )
                    tag.set(
                        if (versionString.endsWith("SNAPSHOT")) {
                            scmRevision
                        } else {
                            providers.provider { "v$versionString" }
                        },
                    )
                }
                issueManagement {
                    system.set("GitHub Issues")
                    url.set(ProjectConfig.Publishing.issuesUrl)
                }
            }
        }

        repositories {
            maven {
                name = "mavenCentral"
                val releaseUrl = ProjectConfig.Publishing.mavenCentralReleaseUrl
                val snapshotUrl = ProjectConfig.Publishing.mavenCentralSnapshotUrl
                url = uri(if (versionString.endsWith("SNAPSHOT")) snapshotUrl else releaseUrl)
                credentials {
                    username = readCriolloProperty("mavenCentralUsername")
                    password = readCriolloProperty("mavenCentralPassword")
                }
            }
            maven {
                name = "centralBundle"
                url = uri(rootProject.layout.buildDirectory.dir("central-bundle"))
            }
            maven {
                name = "githubPackages"
                val ghRepo = readCriolloProperty("githubPackagesRepository")
                    ?: System.getenv("GITHUB_REPOSITORY")
                    ?: ProjectConfig.Publishing.githubPackagesRepository
                url = uri("https://maven.pkg.github.com/$ghRepo")
                credentials {
                    username = readCriolloProperty("githubPackagesUsername")
                        ?: System.getenv("GITHUB_ACTOR")
                        ?: ""
                    password = readCriolloProperty("githubPackagesPassword")
                        ?: System.getenv("GITHUB_TOKEN")
                        ?: ""
                }
            }
        }
    }

    configurePublicationArtifactIds()
    afterEvaluate { configurePublicationArtifactIds() }
}

private fun Project.configurePublicationSigning() {
    val inMemoryKey = readCriolloProperty("signingInMemoryKey")
    val inMemoryPassword = readCriolloProperty("signingInMemoryPassword")
    val inMemoryKeyId = readCriolloProperty("signingInMemoryKeyId")

    val useLocalKeyring = inMemoryKey.isNullOrBlank() &&
        readCriolloBooleanProperty("signing.enable", default = false)
    if (useLocalKeyring) {
        val localKeyId = readCriolloProperty("signing.keyId")
        val localPassword = readCriolloProperty("signing.password")
        val localKeyRing = readCriolloProperty("signing.secretKeyRingFile")
        if (!localKeyId.isNullOrBlank() && !localPassword.isNullOrBlank() && !localKeyRing.isNullOrBlank()) {
            val resolvedRing = rootProject.file(localKeyRing).absolutePath
            val extra = extensions.extraProperties
            extra.set("signing.keyId", localKeyId)
            extra.set("signing.password", localPassword)
            extra.set("signing.secretKeyRingFile", resolvedRing)
        }
    }

    extensions.configure<SigningExtension> {
        if (!inMemoryKey.isNullOrBlank() && !inMemoryPassword.isNullOrBlank()) {
            useInMemoryPgpKeys(inMemoryKeyId, inMemoryKey, inMemoryPassword)
        }

        isRequired = readCriolloBooleanProperty("signing.required", default = false)

        this@configurePublicationSigning.extensions.configure<PublishingExtension> {
            sign(publications)
        }
    }

    tasks.withType<AbstractPublishToMaven>().configureEach {
        mustRunAfter(tasks.withType<Sign>())
    }
}
