package com.dharmendar.waveethemusicplayer.ui.screens.songs

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.components.MiniPlayer
import com.dharmendar.waveethemusicplayer.ui.components.TAB_INDEX_SONGS
import com.dharmendar.waveethemusicplayer.ui.components.TopTabsNavigation
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackAction
import com.dharmendar.waveethemusicplayer.ui.playback.PlaybackViewModel
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.HomeTopBar
import com.dharmendar.waveethemusicplayer.ui.screens.home.components.RecentlyPlayedSongItem
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.SongUi
import com.dharmendar.waveethemusicplayer.ui.screens.home.model.toSong
import com.dharmendar.waveethemusicplayer.ui.screens.songs.components.DeviceStorageCard
import com.dharmendar.waveethemusicplayer.ui.screens.songs.components.SongsFilterBar
import com.dharmendar.waveethemusicplayer.ui.theme.Dimens
import com.dharmendar.waveethemusicplayer.ui.theme.WaveeTheMusicPlayerTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SongsScreen(
    onNavigateToCategory: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SongsViewModel,
    playbackViewModel: PlaybackViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val selectedSortOrder by viewModel.selectedSortOrder.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is SongsEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is SongsEvent.NavigateTo -> {
                    Toast.makeText(context, "Navigate: ${event.route}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    SongsContent(
        uiState = uiState,
        sortOrder = selectedSortOrder,
        onAction = viewModel::onAction,
        onNavigateToCategory = onNavigateToCategory,
        playbackViewModel = playbackViewModel,
        modifier = modifier
    )
}

@Composable
fun SongsContent(
    modifier: Modifier = Modifier,
    sortOrder: SortOrder,
    uiState: SongsUiState,
    onAction: (SongsAction) -> Unit,
    onNavigateToCategory: (Int) -> Unit,
    playbackViewModel: PlaybackViewModel,
) {

    val playbackState by  playbackViewModel.playbackState.collectAsState()
    val playbackUiState by  playbackViewModel.uiState.collectAsState()
//    val uiState by uiState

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
                    onSearchClick = { onAction(SongsAction.OnSearchClick) },
                    onSettingsClick = { onAction(SongsAction.OnSettingsClick) }
                )
                TopTabsNavigation(
                    selectedCategoryIndex = TAB_INDEX_SONGS,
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
                        progress = playbackUiState.progress,
                        onPlayPauseClick = {
                            playbackViewModel.onAction(PlaybackAction.OnPlayPauseClick)
                        },
                        onPreviousClick = {
                            playbackViewModel.onAction(PlaybackAction.OnPreviousClick)
                        },
                        onNextClick = {
                            playbackViewModel.onAction(PlaybackAction.OnNextClick)
                        },
                        onQueueClick = {
                            playbackViewModel.onAction(PlaybackAction.ToggleQueueSheet(!playbackUiState.isQueueSheetVisible))
                        },
                        onClick = { onAction(SongsAction.OnMiniPlayerClick) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is SongsUiState.Loading -> {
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

            is SongsUiState.Empty -> {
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
                            text = stringResource(R.string.state_empty_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Dimens.spaceSm))
                        Text(
                            text = stringResource(R.string.state_empty_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is SongsUiState.Error -> {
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
                            onClick = { onAction(SongsAction.OnRetryClick) }
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is SongsUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = Dimens.spaceXxl)
                ) {
                    // Header: All Songs + count subtitle + Rescan icon
                    item(key = "songs_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = Dimens.screenHorizontalPadding,
                                    vertical = Dimens.spaceSm
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = stringResource(R.string.title_all_songs),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        R.string.subtitle_all_songs,
                                        uiState.totalSongCount,
//                                        uiState.totalStorageSize
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = { onAction(SongsAction.OnRescanClick) },
                                modifier = Modifier.size(Dimens.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.cd_rescan),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Actions Bar: Shuffle All, Sort, Filter
                    item(key = "songs_filter_bar") {
                        SongsFilterBar(
                            onShuffleAllClick = {
                                if (uiState.songs.isNotEmpty()) {
                                    playbackViewModel.onAction(PlaybackAction.ToggleShuffle)
                                    val maxIndex = uiState.songs.size - 1
                                    val randomPlayIndex = (0..maxIndex ).random()
                                    playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, randomPlayIndex))
                                }
                            },
                            onSortClick = {selectedSortOrder->
//                                shorShortDropDown = !shorShortDropDown
                                onAction(SongsAction.OnSortClick(selectedSortOrder))
                            },
//                            onFilterClick = {
//                                onAction(SongsAction.OnFilterClick)
//                            },
                            selectedSortOrder = sortOrder
                        )

                    }

                    // Songs List

                    itemsIndexed(
                        items = uiState.songs,
                        key = { _, song -> song.id }
                    ) { index, song ->
                        RecentlyPlayedSongItem(
                            song = song,
//                            isPlaying = (song.id == playbackState.currentSongId && playbackState.isPlaying),
                            isPlaying = (song.id == playbackState.currentSongId),
                            onSongClick = {
                                playbackViewModel.onAction(PlaybackAction.PlayFromList(uiState.songs, index))
                            },
                            onOptionsClick = {
                                onAction(SongsAction.OnSongOptionsClick(song))
                            },
                            modifier = Modifier.padding(
                                horizontal = Dimens.screenHorizontalPadding,
                                vertical = 2.dp
                            )
                        )
                    }

                    // Storage summary card at bottom of list
//                    item(key = "storage_card") {
//                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
//                        DeviceStorageCard(
//                            storageSizeText = "16.4 GB",
//                            itemCount = uiState.totalSongCount,
//                            modifier = Modifier.padding(horizontal = Dimens.screenHorizontalPadding),
//                            onClick = { onAction(SongsAction.OnStorageCardClick) }
//                        )
//                        Spacer(modifier = Modifier.height(Dimens.spaceLg))
//                    }
                }
            }
        }
    }
}
