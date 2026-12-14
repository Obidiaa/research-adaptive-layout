package com.obidia.risetadaptiflayar.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors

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
) {
    val backStack = remember {
        mutableStateListOf<SonoraDestination>().apply { navigateTopLevel(initialDestination) }
    }

    SonoraAppShell(
        windowSize = windowSize,
        selected = backStack.lastOrNull(),
        onSelect = { backStack.navigateTopLevel(it) },
        modifier = modifier,
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = { destination ->
                NavEntry(destination) { PlaceholderScreen(it) }
            },
        )
    }
}

/** Lays out the content next to (or above) the navigation that fits [windowSize]. */
@Composable
fun SonoraAppShell(
    windowSize: SonoraWindowSize,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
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
            SonoraBottomBar(
                destinations = destinations,
                selected = selected,
                onSelect = onSelect,
                modifier = Modifier.background(SonoraColors.BottomBar),
            )
        }

        SonoraNavLayout.Rail -> Row(shellModifier) {
            SonoraNavRail(destinations, selected, onSelect)
            Box(Modifier.weight(1f)) { content() }
        }

        SonoraNavLayout.IconRail -> Row(shellModifier) {
            SonoraIconRail(destinations, selected, onSelect)
            Box(Modifier.weight(1f)) { content() }
        }

        SonoraNavLayout.SideNav -> Row(shellModifier) {
            SonoraSideNav(windowSize, destinations, selected, onSelect)
            Box(Modifier.weight(1f)) { content() }
        }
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
