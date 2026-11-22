package com.dharmendar.waveethemusicplayer.domain.repository

import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.Playlist
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    suspend fun insertPlaylist(playlistName: String) : Result<String>
    suspend fun insertSongIntoPlaylist(playlistId: Int, playlistName: String, audio: Audio) : Result<String>
    suspend fun insertSongsToPlaylist(playlistId: Int, playlistName: String, audios: List<Audio>) : Result<String>
    suspend fun removeSongFromPlaylist(playlistId: Int, songId: Long): Result<String>
    suspend fun updatePlaylistName(playlistId: Int, newName: String): Result<String>
    suspend fun deletePlaylist(playlistId: Int): Result<String>
    fun observePlaylists(sortOrder: SortOrder = SortOrder.TITLE_ASC): Flow<List<Playlist>>
    suspend fun getPlaylistById(playlistId: Int, sortOrder: SortOrder = SortOrder.TITLE_ASC): Result<Playlist>
}
