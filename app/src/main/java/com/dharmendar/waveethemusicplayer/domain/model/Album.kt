package com.dharmendar.waveethemusicplayer.domain.model

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val year: String,
    val trackCount: Int,
    val artworkUri: String? = null,
    val isGenericArtwork: Boolean = false
)
