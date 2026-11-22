package com.dharmendar.waveethemusicplayer.data.local.room.playlist

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY playlistName ASC")
    fun observePlaylistsTitleAsc(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists ORDER BY playlistName DESC")
    fun observePlaylistsTitleDesc(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists ORDER BY addedAtTimestamp ASC")
    fun observePlaylistsDateAsc(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists ORDER BY addedAtTimestamp DESC")
    fun observePlaylistsDateDesc(): Flow<List<PlaylistEntity>>

    fun observeAllPlaylists(sortOrder: SortOrder = SortOrder.TITLE_ASC): Flow<List<PlaylistEntity>> {
        return when (sortOrder) {
            SortOrder.TITLE_ASC -> observePlaylistsTitleAsc()
            SortOrder.TITLE_DESC -> observePlaylistsTitleDesc()
            SortOrder.DATE_ADDED_ASC -> observePlaylistsDateAsc()
            SortOrder.DATE_ADDED_DESC -> observePlaylistsDateDesc()
        }
    }

    @Query("SELECT * FROM playlists WHERE id = :playlistId ")
    suspend fun getPlaylistById(playlistId: Int): PlaylistEntity?

//    @Query("SELECT * FROM playlists WHERE id = :playlistId Order By playlistName ASC")
//    suspend fun getPlaylistByIdNameAsc(playlistId: Int): PlaylistEntity?
//
//    @Query("SELECT * FROM playlists WHERE id = :playlistId Order By playlistName DESC")
//    suspend fun getPlaylistByIdNameDesc(playlistId: Int): PlaylistEntity?
//
//    @Query("SELECT * FROM playlists WHERE id = :playlistId Order By addedAtTimestamp ASC")
//    suspend fun getPlaylistByIdDateAsc(playlistId: Int): PlaylistEntity?
//
//    @Query("SELECT * FROM playlists WHERE id = :playlistId Order By addedAtTimestamp DESC")
//    suspend fun getPlaylistByIdDateDesc(playlistId: Int): PlaylistEntity?
//
//    suspend fun getPlaylistById(playlistId: Int, sortOrder: SortOrder = SortOrder.TITLE_ASC): PlaylistEntity?{
//        return when(sortOrder){
//            SortOrder.TITLE_ASC -> getPlaylistByIdNameAsc(playlistId)
//            SortOrder.TITLE_DESC -> getPlaylistByIdNameDesc(playlistId)
//            SortOrder.DATE_ADDED_ASC ->  getPlaylistByIdDateAsc(playlistId)
//            SortOrder.DATE_ADDED_DESC -> getPlaylistByIdDateDesc(playlistId)
//        }
//    }
}