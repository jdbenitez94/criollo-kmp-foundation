@file:OptIn(InternalComposeTracingApi::class)

package dev.jdbenitez94.criollo.ui

import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi

/**
 * Forces Compose `ComposerKt.isTraceInProgress()` to return true so Kover can
 * see the true branch of restart-group tracing IR.
 */
internal class AlwaysOnCompositionTracer : CompositionTracer {
    override fun isTraceInProgress(): Boolean = true
    override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) = Unit
    override fun traceEventEnd() = Unit
}

internal fun installCompositionTracer(tracer: CompositionTracer?) {
    val setter = Class.forName("androidx.compose.runtime.ComposerKt")
        .getDeclaredMethod("access\$setCompositionTracer\$p", CompositionTracer::class.java)
    setter.isAccessible = true
    setter.invoke(null, tracer)
}
