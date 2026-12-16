package com.obidia.risetadaptiflayar.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors
import org.jetbrains.compose.resources.painterResource

private val PillShape = RoundedCornerShape(12.dp)

private fun Modifier.navItem(
    selected: Boolean,
    onClick: () -> Unit,
): Modifier = selectable(selected = selected, role = Role.Tab, onClick = onClick)

private fun itemColor(selected: Boolean): Color =
    if (selected) SonoraColors.Accent else SonoraColors.Muted

// region Compact · bottom navigation (frame "Compact · 390 dp")

@Composable
fun SonoraBottomBar(
    destinations: List<SonoraDestination>,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(4.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        destinations.forEach { destination ->
            val isSelected = destination == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(PillShape)
                    .navItem(isSelected) { onSelect(destination) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(destination.icon),
                    contentDescription = null,
                    tint = itemColor(isSelected),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = destination.shortLabel,
                    color = itemColor(isSelected),
                    fontSize = 9.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

// endregion

// region Medium · navigation rail (frame "Medium · 720×960")

@Composable
fun SonoraNavRail(
    destinations: List<SonoraDestination>,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(84.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(top = 48.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SonoraMark(fontSize = 30.sp)
            Spacer(Modifier.height(39.dp))
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                destinations.forEach { destination ->
                    val isSelected = destination == selected
                    Column(
                        modifier = Modifier
                            .size(width = 72.dp, height = 64.dp)
                            .clip(PillShape)
                            .navItem(isSelected) { onSelect(destination) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = null,
                            tint = itemColor(isSelected),
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = destination.shortLabel,
                            color = itemColor(isSelected),
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Box(
            Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(SonoraColors.Line),
        )
    }
}

// endregion

// region Foldable unfolded · icon-only rail (frame "Foldable phone · unfolded")

@Composable
fun SonoraIconRail(
    destinations: List<SonoraDestination>,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(56.dp)
            .fillMaxHeight()
            .background(SonoraColors.NavSurface)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SonoraMark(fontSize = 25.sp)
        Spacer(Modifier.height(46.dp))
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            destinations.forEach { destination ->
                val isSelected = destination == selected
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 44.dp)
                        .clip(PillShape)
                        .background(if (isSelected) SonoraColors.SelectedPill else Color.Transparent)
                        .navItem(isSelected) { onSelect(destination) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(destination.icon),
                        contentDescription = destination.label,
                        tint = itemColor(isSelected),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

private class SideNavSpec(
    val width: Dp,
    val wordmarkTop: Dp,
    val wordmarkSize: TextUnit,
    val firstItemTop: Dp,
    val playlists: List<String>,
)

private val BasePlaylists = listOf("Late night", "Sunday reset", "Soft focus", "Road songs")

private fun SonoraWindowSize.sideNavSpec(): SideNavSpec = when (this) {
    SonoraWindowSize.ExtraLarge ->
        SideNavSpec(252.dp, 36.dp, 26.sp, 136.dp, BasePlaylists + "Golden hour")
    SonoraWindowSize.Large ->
        SideNavSpec(220.dp, 40.dp, 24.sp, 128.dp, BasePlaylists)
    else ->
        SideNavSpec(204.dp, 40.dp, 24.sp, 124.dp, BasePlaylists.take(3))
}

@Composable
fun SonoraSideNav(
    windowSize: SonoraWindowSize,
    destinations: List<SonoraDestination>,
    selected: SonoraDestination?,
    onSelect: (SonoraDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = windowSize.sideNavSpec()
    Column(
        modifier = modifier
            .width(spec.width)
            .fillMaxHeight()
            .background(SonoraColors.NavSurface)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(top = spec.wordmarkTop, bottom = 24.dp),
    ) {
        Text(
            text = "sonora",
            color = SonoraColors.Text,
            fontSize = spec.wordmarkSize,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 28.dp),
        )
        Spacer(Modifier.height(24.dp))
        SideNavCaption("YOUR SPACE")
        // Caption ends at y≈112; the first item pill starts at spec.firstItemTop.
        Spacer(Modifier.height(spec.firstItemTop - 112.dp))
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            destinations.forEach { destination ->
                SideNavItem(
                    destination = destination,
                    selected = destination == selected,
                    onClick = { onSelect(destination) },
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(SonoraColors.Line),
        )
        Spacer(Modifier.height(23.dp))
        SideNavCaption("PLAYLISTS")
        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier.padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp),
        ) {
            Text(
                text = "+  Create playlist",
                color = SonoraColors.Text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
            spec.playlists.forEach { name ->
                Text(text = name, color = SonoraColors.Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SideNavCaption(text: String) {
    Text(
        text = text,
        color = SonoraColors.Muted,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 28.dp),
    )
}

@Composable
private fun SideNavItem(
    destination: SonoraDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(PillShape)
            .background(if (selected) SonoraColors.SelectedPill else Color.Transparent)
            .navItem(selected, onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(destination.icon),
            contentDescription = null,
            tint = itemColor(selected),
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = destination.label,
            color = if (selected) SonoraColors.Text else SonoraColors.Muted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun SonoraMark(fontSize: TextUnit) {
    Text(
        text = "s.",
        color = SonoraColors.Accent,
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold,
    )
}

/** Rails and the bottom bar use the short label ("Liked" instead of "Liked Songs"). */
private val SonoraDestination.shortLabel: String
    get() = if (this == SonoraDestination.Liked) "Liked" else label
