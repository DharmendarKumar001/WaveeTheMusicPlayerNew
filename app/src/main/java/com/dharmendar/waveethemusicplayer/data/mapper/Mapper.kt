package com.dharmendar.waveethemusicplayer.data.mapper

import com.dharmendar.waveethemusicplayer.data.source.model.MediaStoreAudio
import com.dharmendar.waveethemusicplayer.domain.model.Audio

fun MediaStoreAudio.toDomain() = Audio(
    id = id,
    title = title,
    artist = artist,
    album = albumName,
    durationMs = duration,
    uri = uri,
    artworkUri = thumbnail
)

