package dev.jdbenitez94.criollo.ui

import androidx.compose.ui.graphics.Color
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo

class ColorCssExtTest {
    @Test
    fun `when jvm smoke check for color css and argb formatting then passes`() {
        expectThat(Color.Black.toCssHex()).isEqualTo("#000000")
        expectThat(Color.White.toCssHex(includeAlpha = true)).isEqualTo("#FFFFFFFF")
        expectThat(Color.White.toArgbHex()).isEqualTo("FFFFFFFF")
        expectThat(Color(1f, 0f, 0f, 0.5f).toCssRgba()).isEqualTo("rgba(255, 0, 0, 0.5019608)")
    }
}
