package com.obidia.risetadaptiflayar.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.HomeScreen
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors
import com.obidia.risetadaptiflayar.home.component.player.MiniPlayer
import com.obidia.risetadaptiflayar.home.component.player.NowPlayingPanel
import com.obidia.risetadaptiflayar.home.component.player.TabletopArtwork
import com.obidia.risetadaptiflayar.home.component.player.PlayerUiState
import com.obidia.risetadaptiflayar.home.component.player.SamplePlayerState
import com.obidia.risetadaptiflayar.home.component.player.miniPlayerVariant
import com.obidia.risetadaptiflayar.home.component.player.nowPlayingPanelVariant

/**
 * Root of the app: Navigation 3 back stack + adaptive navigation chrome.
 *
 * @param windowSize pass `currentSonoraWindowSize()` at runtime, or a fixed value in previews.
 *   For [SonoraWindowSize.UnfoldTablePosture] the shell shows the tabletop "Now playing" layout;
 *   back stack and player state are kept for when it unfolds flat.
 */
@Composable
fun SonoraApp(
    windowSize: SonoraWindowSize,
    modifier: Modifier = Modifier,
    initialDestination: SonoraDestination = SonoraDestination.Home,
    initialPlayerState: PlayerUiState = SamplePlayerState,
) {
    val backStack = remember {
        mutableStateListOf<SonoraDestination>().apply { navigateTopLevel(initialDestination) }
    }

    var player by remember { mutableStateOf(initialPlayerState) }

    val miniPlayerVariant = windowSize.miniPlayerVariant()
    val panelVariant = windowSize.nowPlayingPanelVariant()

    SonoraAppShell(
        windowSize = windowSize,
        selected = backStack.lastOrNull(),
        onSelect = { backStack.navigateTopLevel(it) },
        modifier = modifier,
        miniPlayer = miniPlayerVariant?.let { variant ->
            { MiniPlayer(variant = variant, state = player) }
        },
        playerPanel = panelVariant?.let { variant ->
            {
                if (windowSize == SonoraWindowSize.UnfoldTablePosture) {
                    NowPlayingPanel(
                        variant = variant,
                        state = player,
                        showArtwork = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    NowPlayingPanel(variant = variant, state = player)
                }
            }
        },
        tabletopArtwork = { TabletopArtwork(track = player.track) },
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = { destination ->
                NavEntry(destination) { key ->
                    when (key) {
                        SonoraDestination.Home -> HomeScreen(
                            windowSize = windowSize,
                            userName = "Maya",
                            onSearchClick = { backStack.navigateTopLevel(SonoraDestination.Search) },
                            onProfileClick = { backStack.navigateTopLevel(SonoraDestination.Profile) },
                            onSeeAllRecentClick = { backStack.navigateTopLevel(SonoraDestination.Library) },
                        )

                        else -> PlaceholderScreen(key)
                    }
                }
            },
        )
    }
}

/**
 * Lays out the content next to (or above) the navigation that fits [windowSize].
 *
 * [miniPlayer] sits under the content column (above the bottom bar on compact);
 * [playerPanel] is a right-hand column, behind a hinge strip on the foldable.
 * In tabletop posture there is no navigation or [content]: [tabletopArtwork] fills the upright
 * half, then the hinge seam, then [playerPanel] (without artwork) on the flat half.
 */
@Composable
fun SonoraAppShell(
    windowSize: SonoraWindowSize,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
    miniPlayer: (@Composable () -> Unit)? = null,
    playerPanel: (@Composable () -> Unit)? = null,
    tabletopArtwork: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val destinations = windowSize.navDestinations()
    val shellModifier = modifier
        .fillMaxSize()
        .background(SonoraColors.Background)
        // Side insets only: the top inset is padded inside each scrolling column so content
        // can scroll under the status bar; the bottom inset is padded by the bottom bar.
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))

    when (windowSize) {
        SonoraWindowSize.Compact -> Column(shellModifier) {
            Box(Modifier.weight(1f)) { content() }
            miniPlayer?.invoke()
            SonoraBottomBar(
                destinations = destinations,
                selected = selected,
                onSelect = onSelect,
                modifier = Modifier
                    .background(SonoraColors.BottomBar)
                    .navigationBarsPadding(),
            )
        }

        SonoraWindowSize.Medium -> Row(shellModifier) {
            SonoraNavRail(destinations, selected, onSelect)
            ContentColumn(miniPlayer, content)
            playerPanel?.invoke()
        }

        SonoraWindowSize.UnfoldTablePosture -> Column(shellModifier) {
            Box(Modifier.weight(1f).fillMaxWidth()) { tabletopArtwork?.invoke() }
            Box(Modifier.fillMaxWidth().height(16.dp).background(SonoraColors.HingeSeam))
            Box(Modifier.weight(1f).fillMaxWidth()) { playerPanel?.invoke() }
        }

        SonoraWindowSize.UnfoldBookPosture -> Row(shellModifier) {
            SonoraIconRail(destinations, selected, onSelect)
            ContentColumn(miniPlayer, content)
            if (playerPanel != null) {
                HingeStrip()
                playerPanel()
            }
        }

        SonoraWindowSize.Expanded,
        SonoraWindowSize.Large,
        SonoraWindowSize.ExtraLarge -> Row(shellModifier) {
            SonoraSideNav(windowSize, destinations, selected, onSelect)
            ContentColumn(miniPlayer, content)
            playerPanel?.invoke()
        }
    }
}

/** Content above an optional mini player, taking the remaining width of a [Row]. */
@Composable
private fun RowScope.ContentColumn(
    miniPlayer: (@Composable () -> Unit)?,
    content: @Composable () -> Unit,
) {
    Column(Modifier.weight(1f)) {
        Box(Modifier.weight(1f)) { content() }
        miniPlayer?.invoke()
    }
}

/** The 8dp fold between the foldable's two panes: a 4dp highlight, then background. */
@Composable
private fun HingeStrip() {
    Row(Modifier.fillMaxHeight()) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(SonoraColors.Hinge))
        Box(Modifier.width(4.dp).fillMaxHeight().background(SonoraColors.Background))
    }
}

@Composable
private fun PlaceholderScreen(destination: SonoraDestination) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = destination.label,
            color = Color.Black,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
