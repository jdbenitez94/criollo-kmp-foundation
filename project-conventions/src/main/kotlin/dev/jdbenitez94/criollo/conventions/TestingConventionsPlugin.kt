package dev.jdbenitez94.criollo.conventions

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.junitplatform.JUnitPlatformOptions

/**
 * Configures JUnit 5 `@Tag` filtering on [Test] tasks and registers dedicated suite tasks
 * (`*Robolectric`, `integrationTest`).
 *
 * - Default unit test tasks exclude `criolloTesting.excludeTagsFromDefault` (default: `["robolectric"]`).
 * - `-PincludeTags=a,b` overrides matching exclusions and passes `includeTags` to JUnit Platform.
 * - `-PexcludeTags=c,d` appends extra exclusions.
 */
public class TestingConventionsPlugin : Plugin<Project> {
    public override fun apply(target: Project) {
        val extension = target.extensions.create(
            "criolloTesting",
            TestingConventionsExtension::class.java,
        )
        extension.excludeTagsFromDefault.set(setOf(ROBOLECTRIC_TAG))
        extension.registerRobolectricTasks.convention(true)
        extension.registerIntegrationTestTask.convention(true)

        target.afterEvaluate {
            val defaultExcludes = extension.excludeTagsFromDefault.get()
            val cliIncludeTags = parseTagList(target.providers.gradleProperty("includeTags").orNull)
            val cliExcludeTags = parseTagList(target.providers.gradleProperty("excludeTags").orNull)
            val effectiveExcludes = (defaultExcludes - cliIncludeTags) + cliExcludeTags

            target.tasks.withType(Test::class.java).configureEach { testTask ->
                if (isDedicatedSuiteTask(testTask.name)) return@configureEach
                testTask.useJUnitPlatform { options ->
                    applyTagFilters(options, cliIncludeTags, effectiveExcludes)
                }
            }

            if (extension.registerRobolectricTasks.get()) {
                registerRobolectricTasks(target)
            }
            if (extension.registerIntegrationTestTask.get()) {
                registerIntegrationTestTask(target)
            }
        }
    }

    private fun registerRobolectricTasks(target: Project) {
        val baseTaskNames = target.tasks.names.filter(::isRobolectricBaseTaskName)
        for (baseName in baseTaskNames) {
            val roboTaskName = "${baseName}Robolectric"
            if (target.tasks.names.contains(roboTaskName)) continue

            val baseTaskProvider = target.tasks.named(baseName, Test::class.java)
            target.tasks.register(roboTaskName, Test::class.java) { task ->
                task.description = "Runs Robolectric unit tests ($baseName)."
                task.group = VERIFICATION_GROUP
                task.testClassesDirs = target.objects.fileCollection().from(baseTaskProvider.map { it.testClassesDirs })
                task.classpath = target.objects.fileCollection().from(baseTaskProvider.map { it.classpath })
                task.useJUnitPlatform { options ->
                    options.includeTags(ROBOLECTRIC_TAG)
                }
                task.maxParallelForks = 1
                task.systemProperty("junit.jupiter.execution.parallel.enabled", "false")
                task.systemProperty("junit.jupiter.execution.parallel.mode.default", "same_thread")
                task.systemProperty("junit.jupiter.execution.parallel.mode.classes.default", "same_thread")
            }
        }
    }

    private fun registerIntegrationTestTask(target: Project) {
        if (target.tasks.names.contains(INTEGRATION_TEST_TASK)) return
        val baseName = listOf("test", "jvmTest").firstOrNull { target.tasks.names.contains(it) } ?: return
        val baseTaskProvider = target.tasks.named(baseName, Test::class.java)
        target.tasks.register(INTEGRATION_TEST_TASK, Test::class.java) { task ->
            task.description = "Runs integration tests tagged with @Tag(\"$INTEGRATION_TAG\")."
            task.group = VERIFICATION_GROUP
            task.testClassesDirs = target.objects.fileCollection().from(baseTaskProvider.map { it.testClassesDirs })
            task.classpath = target.objects.fileCollection().from(baseTaskProvider.map { it.classpath })
            task.useJUnitPlatform { options ->
                options.includeTags(INTEGRATION_TAG)
            }
        }
    }

    @Suppress("SpreadOperator")
    private fun applyTagFilters(
        options: JUnitPlatformOptions,
        includeTags: Set<String>,
        excludeTags: Set<String>,
    ) {
        if (includeTags.isNotEmpty()) {
            options.includeTags(*includeTags.toTypedArray())
        }
        if (excludeTags.isNotEmpty()) {
            options.excludeTags(*excludeTags.toTypedArray())
        }
    }

    private fun isDedicatedSuiteTask(taskName: String): Boolean = taskName.endsWith("Robolectric") || taskName == INTEGRATION_TEST_TASK

    private fun isRobolectricBaseTaskName(taskName: String): Boolean = !taskName.endsWith("Robolectric") &&
        (ANDROID_UNIT_TEST_REGEX.matches(taskName) || taskName == "testAndroidHostTest")

    private fun parseTagList(raw: String?): Set<String> = raw
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.toSet()
        .orEmpty()

    private companion object {
        const val ROBOLECTRIC_TAG = "robolectric"
        const val INTEGRATION_TAG = "integration"
        const val INTEGRATION_TEST_TASK = "integrationTest"
        const val VERIFICATION_GROUP = "verification"
        val ANDROID_UNIT_TEST_REGEX = Regex("test.*UnitTest")
    }
}
