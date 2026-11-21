package com.dharmendar.waveethemusicplayer.ui.screens.playlists.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.Playlist

@Immutable
data class PlaylistUi(
    val id: String,
    val title: String,
    val trackCount: Int = 0,
    val trackCountFormatted: String = "$trackCount tracks",
    val audios: List<Audio>,
    val artworkUri: Uri? = null,
    val isFavorite: Boolean = false,
    val qualityTag: String? = null,
    val isAutoSync: Boolean = false,
    val subtitle: String? = null
)

fun Playlist.toUi(): PlaylistUi {
    val subtitleText = if (trackCount == 1) "1 track" else "$trackCount tracks"
    return PlaylistUi(
        id = id,
        title = title,
        trackCount = trackCount,
        audios = list,
        trackCountFormatted = subtitleText,
        artworkUri = artworkUri,
        isFavorite = isFavorite,
        subtitle = subtitleText
    )
}

@Immutable
data class PlaylistDetailUi(
    val id: String,
    val title: String,
    val trackCount: Int = 0,
    val trackCountFormatted: String = "$trackCount tracks",
    val artworkUri: Uri? = null,
    val isFavorite: Boolean = false,
)

fun Playlist.toPlaylistDetailUi(): PlaylistDetailUi {
    return PlaylistDetailUi(
        id = id,
        title = title,
        trackCount = trackCount,
        artworkUri = artworkUri,
        isFavorite = isFavorite,
    )
}
