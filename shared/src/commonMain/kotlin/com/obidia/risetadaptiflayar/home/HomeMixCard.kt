package com.obidia.risetadaptiflayar.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import kotlin.math.min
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
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.ic_play
import risetadaptiflayar.shared.generated.resources.img_night_drive

/** Data shown by [HomeMixCard]. */
data class HomeMix(
    val eyebrow: String,
    val title: String,
    val description: String,
    val artwork: DrawableResource,
)

val SampleHomeMix = HomeMix(
    eyebrow = "MADE FOR YOUR EVENING",
    title = "Night drive",
    description = "A softer soundtrack for the way home.",
    artwork = Res.drawable.img_night_drive,
)

/** Mix card sizes drawn in `sonora-music-app.pen`, one per window size class. */
enum class HomeMixCardVariant(
    internal val height: Dp,
    internal val padding: Dp,
    internal val titleSize: TextUnit,
    internal val descriptionSize: TextUnit,
    internal val descriptionMaxWidth: Dp,
    internal val playSize: Dp,
) {
    /** Compact & foldable: 176 high, artwork ≈ half the card. */
    Compact(176.dp, 16.dp, 23.sp, 12.sp, 152.dp, 40.dp),

    /** Medium: 192 high. */
    Medium(192.dp, 20.dp, 27.sp, 13.sp, 212.dp, 44.dp),

    /** Expanded: 196 high, shorter copy on one line. */
    Expanded(196.dp, 20.dp, 25.sp, 12.sp, 232.dp, 40.dp),

    /** Large: 220 high, square artwork. */
    Large(220.dp, 24.dp, 30.sp, 13.sp, 260.dp, 44.dp),

    /** Extra large: 220 high, wide artwork. */
    ExtraLarge(220.dp, 24.dp, 31.sp, 13.sp, 292.dp, 44.dp),
}

fun SonoraWindowSize.homeMixCardVariant(): HomeMixCardVariant = when (this) {
    SonoraWindowSize.Compact,
    SonoraWindowSize.UnfoldBookPosture,
    SonoraWindowSize.UnfoldTablePosture -> HomeMixCardVariant.Compact
    SonoraWindowSize.Medium -> HomeMixCardVariant.Medium
    SonoraWindowSize.Expanded -> HomeMixCardVariant.Expanded
    SonoraWindowSize.Large -> HomeMixCardVariant.Large
    SonoraWindowSize.ExtraLarge -> HomeMixCardVariant.ExtraLarge
}

/**
 * Featured mix card ("Made for your evening"): copy + play button on a green gradient,
 * artwork filling the right edge.
 *
 * Fills the width it's given; the artwork keeps the design width but never takes more than
 * half the card, so the copy always has room. Has no outer padding.
 */
@Composable
fun HomeMixCard(
    variant: HomeMixCardVariant,
    mix: HomeMix,
    onPlayClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(variant.height)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(SonoraColors.MixGradientStart, SonoraColors.MixGradientEnd),
                ),
            )
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .fillMaxHeight()
                .padding(variant.padding),
        ) {
            Text(
                text = mix.eyebrow,
                color = SonoraColors.Accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = mix.title,
                color = SonoraColors.Text,
                fontSize = variant.titleSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = mix.description,
                color = SonoraColors.TextSoft,
                fontSize = variant.descriptionSize,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = variant.descriptionMaxWidth),
            )
            Spacer(Modifier.weight(1f))
            PlayButton(size = variant.playSize, onClick = onPlayClick)
        }
        Image(
            painter = painterResource(mix.artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
        )
    }
}

@Composable
private fun PlayButton(size: Dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(SonoraColors.Accent)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_play),
            contentDescription = "Play",
            tint = SonoraColors.OnAccent,
            modifier = Modifier.size(20.dp),
        )
    }
}

// region Previews — widths are the card's content width in each Pencil frame.

@Composable
    private fun MixPreview(windowSize: SonoraWindowSize, width: Dp) {
    Box(Modifier.background(SonoraColors.Background).padding(20.dp)) {
        HomeMixCard(
            variant = windowSize.homeMixCardVariant(),
            mix = SampleHomeMix,
            onPlayClick = {},
            onClick = {},
            modifier = Modifier.width(width),
        )
    }
}

@Preview
@Composable
private fun HomeMixCompactPreview() = MixPreview(SonoraWindowSize.Compact, 352.dp)

@Preview
@Composable
private fun HomeMixFoldablePreview() = MixPreview(SonoraWindowSize.UnfoldBookPosture, 320.dp)

@Preview
@Composable
private fun HomeMixMediumPreview() = MixPreview(SonoraWindowSize.Medium, 572.dp)

@Preview
@Composable
private fun HomeMixExpandedPreview() = MixPreview(SonoraWindowSize.Expanded, 484.dp)

@Preview
@Composable
private fun HomeMixLargePreview() = MixPreview(SonoraWindowSize.Large, 760.dp)

@Preview
@Composable
private fun HomeMixExtraLargePreview() = MixPreview(SonoraWindowSize.ExtraLarge, 1012.dp)

// endregion
