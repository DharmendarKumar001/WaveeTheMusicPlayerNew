package com.dharmendar.waveethemusicplayer.data.source.model

import android.net.Uri

data class MediaStoreAudio(
    val id: Long,
    val title: String,
    val albumName: String,
    val album: Long,
    val uri: Uri,
    val duration: Long,
    val size: Long,
    val dateAdded: Long,
    val mimeType: String,
    val artist: String,
    val thumbnail: Uri
)
