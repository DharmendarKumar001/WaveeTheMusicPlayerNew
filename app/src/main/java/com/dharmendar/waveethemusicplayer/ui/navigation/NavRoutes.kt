package com.dharmendar.waveethemusicplayer.ui.navigation

import kotlinx.serialization.Serializable

sealed interface NavRoutes {
    @Serializable
    data object ForYou : NavRoutes

    @Serializable
    data object Songs : NavRoutes

    @Serializable
    data object Artists : NavRoutes

    @Serializable
    data class ArtistDetail(val artistId: String) : NavRoutes

    @Serializable
    data object Albums : NavRoutes

    @Serializable
    data class AlbumDetail(val albumId: String) : NavRoutes

    @Serializable
    data object Playlists : NavRoutes

    @Serializable
    data class PlaylistDetail(val playlistId: Int) : NavRoutes

    @Serializable
    data class AddSongs(val playlistId: Int) : NavRoutes

    @Serializable
    data object Folders : NavRoutes

    @Serializable
    data object Favorites : NavRoutes

    @Serializable
    data object NowPlaying : NavRoutes
}
