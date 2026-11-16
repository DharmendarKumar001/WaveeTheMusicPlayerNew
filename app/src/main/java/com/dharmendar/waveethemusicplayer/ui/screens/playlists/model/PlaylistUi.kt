package com.dharmendar.waveethemusicplayer.ui.screens.playlists.model

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Playlist

@Immutable
data class PlaylistUi(
    val id: String,
    val title: String,
    val trackCount: Int,
    val trackCountFormatted: String = "$trackCount tracks",
    val artworkUri: String? = null,
    val isFavorite: Boolean = false,
    val qualityTag: String? = null,
    val isAutoSync: Boolean = false,
    val subtitle: String? = null
)

fun Playlist.toUi(): PlaylistUi {
    val subtitleText = subtitle ?: "$trackCount tracks"
    return PlaylistUi(
        id = id,
        title = title,
        trackCount = trackCount,
        trackCountFormatted = subtitleText,
        artworkUri = artworkUri,
        isFavorite = isFavorite,
        qualityTag = qualityTag,
        isAutoSync = isAutoSync,
        subtitle = subtitle
    )
}
