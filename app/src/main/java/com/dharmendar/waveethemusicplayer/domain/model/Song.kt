package com.dharmendar.waveethemusicplayer.domain.model

import android.net.Uri

//data class Song(
//    val id: String,
//    val title: String,
//    val artist: String,
//    val album: String,
//    val durationMs: Long,
//    val artworkUri: String? = null,
//    val playCount: Int = 0,
//    val isFavorite: Boolean = false,
//    val addedDateText: String? = null,
//    val audioQuality: String? = null,
//    val relativeTime: String? = null
//)


data class Audio(
    val id: Long,
    val uri: Uri? = null,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val artworkUri: Uri? = null,
    val playCount: Int = 0,
    val isFavorite: Boolean = false,
    val addedDateText: String? = null,
    val audioQuality: String? = null,
    val relativeTime: String? = null
)
