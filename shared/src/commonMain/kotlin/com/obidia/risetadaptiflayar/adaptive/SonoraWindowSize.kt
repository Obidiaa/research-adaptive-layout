package com.obidia.risetadaptiflayar.adaptive

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND

/**
 * Window sizes matching the frames in `sonora-music-app.pen`.
 *
 * - [Compact]          : < 600 dp       (frame "Compact · 390 dp")
 * - [Medium]           : 600–839 dp     (frame "Medium · 720×960")
 * - [Expanded]         : 840–1199 dp    (frame "Expanded · 1024×960")
 * - [Large]            : 1200–1599 dp   (frame "Large · 1366×960")
 * - [ExtraLarge]       : ≥ 1600 dp      (frame "Extra large · 1680×1000")
 * - [FoldableUnfolded] : ≥ 840 dp with a separating vertical hinge
 *                        (frame "Foldable phone · unfolded · 840×960 dp", Android only)
 */
enum class SonoraWindowSize {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge,
    FoldableUnfolded,
}

fun WindowSizeClass.toSonoraWindowSize(hasSeparatingVerticalHinge: Boolean): SonoraWindowSize = when {
    hasSeparatingVerticalHinge && isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND) ->
        SonoraWindowSize.FoldableUnfolded
    isWidthAtLeastBreakpoint(WIDTH_DP_EXTRA_LARGE_LOWER_BOUND) -> SonoraWindowSize.ExtraLarge
    isWidthAtLeastBreakpoint(WIDTH_DP_LARGE_LOWER_BOUND) -> SonoraWindowSize.Large
    isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND) -> SonoraWindowSize.Expanded
    isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND) -> SonoraWindowSize.Medium
    else -> SonoraWindowSize.Compact
}

/**
 * Reads the current window and maps it to a [SonoraWindowSize].
 * Hinges are only reported on Android (via androidx.window); other platforms never yield [SonoraWindowSize.FoldableUnfolded].
 *
 * Call this once at the screen / navigation level and pass the result down as an explicit
 * `windowSize: SonoraWindowSize` parameter, so layout composables stay stateless and previewable.
 */
@Composable
fun currentSonoraWindowSize(): SonoraWindowSize {
    val info = currentWindowAdaptiveInfoV2()
    val hasSeparatingVerticalHinge = info.windowPosture.hingeList.any { it.isVertical && it.isSeparating }
    return info.windowSizeClass.toSonoraWindowSize(hasSeparatingVerticalHinge)
}
