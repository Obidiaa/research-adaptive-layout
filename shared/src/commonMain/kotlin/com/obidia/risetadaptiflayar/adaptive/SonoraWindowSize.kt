package com.obidia.risetadaptiflayar.adaptive

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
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
 * - [UnfoldBookPosture]  : ≥ 840 dp with a separating vertical hinge
 *                          (frame "Foldable phone · unfolded · 840×960 dp", Android & iOS 27.1+)
 * - [UnfoldTablePosture] : half-open with a horizontal fold (tabletop)
 *                          (frame "Foldable phone · tabletop posture · 840×960 dp", Android & iOS 27.1+)
 */
enum class SonoraWindowSize {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge,
    UnfoldBookPosture,
    UnfoldTablePosture,
}

fun WindowSizeClass.toSonoraWindowSize(
    hasSeparatingVerticalHinge: Boolean,
    isTabletop: Boolean = false,
): SonoraWindowSize = when {
    isTabletop -> SonoraWindowSize.UnfoldTablePosture
    hasSeparatingVerticalHinge && isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND) ->
        SonoraWindowSize.UnfoldBookPosture
    isWidthAtLeastBreakpoint(WIDTH_DP_EXTRA_LARGE_LOWER_BOUND) -> SonoraWindowSize.ExtraLarge
    isWidthAtLeastBreakpoint(WIDTH_DP_LARGE_LOWER_BOUND) -> SonoraWindowSize.Large
    isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND) -> SonoraWindowSize.Expanded
    isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND) -> SonoraWindowSize.Medium
    else -> SonoraWindowSize.Compact
}

/**
 * Fold state reported by the platform host when Compose's own `windowPosture` is not populated
 * (iOS: Compose Multiplatform leaves `hingeList` empty and `isTabletop` false, so the iOS app reads
 * `UIHingeInteraction` + the `.division` reserved region itself and provides this).
 */
data class PlatformFoldPosture(
    val hasSeparatingVerticalHinge: Boolean,
    val isTabletop: Boolean,
) {
    companion object {
        val Flat = PlatformFoldPosture(hasSeparatingVerticalHinge = false, isTabletop = false)

        /**
         * Maps a hinge reading to a posture, with the same meaning as androidx.window:
         * only a half-opened fold separates the panes. A fold taller than wide is vertical
         * (book posture), one wider than tall is horizontal (tabletop posture).
         */
        fun from(isHalfOpened: Boolean, foldWidth: Double, foldHeight: Double): PlatformFoldPosture = when {
            !isHalfOpened || foldWidth <= 0.0 || foldHeight <= 0.0 -> Flat
            foldHeight > foldWidth -> PlatformFoldPosture(hasSeparatingVerticalHinge = true, isTabletop = false)
            else -> PlatformFoldPosture(hasSeparatingVerticalHinge = false, isTabletop = true)
        }
    }
}

/** `null` = use androidx.window's `windowPosture` (Android); non-null = host-provided (iOS). */
val LocalPlatformFoldPosture = staticCompositionLocalOf<PlatformFoldPosture?> { null }

/**
 * Reads the current window and maps it to a [SonoraWindowSize].
 * Hinges come from androidx.window on Android and from [LocalPlatformFoldPosture] on iOS 27.1+;
 * other platforms never yield [SonoraWindowSize.UnfoldBookPosture] or [SonoraWindowSize.UnfoldTablePosture].
 *
 * Call this once at the screen / navigation level and pass the result down as an explicit
 * `windowSize: SonoraWindowSize` parameter, so layout composables stay stateless and previewable.
 */
@Composable
fun currentSonoraWindowSize(): SonoraWindowSize {
    val info = currentWindowAdaptiveInfoV2()
    val platformPosture = LocalPlatformFoldPosture.current
    val hasSeparatingVerticalHinge = platformPosture?.hasSeparatingVerticalHinge
        ?: info.windowPosture.hingeList.any { it.isVertical && it.isSeparating }
    val isTabletop = platformPosture?.isTabletop ?: info.windowPosture.isTabletop
    return info.windowSizeClass.toSonoraWindowSize(
        hasSeparatingVerticalHinge = hasSeparatingVerticalHinge,
        isTabletop = isTabletop,
    )
}
