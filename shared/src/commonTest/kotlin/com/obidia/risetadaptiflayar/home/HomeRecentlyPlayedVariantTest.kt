package com.obidia.risetadaptiflayar.home

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.component.HomeRecentlyPlayedVariant
import com.obidia.risetadaptiflayar.home.component.SampleRecentAlbums
import com.obidia.risetadaptiflayar.home.component.homeRecentlyPlayedVariant
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeRecentlyPlayedVariantTest {

    @Test
    fun variantFollowsPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to HomeRecentlyPlayedVariant.Compact,
            SonoraWindowSize.UnfoldBookPosture to HomeRecentlyPlayedVariant.Compact,
            SonoraWindowSize.UnfoldTablePosture to HomeRecentlyPlayedVariant.Compact,
            SonoraWindowSize.Medium to HomeRecentlyPlayedVariant.Medium,
            SonoraWindowSize.Expanded to HomeRecentlyPlayedVariant.Expanded,
            SonoraWindowSize.Large to HomeRecentlyPlayedVariant.Large,
            SonoraWindowSize.ExtraLarge to HomeRecentlyPlayedVariant.ExtraLarge,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, variant) ->
            assertEquals(variant, size.homeRecentlyPlayedVariant(), "for $size")
        }
    }

    @Test
    fun sampleAlbumsHaveUniqueKeys() {
        assertEquals(SampleRecentAlbums.size, SampleRecentAlbums.map { it.id }.toSet().size)
    }
}
