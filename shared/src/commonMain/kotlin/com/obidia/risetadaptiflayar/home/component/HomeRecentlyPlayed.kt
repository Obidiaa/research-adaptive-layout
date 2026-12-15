package com.obidia.risetadaptiflayar.home.component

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obidia.risetadaptiflayar.adaptive.SonoraWindowSize
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.img_afterglow
import risetadaptiflayar.shared.generated.resources.img_blue_hour
import risetadaptiflayar.shared.generated.resources.img_night_drive

/** One album/single in the "Recently played albums" carousel. */
data class RecentAlbum(
    val id: String,
    val title: String,
    val artist: String,
    /** "Album", "Single", … — shown only by [HomeRecentlyPlayedVariant.Compact]. */
    val type: String,
    val artwork: DrawableResource,
)

val SampleRecentAlbums = listOf(
    RecentAlbum("blue-hour", "Blue hour", "Luna Vale", "Album", Res.drawable.img_blue_hour),
    RecentAlbum("afterglow", "Afterglow", "Milo Grey", "Single", Res.drawable.img_afterglow),
    RecentAlbum("soft-focus", "Soft focus", "Ari Sol", "Album", Res.drawable.img_night_drive),
    RecentAlbum("weightless", "Weightless", "June Park", "Album", Res.drawable.img_blue_hour),
    RecentAlbum("northern-lights", "Northern lights", "Ari Sol", "Album", Res.drawable.img_afterglow),
    RecentAlbum("slow-motion", "Slow motion", "Nia Reed", "Single", Res.drawable.img_night_drive),
)

/** Carousel sizes drawn in `sonora-music-app.pen`, one per window size class. */
enum class HomeRecentlyPlayedVariant(
    internal val coverWidth: Dp,
    internal val coverHeight: Dp,
    internal val coverRadius: Dp,
    internal val titleTopGap: Dp,
    internal val titleSize: TextUnit,
    internal val headingSize: TextUnit,
    internal val seeAllSize: TextUnit,
    internal val showType: Boolean,
) {
    /** Compact & foldable: 120×96 covers, "Artist · Album" byline. */
    Compact(120.dp, 96.dp, 8.dp, 4.dp, 12.sp, 18.sp, 12.sp, showType = true),

    /** Medium: 160×132 covers. */
    Medium(160.dp, 132.dp, 12.dp, 12.dp, 13.sp, 19.sp, 12.sp, showType = true),

    /** Expanded: 128×112 covers (narrow content column next to the player panel). */
    Expanded(128.dp, 112.dp, 12.dp, 8.dp, 12.sp, 18.sp, 11.sp, showType = false),

    /** Large: 164×128 covers. */
    Large(164.dp, 128.dp, 12.dp, 8.dp, 12.sp, 19.sp, 11.sp, showType = false),

    /** Extra large: 176×132 covers. */
    ExtraLarge(176.dp, 132.dp, 12.dp, 12.dp, 12.sp, 19.sp, 11.sp, showType = false),
}

fun SonoraWindowSize.homeRecentlyPlayedVariant(): HomeRecentlyPlayedVariant = when (this) {
    SonoraWindowSize.Compact,
    SonoraWindowSize.UnfoldBookPosture,
    SonoraWindowSize.UnfoldTablePosture -> HomeRecentlyPlayedVariant.Compact
    SonoraWindowSize.Medium -> HomeRecentlyPlayedVariant.Medium
    SonoraWindowSize.Expanded -> HomeRecentlyPlayedVariant.Expanded
    SonoraWindowSize.Large -> HomeRecentlyPlayedVariant.Large
    SonoraWindowSize.ExtraLarge -> HomeRecentlyPlayedVariant.ExtraLarge
}

/**
 * "Recently played albums": section header with "See all" and a horizontally scrolling row
 * of album covers. The last visible cover is cut off by the edge, hinting that it scrolls.
 *
 * Has no outer padding; the screen supplies content padding.
 */
@Composable
fun HomeRecentlyPlayed(
    variant: HomeRecentlyPlayedVariant,
    albums: List<RecentAlbum>,
    onAlbumClick: (RecentAlbum) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Recently played albums",
                color = SonoraColors.Text,
                fontSize = variant.headingSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = "See all",
                color = SonoraColors.Accent,
                fontSize = variant.seeAllSize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(role = Role.Button, onClick = onSeeAllClick)
                    .padding(4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(albums, key = { it.id }) { album ->
                AlbumCard(variant, album, onClick = { onAlbumClick(album) })
            }
        }
    }
}

@Composable
private fun AlbumCard(
    variant: HomeRecentlyPlayedVariant,
    album: RecentAlbum,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(variant.coverWidth)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(
            painter = painterResource(album.artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(variant.coverWidth, variant.coverHeight)
                .clip(RoundedCornerShape(variant.coverRadius)),
        )
        Spacer(Modifier.height(variant.titleTopGap))
        Text(
            text = album.title,
            color = SonoraColors.Text,
            fontSize = variant.titleSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (variant.showType) "${album.artist} · ${album.type}" else album.artist,
            color = SonoraColors.Muted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// region Previews — widths are the section's content width in each Pencil frame.

@Composable
private fun RecentlyPlayedPreview(windowSize: SonoraWindowSize, width: Dp) {
    Box(Modifier.background(SonoraColors.Background).padding(20.dp)) {
        HomeRecentlyPlayed(
            variant = windowSize.homeRecentlyPlayedVariant(),
            albums = SampleRecentAlbums,
            onAlbumClick = {},
            onSeeAllClick = {},
            modifier = Modifier.width(width),
        )
    }
}

@Preview
@Composable
private fun HomeRecentlyPlayedCompactPreview() = RecentlyPlayedPreview(SonoraWindowSize.Compact, 352.dp)

@Preview
@Composable
private fun HomeRecentlyPlayedFoldablePreview() = RecentlyPlayedPreview(SonoraWindowSize.UnfoldBookPosture, 320.dp)

@Preview
@Composable
private fun HomeRecentlyPlayedMediumPreview() = RecentlyPlayedPreview(SonoraWindowSize.Medium, 572.dp)

@Preview
@Composable
private fun HomeRecentlyPlayedExpandedPreview() = RecentlyPlayedPreview(SonoraWindowSize.Expanded, 480.dp)

@Preview
@Composable
private fun HomeRecentlyPlayedLargePreview() = RecentlyPlayedPreview(SonoraWindowSize.Large, 760.dp)

@Preview
@Composable
private fun HomeRecentlyPlayedExtraLargePreview() = RecentlyPlayedPreview(SonoraWindowSize.ExtraLarge, 1008.dp)

// endregion
