package com.dharmendar.waveethemusicplayer.data.repository

import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteDao
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistDao
import com.dharmendar.waveethemusicplayer.data.mapper.toDomain
import com.dharmendar.waveethemusicplayer.data.source.MediaStoreDataSource
import com.dharmendar.waveethemusicplayer.domain.model.Album
import com.dharmendar.waveethemusicplayer.domain.model.Artist
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.Playlist
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepositoryImpl @Inject constructor(
    private val mediaStoreDataSource: MediaStoreDataSource,
    private val favouriteDao: FavouriteDao,
    private val playlistDao: PlaylistDao
) : HomeRepository {

    /** Fetches all songs from MediaStore and enriches with favourite state from Room. */
    override fun getAllSongs(sortOrder: SortOrder ): Flow<List<Audio>> = flow {
        val songs = mediaStoreDataSource.queryMediaStore(sortOrder).map { it.toDomain() }
        val favouriteIds = favouriteDao.getAllFavouriteItems().map { it.musicId }.toSet()
        emit(songs.map { it.copy(isFavorite = it.id in favouriteIds) })
    }.flowOn(Dispatchers.IO)

    /** Last-added songs: the 20 most recently added tracks. */
    override fun getLastAddedSongs(): Flow<List<Audio>> = getAllSongs(SortOrder.TITLE_ASC).map { songs ->
        songs.sortedByDescending { it.id }.take(20)
    }

    /** Favourite songs: pulled from Room's favourite_songs table, matched against MediaStore. */
    override fun getFavoriteSongs(): Flow<List<Audio>> = getAllSongs().map { songs ->
        songs.filter { it.isFavorite }
    }

    /**
     * Most-played songs: sorted by play count descending.
     * playCount is 0 for now (no play-count persistence yet); returns all songs ordered by id.
     * // ASSUMPTION: play count tracking not yet wired — returns all songs as placeholder.
     */
    override fun getMostPlayedSongs(): Flow<List<Audio>> = getAllSongs().map { songs ->
        songs.sortedByDescending { it.playCount }
    }

    /**
     * Recently played songs: last 20 by id (a proxy for recency until a play-history table exists).
     * // ASSUMPTION: no play-history table yet — uses MediaStore date added as proxy.
     */
    override fun getRecentlyPlayedSongs(): Flow<List<Audio>> = getLastAddedSongs()

    /** Albums derived from MediaStore: grouped by album name. */
    override fun getAlbums(sortOrder: SortOrder): Flow<List<Album>> = getAllSongs(sortOrder).map { songs ->
        songs
            .groupBy { it.album }
            .map { (albumName, tracks) ->
                val first = tracks.first()
                Album(
                    id = albumName,
                    title = albumName,
                    artist = first.artist,
                    year = "",
                    trackCount = tracks.size,
                    artworkUri = first.artworkUri?.toString()
                )
            }
//            .sortedBy { it.title }
    }

    /** Artists derived from MediaStore: grouped by artist name. */
    override fun getArtists(sortOrder: SortOrder): Flow<List<Artist>> = getAllSongs(sortOrder).map { songs ->
        songs
            .groupBy { it.artist }
            .map { (artistName, tracks) ->
                val albums = tracks.map { it.album }.distinct().size
                val first = tracks.first()
                Artist(
                    id = artistName,
                    name = artistName,
                    trackCount = tracks.size,
                    albumCount = albums,
                    genre = "",
                    bio = "",
                    artworkUri = first.artworkUri?.toString(),
                    isVerified = false
                )
            }
//            .sortedBy { it.name }
    }

    /** Artist by ID (the artist name is used as the ID). */
    override fun getArtistById(artistId: String, sortOrder: SortOrder): Flow<Artist?> = getArtists(sortOrder).map { artists ->
        artists.find { it.id == artistId || it.name.equals(artistId, ignoreCase = true) }
    }

    /** Songs by artist name. */
    override fun getSongsByArtist(artistName: String, sortOrder: SortOrder): Flow<List<Audio>> = getAllSongs(sortOrder).map { songs ->
        songs.filter { it.artist.equals(artistName, ignoreCase = true) }
    }

    /** Album by ID (album title / ID). */
    override fun getAlbumById(albumId: String, sortOrder: SortOrder): Flow<Album?> = getAlbums(sortOrder).map { albums ->
        albums.find { it.id == albumId || it.title.equals(albumId, ignoreCase = true) }
    }

    /** Songs by album name or ID. */
    override fun getSongsByAlbum(albumName: String, sortOrder: SortOrder): Flow<List<Audio>> = getAllSongs(sortOrder).map { songs ->
        val resolvedAlbumTitle = songs.find { it.album.equals(albumName, ignoreCase = true) }?.album
            ?: songs.find { it.id.toString() == albumName }?.album
            ?: albumName

        songs.filter { it.album.equals(resolvedAlbumTitle, ignoreCase = true) }
    }

    /** Playlists from Room's playlists table. */
    override fun getPlaylists(): Flow<List<Playlist>> =
        playlistDao.observeAllPlaylists()
            .map { entities ->
                entities.map { entity ->
                    Playlist(
                        id = entity.id.toString(),
                        title = entity.playlistName,
//                        trackCount = 0 // song count requires join; wired when PlaylistDetail screen is built
                    )
                }
            }
            .flowOn(Dispatchers.IO)
}
