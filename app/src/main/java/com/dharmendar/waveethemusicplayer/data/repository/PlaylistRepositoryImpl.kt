package com.dharmendar.waveethemusicplayer.data.repository
//
//import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistDao
//import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity
//import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistSongEntity
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.catch
//import kotlinx.coroutines.flow.map
//import javax.inject.Inject
//
//class PlaylistRepositoryImpl @Inject constructor(
//    private val playlistDao: PlaylistDao
//) {
//    fun observePlaylists(): Flow<Result<List<PlaylistEntity>>> {
//        return playlistDao.observeAllPlaylists()
//            .map { playlists ->
//                Result.success(playlists)
//            }.catch { exception ->
//               emit( Result.failure(exception))
//            }
//    }
//
//    suspend fun insertPlaylist(
//        playlist: PlaylistEntity
//    ): Result<Unit> {
//
//        return try {
//            playlistDao.insertPlaylist(playlist)
//            Result.success(Unit)
//
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    suspend fun deletePlaylist(
//        playlist: PlaylistEntity
//    ): Result<Unit> {
//
//        return try {
//            playlistDao.deletePlaylist(playlist)
//            Result.success(Unit)
//
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    suspend fun insertSongIntoPlaylist(
//        playlistSongEntity: PlaylistSongEntity
//    ){
//        playlistDao.insertSongToPlaylist(playlistSongEntity)
//    }
//
//    fun observeSongInPlaylist(playlistId: Int): Flow<List<PlaylistSongEntity>>{
//        return playlistDao.observePlaylistSongs(playlistId)
//    }
//}