package com.dharmendar.waveethemusicplayer.domain.repository

import com.dharmendar.waveethemusicplayer.domain.model.Album
import com.dharmendar.waveethemusicplayer.domain.model.Artist
import com.dharmendar.waveethemusicplayer.domain.model.Playlist
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun getLastAddedSongs(): Flow<List<Audio>>
    fun getFavoriteSongs(): Flow<List<Audio>>
    fun getMostPlayedSongs(): Flow<List<Audio>>
    fun getRecentlyPlayedSongs(): Flow<List<Audio>>
    fun getAllSongs(sortOrder: SortOrder = SortOrder.TITLE_ASC): Flow<List<Audio>>
    fun getPlaylists(): Flow<List<Playlist>>
    fun getArtists(sortOrder: SortOrder = SortOrder.TITLE_ASC): Flow<List<Artist>>
    fun getAlbums(sortOrder: SortOrder = SortOrder.TITLE_ASC): Flow<List<Album>>
    fun getArtistById(artistId: String, sortOrder: SortOrder): Flow<Artist?>
    fun getSongsByArtist(artistName: String, sortOrder: SortOrder): Flow<List<Audio>>
    fun getAlbumById(albumId: String, sortOrder: SortOrder): Flow<Album?>
    fun getSongsByAlbum(albumName: String, sortOrder: SortOrder): Flow<List<Audio>>
}
