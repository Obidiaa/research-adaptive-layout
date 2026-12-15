package com.obidia.risetadaptiflayar.home

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.component.HomeMostPlayedVariant
import com.obidia.risetadaptiflayar.home.component.homeMostPlayedVariant
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeMostPlayedTest {

    @Test
    fun variantFollowsPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to HomeMostPlayedVariant.Compact,
            SonoraWindowSize.UnfoldBookPosture to HomeMostPlayedVariant.Foldable,
            SonoraWindowSize.UnfoldTablePosture to HomeMostPlayedVariant.Foldable,
            SonoraWindowSize.Medium to HomeMostPlayedVariant.Medium,
            SonoraWindowSize.Expanded to HomeMostPlayedVariant.Expanded,
            SonoraWindowSize.Large to HomeMostPlayedVariant.Large,
            SonoraWindowSize.ExtraLarge to HomeMostPlayedVariant.ExtraLarge,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, variant) ->
            assertEquals(variant, size.homeMostPlayedVariant(), "for $size")
        }
    }

    @Test
    fun onlyExtraLargeUsesTwoColumns() {
        HomeMostPlayedVariant.entries.forEach {
            val expected = if (it == HomeMostPlayedVariant.ExtraLarge) 2 else 1
            assertEquals(expected, it.columns, "for $it")
        }
    }
}
