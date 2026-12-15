package com.obidia.risetadaptiflayar.home.component.player

import org.jetbrains.compose.resources.DrawableResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.img_afterglow
import risetadaptiflayar.shared.generated.resources.img_blue_hour
import risetadaptiflayar.shared.generated.resources.img_night_drive

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val artwork: DrawableResource,
)

data class PlayerUiState(
    val track: Track,
    val queue: List<Track>,
    val isPlaying: Boolean = true,
    val isLiked: Boolean = true,
    val isShuffle: Boolean = false,
    val isRepeat: Boolean = false,
    val elapsedSeconds: Int = 0,
) {
    val progress: Float
        get() = if (track.durationSeconds <= 0) 0f
        else (elapsedSeconds.toFloat() / track.durationSeconds).coerceIn(0f, 1f)
}


fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

val SamplePlayerState = PlayerUiState(
    track = Track("blue-hour", "Blue hour", "Luna Vale", "Blue hour", 222, Res.drawable.img_blue_hour),
    queue = listOf(
        Track("afterglow", "Afterglow", "Milo Grey", "Afterglow", 248, Res.drawable.img_afterglow),
        Track("northern-lights", "Northern lights", "Ari Sol", "Soft focus", 206, Res.drawable.img_night_drive),
        Track("weightless", "Weightless", "June Park", "Weightless", 242, Res.drawable.img_blue_hour),
        Track("slow-motion", "Slow motion", "Nia Reed", "Slow motion", 227, Res.drawable.img_afterglow),
    ),
    isPlaying = true,
    isLiked = true,
    elapsedSeconds = 86,
)
