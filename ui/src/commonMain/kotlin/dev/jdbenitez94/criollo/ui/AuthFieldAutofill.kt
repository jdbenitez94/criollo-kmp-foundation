package dev.jdbenitez94.criollo.ui

import androidx.compose.ui.Modifier

/**
 * Semantic autofill hint for authentication text fields.
 */
public enum class AuthFieldAutofill {
    Email,
    Password,
    None,
}

/**
 * Attaches platform autofill semantics for [type] on supported platforms (Android).
 */
public expect fun Modifier.authFieldAutofill(type: AuthFieldAutofill): Modifier
