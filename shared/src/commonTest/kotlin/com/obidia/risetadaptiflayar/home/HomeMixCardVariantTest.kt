package com.obidia.risetadaptiflayar.home

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.component.HomeMixCardVariant
import com.obidia.risetadaptiflayar.home.component.homeMixCardVariant
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeMixCardVariantTest {

    @Test
    fun variantFollowsPencilFrames() {
        val expected = mapOf(
            SonoraWindowSize.Compact to HomeMixCardVariant.Compact,
            SonoraWindowSize.UnfoldBookPosture to HomeMixCardVariant.Compact,
            SonoraWindowSize.UnfoldTablePosture to HomeMixCardVariant.Compact,
            SonoraWindowSize.Medium to HomeMixCardVariant.Medium,
            SonoraWindowSize.Expanded to HomeMixCardVariant.Expanded,
            SonoraWindowSize.Large to HomeMixCardVariant.Large,
            SonoraWindowSize.ExtraLarge to HomeMixCardVariant.ExtraLarge,
        )
        assertEquals(SonoraWindowSize.entries.toSet(), expected.keys)
        expected.forEach { (size, variant) ->
            assertEquals(variant, size.homeMixCardVariant(), "for $size")
        }
    }
}
