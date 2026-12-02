package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon

/**
 * Shared [SelectionContainer] for a screen region with an I-beam hover cursor on pointer devices.
 *
 * Prefer one scope per static block instead of nesting a container per text element.
 */
@NonRestartableComposable
@Composable
public fun SelectableTextScope(content: @Composable () -> Unit) {
    SelectionContainer(
        modifier = Modifier.pointerHoverIcon(
            icon = PointerIcon.Text,
            overrideDescendants = true,
        ),
        content = content,
    )
}
