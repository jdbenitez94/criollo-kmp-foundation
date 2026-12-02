package dev.jdbenitez94.criollo.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class WindowWidthSizeClassCommonTest {
    @Test
    fun `windowWidthSizeClassFromWidth maps breakpoints accurately`() {
        assertEquals(WindowWidthSizeClass.Compact, windowWidthSizeClassFromWidth(0))
        assertEquals(WindowWidthSizeClass.Compact, windowWidthSizeClassFromWidth(599))
        assertEquals(WindowWidthSizeClass.Medium, windowWidthSizeClassFromWidth(600))
        assertEquals(WindowWidthSizeClass.Medium, windowWidthSizeClassFromWidth(839))
        assertEquals(WindowWidthSizeClass.Expanded, windowWidthSizeClassFromWidth(840))
        assertEquals(WindowWidthSizeClass.Expanded, windowWidthSizeClassFromWidth(1200))
    }
}
