package com.obidia.risetadaptiflayar.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import risetadaptiflayar.shared.generated.resources.ic_skip_back
import risetadaptiflayar.shared.generated.resources.ic_skip_forward

/** Mini player strips drawn in `sonora-music-app.pen`. */
enum class MiniPlayerVariant(
    internal val height: Dp,
    internal val background: Color,
    internal val coverSize: Dp,
    internal val titleSize: TextUnit,
    internal val artistSize: TextUnit,
    internal val showSkip: Boolean,
    internal val playPauseTint: Color,
) {
    /** Compact (frame "Compact · 390 dp"): like + pause, pause in text color. */
    Compact(60.dp, SonoraColors.MiniPlayer, 44.dp, 13.sp, 10.sp, showSkip = false, SonoraColors.Text),

    /** Medium (frame "Medium · 720×960"): like, previous, pause, next. */
    Medium(64.dp, SonoraColors.MiniPlayerMedium, 48.dp, 13.sp, 10.sp, showSkip = true, SonoraColors.Accent),

    /** Foldable left pane: like + pause, smaller type. */
    Foldable(60.dp, SonoraColors.MiniPlayer, 44.dp, 11.sp, 9.sp, showSkip = false, SonoraColors.Accent),
}

/** The mini player variant for [this] window, or null when the window shows only the panel. */
fun SonoraWindowSize.miniPlayerVariant(): MiniPlayerVariant? = when (this) {
    SonoraWindowSize.Compact -> MiniPlayerVariant.Compact
    SonoraWindowSize.Medium -> MiniPlayerVariant.Medium
    SonoraWindowSize.FoldableUnfolded -> MiniPlayerVariant.Foldable
    SonoraWindowSize.Expanded,
    SonoraWindowSize.Large,
    SonoraWindowSize.ExtraLarge -> null
}

private val ProgressHeight = 4.dp

/**
 * Strip at the bottom of the content column: cover, title/artist, controls,
 * and a 4dp progress bar along the bottom edge. Fills the available width.
 */
@Composable
fun MiniPlayer(
    variant: MiniPlayerVariant,
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .height(variant.height)
            .background(variant.background)
            .clickable(onClickLabel = "Open player", onClick = actions.onOpen),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(state.track.artwork),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(variant.coverSize)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = state.track.title,
                    color = SonoraColors.Text,
                    fontSize = variant.titleSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.track.artist,
                    color = SonoraColors.Muted,
                    fontSize = variant.artistSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            PlayerIconButton(
                icon = Res.drawable.ic_heart,
                contentDescription = if (state.isLiked) "Unlike" else "Like",
                tint = if (state.isLiked) SonoraColors.Accent else SonoraColors.Muted,
                iconSize = 20.dp,
                onClick = actions.onLike,
            )
            if (variant.showSkip) {
                PlayerIconButton(Res.drawable.ic_skip_back, "Previous", SonoraColors.Text, 20.dp, actions.onPrevious)
            }
            PlayerIconButton(
                icon = state.playPauseIcon,
                contentDescription = state.playPauseLabel,
                tint = variant.playPauseTint,
                iconSize = 24.dp,
                onClick = actions.onPlayPause,
            )
            if (variant.showSkip) {
                PlayerIconButton(Res.drawable.ic_skip_forward, "Next", SonoraColors.Text, 20.dp, actions.onNext)
            }
        }
        PlayerProgressBar(
            progress = state.progress,
            activeColor = SonoraColors.Accent,
            trackColor = SonoraColors.ProgressTrack,
            height = ProgressHeight,
        )
    }
}

// region Previews — widths are each Pencil frame's mini player width.

@Composable
private fun MiniPlayerPreview(windowSize: SonoraWindowSize, width: Dp) {
    Box(Modifier.width(width)) {
        MiniPlayer(
            variant = windowSize.miniPlayerVariant()!!,
            state = SamplePlayerState,
            actions = PlayerActions(),
        )
    }
}

@Preview
@Composable
private fun MiniPlayerCompactPreview() = MiniPlayerPreview(SonoraWindowSize.Compact, 390.dp)

@Preview
@Composable
private fun MiniPlayerMediumPreview() = MiniPlayerPreview(SonoraWindowSize.Medium, 636.dp)

@Preview
@Composable
private fun MiniPlayerFoldablePreview() = MiniPlayerPreview(SonoraWindowSize.FoldableUnfolded, 356.dp)

// endregion
