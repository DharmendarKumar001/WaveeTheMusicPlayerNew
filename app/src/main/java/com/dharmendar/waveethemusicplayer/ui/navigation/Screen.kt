package com.dharmendar.waveethemusicplayer.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object ForYou : Screen

    @Serializable
    data object Songs : Screen

    @Serializable
    data object Artists : Screen

    @Serializable
    data class ArtistDetail(val artistId: String) : Screen

    @Serializable
    data object Albums : Screen

    @Serializable
    data class AlbumDetail(val albumId: String) : Screen

    @Serializable
    data object Playlists : Screen

    @Serializable
    data object Folders : Screen

    @Serializable
    data object Favorites : Screen
}
