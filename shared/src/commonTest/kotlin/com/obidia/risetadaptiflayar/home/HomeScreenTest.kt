package com.obidia.risetadaptiflayar.home

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.component.SampleMostPlayedSongs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeScreenTest {

    @Test
    fun mostPlayedCountMatchesPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to 2,
            SonoraWindowSize.UnfoldBookPosture to 6,
            SonoraWindowSize.UnfoldTablePosture to 6,
            SonoraWindowSize.Medium to 5,
            SonoraWindowSize.Expanded to 6,
            SonoraWindowSize.Large to 6,
            SonoraWindowSize.ExtraLarge to 8,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, count) ->
            assertEquals(count, size.homeMostPlayedCount(), "for $size")
        }
    }

    @Test
    fun sampleDataCoversTheLargestFrame() {
        val needed = SonoraWindowSize.entries.maxOf { it.homeMostPlayedCount() }
        assertTrue(SampleMostPlayedSongs.size >= needed)
    }
}
