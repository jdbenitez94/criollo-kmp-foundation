package io.github.jdbenitez94.criollo.kmp.foundation.conventions

import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property

public abstract class ProjectConventionsExtension {
    /** Directory that receives `.editorconfig` and Detekt YAML under `config/detekt/` (project dir by default). */
    public abstract val targetRoot: DirectoryProperty

    /** Write/check `.editorconfig`. */
    public abstract val includeEditorConfig: Property<Boolean>

    /** Write/check `config/detekt/detekt.yml` (Detekt 1). */
    public abstract val includeDetektV1: Property<Boolean>

    /** Write/check `config/detekt/detekt-v2.yml` (Detekt 2). */
    public abstract val includeDetektV2: Property<Boolean>

    /**
     * When true, `check` depends on `checkCriolloProjectConventions`.
     * Default false so applying the plugin does not fail builds before the first sync.
     */
    public abstract val attachCheckToLifecycle: Property<Boolean>
}
