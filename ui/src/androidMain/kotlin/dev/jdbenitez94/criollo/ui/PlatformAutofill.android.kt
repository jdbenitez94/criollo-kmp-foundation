package dev.jdbenitez94.criollo.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics

public actual fun Modifier.authFieldAutofill(type: AuthFieldAutofill): Modifier = when (type) {
    AuthFieldAutofill.Email -> semantics { contentType = ContentType.EmailAddress }
    AuthFieldAutofill.Password -> semantics { contentType = ContentType.Password }
    AuthFieldAutofill.None -> this
}
