package com.dharmendar.waveethemusicplayer.data.local.room.playlist

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    // -------------------------------
    // PLAYLIST CRUD
    // -------------------------------

    // Insert playlist
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlaylist(
        playlist: PlaylistEntity
    ): Long


    // Update playlist
    @Update
    suspend fun updatePlaylist(
        playlist: PlaylistEntity
    )


    // Delete playlist
    // Associated songs are automatically deleted
    // because of ForeignKey.CASCADE
    @Delete
    suspend fun deletePlaylist(
        playlist: PlaylistEntity
    )


    // Delete playlist by ID
    @Query("""DELETE FROM playlists WHERE id = :playlistId""")
    suspend fun deletePlaylistById(
        playlistId: Int
    )


    // Observe all playlists
    @Query("""
        SELECT * FROM playlists
        ORDER BY addedAtTimestamp DESC
    """)
    fun observeAllPlaylists(): Flow<List<PlaylistEntity>>


    // Get playlist by ID
    @Query("""
        SELECT * FROM playlists
        WHERE id = :playlistId
    """)
    suspend fun getPlaylistById(
        playlistId: Int
    ): PlaylistEntity?


    // Observe playlist by ID
    @Query("""
        SELECT * FROM playlists
        WHERE id = :playlistId
    """)
    fun observePlaylistById(
        playlistId: Int
    ): Flow<PlaylistEntity?>


    // Observe playlist with its songs
    @Transaction
    @Query("""
        SELECT * FROM playlists
        WHERE id = :playlistId
    """)
    fun observePlaylistWithSongs(
        playlistId: Int
    ): Flow<PlaylistWithSongs?>


    // Observe all playlists with their songs
    @Transaction
    @Query("SELECT * FROM playlists")
    fun observeAllPlaylistsWithSongs():
            Flow<List<PlaylistWithSongs>>


    // -------------------------------
    // PLAYLIST SONG OPERATIONS
    // -------------------------------

//     Add song to playlist
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongToPlaylist(
        playlistSong: PlaylistSongEntity
    ): Long


    // Add multiple songs
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongsToPlaylist(
        songs: List<PlaylistSongEntity>
    ): List<Long>


    // Remove song from playlist
//    @Query("""
//        DELETE FROM playlist_songs
//        WHERE playlistId = :playlistId
//        AND musicId = :musicId
//    """)
//    suspend fun removeSongFromPlaylist(
//        playlistId: Int,
//        musicId: Int
//    )


    // Remove all songs from playlist
//    @Query("""
//        DELETE FROM playlist_songs
//        WHERE playlistId = :playlistId
//    """)
//    suspend fun clearPlaylist(
//        playlistId: Int
//    )


    // Observe all songs in a playlist
    @Query("SELECT * FROM playlists_songs WHERE playlistId = :playlistId ORDER BY addedAtTimestamp ASC")
    fun observePlaylistSongs(
        playlistId: Int
    ): Flow<List<PlaylistSongEntity>>


    // Get all songs in a playlist
    @Query("""
        SELECT * FROM playlists_songs
        WHERE playlistId = :playlistId
        ORDER BY addedAtTimestamp ASC
    """)
    suspend fun getPlaylistSongs(
        playlistId: Int
    ): List<PlaylistSongEntity>


    // Count songs in playlist
    @Query("""
        SELECT COUNT(*) FROM playlists_songs
        WHERE playlistId = :playlistId
    """)
    fun observePlaylistSongCount(
        playlistId: Int
    ): Flow<Int>


//    // Update song position
//    @Query("""
//        UPDATE playlist_songs
//        SET position = :newPosition
//        WHERE playlistId = :playlistId
//        AND musicId = :musicId
//    """)
//    suspend fun updateSongPosition(
//        playlistId: Int,
//        musicId: Int,
//        newPosition: Int
//    )
}