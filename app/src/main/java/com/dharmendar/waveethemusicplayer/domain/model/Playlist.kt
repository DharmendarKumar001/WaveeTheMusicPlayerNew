package com.dharmendar.waveethemusicplayer.domain.model

data class Playlist(
    val id: String,
    val title: String,
    val trackCount: Int,
    val artworkUri: String? = null,
    val isFavorite: Boolean = false,
    val qualityTag: String? = null,
    val isAutoSync: Boolean = false,
    val subtitle: String? = null
)
