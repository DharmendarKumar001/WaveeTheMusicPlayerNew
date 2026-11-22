package com.dharmendar.waveethemusicplayer.ui.screens.favorites

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_FAVOURITES
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.mapper.toDisplayName
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.favorites.components.FavoritesActionButtonsBar
import com.dharmendar.waveethemusicplayer.ui.screens.favorites.components.FavoritesHeroCard
import com.dharmendar.waveethemusicplayer.ui.screens.favorites.components.OfflineStorageCard
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.RecentlyPlayedSongItem
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import kotlinx.coroutines.flow.collectLatest

@Composable
fun FavoritesScreen(
    onNavigateToCategory: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {

    val selectedDropDown by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is FavoritesEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is FavoritesEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    FavoritesContent(
        uiState = uiState,
        showSortDropDown = viewModel.showSortDropDown,
        selectedSortOrder = selectedDropDown,
        onAction = viewModel::onAction,
        onNavigateToCategory = onNavigateToCategory,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun FavoritesContent(
    uiState: FavoritesUiState,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onAction: (FavoritesAction) -> Unit,
    onNavigateToCategory: (Int) -> Unit,
    playbackViewModel: PlaybackViewModel,
    modifier: Modifier = Modifier
) {
    val playbackState by playbackViewModel.playbackState.collectAsState()
    val playbackUi by playbackViewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                HomeTopBar(
                    onSearchClick = { onAction(FavoritesAction.OnSearchClick) },
                    onSettingsClick = { onAction(FavoritesAction.OnSettingsClick) }
                )
                TopTabsNavigation(
                    selectedCategoryIndex = TAB_INDEX_FAVOURITES,
                    onCategorySelected = onNavigateToCategory
                )
            }
        },
        bottomBar = {
            if (playbackState.currentSong != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = Dimens.screenHorizontalPadding,
                            vertical = Dimens.spaceSm
                        )
                ) {
                    MiniPlayer(
                        songTitle = playbackState.currentSong ?: "",
                        songArtist = playbackState.artist ?: "",
                        artworkUri = playbackState.currentSongThumbnail,
                        isPlaying = playbackState.isPlaying,
                        progress = playbackUi.progress,
                        onPlayPauseClick = { playbackViewModel.onAction(PlaybackAction.OnPlayPauseClick) },
                        onPreviousClick = { playbackViewModel.onAction(PlaybackAction.OnPreviousClick) },
                        onNextClick = { playbackViewModel.onAction(PlaybackAction.OnNextClick) },
                        onQueueClick = {
                            playbackViewModel.onAction(
                                PlaybackAction.ToggleQueueSheet(
                                    !playbackUi.isQueueSheetVisible
                                )
                            )
                        },
                        onClick = { onAction(FavoritesAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is FavoritesUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }

            is FavoritesUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Favorites Yet",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = "Mark songs with a heart to see them here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is FavoritesUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(Dimens.spaceXxl),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.state_error_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        Button(
                            onClick = { onAction(FavoritesAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is FavoritesUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                ) {
                    // Hero Card: Favorites banner
                    item(key = "favorites_hero_card") {
                        FavoritesHeroCard(
                            likedSongsCount = uiState.likedSongsCount,
                            totalDurationText = uiState.totalDurationFormatted,
                            modifier = Modifier.padding(
                                horizontal = Dimens.screenHorizontalPadding,
                                vertical = Dimens.spaceSm
                            )
                        )
                    }

                    // Action buttons bar: Play All, Shuffle, Recent Sort
                    item(key = "favorites_action_bar") {
                        FavoritesActionButtonsBar(
                            showSortDropDown = showSortDropDown,
                            selectedSortOrder = selectedSortOrder,
                            onSortSelect = { selectedSort ->
                                onAction(FavoritesAction.OnSortSelect(selectedSort))
                            },
                            onPlayAllClick = {
                                if (uiState.favoriteSongs.isNotEmpty()) {
                                    playbackViewModel.onAction(
                                        PlaybackAction.PlayFromList(
                                            uiState.favoriteSongs,
                                            0
                                        )
                                    )
                                }
                            },
                            onShuffleClick = {
                                if (uiState.favoriteSongs.isNotEmpty()) {
                                    playbackViewModel.onAction(PlaybackAction.ToggleShuffle)
                                    playbackViewModel.onAction(
                                        PlaybackAction.PlayFromList(
                                            uiState.favoriteSongs,
                                            0
                                        )
                                    )
                                }
                            },
                            onSortClick = { onAction(FavoritesAction.OnSortClick) },
                        )
                    }


                    // Favorite Songs list
                    itemsIndexed(
                        items = uiState.favoriteSongs,
                        key = { _, song -> song.id }
                    ) { index, song ->
                        RecentlyPlayedSongItem(
                            song = song,
                            isPlaying = (song.id == playbackState.currentSongId && playbackState.isPlaying),
                            onSongClick = {
                                playbackViewModel.onAction(
                                    PlaybackAction.PlayFromList(
                                        uiState.favoriteSongs,
                                        index
                                    )
                                )
                            },
                            onOptionsClick = { onAction(FavoritesAction.OnSongOptionsClick(it)) },
                            modifier = Modifier.padding(
                                horizontal = Dimens.screenHorizontalPadding,
                                vertical = 2.dp
                            )
                        )
                    }

                    // Bottom Offline Storage Ready banner
                    item(key = "offline_storage_card") {
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                        OfflineStorageCard(
                            count = uiState.likedSongsCount,
                            storageSize = uiState.offlineStorageSizeFormatted,
                            modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding),
                            onClick = { onAction(FavoritesAction.OnOfflineStorageCardClick) }
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }
                }
            }
        }
    }
}
