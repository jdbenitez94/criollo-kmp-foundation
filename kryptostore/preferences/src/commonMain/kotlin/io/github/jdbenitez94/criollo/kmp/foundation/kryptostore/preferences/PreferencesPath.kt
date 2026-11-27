package io.github.jdbenitez94.criollo.kmp.foundation.kryptostore.preferences

import okio.Path

/** AndroidX Preferences DataStore requires the `.preferences_pb` file extension (REQ-STO-07). */
public const val PREFERENCES_PB_EXTENSION: String = "preferences_pb"

/**
 * Validates that this [Path] ends with `.preferences_pb`, throwing [IllegalArgumentException] otherwise.
 */
public fun Path.requirePreferencesPbExtension(): Path {
    val name = this.name
    require(name.endsWith(".$PREFERENCES_PB_EXTENSION")) {
        "Preferences DataStore path must end with '.$PREFERENCES_PB_EXTENSION' (got '$name')."
    }
    return this
}
