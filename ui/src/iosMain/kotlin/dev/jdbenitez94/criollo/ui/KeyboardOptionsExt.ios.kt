package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.input.PlatformImeOptions

@OptIn(ExperimentalComposeUiApi::class)
public actual fun KeyboardOptions.withNativeTextInput(): KeyboardOptions = copy(
    platformImeOptions = PlatformImeOptions {
        usingNativeTextInput(true)
    },
)
