package com.dharmendar.waveethemusicplayer.ui.screens.home.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio

@Immutable
data class SongUi(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationFormatted: String,
    val artworkUri: Uri? = null,
    val playCount: Int = 0,
    val playCountFormatted: String = "$playCount plays",
    val isFavorite: Boolean = false,
    val isPlaying: Boolean = false,
    val addedBadge: String? = null,
    val audioQuality: String? = null,
    val relativeTime: String? = null
)

fun SongUi.toSong(): Audio{
    return Audio(
        id = id,
        title = title,
        artist = artist,
        album = album,
//        durationFormatted = durationFormatted,
        artworkUri = artworkUri,
        playCount = playCount,
//        playCountFormatted = "$playCount plays",
        isFavorite = isFavorite,
//        isPlaying = isPlaying,
//        addedBadge = addedDateText,
        audioQuality = audioQuality,
        relativeTime = relativeTime,
        uri = null,
        durationMs = 0L,
        addedDateText = ""
    )
}

fun Audio.toUi(isPlaying: Boolean = false): SongUi {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val durationFormatted = "%d:%02d".format(minutes, seconds)

    return SongUi(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationFormatted = durationFormatted,
        artworkUri = artworkUri,
        playCount = playCount,
        playCountFormatted = "$playCount plays",
        isFavorite = isFavorite,
        isPlaying = isPlaying,
        addedBadge = addedDateText,
        audioQuality = audioQuality,
        relativeTime = relativeTime
    )
}
