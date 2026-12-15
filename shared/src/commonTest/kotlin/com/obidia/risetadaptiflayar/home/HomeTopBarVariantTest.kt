package com.obidia.risetadaptiflayar.home

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.component.HomeTopBarVariant
import com.obidia.risetadaptiflayar.home.component.homeTopBarVariant
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeTopBarVariantTest {

    @Test
    fun variantFollowsPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to HomeTopBarVariant.Stacked,
            SonoraWindowSize.UnfoldBookPosture to HomeTopBarVariant.Stacked,
            SonoraWindowSize.UnfoldTablePosture to HomeTopBarVariant.Stacked,
            SonoraWindowSize.Medium to HomeTopBarVariant.Row,
            SonoraWindowSize.Expanded to HomeTopBarVariant.HeadingAboveSearch,
            SonoraWindowSize.Large to HomeTopBarVariant.RowWithAvatar,
            SonoraWindowSize.ExtraLarge to HomeTopBarVariant.RowWithAvatarAndNote,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, variant) ->
            assertEquals(variant, size.homeTopBarVariant(), "for $size")
        }
    }
}
