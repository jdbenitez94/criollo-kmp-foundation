package dev.jdbenitez94.criollo.annotations

/**
 * Marks declarations that cross module boundaries inside Criollo but are **not** stable
 * end-user API.
 *
 * These surfaces may change or be removed without notice. Callers outside the intended
 * Criollo modules must opt in with `@OptIn(InternalCriolloApi::class)`.
 *
 * Konsist public-API KDoc rules exempt declarations annotated with this marker.
 */
@RequiresOptIn(
    level = RequiresOptIn.Level.ERROR,
    message = "This is an internal Criollo API that may change without notice. " +
        "If you need to use it, annotate the call site with @OptIn(InternalCriolloApi::class).",
)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.TYPEALIAS,
)
@Retention(AnnotationRetention.BINARY)
public annotation class InternalCriolloApi
