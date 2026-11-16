package com.dharmendar.waveethemusicplayer.domain.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val artworkUri: String? = null,
    val playCount: Int = 0,
    val isFavorite: Boolean = false,
    val addedDateText: String? = null,
    val audioQuality: String? = null,
    val relativeTime: String? = null
)
