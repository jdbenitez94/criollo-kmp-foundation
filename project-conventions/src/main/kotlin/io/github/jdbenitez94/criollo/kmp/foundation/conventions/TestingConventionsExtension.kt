package io.github.jdbenitez94.criollo.kmp.foundation.conventions

import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty

/** DSL extension (`criolloTesting`) for [TestingConventionsPlugin]. */
public abstract class TestingConventionsExtension {
    /**
     * JUnit 5 tags excluded from default unit test tasks unless overridden via `-PincludeTags`.
     * Defaults to `["robolectric"]`.
     */
    public abstract val excludeTagsFromDefault: SetProperty<String>

    /**
     * When true, registers sequential `*Robolectric` tasks for Android/KMP host unit test tasks
     * (`test*UnitTest`, `testAndroidHostTest`). Defaults to `true`.
     */
    public abstract val registerRobolectricTasks: Property<Boolean>

    /**
     * When true, registers an `integrationTest` task on JVM/KMP projects that have a `test` or
     * `jvmTest` task. Defaults to `true`.
     */
    public abstract val registerIntegrationTestTask: Property<Boolean>
}
