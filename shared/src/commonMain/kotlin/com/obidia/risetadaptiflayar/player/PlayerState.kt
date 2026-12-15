package com.obidia.risetadaptiflayar.player

import org.jetbrains.compose.resources.DrawableResource
import risetadaptiflayar.shared.generated.resources.Res
import risetadaptiflayar.shared.generated.resources.img_afterglow
import risetadaptiflayar.shared.generated.resources.img_blue_hour
import risetadaptiflayar.shared.generated.resources.img_night_drive

/** A playable track, as shown by the mini player, the now playing panel and its queue. */
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val artwork: DrawableResource,
)

/**
 * UI-only player state: nothing actually plays, the controls just flip these flags.
 * [elapsedSeconds] is static (no ticking clock).
 */
data class PlayerUiState(
    val track: Track,
    val queue: List<Track>,
    val isPlaying: Boolean = true,
    val isLiked: Boolean = true,
    val isShuffle: Boolean = false,
    val isRepeat: Boolean = false,
    val elapsedSeconds: Int = 0,
) {
    /** 0f..1f share of the track that has played. */
    val progress: Float
        get() = if (track.durationSeconds <= 0) 0f
        else (elapsedSeconds.toFloat() / track.durationSeconds).coerceIn(0f, 1f)
}

fun PlayerUiState.togglePlay(): PlayerUiState = copy(isPlaying = !isPlaying)
fun PlayerUiState.toggleLike(): PlayerUiState = copy(isLiked = !isLiked)
fun PlayerUiState.toggleShuffle(): PlayerUiState = copy(isShuffle = !isShuffle)
fun PlayerUiState.toggleRepeat(): PlayerUiState = copy(isRepeat = !isRepeat)

/** Plays the first queued track; the current one goes to the back of the queue. */
fun PlayerUiState.skipNext(): PlayerUiState {
    if (queue.isEmpty()) return copy(elapsedSeconds = 0)
    return copy(track = queue.first(), queue = queue.drop(1) + track, elapsedSeconds = 0, isLiked = false)
}

/** Plays the last queued track; the current one goes to the front of the queue. */
fun PlayerUiState.skipPrevious(): PlayerUiState {
    if (queue.isEmpty()) return copy(elapsedSeconds = 0)
    return copy(track = queue.last(), queue = listOf(track) + queue.dropLast(1), elapsedSeconds = 0, isLiked = false)
}

/** Callbacks for every player control, bundled so composables take a single parameter. */
class PlayerActions(
    val onPlayPause: () -> Unit = {},
    val onLike: () -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onNext: () -> Unit = {},
    val onShuffle: () -> Unit = {},
    val onRepeat: () -> Unit = {},
    val onQueueClick: () -> Unit = {},
    /** Tapping the mini player body. No full-screen player exists yet. */
    val onOpen: () -> Unit = {},
    val onQueueTrackClick: (Track) -> Unit = {},
)

/** "3:26" style duration. */
fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

/** The "Blue hour" state drawn in every frame of `sonora-music-app.pen`. */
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
