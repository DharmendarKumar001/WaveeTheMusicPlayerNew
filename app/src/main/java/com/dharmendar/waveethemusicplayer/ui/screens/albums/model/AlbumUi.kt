package com.dharmendar.waveethemusicplayer.ui.screens.albums.model

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Album

@Immutable
data class AlbumUi(
    val id: String,
    val title: String,
    val artist: String,
    val year: String,
    val trackCount: Int,
    val subtitleFormatted: String = "$year • $trackCount Tracks",
    val artworkUri: String? = null,
    val isGenericArtwork: Boolean = false
)

fun Album.toUi(): AlbumUi = AlbumUi(
    id = id,
    title = title,
    artist = artist,
    year = year,
    trackCount = trackCount,
    subtitleFormatted = "$year • $trackCount Tracks",
    artworkUri = artworkUri,
    isGenericArtwork = isGenericArtwork
)
