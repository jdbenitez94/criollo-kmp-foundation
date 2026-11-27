package io.github.jdbenitez94.criollo.kmp.foundation.conventions

import org.gradle.api.internal.project.ProjectInternal
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.junitplatform.JUnitPlatformOptions
import org.gradle.testfixtures.ProjectBuilder
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test as JUnitTest

class TestingConventionsPluginTest {
    @JUnitTest
    fun excludesRobolectricByDefaultAndRegistersIntegrationTest() {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply(TestingConventionsPlugin::class.java)
        (project as ProjectInternal).evaluate()

        val testTask = project.tasks.named("test", Test::class.java).get()
        val options = testTask.options as JUnitPlatformOptions
        assertEquals(setOf("robolectric"), options.excludeTags)
        assertTrue(options.includeTags.isEmpty())

        val integrationTask = project.tasks.named("integrationTest", Test::class.java).get()
        val integrationOptions = integrationTask.options as JUnitPlatformOptions
        assertEquals(setOf("integration"), integrationOptions.includeTags)
    }

    @JUnitTest
    fun registersSequentialRobolectricTaskForAndroidStyleUnitTest() {
        val project = ProjectBuilder.builder().build()
        project.tasks.register("testDebugUnitTest", Test::class.java)
        project.plugins.apply(TestingConventionsPlugin::class.java)
        (project as ProjectInternal).evaluate()

        val baseTask = project.tasks.named("testDebugUnitTest", Test::class.java).get()
        assertEquals(setOf("robolectric"), (baseTask.options as JUnitPlatformOptions).excludeTags)

        val roboTask = project.tasks.named("testDebugUnitTestRobolectric", Test::class.java).get()
        val roboOptions = roboTask.options as JUnitPlatformOptions
        assertEquals(setOf("robolectric"), roboOptions.includeTags)
        assertEquals(1, roboTask.maxParallelForks)
        assertEquals("false", roboTask.systemProperties["junit.jupiter.execution.parallel.enabled"])
        assertEquals("same_thread", roboTask.systemProperties["junit.jupiter.execution.parallel.mode.default"])
        assertEquals("same_thread", roboTask.systemProperties["junit.jupiter.execution.parallel.mode.classes.default"])
    }

    @JUnitTest
    fun dslCustomizesExcludedTagsAndDisablesDedicatedTasks() {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply("java")
        project.plugins.apply(TestingConventionsPlugin::class.java)
        project.extensions.configure(TestingConventionsExtension::class.java) { ext ->
            ext.excludeTagsFromDefault.add("integration")
            ext.registerIntegrationTestTask.set(false)
            ext.registerRobolectricTasks.set(false)
        }
        (project as ProjectInternal).evaluate()

        val testTask = project.tasks.named("test", Test::class.java).get()
        val options = testTask.options as JUnitPlatformOptions
        assertEquals(setOf("robolectric", "integration"), options.excludeTags)
        assertFalse(project.tasks.names.contains("integrationTest"))
    }

    @JUnitTest
    fun extensionIsRegisteredAsCriolloTesting() {
        val project = ProjectBuilder.builder().build()
        project.plugins.apply(TestingConventionsPlugin::class.java)
        assertNotNull(project.extensions.findByName("criolloTesting"))
    }
}
