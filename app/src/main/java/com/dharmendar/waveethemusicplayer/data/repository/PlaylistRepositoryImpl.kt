package com.dharmendar.waveethemusicplayer.data.repository

import androidx.compose.ui.text.intl.Locale
import com.dharmendar.waveethemusicplayer.common.AppError
import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistDao
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity
import com.dharmendar.waveethemusicplayer.data.mapper.toDomain
import com.dharmendar.waveethemusicplayer.data.mapper.toPlaylist
import com.dharmendar.waveethemusicplayer.data.source.MediaStoreDataSource
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.Playlist
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.PlaylistRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val mediaStoreDataSource: MediaStoreDataSource
) : PlaylistRepository {

    override suspend fun insertPlaylist(playlistName: String): Result<String> {
        return try {
            val entity = PlaylistEntity(playlistName = playlistName)
            val newPlaylistId = playlistDao.insertPlaylist(entity)
            if (newPlaylistId == -1L) {
                return Result.Error(AppError.AlreadyExists(playlistName))
            }
            Result.Success("Successfully Created: $playlistName")
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.Error(AppError.PermissionDenied)
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }

    override suspend fun insertSongIntoPlaylist(
        playlistId: Int,
        playlistName: String,
        audio: Audio
    ): Result<String> {
        return try {
            val existing = playlistDao.getPlaylistById(playlistId)
            val currentSongIds = existing?.songIds ?: emptyList()
            val updatedSongIds = if (currentSongIds.contains(audio.id)) {
                currentSongIds
            } else {
                currentSongIds + audio.id
            }

            val entity = PlaylistEntity(
                id = playlistId,
                playlistName = playlistName,
                songIds = updatedSongIds
            )

            playlistDao.updatePlaylist(entity)

            Result.Success("Song Successfully added to $playlistName")
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.Error(AppError.PermissionDenied)
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }

    override suspend fun insertSongsToPlaylist(
        playlistId: Int,
        playlistName: String,
        audios: List<Audio>
    ): Result<String> {
        return try {
            val existing = playlistDao.getPlaylistById(playlistId)
            val currentSongIds = existing?.songIds ?: emptyList()
            val newIds = audios.map { it.id }.filter { !currentSongIds.contains(it) }
            val updatedSongIds = currentSongIds + newIds

            val entity = PlaylistEntity(
                id = playlistId,
                playlistName = playlistName,
                songIds = updatedSongIds
            )

            playlistDao.updatePlaylist(entity)

            Result.Success("Selected songs successfully added to $playlistName")
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.Error(AppError.PermissionDenied)
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }

    override suspend fun removeSongFromPlaylist(playlistId: Int, songId: Long): Result<String> {
        return try {
            val existing = playlistDao.getPlaylistById(playlistId)
                ?: return Result.Error(AppError.Null)
            val updatedSongIds = existing.songIds.filter { it != songId }
            val entity = existing.copy(songIds = updatedSongIds)
            playlistDao.updatePlaylist(entity)
            Result.Success("Song removed from playlist")
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }

    override suspend fun updatePlaylistName(playlistId: Int, newName: String): Result<String> {
        return try {
            val existing = playlistDao.getPlaylistById(playlistId)
                ?: return Result.Error(AppError.Null)
            val entity = existing.copy(playlistName = newName)
            playlistDao.updatePlaylist(entity)
            Result.Success("Playlist renamed to $newName")
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }

    override suspend fun deletePlaylist(playlistId: Int): Result<String> {
        return try {
            val existing = playlistDao.getPlaylistById(playlistId)
                ?: return Result.Error(AppError.Null)
            playlistDao.deletePlaylist(existing)
            Result.Success("Playlist deleted")
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }

    override fun observePlaylists(sortOrder: SortOrder): Flow<List<Playlist>> {
        return playlistDao.observeAllPlaylists(sortOrder).map { playlistEntities ->
            val audios = mediaStoreDataSource.queryMediaStore().map { it.toDomain() }
            val audioMap = audios.associateBy { it.id }

            playlistEntities.map { playlistEntity ->
                val playlistSongs = playlistEntity.songIds.mapNotNull { audioMap[it] }
                val playlistArtworkUri = playlistSongs.firstNotNullOfOrNull { it.artworkUri }
                playlistEntity.toPlaylist(
                    artworkUri = playlistArtworkUri,
                    audios = playlistSongs
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun getPlaylistById(playlistId: Int, sortOrder: SortOrder): Result<Playlist> {
        return try {
            val playlistEntity = playlistDao.getPlaylistById(playlistId)
                ?: return Result.Error(AppError.Null)

            val audios = mediaStoreDataSource.queryMediaStore(sortOrder).map { it.toDomain() }
            val audioMap = audios.associateBy { it.id }

            val playlistSongs = playlistEntity.songIds.mapNotNull { audioMap[it] }
            val sortedSongs = when(sortOrder){
                SortOrder.TITLE_ASC -> playlistSongs.sortedBy { it.title }
                SortOrder.TITLE_DESC -> playlistSongs.sortedByDescending { it.title }
                SortOrder.DATE_ADDED_ASC -> playlistSongs.sortedBy { it.addedDateText?.toLong() }
                SortOrder.DATE_ADDED_DESC -> playlistSongs.sortedByDescending { it.addedDateText?.toLong() }
            }

            val playlistArtworkUri = sortedSongs.firstNotNullOfOrNull { it.artworkUri }

            val playlist = playlistEntity.toPlaylist(
                artworkUri = playlistArtworkUri,
                audios = sortedSongs
            )

            Result.Success(playlist)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(AppError.Unknown)
        }
    }
}
