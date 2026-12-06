package dev.jdbenitez94.criollo.conventions

import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty

/** DSL extension (`criolloTesting`) for [TestingConventionsPlugin]. */
public  interface TestingConventionsExtension {
    /**
     * JUnit 5 tags excluded from default unit test tasks unless overridden via `-PincludeTags`.
     * Defaults to `["robolectric"]`.
     */
    public  val excludeTagsFromDefault: SetProperty<String>

    /**
     * When true, registers sequential `*Robolectric` tasks for Android/KMP host unit test tasks
     * (`test*UnitTest`, `testAndroidHostTest`). Defaults to `true`.
     */
    public  val registerRobolectricTasks: Property<Boolean>

    /**
     * When true, registers an `integrationTest` task on JVM/KMP projects that have a `test` or
     * `jvmTest` task. Defaults to `true`.
     */
    public  val registerIntegrationTestTask: Property<Boolean>
}
