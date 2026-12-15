package com.obidia.risetadaptiflayar.home.component.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obidia.risetadaptiflayar.materialdesign.SonoraColors
import org.jetbrains.compose.resources.painterResource

/**
 * Upright half of the tabletop posture (frame "Foldable phone · tabletop posture",
 * node "Upright display · Now playing"): "NOW PLAYING" label and a centered 280dp artwork
 * with the track title and artist over a bottom gradient.
 */
@Composable
fun TabletopArtwork(track: Track, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(SonoraColors.Background)) {
        Text(
            text = "NOW PLAYING",
            color = SonoraColors.Accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 56.dp, top = 32.dp),
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(280.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Image(
                painter = painterResource(track.artwork),
                contentDescription = "${track.title} artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to SonoraColors.HingeSeam.copy(alpha = 0f),
                            0.28f to SonoraColors.HingeSeam.copy(alpha = 0x60 / 255f),
                            1f to SonoraColors.HingeSeam.copy(alpha = 0xF0 / 255f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = track.title,
                    color = SonoraColors.Text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    color = SonoraColors.Muted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(widthDp = 840, heightDp = 472)
@Composable
private fun TabletopArtworkPreview() = TabletopArtwork(SamplePlayerState.track)
