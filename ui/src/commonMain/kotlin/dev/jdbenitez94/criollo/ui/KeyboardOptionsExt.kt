package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.text.KeyboardOptions

/**
 * Enables native text input handling on supported platforms (specifically iOS).
 */
public expect fun KeyboardOptions.withNativeTextInput(): KeyboardOptions
