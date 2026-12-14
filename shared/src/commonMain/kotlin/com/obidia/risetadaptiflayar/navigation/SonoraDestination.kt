package com.obidia.risetadaptiflayar.navigation

import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import org.jetbrains.compose.resources.DrawableResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.ic_heart
import risetadaptiflayar.shared.generated.resources.ic_house
import risetadaptiflayar.shared.generated.resources.ic_library
import risetadaptiflayar.shared.generated.resources.ic_list_music
import risetadaptiflayar.shared.generated.resources.ic_search
import risetadaptiflayar.shared.generated.resources.ic_user_round

/** Top-level destinations shown in the Sonora navigation (bottom bar, rail, side nav). */
enum class SonoraDestination(val label: String) {
    Home("Home"),
    Search("Search"),
    Library("Library"),
    Playlists("Playlists"),
    Liked("Liked Songs"),
    Profile("Profile"),
}

/** Lucide vector drawables in `composeResources/drawable/ic_*.xml`. */
val SonoraDestination.icon: DrawableResource
    get() = when (this) {
        SonoraDestination.Home -> Res.drawable.ic_house
        SonoraDestination.Search -> Res.drawable.ic_search
        SonoraDestination.Library -> Res.drawable.ic_library
        SonoraDestination.Playlists -> Res.drawable.ic_list_music
        SonoraDestination.Liked -> Res.drawable.ic_heart
        SonoraDestination.Profile -> Res.drawable.ic_user_round
    }

/** Which navigation chrome a window size uses, per `sonora-music-app.pen`. */
enum class SonoraNavLayout {
    /** Compact: bottom navigation bar. */
    BottomBar,

    /** Medium: navigation rail with icon + label. */
    Rail,

    /** Foldable unfolded: slim icon-only rail. */
    IconRail,

    /** Expanded / Large / Extra large: permanent side navigation. */
    SideNav,
}

fun SonoraWindowSize.navLayout(): SonoraNavLayout = when (this) {
    SonoraWindowSize.Compact -> SonoraNavLayout.BottomBar
    SonoraWindowSize.Medium -> SonoraNavLayout.Rail
    SonoraWindowSize.FoldableUnfolded -> SonoraNavLayout.IconRail
    SonoraWindowSize.Expanded,
    SonoraWindowSize.Large,
    SonoraWindowSize.ExtraLarge -> SonoraNavLayout.SideNav
}

fun SonoraWindowSize.navDestinations(): List<SonoraDestination> = when (this) {
    SonoraWindowSize.Compact -> listOf(
        SonoraDestination.Home,
        SonoraDestination.Search,
        SonoraDestination.Library,
        SonoraDestination.Profile,
    )
    else -> listOf(
        SonoraDestination.Home,
        SonoraDestination.Search,
        SonoraDestination.Library,
        SonoraDestination.Playlists,
        SonoraDestination.Liked,
    )
}

/**
 * Top-level navigation: Home is always the root, any other tab sits on top of it,
 * so Back from any tab returns to Home. Re-selecting the current tab is a no-op.
 */
fun MutableList<SonoraDestination>.navigateTopLevel(destination: SonoraDestination) {
    if (lastOrNull() == destination) return
    clear()
    add(SonoraDestination.Home)
    if (destination != SonoraDestination.Home) add(destination)
}
