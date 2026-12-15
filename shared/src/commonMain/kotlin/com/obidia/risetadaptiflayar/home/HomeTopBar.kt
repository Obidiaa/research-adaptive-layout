package com.obidia.risetadaptiflayar.home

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import org.jetbrains.compose.resources.painterResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.ic_search
import risetadaptiflayar.shared.generated.resources.ic_user_round

/** Top bar variants drawn in `sonora-music-app.pen`, one per window size class. */
enum class HomeTopBarVariant {
    /** Compact & foldable: wordmark + avatar, full-width search, greeting below. */
    Stacked,

    /** Medium: greeting + subtitle next to a compact search. */
    Row,

    /** Expanded: greeting above a search field. */
    HeadingAboveSearch,

    /** Large: greeting next to search + avatar. */
    RowWithAvatar,

    /** Extra large: greeting + note next to search + avatar. */
    RowWithAvatarAndNote,
}

fun SonoraWindowSize.homeTopBarVariant(): HomeTopBarVariant = when (this) {
    SonoraWindowSize.Compact,
    SonoraWindowSize.UnfoldBookPosture,
    SonoraWindowSize.UnfoldTablePosture -> HomeTopBarVariant.Stacked
    SonoraWindowSize.Medium -> HomeTopBarVariant.Row
    SonoraWindowSize.Expanded -> HomeTopBarVariant.HeadingAboveSearch
    SonoraWindowSize.Large -> HomeTopBarVariant.RowWithAvatar
    SonoraWindowSize.ExtraLarge -> HomeTopBarVariant.RowWithAvatarAndNote
}

private const val HintShort = "Search your music"
private const val HintLong = "Search songs, artists, albums"

/**
 * Home screen header: greeting, search entry point and (on some sizes) wordmark / profile avatar.
 *
 * Has no outer padding; the screen supplies content padding.
 * The [variant] is chosen at screen level via [SonoraWindowSize.homeTopBarVariant].
 */
@Composable
fun HomeTopBar(
    variant: HomeTopBarVariant,
    userName: String,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (variant) {
        HomeTopBarVariant.Stacked -> StackedTopBar(userName, onSearchClick, onProfileClick, modifier)

        HomeTopBarVariant.HeadingAboveSearch -> Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Greeting(userName, fontSize = 25.sp)
            SearchPill(
                hint = HintLong,
                onClick = onSearchClick,
                modifier = Modifier.fillMaxWidth().widthIn(max = 484.dp),
            )
        }

        HomeTopBarVariant.Row -> RowTopBar(
            userName = userName,
            greetingSize = 25.sp,
            supportingText = "Find a little more of what you love.",
            searchHint = HintShort,
            searchMaxWidth = 256.dp,
            showAvatar = false,
            onSearchClick = onSearchClick,
            onProfileClick = onProfileClick,
            modifier = modifier,
        )

        HomeTopBarVariant.RowWithAvatar -> RowTopBar(
            userName = userName,
            greetingSize = 25.sp,
            supportingText = null,
            searchHint = HintShort,
            searchMaxWidth = 384.dp,
            showAvatar = true,
            onSearchClick = onSearchClick,
            onProfileClick = onProfileClick,
            modifier = modifier,
        )

        HomeTopBarVariant.RowWithAvatarAndNote -> RowTopBar(
            userName = userName,
            greetingSize = 27.sp,
            supportingText = "Your music, picked for the moment.",
            searchHint = HintLong,
            searchMaxWidth = 408.dp,
            showAvatar = true,
            onSearchClick = onSearchClick,
            onProfileClick = onProfileClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun StackedTopBar(
    userName: String,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "sonora",
                color = SonoraColors.Text,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            ProfileAvatar(iconSize = 24.dp, onClick = onProfileClick)
        }
        Spacer(Modifier.height(12.dp))
        SearchPill(
            hint = "Songs, artists, albums",
            onClick = onSearchClick,
            height = 48.dp,
            cornerRadius = 16.dp,
            hintSize = 14.sp,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Greeting(userName, fontSize = 20.sp)
    }
}

@Composable
private fun RowTopBar(
    userName: String,
    greetingSize: TextUnit,
    supportingText: String?,
    searchHint: String,
    searchMaxWidth: Dp,
    showAvatar: Boolean,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Greeting(userName, fontSize = greetingSize)
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    color = SonoraColors.Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(24.dp))
        SearchPill(
            hint = searchHint,
            onClick = onSearchClick,
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = searchMaxWidth)
                .fillMaxWidth(),
        )
        if (showAvatar) {
            Spacer(Modifier.width(12.dp))
            ProfileAvatar(iconSize = 20.dp, onClick = onProfileClick)
        }
    }
}

@Composable
private fun Greeting(userName: String, fontSize: TextUnit, modifier: Modifier = Modifier) {
    Text(
        text = "Good evening, $userName",
        color = SonoraColors.Text,
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Search entry point; opens the search screen (not an inline text field yet). */
@Composable
private fun SearchPill(
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    hintSize: TextUnit = 12.sp,
) {
    Row(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(SonoraColors.Surface)
            .clickable(role = Role.Button, onClickLabel = "Search", onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_search),
            contentDescription = null,
            tint = SonoraColors.Muted,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = hint,
            color = SonoraColors.Muted,
            fontSize = hintSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProfileAvatar(iconSize: Dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(SonoraColors.Line)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_user_round),
            contentDescription = "Profile",
            tint = SonoraColors.Text,
            modifier = Modifier.size(iconSize),
        )
    }
}

// region Previews — widths are the top bar's content width in each Pencil frame.

@Composable
private fun TopBarPreview(windowSize: SonoraWindowSize, width: Dp) {
    Box(
        Modifier
            .background(SonoraColors.Background)
            .padding(vertical = 16.dp, horizontal = 20.dp),
    ) {
        HomeTopBar(
            variant = windowSize.homeTopBarVariant(),
            userName = "Maya",
            onSearchClick = {},
            onProfileClick = {},
            modifier = Modifier.width(width),
        )
    }
}

@Preview
@Composable
private fun HomeTopBarCompactPreview() = TopBarPreview(SonoraWindowSize.Compact, 352.dp)

@Preview
@Composable
private fun HomeTopBarFoldablePreview() = TopBarPreview(SonoraWindowSize.UnfoldBookPosture, 320.dp)

@Preview
@Composable
private fun HomeTopBarMediumPreview() = TopBarPreview(SonoraWindowSize.Medium, 572.dp)

@Preview
@Composable
private fun HomeTopBarExpandedPreview() = TopBarPreview(SonoraWindowSize.Expanded, 484.dp)

@Preview
@Composable
private fun HomeTopBarLargePreview() = TopBarPreview(SonoraWindowSize.Large, 776.dp)

@Preview
@Composable
private fun HomeTopBarExtraLargePreview() = TopBarPreview(SonoraWindowSize.ExtraLarge, 1012.dp)

// endregion
