package com.obidia.risetadaptiflayar.navigation

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import kotlin.test.Test
import kotlin.test.assertEquals

class SonoraDestinationTest {

    @Test
    fun compactShowsProfileOthersShowPlaylistsAndLiked() {
        assertEquals(
            listOf(SonoraDestination.Home, SonoraDestination.Search, SonoraDestination.Library, SonoraDestination.Profile),
            SonoraWindowSize.Compact.navDestinations(),
        )
        val wide = listOf(
            SonoraDestination.Home,
            SonoraDestination.Search,
            SonoraDestination.Library,
            SonoraDestination.Playlists,
            SonoraDestination.Liked,
        )
        SonoraWindowSize.entries.filter { it != SonoraWindowSize.Compact }.forEach {
            assertEquals(wide, it.navDestinations(), "for $it")
        }
    }

    @Test
    fun topLevelNavigationKeepsHomeAsRoot() {
        val backStack = mutableListOf(SonoraDestination.Home)

        backStack.navigateTopLevel(SonoraDestination.Search)
        assertEquals(listOf(SonoraDestination.Home, SonoraDestination.Search), backStack)

        backStack.navigateTopLevel(SonoraDestination.Library)
        assertEquals(listOf(SonoraDestination.Home, SonoraDestination.Library), backStack)

        backStack.navigateTopLevel(SonoraDestination.Library)
        assertEquals(listOf(SonoraDestination.Home, SonoraDestination.Library), backStack)

        backStack.navigateTopLevel(SonoraDestination.Home)
        assertEquals(listOf(SonoraDestination.Home), backStack)
    }
}
