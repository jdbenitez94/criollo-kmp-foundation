package dev.jdbenitez94.criollo.ui

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorCssExtCommonTest {
    @Test
    fun `when to css hex formats black white and intermediate channels then passes`() {
        assertEquals("#000000", Color.Black.toCssHex())
        assertEquals("#FFFFFF", Color.White.toCssHex())
        assertEquals("#804020", Color(0x80 / 255f, 0x40 / 255f, 0x20 / 255f).toCssHex())
    }

    @Test
    fun `when to css hex respects include alpha and boundary values then passes`() {
        assertEquals("#00000000", Color(0f, 0f, 0f, 0f).toCssHex(includeAlpha = true))
        assertEquals("#FF000080", Color(1f, 0f, 0f, 0.5f).toCssHex(includeAlpha = true))
        assertEquals("#FFFFFFFF", Color.White.toCssHex(includeAlpha = true))
        assertEquals("#000000", Color.Unspecified.toCssHex(includeAlpha = false))
        assertEquals("#00000000", Color.Unspecified.toCssHex(includeAlpha = true))
    }

    @Test
    fun `when to argb hex formats aarrggbb and unspecified then passes`() {
        assertEquals("FF000000", Color.Black.toArgbHex())
        assertEquals("808000FF", Color(0.5f, 0f, 1f, 0.5f).toArgbHex())
        assertEquals("00000000", Color.Unspecified.toArgbHex())
    }

    @Test
    fun `when calling toCssRgba then formats opaque transparent half alpha and Unspecified`() {
        assertEquals("rgba(0, 0, 0, 1.0)", Color.Black.toCssRgba())
        assertEquals("rgba(255, 255, 255, 0.0)", Color(1f, 1f, 1f, 0f).toCssRgba())
        assertEquals("rgba(255, 0, 0, 0.5019608)", Color(1f, 0f, 0f, 0.5f).toCssRgba())
        assertEquals("rgba(0, 0, 0, 0.0)", Color.Unspecified.toCssRgba())
    }
}
