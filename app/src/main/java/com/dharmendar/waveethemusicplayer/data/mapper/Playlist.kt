package com.dharmendar.waveethemusicplayer.data.mapper

import android.net.Uri
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.Playlist

fun PlaylistEntity.toPlaylist(artworkUri: Uri? = null, audios: List<Audio>): Playlist = Playlist(
    id = "$id",
    title = playlistName,
    list = audios,
    artworkUri = artworkUri,
    trackCount = audios.size,
    isFavorite = false
)

//
//fun PlaylistSongEntity.toAudio(): Audio
//
//fun PlaylistWithSongs.toPlaylist(): Playlist {
//    return Playlist(
//        id = ,
//        title = "",
//        artworkUri = null,
//        list = emptyList()
//    )
//}