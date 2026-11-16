package com.dharmendar.waveethemusicplayer.domain.repository

import com.dharmendar.waveethemusicplayer.domain.model.Album
import com.dharmendar.waveethemusicplayer.domain.model.Artist
import com.dharmendar.waveethemusicplayer.domain.model.Playlist
import com.dharmendar.waveethemusicplayer.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun getLastAddedSongs(): Flow<List<Song>>
    fun getFavoriteSongs(): Flow<List<Song>>
    fun getMostPlayedSongs(): Flow<List<Song>>
    fun getRecentlyPlayedSongs(): Flow<List<Song>>
    fun getAllSongs(): Flow<List<Song>>
    fun getPlaylists(): Flow<List<Playlist>>
    fun getArtists(): Flow<List<Artist>>
    fun getAlbums(): Flow<List<Album>>
    fun getArtistById(artistId: String): Flow<Artist?>
    fun getSongsByArtist(artistName: String): Flow<List<Song>>
}
