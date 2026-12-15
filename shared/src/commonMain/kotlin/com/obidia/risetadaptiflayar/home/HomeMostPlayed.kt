package com.obidia.risetadaptiflayar.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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
import com.obidia.risetadaptiflayar.player.formatDuration
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.ic_play
import risetadaptiflayar.shared.generated.resources.img_afterglow
import risetadaptiflayar.shared.generated.resources.img_blue_hour
import risetadaptiflayar.shared.generated.resources.img_night_drive

/** One song in the "Most played songs" list. */
data class MostPlayedSong(
    val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val artwork: DrawableResource,
)

val SampleMostPlayedSongs = listOf(
    MostPlayedSong("northern-lights", "Northern lights", "Ari Sol", 206, Res.drawable.img_night_drive),
    MostPlayedSong("weightless", "Weightless", "June Park", 242, Res.drawable.img_afterglow),
    MostPlayedSong("blue-hour", "Blue hour", "Luna Vale", 222, Res.drawable.img_blue_hour),
    MostPlayedSong("afterglow", "Afterglow", "Milo Grey", 248, Res.drawable.img_afterglow),
    MostPlayedSong("soft-focus", "Soft focus", "Ari Sol", 234, Res.drawable.img_night_drive),
    MostPlayedSong("slow-motion", "Slow motion", "Nia Reed", 227, Res.drawable.img_afterglow),
    MostPlayedSong("almost-home", "Almost home", "Luna Vale", 218, Res.drawable.img_night_drive),
    MostPlayedSong("still-awake", "Still awake", "Luna Vale", 251, Res.drawable.img_blue_hour),
)

/** List sizes drawn in `sonora-music-app.pen`, one per window size class. */
enum class HomeMostPlayedVariant(
    internal val headingSize: TextUnit,
    internal val coverSize: Dp,
    internal val coverGap: Dp,
    internal val titleSize: TextUnit,
    internal val artistSize: TextUnit,
    internal val durationSize: TextUnit,
    internal val playIconSize: Dp,
    internal val rowSpacing: Dp,
    internal val columns: Int,
) {
    /** Compact: 40dp covers, small play icon. */
    Compact(16.sp, 40.dp, 12.dp, 12.sp, 10.sp, 9.sp, 16.dp, 4.dp, columns = 1),

    /** Foldable unfolded: like compact, slightly smaller type. */
    Foldable(16.sp, 40.dp, 12.dp, 11.sp, 9.sp, 9.sp, 20.dp, 8.dp, columns = 1),

    /** Medium: 40dp covers. */
    Medium(18.sp, 40.dp, 12.dp, 12.sp, 10.sp, 10.sp, 20.dp, 8.dp, columns = 1),

    /** Expanded: 44dp covers. */
    Expanded(17.sp, 44.dp, 12.dp, 12.sp, 10.sp, 10.sp, 20.dp, 8.dp, columns = 1),

    /** Large: 44dp covers, wider gap. */
    Large(18.sp, 44.dp, 16.dp, 12.sp, 10.sp, 10.sp, 20.dp, 8.dp, columns = 1),

    /** Extra large: two columns of 44dp rows. */
    ExtraLarge(18.sp, 44.dp, 16.dp, 12.sp, 10.sp, 10.sp, 20.dp, 28.dp, columns = 2),
}

fun SonoraWindowSize.homeMostPlayedVariant(): HomeMostPlayedVariant = when (this) {
    SonoraWindowSize.Compact -> HomeMostPlayedVariant.Compact
    SonoraWindowSize.FoldableUnfolded -> HomeMostPlayedVariant.Foldable
    SonoraWindowSize.Medium -> HomeMostPlayedVariant.Medium
    SonoraWindowSize.Expanded -> HomeMostPlayedVariant.Expanded
    SonoraWindowSize.Large -> HomeMostPlayedVariant.Large
    SonoraWindowSize.ExtraLarge -> HomeMostPlayedVariant.ExtraLarge
}

/**
 * "Most played songs": heading and a list of song rows (cover, title, artist, duration, play).
 * Extra large lays the rows out in two columns, filled row by row.
 *
 * Rendered as a plain [Column], not a lazy list: the home screen scrolls as a whole, and a
 * nested vertical lazy list inside it isn't allowed. The screen decides how many [songs] to pass.
 * Has no outer padding.
 */
@Composable
fun HomeMostPlayed(
    variant: HomeMostPlayedVariant,
    songs: List<MostPlayedSong>,
    onSongClick: (MostPlayedSong) -> Unit,
    onPlayClick: (MostPlayedSong) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            text = "Most played songs",
            color = SonoraColors.Text,
            fontSize = variant.headingSize,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(variant.rowSpacing)) {
            songs.chunked(variant.columns).forEach { rowSongs ->
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    rowSongs.forEach { song ->
                        SongRow(
                            variant = variant,
                            song = song,
                            onClick = { onSongClick(song) },
                            onPlayClick = { onPlayClick(song) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Keep the last, incomplete row aligned to the grid.
                    repeat(variant.columns - rowSongs.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun SongRow(
    variant: HomeMostPlayedVariant,
    song: MostPlayedSong,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(song.artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(variant.coverSize)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(variant.coverGap))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = SonoraColors.Text,
                fontSize = variant.titleSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = song.artist,
                color = SonoraColors.Muted,
                fontSize = variant.artistSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = formatDuration(song.durationSeconds),
            color = SonoraColors.Muted,
            fontSize = variant.durationSize,
            fontFamily = FontFamily.Monospace,
        )
        Spacer(Modifier.width(4.dp))
        // 40dp touch target around the small play glyph.
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = "Play ${song.title}", onClick = onPlayClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_play),
                contentDescription = "Play ${song.title}",
                tint = SonoraColors.Muted,
                modifier = Modifier.size(variant.playIconSize),
            )
        }
    }
}

// region Previews — widths are the section's content width in each Pencil frame.

@Composable
private fun MostPlayedPreview(windowSize: SonoraWindowSize, width: Dp, count: Int) {
    Box(Modifier.background(SonoraColors.Background).padding(20.dp)) {
        HomeMostPlayed(
            variant = windowSize.homeMostPlayedVariant(),
            songs = SampleMostPlayedSongs.take(count),
            onSongClick = {},
            onPlayClick = {},
            modifier = Modifier.width(width),
        )
    }
}

@Preview
@Composable
private fun HomeMostPlayedCompactPreview() = MostPlayedPreview(SonoraWindowSize.Compact, 352.dp, 2)

@Preview
@Composable
private fun HomeMostPlayedFoldablePreview() = MostPlayedPreview(SonoraWindowSize.FoldableUnfolded, 320.dp, 6)

@Preview
@Composable
private fun HomeMostPlayedMediumPreview() = MostPlayedPreview(SonoraWindowSize.Medium, 572.dp, 5)

@Preview
@Composable
private fun HomeMostPlayedExpandedPreview() = MostPlayedPreview(SonoraWindowSize.Expanded, 484.dp, 6)

@Preview
@Composable
private fun HomeMostPlayedLargePreview() = MostPlayedPreview(SonoraWindowSize.Large, 760.dp, 6)

@Preview
@Composable
private fun HomeMostPlayedExtraLargePreview() = MostPlayedPreview(SonoraWindowSize.ExtraLarge, 1000.dp, 8)

// endregion
