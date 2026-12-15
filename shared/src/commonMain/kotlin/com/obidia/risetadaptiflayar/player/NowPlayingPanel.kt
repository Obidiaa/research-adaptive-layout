package com.obidia.risetadaptiflayar.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors
import org.jetbrains.compose.resources.painterResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.ic_heart
import risetadaptiflayar.shared.generated.resources.ic_repeat
import risetadaptiflayar.shared.generated.resources.ic_shuffle
import risetadaptiflayar.shared.generated.resources.ic_skip_back
import risetadaptiflayar.shared.generated.resources.ic_skip_forward

/** "Now playing" panels drawn in `sonora-music-app.pen`, measured per frame. */
enum class NowPlayingPanelVariant(
    internal val width: Dp,
    internal val background: Color,
    internal val topPadding: Dp,
    internal val captionSize: TextUnit,
    /** Fixed, centered artwork size; null fills the content width. */
    internal val artSize: Dp?,
    internal val titleSize: TextUnit,
    internal val artistSize: TextUnit,
    internal val showAlbumInByline: Boolean,
    internal val likeSize: Dp,
    internal val timeSize: TextUnit,
    internal val showThumb: Boolean,
    internal val sideIconSize: Dp,
    internal val skipIconSize: Dp,
    internal val centerIconSize: Dp,
    internal val queueLinkSize: TextUnit,
    internal val queueCover: Dp,
    internal val queueTitleSize: TextUnit,
    internal val queueArtistSize: TextUnit,
    internal val queueRowSpacing: Dp,
    internal val queueCount: Int,
) {
    /** Expanded (frame "Expanded · 1024×960"): 288dp column. */
    Expanded(
        width = 288.dp, background = SonoraColors.PlayerPanel, topPadding = 36.dp, captionSize = 10.sp,
        artSize = null, titleSize = 21.sp, artistSize = 12.sp, showAlbumInByline = false, likeSize = 24.dp,
        timeSize = 9.sp, showThumb = false, sideIconSize = 20.dp, skipIconSize = 24.dp, centerIconSize = 20.dp,
        queueLinkSize = 10.sp, queueCover = 40.dp, queueTitleSize = 11.sp, queueArtistSize = 9.sp,
        queueRowSpacing = 16.dp, queueCount = 3,
    ),

    /** Large (frame "Large · 1366×960"): 330dp column. */
    Large(
        width = 330.dp, background = SonoraColors.PlayerPanel, topPadding = 32.dp, captionSize = 10.sp,
        artSize = null, titleSize = 22.sp, artistSize = 12.sp, showAlbumInByline = false, likeSize = 24.dp,
        timeSize = 9.sp, showThumb = false, sideIconSize = 20.dp, skipIconSize = 20.dp, centerIconSize = 20.dp,
        queueLinkSize = 10.sp, queueCover = 44.dp, queueTitleSize = 11.sp, queueArtistSize = 9.sp,
        queueRowSpacing = 12.dp, queueCount = 4,
    ),

    /** Extra large (frame "Extra large · 1680×1000"): 360dp column. */
    ExtraLarge(
        width = 360.dp, background = SonoraColors.PlayerPanel, topPadding = 36.dp, captionSize = 10.sp,
        artSize = null, titleSize = 23.sp, artistSize = 12.sp, showAlbumInByline = false, likeSize = 24.dp,
        timeSize = 9.sp, showThumb = false, sideIconSize = 20.dp, skipIconSize = 20.dp, centerIconSize = 20.dp,
        queueLinkSize = 10.sp, queueCover = 44.dp, queueTitleSize = 11.sp, queueArtistSize = 9.sp,
        queueRowSpacing = 12.dp, queueCount = 4,
    ),

    /** Foldable right pane (frame "Foldable phone · unfolded"): 412dp, 320dp centered artwork. */
    Foldable(
        width = 412.dp, background = SonoraColors.PlayerPanelFoldable, topPadding = 32.dp, captionSize = 9.sp,
        artSize = 320.dp, titleSize = 22.sp, artistSize = 11.sp, showAlbumInByline = true, likeSize = 20.dp,
        timeSize = 8.sp, showThumb = true, sideIconSize = 16.dp, skipIconSize = 20.dp, centerIconSize = 16.dp,
        queueLinkSize = 9.sp, queueCover = 40.dp, queueTitleSize = 10.sp, queueArtistSize = 8.sp,
        queueRowSpacing = 12.dp, queueCount = 4,
    ),
}

