package com.dharmendar.waveethemusicplayer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_ALBUMS
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_ARTISTS
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_FAVOURITES
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_FOR_YOU
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_PLAYLISTS
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_SONGS
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.AlbumDetailScreen
import com.dharmendar.waveethemusicplayer.ui.screens.albums.AlbumsScreen
import com.dharmendar.waveethemusicplayer.ui.screens.artistdetail.ArtistDetailScreen
import com.dharmendar.waveethemusicplayer.ui.screens.artists.ArtistsScreen
import com.dharmendar.waveethemusicplayer.ui.screens.favorites.FavoritesScreen
import com.dharmendar.waveethemusicplayer.ui.screens.home.HomeScreen
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.PlaylistsScreen
import com.dharmendar.waveethemusicplayer.ui.screens.songs.SongsScreen

@Composable
fun WaveeNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    fun handleCategoryNavigation(index: Int) {
        when (index) {
            TAB_INDEX_FOR_YOU -> navController.navigate(Screen.ForYou) {
                popUpTo(Screen.ForYou) { inclusive = true }
            }
            TAB_INDEX_SONGS -> navController.navigate(Screen.Songs) {
                popUpTo(Screen.ForYou)
            }
            TAB_INDEX_ARTISTS -> navController.navigate(Screen.Artists) {
                popUpTo(Screen.ForYou)
            }
            TAB_INDEX_ALBUMS -> navController.navigate(Screen.Albums) {
                popUpTo(Screen.ForYou)
            }
            TAB_INDEX_PLAYLISTS -> navController.navigate(Screen.Playlists) {
                popUpTo(Screen.ForYou)
            }
            TAB_INDEX_FAVOURITES -> navController.navigate(Screen.Favorites) {
                popUpTo(Screen.ForYou)
            }
        }
    }

    val playbackViewModel: PlaybackViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.ForYou,
        modifier = modifier
    ) {
        composable<Screen.ForYou> {
            HomeScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToFavorites = {
                    navController.navigate(Screen.Favorites)
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.Songs> {
            SongsScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.Artists> {
            ArtistsScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToArtistDetail = { artistId ->
                    navController.navigate(Screen.ArtistDetail(artistId))
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.ArtistDetail> {
            ArtistDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.Albums> {
            AlbumsScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToAlbumDetail = { albumId ->
                    navController.navigate(Screen.AlbumDetail(albumId))
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.AlbumDetail> {
            AlbumDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.Playlists> {
            PlaylistsScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                playbackViewModel = playbackViewModel
            )
        }

        composable<Screen.Favorites> {
            FavoritesScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                playbackViewModel = playbackViewModel
            )
        }
    }
}
