package com.dharmendar.waveethemusicplayer.ui.screens.albumdetail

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
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.components.AlbumActionButtonsBar
import com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.components.AlbumDetailTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.components.AlbumHeroHeader
import com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.components.AlbumTrackItem
import com.dharmendar.waveethemusicplayer.ui.screens.albumdetail.components.AlbumTracksHeader
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AlbumDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumDetailViewModel = hiltViewModel(),
    playbackViewModel: PlaybackViewModel,
    onNavigateToNowPlaying: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AlbumDetailEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is AlbumDetailEvent.NavigateBack -> {
                    onNavigateBack()
                }
                is AlbumDetailEvent.NavigateTo -> {
                    if (event.route == "player") {
                        onNavigateToNowPlaying()
                    } else {
                        Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        }
    }

    AlbumDetailContent(
        uiState = uiState,
        showSortDropDown = viewModel.showSortDropDown,
        selectedSortOrder = selectedSortOrder,
        onAction = viewModel::onAction,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun AlbumDetailContent(
    uiState: AlbumDetailUiState,
    showSortDropDown: Boolean,
    selectedSortOrder: SortOrder,
    onAction: (AlbumDetailAction) -> Unit,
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
                AlbumDetailTopBar(
                    onBackClick = { onAction(AlbumDetailAction.OnBackClick) },
                    onMoreOptionsClick = { onAction(AlbumDetailAction.OnMoreOptionsClick) },
                    onProfileClick = { onAction(AlbumDetailAction.OnProfileClick) }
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
                        onQueueClick = { playbackViewModel.onAction(PlaybackAction.ToggleQueueSheet(!playbackUi.isQueueSheetVisible)) },
                        onClick = { onAction(AlbumDetailAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is AlbumDetailUiState.Loading -> {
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

            is AlbumDetailUiState.Empty -> {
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
                            text = "No Tracks Found",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = "This album does not have any playable songs.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is AlbumDetailUiState.Error -> {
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
                            onClick = { onAction(AlbumDetailAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is AlbumDetailUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                ) {
                    // Album Hero Header: Art, title, artist, meta
                    item(key = "album_hero_header") {
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        AlbumHeroHeader(
                            album = uiState.album,
                            songsCount = uiState.songs.size,
                            totalDurationFormatted = uiState.totalDurationFormatted
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // Action Buttons Bar: Play All, Shuffle, Favorite, Library Check
                    item(key = "album_action_buttons") {
                        AlbumActionButtonsBar(
                            onPlayAllClick = {
                                if (uiState.songs.isNotEmpty()) {
                                    playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, 0))
                                }
                            },
                            onShuffleClick = {
                                if (uiState.songs.isNotEmpty()) {
                                    val maxIndex = uiState.songs.size - 1
                                    val randomPlayIndex = (0..maxIndex ).random()
                                    playbackViewModel.onAction(PlaybackAction.ToggleShuffle)
                                    playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, randomPlayIndex))
                                }
                            },
                            isFavorite = uiState.isFavorite,
                            onToggleFavoriteClick = { onAction(AlbumDetailAction.OnToggleFavoriteClick) },
                            isSavedToLibrary = uiState.isSavedToLibrary,
                            onToggleLibraryClick = { onAction(AlbumDetailAction.OnToggleLibraryClick) }
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
                    }

                    // Tracks Header: "Tracks" + "22 Songs" pill + "Album Order"
                    item(key = "album_tracks_header") {
                        AlbumTracksHeader(
                            songsCount = uiState.songs.size,
                            showSortDropDown = showSortDropDown,
                            selectedSortOrder = selectedSortOrder,
                            onSortClick = { onAction(AlbumDetailAction.OnSortClick) },
                            onSortSelect = { selectedSort->
                                onAction(AlbumDetailAction.OnSortSelect(selectedSort))
                            }
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceXs))
                    }

                    // Tracks List
                    itemsIndexed(
                        items = uiState.songs,
                        key = { _, song -> song.id }
                    ) { index, song ->
                        val isPlaying = (song.id == playbackState.currentSongId && playbackState.isPlaying)
                        AlbumTrackItem(
                            trackNumber = index + 1,
                            song = song,
                            isPlaying = isPlaying,
                            onSongClick = {
                                playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, index))
                            },
                            onOptionsClick = {
                                onAction(AlbumDetailAction.OnSongOptionsClick(it))
                            },
                            modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
