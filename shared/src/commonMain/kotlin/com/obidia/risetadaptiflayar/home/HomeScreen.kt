package com.obidia.risetadaptiflayar.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.component.HomeMix
import com.obidia.risetadaptiflayar.home.component.HomeMixCard
import com.obidia.risetadaptiflayar.home.component.HomeMostPlayed
import com.obidia.risetadaptiflayar.home.component.HomeRecentlyPlayed
import com.obidia.risetadaptiflayar.home.component.HomeTopBar
import com.obidia.risetadaptiflayar.home.component.MostPlayedSong
import com.obidia.risetadaptiflayar.home.component.RecentAlbum
import com.obidia.risetadaptiflayar.home.component.SampleHomeMix
import com.obidia.risetadaptiflayar.home.component.SampleMostPlayedSongs
import com.obidia.risetadaptiflayar.home.component.SampleRecentAlbums
import com.obidia.risetadaptiflayar.home.component.homeMixCardVariant
import com.obidia.risetadaptiflayar.home.component.homeMostPlayedVariant
import com.obidia.risetadaptiflayar.home.component.homeRecentlyPlayedVariant
import com.obidia.risetadaptiflayar.home.component.homeTopBarVariant
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors

/** Content padding around the home sections, measured from each Pencil frame. */
internal fun SonoraWindowSize.homeContentPadding(): PaddingValues = when (this) {
    SonoraWindowSize.Compact -> PaddingValues(horizontal = 20.dp, vertical = 16.dp)
    SonoraWindowSize.UnfoldBookPosture,
    SonoraWindowSize.UnfoldTablePosture -> PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    SonoraWindowSize.Medium -> PaddingValues(horizontal = 24.dp, vertical = 40.dp)
    SonoraWindowSize.Expanded,
    SonoraWindowSize.Large -> PaddingValues(horizontal = 28.dp, vertical = 40.dp)
    SonoraWindowSize.ExtraLarge -> PaddingValues(horizontal = 32.dp, vertical = 40.dp)
}

/** How many "Most played songs" each frame shows. */
internal fun SonoraWindowSize.homeMostPlayedCount(): Int = when (this) {
    SonoraWindowSize.Compact -> 2
    SonoraWindowSize.Medium -> 5
    SonoraWindowSize.UnfoldBookPosture,
    SonoraWindowSize.UnfoldTablePosture,
    SonoraWindowSize.Expanded,
    SonoraWindowSize.Large -> 6
    SonoraWindowSize.ExtraLarge -> 8
}

/**
 * Home screen: top bar, featured mix, recently played albums and most played songs,
 * stacked in one vertically scrolling column.
 *
 * [windowSize] is read once at the app root and passed down; each section picks its own
 * variant from it, so the whole screen always matches one Pencil frame.
 */
@Composable
fun HomeScreen(
    windowSize: SonoraWindowSize,
    userName: String,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSeeAllRecentClick: () -> Unit,
    modifier: Modifier = Modifier,
    mix: HomeMix = SampleHomeMix,
    recentAlbums: List<RecentAlbum> = SampleRecentAlbums,
    mostPlayedSongs: List<MostPlayedSong> = SampleMostPlayedSongs,
    onMixPlayClick: () -> Unit = {},
    onMixClick: () -> Unit = {},
    onAlbumClick: (RecentAlbum) -> Unit = {},
    onSongClick: (MostPlayedSong) -> Unit = {},
    onSongPlayClick: (MostPlayedSong) -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SonoraColors.Background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(windowSize.homeContentPadding()),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        HomeTopBar(
            variant = windowSize.homeTopBarVariant(),
            userName = userName,
            onSearchClick = onSearchClick,
            onProfileClick = onProfileClick,
        )
        HomeMixCard(
            variant = windowSize.homeMixCardVariant(),
            mix = mix,
            onPlayClick = onMixPlayClick,
            onClick = onMixClick,
        )
        HomeRecentlyPlayed(
            variant = windowSize.homeRecentlyPlayedVariant(),
            albums = recentAlbums,
            onAlbumClick = onAlbumClick,
            onSeeAllClick = onSeeAllRecentClick,
        )
        HomeMostPlayed(
            variant = windowSize.homeMostPlayedVariant(),
            songs = mostPlayedSongs.take(windowSize.homeMostPlayedCount()),
            onSongClick = onSongClick,
            onPlayClick = onSongPlayClick,
        )
    }
}

// region Previews — sizes are each Pencil frame's content area (window minus navigation and player).

@Composable
private fun HomeScreenPreview(windowSize: SonoraWindowSize) {
    HomeScreen(
        windowSize = windowSize,
        userName = "Maya",
        onSearchClick = {},
        onProfileClick = {},
        onSeeAllRecentClick = {},
    )
}

@Preview(widthDp = 390, heightDp = 720)
@Composable
private fun HomeScreenCompactPreview() = HomeScreenPreview(SonoraWindowSize.Compact)

@Preview(widthDp = 356, heightDp = 900)
@Composable
private fun HomeScreenFoldablePreview() = HomeScreenPreview(SonoraWindowSize.UnfoldBookPosture)

@Preview(widthDp = 635, heightDp = 896)
@Composable
private fun HomeScreenMediumPreview() = HomeScreenPreview(SonoraWindowSize.Medium)

@Preview(widthDp = 532, heightDp = 960)
@Composable
private fun HomeScreenExpandedPreview() = HomeScreenPreview(SonoraWindowSize.Expanded)

@Preview(widthDp = 816, heightDp = 960)
@Composable
private fun HomeScreenLargePreview() = HomeScreenPreview(SonoraWindowSize.Large)

@Preview(widthDp = 1068, heightDp = 1000)
@Composable
private fun HomeScreenExtraLargePreview() = HomeScreenPreview(SonoraWindowSize.ExtraLarge)

// endregion
