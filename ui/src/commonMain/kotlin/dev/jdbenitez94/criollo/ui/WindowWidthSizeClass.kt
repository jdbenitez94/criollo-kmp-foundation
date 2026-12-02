package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

private const val COMPACT_MAX_WIDTH_DP = 600
private const val MEDIUM_MAX_WIDTH_DP = 840

/**
 * Responsive horizontal window size breakpoints aligned with Material 3 window size classes.
 */
public enum class WindowWidthSizeClass {
    Compact,
    Medium,
    Expanded,
}

/**
 * Provides the current [WindowWidthSizeClass] to the composition tree.
 */
public val LocalWindowWidthSizeClass: ProvidableCompositionLocal<WindowWidthSizeClass> =
    staticCompositionLocalOf { WindowWidthSizeClass.Compact }

/**
 * Maps a width in dp to its [WindowWidthSizeClass] (`< 600` Compact, `< 840` Medium, else Expanded).
 */
public fun windowWidthSizeClassFromWidth(widthDp: Int): WindowWidthSizeClass = when {
    widthDp < COMPACT_MAX_WIDTH_DP -> WindowWidthSizeClass.Compact
    widthDp < MEDIUM_MAX_WIDTH_DP -> WindowWidthSizeClass.Medium
    else -> WindowWidthSizeClass.Expanded
}

/**
 * Measures available width via [BoxWithConstraints] and provides [LocalWindowWidthSizeClass].
 */
@NonRestartableComposable
@Composable
public fun WindowSizeClassProvider(content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthClass = windowWidthSizeClassFromWidth(maxWidth.value.toInt())
        CompositionLocalProvider(LocalWindowWidthSizeClass provides widthClass) {
            content()
        }
    }
}
