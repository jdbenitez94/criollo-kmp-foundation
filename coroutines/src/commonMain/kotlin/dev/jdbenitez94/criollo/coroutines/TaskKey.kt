package dev.jdbenitez94.criollo.coroutines

/**
 * Stable identifier for a managed coroutine task within a [TaskScope].
 *
 * Prefer defining domain keys in the app layer (for example a sealed hierarchy with `TaskKey.of(...)`)
 * instead of scattering raw strings at call sites.
 */
public class TaskKey private constructor(
    /** Canonical string identity for this key. */
    public val value: String,
) {
    init {
        require(value.isNotBlank()) { "TaskKey must not be blank" }
    }

    public override fun equals(other: Any?): Boolean = other is TaskKey && value == other.value

    public override fun hashCode(): Int = value.hashCode()

    public override fun toString(): String = value

    /** Factory for [TaskKey] instances. */
    public companion object {
        /** Creates a [TaskKey] from a non-blank [value]. */
        public fun of(value: String): TaskKey = TaskKey(value)
    }
}
