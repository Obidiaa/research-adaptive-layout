package com.obidia.risetadaptiflayar.adaptive

import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import kotlin.test.Test
import kotlin.test.assertEquals

class SonoraWindowSizeTest {

    private fun sizeFor(widthDp: Float, hinge: Boolean = false, tabletop: Boolean = false): SonoraWindowSize =
        WindowSizeClass.BREAKPOINTS_V2.computeWindowSizeClass(widthDp = widthDp, heightDp = 960f)
            .toSonoraWindowSize(hinge, tabletop)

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
    fun separatingHingeOnExpandedWidthIsBookPosture() {
        assertEquals(SonoraWindowSize.UnfoldBookPosture, sizeFor(840f, hinge = true))
    }

    @Test
    fun tabletopPostureIsTablePosture() {
        assertEquals(SonoraWindowSize.UnfoldTablePosture, sizeFor(840f, tabletop = true))
    }

    @Test
    fun hingeBelowExpandedWidthIsIgnored() {
        assertEquals(SonoraWindowSize.Medium, sizeFor(720f, hinge = true))
    }

    @Test
    fun halfOpenedVerticalFoldIsBookHinge() {
        val p = PlatformFoldPosture.from(isHalfOpened = true, foldWidth = 40.0, foldHeight = 900.0)
        assertEquals(PlatformFoldPosture(hasSeparatingVerticalHinge = true, isTabletop = false), p)
        assertEquals(SonoraWindowSize.UnfoldBookPosture, sizeFor(840f, p.hasSeparatingVerticalHinge, p.isTabletop))
    }

    @Test
    fun halfOpenedHorizontalFoldIsTabletop() {
        val p = PlatformFoldPosture.from(isHalfOpened = true, foldWidth = 900.0, foldHeight = 40.0)
        assertEquals(PlatformFoldPosture(hasSeparatingVerticalHinge = false, isTabletop = true), p)
        assertEquals(SonoraWindowSize.UnfoldTablePosture, sizeFor(840f, p.hasSeparatingVerticalHinge, p.isTabletop))
    }

    @Test
    fun flatOrMissingFoldIsNotSeparating() {
        assertEquals(PlatformFoldPosture.Flat, PlatformFoldPosture.from(false, 40.0, 900.0))
        assertEquals(PlatformFoldPosture.Flat, PlatformFoldPosture.from(true, 0.0, 0.0))
    }
}