/** The panel variant for [this] window, or null when the window shows only the mini player. */
fun SonoraWindowSize.nowPlayingPanelVariant(): NowPlayingPanelVariant? = when (this) {
    SonoraWindowSize.Compact,
    SonoraWindowSize.Medium -> null
    SonoraWindowSize.Expanded -> NowPlayingPanelVariant.Expanded
    SonoraWindowSize.Large -> NowPlayingPanelVariant.Large
    SonoraWindowSize.ExtraLarge -> NowPlayingPanelVariant.ExtraLarge
    SonoraWindowSize.FoldableUnfolded -> NowPlayingPanelVariant.Foldable
}

private val PanelPadding = 28.dp

/** Touch targets are 40dp but the design aligns the glyphs to the content edges. */
private val TouchBleed = 10.dp

/**
 * Fixed-width right-hand column: artwork, track info, progress, transport controls and
 * the "Up next" queue. Scrolls vertically when the window is too short.
 */
@Composable
fun NowPlayingPanel(
    variant: NowPlayingPanelVariant,
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(variant.width)
            .fillMaxHeight()
            .background(variant.background)
            .verticalScroll(rememberScrollState())
            .padding(start = PanelPadding, end = PanelPadding, top = variant.topPadding, bottom = 24.dp),
    ) {
        Text(
            text = "NOW PLAYING",
            color = SonoraColors.Muted,
            fontSize = variant.captionSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(24.dp))
        Artwork(variant, state.track)
        Spacer(Modifier.height(20.dp))
        TrackInfo(variant, state, actions)
        Spacer(Modifier.height(24.dp))
        Progress(variant, state)
        Spacer(Modifier.height(12.dp))
        TransportControls(variant, state, actions)
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(SonoraColors.Line),
        )
        Spacer(Modifier.height(20.dp))
        UpNext(variant, state.queue.take(variant.queueCount), actions)
    }
}

@Composable
private fun Artwork(variant: NowPlayingPanelVariant, track: Track) {
    val size = variant.artSize
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(track.artwork),
            contentDescription = "${track.title} artwork",
            contentScale = ContentScale.Crop,
            modifier = (if (size != null) Modifier.size(size) else Modifier.fillMaxWidth().aspectRatio(1f))
                .clip(RoundedCornerShape(16.dp)),
        )
    }
}

@Composable
private fun TrackInfo(variant: NowPlayingPanelVariant, state: PlayerUiState, actions: PlayerActions) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = state.track.title,
                color = SonoraColors.Text,
                fontSize = variant.titleSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (variant.showAlbumInByline) {
                    "${state.track.artist} · ${state.track.album}"
                } else {
                    state.track.artist
                },
                color = SonoraColors.Muted,
                fontSize = variant.artistSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PlayerIconButton(
            icon = Res.drawable.ic_heart,
            contentDescription = if (state.isLiked) "Unlike" else "Like",
            tint = if (state.isLiked) SonoraColors.Accent else SonoraColors.Muted,
            iconSize = variant.likeSize,
            onClick = actions.onLike,
            modifier = Modifier.offset(x = (40.dp - variant.likeSize) / 2),
        )
    }
}

@Composable
private fun Progress(variant: NowPlayingPanelVariant, state: PlayerUiState) {
    Column {
        Box(contentAlignment = Alignment.CenterStart) {
            PlayerProgressBar(
                progress = state.progress,
                activeColor = SonoraColors.Accent,
                trackColor = SonoraColors.ProgressTrackPanel,
                cornerRadius = 4.dp,
            )
            if (variant.showThumb) {
                // Thumb dot centered on the end of the played part.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val dot = measurable.measure(constraints.copy(minWidth = 0))
                            val x = (constraints.maxWidth * state.progress).toInt() - dot.width / 2
                            layout(constraints.maxWidth, dot.height) { dot.place(x, 0) }
                        }
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SonoraColors.Accent),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            TimeText(formatDuration(state.elapsedSeconds), variant)
            Spacer(Modifier.weight(1f))
            TimeText(formatDuration(state.track.durationSeconds), variant)
        }
    }
}

