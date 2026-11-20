package com.dharmendar.waveethemusicplayer.domain.model

import android.net.Uri

data class Playlist(
    val id: String,
    val title: String,
    val trackCount: Int = 0,
    val artworkUri: Uri? = null,
    val list: List<Audio> = emptyList(),
    val isFavorite: Boolean = false,
)
