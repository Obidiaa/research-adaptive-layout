package com.obidia.risetadaptiflayar.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.home.HomeScreen
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors
import com.obidia.risetadaptiflayar.player.MiniPlayer
import com.obidia.risetadaptiflayar.player.NowPlayingPanel
import com.obidia.risetadaptiflayar.player.PlayerActions
import com.obidia.risetadaptiflayar.player.PlayerUiState
import com.obidia.risetadaptiflayar.player.SamplePlayerState
import com.obidia.risetadaptiflayar.player.miniPlayerVariant
import com.obidia.risetadaptiflayar.player.nowPlayingPanelVariant
import com.obidia.risetadaptiflayar.player.skipNext
import com.obidia.risetadaptiflayar.player.skipPrevious
import com.obidia.risetadaptiflayar.player.toggleLike
import com.obidia.risetadaptiflayar.player.togglePlay
import com.obidia.risetadaptiflayar.player.toggleRepeat
import com.obidia.risetadaptiflayar.player.toggleShuffle

/**
 * Root of the app: Navigation 3 back stack + adaptive navigation chrome.
 *
 * @param windowSize pass `currentSonoraWindowSize()` at runtime, or a fixed value in previews.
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
    // UI-only player: the controls just update this state, nothing plays.
    var player by remember { mutableStateOf(initialPlayerState) }
    val playerActions = remember {
        PlayerActions(
            onPlayPause = { player = player.togglePlay() },
            onLike = { player = player.toggleLike() },
            onPrevious = { player = player.skipPrevious() },
            onNext = { player = player.skipNext() },
            onShuffle = { player = player.toggleShuffle() },
            onRepeat = { player = player.toggleRepeat() },
        )
    }
    val miniPlayerVariant = windowSize.miniPlayerVariant()
    val panelVariant = windowSize.nowPlayingPanelVariant()

    // Sonora sizes its own text; don't inherit MaterialTheme's bodyLarge (24sp line height),
    // which would stretch every title/subtitle pair compared to the design.
    CompositionLocalProvider(LocalTextStyle provides TextStyle.Default) {
    SonoraAppShell(
        windowSize = windowSize,
        selected = backStack.lastOrNull(),
        onSelect = { backStack.navigateTopLevel(it) },
        modifier = modifier,
        miniPlayer = miniPlayerVariant?.let { variant ->
            { MiniPlayer(variant = variant, state = player, actions = playerActions) }
        },
        playerPanel = panelVariant?.let { variant ->
            { NowPlayingPanel(variant = variant, state = player, actions = playerActions) }
        },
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
}

/**
 * Lays out the content next to (or above) the navigation that fits [windowSize].
 *
 * [miniPlayer] sits under the content column (above the bottom bar on compact);
 * [playerPanel] is a right-hand column, behind a hinge strip on the foldable.
 */
@Composable
fun SonoraAppShell(
    windowSize: SonoraWindowSize,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
    miniPlayer: (@Composable () -> Unit)? = null,
    playerPanel: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val destinations = windowSize.navDestinations()
    val shellModifier = modifier
        .fillMaxSize()
        .background(SonoraColors.Background)
        .windowInsetsPadding(WindowInsets.safeDrawing)

    when (windowSize.navLayout()) {
        SonoraNavLayout.BottomBar -> Column(shellModifier) {
            Box(Modifier.weight(1f)) { content() }
            miniPlayer?.invoke()
            SonoraBottomBar(
                destinations = destinations,
                selected = selected,
                onSelect = onSelect,
                modifier = Modifier.background(SonoraColors.BottomBar),
            )
        }

        SonoraNavLayout.Rail -> Row(shellModifier) {
            SonoraNavRail(destinations, selected, onSelect)
            ContentColumn(miniPlayer, content)
            playerPanel?.invoke()
        }

        SonoraNavLayout.IconRail -> Row(shellModifier) {
            SonoraIconRail(destinations, selected, onSelect)
            ContentColumn(miniPlayer, content)
            if (playerPanel != null) {
                HingeStrip()
                playerPanel()
            }
        }

        SonoraNavLayout.SideNav -> Row(shellModifier) {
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
            .background(Color.White),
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
