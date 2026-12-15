package com.obidia.risetadaptiflayar.player

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import androidx.compose.ui.unit.dp
import com.obidia.risetadaptiflayar.home.component.player.MiniPlayerVariant
import com.obidia.risetadaptiflayar.home.component.player.NowPlayingPanelVariant
import com.obidia.risetadaptiflayar.home.component.player.SamplePlayerState
import com.obidia.risetadaptiflayar.home.component.player.formatDuration
import com.obidia.risetadaptiflayar.home.component.player.miniPlayerVariant
import com.obidia.risetadaptiflayar.home.component.player.nowPlayingPanelVariant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlayerVariantTest {

    @Test
    fun miniPlayerFollowsPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to MiniPlayerVariant.Compact,
            SonoraWindowSize.Medium to MiniPlayerVariant.Medium,
            SonoraWindowSize.UnfoldBookPosture to MiniPlayerVariant.Foldable,
            SonoraWindowSize.UnfoldTablePosture to null,
            SonoraWindowSize.Expanded to null,
            SonoraWindowSize.Large to null,
            SonoraWindowSize.ExtraLarge to null,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, variant) -> assertEquals(variant, size.miniPlayerVariant(), "for $size") }
    }

    @Test
    fun onlyMediumMiniPlayerHasSkipButtons() {
        MiniPlayerVariant.entries.forEach {
            assertEquals(it == MiniPlayerVariant.Medium, it.showSkip, "for $it")
        }
    }

    @Test
    fun panelFollowsPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to null,
            SonoraWindowSize.Medium to null,
            SonoraWindowSize.Expanded to NowPlayingPanelVariant.Expanded,
            SonoraWindowSize.Large to NowPlayingPanelVariant.Large,
            SonoraWindowSize.ExtraLarge to NowPlayingPanelVariant.ExtraLarge,
            SonoraWindowSize.UnfoldBookPosture to NowPlayingPanelVariant.Foldable,
            SonoraWindowSize.UnfoldTablePosture to NowPlayingPanelVariant.Foldable,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, variant) -> assertEquals(variant, size.nowPlayingPanelVariant(), "for $size") }
    }

    @Test
    fun panelWidthsAndQueueLengthsMatchDesign() {
        assertEquals(288.dp, NowPlayingPanelVariant.Expanded.width)
        assertEquals(330.dp, NowPlayingPanelVariant.Large.width)
        assertEquals(360.dp, NowPlayingPanelVariant.ExtraLarge.width)
        assertEquals(412.dp, NowPlayingPanelVariant.Foldable.width)
        NowPlayingPanelVariant.entries.forEach {
            val expected = when (it) {
                NowPlayingPanelVariant.Expanded -> 3
                else -> 4
            }
            assertEquals(expected, it.queueCount, "for $it")
        }
    }

    @Test
    fun everyWindowShowsAPlayer_onlyFoldableShowsBoth() {
        SonoraWindowSize.entries.forEach { size ->
            val mini = size.miniPlayerVariant() != null
            val panel = size.nowPlayingPanelVariant() != null
            if (size == SonoraWindowSize.UnfoldBookPosture) {
                assertTrue(mini && panel, "for $size")
            } else {
                assertTrue(mini xor panel, "for $size")
            }
        }
    }
}

class PlayerUiStateTest {

    private val state = SamplePlayerState

    @Test
    fun progressIsElapsedOverDuration() {
        assertEquals(86f / 222f, state.progress)
        assertEquals(0f, state.copy(elapsedSeconds = 0).progress)
        assertEquals(1f, state.copy(elapsedSeconds = 999).progress)
    }

    @Test
    fun durationIsFormattedAsMinutesAndSeconds() {
        assertEquals("3:26", formatDuration(206))
        assertEquals("4:02", formatDuration(242))
        assertEquals("0:05", formatDuration(5))
        assertEquals("12:00", formatDuration(720))
    }
}