@Composable
private fun TimeText(text: String, variant: NowPlayingPanelVariant) {
    Text(text = text, color = SonoraColors.Muted, fontSize = variant.timeSize, fontFamily = FontFamily.Monospace)
}

@Composable
private fun TransportControls(variant: NowPlayingPanelVariant, state: PlayerUiState, actions: PlayerActions) {
    Row(
        modifier = Modifier.bleedHorizontally(TouchBleed),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerIconButton(
            icon = Res.drawable.ic_shuffle,
            contentDescription = if (state.isShuffle) "Shuffle on" else "Shuffle off",
            tint = if (state.isShuffle) SonoraColors.Accent else SonoraColors.Muted,
            iconSize = variant.sideIconSize,
            onClick = actions.onShuffle,
        )
        PlayerIconButton(Res.drawable.ic_skip_back, "Previous", SonoraColors.Text, variant.skipIconSize, actions.onPrevious)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SonoraColors.Accent)
                .clickable(role = Role.Button, onClickLabel = state.playPauseLabel, onClick = actions.onPlayPause),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(state.playPauseIcon),
                contentDescription = state.playPauseLabel,
                tint = SonoraColors.OnAccent,
                modifier = Modifier.size(variant.centerIconSize),
            )
        }
        PlayerIconButton(Res.drawable.ic_skip_forward, "Next", SonoraColors.Text, variant.skipIconSize, actions.onNext)
        PlayerIconButton(
            icon = Res.drawable.ic_repeat,
            contentDescription = if (state.isRepeat) "Repeat on" else "Repeat off",
            tint = if (state.isRepeat) SonoraColors.Accent else SonoraColors.Muted,
            iconSize = variant.sideIconSize,
            onClick = actions.onRepeat,
        )
    }
}

@Composable
private fun UpNext(variant: NowPlayingPanelVariant, queue: List<Track>, actions: PlayerActions) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Up next",
                color = SonoraColors.Text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Queue",
                color = SonoraColors.Accent,
                fontSize = variant.queueLinkSize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(role = Role.Button, onClick = actions.onQueueClick)
                    .padding(4.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(variant.queueRowSpacing)) {
            queue.forEach { track ->
                QueueRow(variant, track, onClick = { actions.onQueueTrackClick(track) })
            }
        }
    }
}

@Composable
private fun QueueRow(variant: NowPlayingPanelVariant, track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(track.artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(variant.queueCover)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = SonoraColors.Text,
                fontSize = variant.queueTitleSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = track.artist,
                color = SonoraColors.Muted,
                fontSize = variant.queueArtistSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Lets a full-width child extend [bleed] past both sides of its parent's padding. */
private fun Modifier.bleedHorizontally(bleed: Dp): Modifier = layout { measurable, constraints ->
    val extra = (bleed * 2).roundToPx()
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-bleed.roundToPx(), 0) }
}

// region Previews — heights are each Pencil frame's height.

@Composable
private fun PanelPreview(windowSize: SonoraWindowSize) {
    NowPlayingPanel(
        variant = windowSize.nowPlayingPanelVariant()!!,
        state = SamplePlayerState,
        actions = PlayerActions(),
    )
}

@Preview(heightDp = 960)
@Composable
private fun NowPlayingPanelExpandedPreview() = PanelPreview(SonoraWindowSize.Expanded)

@Preview(heightDp = 960)
@Composable
private fun NowPlayingPanelLargePreview() = PanelPreview(SonoraWindowSize.Large)

@Preview(heightDp = 1000)
@Composable
private fun NowPlayingPanelExtraLargePreview() = PanelPreview(SonoraWindowSize.ExtraLarge)

@Preview(heightDp = 960)
@Composable
private fun NowPlayingPanelFoldablePreview() = PanelPreview(SonoraWindowSize.FoldableUnfolded)

// endregion
