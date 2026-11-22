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
import com.dharmendar.waveethemusicplayer.ui.screens.albums.AlbumsViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.artistdetail.ArtistDetailScreen
import com.dharmendar.waveethemusicplayer.ui.screens.artists.ArtistsScreen
import com.dharmendar.waveethemusicplayer.ui.screens.artists.ArtistsViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.favorites.FavoritesScreen
import com.dharmendar.waveethemusicplayer.ui.screens.home.HomeScreen
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.PlaylistDetailScreen
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.PlaylistsScreen
import com.dharmendar.waveethemusicplayer.ui.screens.songs.SongsScreen
import com.dharmendar.waveethemusicplayer.ui.screens.songs.SongsViewModel

@Composable
fun WaveeNavHost(
    modifier: Modifier = Modifier,
    playbackViewModel: PlaybackViewModel,
    navController: NavHostController
) {
    fun handleCategoryNavigation(index: Int) {
        when (index) {
            TAB_INDEX_FOR_YOU -> navController.navigate(NavRoutes.ForYou) {
                popUpTo(NavRoutes.ForYou) { inclusive = true }
            }
            TAB_INDEX_SONGS -> navController.navigate(NavRoutes.Songs) {
                popUpTo(NavRoutes.ForYou)
            }
            TAB_INDEX_ARTISTS -> navController.navigate(NavRoutes.Artists) {
                popUpTo(NavRoutes.ForYou)
            }
            TAB_INDEX_ALBUMS -> navController.navigate(NavRoutes.Albums) {
                popUpTo(NavRoutes.ForYou)
            }
            TAB_INDEX_PLAYLISTS -> navController.navigate(NavRoutes.Playlists) {
                popUpTo(NavRoutes.ForYou)
            }
            TAB_INDEX_FAVOURITES -> navController.navigate(NavRoutes.Favorites) {
                popUpTo(NavRoutes.ForYou)
            }
        }
    }

//    val playbackViewModel: PlaybackViewModel = hiltViewModel()
    val songsViewModel: SongsViewModel = hiltViewModel()
    val artistsViewModel: ArtistsViewModel = hiltViewModel()
    val albumsViewModel: AlbumsViewModel = hiltViewModel()

//    androidx.compose.runtime.LaunchedEffect(playbackViewModel) {
//        playbackViewModel.uiState.collect { state ->
//            if (state.isQueueSheetVisible) {
//                navController.navigate(NavRoutes.Queue)
//                playbackViewModel.onAction(PlaybackAction.ToggleQueueSheet(false))
//            }
//        }
//    }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.ForYou,
        modifier = modifier
    ) {
        composable<NavRoutes.ForYou> {
            HomeScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToFavorites = {
                    navController.navigate(NavRoutes.Favorites)
                },
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.Songs> {
            SongsScreen(
                viewModel = songsViewModel,
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.Artists> {
            ArtistsScreen(
                viewModel = artistsViewModel,
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                onNavigateToArtistDetail = { artistId ->
                    navController.navigate(NavRoutes.ArtistDetail(artistId))
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.ArtistDetail> {
            ArtistDetailScreen(
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.Albums> {
            AlbumsScreen(
                viewModel = albumsViewModel,
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToAlbumDetail = { albumId ->
                    navController.navigate(NavRoutes.AlbumDetail(albumId))
                },
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.AlbumDetail> {
            AlbumDetailScreen(
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.Playlists> {
            PlaylistsScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                onNavigateToArtistDetail = { playlistId ->
                    navController.navigate(NavRoutes.PlaylistDetail(playlistId = playlistId))
                },
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.PlaylistDetail> {
            PlaylistDetailScreen(
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddSongs = { playlistId ->
                    navController.navigate(NavRoutes.AddSongs(playlistId = playlistId))
                },
                playbackViewModel = playbackViewModel,
            )
        }

        composable<NavRoutes.AddSongs> {
            com.dharmendar.waveethemusicplayer.ui.screens.addsongs.AddSongsBottomSheet(
                onDismiss = {
                    navController.popBackStack()
                },
                playbackViewModel = playbackViewModel
            )
        }

        composable<NavRoutes.Favorites> {
            FavoritesScreen(
                onNavigateToCategory = ::handleCategoryNavigation,
                playbackViewModel = playbackViewModel,
                onNavigateToNowPlaying = {
                    navController.navigate(NavRoutes.NowPlaying)
                },
            )
        }

        composable<NavRoutes.NowPlaying> {
            com.dharmendar.waveethemusicplayer.ui.screens.nowplaying.NowPlayingScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToQueue = {
                    playbackViewModel.onAction(com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction.ToggleQueueSheet(true))
                },
                playbackViewModel = playbackViewModel
            )
        }
    }
}
