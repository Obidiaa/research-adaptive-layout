package com.obidia.risetadaptiflayar.adaptive

import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import kotlin.test.Test
import kotlin.test.assertEquals

class SonoraWindowSizeTest {

    private fun sizeFor(widthDp: Float, hinge: Boolean = false): SonoraWindowSize =
        WindowSizeClass.BREAKPOINTS_V2.computeWindowSizeClass(widthDp = widthDp, heightDp = 960f)
            .toSonoraWindowSize(hinge)

    @Test
    fun widthBreakpointsMatchPencilFrames() {
        val expected = mapOf(
            390f to SonoraWindowSize.Compact,
            599f to SonoraWindowSize.Compact,
            600f to SonoraWindowSize.Medium,
            720f to SonoraWindowSize.Medium,
            839f to SonoraWindowSize.Medium,
            840f to SonoraWindowSize.Expanded,
            1024f to SonoraWindowSize.Expanded,
            1199f to SonoraWindowSize.Expanded,
            1200f to SonoraWindowSize.Large,
            1366f to SonoraWindowSize.Large,
            1599f to SonoraWindowSize.Large,
            1600f to SonoraWindowSize.ExtraLarge,
            1680f to SonoraWindowSize.ExtraLarge,
        )
        expected.forEach { (width, size) -> assertEquals(size, sizeFor(width), "width=$width") }
    }

    @Test
    fun separatingHingeOnExpandedWidthIsFoldable() {
        assertEquals(SonoraWindowSize.FoldableUnfolded, sizeFor(840f, hinge = true))
    }

    @Test
    fun hingeBelowExpandedWidthIsIgnored() {
        assertEquals(SonoraWindowSize.Medium, sizeFor(720f, hinge = true))
    }
}
