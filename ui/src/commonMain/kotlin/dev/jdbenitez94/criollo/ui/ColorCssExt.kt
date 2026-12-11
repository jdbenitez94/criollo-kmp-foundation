package dev.jdbenitez94.criollo.ui

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

private const val CHANNEL_MAX = 255f
private const val HEX_RADIX = 16
private const val HEX_PAD_LENGTH = 2
private const val HEX_PAD_CHAR = '0'

/**
 * Formats this [Color] as an uppercase CSS hexadecimal string (`#RRGGBB` or `#RRGGBBAA`).
 *
 * Each channel is clamped to `0f..1f`, scaled to `0..255`, rounded with [roundToInt], and
 * formatted as two zero-padded uppercase hexadecimal digits.
 *
 * Returns `"#000000"` (or `"#00000000"` when [includeAlpha] is `true`) for [Color.Unspecified].
 *
 * Examples:
 * - `Color.Black.toCssHex()` -> `"#000000"`
 * - `Color.White.toCssHex(includeAlpha = true)` -> `"#FFFFFFFF"`
 * - `Color(0.5f, 0f, 1f, 0.5f).toCssHex(includeAlpha = true)` -> `"#8000FF80"`
 */
public fun Color.toCssHex(includeAlpha: Boolean = false): String {
    if (this == Color.Unspecified) {
        return if (includeAlpha) "#00000000" else "#000000"
    }
    val r = red.toHexByte()
    val g = green.toHexByte()
    val b = blue.toHexByte()
    return if (includeAlpha) {
        "#$r$g$b${alpha.toHexByte()}"
    } else {
        "#$r$g$b"
    }
}

/**
 * Formats this [Color] as an 8-character uppercase ARGB hexadecimal string (`AARRGGBB`)
 * without a leading `#`.
 *
 * Returns `"00000000"` for [Color.Unspecified].
 *
 * Examples:
 * - `Color.Black.toArgbHex()` -> `"FF000000"`
 * - `Color(0.5f, 0f, 1f, 0.5f).toArgbHex()` -> `"808000FF"`
 */
public fun Color.toArgbHex(): String {
    if (this == Color.Unspecified) {
        return "00000000"
    }
    return "${alpha.toHexByte()}${red.toHexByte()}${green.toHexByte()}${blue.toHexByte()}"
}

/**
 * Formats this [Color] as a CSS `rgba(r, g, b, a)` string.
 *
 * `r`, `g`, and `b` are integer values in `0..255`, and `a` is the clamped alpha float in
 * `0.0..1.0`. Always emits `rgba(...)` consistently even when `alpha == 1f`.
 *
 * Returns `"rgba(0, 0, 0, 0.0)"` for [Color.Unspecified].
 *
 * Examples:
 * - `Color.Black.toCssRgba()` -> `"rgba(0, 0, 0, 1.0)"`
 * - `Color(1f, 0f, 0f, 0.5f).toCssRgba()` -> `"rgba(255, 0, 0, 0.501961)"`
 */
public fun Color.toCssRgba(): String {
    if (this == Color.Unspecified) {
        return "rgba(0, 0, 0, 0.0)"
    }
    val r = red.toChannelInt()
    val g = green.toChannelInt()
    val b = blue.toChannelInt()
    return "rgba($r, $g, $b, ${alpha.toCssAlphaComponent()})"
}

private fun Float.toChannelInt(): Int = (coerceIn(0f, 1f) * CHANNEL_MAX).roundToInt()

private fun Float.toHexByte(): String = toChannelInt().toString(HEX_RADIX).uppercase().padStart(HEX_PAD_LENGTH, HEX_PAD_CHAR)

/**
 * Formats an alpha float for CSS using the 8-bit channel so JVM/JS/Wasm agree
 * (Kotlin/JS `Float.toString(1f)` omits `.0`).
 */
private fun Float.toCssAlphaComponent(): String {
    val channel = toChannelInt()
    return when (channel) {
        0 -> "0.0"

        255 -> "1.0"

        else -> {
            val micros = (channel * 1_000_000L + 127L) / 255L
            "0." + micros.toString().padStart(6, '0')
        }
    }
}
